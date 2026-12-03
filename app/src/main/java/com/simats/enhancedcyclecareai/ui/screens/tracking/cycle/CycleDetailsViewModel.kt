package com.simats.enhancedcyclecareai.ui.screens.tracking.cycle

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.enhancedcyclecareai.data.model.CycleRecord
import com.simats.enhancedcyclecareai.data.model.SymptomRecord
import com.simats.enhancedcyclecareai.data.repository.CycleRepository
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
import java.util.concurrent.TimeUnit

sealed interface CycleDetailsUiEvent {
    data object NavigateBack : CycleDetailsUiEvent
    data object NavigateToCycleTracking : CycleDetailsUiEvent
    data class ShowToast(val message: String) : CycleDetailsUiEvent
}

data class HistoryItem(
    val id: Int,
    val dateRange: String,
    val fullDateRangeWithYear: String,
    val periodInfo: String,
    val durationTag: String,
    val startDate: String,
    val endDate: String?,
    val flow: String? = null,
    val pain: String? = null,
    val notes: String? = null,
    val symptoms: List<SymptomRecord> = emptyList()
)

data class CycleGraphPoint(
    val label: String,
    val fullDate: String,
    val cycleLength: Int
)

data class DurationBarPoint(
    val label: String,
    val fullDate: String,
    val durationDays: Int,
    val isLatest: Boolean = false
)

data class CycleDetailsUiState(
    val subtitle: String = "CYCLE HISTORY • OVERVIEW",
    val title: String = "Cycle summary & analytics",
    val timeRangeOptions: List<String> = listOf("3 months", "6 months", "1 year"),
    val selectedTimeRange: String = "6 months",
    val description: String = "Recorded cycles ending within the selected window. Only your saved records are included.",
    val averageCycleValue: String = "--",
    val averageCycleLabel: String = "Average cycle length",
    val variationValue: String = "--",
    val variationLabel: String = "Cycle variation",
    val variationSub: String = "Longest minus shortest",
    val cycleLengthTitle: String = "Cycle length",
    val cycleLengthSubtitle: String = "Days between period start dates",
    val recordedLengthsText: String = "No completed cycles recorded yet",
    val periodDurationTitle: String = "Period duration",
    val periodDurationSubtitle: String = "Bleeding days in each recorded period",
    val medianDurationText: String = "Typical duration requires completed period records.",
    val lastRecordedTag: String = "No recorded periods",
    val standoutTitle: String = "What stands out",
    val standoutBullet1: String = "Record periods consistently to view your average cycle length.",
    val standoutBullet2: String = "Small cycle shifts are normal; consult a physician for persistent irregularities.",
    val currentCycleLengthText: String = "",
    val prolongedCycleStatus: ProlongedCycleStatus = ProlongedCycleStatus(),
    val historyItems: List<HistoryItem> = emptyList(),
    val allHistoryItems: List<HistoryItem> = emptyList(),
    val cycleDataPoints: List<CycleGraphPoint> = emptyList(),
    val durationDataPoints: List<DurationBarPoint> = emptyList(),
    val footerDisclaimer: String = "These summaries describe your recorded dates in plain terms and do not predict or diagnose medical conditions."
)

