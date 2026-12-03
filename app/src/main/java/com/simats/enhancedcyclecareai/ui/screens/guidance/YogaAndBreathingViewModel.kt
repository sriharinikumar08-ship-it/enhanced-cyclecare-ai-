package com.simats.enhancedcyclecareai.ui.screens.guidance

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.enhancedcyclecareai.data.model.CycleRecord
import com.simats.enhancedcyclecareai.data.model.SymptomRecord
import com.simats.enhancedcyclecareai.data.repository.GuidanceRepository
import com.simats.enhancedcyclecareai.data.session.SessionManager
import com.simats.enhancedcyclecareai.data.session.SessionManager.ExerciseLogRecord
import com.simats.enhancedcyclecareai.domain.guidance.BreathingPractice
import com.simats.enhancedcyclecareai.domain.guidance.ExerciseCategoryKey
import com.simats.enhancedcyclecareai.domain.guidance.GuidedExerciseItem
import com.simats.enhancedcyclecareai.domain.guidance.PcosExerciseCatalog
import com.simats.enhancedcyclecareai.domain.guidance.PersonalizedMovementProfile
import com.simats.enhancedcyclecareai.domain.guidance.PersonalizedPcosMovementEngine
import kotlinx.coroutines.Job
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

data class YogaAndBreathingUiState(
    val selectedLanguage: String = "en",
    val activeTab: String = "YOGA", // YOGA | BREATHING | RELAXATION
    val yogaAndMobilityItems: List<GuidedExerciseItem> = emptyList(),
    val relaxationItems: List<GuidedExerciseItem> = emptyList(),
    val breathingPractices: List<BreathingPractice> = PcosExerciseCatalog.breathingPractices,
    val selectedBreathingId: String = PcosExerciseCatalog.breathingPractices.first().id,
    val recentCalmLogs: List<ExerciseLogRecord> = emptyList(),
    val isPersonalizing: Boolean = false,
    val personalization: PersonalizedMovementProfile = PersonalizedPcosMovementEngine.analyzeAndRecommend(
        cycles = emptyList(),
        symptoms = emptyList(),
        lifestyleRecords = emptyList()
    )
)

sealed interface YogaAndBreathingUiEvent {
    data class ShowToast(val message: String) : YogaAndBreathingUiEvent
}

