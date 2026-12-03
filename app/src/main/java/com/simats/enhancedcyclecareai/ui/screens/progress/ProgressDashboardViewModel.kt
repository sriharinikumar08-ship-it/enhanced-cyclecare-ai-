package com.simats.enhancedcyclecareai.ui.screens.progress

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.enhancedcyclecareai.data.model.HealthReportData
import com.simats.enhancedcyclecareai.data.repository.ReportRepository
import com.simats.enhancedcyclecareai.data.repository.WalkingStepRepository
import com.simats.enhancedcyclecareai.data.session.SessionManager
import com.simats.enhancedcyclecareai.domain.guidance.WalkingProgressSummary
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface ProgressDashboardUiEvent {
    data object NavigateBack : ProgressDashboardUiEvent
    data object ViewHealthReport : ProgressDashboardUiEvent
    data class ShowToast(val message: String) : ProgressDashboardUiEvent
}

data class ChecklistItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val isCompleted: Boolean
)

data class ProgressDashboardUiState(
    val subtitle: String = "PROGRESS • YOUR JOURNEY",
    val title: String = "Your progress",
    val timeRangeOptions: List<String> = listOf("Weekly", "Monthly"),
    val selectedTimeRange: String = "Weekly",
    val dateRangeText: String = "Self-reported entries · Not a score of your worth.",
    val checkinPercentage: String = "100%",
    val checkinTitle: String = "Showing up for your health.",
    val checkinSubtitle: String = "Track your daily check-ins consistently.",
    val symptomEntriesValue: String = "0",
    val symptomEntriesLabel: String = "Symptom entries",
    val symptomEntriesSub: String = "0 symptoms recorded",
    val cycleEntriesValue: String = "0",
    val cycleEntriesLabel: String = "Cycles logged",
    val cycleEntriesSub: String = "0 completed cycles",
    val mealSlotsValue: String = "Active",
    val mealSlotsLabel: String = "Guidance tracking",
    val mealSlotsSub: String = "Personalized tips active",
    val nutritionAdherenceTitle: String = "Activity summary",
    val nutritionAdherenceLabel: String = "Logging consistency",
    val nutritionAdherencePercent: String = "Active",
    val nutritionAdherenceProgress: Float = 0.85f,
    val nutritionAdherenceText: String = "Regular tracking provides clearer patterns over time.",
    val nutritionAdherenceFooter: String = "Logging frequency reflects activity, not dietary quality or clinical status.",
    val checklistTitle: String = "Your next-step checklist",
    val checklistProgressText: String = "Suggested actions to build health context",
    val checklists: List<ChecklistItem> = emptyList(),
    val patternTitle: String = "Recent pattern results",
    val cyclePatternBadge: String = "Monitoring",
    val symptomPatternBadge: String = "Observing",
    val patternSubtitle: String = "Observational categories provide context only.",
    val quoteText: String = "Missed a day? Begin again whenever you’re ready. Consistency builds context over time.",
    val weeklyWalkingSummary: WalkingProgressSummary = WalkingProgressSummary("Weekly", 0, 0, 0, 0, 0),
    val monthlyWalkingSummary: WalkingProgressSummary = WalkingProgressSummary("Monthly", 0, 0, 0, 0, 0)
) {
    val activeWalkingSummary: WalkingProgressSummary
        get() = if (selectedTimeRange == "Monthly") monthlyWalkingSummary else weeklyWalkingSummary
}