class CycleDetailsViewModel(
    private val cycleRepository: CycleRepository = CycleRepository()
) : ViewModel() {

    private val apiDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH)
    private val displayFormat = SimpleDateFormat("d MMM", Locale.ENGLISH)
    private val fullDisplayFormat = SimpleDateFormat("d MMM yyyy", Locale.ENGLISH)

    private val _uiState = MutableStateFlow(CycleDetailsUiState())
    val uiState: StateFlow<CycleDetailsUiState> = _uiState.asStateFlow()

    private val _rawRecords = MutableStateFlow<List<CycleRecord>>(emptyList())

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _selectedTab = MutableStateFlow("Progress")
    val selectedTab: StateFlow<String> = _selectedTab.asStateFlow()

    private val _selectedRecordForDetails = MutableStateFlow<HistoryItem?>(null)
    val selectedRecordForDetails: StateFlow<HistoryItem?> = _selectedRecordForDetails.asStateFlow()

    private val _selectedRecordForDelete = MutableStateFlow<HistoryItem?>(null)
    val selectedRecordForDelete: StateFlow<HistoryItem?> = _selectedRecordForDelete.asStateFlow()

    private val _isDeleting = MutableStateFlow(false)
    val isDeleting: StateFlow<Boolean> = _isDeleting.asStateFlow()

    private val _showFullHistory = MutableStateFlow(false)
    val showFullHistory: StateFlow<Boolean> = _showFullHistory.asStateFlow()

    private val _uiEvent = MutableSharedFlow<CycleDetailsUiEvent>()
    val uiEvent: SharedFlow<CycleDetailsUiEvent> = _uiEvent.asSharedFlow()

    fun loadCycleDetails(context: Context? = null) {
        val userId = try {
            SessionManager.getInstance(context).getUserId()
        } catch (_: Exception) {
            -1
        }

        if (userId <= 0) {
            _uiState.value = _uiState.value.copy(
                description = "Please log in to view your cycle history and analytics.",
                historyItems = emptyList(),
                allHistoryItems = emptyList()
            )
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            val result = cycleRepository.getCycleHistory(userId)
            _isLoading.value = false

            result.onSuccess { records ->
                _rawRecords.value = records
                applyCalculations(records, _uiState.value.selectedTimeRange)
            }.onFailure { error ->
                _uiEvent.emit(CycleDetailsUiEvent.ShowToast(error.message ?: "Failed to load cycle history"))
            }
        }
    }

    fun onBackClicked() {
        viewModelScope.launch {
            _uiEvent.emit(CycleDetailsUiEvent.NavigateBack)
        }
    }

    fun onTimeRangeSelected(range: String) {
        _uiState.value = _uiState.value.copy(selectedTimeRange = range)
        applyCalculations(_rawRecords.value, range)
        viewModelScope.launch {
            _uiEvent.emit(CycleDetailsUiEvent.ShowToast("Filtered for $range"))
        }
    }

    fun onTabSelected(tab: String) {
        _selectedTab.value = tab
    }

    fun onViewRecordDetails(item: HistoryItem) {
        _selectedRecordForDetails.value = item
    }

    fun onDismissRecordDetails() {
        _selectedRecordForDetails.value = null
    }

    fun onDeleteRecordClicked(item: HistoryItem) {
        _selectedRecordForDelete.value = item
    }

    fun onDismissDeleteDialog() {
        _selectedRecordForDelete.value = null
    }

    fun onViewAllClicked() {
        _showFullHistory.value = true
    }

    fun onDismissFullHistory() {
        _showFullHistory.value = false
    }

    fun onNavigateToCycleTrackingClicked() {
        viewModelScope.launch {
            _uiEvent.emit(CycleDetailsUiEvent.NavigateToCycleTracking)
        }
    }

    fun onConfirmDelete(context: Context) {
        val itemToDelete = _selectedRecordForDelete.value ?: return
        val userId = try {
            SessionManager.getInstance(context).getUserId()
        } catch (_: Exception) {
            -1
        }

        if (userId <= 0) {
            viewModelScope.launch {
                _uiEvent.emit(CycleDetailsUiEvent.ShowToast("Please log in to delete a record."))
            }
            return
        }

        viewModelScope.launch {
            _isDeleting.value = true
            val res = cycleRepository.deleteCycle(userId, itemToDelete.id)
            _isDeleting.value = false
            _selectedRecordForDelete.value = null

            res.onSuccess { response ->
                _uiEvent.emit(
                    CycleDetailsUiEvent.ShowToast(
                        response.message.ifBlank { "Cycle record #${itemToDelete.id} deleted successfully" }
                    )
                )
                // Automatically refresh history and recalculate analytics!
                loadCycleDetails(context)
            }.onFailure { error ->
                _uiEvent.emit(
                    CycleDetailsUiEvent.ShowToast(error.message ?: "Failed to delete cycle record")
                )
            }
        }
    }

    private fun buildHistoryItem(
        record: CycleRecord,
        cycleLength: Int?,
        isLatestOverallRecord: Boolean = true
    ): HistoryItem {
        val s = try { apiDateFormat.parse(record.periodStartDate) } catch (_: Exception) { null }
        val startFormatted = if (s != null) displayFormat.format(s) else record.periodStartDate
        val startWithYear = if (s != null) fullDisplayFormat.format(s) else record.periodStartDate

        val hasEndDate = !record.periodEndDate.isNullOrBlank()
        val endFormatted = if (hasEndDate) {
            val e = try { apiDateFormat.parse(record.periodEndDate!!) } catch (_: Exception) { null }
            if (e != null) displayFormat.format(e) else record.periodEndDate!!
        } else if (isLatestOverallRecord) {
            "Ongoing"
        } else {
            "Completed"
        }

        val endWithYear = if (hasEndDate) {
            val e = try { apiDateFormat.parse(record.periodEndDate!!) } catch (_: Exception) { null }
            if (e != null) fullDisplayFormat.format(e) else record.periodEndDate
        } else null

        val dateRange = "$startFormatted → $endFormatted"
        val fullRangeWithYear = if (endWithYear != null) {
            "$startWithYear – $endWithYear"
        } else if (isLatestOverallRecord) {
            "Started $startWithYear (Current active period)"
        } else {
            "$startWithYear (Completed historical cycle)"
        }

        val durationDays = if (hasEndDate) {
            val sDate = try { apiDateFormat.parse(record.periodStartDate) } catch (_: Exception) { null }
            val eDate = try { apiDateFormat.parse(record.periodEndDate!!) } catch (_: Exception) { null }
            if (sDate != null && eDate != null && !eDate.before(sDate)) {
                "${TimeUnit.MILLISECONDS.toDays(eDate.time - sDate.time) + 1} days"
            } else "Recorded"
        } else if (isLatestOverallRecord) {
            "Current active period"
        } else {
            "Completed (end date unrecorded)"
        }
        val periodInfo = "Period duration: $durationDays"

        val cycleTag = if (cycleLength != null && cycleLength in 15..180) {
            "$cycleLength days"
        } else {
            durationDays
        }

        return HistoryItem(
            id = record.id,
            dateRange = dateRange,
            fullDateRangeWithYear = fullRangeWithYear,
            periodInfo = periodInfo,
            durationTag = cycleTag,
            startDate = record.periodStartDate,
            endDate = record.periodEndDate,
            flow = record.periodFlow,
            pain = record.painLevel,
            notes = record.notes,
            symptoms = record.symptoms ?: emptyList()
        )
    }

    private fun applyCalculations(records: List<CycleRecord>, timeRange: String) {
        if (records.isEmpty()) {
            _uiState.value = _uiState.value.copy(
                description = "No cycles recorded yet. Start tracking to view your cycle history and analytics.",
                averageCycleValue = "--",
                variationValue = "--",
                recordedLengthsText = "No completed cycles recorded yet",
                medianDurationText = "No duration data available yet.",
                lastRecordedTag = "No records",
                historyItems = emptyList(),
                allHistoryItems = emptyList(),
                cycleDataPoints = emptyList(),
                durationDataPoints = emptyList()
            )
            return
        }

        // Filter by selected time range
        val maxMonths = when (timeRange) {
            "3 months" -> 3
            "1 year" -> 12
            else -> 6
        }

        val cutoffCal = Calendar.getInstance().apply {
            add(Calendar.MONTH, -maxMonths)
        }
        val cutoffDate = cutoffCal.time

        val filteredRecords = records.filter { record ->
            try {
                val d = apiDateFormat.parse(record.periodStartDate)
                d != null && !d.before(cutoffDate)
            } catch (_: Exception) {
                true
            }
        }

        // Calculate cycle lengths between consecutive period start dates across filtered records
        val cycleLengths = mutableListOf<Int>()
        for (i in 0 until filteredRecords.size - 1) {
            try {
                val curr = apiDateFormat.parse(filteredRecords[i].periodStartDate)
                val prev = apiDateFormat.parse(filteredRecords[i + 1].periodStartDate)
                if (curr != null && prev != null) {
                    val diff = TimeUnit.MILLISECONDS.toDays(curr.time - prev.time).toInt()
                    if (diff in 15..90) {
                        cycleLengths.add(diff)
                    }
                }
            } catch (_: Exception) {}
        }

        // Calculate period durations (bleeding days)
        val periodDurations = mutableListOf<Int>()
        for (record in filteredRecords) {
            if (record.periodEndDate != null) {
                try {
                    val s = apiDateFormat.parse(record.periodStartDate)
                    val e = apiDateFormat.parse(record.periodEndDate)
                    if (s != null && e != null) {
                        val duration = TimeUnit.MILLISECONDS.toDays(e.time - s.time).toInt() + 1
                        if (duration in 1..20) {
                            periodDurations.add(duration)
                        }
                    }
                } catch (_: Exception) {}
            }
        }

        // Dynamic chronological graph points (oldest to newest)
        val sortedAscending = filteredRecords.sortedBy { record ->
            try { apiDateFormat.parse(record.periodStartDate)?.time ?: 0L } catch (_: Exception) { 0L }
        }

        val cyclePointsList = mutableListOf<CycleGraphPoint>()
        for (i in 0 until sortedAscending.size - 1) {
            try {
                val prevDate = apiDateFormat.parse(sortedAscending[i].periodStartDate)
                val currDate = apiDateFormat.parse(sortedAscending[i + 1].periodStartDate)
                if (prevDate != null && currDate != null) {
                    val diff = TimeUnit.MILLISECONDS.toDays(currDate.time - prevDate.time).toInt()
                    if (diff in 15..90) {
                        val label = SimpleDateFormat("d MMM", Locale.ENGLISH).format(currDate)
                        val fullDate = fullDisplayFormat.format(currDate)
                        cyclePointsList.add(CycleGraphPoint(label = label, fullDate = fullDate, cycleLength = diff))
                    }
                }
            } catch (_: Exception) {}
        }

        val durationPointsList = mutableListOf<DurationBarPoint>()
        val latestFilteredId = filteredRecords.firstOrNull()?.id
        for (record in sortedAscending) {
            if (!record.periodEndDate.isNullOrBlank()) {
                try {
                    val s = apiDateFormat.parse(record.periodStartDate)
                    val e = apiDateFormat.parse(record.periodEndDate)
                    if (s != null && e != null) {
                        val duration = TimeUnit.MILLISECONDS.toDays(e.time - s.time).toInt() + 1
                        if (duration in 1..20) {
                            val label = SimpleDateFormat("d MMM", Locale.ENGLISH).format(s)
                            val fullDate = fullDisplayFormat.format(s)
                            durationPointsList.add(
                                DurationBarPoint(
                                    label = label,
                                    fullDate = fullDate,
                                    durationDays = duration,
                                    isLatest = (record.id == latestFilteredId)
                                )
                            )
                        }
                    }
                } catch (_: Exception) {}
            }
        }

        val globalLatestId = records.maxByOrNull { rec ->
            try { apiDateFormat.parse(rec.periodStartDate)?.time ?: 0L } catch (_: Exception) { 0L }
        }?.id

        val prolongedStatus = ProlongedCycleEvaluator.evaluate(records)

        // Generate History Items for filtered view
        val items = mutableListOf<HistoryItem>()
        for (i in filteredRecords.indices) {
            val record = filteredRecords[i]
            val cycleLen = if (i < cycleLengths.size) cycleLengths[i] else null
            items.add(buildHistoryItem(record, cycleLen, isLatestOverallRecord = (record.id == globalLatestId)))
        }

        // Generate complete History Items for all records (for "View all")
        val allItems = mutableListOf<HistoryItem>()
        val allCycleLengths = mutableListOf<Int>()
        for (i in 0 until records.size - 1) {
            try {
                val curr = apiDateFormat.parse(records[i].periodStartDate)
                val prev = apiDateFormat.parse(records[i + 1].periodStartDate)
                if (curr != null && prev != null) {
                    val diff = TimeUnit.MILLISECONDS.toDays(curr.time - prev.time).toInt()
                    if (diff in 15..180) {
                        allCycleLengths.add(diff)
                    }
                }
            } catch (_: Exception) {}
        }
        for (i in records.indices) {
            val record = records[i]
            val cycleLen = if (i < allCycleLengths.size) allCycleLengths[i] else null
            allItems.add(buildHistoryItem(record, cycleLen, isLatestOverallRecord = (record.id == globalLatestId)))
        }

        // Stats
        val avgCycle = if (cycleLengths.isNotEmpty()) {
            String.format(Locale.getDefault(), "%.1f", cycleLengths.average())
        } else {
            "--"
        }

        val variation = if (cycleLengths.size >= 2) {
            val maxLen = cycleLengths.maxOrNull() ?: 0
            val minLen = cycleLengths.minOrNull() ?: 0
            "${maxLen - minLen} days"
        } else {
            "--"
        }

        val recordedLengthsStr = if (cycleLengths.isNotEmpty()) {
            "Recorded lengths: ${cycleLengths.joinToString(", ")}"
        } else {
            "Insufficient consecutive cycles to calculate cycle lengths"
        }

        val medianDurationStr = if (periodDurations.isNotEmpty()) {
            val sorted = periodDurations.sorted()
            val median = sorted[sorted.size / 2]
            "Median duration is $median days across ${periodDurations.size} completed periods."
        } else {
            "No completed period duration data yet."
        }

        val lastRecordTagStr = if (items.isNotEmpty()) {
            "Last recorded: ${items.first().dateRange}"
        } else {
            "No recorded periods"
        }

        val currentLenDisplay = if (prolongedStatus.isOngoingCycle) {
            "Current cycle length: ${prolongedStatus.daysSinceLastStart} days since last period started (${prolongedStatus.lastStartFormatted}) · Cycle Day ${prolongedStatus.currentCycleDay}"
        } else {
            "No ongoing cycle start date recorded yet."
        }

        _uiState.value = _uiState.value.copy(
            description = "${filteredRecords.size} recorded cycle(s) in $timeRange. Only recorded cycles are included.",
            averageCycleValue = avgCycle,
            variationValue = variation,
            recordedLengthsText = recordedLengthsStr,
            medianDurationText = medianDurationStr,
            lastRecordedTag = lastRecordTagStr,
            currentCycleLengthText = currentLenDisplay,
            prolongedCycleStatus = prolongedStatus,
            historyItems = items,
            allHistoryItems = allItems,
            cycleDataPoints = cyclePointsList,
            durationDataPoints = durationPointsList,
            standoutBullet1 = if (cycleLengths.isNotEmpty()) {
                "Average cycle length is $avgCycle days across ${cycleLengths.size} cycle intervals."
            } else {
                "Record at least two consecutive periods to calculate cycle length intervals."
            },
            standoutBullet2 = if (periodDurations.isNotEmpty()) {
                "Period duration range: ${periodDurations.minOrNull()}–${periodDurations.maxOrNull()} days."
            } else {
                "End active periods to record period bleeding durations."
            }
        )
    }
}

