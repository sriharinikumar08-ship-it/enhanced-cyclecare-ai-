package com.simats.enhancedcyclecareai.ui.screens.analysis

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.enhancedcyclecareai.R
import com.simats.enhancedcyclecareai.data.model.CycleRecord
import com.simats.enhancedcyclecareai.data.model.MealLogItem
import com.simats.enhancedcyclecareai.data.model.SymptomRecord
import com.simats.enhancedcyclecareai.data.repository.CycleRepository
import com.simats.enhancedcyclecareai.data.repository.NutritionRepository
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
import kotlin.math.roundToInt

sealed interface SymptomNutritionAnalysisUiEvent {
    data object NavigateBack : SymptomNutritionAnalysisUiEvent
    data class ShowToast(val message: String) : SymptomNutritionAnalysisUiEvent
}

data class WeeklyActivityItem(
    val weekRange: String,
    val entryCount: String,
    val severityValue: Float, // out of 5
    val severityText: String,
    val mealLoggedValue: Int, // out of 28
    val mealLoggedText: String
)

data class ContextItem(
    val title: String,
    val description: String,
    val iconRes: Int
)

data class SymptomNutritionAnalysisUiState(
    val subtitle: String = "INSIGHTS • SCRIPT & MEAL PATTERN ANALYSIS",
    val title: String = "Symptom & nutrition analytics",
    val dateRangeText: String = "01–21 OCT 2024",
    val symptomCategories: List<String> = listOf("All symptoms", "Cramps", "Fatigue", "Bloating"),
    val selectedSymptomCategory: String = "All symptoms",
    val warningText: String = "These are observations, not proof of food causing symptom changes. Timing overlaps do not establish cause and effect.",
    val activityTitle: String = "Symptoms and meal activity",
    val activitySubtitle: String = "Weekly averages from recorded entries only",
    val severityBadge: String = "Symptom severity: 0–5",
    val mealBadge: String = "Meal slots logged: 0–28",
    val weeklyActivities: List<WeeklyActivityItem> = listOf(
        WeeklyActivityItem("1–7 Oct", "3 symptom entries", 3.2f, "3.2 / 5", 18, "18 / 28"),
        WeeklyActivityItem("8–14 Oct", "5 symptom entries", 2.8f, "2.8 / 5", 20, "20 / 28"),
        WeeklyActivityItem("15–21 Oct", "4 symptom entries", 2.1f, "2.1 / 5", 24, "24 / 28")
    ),
    val activityFooter: String = "Stack bar colors: 2/5 average symptom severity (dark purple bar), 0/28 meal activity measure logging (dark teal bar).",
    val suggestionTitle: String = "What the entries suggest",
    val suggestionBody: String = "Averages recorded symptom severity was lower in later weeks while meal logging increased. Three weeks of incomplete, self-reported entries are too limited to explain why.",
    val suggestionTag: String = "Observation pattern only",
    val contextTitle: String = "Other context matters",
    val contextItems: List<ContextItem> = listOf(
        ContextItem("Sleep and stress vary too", "Your latest sleep entry is 6.5 h with moderate stress.", R.drawable.ic_clock),
        ContextItem("Cycle timing can affect symptoms", "Your period was first due within the last two weeks.", R.drawable.ic_calendar),
        ContextItem("Not all days are recorded", "12 symptom entries across the displayed period.", R.drawable.ic_clipboard_info)
    ),
    val footerDisclaimer: String = "Keep recording how you feel and what you eat without assuming a future responsible for a change. Discuss ongoing symptoms with a professional."
)

