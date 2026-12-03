package com.simats.enhancedcyclecareai.ui.screens.tracking.symptoms

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.enhancedcyclecareai.data.model.SymptomRecord
import com.simats.enhancedcyclecareai.data.repository.SymptomRepository
import com.simats.enhancedcyclecareai.data.session.SessionManager
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed interface SymptomTrackingUiEvent {
    data object NavigateBack : SymptomTrackingUiEvent
    data class ShowToast(val message: String) : SymptomTrackingUiEvent
    data object ScrollToHistory : SymptomTrackingUiEvent
    data object ScrollToTop : SymptomTrackingUiEvent
}

/**
 * Encapsulates the independent tracking state for a single symptom.
 */
data class IndividualSymptomState(
    val symptomName: String,
    val severityLevel: Float = 3f,
    val durationText: String = "",
    val notesText: String = ""
)

class SymptomTrackingViewModel(
    private val symptomRepository: SymptomRepository = SymptomRepository()
) : ViewModel() {

    private val displayDateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    private val apiDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    private val _dateText = MutableStateFlow("${displayDateFormat.format(Date())} · Today")
    val dateText: StateFlow<String> = _dateText.asStateFlow()

    private val _selectedSymptoms = MutableStateFlow(setOf("Fatigue"))
    val selectedSymptoms: StateFlow<Set<String>> = _selectedSymptoms.asStateFlow()

    // Map storing each symptom's individual severity, duration, and notes independently
    private val _symptomEntries = MutableStateFlow<Map<String, IndividualSymptomState>>(
        mapOf(
            "Fatigue" to IndividualSymptomState(
                symptomName = "Fatigue",
                severityLevel = 3f,
                durationText = "About 2 hours",
                notesText = "Lower energy in the afternoon after a shorter night's sleep."
            )
        )
    )
    val symptomEntries: StateFlow<Map<String, IndividualSymptomState>> = _symptomEntries.asStateFlow()

    // Backward-compatible single-field state flows for any existing readers
    val focusedSymptom: StateFlow<String> = MutableStateFlow("Fatigue").asStateFlow()
    val severityLevel: StateFlow<Float> = MutableStateFlow(3f).asStateFlow()
    val durationText: StateFlow<String> = MutableStateFlow("About 2 hours").asStateFlow()
    val notesText: StateFlow<String> = MutableStateFlow("Lower energy in the afternoon.").asStateFlow()

    private val _selectedTab = MutableStateFlow("Track")
    val selectedTab: StateFlow<String> = _selectedTab.asStateFlow()

    private val _symptomHistory = MutableStateFlow<List<SymptomRecord>>(emptyList())
    val symptomHistory: StateFlow<List<SymptomRecord>> = _symptomHistory.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _deletingSymptomId = MutableStateFlow<Int?>(null)
    val deletingSymptomId: StateFlow<Int?> = _deletingSymptomId.asStateFlow()

    private val _uiEvent = MutableSharedFlow<SymptomTrackingUiEvent>(replay = 0, extraBufferCapacity = 64)
    val uiEvent: SharedFlow<SymptomTrackingUiEvent> = _uiEvent.asSharedFlow()

    fun toggleSymptom(symptom: String) {
        val currentSelected = _selectedSymptoms.value.toMutableSet()
        val currentEntries = _symptomEntries.value.toMutableMap()

        if (currentSelected.contains(symptom)) {
            currentSelected.remove(symptom)
            // Preserves entry in currentEntries so if re-selected, entered details are remembered
        } else {
            currentSelected.add(symptom)
            if (!currentEntries.containsKey(symptom)) {
                currentEntries[symptom] = IndividualSymptomState(
                    symptomName = symptom,
                    severityLevel = 3f,
                    durationText = "",
                    notesText = ""
                )
            }
        }
        _selectedSymptoms.value = currentSelected
        _symptomEntries.value = currentEntries
    }

    fun onSymptomSeverityChange(symptom: String, severity: Float) {
        val current = _symptomEntries.value.toMutableMap()
        val existing = current[symptom] ?: IndividualSymptomState(symptom)
        current[symptom] = existing.copy(severityLevel = severity)
        _symptomEntries.value = current
    }

    fun onSymptomDurationChange(symptom: String, duration: String) {
        val current = _symptomEntries.value.toMutableMap()
        val existing = current[symptom] ?: IndividualSymptomState(symptom)
        current[symptom] = existing.copy(durationText = duration)
        _symptomEntries.value = current
    }

    fun onSymptomNotesChange(symptom: String, notes: String) {
        val current = _symptomEntries.value.toMutableMap()
        val existing = current[symptom] ?: IndividualSymptomState(symptom)
        current[symptom] = existing.copy(notesText = notes)
        _symptomEntries.value = current
    }

    fun onDateChange(value: String) {
        _dateText.value = value
    }

    // Legacy single-field handlers preserved for backward compatibility
    fun onSeverityChange(value: Float) {
        val firstSelected = _selectedSymptoms.value.firstOrNull() ?: "Fatigue"
        onSymptomSeverityChange(firstSelected, value)
    }

    fun onDurationChange(value: String) {
        val firstSelected = _selectedSymptoms.value.firstOrNull() ?: "Fatigue"
        onSymptomDurationChange(firstSelected, value)
    }

    fun onNotesChange(value: String) {
        val firstSelected = _selectedSymptoms.value.firstOrNull() ?: "Fatigue"
        onSymptomNotesChange(firstSelected, value)
    }

    fun loadSymptomHistory(context: Context) {
        val userId = try {
            SessionManager.getInstance(context).getUserId()
        } catch (_: Exception) {
            -1
        }

        if (userId <= 0) return

        viewModelScope.launch {
            _isLoading.value = true
            val result = symptomRepository.getSymptomHistory(userId)
            _isLoading.value = false
            if (result.isSuccess) {
                _symptomHistory.value = result.getOrDefault(emptyList())
            }
        }
    }

    fun onSaveSymptoms(context: Context) {
        if (_isSaving.value) return

        val userId = try {
            SessionManager.getInstance(context).getUserId()
        } catch (_: Exception) {
            -1
        }

        if (userId <= 0) {
            _uiEvent.tryEmit(SymptomTrackingUiEvent.ShowToast("Please log in to record symptoms."))
            return
        }

        val symptomsToSave = _selectedSymptoms.value.toList()
        if (symptomsToSave.isEmpty()) {
            _uiEvent.tryEmit(SymptomTrackingUiEvent.ShowToast("Please select at least one symptom to save."))
            return
        }

        val dateToSave = resolveApiDate(_dateText.value)

        viewModelScope.launch {
            _isSaving.value = true
            var allSuccess = true
            var lastErrorMessage = ""
            val savedNames = mutableListOf<String>()

            for (symptom in symptomsToSave) {
                val entry = _symptomEntries.value[symptom] ?: IndividualSymptomState(symptom)
                val severityLabel = getSeverityLabel(entry.severityLevel)

                val combinedNotes = buildString {
                    if (entry.durationText.isNotBlank()) {
                        append("Duration: ").append(entry.durationText.trim())
                    }
                    if (entry.notesText.isNotBlank()) {
                        if (isNotEmpty()) append(". ")
                        append(entry.notesText.trim())
                    }
                }.ifBlank { null }

                val result = symptomRepository.addSymptom(
                    userId = userId,
                    symptomName = symptom,
                    severity = severityLabel,
                    symptomDate = dateToSave,
                    notes = combinedNotes
                )
                if (result.isSuccess) {
                    savedNames.add(symptom)
                } else {
                    allSuccess = false
                    lastErrorMessage = result.exceptionOrNull()?.message ?: "Failed to save $symptom"
                }
            }

            _isSaving.value = false

            if (allSuccess) {
                val count = savedNames.size
                val toastMsg = if (count == 1) {
                    "${savedNames.first()} recorded successfully!"
                } else {
                    "$count symptoms recorded successfully with individual details!"
                }

                // Update session dashboard preview with primary symptom
                val primary = savedNames.first()
                val primaryEntry = _symptomEntries.value[primary] ?: IndividualSymptomState(primary)
                val cat = getSeverityCategory(primaryEntry.severityLevel)
                val sevInt = primaryEntry.severityLevel.toInt()
                val displayTitle = if (primary.equals("fatigue", ignoreCase = true)) "$cat fatigue" else "$cat $primary"
                val displaySubtitle = if (count > 1) "Today · $sevInt/10 · +${count - 1} more" else "Today · $sevInt/10 severity"
                try {
                    SessionManager.getInstance(context).saveRecentSymptom(displayTitle, displaySubtitle)
                } catch (_: Exception) {}

                _uiEvent.tryEmit(SymptomTrackingUiEvent.ShowToast(toastMsg))
                loadSymptomHistory(context)
            } else if (savedNames.isNotEmpty()) {
                _uiEvent.tryEmit(SymptomTrackingUiEvent.ShowToast("Saved ${savedNames.size} symptoms. Error: $lastErrorMessage"))
                loadSymptomHistory(context)
            } else {
                _uiEvent.tryEmit(SymptomTrackingUiEvent.ShowToast(lastErrorMessage))
            }
        }
    }

    /**
     * Loads a previously saved record into the editor so the user can inspect or edit it.
     */
    fun loadSavedRecordForEditing(record: SymptomRecord) {
        val symptomName = record.symptomName
        val parsedSeverity = parseSeverityToFloat(record.severity)
        val (parsedDuration, parsedNotes) = parseNotesAndDuration(record.notes)

        val newEntry = IndividualSymptomState(
            symptomName = symptomName,
            severityLevel = parsedSeverity,
            durationText = parsedDuration,
            notesText = parsedNotes
        )

        val currentEntries = _symptomEntries.value.toMutableMap()
        currentEntries[symptomName] = newEntry

        _selectedSymptoms.value = setOf(symptomName)
        _symptomEntries.value = currentEntries

        if (record.symptomDate.isNotBlank()) {
            _dateText.value = "${record.symptomDate} · Logged"
        }

        _uiEvent.tryEmit(SymptomTrackingUiEvent.ScrollToTop)
        _uiEvent.tryEmit(SymptomTrackingUiEvent.ShowToast("Loaded \"$symptomName\" record for editing"))
    }

    fun deleteSymptom(context: Context, symptomId: Int) {
        val userId = try {
            SessionManager.getInstance(context).getUserId()
        } catch (_: Exception) {
            -1
        }

        if (userId <= 0) {
            _uiEvent.tryEmit(SymptomTrackingUiEvent.ShowToast("User session not found."))
            return
        }

        viewModelScope.launch {
            _deletingSymptomId.value = symptomId
            val result = symptomRepository.deleteSymptom(symptomId, userId)
            _deletingSymptomId.value = null

            if (result.isSuccess) {
                _symptomHistory.value = _symptomHistory.value.filter { it.id != symptomId }
                _uiEvent.tryEmit(SymptomTrackingUiEvent.ShowToast("Symptom deleted successfully"))
            } else {
                val msg = result.exceptionOrNull()?.message ?: "Failed to delete symptom"
                _uiEvent.tryEmit(SymptomTrackingUiEvent.ShowToast(msg))
            }
        }
    }

    fun deleteAllSymptoms(context: Context) {
        val userId = try {
            SessionManager.getInstance(context).getUserId()
        } catch (_: Exception) {
            -1
        }
        if (userId <= 0) return

        val currentList = _symptomHistory.value
        if (currentList.isEmpty()) {
            _uiEvent.tryEmit(SymptomTrackingUiEvent.ShowToast("No saved records to delete."))
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            var deletedCount = 0
            for (record in currentList) {
                val res = symptomRepository.deleteSymptom(record.id, userId)
                if (res.isSuccess) deletedCount++
            }
            _isLoading.value = false
            _symptomHistory.value = emptyList()
            _uiEvent.tryEmit(SymptomTrackingUiEvent.ShowToast("Deleted $deletedCount saved symptom record(s)."))
        }
    }

    fun onBackClicked() {
        _uiEvent.tryEmit(SymptomTrackingUiEvent.NavigateBack)
    }

    fun getSeverityCategory(level: Float): String {
        val rounded = level.toInt()
        return when {
            rounded <= 0 -> "None"
            rounded <= 3 -> "Mild"
            rounded <= 6 -> "Moderate"
            else -> "Severe"
        }
    }

    private fun getSeverityLabel(level: Float): String {
        val rounded = level.toInt()
        val category = getSeverityCategory(level)
        return "$rounded / 10 · $category"
    }

    private fun parseSeverityToFloat(severityStr: String): Float {
        val trimmed = severityStr.trim()
        val match = Regex("""(\d+(\.\d+)?)""").find(trimmed)
        if (match != null) {
            val num = match.groupValues[1].toFloatOrNull()
            if (num != null && num in 0f..10f) return num
        }
        return when {
            trimmed.contains("severe", ignoreCase = true) -> 8f
            trimmed.contains("moderate", ignoreCase = true) -> 5f
            trimmed.contains("mild", ignoreCase = true) -> 3f
            else -> 3f
        }
    }

    private fun parseNotesAndDuration(rawNotes: String?): Pair<String, String> {
        if (rawNotes.isNullOrBlank()) return Pair("", "")
        val trimmed = rawNotes.trim()
        if (trimmed.startsWith("Duration:", ignoreCase = true)) {
            val rest = trimmed.substring(9).trim()
            val dotIndex = rest.indexOf(". ")
            return if (dotIndex != -1) {
                val dur = rest.substring(0, dotIndex).trim()
                val note = rest.substring(dotIndex + 2).trim()
                Pair(dur, note)
            } else {
                Pair(rest, "")
            }
        }
        return Pair("", trimmed)
    }

    private fun resolveApiDate(rawDateText: String): String {
        val trimmed = rawDateText.trim()
        try {
            if (trimmed.matches(Regex("""\d{4}-\d{2}-\d{2}"""))) {
                return trimmed
            }
        } catch (_: Exception) {}

        val candidate = trimmed.split("·", "-").first().trim()
        val formats = listOf(
            SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH),
            SimpleDateFormat("d MMM yyyy", Locale.ENGLISH),
            SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH),
            SimpleDateFormat("dd/MM/yyyy", Locale.ENGLISH),
            SimpleDateFormat("MM/dd/yyyy", Locale.ENGLISH)
        )
        for (fmt in formats) {
            try {
                val parsed = fmt.parse(candidate)
                if (parsed != null) {
                    return apiDateFormat.format(parsed)
                }
            } catch (_: Exception) {}
        }

        return apiDateFormat.format(Date())
    }
}
