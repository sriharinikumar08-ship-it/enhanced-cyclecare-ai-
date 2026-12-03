package com.simats.enhancedcyclecareai.ui.screens.guidance

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.enhancedcyclecareai.data.model.CycleRecord
import com.simats.enhancedcyclecareai.data.model.SymptomRecord
import com.simats.enhancedcyclecareai.data.repository.GuidanceRepository
import com.simats.enhancedcyclecareai.data.repository.LifestyleRepository
import com.simats.enhancedcyclecareai.data.repository.WalkingStepRepository
import com.simats.enhancedcyclecareai.data.session.SessionManager
import com.simats.enhancedcyclecareai.data.session.SessionManager.ExerciseLogRecord
import com.simats.enhancedcyclecareai.data.session.SessionManager.LifestyleRecord
import com.simats.enhancedcyclecareai.data.session.SessionManager.UserExperienceType
import com.simats.enhancedcyclecareai.domain.guidance.ActivityHistoryMerger
import com.simats.enhancedcyclecareai.domain.guidance.ActivityPermissionStatus
import com.simats.enhancedcyclecareai.domain.guidance.ActivityTimerReducer
import com.simats.enhancedcyclecareai.domain.guidance.BreathingPractice
import com.simats.enhancedcyclecareai.domain.guidance.DailyExercisePlanDay
import com.simats.enhancedcyclecareai.domain.guidance.ExerciseCategoryKey
import com.simats.enhancedcyclecareai.domain.guidance.GuidedExerciseItem
import com.simats.enhancedcyclecareai.domain.guidance.MultiActivityTimerState
import com.simats.enhancedcyclecareai.domain.guidance.PcosExerciseCatalog
import com.simats.enhancedcyclecareai.domain.guidance.PcosPhysicalActivityHelper
import com.simats.enhancedcyclecareai.domain.guidance.PersonalizedMovementProfile
import com.simats.enhancedcyclecareai.domain.guidance.PersonalizedPcosMovementEngine
import com.simats.enhancedcyclecareai.domain.guidance.PhysicalActivityCategory
import com.simats.enhancedcyclecareai.domain.guidance.SelectedActivityPlanItem
import com.simats.enhancedcyclecareai.domain.guidance.StepSensorAvailability
import com.simats.enhancedcyclecareai.domain.guidance.WalkingDailyState
import com.simats.enhancedcyclecareai.domain.guidance.WalkingDayRecord
import com.simats.enhancedcyclecareai.domain.guidance.WalkingSessionRecord
import com.simats.enhancedcyclecareai.notifications.WalkingStepSensorController
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ExerciseRoutineItem(
    val title: String,
    val category: String,
    val durationOrReps: String,
    val intensity: String,
    val description: String,
    val steps: List<String>,
    val whyItHelps: String
)

data class ExerciseGuidanceUiState(
    val experienceType: UserExperienceType = UserExperienceType.GENERAL_MENSTRUAL_HEALTH,
    val pageTitle: String = "Exercise & Movement Guidance",
    val experienceBadge: String = "General Menstrual Health",
    val introSummary: String = "Gentle, cycle-aligned movement to support energy, circulation, and menstrual well-being.",
    val disclaimer: String = "Exercise recommendations are for educational and supportive wellness purposes. Physical exercise does not cure PCOS or menstrual conditions and does not replace professional medical care.",
    val selectedFilter: String = "All",
    val categories: List<String> = listOf("All", "Strength & Core", "Cardio & Walking", "Yoga & Stretch", "Rest & Recovery"),
    val allRoutines: List<ExerciseRoutineItem> = emptyList(),
    val filteredRoutines: List<ExerciseRoutineItem> = emptyList(),
    // Enhanced PCOS Guided Dashboard, 7-Day Plan & Completion History state
    val selectedLanguage: String = "en",
    val activeSection: String = "TODAY", // TODAY, WEEKLY, LIBRARY, HISTORY
    val todayDateLabel: String = "",
    val todayDayNumber: Int = 1,
    val selectedPlanDayNumber: Int = 1,
    val weeklyPlan: List<DailyExercisePlanDay> = emptyList(),
    val weeklyDoneByDay: Map<Int, Set<String>> = emptyMap(),
    val selectedPcosCategory: ExerciseCategoryKey = ExerciseCategoryKey.ALL,
    val guidedExercises: List<GuidedExerciseItem> = emptyList(),
    val filteredGuidedExercises: List<GuidedExerciseItem> = emptyList(),
    val exerciseHistory: List<ExerciseLogRecord> = emptyList(),
    val selectedDetailExercise: GuidedExerciseItem? = null,
    val activeSessionExercise: GuidedExerciseItem? = null,
    val activeSessionDayNumber: Int? = null,
    val isPersonalizing: Boolean = false,
    val personalization: PersonalizedMovementProfile = PersonalizedPcosMovementEngine.analyzeAndRecommend(
        cycles = emptyList(),
        symptoms = emptyList(),
        lifestyleRecords = emptyList()
    ),
    // Unified PCOS Physical Activity module state
    val selectedCategory: PhysicalActivityCategory? = null,
    val selectedDurationById: Map<String, Int> = emptyMap(),
    val selectedQueue: List<SelectedActivityPlanItem> = emptyList(),
    val timerState: MultiActivityTimerState? = null,
    val breathingPractices: List<BreathingPractice> = PcosExerciseCatalog.breathingPractices,
    val selectedBreathingId: String = PcosExerciseCatalog.breathingPractices.first().id,
    val viewingHistoryRecord: ExerciseLogRecord? = null,
    val rawLifestyleRecords: List<LifestyleRecord> = emptyList(),
    // Automatic Walking Step Counter state
    val walkingState: WalkingDailyState = WalkingDailyState(),
    val walkingSensorAvailability: StepSensorAvailability = StepSensorAvailability.CHECKING,
    val walkingPermissionStatus: ActivityPermissionStatus = ActivityPermissionStatus.NOT_REQUIRED,
    val walkingDayHistory: List<WalkingDayRecord> = emptyList(),
    val walkingSessions: List<WalkingSessionRecord> = emptyList(),
    val walkingSessionDisplaySeconds: Int = 0
) {
    val totalPlannedMinutes: Int
        get() = selectedQueue.sumOf { it.plannedMinutes }
}