class SymptomNutritionAnalysisViewModel(
    private val nutritionRepository: NutritionRepository = NutritionRepository(),
    private val symptomRepository: SymptomRepository = SymptomRepository(),
    private val cycleRepository: CycleRepository = CycleRepository()
) : ViewModel() {

    private val apiDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH)
    private val displayDateFormat = SimpleDateFormat("d MMM yyyy", Locale.ENGLISH)
    private val shortDateFormat = SimpleDateFormat("d MMM", Locale.ENGLISH)

    private val _uiState = MutableStateFlow(SymptomNutritionAnalysisUiState())
    val uiState: StateFlow<SymptomNutritionAnalysisUiState> = _uiState.asStateFlow()

    private val _selectedTab = MutableStateFlow("Insights")
    val selectedTab: StateFlow<String> = _selectedTab.asStateFlow()

    private val _uiEvent = MutableSharedFlow<SymptomNutritionAnalysisUiEvent>()
    val uiEvent: SharedFlow<SymptomNutritionAnalysisUiEvent> = _uiEvent.asSharedFlow()

    private var cachedMeals: List<MealLogItem> = emptyList()
    private var cachedSymptoms: List<SymptomRecord> = emptyList()
    private var cachedCycles: List<CycleRecord> = emptyList()
    private var cachedLifestyles: List<SessionManager.LifestyleRecord> = emptyList()
    private var selectedCategory: String = "All symptoms"

    fun loadAnalysisData(context: Context) {
        val userId = try {
            SessionManager.getInstance(context).getUserId()
        } catch (_: Exception) {
            -1
        }

        if (userId <= 0) return

        viewModelScope.launch {
            try {
                val mealsResult = nutritionRepository.getMealLogs(userId)
                val symptomsResult = symptomRepository.getSymptomHistory(userId)
                val cyclesResult = cycleRepository.getCycleHistory(userId)
                val lifestyles = try {
                    SessionManager.getInstance(context).getAllLifestyleRecords()
                } catch (_: Exception) {
                    emptyList()
                }

                cachedMeals = mealsResult.getOrDefault(emptyList())
                cachedSymptoms = symptomsResult.getOrDefault(emptyList())
                cachedCycles = cyclesResult.getOrDefault(emptyList())
                cachedLifestyles = lifestyles

                recomputeUiState()
            } catch (e: Exception) {
                _uiEvent.emit(SymptomNutritionAnalysisUiEvent.ShowToast("Error loading analysis data: ${e.message}"))
            }
        }
    }

    private fun recomputeUiState() {
        // Deduplicate meal records by id
        val distinctMeals = cachedMeals.distinctBy { it.id }

        // Find date range
        val mealDates = distinctMeals.mapNotNull { parseDate(it.loggedDate) }
        val symptomDates = cachedSymptoms.mapNotNull { parseDate(it.symptomDate) }
        val allDates = (mealDates + symptomDates).sorted()

        val dateRangeText = if (allDates.isEmpty()) {
            "No entries recorded yet"
        } else {
            val first = allDates.first()
            val last = allDates.last()
            if (first == last) {
                displayDateFormat.format(first)
            } else {
                "${shortDateFormat.format(first)} – ${displayDateFormat.format(last)}"
            }
        }

        // Extract distinct symptom names for chips
        val rawSymptomNames = cachedSymptoms.map { it.symptomName.trim() }
            .filter { it.isNotBlank() }
            .distinct()
        val symptomCategories = listOf("All symptoms") + if (rawSymptomNames.isNotEmpty()) rawSymptomNames else listOf("Cramps", "Fatigue", "Bloating")

        // Filter symptoms according to selected category chip
        val filteredSymptoms = if (selectedCategory == "All symptoms") {
            cachedSymptoms
        } else {
            cachedSymptoms.filter { it.symptomName.equals(selectedCategory, ignoreCase = true) }
        }

        // Eaten meals vs skipped meals
        val eatenMeals = distinctMeals.filter { !isSkippedMeal(it) && it.mealTitle.isNotBlank() }
        val skippedMeals = distinctMeals.filter { isSkippedMeal(it) }
        val eatenFoods = eatenMeals.map { log ->
            val notes = log.notes ?: ""
            val match = Regex("Actual:\\s*([^|]+)", RegexOption.IGNORE_CASE).find(notes)
            val actual = match?.groupValues?.get(1)?.trim()
            if (!actual.isNullOrBlank() && !actual.equals("none", ignoreCase = true) && !actual.equals("none (skipped)", ignoreCase = true)) {
                actual
            } else {
                log.mealTitle.trim()
            }
        }.filter { it.isNotBlank() && !it.equals("skipped", ignoreCase = true) }.distinct()

        val breakfastCount = distinctMeals.count { it.mealCategory.equals("Breakfast", ignoreCase = true) }
        val lunchCount = distinctMeals.count { it.mealCategory.equals("Lunch", ignoreCase = true) }
        val snacksCount = distinctMeals.count { it.mealCategory.equals("Snacks", ignoreCase = true) }
        val dinnerCount = distinctMeals.count { it.mealCategory.equals("Dinner", ignoreCase = true) }

        // Compute Weekly Activities
        val weeklyActivities: List<WeeklyActivityItem>
        if (allDates.isEmpty()) {
            weeklyActivities = listOf(
                WeeklyActivityItem("Week 1", "0 symptom entries", 0f, "0.0 / 5", 0, "0 / 28"),
                WeeklyActivityItem("Week 2", "0 symptom entries", 0f, "0.0 / 5", 0, "0 / 28"),
                WeeklyActivityItem("Week 3", "0 symptom entries", 0f, "0.0 / 5", 0, "0 / 28")
            )
        } else {
            val startMillis = allDates.first().time
            val endMillis = allDates.last().time
            val spanDays = ((endMillis - startMillis) / (24 * 60 * 60 * 1000L)).coerceAtLeast(1)

            val weekLengthDays = (spanDays / 3L).coerceAtLeast(1)
            val week1End = Date(startMillis + weekLengthDays * 24 * 60 * 60 * 1000L)
            val week2End = Date(startMillis + 2 * weekLengthDays * 24 * 60 * 60 * 1000L)

            val w1Meals = distinctMeals.filter { m -> parseDate(m.loggedDate)?.let { !it.after(week1End) } ?: false }
            val w2Meals = distinctMeals.filter { m -> parseDate(m.loggedDate)?.let { it.after(week1End) && !it.after(week2End) } ?: false }
            val w3Meals = distinctMeals.filter { m -> parseDate(m.loggedDate)?.let { it.after(week2End) } ?: false }

            val w1Symptoms = filteredSymptoms.filter { s -> parseDate(s.symptomDate)?.let { !it.after(week1End) } ?: false }
            val w2Symptoms = filteredSymptoms.filter { s -> parseDate(s.symptomDate)?.let { it.after(week1End) && !it.after(week2End) } ?: false }
            val w3Symptoms = filteredSymptoms.filter { s -> parseDate(s.symptomDate)?.let { it.after(week2End) } ?: false }

            val (w1Sev, w1SevText) = calculateAverageSeverity(w1Symptoms)
            val (w2Sev, w2SevText) = calculateAverageSeverity(w2Symptoms)
            val (w3Sev, w3SevText) = calculateAverageSeverity(w3Symptoms)

            val w1Logged = w1Meals.size.coerceAtMost(28)
            val w2Logged = w2Meals.size.coerceAtMost(28)
            val w3Logged = w3Meals.size.coerceAtMost(28)

            weeklyActivities = listOf(
                WeeklyActivityItem(
                    weekRange = "${shortDateFormat.format(allDates.first())} – ${shortDateFormat.format(week1End)}",
                    entryCount = "${w1Symptoms.size} symptom entr${if (w1Symptoms.size == 1) "y" else "ies"}",
                    severityValue = w1Sev,
                    severityText = "$w1SevText / 5",
                    mealLoggedValue = w1Logged,
                    mealLoggedText = "$w1Logged / 28"
                ),
                WeeklyActivityItem(
                    weekRange = "${shortDateFormat.format(week1End)} – ${shortDateFormat.format(week2End)}",
                    entryCount = "${w2Symptoms.size} symptom entr${if (w2Symptoms.size == 1) "y" else "ies"}",
                    severityValue = w2Sev,
                    severityText = "$w2SevText / 5",
                    mealLoggedValue = w2Logged,
                    mealLoggedText = "$w2Logged / 28"
                ),
                WeeklyActivityItem(
                    weekRange = "${shortDateFormat.format(week2End)} – ${shortDateFormat.format(allDates.last())}",
                    entryCount = "${w3Symptoms.size} symptom entr${if (w3Symptoms.size == 1) "y" else "ies"}",
                    severityValue = w3Sev,
                    severityText = "$w3SevText / 5",
                    mealLoggedValue = w3Logged,
                    mealLoggedText = "$w3Logged / 28"
                )
            )
        }

        // Suggestion Card
        val suggestionTitle: String
        val suggestionBody: String
        val suggestionTag: String

        if (distinctMeals.isEmpty() && cachedSymptoms.isEmpty()) {
            suggestionTitle = "Insufficient data recorded"
            suggestionBody = "No meal or symptom records have been logged yet. Begin recording your daily or historical meals and symptoms to view personalized nutrition and lifestyle insights."
            suggestionTag = "Awaiting entries"
        } else if (distinctMeals.isEmpty()) {
            suggestionTitle = "Add meal records for nutrition insights"
            suggestionBody = "${cachedSymptoms.size} symptom entries recorded, but no meal logs are available yet. Add historical or daily meals to correlate eating patterns with cycle wellbeing."
            suggestionTag = "Awaiting meal logs"
        } else {
            suggestionTitle = "What the entries suggest"
            val foodSummary = if (eatenFoods.isNotEmpty()) {
                "Logged foods include: ${eatenFoods.take(6).joinToString(", ")}${if (eatenFoods.size > 6) " and more" else ""}."
            } else {
                "No specific foods were entered."
            }
            val skippedSummary = if (skippedMeals.isNotEmpty()) {
                " ${skippedMeals.size} meal slot(s) were recorded as skipped."
            } else ""

            suggestionBody = "Across your recorded dates, meal slots logged include Breakfast ($breakfastCount), Lunch ($lunchCount), Snacks ($snacksCount), and Dinner ($dinnerCount). $foodSummary$skippedSummary These observations reflect recorded eating habits alongside symptom check-ins. Observational patterns do not establish clinical cause and effect."
            suggestionTag = "Observation pattern only"
        }

        // Context Items
        val contextItems = mutableListOf<ContextItem>()

        val latestLife = cachedLifestyles.firstOrNull()
        if (latestLife != null) {
            contextItems.add(
                ContextItem(
                    title = "Sleep and stress vary too",
                    description = "Your latest entry is ${latestLife.sleepHours} h sleep with level ${latestLife.stressLevel}/5 stress.",
                    iconRes = R.drawable.ic_clock
                )
            )
        } else {
            contextItems.add(
                ContextItem(
                    title = "Sleep and stress vary too",
                    description = "Track daily sleep and stress in Lifestyle Tracking to enrich your insights.",
                    iconRes = R.drawable.ic_clock
                )
            )
        }

        val latestCycle = cachedCycles.sortedByDescending { it.periodStartDate }.firstOrNull()
        if (latestCycle != null) {
            val formattedDate = parseDate(latestCycle.periodStartDate)?.let { displayDateFormat.format(it) } ?: latestCycle.periodStartDate
            contextItems.add(
                ContextItem(
                    title = "Cycle timing can affect symptoms",
                    description = "Your latest recorded period started on $formattedDate.",
                    iconRes = R.drawable.ic_calendar
                )
            )
        } else {
            contextItems.add(
                ContextItem(
                    title = "Cycle timing can affect symptoms",
                    description = "Track menstrual cycles to see how symptom timing relates to cycle phases.",
                    iconRes = R.drawable.ic_calendar
                )
            )
        }

        contextItems.add(
            ContextItem(
                title = "Recorded entries summary",
                description = "${distinctMeals.size} meal slots and ${cachedSymptoms.size} symptom entries recorded across your cycles.",
                iconRes = R.drawable.ic_clipboard_info
            )
        )

        _uiState.value = _uiState.value.copy(
            dateRangeText = dateRangeText,
            symptomCategories = symptomCategories,
            selectedSymptomCategory = selectedCategory,
            weeklyActivities = weeklyActivities,
            suggestionTitle = suggestionTitle,
            suggestionBody = suggestionBody,
            suggestionTag = suggestionTag,
            contextItems = contextItems
        )
    }

    private fun isSkippedMeal(meal: MealLogItem): Boolean {
        val title = meal.mealTitle.trim().lowercase(Locale.ENGLISH)
        val notes = meal.notes?.lowercase(Locale.ENGLISH) ?: ""
        return title == "skipped" || title == "meal skipped" || title.isBlank() || notes.contains("status: skipped")
    }

    private fun calculateAverageSeverity(symptoms: List<SymptomRecord>): Pair<Float, String> {
        if (symptoms.isEmpty()) return Pair(0f, "0.0")
        var sum = 0f
        for (s in symptoms) {
            val sev = parseSeverity(s.severity)
            sum += (sev / 2f).coerceIn(0f, 5f) // scale 0-10 to 0-5
        }
        val avg = sum / symptoms.size
        val rounded = (avg * 10).roundToInt() / 10f
        return Pair(rounded, String.format(Locale.ENGLISH, "%.1f", rounded))
    }

    private fun parseSeverity(str: String?): Float {
        if (str.isNullOrBlank()) return 4f
        val regexMatch = Regex("""(\d+)""").find(str)
        if (regexMatch != null) {
            val num = regexMatch.groupValues[1].toFloatOrNull()
            if (num != null) return num
        }
        val lower = str.lowercase(Locale.ENGLISH)
        return when {
            "severe" in lower -> 8f
            "moderate" in lower -> 5f
            "mild" in lower -> 3f
            else -> 4f
        }
    }

    private fun parseDate(dateStr: String?): Date? {
        if (dateStr.isNullOrBlank()) return null
        return try {
            apiDateFormat.parse(dateStr.trim())
        } catch (_: Exception) {
            null
        }
    }

    fun onBackClicked() {
        viewModelScope.launch {
            _uiEvent.emit(SymptomNutritionAnalysisUiEvent.NavigateBack)
        }
    }

    fun onCategorySelected(category: String) {
        selectedCategory = category
        recomputeUiState()
    }

    fun onTabSelected(tab: String) {
        _selectedTab.value = tab
    }
}
