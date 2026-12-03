package com.simats.enhancedcyclecareai.ui.screens.tracking.cycle

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.enhancedcyclecareai.data.model.CycleAddHistoricalRequest
import com.simats.enhancedcyclecareai.data.model.CycleRecord
import com.simats.enhancedcyclecareai.data.model.HistoricalSymptomItem
import com.simats.enhancedcyclecareai.data.repository.CycleRepository
import com.simats.enhancedcyclecareai.data.repository.ProfileRepository
import com.simats.enhancedcyclecareai.data.session.SessionManager
import com.simats.enhancedcyclecareai.domain.analysis.ProlongedCycleAlertLevel
import com.simats.enhancedcyclecareai.domain.analysis.ProlongedCycleEvaluator
import com.simats.enhancedcyclecareai.domain.analysis.ProlongedCycleStatus
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID
import java.util.concurrent.TimeUnit

sealed interface CycleTrackingUiEvent {
    data object NavigateBack : CycleTrackingUiEvent
    data object NavigateToSymptomTracking : CycleTrackingUiEvent
    data class ShowToast(val message: String) : CycleTrackingUiEvent
}

data class HistoricalSymptomDraft(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val date: String,
    val severity: String = "5", // 1 to 10
    val duration: String = "All day",
    val notes: String = ""
)

data class AddHistoricalCycleState(
    val isOpen: Boolean = false,
    val startDate: String = "",       // "yyyy-MM-dd"
    val endDate: String = "",         // "yyyy-MM-dd"
    val endDateUnknown: Boolean = false, // user does not remember end date
    val periodFlow: String = "Medium", // Light, Medium, Heavy
    val painLevel: String = "Mild",    // None, Mild, Moderate, Severe
    val symptoms: List<HistoricalSymptomDraft> = emptyList(),
    val notes: String = "",
    val isSaving: Boolean = false,
    val validationError: String? = null
)