class YogaAndBreathingViewModel(
    private val guidanceRepository: GuidanceRepository = GuidanceRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(YogaAndBreathingUiState())
    val uiState: StateFlow<YogaAndBreathingUiState> = _uiState.asStateFlow()

    private val _uiEvent = MutableSharedFlow<YogaAndBreathingUiEvent>()
    val uiEvent: SharedFlow<YogaAndBreathingUiEvent> = _uiEvent.asSharedFlow()

    private var fetchJob: Job? = null
    private var hasUserSelectedBreathing = false

    fun applyTrackingSnapshot(
        cycles: List<CycleRecord>,
        symptoms: List<SymptomRecord>,
        lifestyleRecords: List<SessionManager.LifestyleRecord>,
        exerciseLogs: List<ExerciseLogRecord> = emptyList()
    ) {
        val profile = PersonalizedPcosMovementEngine.analyzeAndRecommend(
            cycles = cycles,
            symptoms = symptoms,
            lifestyleRecords = lifestyleRecords,
            completedExerciseLogs = exerciseLogs
        )

        val orderedYoga = profile.recommendedYogaIds.mapNotNull { PcosExerciseCatalog.findById(it) }
            .ifEmpty {
                PcosExerciseCatalog.allPcosExercises.filter {
                    it.category == ExerciseCategoryKey.YOGA || it.category == ExerciseCategoryKey.FLEXIBILITY
                }
            }
        val orderedRelaxation = profile.recommendedRelaxationIds.mapNotNull { PcosExerciseCatalog.findById(it) }
            .ifEmpty {
                PcosExerciseCatalog.allPcosExercises.filter {
                    it.category == ExerciseCategoryKey.RELAXATION || it.category == ExerciseCategoryKey.BREATHING
                }
            }
        val orderedBreathing = PcosExerciseCatalog.breathingPractices.sortedByDescending {
            it.id == profile.recommendedBreathingId
        }

        _uiState.value = _uiState.value.copy(
            yogaAndMobilityItems = orderedYoga,
            relaxationItems = orderedRelaxation,
            breathingPractices = orderedBreathing,
            selectedBreathingId = if (hasUserSelectedBreathing) {
                _uiState.value.selectedBreathingId
            } else {
                profile.recommendedBreathingId
            },
            personalization = profile,
            isPersonalizing = false
        )
    }

    fun load(context: Context, initialTab: String? = null) {
        val session = try { SessionManager.getInstance(context) } catch (_: Exception) { null }
        val userId = session?.getUserId() ?: -1
        val lang = session?.getPreferredChatLanguage()?.takeIf { it == "en" || it == "ta" } ?: "en"
        val allLogs = session?.getExerciseLogs().orEmpty()
        val calmLogs = allLogs.filter {
            it.activityType.contains("Yoga", ignoreCase = true) ||
                it.activityType.contains("Breathing", ignoreCase = true) ||
                it.activityType.contains("Relaxation", ignoreCase = true) ||
                it.activityType.contains("Flexibility", ignoreCase = true)
        }

        val fallbackCycles = session?.getMostRecentPeriod()?.takeIf { it.isNotBlank() }?.let { start ->
            listOf(CycleRecord(id = 0, userId = userId, periodStartDate = start, periodEndDate = null, createdAt = null, updatedAt = null))
        }.orEmpty()
        val localLifestyle = session?.getAllLifestyleRecords().orEmpty()

        applyTrackingSnapshot(
            cycles = fallbackCycles,
            symptoms = emptyList(),
            lifestyleRecords = localLifestyle,
            exerciseLogs = allLogs
        )
        _uiState.value = _uiState.value.copy(
            selectedLanguage = lang,
            activeTab = initialTab ?: _uiState.value.activeTab,
            recentCalmLogs = calmLogs,
            isPersonalizing = true
        )

        fetchJob?.cancel()
        fetchJob = viewModelScope.launch {
            val snapshot = guidanceRepository.loadUserTrackingSnapshot(userId, session)
            applyTrackingSnapshot(
                cycles = snapshot.cycles,
                symptoms = snapshot.symptoms,
                lifestyleRecords = snapshot.lifestyleRecords,
                exerciseLogs = snapshot.exerciseLogs
            )
        }
    }

    fun setLanguage(context: Context, langCode: String) {
        val clean = if (langCode == "ta") "ta" else "en"
        try {
            SessionManager.getInstance(context).setPreferredChatLanguage(clean)
        } catch (_: Exception) {}
        _uiState.value = _uiState.value.copy(selectedLanguage = clean)
    }

    fun selectTab(tab: String) {
        _uiState.value = _uiState.value.copy(activeTab = tab)
    }

    fun selectBreathingPractice(id: String) {
        hasUserSelectedBreathing = true
        _uiState.value = _uiState.value.copy(selectedBreathingId = id)
    }

    fun logYogaOrBreathingSession(
        context: Context,
        id: String,
        titleEn: String,
        titleTa: String,
        activityType: String,
        durationMinutes: Int,
        notes: String = ""
    ) {
        val session = try { SessionManager.getInstance(context) } catch (_: Exception) { null } ?: return
        val today = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH).format(Date())
        session.saveExerciseLog(
            ExerciseLogRecord(
                id = "${id}_${System.currentTimeMillis()}",
                exerciseId = id,
                exerciseName = titleEn,
                tamilName = titleTa,
                activityType = activityType,
                durationMinutes = durationMinutes.coerceIn(1, 120),
                date = today,
                completionStatus = "Completed",
                notes = notes.trim(),
                recordedAtMillis = System.currentTimeMillis()
            )
        )
        load(context)
        val isTa = _uiState.value.selectedLanguage == "ta"
        val msg = if (isTa) "$titleTa பதிவு செய்யப்பட்டது!" else "Logged '$titleEn' to your wellness activity!"
        viewModelScope.launch {
            _uiEvent.emit(YogaAndBreathingUiEvent.ShowToast(msg))
        }
    }
}
