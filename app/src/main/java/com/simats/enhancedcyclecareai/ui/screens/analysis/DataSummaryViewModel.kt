package com.simats.enhancedcyclecareai.ui.screens.analysis

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.enhancedcyclecareai.data.repository.CycleRepository
import com.simats.enhancedcyclecareai.data.repository.LifestyleRepository
import com.simats.enhancedcyclecareai.data.repository.ProfileRepository
import com.simats.enhancedcyclecareai.data.repository.SymptomRepository
import com.simats.enhancedcyclecareai.data.session.SessionManager
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed interface DataSummaryUiEvent {
    data object NavigateBack : DataSummaryUiEvent
    data object NavigateToPreprocessing : DataSummaryUiEvent
    data object NavigateToGuidance : DataSummaryUiEvent
    data object NavigateToSymptomNutrition : DataSummaryUiEvent

    // 4 Edit actions
    data object NavigateToCycleTracking : DataSummaryUiEvent
    data object NavigateToSymptomTracking : DataSummaryUiEvent
    data object NavigateToLifestyleTracking : DataSummaryUiEvent
    data object NavigateToDietaryPreferences : DataSummaryUiEvent

    // 4 View recorded details actions
    data object NavigateToCycleDetails : DataSummaryUiEvent
    data object NavigateToSymptomDetails : DataSummaryUiEvent
    data object NavigateToLifestyleDetails : DataSummaryUiEvent
    data object NavigateToDietaryDetails : DataSummaryUiEvent
}

data class DataSummarySectionState(
    val title: String,
    val subtitle: String,
    val explanation: String = "",
    val lines: List<String>,
    val hasRecords: Boolean,
    val primaryButtonText: String = "View Details",
    val secondaryButtonText: String = "Update"
)

data class DataSummaryUiState(
    val lastUpdatedText: String = "Loading saved records...",
    val cycleState: DataSummarySectionState = DataSummarySectionState(
        title = "Period & Cycle History",
        subtitle = "Checking recorded cycles...",
        explanation = "Tracks your period dates and cycle lengths over time to understand your natural rhythm and detect variations.",
        lines = listOf("Loading your cycle records..."),
        hasRecords = false,
        primaryButtonText = "View Cycle History",
        secondaryButtonText = "Log Period"
    ),
    val symptomState: DataSummarySectionState = DataSummarySectionState(
        title = "Symptoms I Experienced",
        subtitle = "Checking recorded symptoms...",
        explanation = "Monitors physical and emotional symptoms across your cycle to identify recurring trends and phase-related patterns.",
        lines = listOf("Loading your symptom entries..."),
        hasRecords = false,
        primaryButtonText = "View Symptom History",
        secondaryButtonText = "Log Symptoms"
    ),
    val lifestyleState: DataSummarySectionState = DataSummarySectionState(
        title = "My Lifestyle Records",
        subtitle = "Checking daily lifestyle log...",
        explanation = "Tracks your daily sleep, stress, activity, and hydration to see how daily habits support cycle regularity.",
        lines = listOf("Loading your lifestyle records..."),
        hasRecords = false,
        primaryButtonText = "View Lifestyle History",
        secondaryButtonText = "Log Daily Lifestyle"
    ),
    val dietaryState: DataSummarySectionState = DataSummarySectionState(
        title = "My Food & Nutrition Records",
        subtitle = "Dietary profile & meal log entries",
        explanation = "Connects your dietary preferences, food allergies, and daily meal records with cycle nutrition to support hormonal balance.",
        lines = listOf("Loading your dietary preferences..."),
        hasRecords = false,
        primaryButtonText = "View Dietary & Meal History",
        secondaryButtonText = "Edit Food Preferences"
    ),
    val guidanceButtonText: String = "View Menstrual Wellness Guidance",
    val userExperienceType: SessionManager.UserExperienceType = SessionManager.UserExperienceType.GENERAL_MENSTRUAL_HEALTH,
    val isLoading: Boolean = false
)

