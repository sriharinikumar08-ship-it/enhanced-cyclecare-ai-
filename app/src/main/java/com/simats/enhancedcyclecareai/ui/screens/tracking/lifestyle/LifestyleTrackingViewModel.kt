package com.simats.enhancedcyclecareai.ui.screens.tracking.lifestyle

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.enhancedcyclecareai.data.repository.LifestyleRepository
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
import java.util.UUID
import kotlin.math.roundToInt

sealed interface LifestyleTrackingUiEvent {
    data object NavigateBack : LifestyleTrackingUiEvent
    data class ShowToast(val message: String) : LifestyleTrackingUiEvent
}

class LifestyleTrackingViewModel(
    private val lifestyleRepository: LifestyleRepository = LifestyleRepository()
) : ViewModel() {

    private val displayDateFormat = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH)

    private fun getTodayDateString(): String = "${displayDateFormat.format(Date())} · Today"

    private val _dateText = MutableStateFlow(getTodayDateString())
    val dateText: StateFlow<String> = _dateText.asStateFlow()

    private val _sleepHours = MutableStateFlow(7)
    val sleepHours: StateFlow<Int> = _sleepHours.asStateFlow()

    private val _stressLevel = MutableStateFlow(3)
    val stressLevel: StateFlow<Int> = _stressLevel.asStateFlow()

    private val _selectedActivity = MutableStateFlow("Walking")
    val selectedActivity: StateFlow<String> = _selectedActivity.asStateFlow()

    private val _activeMinutes = MutableStateFlow("25 minutes")
    val activeMinutes: StateFlow<String> = _activeMinutes.asStateFlow()

    private val _exercise1Name = MutableStateFlow("Gentle Pelvic Tilt")
    val exercise1Name: StateFlow<String> = _exercise1Name.asStateFlow()

    private val _exercise1Minutes = MutableStateFlow("15")
    val exercise1Minutes: StateFlow<String> = _exercise1Minutes.asStateFlow()

    private val _exercise2Name = MutableStateFlow("Child's Pose")
    val exercise2Name: StateFlow<String> = _exercise2Name.asStateFlow()

    private val _exercise2Minutes = MutableStateFlow("10")
    val exercise2Minutes: StateFlow<String> = _exercise2Minutes.asStateFlow()

    private val _hydrationGlasses = MutableStateFlow(6)
    val hydrationGlasses: StateFlow<Int> = _hydrationGlasses.asStateFlow()

    private val _otherObservations = MutableStateFlow("")
    val otherObservations: StateFlow<String> = _otherObservations.asStateFlow()

    private val _historyRecords = MutableStateFlow<List<SessionManager.LifestyleRecord>>(emptyList())
    val historyRecords: StateFlow<List<SessionManager.LifestyleRecord>> = _historyRecords.asStateFlow()

    private val _isHistoryLoading = MutableStateFlow(true)
    val isHistoryLoading: StateFlow<Boolean> = _isHistoryLoading.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _historyError = MutableStateFlow<String?>(null)
    val historyError: StateFlow<String?> = _historyError.asStateFlow()

    private val _saveError = MutableStateFlow<String?>(null)
    val saveError: StateFlow<String?> = _saveError.asStateFlow()

    private val _editingRecordId = MutableStateFlow<String?>(null)
    val editingRecordId: StateFlow<String?> = _editingRecordId.asStateFlow()

    private val _editingBackendId = MutableStateFlow(0)
    val editingBackendId: StateFlow<Int> = _editingBackendId.asStateFlow()

    private val _selectedTab = MutableStateFlow("Track")
    val selectedTab: StateFlow<String> = _selectedTab.asStateFlow()

    private val _uiEvent = MutableSharedFlow<LifestyleTrackingUiEvent>(replay = 0, extraBufferCapacity = 64)
    val uiEvent: SharedFlow<LifestyleTrackingUiEvent> = _uiEvent.asSharedFlow()

    fun loadDate(context: Context) {
        try {
            val session = SessionManager.getInstance(context)
            loadHistory(context)
            val currentDate = _dateText.value
            val dateRecord = session.getLifestyleForDate(currentDate)

            if (dateRecord != null) {
                _sleepHours.value = dateRecord.sleepHours.coerceIn(0, 24)
                _stressLevel.value = dateRecord.stressLevel.coerceIn(0, 5)
                applyStoredActivityFields(dateRecord.activity, dateRecord.activeMinutes)
                _hydrationGlasses.value = dateRecord.hydration.coerceIn(0, 12)
                _otherObservations.value = dateRecord.observations
            } else {
                _sleepHours.value = 7
                _stressLevel.value = 3
                _selectedActivity.value = "Walking"
                _activeMinutes.value = "25 minutes"
                _exercise1Name.value = "Gentle Pelvic Tilt"
                _exercise1Minutes.value = "15"
                _exercise2Name.value = "Child's Pose"
                _exercise2Minutes.value = "10"
                _hydrationGlasses.value = 6
                _otherObservations.value = ""
            }
        } catch (_: Exception) {}
    }

    fun onDateSelected(context: Context, value: String) {
        _dateText.value = value
        _editingRecordId.value = null
        _editingBackendId.value = 0
        try {
            val session = SessionManager.getInstance(context)
            val existing = session.getLifestyleForDate(value)
            if (existing != null) {
                _sleepHours.value = existing.sleepHours.coerceIn(0, 24)
                _stressLevel.value = existing.stressLevel.coerceIn(0, 5)
                applyStoredActivityFields(existing.activity, existing.activeMinutes)
                _hydrationGlasses.value = existing.hydration.coerceIn(0, 12)
                _otherObservations.value = existing.observations
                val cleanDate = if (value.contains("·")) value.substringBefore("·").trim() else value.trim()
                _uiEvent.tryEmit(LifestyleTrackingUiEvent.ShowToast("Loaded saved log for $cleanDate"))
            } else {
                _sleepHours.value = 7
                _stressLevel.value = 3
                _selectedActivity.value = "Walking"
                _activeMinutes.value = "25 minutes"
                _exercise1Name.value = "Gentle Pelvic Tilt"
                _exercise1Minutes.value = "15"
                _exercise2Name.value = "Child's Pose"
                _exercise2Minutes.value = "10"
                _hydrationGlasses.value = 6
                _otherObservations.value = ""
            }
        } catch (_: Exception) {}
    }

    fun onDateChange(value: String) {
        _dateText.value = value
    }

    fun onSleepHoursChange(value: Float) {
        _sleepHours.value = value.roundToInt().coerceIn(0, 24)
    }

    fun onSleepHoursChange(value: Int) {
        _sleepHours.value = value.coerceIn(0, 24)
    }

    fun onStressLevelChange(value: Float) {
        _stressLevel.value = value.roundToInt().coerceIn(0, 5)
    }

    fun onStressLevelChange(value: Int) {
        _stressLevel.value = value.coerceIn(0, 5)
    }

    fun onActivityChange(value: String) {
        _selectedActivity.value = normalizeActivityCategory(value)
        when (_selectedActivity.value) {
            "Breathing Exercises" -> if (_activeMinutes.value == "25 minutes" || _activeMinutes.value.isBlank()) {
                _activeMinutes.value = "10 minutes"
            }
            "Rest Day" -> if (_activeMinutes.value == "25 minutes") {
                _activeMinutes.value = "0 minutes"
            }
            "Workout / Exercise" -> syncWorkoutTotalDuration()
            else -> if (_activeMinutes.value == "0 minutes" || _activeMinutes.value.isBlank()) {
                _activeMinutes.value = "25 minutes"
            }
        }
    }

    fun onActiveMinutesChange(value: String) {
        _activeMinutes.value = value
    }

    fun onExercise1NameChange(value: String) {
        _exercise1Name.value = value
    }

    fun onExercise1MinutesChange(value: String) {
        _exercise1Minutes.value = value.filter { it.isDigit() }.take(3)
        syncWorkoutTotalDuration()
    }

    fun onExercise2NameChange(value: String) {
        _exercise2Name.value = value
    }

    fun onExercise2MinutesChange(value: String) {
        _exercise2Minutes.value = value.filter { it.isDigit() }.take(3)
        syncWorkoutTotalDuration()
    }

    private fun syncWorkoutTotalDuration() {
        val m1 = _exercise1Minutes.value.toIntOrNull() ?: 0
        val m2 = _exercise2Minutes.value.toIntOrNull() ?: 0
        if (m1 > 0 || m2 > 0) {
            _activeMinutes.value = "${m1 + m2} min (${m1}m + ${m2}m)"
        }
    }

    private fun applyStoredActivityFields(storedActivity: String, storedMinutes: String) {
        val parsed = parseActivityDetails(storedActivity, storedMinutes)
        _selectedActivity.value = parsed.category
        _activeMinutes.value = parsed.formattedMinutes
        _exercise1Name.value = parsed.exercise1Name
        _exercise1Minutes.value = parsed.exercise1Minutes
        _exercise2Name.value = parsed.exercise2Name
        _exercise2Minutes.value = parsed.exercise2Minutes
    }

    fun addHydration() {
        if (_hydrationGlasses.value < 12) {
            _hydrationGlasses.value += 1
        }
    }

    fun removeHydration() {
        if (_hydrationGlasses.value > 0) {
            _hydrationGlasses.value -= 1
        }
    }

    fun onOtherObservationsChange(value: String) {
        _otherObservations.value = value
    }

    fun formatSleepHours(hours: Int): String {
        val clamped = hours.coerceIn(0, 24)
        return if (clamped == 1) "1 hour" else "$clamped hours"
    }

    fun getStressDescription(level: Int): String {
        return when (level.coerceIn(0, 5)) {
            0 -> "Very Low"
            1 -> "Low"
            2 -> "Mild"
            3 -> "Moderate"
            4 -> "High"
            5 -> "Very High"
            else -> "Moderate"
        }
    }

    fun formatStressLevel(level: Int): String {
        val clamped = level.coerceIn(0, 5)
        val desc = getStressDescription(clamped)
        return "$clamped / 5 – $desc"
    }

    fun loadHistory(context: Context) {
        val session = try { SessionManager.getInstance(context) } catch (_: Exception) { null } ?: return
        val userId = session.getUserId()
        if (userId <= 0) {
            _isHistoryLoading.value = false
            _historyError.value = "Please log in to view synced lifestyle history."
            _historyRecords.value = emptyList()
            return
        }

        _isHistoryLoading.value = true
        _historyError.value = null
        _historyRecords.value = session.getAllLifestyleRecords()

        viewModelScope.launch {
            migratePendingLocalRecords(session, userId)
            val result = lifestyleRepository.getLifestyleHistory(userId)
            result.onSuccess { apiList ->
                val mapped = apiList.map { LifestyleRepository.toSessionRecord(it) }
                session.cacheSyncedLifestyleRecords(userId, mapped)
                _historyRecords.value = session.getAllLifestyleRecords()
                _historyError.value = null
            }.onFailure { err ->
                _historyRecords.value = session.getAllLifestyleRecords()
                _historyError.value = err.message ?: "Unable to fetch lifestyle history from server."
            }
            _isHistoryLoading.value = false
        }
    }

    private suspend fun migratePendingLocalRecords(session: SessionManager, userId: Int) {
        val pending = session.getUnsyncedLocalLifestyleRecords(userId)
        for (localRec in pending) {
            val dateKey = SessionManager.normalizeLifestyleDateKey(localRec.date)
            val deterministicClientId = "mig_${userId}_${dateKey}_${localRec.sleepHours}_${localRec.stressLevel}_${localRec.hydration}_${localRec.id.take(12)}"
            val res = lifestyleRepository.saveLifestyleRecord(
                userId = userId,
                recordDate = dateKey,
                sleepHours = localRec.sleepHours,
                stressLevel = localRec.stressLevel,
                activity = localRec.activity,
                activeMinutes = localRec.activeMinutes,
                hydrationGlasses = localRec.hydration,
                observations = localRec.observations,
                existingBackendId = null,
                clientRequestId = deterministicClientId
            )
            val savedApi = res.getOrNull()?.data
            if (res.isSuccess && savedApi != null) {
                session.markLocalLifestyleRecordSynced(
                    userId = userId,
                    localId = localRec.id,
                    syncedRecord = LifestyleRepository.toSessionRecord(savedApi)
                )
            }
        }
    }

    fun onSaveAndContinue(context: Context) {
        if (_isSaving.value) return
        val session = try { SessionManager.getInstance(context) } catch (_: Exception) { null } ?: return
        val userId = session.getUserId()
        if (userId <= 0) {
            _saveError.value = "Please log in before saving lifestyle logs."
            _uiEvent.tryEmit(LifestyleTrackingUiEvent.ShowToast("Please log in to save lifestyle records."))
            return
        }

        val sleepVal = _sleepHours.value
        val stressVal = _stressLevel.value
        val dateVal = _dateText.value
        val (activityVal, minutesVal) = buildPersistedActivityAndMinutes(
            selectedActivity = _selectedActivity.value,
            rawMinutes = _activeMinutes.value,
            ex1Name = _exercise1Name.value,
            ex1Min = _exercise1Minutes.value,
            ex2Name = _exercise2Name.value,
            ex2Min = _exercise2Minutes.value
        )
        val hydrationVal = _hydrationGlasses.value
        val obsVal = _otherObservations.value
        val activeEditLocalId = _editingRecordId.value
        val activeBackendId = _editingBackendId.value.takeIf { it > 0 }
        val reqId = if (activeBackendId == null) "app_${userId}_${UUID.randomUUID().toString().take(18)}" else null
        val cleanDate = if (dateVal.contains("·")) dateVal.substringBefore("·").trim() else dateVal.trim()

        _isSaving.value = true
        _saveError.value = null

        viewModelScope.launch {
            val result = lifestyleRepository.saveLifestyleRecord(
                userId = userId,
                recordDate = dateVal,
                sleepHours = sleepVal,
                stressLevel = stressVal,
                activity = activityVal,
                activeMinutes = minutesVal,
                hydrationGlasses = hydrationVal,
                observations = obsVal,
                existingBackendId = activeBackendId,
                clientRequestId = reqId
            )

            result.onSuccess { actionRes ->
                val savedApi = actionRes.data
                if (savedApi != null) {
                    val syncedRec = LifestyleRepository.toSessionRecord(savedApi)
                    if (activeEditLocalId != null) {
                        session.markLocalLifestyleRecordSynced(userId, activeEditLocalId, syncedRec)
                    } else {
                        session.saveLifestyleDetails(
                            sleepHours = syncedRec.sleepHours,
                            stressLevel = syncedRec.stressLevel,
                            activity = syncedRec.activity,
                            activeMinutes = syncedRec.activeMinutes,
                            hydration = syncedRec.hydration,
                            observations = syncedRec.observations,
                            date = syncedRec.date,
                            recordId = syncedRec.id,
                            preserveExistingOnDate = true,
                            backendId = syncedRec.backendId,
                            isSynced = true
                        )
                    }
                }
                _editingRecordId.value = null
                _editingBackendId.value = 0
                _saveError.value = null
                _isSaving.value = false

                val msg = if (activeBackendId != null) {
                    "Lifestyle log updated in database for $cleanDate!"
                } else {
                    "Lifestyle log saved to database for $cleanDate!"
                }
                _uiEvent.tryEmit(LifestyleTrackingUiEvent.ShowToast(msg))
                loadHistory(context)
            }.onFailure { err ->
                val errMsg = err.message ?: "Server save failed"
                // Safe offline fallback queue without claiming MySQL save succeeded
                if (activeBackendId == null && activeEditLocalId == null) {
                    session.saveLifestyleDetails(
                        sleepHours = sleepVal,
                        stressLevel = stressVal,
                        activity = activityVal,
                        activeMinutes = minutesVal,
                        hydration = hydrationVal,
                        observations = obsVal,
                        date = cleanDate,
                        preserveExistingOnDate = true,
                        backendId = 0,
                        isSynced = false
                    )
                    _historyRecords.value = session.getAllLifestyleRecords()
                }
                _saveError.value = "Could not save to server ($errMsg). Kept locally as pending sync—tap Retry Sync when connected."
                _isSaving.value = false
                _uiEvent.tryEmit(LifestyleTrackingUiEvent.ShowToast("Server sync failed: $errMsg"))
            }
        }
    }

    fun deleteRecord(context: Context, record: SessionManager.LifestyleRecord) {
        val session = try { SessionManager.getInstance(context) } catch (_: Exception) { null } ?: return
        val userId = session.getUserId()
        val cleanDate = if (record.date.contains("·")) record.date.substringBefore("·").trim() else record.date.trim()

        if (record.backendId > 0 && userId > 0) {
            viewModelScope.launch {
                val res = lifestyleRepository.deleteLifestyleRecord(record.backendId, userId)
                res.onSuccess {
                    session.deleteLifestyleRecordById(record.id, record.date)
                    if (_editingRecordId.value == record.id && record.id.isNotBlank()) {
                        _editingRecordId.value = null
                        _editingBackendId.value = 0
                    }
                    _uiEvent.tryEmit(LifestyleTrackingUiEvent.ShowToast("Deleted lifestyle record for $cleanDate"))
                    loadHistory(context)
                }.onFailure { err ->
                    _uiEvent.tryEmit(LifestyleTrackingUiEvent.ShowToast("Delete failed: ${err.message ?: "Server error"}"))
                }
            }
        } else {
            session.deleteLifestyleRecordById(record.id, record.date)
            if (_editingRecordId.value == record.id && record.id.isNotBlank()) {
                _editingRecordId.value = null
                _editingBackendId.value = 0
            }
            _historyRecords.value = session.getAllLifestyleRecords()
            _uiEvent.tryEmit(LifestyleTrackingUiEvent.ShowToast("Deleted local pending record for $cleanDate"))
        }
    }

    fun editRecord(context: Context, record: SessionManager.LifestyleRecord) {
        _dateText.value = record.date
        _sleepHours.value = record.sleepHours.coerceIn(0, 24)
        _stressLevel.value = record.stressLevel.coerceIn(0, 5)
        applyStoredActivityFields(record.activity, record.activeMinutes)
        _hydrationGlasses.value = record.hydration.coerceIn(0, 12)
        _otherObservations.value = record.observations
        _editingRecordId.value = record.id.ifBlank { SessionManager.normalizeLifestyleDateKey(record.date) }
        _editingBackendId.value = record.backendId
        _saveError.value = null
        val cleanDate = if (record.date.contains("·")) record.date.substringBefore("·").trim() else record.date.trim()
        _uiEvent.tryEmit(LifestyleTrackingUiEvent.ShowToast("Editing log for $cleanDate"))
    }

    fun cancelEdit() {
        _editingRecordId.value = null
        _editingBackendId.value = 0
        _saveError.value = null
    }

    fun onBackClicked() {
        _uiEvent.tryEmit(LifestyleTrackingUiEvent.NavigateBack)
    }

    data class ParsedLifestyleActivity(
        val category: String,
        val formattedMinutes: String,
        val exercise1Name: String,
        val exercise1Minutes: String,
        val exercise2Name: String,
        val exercise2Minutes: String
    )

    companion object {
        val ACTIVITY_OPTIONS: List<String> = listOf(
            "Walking",
            "Yoga",
            "Workout / Exercise",
            "Rest Day",
            "Breathing Exercises"
        )

        val GENTLE_EXERCISE_PRESETS: List<String> = listOf(
            "Pelvic Tilt",
            "Child's Pose",
            "Cat-Cow Stretch",
            "Butterfly Stretch",
            "Cobra Stretch",
            "Legs-Up-Wall"
        )

        fun normalizeActivityCategory(raw: String): String {
            val lower = raw.trim().lowercase(Locale.ENGLISH)
            return when {
                lower.startsWith("workout") || lower.contains("exercise:") -> "Workout / Exercise"
                lower.startsWith("rest") -> "Rest Day"
                lower.startsWith("breath") -> "Breathing Exercises"
                lower.startsWith("yoga") -> "Yoga"
                lower.startsWith("walk") -> "Walking"
                else -> raw.trim().ifBlank { "Walking" }
            }
        }

        fun buildPersistedActivityAndMinutes(
            selectedActivity: String,
            rawMinutes: String,
            ex1Name: String,
            ex1Min: String,
            ex2Name: String,
            ex2Min: String
        ): Pair<String, String> {
            val cat = normalizeActivityCategory(selectedActivity)
            if (cat != "Workout / Exercise") {
                val cleanMins = rawMinutes.trim().ifBlank {
                    when (cat) {
                        "Rest Day" -> "0 minutes"
                        "Breathing Exercises" -> "10 minutes"
                        else -> "25 minutes"
                    }
                }
                return cat.take(100) to cleanMins.take(50)
            }

            val e1 = ex1Name.trim().ifBlank { "Exercise 1" }
            val e2 = ex2Name.trim().ifBlank { "Exercise 2" }
            val m1 = ex1Min.filter { it.isDigit() }.toIntOrNull()?.coerceIn(1, 300) ?: 15
            val m2 = ex2Min.filter { it.isDigit() }.toIntOrNull()?.coerceIn(1, 300) ?: 10
            val total = m1 + m2
            val encodedActivity = "Workout / Exercise: $e1 (${m1}m) + $e2 (${m2}m)".take(100)
            val encodedMinutes = "$total min (${m1}m + ${m2}m)".take(50)
            return encodedActivity to encodedMinutes
        }

        fun parseActivityDetails(storedActivity: String, storedMinutes: String): ParsedLifestyleActivity {
            val category = normalizeActivityCategory(storedActivity)
            var e1 = "Gentle Pelvic Tilt"
            var m1 = "15"
            var e2 = "Child's Pose"
            var m2 = "10"

            if (category == "Workout / Exercise" && storedActivity.contains(":")) {
                val payload = storedActivity.substringAfter(":").trim()
                val parts = payload.split("+").map { it.trim() }.filter { it.isNotEmpty() }
                if (parts.isNotEmpty()) {
                    val match1 = Regex("""^(.*?)\s*\((\d+)m\)$""").find(parts[0])
                    if (match1 != null) {
                        e1 = match1.groupValues[1].trim().ifBlank { e1 }
                        m1 = match1.groupValues[2].trim().ifBlank { m1 }
                    } else {
                        e1 = parts[0]
                    }
                }
                if (parts.size >= 2) {
                    val match2 = Regex("""^(.*?)\s*\((\d+)m\)$""").find(parts[1])
                    if (match2 != null) {
                        e2 = match2.groupValues[1].trim().ifBlank { e2 }
                        m2 = match2.groupValues[2].trim().ifBlank { m2 }
                    } else {
                        e2 = parts[1]
                    }
                }
            } else if (category == "Workout / Exercise") {
                val minMatch = Regex("""(\d+)m\s*\+\s*(\d+)m""").find(storedMinutes)
                if (minMatch != null) {
                    m1 = minMatch.groupValues[1]
                    m2 = minMatch.groupValues[2]
                }
            }

            return ParsedLifestyleActivity(
                category = category,
                formattedMinutes = storedMinutes.ifBlank { "25 minutes" },
                exercise1Name = e1,
                exercise1Minutes = m1,
                exercise2Name = e2,
                exercise2Minutes = m2
            )
        }
    }
}