class CycleTrackingViewModel(
    private val cycleRepository: CycleRepository = CycleRepository()
) : ViewModel() {

    private val profileRepository = ProfileRepository()
    private val calendar = Calendar.getInstance()
    private val apiDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH)
    private val displayMonthYearFormat = SimpleDateFormat("MMMM yyyy", Locale.ENGLISH)
    private val displayDayMonthFormat = SimpleDateFormat("d MMM", Locale.ENGLISH)

    private val _monthYearText = MutableStateFlow(displayMonthYearFormat.format(calendar.time))
    val monthYearText: StateFlow<String> = _monthYearText.asStateFlow()

    private val _daysInMonth = MutableStateFlow(calendar.getActualMaximum(Calendar.DAY_OF_MONTH))
    val daysInMonth: StateFlow<Int> = _daysInMonth.asStateFlow()

    private val _firstDayOffset = MutableStateFlow(getInitialOffset(calendar))
    val firstDayOffset: StateFlow<Int> = _firstDayOffset.asStateFlow()

    private var currentPeriodLength = 5
    private var profileBaselinePeriodStartDate: String? = null
    private var profileBaselineCycleLengthDays: Int = 28
    private var profileBaselinePeriodLengthDays: Int = 5

    private fun getInitialOffset(cal: Calendar): Int {
        val firstCal = cal.clone() as Calendar
        firstCal.set(Calendar.DAY_OF_MONTH, 1)
        val dow = firstCal.get(Calendar.DAY_OF_WEEK)
        return if (dow == Calendar.SUNDAY) 6 else dow - 2
    }

    fun onPreviousMonth() {
        calendar.add(Calendar.MONTH, -1)
        _selectedDay.value = null
        _selectedDateInfo.value = null
        updateCalendarView()
    }

    fun onNextMonth() {
        calendar.add(Calendar.MONTH, 1)
        _selectedDay.value = null
        _selectedDateInfo.value = null
        updateCalendarView()
    }

    fun onNavigateToToday() {
        val now = Calendar.getInstance()
        calendar.time = now.time
        updateCalendarView()
        onDateSelected(now.get(Calendar.DAY_OF_MONTH))
    }

    private fun updateCalendarView() {
        _monthYearText.value = displayMonthYearFormat.format(calendar.time)
        val maxDays = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
        _daysInMonth.value = maxDays
        _firstDayOffset.value = getInitialOffset(calendar)

        val todayCal = Calendar.getInstance()
        val isCurrentMonth = calendar.get(Calendar.YEAR) == todayCal.get(Calendar.YEAR) &&
                calendar.get(Calendar.MONTH) == todayCal.get(Calendar.MONTH)
        _todayDay.value = if (isCurrentMonth) todayCal.get(Calendar.DAY_OF_MONTH) else null

        calculateCycleStats(_cycleRecords.value, profileBaselineCycleLengthDays)
    }

    private val _currentCycleDay = MutableStateFlow(1)
    val currentCycleDay: StateFlow<Int> = _currentCycleDay.asStateFlow()

    private val _typicalCycleLength = MutableStateFlow(28)
    val typicalCycleLength: StateFlow<Int> = _typicalCycleLength.asStateFlow()

    private val _periodStartText = MutableStateFlow("Not recorded")
    val periodStartText: StateFlow<String> = _periodStartText.asStateFlow()

    private val _nextPeriodText = MutableStateFlow("Add records to estimate")
    val nextPeriodText: StateFlow<String> = _nextPeriodText.asStateFlow()

    private val _todayDay = MutableStateFlow<Int?>(
        Calendar.getInstance().get(Calendar.DAY_OF_MONTH)
    )
    val todayDay: StateFlow<Int?> = _todayDay.asStateFlow()

    private val _selectedDay = MutableStateFlow<Int?>(null)
    val selectedDay: StateFlow<Int?> = _selectedDay.asStateFlow()

    private val _selectedDateInfo = MutableStateFlow<String?>(null)
    val selectedDateInfo: StateFlow<String?> = _selectedDateInfo.asStateFlow()

    private val _periodDays = MutableStateFlow<Set<Int>>(emptySet())
    val periodDays: StateFlow<Set<Int>> = _periodDays.asStateFlow()

    private val _periodStartDays = MutableStateFlow<Set<Int>>(emptySet())
    val periodStartDays: StateFlow<Set<Int>> = _periodStartDays.asStateFlow()

    private val _prolongedDays = MutableStateFlow<Set<Int>>(emptySet())
    val prolongedDays: StateFlow<Set<Int>> = _prolongedDays.asStateFlow()

    private val _prolongedCycleStatus = MutableStateFlow(ProlongedCycleStatus())
    val prolongedCycleStatus: StateFlow<ProlongedCycleStatus> = _prolongedCycleStatus.asStateFlow()

    private val _activeCycleId = MutableStateFlow<Int?>(null)
    val activeCycleId: StateFlow<Int?> = _activeCycleId.asStateFlow()

    private val _hasActiveCycle = MutableStateFlow(false)
    val hasActiveCycle: StateFlow<Boolean> = _hasActiveCycle.asStateFlow()

    private val _cycleRecords = MutableStateFlow<List<CycleRecord>>(emptyList())
    val cycleRecords: StateFlow<List<CycleRecord>> = _cycleRecords.asStateFlow()

    private val _previousCycleRangeText = MutableStateFlow("No previous cycles recorded")
    val previousCycleRangeText: StateFlow<String> = _previousCycleRangeText.asStateFlow()

    private val _previousCycleLengthTag = MutableStateFlow("--")
    val previousCycleLengthTag: StateFlow<String> = _previousCycleLengthTag.asStateFlow()

    private val _previousPeriodDaysTag = MutableStateFlow("--")
    val previousPeriodDaysTag: StateFlow<String> = _previousPeriodDaysTag.asStateFlow()

    private val _measuredCycleLengthText = MutableStateFlow("Insufficient history (requires at least 2 completed intervals)")
    val measuredCycleLengthText: StateFlow<String> = _measuredCycleLengthText.asStateFlow()

    private val _historyIntervalCount = MutableStateFlow(0)
    val historyIntervalCount: StateFlow<Int> = _historyIntervalCount.asStateFlow()

    private val _isHistorySufficient = MutableStateFlow(false)
    val isHistorySufficient: StateFlow<Boolean> = _isHistorySufficient.asStateFlow()

    private val _historicalCycles = MutableStateFlow<List<CycleRecord>>(emptyList())
    val historicalCycles: StateFlow<List<CycleRecord>> = _historicalCycles.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _selectedTab = MutableStateFlow("Track")
    val selectedTab: StateFlow<String> = _selectedTab.asStateFlow()

    private val _uiEvent = MutableSharedFlow<CycleTrackingUiEvent>()
    val uiEvent: SharedFlow<CycleTrackingUiEvent> = _uiEvent.asSharedFlow()

    // ─────────────────────────────────────────────────────────────
    // Historical Cycle Add State
    // ─────────────────────────────────────────────────────────────
    private val _addHistoricalState = MutableStateFlow(AddHistoricalCycleState())
    val addHistoricalState: StateFlow<AddHistoricalCycleState> = _addHistoricalState.asStateFlow()

    fun onDateSelected(day: Int) {
        _selectedDay.value = day
        val isPeriodDay = _periodDays.value.contains(day)
        val isProlonged = _prolongedDays.value.contains(day)
        val monthStr = displayMonthYearFormat.format(calendar.time)
        _selectedDateInfo.value = when {
            isPeriodDay && isProlonged -> "$day $monthStr • Recorded period (60+ day cycle active)"
            isPeriodDay -> "$day $monthStr • Recorded period"
            isProlonged -> {
                val days = _prolongedCycleStatus.value.daysSinceLastStart
                "$day $monthStr • Red alert ($days days since last period started)"
            }
            else -> "$day $monthStr • No period recorded"
        }
    }

    /**
     * Loads the signed-in user's actual cycle records from the backend database.
     * When no database records exist yet, uses Health Profile values as an initial baseline estimate
     * without creating fake database records.
     */
    fun loadCycleData(context: Context? = null) {
        val userId = try {
            SessionManager.getInstance(context).getUserId()
        } catch (_: Exception) {
            -1
        }

        if (userId <= 0) {
            viewModelScope.launch {
                _uiEvent.emit(CycleTrackingUiEvent.ShowToast("Please log in to view and track your cycles."))
            }
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            val profileRes = profileRepository.fetchProfile(userId)
            val cycleRes = cycleRepository.getCycleHistory(userId)
            _isLoading.value = false

            val session = SessionManager.getInstance(context)
            val profileData = profileRes.getOrNull()?.profile
            val profilePeriod = session.getMostRecentPeriod() ?: profileData?.mostRecentPeriod
            val profilePeriodLength = session.getPeriodLength() ?: profileData?.periodLength
            val profileTypicalCycle = session.getTypicalCycleLength() ?: profileData?.cycleLength

            val typicalCycleDays = parsePeriodLength(profileTypicalCycle) ?: 28
            currentPeriodLength = parsePeriodLength(profilePeriodLength) ?: 5
            profileBaselinePeriodStartDate = profilePeriod
            profileBaselineCycleLengthDays = typicalCycleDays
            profileBaselinePeriodLengthDays = currentPeriodLength
            _typicalCycleLength.value = typicalCycleDays

            val realCycles = cycleRes.getOrNull() ?: emptyList()

            if (realCycles.isNotEmpty()) {
                val sortedRecords = realCycles.sortedByDescending { it.periodStartDate }
                _cycleRecords.value = sortedRecords
                calculateCycleStats(sortedRecords, typicalCycleDays)
            } else {
                _cycleRecords.value = emptyList()
                calculateCycleStats(emptyList(), typicalCycleDays)
            }
        }
    }

    private fun parsePeriodLength(lengthStr: String?): Int? {
        if (lengthStr.isNullOrBlank()) return null
        val digits = lengthStr.filter { it.isDigit() }
        return digits.toIntOrNull()
    }

    private fun parseAnyDateToApiFormat(dateStr: String): String? {
        val formats = arrayOf(
            SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH),
            SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH),
            SimpleDateFormat("d MMM yyyy", Locale.ENGLISH),
            SimpleDateFormat("MMM d, yyyy", Locale.ENGLISH),
            SimpleDateFormat("dd/MM/yyyy", Locale.ENGLISH),
            SimpleDateFormat("MM/dd/yyyy", Locale.ENGLISH)
        )
        for (fmt in formats) {
            try {
                val d = fmt.parse(dateStr)
                if (d != null) {
                    return apiDateFormat.format(d)
                }
            } catch (_: Exception) {}
        }
        return null
    }

    fun onStartPeriod(context: Context? = null) {
        if (_isLoading.value) return

        val userId = try {
            SessionManager.getInstance(context).getUserId()
        } catch (_: Exception) {
            -1
        }

        if (userId <= 0) {
            viewModelScope.launch {
                _uiEvent.emit(CycleTrackingUiEvent.ShowToast("Please log in to start a cycle."))
            }
            return
        }

        // Start period ALWAYS uses today's actual current system date
        val todayActual = Date()
        val startDateStr = apiDateFormat.format(todayActual)
        val formattedDisplayDate = displayDayMonthFormat.format(todayActual)

        viewModelScope.launch {
            _isLoading.value = true
            try {
                SessionManager.getInstance(context).saveMostRecentPeriod(formattedDisplayDate)
            } catch (_: Exception) {}

            val result = cycleRepository.startCycle(userId, startDateStr)
            _isLoading.value = false

            result.onSuccess {
                _uiEvent.emit(CycleTrackingUiEvent.ShowToast("Period started successfully on $formattedDisplayDate!"))
                loadCycleData(context)
            }.onFailure { error ->
                _uiEvent.emit(CycleTrackingUiEvent.ShowToast(error.message ?: "Failed to start period"))
            }
        }
    }

    fun onEndPeriod(context: Context? = null) {
        if (_isLoading.value) return

        val userId = try {
            SessionManager.getInstance(context).getUserId()
        } catch (_: Exception) {
            -1
        }

        if (userId <= 0) {
            viewModelScope.launch {
                _uiEvent.emit(CycleTrackingUiEvent.ShowToast("Please log in to end a cycle."))
            }
            return
        }

        val activeCycleId = _activeCycleId.value
        if (activeCycleId == null || activeCycleId <= 0) {
            viewModelScope.launch {
                _uiEvent.emit(CycleTrackingUiEvent.ShowToast("No active period to end. Start a period first."))
            }
            return
        }

        // End period ALWAYS uses today's actual current system date
        val todayActual = Date()
        val endDateStr = apiDateFormat.format(todayActual)
        val formattedDisplayDate = displayDayMonthFormat.format(todayActual)

        viewModelScope.launch {
            _isLoading.value = true
            val result = cycleRepository.endCycle(userId, activeCycleId, endDateStr)
            _isLoading.value = false

            result.onSuccess {
                _uiEvent.emit(CycleTrackingUiEvent.ShowToast("Period ended successfully on $formattedDisplayDate!"))
                loadCycleData(context)
            }.onFailure { error ->
                _uiEvent.emit(CycleTrackingUiEvent.ShowToast(error.message ?: "Failed to end period"))
            }
        }
    }

    private val _selectedRecordForDelete = MutableStateFlow<CycleRecord?>(null)
    val selectedRecordForDelete: StateFlow<CycleRecord?> = _selectedRecordForDelete.asStateFlow()

    private val _isDeletingRecord = MutableStateFlow(false)
    val isDeletingRecord: StateFlow<Boolean> = _isDeletingRecord.asStateFlow()

    fun onDeleteRecordClicked(record: CycleRecord) {
        _selectedRecordForDelete.value = record
    }

    fun onDismissDeleteDialog() {
        _selectedRecordForDelete.value = null
    }

    fun onConfirmDeleteRecord(context: Context? = null) {
        val record = _selectedRecordForDelete.value ?: return
        val userId = try {
            SessionManager.getInstance(context).getUserId()
        } catch (_: Exception) {
            -1
        }

        if (userId <= 0) {
            viewModelScope.launch {
                _uiEvent.emit(CycleTrackingUiEvent.ShowToast("Please log in to delete a record."))
            }
            return
        }

        viewModelScope.launch {
            _isDeletingRecord.value = true
            val res = cycleRepository.deleteCycle(userId, record.id)
            _isDeletingRecord.value = false
            _selectedRecordForDelete.value = null

            res.onSuccess { response ->
                _uiEvent.emit(CycleTrackingUiEvent.ShowToast(response.message.ifBlank { "Cycle record #${record.id} deleted successfully" }))
                loadCycleData(context)
            }.onFailure { error ->
                _uiEvent.emit(CycleTrackingUiEvent.ShowToast(error.message ?: "Failed to delete cycle record"))
            }
        }
    }

    fun onAddRecord() {
        onOpenAddRecordDialog()
    }

    fun onBackClicked() {
        viewModelScope.launch {
            _uiEvent.emit(CycleTrackingUiEvent.NavigateBack)
        }
    }

    // ─────────────────────────────────────────────────────────────
    // Historical Cycle Dialog Controls
    // ─────────────────────────────────────────────────────────────

    fun onOpenAddRecordDialog() {
        val todayStr = apiDateFormat.format(Date())
        _addHistoricalState.value = AddHistoricalCycleState(
            isOpen = true,
            startDate = todayStr,
            endDate = todayStr,
            endDateUnknown = false,
            periodFlow = "Medium",
            painLevel = "Mild",
            symptoms = emptyList(),
            notes = "",
            isSaving = false,
            validationError = null
        )
    }

    fun onCloseAddRecordDialog() {
        _addHistoricalState.value = _addHistoricalState.value.copy(isOpen = false, validationError = null)
    }

    fun onToggleEndDateUnknown(unknown: Boolean) {
        _addHistoricalState.value = _addHistoricalState.value.copy(
            endDateUnknown = unknown,
            endDate = if (unknown) "" else _addHistoricalState.value.endDate,
            validationError = null
        )
    }

    fun onUpdateHistoricalStartDate(date: String) {
        _addHistoricalState.value = _addHistoricalState.value.copy(
            startDate = date,
            validationError = null
        )
    }

    fun onUpdateHistoricalEndDate(date: String) {
        _addHistoricalState.value = _addHistoricalState.value.copy(
            endDate = date,
            validationError = null
        )
    }

    fun onUpdateHistoricalFlow(flow: String) {
        _addHistoricalState.value = _addHistoricalState.value.copy(periodFlow = flow)
    }

    fun onUpdateHistoricalPain(pain: String) {
        _addHistoricalState.value = _addHistoricalState.value.copy(painLevel = pain)
    }

    fun onUpdateHistoricalNotes(notes: String) {
        _addHistoricalState.value = _addHistoricalState.value.copy(notes = notes)
    }

    fun onAddHistoricalSymptom(name: String, date: String? = null, severity: String = "5", duration: String = "All day", notes: String = "") {
        val currentList = _addHistoricalState.value.symptoms.toMutableList()
        val symptomDate = date ?: _addHistoricalState.value.startDate.ifBlank { apiDateFormat.format(Date()) }
        currentList.add(HistoricalSymptomDraft(name = name, date = symptomDate, severity = severity, duration = duration, notes = notes))
        _addHistoricalState.value = _addHistoricalState.value.copy(symptoms = currentList)
    }

    fun onRemoveHistoricalSymptom(index: Int) {
        val currentList = _addHistoricalState.value.symptoms.toMutableList()
        if (index in currentList.indices) {
            currentList.removeAt(index)
            _addHistoricalState.value = _addHistoricalState.value.copy(symptoms = currentList)
        }
    }

    fun onUpdateHistoricalSymptom(index: Int, draft: HistoricalSymptomDraft) {
        val currentList = _addHistoricalState.value.symptoms.toMutableList()
        if (index in currentList.indices) {
            currentList[index] = draft
            _addHistoricalState.value = _addHistoricalState.value.copy(symptoms = currentList)
        }
    }

    fun onSaveHistoricalRecord(context: Context? = null) {
        val currentState = _addHistoricalState.value
        val userId = try {
            SessionManager.getInstance(context).getUserId()
        } catch (_: Exception) {
            -1
        }

        if (userId <= 0) {
            _addHistoricalState.value = currentState.copy(validationError = "Please log in to save a cycle record.")
            return
        }

        if (currentState.startDate.isBlank()) {
            _addHistoricalState.value = currentState.copy(validationError = "Please select a period start date.")
            return
        }

        val finalEndDate = if (currentState.endDateUnknown || currentState.endDate.isBlank()) {
            null
        } else {
            currentState.endDate
        }

        if (finalEndDate != null) {
            try {
                val startD = apiDateFormat.parse(currentState.startDate)
                val endD = apiDateFormat.parse(finalEndDate)
                if (startD != null && endD != null && endD.before(startD)) {
                    _addHistoricalState.value = currentState.copy(validationError = "Period end date cannot be earlier than start date.")
                    return
                }
            } catch (_: Exception) {
                _addHistoricalState.value = currentState.copy(validationError = "Invalid date format. Use YYYY-MM-DD.")
                return
            }
        }

        viewModelScope.launch {
            _addHistoricalState.value = currentState.copy(isSaving = true, validationError = null)

            val req = CycleAddHistoricalRequest(
                userId = userId,
                periodStartDate = currentState.startDate,
                periodEndDate = finalEndDate,
                periodFlow = currentState.periodFlow,
                painLevel = currentState.painLevel,
                notes = currentState.notes.ifBlank { null },
                symptoms = currentState.symptoms.map { s ->
                    HistoricalSymptomItem(
                        symptomName = s.name,
                        symptomDate = s.date,
                        severity = s.severity,
                        duration = s.duration,
                        notes = s.notes.ifBlank { null }
                    )
                }
            )

            val result = cycleRepository.addHistoricalCycle(req)
            if (result.isSuccess) {
                _addHistoricalState.value = AddHistoricalCycleState(isOpen = false)
                _uiEvent.emit(CycleTrackingUiEvent.ShowToast("Historical cycle recorded successfully!"))
                loadCycleData(context)
            } else {
                val err = result.exceptionOrNull()?.message ?: "Failed to save cycle record"
                _addHistoricalState.value = currentState.copy(isSaving = false, validationError = err)
                _uiEvent.emit(CycleTrackingUiEvent.ShowToast(err))
            }
        }
    }

    private fun getSelectedDateString(): String {
        val targetCal = calendar.clone() as Calendar
        val day = _selectedDay.value ?: _todayDay.value ?: calendar.get(Calendar.DAY_OF_MONTH)
        targetCal.set(Calendar.DAY_OF_MONTH, day)
        return apiDateFormat.format(targetCal.time)
    }

    private fun calculateCycleStats(records: List<CycleRecord>, fallbackCycleLength: Int = 28) {
        _typicalCycleLength.value = fallbackCycleLength

        // Compute prolonged-cycle status strictly from actual recorded periodStartDate (never endDate or predictions)
        val prolongedStatus = ProlongedCycleEvaluator.evaluate(
            records = records,
            profileFallbackStartDate = profileBaselinePeriodStartDate
        )
        _prolongedCycleStatus.value = prolongedStatus
        _prolongedDays.value = ProlongedCycleEvaluator.computeProlongedHighlightDaysForMonth(
            status = prolongedStatus,
            displayedYear = calendar.get(Calendar.YEAR),
            displayedMonth = calendar.get(Calendar.MONTH)
        )

        if (records.isEmpty()) {
            _activeCycleId.value = null
            _hasActiveCycle.value = false
            _previousCycleRangeText.value = "No previous cycles recorded"
            _previousCycleLengthTag.value = "--"
            _previousPeriodDaysTag.value = "--"
            _historyIntervalCount.value = 0
            _isHistorySufficient.value = false
            _historicalCycles.value = emptyList()

            val baselinePeriod = profileBaselinePeriodStartDate
            if (!baselinePeriod.isNullOrBlank()) {
                val parsedDateStr = parseAnyDateToApiFormat(baselinePeriod)
                if (parsedDateStr != null) {
                    try {
                        val startDate = apiDateFormat.parse(parsedDateStr)
                        if (startDate != null) {
                            _periodStartText.value = displayDayMonthFormat.format(startDate)
                            _currentCycleDay.value = prolongedStatus.currentCycleDay

                            val nextPeriodCal = Calendar.getInstance().apply {
                                time = startDate
                                add(Calendar.DAY_OF_MONTH, fallbackCycleLength)
                            }
                            _nextPeriodText.value = "${displayDayMonthFormat.format(nextPeriodCal.time)} (Estimated)"
                            _measuredCycleLengthText.value = "Using profile baseline ($fallbackCycleLength days)"

                            // Highlight profile baseline bleeding days on calendar if viewing that month
                            val currentMonthYear = displayMonthYearFormat.format(calendar.time)
                            val calStart = Calendar.getInstance().apply { time = startDate }
                            val periodStartDaysSet = mutableSetOf<Int>()
                            val periodDaysSet = mutableSetOf<Int>()

                            if (displayMonthYearFormat.format(calStart.time) == currentMonthYear) {
                                periodStartDaysSet.add(calStart.get(Calendar.DAY_OF_MONTH))
                            }

                            val calIterate = calStart.clone() as Calendar
                            for (i in 0 until currentPeriodLength) {
                                if (displayMonthYearFormat.format(calIterate.time) == currentMonthYear) {
                                    periodDaysSet.add(calIterate.get(Calendar.DAY_OF_MONTH))
                                }
                                calIterate.add(Calendar.DAY_OF_MONTH, 1)
                            }

                            _periodStartDays.value = periodStartDaysSet
                            _periodDays.value = periodDaysSet
                            return
                        }
                    } catch (_: Exception) {}
                }
            }

            _periodDays.value = emptySet()
            _periodStartDays.value = emptySet()
            _periodStartText.value = "Not recorded"
            _nextPeriodText.value = "Add records to estimate"
            _currentCycleDay.value = 1
            _measuredCycleLengthText.value = "Insufficient history (requires at least 2 completed intervals)"
            return
        }

        val active = records.firstOrNull { it.periodEndDate == null }
        _activeCycleId.value = active?.id
        _hasActiveCycle.value = active != null

        val latestRecord = records.first()

        try {
            val startDate = apiDateFormat.parse(latestRecord.periodStartDate)
            if (startDate != null) {
                _periodStartText.value = displayDayMonthFormat.format(startDate)
                _currentCycleDay.value = prolongedStatus.currentCycleDay
            }
        } catch (_: Exception) {}

        val periodDaysSet = mutableSetOf<Int>()
        val periodStartDaysSet = mutableSetOf<Int>()
        val currentMonthYear = displayMonthYearFormat.format(calendar.time)

        for (record in records) {
            try {
                val start = apiDateFormat.parse(record.periodStartDate) ?: continue
                val calStart = Calendar.getInstance().apply { time = start }

                if (displayMonthYearFormat.format(calStart.time) == currentMonthYear) {
                    periodStartDaysSet.add(calStart.get(Calendar.DAY_OF_MONTH))
                }

                val end = if (record.periodEndDate != null) {
                    apiDateFormat.parse(record.periodEndDate)
                } else {
                    Date(start.time + TimeUnit.DAYS.toMillis((currentPeriodLength - 1).toLong()))
                }

                if (end != null) {
                    val calEnd = Calendar.getInstance().apply { time = end }
                    val iterateCal = calStart.clone() as Calendar

                    while (!iterateCal.after(calEnd)) {
                        if (displayMonthYearFormat.format(iterateCal.time) == currentMonthYear) {
                            periodDaysSet.add(iterateCal.get(Calendar.DAY_OF_MONTH))
                        }
                        iterateCal.add(Calendar.DAY_OF_MONTH, 1)
                    }
                }
            } catch (_: Exception) {}
        }
        _periodDays.value = periodDaysSet
        _periodStartDays.value = periodStartDaysSet

        // Consecutive start date differences (actual measured intervals)
        val cycleLengths = mutableListOf<Int>()
        for (i in 0 until records.size - 1) {
            try {
                val currentStart = apiDateFormat.parse(records[i].periodStartDate)
                val previousStart = apiDateFormat.parse(records[i + 1].periodStartDate)
                if (currentStart != null && previousStart != null) {
                    val diff = TimeUnit.MILLISECONDS.toDays(currentStart.time - previousStart.time).toInt()
                    if (diff in 15..180) {
                        cycleLengths.add(diff)
                    }
                }
            } catch (_: Exception) {}
        }

        val intervalCount = cycleLengths.size
        _historyIntervalCount.value = intervalCount
        val hasSufficientHistory = intervalCount >= 2
        _isHistorySufficient.value = hasSufficientHistory

        val effectiveCycleLength: Int
        if (hasSufficientHistory) {
            val avg = cycleLengths.average().toInt()
            effectiveCycleLength = avg
            _measuredCycleLengthText.value = "$avg days (average of $intervalCount intervals)"
        } else if (intervalCount == 1) {
            effectiveCycleLength = cycleLengths.first()
            _measuredCycleLengthText.value = "${cycleLengths.first()} days (1 interval · requires 2+ for measured average)"
        } else {
            effectiveCycleLength = fallbackCycleLength
            _measuredCycleLengthText.value = "Insufficient history (requires at least 2 completed intervals)"
        }

        // Predicted next period start date (estimate only, never written to DB)
        try {
            val latestStart = apiDateFormat.parse(latestRecord.periodStartDate)
            if (latestStart != null) {
                val nextPeriodCal = Calendar.getInstance().apply {
                    time = latestStart
                    add(Calendar.DAY_OF_MONTH, effectiveCycleLength)
                }
                val label = if (hasSufficientHistory) " (Estimated)" else " (Estimated · profile baseline)"
                _nextPeriodText.value = "${displayDayMonthFormat.format(nextPeriodCal.time)}$label"
            }
        } catch (_: Exception) {}

        // Historical completed cycles list (all recorded cycles except active, or all cycles if multiple)
        val completedCycles = records.filter { it.periodEndDate != null || it.id != latestRecord.id }
        _historicalCycles.value = if (completedCycles.isNotEmpty()) completedCycles else records

        if (completedCycles.isNotEmpty()) {
            val prev = completedCycles.first()
            try {
                val prevStart = apiDateFormat.parse(prev.periodStartDate)
                val prevEnd = if (prev.periodEndDate != null) apiDateFormat.parse(prev.periodEndDate) else null
                if (prevStart != null) {
                    val rangeStr = if (prevEnd != null) {
                        "${displayDayMonthFormat.format(prevStart)} - ${displayDayMonthFormat.format(prevEnd)}"
                    } else {
                        "${displayDayMonthFormat.format(prevStart)} (End date unrecorded)"
                    }
                    _previousCycleRangeText.value = rangeStr

                    if (prevEnd != null) {
                        val periodDaysCount = TimeUnit.MILLISECONDS.toDays(prevEnd.time - prevStart.time).toInt() + 1
                        _previousPeriodDaysTag.value = "$periodDaysCount-period days"
                    } else {
                        _previousPeriodDaysTag.value = "Incomplete period"
                    }

                    val cycleLen = cycleLengths.firstOrNull() ?: effectiveCycleLength
                    _previousCycleLengthTag.value = "$cycleLen-day cycle"
                }
            } catch (_: Exception) {}
        } else {
            _previousCycleRangeText.value = "No previous cycles recorded"
            _previousCycleLengthTag.value = "--"
            _previousPeriodDaysTag.value = "--"
        }
    }
}