class DataSummaryViewModel(
    private val cycleRepository: CycleRepository = CycleRepository(),
    private val symptomRepository: SymptomRepository = SymptomRepository(),
    private val profileRepository: ProfileRepository = ProfileRepository(),
    private val lifestyleRepository: LifestyleRepository = LifestyleRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(DataSummaryUiState())
    val uiState: StateFlow<DataSummaryUiState> = _uiState.asStateFlow()

    private val _selectedTab = MutableStateFlow("Insights")
    val selectedTab: StateFlow<String> = _selectedTab.asStateFlow()

    private val _uiEvent = Channel<DataSummaryUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<DataSummaryUiEvent> = _uiEvent.receiveAsFlow()

    fun loadSummaryData(context: Context) {
        val session = try {
            SessionManager.getInstance(context)
        } catch (_: Exception) {
            null
        }
        val userId = session?.getUserId() ?: -1
        val userExp = session?.getUserExperienceType() ?: SessionManager.UserExperienceType.GENERAL_MENSTRUAL_HEALTH
        val guidanceBtnText = if (userExp == SessionManager.UserExperienceType.PCOS_SUPPORTIVE_CARE) {
            "View PCOS Supportive Guidance"
        } else {
            "View Menstrual Wellness Guidance"
        }

        val timeStamp = SimpleDateFormat("d MMM yyyy · h:mm a", Locale.ENGLISH).format(Date())
        _uiState.update {
            it.copy(
                lastUpdatedText = "Updated $timeStamp",
                isLoading = true,
                userExperienceType = userExp,
                guidanceButtonText = guidanceBtnText
            )
        }

        // 1. Lifestyle (from SessionManager)
        try {
            val session = SessionManager.getInstance(context)
            val allLifestyle = session.getAllLifestyleRecords()
            if (allLifestyle.isNotEmpty()) {
                val latest = allLifestyle.first()
                val sleepHours = latest.sleepHours.coerceIn(0, 24)
                val stressLevel = latest.stressLevel.coerceIn(0, 5)
                val stressDesc = when (stressLevel) {
                    0 -> "Very Low"
                    1 -> "Low"
                    2 -> "Mild"
                    3 -> "Moderate"
                    4 -> "High"
                    5 -> "Very High"
                    else -> "Moderate"
                }
                val activity = latest.activity
                val minutes = latest.activeMinutes
                val water = latest.hydration
                val date = latest.date.ifBlank { "Recent session" }
                val obs = latest.observations

                val avgSleep = allLifestyle.map { it.sleepHours }.average()
                val avgStress = allLifestyle.map { it.stressLevel }.average()
                val historyCount = allLifestyle.size

                val lines = mutableListOf(
                    "Latest entry ($date): $sleepHours hrs sleep · Stress $stressLevel/5 ($stressDesc)",
                    "Daily habits: $activity ($minutes) · $water glasses water",
                    "Logged history: $historyCount record${if (historyCount == 1) "" else "s"} (avg sleep: ${String.format(Locale.ENGLISH, "%.1f", avgSleep)} hrs, avg stress: ${String.format(Locale.ENGLISH, "%.1f", avgStress)}/5)"
                )
                if (obs.isNotBlank()) {
                    lines.add("Notes: \"${obs.take(65)}${if (obs.length > 65) "…" else ""}\"")
                }

                _uiState.update { state ->
                    state.copy(
                        lifestyleState = DataSummarySectionState(
                            title = "My Lifestyle Records",
                            subtitle = "$historyCount daily lifestyle ${if (historyCount == 1) "entry" else "entries"} recorded",
                            explanation = "Daily sleep, stress, hydration, and activity levels help evaluate how your daily routine supports hormonal recovery.",
                            lines = lines,
                            hasRecords = true,
                            primaryButtonText = "View Lifestyle History",
                            secondaryButtonText = "Log Daily Lifestyle"
                        )
                    )
                }
            } else {
                _uiState.update { state ->
                    state.copy(
                        lifestyleState = DataSummarySectionState(
                            title = "My Lifestyle Records",
                            subtitle = "No lifestyle entries recorded yet",
                            explanation = "Daily sleep, stress, hydration, and activity levels help evaluate how your daily routine supports hormonal recovery.",
                            lines = listOf(
                                "No daily lifestyle records found yet",
                                "Logging sleep hours, stress, and hydration helps evaluate your recovery patterns"
                            ),
                            hasRecords = false,
                            primaryButtonText = "View Lifestyle History",
                            secondaryButtonText = "Log Daily Lifestyle"
                        )
                    )
                }
            }
        } catch (_: Exception) {}

        // 2. Dietary Preferences & Nutrition Records (from SessionManager & ProfileRepository)
        try {
            val session = SessionManager.getInstance(context)
            val diet = session.getEatingStyle().ifBlank { "Vegetarian / Balanced" }
            val cuisine = session.getPreferredMealStyle().ifBlank { "Home-style" }
            val allergies = session.getFoodAllergies().ifBlank { "None reported" }
            val restrictions = session.getFoodRestrictions().ifBlank { "None" }
            val dislikes = session.getDislikedFoods().ifBlank { "None" }
            val cachedMeals = if (userId > 0) session.getCachedMealLogs(userId) else emptyList()
            val mealCount = cachedMeals.size

            val nutritionLines = mutableListOf(
                "Dietary style: $diet · Cuisine: $cuisine",
                "Allergies & restrictions: $allergies | $restrictions",
                if (mealCount > 0) "$mealCount meal log ${if (mealCount == 1) "entry" else "entries"} recorded in daily nutrition tracker"
                else "Preferences saved for personalized meal and nutrition recommendations"
            )

            _uiState.update { state ->
                state.copy(
                    dietaryState = DataSummarySectionState(
                        title = "My Food & Nutrition Records",
                        subtitle = if (mealCount > 0) "$mealCount meal logs & active food preferences" else "Active dietary profile for cycle nutrition",
                        explanation = "Connects your food choices, allergies, and daily meal records with cycle nutrition to support hormone balance and steady energy.",
                        lines = nutritionLines,
                        hasRecords = true,
                        primaryButtonText = "View Food & Nutrition History",
                        secondaryButtonText = "Edit Food Preferences"
                    )
                )
            }
        } catch (_: Exception) {}

        if (userId > 0) {
            viewModelScope.launch {
                // Fetch Lifestyle History from MySQL and refresh summary card
                val lifestyleResult = lifestyleRepository.getLifestyleHistory(userId)
                lifestyleResult.onSuccess { apiList ->
                    val mapped = apiList.map { LifestyleRepository.toSessionRecord(it) }
                    session?.cacheSyncedLifestyleRecords(userId, mapped)
                    val allLifestyle = session?.getAllLifestyleRecords() ?: mapped
                    if (allLifestyle.isNotEmpty()) {
                        val latest = allLifestyle.first()
                        val sleepHours = latest.sleepHours.coerceIn(0, 24)
                        val stressLevel = latest.stressLevel.coerceIn(0, 5)
                        val stressDesc = when (stressLevel) {
                            0 -> "Very Low"
                            1 -> "Low"
                            2 -> "Mild"
                            3 -> "Moderate"
                            4 -> "High"
                            5 -> "Very High"
                            else -> "Moderate"
                        }
                        val date = latest.date.ifBlank { "Recent session" }
                        val avgSleep = allLifestyle.map { it.sleepHours }.average()
                        val avgStress = allLifestyle.map { it.stressLevel }.average()
                        val historyCount = allLifestyle.size
                        val lines = mutableListOf(
                            "Latest entry ($date): $sleepHours hrs sleep · Stress $stressLevel/5 ($stressDesc)",
                            "Daily habits: ${latest.activity} (${latest.activeMinutes}) · ${latest.hydration} glasses water",
                            "Logged history: $historyCount record${if (historyCount == 1) "" else "s"} (avg sleep: ${String.format(Locale.ENGLISH, "%.1f", avgSleep)} hrs, avg stress: ${String.format(Locale.ENGLISH, "%.1f", avgStress)}/5)"
                        )
                        if (latest.observations.isNotBlank()) {
                            lines.add("Notes: \"${latest.observations.take(65)}${if (latest.observations.length > 65) "…" else ""}\"")
                        }
                        _uiState.update { state ->
                            state.copy(
                                lifestyleState = DataSummarySectionState(
                                    title = "My Lifestyle Records",
                                    subtitle = "$historyCount daily lifestyle ${if (historyCount == 1) "entry" else "entries"} recorded",
                                    explanation = "Daily sleep, stress, hydration, and activity levels help evaluate how your daily routine supports hormonal recovery.",
                                    lines = lines,
                                    hasRecords = true,
                                    primaryButtonText = "View Lifestyle History",
                                    secondaryButtonText = "Log Daily Lifestyle"
                                )
                            )
                        }
                    } else {
                        _uiState.update { state ->
                            state.copy(
                                lifestyleState = state.lifestyleState.copy(
                                    subtitle = "No lifestyle entries recorded yet",
                                    lines = listOf(
                                        "No daily lifestyle records found yet",
                                        "Logging sleep hours, stress, and hydration helps evaluate your recovery patterns"
                                    ),
                                    hasRecords = false
                                )
                            )
                        }
                    }
                }

                // Fetch Cycle History
                val cycleResult = cycleRepository.getCycleHistory(userId)
                cycleResult.onSuccess { cycles ->
                    if (cycles.isNotEmpty()) {
                        val count = cycles.size
                        val lastCycle = cycles.firstOrNull()
                        val lastPeriodInfo = if (lastCycle != null) {
                            if (!lastCycle.periodEndDate.isNullOrBlank()) {
                                "Last period: ${lastCycle.periodStartDate} to ${lastCycle.periodEndDate}"
                            } else {
                                "Last period started: ${lastCycle.periodStartDate}"
                            }
                        } else {
                            "Recent cycle recorded"
                        }

                        // Calculate cycle lengths between consecutive period start dates
                        val cycleLengths = mutableListOf<Int>()
                        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                        for (i in 0 until cycles.size - 1) {
                            try {
                                val curr = dateFormat.parse(cycles[i].periodStartDate)
                                val prev = dateFormat.parse(cycles[i + 1].periodStartDate)
                                if (curr != null && prev != null) {
                                    val diff = java.util.concurrent.TimeUnit.MILLISECONDS.toDays(curr.time - prev.time).toInt()
                                    if (diff in 15..90) {
                                        cycleLengths.add(diff)
                                    }
                                }
                            } catch (_: Exception) {}
                        }

                        val lengthRange = if (cycleLengths.isNotEmpty()) "${cycleLengths.minOrNull()}–${cycleLengths.maxOrNull()} days" else "28–35 days typical"
                        val avgLength = if (cycleLengths.isNotEmpty()) "${cycleLengths.average().toInt()} days" else "Recorded"
                        val rhythmText = if (cycleLengths.size >= 2) {
                            val variation = (cycleLengths.maxOrNull() ?: 0) - (cycleLengths.minOrNull() ?: 0)
                            if (variation > 7) "Varied cycle length ($variation days variation across cycles)"
                            else "Consistent cycle length ($variation days variation)"
                        } else {
                            "Cycle baseline establishing"
                        }

                        val prolongedStatus = com.simats.enhancedcyclecareai.domain.analysis.ProlongedCycleEvaluator.evaluate(cycles)
                        val currentCycleLine = if (prolongedStatus.isOngoingCycle) {
                            "Current cycle length: ${prolongedStatus.daysSinceLastStart} days since ${prolongedStatus.lastStartFormatted} (Cycle Day ${prolongedStatus.currentCycleDay})"
                        } else {
                            lastPeriodInfo
                        }
                        val summaryLines = buildList {
                            add(currentCycleLine)
                            add("Completed interval range: $lengthRange (average: $avgLength)")
                            add("Cycle rhythm: $rhythmText")
                            if (prolongedStatus.alertLevel != com.simats.enhancedcyclecareai.domain.analysis.ProlongedCycleAlertLevel.NONE) {
                                add("Red calendar indicator: ${prolongedStatus.bannerMessage}")
                            }
                        }

                        _uiState.update { state ->
                            state.copy(
                                cycleState = DataSummarySectionState(
                                    title = "Period & Cycle History",
                                    subtitle = "$count recorded cycle${if (count == 1) "" else "s"}",
                                    explanation = "Recording period start dates tracks your current cycle length cleanly. After 60 days without a new period start, a red calendar indicator appears (completed past cycles are never marked ongoing).",
                                    lines = summaryLines,
                                    hasRecords = true,
                                    primaryButtonText = "View Cycle History",
                                    secondaryButtonText = "Log Period"
                                )
                            )
                        }
                    } else {
                        _uiState.update { state ->
                            state.copy(
                                cycleState = DataSummarySectionState(
                                    title = "Period & Cycle History",
                                    subtitle = "No recorded cycles yet",
                                    explanation = "Recording period start and end dates reveals your cycle length and variation over time.",
                                    lines = listOf(
                                        "No period dates logged yet in your account",
                                        "Logging at least two cycles helps identify your cycle length and rhythm"
                                    ),
                                    hasRecords = false,
                                    primaryButtonText = "View Cycle History",
                                    secondaryButtonText = "Log Period"
                                )
                            )
                        }
                    }
                }

                // Fetch Symptom History
                val symptomResult = symptomRepository.getSymptomHistory(userId)
                symptomResult.onSuccess { symptoms ->
                    if (symptoms.isNotEmpty()) {
                        val count = symptoms.size
                        val uniqueSymptoms = symptoms.map { it.symptomName }.distinct()
                        val topSymptom = symptoms.groupBy { it.symptomName }.maxByOrNull { it.value.size }?.key ?: symptoms.first().symptomName
                        val recentLines = symptoms.take(2).map { s ->
                            "${s.symptomName} · severity ${s.severity} on ${s.symptomDate}"
                        }

                        val lines = mutableListOf(
                            "$count symptom entries recorded across ${uniqueSymptoms.size} distinct symptoms",
                            "Most frequent symptom: $topSymptom"
                        )
                        lines.addAll(recentLines)

                        _uiState.update { state ->
                            state.copy(
                                symptomState = DataSummarySectionState(
                                    title = "Symptoms I Experienced",
                                    subtitle = "$count recorded symptom ${if (count == 1) "entry" else "entries"}",
                                    explanation = "Tracking physical and emotional symptoms helps identify recurring trends and phase-related patterns.",
                                    lines = lines,
                                    hasRecords = true,
                                    primaryButtonText = "View Symptom History",
                                    secondaryButtonText = "Log Symptoms"
                                )
                            )
                        }
                    } else {
                        _uiState.update { state ->
                            state.copy(
                                symptomState = DataSummarySectionState(
                                    title = "Symptoms I Experienced",
                                    subtitle = "No symptoms recorded yet",
                                    explanation = "Tracking physical and emotional symptoms helps identify recurring trends and phase-related patterns.",
                                    lines = listOf(
                                        "No symptoms logged yet in your account",
                                        "Log cramps, fatigue, bloating, or headache in Symptom Tracking"
                                    ),
                                    hasRecords = false,
                                    primaryButtonText = "View Symptom History",
                                    secondaryButtonText = "Log Symptoms"
                                )
                            )
                        }
                    }
                }

                // Fetch updated profile for dietary preferences
                val profileResult = profileRepository.fetchProfile(userId)
                profileResult.onSuccess { resp ->
                    resp.profile?.let { p ->
                        val diet = (p.eatingStyle ?: p.dietaryPreference ?: "Vegetarian / Balanced").ifBlank { "Vegetarian / Balanced" }
                        val cuisine = (p.preferredMealStyle ?: "Home-style").ifBlank { "Home-style" }
                        val allergies = (p.foodAllergies ?: "None reported").ifBlank { "None reported" }
                        val restrictions = (p.foodRestrictions ?: "None").ifBlank { "None" }
                        val dislikes = (p.dislikedFoods ?: "None").ifBlank { "None" }
                        val cachedMeals = session?.getCachedMealLogs(userId) ?: emptyList()
                        val mealCount = cachedMeals.size

                        val nutritionLines = mutableListOf(
                            "Dietary style: $diet · Cuisine: $cuisine",
                            "Allergies & restrictions: $allergies | $restrictions",
                            if (mealCount > 0) "$mealCount meal log ${if (mealCount == 1) "entry" else "entries"} recorded in daily nutrition tracker"
                            else "Preferences saved for personalized meal and nutrition recommendations"
                        )

                        _uiState.update { state ->
                            state.copy(
                                dietaryState = DataSummarySectionState(
                                    title = "My Food & Nutrition Records",
                                    subtitle = if (mealCount > 0) "$mealCount meal logs & active food preferences" else "Active dietary profile for cycle nutrition",
                                    explanation = "Connects your food choices, allergies, and daily meal records with cycle nutrition to support hormone balance and steady energy.",
                                    lines = nutritionLines,
                                    hasRecords = true,
                                    primaryButtonText = "View Food & Nutrition History",
                                    secondaryButtonText = "Edit Food Preferences"
                                )
                            )
                        }
                    }
                }

                _uiState.update { it.copy(isLoading = false) }
            }
        } else {
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    // ── Navigation Action Triggers ───────────────────────────────────

    fun onEditSection(sectionName: String) {
        when {
            sectionName.contains("Cycle", ignoreCase = true) -> onEditCycleHistory()
            sectionName.contains("Symptom", ignoreCase = true) -> onEditSymptoms()
            sectionName.contains("Lifestyle", ignoreCase = true) -> onEditLifestyle()
            sectionName.contains("Diet", ignoreCase = true) -> onEditDietaryPreferences()
            else -> onEditCycleHistory()
        }
    }

    fun onViewDetails(sectionName: String) {
        when {
            sectionName.contains("Cycle", ignoreCase = true) -> onViewCycleDetails()
            sectionName.contains("Symptom", ignoreCase = true) -> onViewSymptomDetails()
            sectionName.contains("Lifestyle", ignoreCase = true) -> onViewLifestyleDetails()
            sectionName.contains("Diet", ignoreCase = true) -> onViewDietaryDetails()
            else -> onViewCycleDetails()
        }
    }

    fun onEditCycleHistory() {
        _uiEvent.trySend(DataSummaryUiEvent.NavigateToCycleTracking)
    }

    fun onViewCycleDetails() {
        _uiEvent.trySend(DataSummaryUiEvent.NavigateToCycleDetails)
    }

    fun onEditSymptoms() {
        _uiEvent.trySend(DataSummaryUiEvent.NavigateToSymptomTracking)
    }

    fun onViewSymptomDetails() {
        _uiEvent.trySend(DataSummaryUiEvent.NavigateToSymptomDetails)
    }

    fun onEditLifestyle() {
        _uiEvent.trySend(DataSummaryUiEvent.NavigateToLifestyleTracking)
    }

    fun onViewLifestyleDetails() {
        _uiEvent.trySend(DataSummaryUiEvent.NavigateToLifestyleDetails)
    }

    fun onEditDietaryPreferences() {
        _uiEvent.trySend(DataSummaryUiEvent.NavigateToDietaryPreferences)
    }

    fun onViewDietaryDetails() {
        _uiEvent.trySend(DataSummaryUiEvent.NavigateToDietaryDetails)
    }

    fun onGuidanceClicked() {
        _uiEvent.trySend(DataSummaryUiEvent.NavigateToGuidance)
    }

    fun onAnalyzePatternsClicked() {
        _uiEvent.trySend(DataSummaryUiEvent.NavigateToPreprocessing)
    }

    fun onSymptomNutritionClicked() {
        _uiEvent.trySend(DataSummaryUiEvent.NavigateToSymptomNutrition)
    }

    fun onBackClicked() {
        _uiEvent.trySend(DataSummaryUiEvent.NavigateBack)
    }
}