class ProgressDashboardViewModel(
    private val reportRepository: ReportRepository = ReportRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProgressDashboardUiState())
    val uiState: StateFlow<ProgressDashboardUiState> = _uiState.asStateFlow()

    private val _cycleLengths = MutableStateFlow<List<Int>>(emptyList())
    val cycleLengths: StateFlow<List<Int>> = _cycleLengths.asStateFlow()

    private val _symptomFrequencies = MutableStateFlow<Map<String, Int>>(emptyMap())
    val symptomFrequencies: StateFlow<Map<String, Int>> = _symptomFrequencies.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _selectedTab = MutableStateFlow("Progress")
    val selectedTab: StateFlow<String> = _selectedTab.asStateFlow()

    private val _uiEvent = MutableSharedFlow<ProgressDashboardUiEvent>()
    val uiEvent: SharedFlow<ProgressDashboardUiEvent> = _uiEvent.asSharedFlow()

    fun loadProgress(context: Context) {
        val session = try {
            SessionManager.getInstance(context)
        } catch (_: Exception) {
            null
        }

        val userId = session?.getUserId() ?: -1
        val fullName = session?.getUserFullName() ?: "User"

        try {
            val walkingRepo = WalkingStepRepository.getInstance(context)
            val weeklyWalk = walkingRepo.getProgressSummary(rangeDays = 7, userId = userId)
            val monthlyWalk = walkingRepo.getProgressSummary(rangeDays = 30, userId = userId)
            _uiState.value = _uiState.value.copy(
                weeklyWalkingSummary = weeklyWalk,
                monthlyWalkingSummary = monthlyWalk
            )
        } catch (_: Exception) {
        }

        viewModelScope.launch {
            _isLoading.value = true
            val result = reportRepository.getHealthReport(userId, fullName)
            _isLoading.value = false

            if (result.isSuccess) {
                val data = result.getOrNull()
                if (data != null) {
                    _cycleLengths.value = data.cycleLengths
                    _symptomFrequencies.value = data.symptomFrequencies

                    val totalSymptoms = data.symptomFrequencies.values.sum()
                    val totalCycles = data.cycleLengths.size

                    val isPcosExp = session?.getUserExperienceType() == SessionManager.UserExperienceType.PCOS_SUPPORTIVE_CARE
                    val cycleBadge = data.riskPatterns.firstOrNull { it.category.contains("Cycle") }?.status ?: "Monitoring"
                    val symptomBadge = data.riskPatterns.firstOrNull { it.category.contains("Symptom") }?.status ?: "Observing"

                    val checklist = if (isPcosExp) {
                        listOf(
                            ChecklistItem("1", "Record cycle dates", "Track menstrual timing and variation", totalCycles > 0),
                            ChecklistItem("2", "Log daily symptoms", "Monitor recurring symptoms over time", totalSymptoms > 0),
                            ChecklistItem("3", "Follow PCOS supportive nutrition & exercise", "Low-GI meals, resistance & restorative yoga", true),
                            ChecklistItem("4", "Review health report", "Prepare personal summary for healthcare visits", true)
                        )
                    } else {
                        listOf(
                            ChecklistItem("1", "Record cycle dates", "Establish baseline cycle length", totalCycles > 0),
                            ChecklistItem("2", "Log daily symptoms", "Contextualize physical and mood changes", totalSymptoms > 0),
                            ChecklistItem("3", "Explore menstrual wellness guidance", "Balanced nutrition and phase-aware movement", true),
                            ChecklistItem("4", "Generate health report", "Review self-reported health summary", true)
                        )
                    }

                    val completedCount = checklist.count { it.isCompleted }

                    _uiState.value = _uiState.value.copy(
                        subtitle = if (isPcosExp) "PCOS SUPPORTIVE CARE • PROGRESS" else "GENERAL MENSTRUAL HEALTH • PROGRESS",
                        dateRangeText = "${data.dataSummary} · Your activity, not a score of your worth.",
                        symptomEntriesValue = "$totalSymptoms",
                        symptomEntriesSub = "${data.symptomFrequencies.size} distinct symptoms tracked",
                        cycleEntriesValue = "$totalCycles",
                        cycleEntriesSub = if (totalCycles >= 2) "Lengths range ${data.cycleLengths.minOrNull()}–${data.cycleLengths.maxOrNull()}d" else "Track more cycles for range",
                        mealSlotsLabel = if (isPcosExp) "PCOS supportive care" else "Wellness guidance",
                        mealSlotsSub = if (isPcosExp) "Nutrition, exercise & yoga active" else "Balanced tips active",
                        patternTitle = if (isPcosExp) "PCOS Supportive Summary" else "Cycle & Symptom Summary",
                        cyclePatternBadge = cycleBadge,
                        symptomPatternBadge = symptomBadge,
                        checklistProgressText = "$completedCount of ${checklist.size} actions completed",
                        checklists = checklist,
                        patternSubtitle = "Cycle: $cycleBadge · Symptom: $symptomBadge. Summaries are for personal awareness only and do not diagnose conditions."
                    )
                }
            } else {
                _uiEvent.emit(
                    ProgressDashboardUiEvent.ShowToast(
                        result.exceptionOrNull()?.message ?: "Unable to load progress data"
                    )
                )
            }
        }
    }

    fun onTimeRangeSelected(range: String) {
        _uiState.value = _uiState.value.copy(selectedTimeRange = range)
    }

    fun onToggleChecklist(id: String) {
        val updated = _uiState.value.checklists.map { item ->
            if (item.id == id) item.copy(isCompleted = !item.isCompleted) else item
        }
        val completedCount = updated.count { it.isCompleted }
        _uiState.value = _uiState.value.copy(
            checklists = updated,
            checklistProgressText = "$completedCount of ${updated.size} actions completed"
        )
    }

    fun onViewHealthReportClicked() {
        viewModelScope.launch {
            _uiEvent.emit(ProgressDashboardUiEvent.ViewHealthReport)
        }
    }

    fun onBackClicked() {
        viewModelScope.launch {
            _uiEvent.emit(ProgressDashboardUiEvent.NavigateBack)
        }
    }

    fun onTabSelected(tab: String) {
        _selectedTab.value = tab
    }
}