sealed interface ExerciseGuidanceUiEvent {
    data object NavigateBack : ExerciseGuidanceUiEvent
    data object NavigateToLogMovement : ExerciseGuidanceUiEvent
    data object NavigateToAiAssistant : ExerciseGuidanceUiEvent
    data class ShowToast(val message: String) : ExerciseGuidanceUiEvent
}

class ExerciseGuidanceViewModel(
    private val guidanceRepository: GuidanceRepository = GuidanceRepository(),
    private val lifestyleRepository: LifestyleRepository = LifestyleRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExerciseGuidanceUiState())
    val uiState: StateFlow<ExerciseGuidanceUiState> = _uiState.asStateFlow()

    private val _uiEvent = MutableSharedFlow<ExerciseGuidanceUiEvent>()
    val uiEvent: SharedFlow<ExerciseGuidanceUiEvent> = _uiEvent.asSharedFlow()

    private var fetchJob: Job? = null
    private var timerJob: Job? = null
    private var walkingTickerJob: Job? = null
    private var walkingSensorController: WalkingStepSensorController? = null
    private var rawSessionExerciseLogs: List<ExerciseLogRecord> = emptyList()

    fun applyTrackingSnapshot(
        cycles: List<CycleRecord>,
        symptoms: List<SymptomRecord>,
        lifestyleRecords: List<LifestyleRecord>,
        exerciseLogs: List<ExerciseLogRecord> = rawSessionExerciseLogs,
        todayDayOfWeek: Int = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)
    ) {
        rawSessionExerciseLogs = exerciseLogs
        val profile = PersonalizedPcosMovementEngine.analyzeAndRecommend(
            cycles = cycles,
            symptoms = symptoms,
            lifestyleRecords = lifestyleRecords,
            completedExerciseLogs = exerciseLogs,
            todayDayOfWeek = todayDayOfWeek
        )
        val todayDay = PcosExerciseCatalog.resolveTodayDayNumber(todayDayOfWeek)
        val currentSelectedDay = if (_uiState.value.weeklyPlan.isEmpty()) todayDay else _uiState.value.selectedPlanDayNumber
        val mergedHistory = ActivityHistoryMerger.mergeHistory(
            guidedLogs = exerciseLogs,
            lifestyleRecords = lifestyleRecords
        )
        val orderedBreathing = PcosExerciseCatalog.breathingPractices.sortedByDescending {
            it.id == profile.recommendedBreathingId
        }
        _uiState.value = _uiState.value.copy(
            todayDayNumber = todayDay,
            selectedPlanDayNumber = currentSelectedDay,
            weeklyPlan = profile.weeklyPlan,
            personalization = profile,
            exerciseHistory = mergedHistory,
            rawLifestyleRecords = lifestyleRecords,
            breathingPractices = orderedBreathing,
            selectedBreathingId = profile.recommendedBreathingId,
            isPersonalizing = false
        )
    }

    fun applyInitialFocus(focus: String?) {
        when (focus?.uppercase(Locale.ENGLISH)) {
            "YOGA" -> _uiState.value = _uiState.value.copy(
                activeSection = "TODAY",
                selectedCategory = PhysicalActivityCategory.YOGA_STRETCHING
            )
            "BREATHING" -> _uiState.value = _uiState.value.copy(
                activeSection = "TODAY",
                selectedCategory = PhysicalActivityCategory.BREATHING_RELAXATION
            )
            "WALKING" -> _uiState.value = _uiState.value.copy(
                activeSection = "TODAY",
                selectedCategory = PhysicalActivityCategory.WALKING
            )
            "HISTORY" -> _uiState.value = _uiState.value.copy(activeSection = "HISTORY")
        }
    }

    fun loadExerciseGuidance(context: Context, initialFocus: String? = null) {
        val session = try {
            SessionManager.getInstance(context)
        } catch (_: Exception) {
            null
        }

        if (initialFocus != null) {
            applyInitialFocus(initialFocus)
        }

        val userId = session?.getUserId() ?: -1
        val experienceType = session?.getUserExperienceType() ?: UserExperienceType.GENERAL_MENSTRUAL_HEALTH
        val savedLang = session?.getPreferredChatLanguage()?.takeIf { it == "en" || it == "ta" } ?: "en"
        val routines = if (experienceType == UserExperienceType.PCOS_SUPPORTIVE_CARE) {
            getPcosExerciseRoutines()
        } else {
            getGeneralExerciseRoutines()
        }
        val guidedList = if (experienceType == UserExperienceType.PCOS_SUPPORTIVE_CARE) {
            PcosExerciseCatalog.allPcosExercises
        } else emptyList()
        val sessionExerciseLogs = session?.getExerciseLogs().orEmpty()
        rawSessionExerciseLogs = sessionExerciseLogs

        val pageTitle = if (experienceType == UserExperienceType.PCOS_SUPPORTIVE_CARE) {
            if (savedLang == "ta") "PCOS உடல் செயல்பாடு" else "PCOS Physical Activity"
        } else {
            "Exercise & Wellness Guidance"
        }

        val badge = if (experienceType == UserExperienceType.PCOS_SUPPORTIVE_CARE) {
            if (savedLang == "ta") "PCOS ஆதரவு பராமரிப்பு · ~25–30 நிமிட இலக்கு" else "PCOS Supportive Care · ~25–30 min daily goal"
        } else {
            "General Menstrual Health"
        }

        val intro = if (experienceType == UserExperienceType.PCOS_SUPPORTIVE_CARE) {
            if (savedLang == "ta") {
                "நடைபயிற்சி, யோகா, மூச்சுப்பயிற்சி, PCOS பயிற்சிகள் & ஓய்வு நாள் — அனைத்தும் ஒரே இடத்தில்."
            } else {
                "Walking, PCOS-supportive exercises, yoga, breathing, and rest days together in one guided place."
            }
        } else {
            "Gentle, phase-aware movement to support natural blood flow, ease cramping, and sustain balanced daily energy."
        }

        val disclaimer = if (experienceType == UserExperienceType.PCOS_SUPPORTIVE_CARE) {
            if (savedLang == "ta") {
                "தினமும் ~25–30 நிமிட செயல்பாடு என்பது விருப்ப ஆரோக்கிய இலக்கு மட்டுமே. உடற்பயிற்சி PCOS-ஐ குணப்படுத்தாது அல்லது ஹார்மோன் மாற்றத்திற்கு உத்தரவாதம் அளிக்காது."
            } else {
                "The 25–30 min daily target is a supportive wellness suggestion, not a compulsory medical rule. Physical activity does not cure PCOS or guarantee hormonal changes."
            }
        } else {
            "Movement guidance is educational and supportive. Adjust activity to your personal comfort level and consult your doctor for persistent pelvic pain or concerns."
        }

        val curCat = _uiState.value.selectedPcosCategory
        val todayDay = PcosExerciseCatalog.resolveTodayDayNumber()
        val localLifestyle = session?.getAllLifestyleRecords().orEmpty()
        val fallbackCycles = session?.getMostRecentPeriod()?.takeIf { it.isNotBlank() }?.let { start ->
            listOf(CycleRecord(id = 0, userId = userId, periodStartDate = start, periodEndDate = null, createdAt = null, updatedAt = null))
        }.orEmpty()
        val initialProfile = PersonalizedPcosMovementEngine.analyzeAndRecommend(
            cycles = fallbackCycles,
            symptoms = emptyList(),
            lifestyleRecords = localLifestyle,
            completedExerciseLogs = sessionExerciseLogs
        )
        val mergedHistory = ActivityHistoryMerger.mergeHistory(sessionExerciseLogs, localLifestyle)
        val planDays = initialProfile.weeklyPlan
        val doneMap = planDays.associate { day ->
            day.dayNumber to (session?.getWeeklyExerciseDoneIds(day.dayNumber) ?: emptySet())
        }
        val dateLabel = SimpleDateFormat("EEEE, dd MMM yyyy", Locale.ENGLISH).format(Date())
        val currentSelectedDay = if (_uiState.value.weeklyPlan.isEmpty()) todayDay else _uiState.value.selectedPlanDayNumber
        _uiState.value = _uiState.value.copy(
            experienceType = experienceType,
            pageTitle = pageTitle,
            experienceBadge = badge,
            introSummary = intro,
            disclaimer = disclaimer,
            allRoutines = routines,
            filteredRoutines = filterRoutines(routines, _uiState.value.selectedFilter),
            selectedLanguage = savedLang,
            todayDateLabel = dateLabel,
            todayDayNumber = todayDay,
            selectedPlanDayNumber = currentSelectedDay,
            weeklyPlan = planDays,
            weeklyDoneByDay = doneMap,
            guidedExercises = guidedList,
            filteredGuidedExercises = PcosExerciseCatalog.filterByCategory(curCat),
            exerciseHistory = mergedHistory,
            rawLifestyleRecords = localLifestyle,
            personalization = initialProfile,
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
        loadExerciseGuidance(context)
    }

    fun selectSection(section: String) {
        _uiState.value = _uiState.value.copy(activeSection = section)
    }

    fun selectPhysicalCategory(category: PhysicalActivityCategory?) {
        _uiState.value = _uiState.value.copy(
            selectedCategory = category,
            activeSection = "TODAY"
        )
    }

    fun selectBreathingPractice(id: String) {
        _uiState.value = _uiState.value.copy(selectedBreathingId = id)
    }

    fun setExerciseDuration(exerciseId: String, minutes: Int) {
        val safeMins = minutes.coerceIn(1, 180)
        val updatedDurations = _uiState.value.selectedDurationById.toMutableMap().apply {
            put(exerciseId, safeMins)
        }
        val updatedQueue = _uiState.value.selectedQueue.map { item ->
            if (item.exercise.id == exerciseId) item.copy(plannedMinutes = safeMins) else item
        }
        _uiState.value = _uiState.value.copy(
            selectedDurationById = updatedDurations,
            selectedQueue = updatedQueue
        )
    }

    fun resolveDurationForExercise(exercise: GuidedExerciseItem): Int {
        val explicit = _uiState.value.selectedDurationById[exercise.id]
        if (explicit != null && explicit > 0) return explicit
        val cat = PcosPhysicalActivityHelper.categoryForExercise(exercise)
        return PcosPhysicalActivityHelper.suggestedDurationForCategory(cat, exercise)
    }

    fun toggleActivitySelection(exercise: GuidedExerciseItem) {
        val current = _uiState.value.selectedQueue.toMutableList()
        val existingIdx = current.indexOfFirst { it.exercise.id == exercise.id }
        if (existingIdx >= 0) {
            current.removeAt(existingIdx)
        } else {
            val mins = resolveDurationForExercise(exercise)
            current.add(SelectedActivityPlanItem(exercise = exercise, plannedMinutes = mins))
        }
        _uiState.value = _uiState.value.copy(selectedQueue = current)
    }

    fun clearSelectedQueue() {
        _uiState.value = _uiState.value.copy(selectedQueue = emptyList())
    }

    fun selectPcosCategory(category: ExerciseCategoryKey) {
        _uiState.value = _uiState.value.copy(
            selectedPcosCategory = category,
            filteredGuidedExercises = PcosExerciseCatalog.filterByCategory(category)
        )
    }

    fun selectPlanDay(dayNumber: Int) {
        _uiState.value = _uiState.value.copy(selectedPlanDayNumber = dayNumber.coerceIn(1, 7))
    }

    fun openExerciseDetails(exercise: GuidedExerciseItem) {
        _uiState.value = _uiState.value.copy(selectedDetailExercise = exercise)
    }

    fun closeExerciseDetails() {
        _uiState.value = _uiState.value.copy(selectedDetailExercise = null)
    }

    fun openHistoryDetail(record: ExerciseLogRecord?) {
        _uiState.value = _uiState.value.copy(viewingHistoryRecord = record)
    }

    fun startGuidedSession(exercise: GuidedExerciseItem, dayNumber: Int? = null) {
        val plannedMins = resolveDurationForExercise(exercise)
        startMultiActivityTimer(
            items = listOf(SelectedActivityPlanItem(exercise = exercise, plannedMinutes = plannedMins)),
            dayNumber = dayNumber
        )
    }

    fun startSelectedQueueSession() {
        val queue = _uiState.value.selectedQueue
        if (queue.isEmpty()) return
        startMultiActivityTimer(queue, _uiState.value.todayDayNumber)
    }

    private fun startMultiActivityTimer(items: List<SelectedActivityPlanItem>, dayNumber: Int?) {
        val initialTimer = ActivityTimerReducer.startSession(items)
        val firstExercise = initialTimer.currentItem?.exercise ?: return
        _uiState.value = _uiState.value.copy(
            selectedDetailExercise = null,
            activeSessionExercise = firstExercise,
            activeSessionDayNumber = dayNumber ?: _uiState.value.todayDayNumber,
            timerState = initialTimer
        )
        launchTimerLoop()
    }

    private fun launchTimerLoop() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val current = _uiState.value.timerState ?: break
                if (!current.isRunning || current.isFinished) continue
                _uiState.value = _uiState.value.copy(
                    timerState = ActivityTimerReducer.tickOneSecond(current)
                )
            }
        }
    }

    fun pauseTimer() {
        val current = _uiState.value.timerState ?: return
        _uiState.value = _uiState.value.copy(timerState = ActivityTimerReducer.pause(current))
    }

    fun resumeTimer() {
        val current = _uiState.value.timerState ?: return
        _uiState.value = _uiState.value.copy(timerState = ActivityTimerReducer.resume(current))
    }

    fun finishCurrentTimerActivityAndSave(context: Context, notes: String = "") {
        val currentTimer = _uiState.value.timerState ?: return
        val nextTimer = ActivityTimerReducer.finishCurrentActivity(currentTimer, autoStartNext = true)
        val justFinished = nextTimer.completedItems.lastOrNull() ?: return

        val session = try { SessionManager.getInstance(context) } catch (_: Exception) { null }
        val ex = justFinished.exercise
        val todayStr = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH).format(Date())
        val actualMins = justFinished.actualRoundedMinutes
        val catLabel = PcosPhysicalActivityHelper.categoryForExercise(ex).titleEn
        val statusLabel = if (justFinished.finishedEarly) "Completed Early" else "Completed"
        val readableTime = PcosPhysicalActivityHelper.formatDurationReadable(actualMins, justFinished.actualSeconds)

        if (session != null) {
            val record = ExerciseLogRecord(
                id = "${ex.id}_${System.currentTimeMillis()}",
                exerciseId = ex.id,
                exerciseName = ex.titleEn,
                tamilName = ex.titleTa,
                activityType = catLabel,
                durationMinutes = actualMins,
                date = todayStr,
                completionStatus = statusLabel,
                notes = notes.trim(),
                recordedAtMillis = System.currentTimeMillis(),
                setsReps = "Planned ${justFinished.plannedMinutes} min · Completed $readableTime",
                plannedDurationMinutes = justFinished.plannedMinutes,
                actualDurationSeconds = justFinished.actualSeconds,
                sourceType = "PCOS_ACTIVITY"
            )
            session.saveExerciseLog(record)
            val targetDay = _uiState.value.activeSessionDayNumber ?: _uiState.value.todayDayNumber
            session.markWeeklyExerciseDone(targetDay, ex.id, true)
            refreshHistoryState(session, targetDay)
        }

        if (nextTimer.isFinished) {
            timerJob?.cancel()
            val totalSeconds = nextTimer.completedItems.sumOf { it.actualSeconds }
            val totalLabel = PcosPhysicalActivityHelper.formatDurationReadable(
                durationMinutes = ((totalSeconds + 59) / 60).coerceAtLeast(1),
                actualSeconds = totalSeconds
            )
            _uiState.value = _uiState.value.copy(
                timerState = null,
                activeSessionExercise = null,
                activeSessionDayNumber = null,
                selectedQueue = emptyList()
            )
            val isTa = _uiState.value.selectedLanguage == "ta"
            val msg = if (isTa) {
                "முடிந்தது! மொத்த நேரம்: $totalLabel"
            } else {
                "Saved ${nextTimer.completedItems.size} activity (${totalLabel} total) to history!"
            }
            viewModelScope.launch {
                _uiEvent.emit(ExerciseGuidanceUiEvent.ShowToast(msg))
            }
        } else {
            val nextEx = nextTimer.currentItem?.exercise
            _uiState.value = _uiState.value.copy(
                timerState = nextTimer,
                activeSessionExercise = nextEx
            )
            viewModelScope.launch {
                _uiEvent.emit(
                    ExerciseGuidanceUiEvent.ShowToast("Saved '${ex.titleEn}' ($readableTime). Starting next activity!")
                )
            }
        }
    }

    fun closeGuidedSession() {
        timerJob?.cancel()
        _uiState.value = _uiState.value.copy(
            timerState = null,
            activeSessionExercise = null,
            activeSessionDayNumber = null
        )
    }

    fun recordRestDay(
        context: Context,
        dateIso: String = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).format(Date()),
        notes: String = ""
    ) {
        val session = try { SessionManager.getInstance(context) } catch (_: Exception) { null } ?: return
        val normalizedDate = ActivityHistoryMerger.dateSortKey(dateIso)
        // Avoid duplicating a Rest Day already saved on the exact same date
        val duplicateSameDay = _uiState.value.exerciseHistory.any {
            it.completionStatus.equals("Rest Day", ignoreCase = true) &&
                ActivityHistoryMerger.dateSortKey(it.date) == normalizedDate
        }
        val displayDate = try {
            val parsed = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).parse(normalizedDate)
            if (parsed != null) SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH).format(parsed) else normalizedDate
        } catch (_: Exception) { normalizedDate }

        val lang = _uiState.value.selectedLanguage
        if (duplicateSameDay) {
            val msg = if (lang == "ta") "இந்த நாளில் ஓய்வு நாள் ஏற்கனவே பதிவு செய்யப்பட்டுள்ளது." else "Rest Day already recorded for $displayDate."
            viewModelScope.launch { _uiEvent.emit(ExerciseGuidanceUiEvent.ShowToast(msg)) }
            return
        }

        val record = ExerciseLogRecord(
            id = "rest_${normalizedDate}_${System.currentTimeMillis()}",
            exerciseId = "rest_day",
            exerciseName = "Rest Day",
            tamilName = "ஓய்வு நாள்",
            activityType = PhysicalActivityCategory.REST_DAY.titleEn,
            durationMinutes = 0,
            date = displayDate,
            completionStatus = "Rest Day",
            notes = notes.trim().ifBlank { "Scheduled mindful rest and recovery day." },
            recordedAtMillis = System.currentTimeMillis(),
            setsReps = "Recovery day",
            plannedDurationMinutes = 0,
            actualDurationSeconds = 0,
            sourceType = "PCOS_ACTIVITY"
        )
        session.saveExerciseLog(record)
        refreshHistoryState(session)
        val msg = if (lang == "ta") "ஓய்வு நாள் பதிவு செய்யப்பட்டது ($displayDate)" else "Rest Day saved for $displayDate"
        viewModelScope.launch { _uiEvent.emit(ExerciseGuidanceUiEvent.ShowToast(msg)) }
    }

    fun logBreathingPractice(context: Context, practice: BreathingPractice, durationMinutes: Int) {
        val session = try { SessionManager.getInstance(context) } catch (_: Exception) { null } ?: return
        val mins = durationMinutes.coerceIn(1, 60)
        val todayStr = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH).format(Date())
        val record = ExerciseLogRecord(
            id = "${practice.id}_${System.currentTimeMillis()}",
            exerciseId = practice.id,
            exerciseName = practice.titleEn,
            tamilName = practice.titleTa,
            activityType = PhysicalActivityCategory.BREATHING_RELAXATION.titleEn,
            durationMinutes = mins,
            date = todayStr,
            completionStatus = "Completed",
            notes = "${practice.recommendedRounds} calming rounds",
            recordedAtMillis = System.currentTimeMillis(),
            setsReps = "Planned $mins min · Completed $mins min",
            plannedDurationMinutes = mins,
            actualDurationSeconds = mins * 60,
            sourceType = "PCOS_ACTIVITY"
        )
        session.saveExerciseLog(record)
        refreshHistoryState(session)
        val msg = if (_uiState.value.selectedLanguage == "ta") {
            "மூச்சுப்பயிற்சி சேமிக்கப்பட்டது: ${practice.titleTa}"
        } else {
            "Logged '${practice.titleEn}' ($mins min)!"
        }
        viewModelScope.launch { _uiEvent.emit(ExerciseGuidanceUiEvent.ShowToast(msg)) }
    }

    fun toggleWeeklyExerciseDone(context: Context, dayNumber: Int, exerciseId: String, done: Boolean) {
        val session = try { SessionManager.getInstance(context) } catch (_: Exception) { null } ?: return
        session.markWeeklyExerciseDone(dayNumber, exerciseId, done)
        val updated = _uiState.value.weeklyDoneByDay.toMutableMap()
        updated[dayNumber] = session.getWeeklyExerciseDoneIds(dayNumber)
        _uiState.value = _uiState.value.copy(weeklyDoneByDay = updated)
    }

    fun logCompletedExercise(
        context: Context,
        exercise: GuidedExerciseItem,
        durationMinutes: Int,
        notes: String,
        dayNumber: Int? = null,
        setsRepsSummary: String = ""
    ) {
        val session = try { SessionManager.getInstance(context) } catch (_: Exception) { null } ?: return
        val todayStr = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH).format(Date())
        val plannedMins = resolveDurationForExercise(exercise)
        val actualMins = durationMinutes.coerceIn(1, 180)
        val resolvedSetsReps = setsRepsSummary.ifBlank { "Planned $plannedMins min · Completed $actualMins min" }
        val record = ExerciseLogRecord(
            id = "${exercise.id}_${System.currentTimeMillis()}",
            exerciseId = exercise.id,
            exerciseName = exercise.titleEn,
            tamilName = exercise.titleTa,
            activityType = PcosPhysicalActivityHelper.categoryForExercise(exercise).titleEn,
            durationMinutes = actualMins,
            date = todayStr,
            completionStatus = "Completed",
            notes = notes.trim(),
            recordedAtMillis = System.currentTimeMillis(),
            setsReps = resolvedSetsReps,
            plannedDurationMinutes = plannedMins,
            actualDurationSeconds = actualMins * 60,
            sourceType = "PCOS_ACTIVITY"
        )
        session.saveExerciseLog(record)
        val targetDay = dayNumber ?: _uiState.value.todayDayNumber
        session.markWeeklyExerciseDone(targetDay, exercise.id, true)
        refreshHistoryState(session, targetDay)
        _uiState.value = _uiState.value.copy(
            activeSessionExercise = null,
            activeSessionDayNumber = null,
            timerState = null
        )
        val lang = _uiState.value.selectedLanguage
        val msg = if (lang == "ta") {
            "பயிற்சி பதிவு செய்யப்பட்டது: ${exercise.titleTa}"
        } else {
            "Logged completion: ${exercise.titleEn}"
        }
        viewModelScope.launch {
            _uiEvent.emit(ExerciseGuidanceUiEvent.ShowToast(msg))
        }
    }

    fun updateExerciseHistoryItem(context: Context, updated: ExerciseLogRecord) {
        val session = try { SessionManager.getInstance(context) } catch (_: Exception) { null } ?: return
        if (updated.sourceType != "LIFESTYLE_RECOVERED") {
            session.updateExerciseLog(updated)
            refreshHistoryState(session)
            return
        }

        // Update original Lifestyle Tracking record cleanly without creating duplicate entries
        val userId = session.getUserId()
        val isoDate = ActivityHistoryMerger.dateSortKey(updated.date)
        val activeMinutesStr = if (updated.completionStatus.equals("Rest Day", ignoreCase = true)) {
            "0 minutes"
        } else {
            "${updated.durationMinutes} minutes"
        }
        val activityStr = when {
            updated.completionStatus.equals("Rest Day", ignoreCase = true) -> "Rest Day"
            updated.activityType.contains("Walk", ignoreCase = true) -> "Walking"
            updated.activityType.contains("Yoga", ignoreCase = true) -> "Yoga"
            updated.activityType.contains("Breath", ignoreCase = true) -> "Breathing Exercises"
            else -> updated.exerciseName.ifBlank { "Workout" }
        }

        val updatedLifestyleList = _uiState.value.rawLifestyleRecords.map { existing ->
            val matchesBackend = updated.lifestyleBackendId > 0 && existing.backendId == updated.lifestyleBackendId
            val matchesLocal = updated.lifestyleLocalId.isNotBlank() && existing.id == updated.lifestyleLocalId
            if (matchesBackend || matchesLocal) {
                existing.copy(
                    activity = activityStr,
                    activeMinutes = activeMinutesStr,
                    observations = updated.notes,
                    date = isoDate
                )
            } else existing
        }
        rawSessionExerciseLogs = session.getExerciseLogs()
        val merged = ActivityHistoryMerger.mergeHistory(rawSessionExerciseLogs, updatedLifestyleList)
        _uiState.value = _uiState.value.copy(
            rawLifestyleRecords = updatedLifestyleList,
            exerciseHistory = merged
        )

        if (userId > 0) {
            viewModelScope.launch {
                if (updated.lifestyleBackendId > 0) {
                    lifestyleRepository.saveLifestyleRecord(
                        userId = userId,
                        recordDate = isoDate,
                        sleepHours = updated.sleepHours,
                        stressLevel = updated.stressLevel,
                        activity = activityStr,
                        activeMinutes = activeMinutesStr,
                        hydrationGlasses = updated.hydrationGlasses,
                        observations = updated.notes,
                        existingBackendId = updated.lifestyleBackendId
                    )
                }
                session.cacheSyncedLifestyleRecords(userId, updatedLifestyleList)
            }
        }
    }

    fun deleteExerciseHistoryItem(context: Context, logId: String) {
        val session = try { SessionManager.getInstance(context) } catch (_: Exception) { null } ?: return
        val target = _uiState.value.exerciseHistory.firstOrNull { it.id == logId }
        if (target == null || target.sourceType != "LIFESTYLE_RECOVERED") {
            session.deleteExerciseLog(logId)
            refreshHistoryState(session)
            return
        }

        val userId = session.getUserId()
        val isoDate = ActivityHistoryMerger.dateSortKey(target.date)
        val remainingLifestyle = _uiState.value.rawLifestyleRecords.filterNot { existing ->
            (target.lifestyleBackendId > 0 && existing.backendId == target.lifestyleBackendId) ||
                (target.lifestyleLocalId.isNotBlank() && existing.id == target.lifestyleLocalId)
        }
        session.deleteLifestyleRecordById(target.lifestyleLocalId, isoDate)
        rawSessionExerciseLogs = session.getExerciseLogs()
        _uiState.value = _uiState.value.copy(
            rawLifestyleRecords = remainingLifestyle,
            exerciseHistory = ActivityHistoryMerger.mergeHistory(rawSessionExerciseLogs, remainingLifestyle)
        )

        if (userId > 0 && target.lifestyleBackendId > 0) {
            viewModelScope.launch {
                lifestyleRepository.deleteLifestyleRecord(target.lifestyleBackendId, userId)
            }
        }
    }

    private fun refreshHistoryState(session: SessionManager, updatedDayNumber: Int? = null) {
        rawSessionExerciseLogs = session.getExerciseLogs()
        val merged = ActivityHistoryMerger.mergeHistory(
            guidedLogs = rawSessionExerciseLogs,
            lifestyleRecords = _uiState.value.rawLifestyleRecords
        )
        val updatedDoneMap = if (updatedDayNumber != null) {
            _uiState.value.weeklyDoneByDay.toMutableMap().apply {
                put(updatedDayNumber, session.getWeeklyExerciseDoneIds(updatedDayNumber))
            }
        } else _uiState.value.weeklyDoneByDay

        _uiState.value = _uiState.value.copy(
            exerciseHistory = merged,
            weeklyDoneByDay = updatedDoneMap
        )
    }

    fun onFilterSelected(filter: String) {
        val currentAll = _uiState.value.allRoutines
        _uiState.value = _uiState.value.copy(
            selectedFilter = filter,
            filteredRoutines = filterRoutines(currentAll, filter)
        )
    }

    private fun filterRoutines(routines: List<ExerciseRoutineItem>, filter: String): List<ExerciseRoutineItem> {
        return if (filter == "All") {
            routines
        } else {
            routines.filter { it.category.equals(filter, ignoreCase = true) }
        }
    }

    fun onNavigateBack() {
        viewModelScope.launch {
            _uiEvent.emit(ExerciseGuidanceUiEvent.NavigateBack)
        }
    }

    fun onLogMovement() {
        viewModelScope.launch {
            _uiEvent.emit(ExerciseGuidanceUiEvent.NavigateToLogMovement)
        }
    }

    fun onAskAiAssistant() {
        viewModelScope.launch {
            _uiEvent.emit(ExerciseGuidanceUiEvent.NavigateToAiAssistant)
        }
    }

    private fun getPcosExerciseRoutines(): List<ExerciseRoutineItem> {
        return listOf(
            ExerciseRoutineItem(
                title = "Gentle Pelvic Tilt & Butterfly Stress Release",
                category = "Gentle Stretches",
                durationOrReps = "2 sets of 8–10 slow breaths • 45s rest",
                intensity = "Gentle",
                description = "Calming mat pelvic tilts and butterfly stretches that soothe pelvic tightness, ease cramping, and lower stress without gym strain.",
                steps = listOf(
                    "Lie comfortably on a yoga mat with knees bent and feet hip-width apart.",
                    "Inhale softly; as you exhale, gently tilt your lower back flat into the mat without squeezing hard.",
                    "Release smoothly on the next inhale and repeat 8 slow breath cycles.",
                    "Sit tall in Butterfly Pose with soles of feet together, softening your knees gently toward the floor for 45 seconds."
                ),
                whyItHelps = "Gentle pelvic mobility and slow exhalations calm the nervous system, improve pelvic comfort, and support sustainable stress reduction in PCOS."
            ),
            ExerciseRoutineItem(
                title = "Brisk Low-Impact Walking (LISS)",
                category = "Cardio & Walking",
                durationOrReps = "25 - 35 minutes • 4-5x per week",
                intensity = "Low to Moderate",
                description = "Steady-state conversational pace walking that burns calories and improves circulation without elevating cortisol.",
                steps = listOf(
                    "Wear comfortable supportive footwear and maintain an open chest posture.",
                    "Walk at a steady conversational pace where you can comfortably speak without gasping.",
                    "A 15-20 minute stroll after meals is especially beneficial for flattening post-meal glucose spikes."
                ),
                whyItHelps = "Unlike high-intensity HIIT which can sharply elevate cortisol and trigger inflammation in PCOS, low-impact steady state cardio supports adrenal balance and steady metabolic burn."
            ),
            ExerciseRoutineItem(
                title = "Restorative Yoga: Legs-Up-The-Wall",
                category = "Yoga & Stretch",
                durationOrReps = "8 - 12 minutes • Evening",
                intensity = "Gentle / Restorative",
                description = "A gentle passive inversion (Viparita Karani) that encourages venous return, relieves pelvic tension, and calms the autonomic nervous system.",
                steps = listOf(
                    "Sit sideways close to a wall, gently pivot onto your back, and extend your legs straight up against the wall.",
                    "Rest your arms softly beside you with palms facing up.",
                    "Close your eyes, breathe slowly into your lower belly, and let your hips relax.",
                    "Hold for 8 to 12 minutes, then slowly roll to one side before gently sitting up."
                ),
                whyItHelps = "Directly triggers the parasympathetic 'rest-and-digest' state, reducing cortisol and supporting deeper, more restorative sleep which is crucial for hormonal regulation."
            ),
            ExerciseRoutineItem(
                title = "Pelvic Floor & Core Stabilization (Bird-Dog)",
                category = "Strength & Core",
                durationOrReps = "2 sets of 8 reps per side • 45s rest",
                intensity = "Low to Moderate",
                description = "Controlled isometric core exercise that stabilizes the lumbar spine and pelvic basin without high abdominal pressure.",
                steps = listOf(
                    "Start on hands and knees with wrists under shoulders and knees under hips.",
                    "Engage your deep core gently without holding your breath.",
                    "Simultaneously reach your right arm forward and left leg backward until level with your torso.",
                    "Hold for 2-3 seconds at extension, lower slowly, and alternate to the other side."
                ),
                whyItHelps = "Strengthens deep stabilizing musculature and promotes balanced pelvic blood circulation without straining the abdomen."
            ),
            ExerciseRoutineItem(
                title = "48-Hour Recovery & Sleep Protocol",
                category = "Rest & Recovery",
                durationOrReps = "Scheduled rest days • 7-9 hrs sleep",
                intensity = "Rest",
                description = "Planned recovery ensures hormonal reset and prevents overtraining syndrome.",
                steps = listOf(
                    "Allow at least 48 hours between strenuous resistance training sessions for the same muscle groups.",
                    "On rest days, enjoy gentle recreational movement like casual strolling or gentle foam rolling.",
                    "Aim for 7 to 9 hours of uninterrupted sleep in a cool, dark room.",
                    "Hydrate adequately with water and minerals throughout the day."
                ),
                whyItHelps = "Hormones rebalance and muscle fibers repair during deep sleep. Adequate recovery keeps systemic inflammation low."
            )
        )
    }

    private fun getGeneralExerciseRoutines(): List<ExerciseRoutineItem> {
        return listOf(
            ExerciseRoutineItem(
                title = "Cycle-Phase Mindful Walking",
                category = "Cardio & Walking",
                durationOrReps = "20 - 30 minutes • Daily or 3-4x / week",
                intensity = "Flexible / Low to Moderate",
                description = "A versatile walking routine that adapts effortlessly to whichever phase of your menstrual cycle you are currently experiencing.",
                steps = listOf(
                    "During the menstrual phase, take a leisurely, relaxing stroll to promote circulation without exhaustion.",
                    "During the follicular and ovulatory phases when energy peaks, pick up the pace to a brisk power walk.",
                    "During the luteal phase, return to a moderate, steady tempo focused on fresh air and mood enhancement."
                ),
                whyItHelps = "Promotes pelvic blood flow, helps relieve premenstrual bloating, and triggers natural endorphin release to lift mood."
            ),
            ExerciseRoutineItem(
                title = "Gentle Yoga for Menstrual Cramps (Child's Pose & Cat-Cow)",
                category = "Yoga & Stretch",
                durationOrReps = "10 - 15 minutes • As needed",
                intensity = "Gentle",
                description = "Soothing postures designed to release tension in the lower back, hips, and pelvic muscles during cycle discomfort.",
                steps = listOf(
                    "Kneel on a soft mat with knees spread wide, sink your hips back onto your heels, and walk hands forward into Child's Pose (Balasana).",
                    "Rest your forehead down and take 5 slow, deep breaths into your lower back.",
                    "Transition to hands and knees, alternating between arching your spine upward (Cat) and dipping gently (Cow) with each breath.",
                    "Move slowly and rhythmically for 8-10 cycles."
                ),
                whyItHelps = "Gently stretches the pelvic ligaments and lumbar spine, easing menstrual cramps and alleviating lower-back tightness."
            ),
            ExerciseRoutineItem(
                title = "Light Bodyweight Functional Tone",
                category = "Strength & Core",
                durationOrReps = "2 rounds of 8-10 reps • 45s rest",
                intensity = "Moderate",
                description = "Functional bodyweight movements that support bone density, posture, and energy.",
                steps = listOf(
                    "Perform 8-10 gentle bodyweight or chair-supported squats.",
                    "Perform 8 wall or incline push-ups to tone arms and chest.",
                    "Perform 10 alternating standing calf raises with balance support.",
                    "Finish with standing side stretches and deep diaphragmatic breathing."
                ),
                whyItHelps = "Maintains muscular tone and supports long-term bone density while staying gentle on the body."
            ),
            ExerciseRoutineItem(
                title = "Reclined Butterfly Stretch (Supta Baddha Konasana)",
                category = "Yoga & Stretch",
                durationOrReps = "5 - 8 minutes • Relaxing posture",
                intensity = "Gentle",
                description = "A deeply relaxing supported hip opener that eases pelvic tightness and calms the nervous system.",
                steps = listOf(
                    "Lie comfortably on your back with a small pillow under your head if desired.",
                    "Bring the soles of your feet together and let your knees gently fall open to each side.",
                    "Rest your hands softly on your lower abdomen.",
                    "Inhale deeply feeling your hands rise; exhale slowly feeling tension drain away."
                ),
                whyItHelps = "Opens tight hip flexors, increases oxygenated circulation to pelvic organs, and eases menstrual cramping."
            ),
            ExerciseRoutineItem(
                title = "Hydration & Rest Day Protocol",
                category = "Rest & Recovery",
                durationOrReps = "Full rest • Hydration focus",
                intensity = "Rest",
                description = "Honoring your body's energy levels, particularly on heavier flow or high-fatigue days.",
                steps = listOf(
                    "Sip warm herbal teas such as chamomile, peppermint, or ginger for soothing warmth.",
                    "Prioritize 8+ hours of restful sleep.",
                    "Allow yourself permission to rest without guilt when your body signals fatigue.",
                    "Engage in passive relaxation like reading, warm baths, or meditation."
                ),
                whyItHelps = "Listening to your body during heavy bleeding days prevents fatigue and allows your body to replenish energy naturally."
            )
        )
    }

    fun initWalkingTracker(context: Context) {
        val appContext = context.applicationContext
        val repo = WalkingStepRepository.getInstance(appContext)
        if (walkingSensorController == null) {
            walkingSensorController = WalkingStepSensorController(appContext) { updatedState ->
                refreshWalkingStateFromRepo(appContext, updatedState)
            }
        }
        val controller = walkingSensorController ?: return
        val availability = controller.getSensorAvailability()
        val perm = controller.getPermissionStatus()
        if (perm != ActivityPermissionStatus.DENIED && availability != StepSensorAvailability.UNAVAILABLE) {
            controller.startListening()
        }
        val state = repo.getDailyState()
        _uiState.value = _uiState.value.copy(
            walkingState = state,
            walkingSensorAvailability = availability,
            walkingPermissionStatus = perm,
            walkingDayHistory = repo.getHistoryDays(),
            walkingSessions = repo.getSessionRecords(),
            walkingSessionDisplaySeconds = state.currentSessionDurationSeconds(System.currentTimeMillis())
        )
        syncWalkingDurationTicker()
    }

    fun stopWalkingTracker() {
        walkingSensorController?.stopListening()
        walkingTickerJob?.cancel()
    }

    override fun onCleared() {
        super.onCleared()
        stopWalkingTracker()
    }

    private fun refreshWalkingStateFromRepo(context: Context, overrideState: WalkingDailyState? = null) {
        val repo = WalkingStepRepository.getInstance(context)
        val state = overrideState ?: repo.getDailyState()
        _uiState.value = _uiState.value.copy(
            walkingState = state,
            walkingDayHistory = repo.getHistoryDays(),
            walkingSessions = repo.getSessionRecords(),
            walkingSessionDisplaySeconds = state.currentSessionDurationSeconds(System.currentTimeMillis())
        )
    }

    private fun syncWalkingDurationTicker() {
        walkingTickerJob?.cancel()
        val active = _uiState.value.walkingState.activeSession
        if (active != null && !active.isPaused) {
            walkingTickerJob = viewModelScope.launch {
                while (true) {
                    delay(1000L)
                    val cur = _uiState.value.walkingState
                    if (cur.activeSession == null || cur.activeSession.isPaused) break
                    _uiState.value = _uiState.value.copy(
                        walkingSessionDisplaySeconds = cur.currentSessionDurationSeconds(System.currentTimeMillis())
                    )
                }
            }
        }
    }

    fun setWalkingGoal(context: Context, goalSteps: Int) {
        val appContext = context.applicationContext
        val outcome = WalkingStepRepository.getInstance(appContext).setDailyGoal(goalSteps)
        if (outcome.shouldNotifyGoalReached) {
            walkingSensorController?.dispatchGoalNotification(outcome.updatedState)
        }
        refreshWalkingStateFromRepo(appContext, outcome.updatedState)
        val msg = if (_uiState.value.selectedLanguage == "ta") {
            "நடை இலக்கு ${goalSteps} அடிகளாக மாற்றப்பட்டது"
        } else {
            "Daily walking goal set to ${com.simats.enhancedcyclecareai.domain.guidance.WalkingStepCounterReducer.formatStepCount(outcome.updatedState.dailyGoalSteps)} steps"
        }
        viewModelScope.launch { _uiEvent.emit(ExerciseGuidanceUiEvent.ShowToast(msg)) }
    }

    fun startWalkingSession(context: Context) {
        val appContext = context.applicationContext
        initWalkingTracker(appContext)
        val next = WalkingStepRepository.getInstance(appContext).startSession()
        refreshWalkingStateFromRepo(appContext, next)
        syncWalkingDurationTicker()
    }

    fun pauseWalkingSession(context: Context) {
        val appContext = context.applicationContext
        val next = WalkingStepRepository.getInstance(appContext).pauseSession()
        refreshWalkingStateFromRepo(appContext, next)
        walkingTickerJob?.cancel()
    }

    fun resumeWalkingSession(context: Context) {
        val appContext = context.applicationContext
        walkingSensorController?.startListening()
        val next = WalkingStepRepository.getInstance(appContext).resumeSession()
        refreshWalkingStateFromRepo(appContext, next)
        syncWalkingDurationTicker()
    }

    fun finishWalkingSession(context: Context) {
        val appContext = context.applicationContext
        walkingTickerJob?.cancel()
        val outcome = WalkingStepRepository.getInstance(appContext).finishSession()
        if (outcome != null) {
            if (outcome.shouldNotifyGoalReached) {
                walkingSensorController?.dispatchGoalNotification(outcome.updatedState)
            }
            refreshWalkingStateFromRepo(appContext, outcome.updatedState)
            SessionManager.getInstance(appContext).let { refreshHistoryState(it) }
            val stepsFmt = com.simats.enhancedcyclecareai.domain.guidance.WalkingStepCounterReducer.formatStepCount(
                outcome.completedSession.sessionSteps
            )
            val msg = if (_uiState.value.selectedLanguage == "ta") {
                "நடைபயிற்சி சேமிக்கப்பட்டது ($stepsFmt அடிகள்)"
            } else {
                "Walking session saved ($stepsFmt steps)!"
            }
            viewModelScope.launch { _uiEvent.emit(ExerciseGuidanceUiEvent.ShowToast(msg)) }
        }
    }
}
