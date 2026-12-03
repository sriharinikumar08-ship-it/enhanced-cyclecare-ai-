package com.simats.enhancedcyclecareai.ui.screens.nutrition

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.enhancedcyclecareai.R
import com.simats.enhancedcyclecareai.data.repository.CycleRepository
import com.simats.enhancedcyclecareai.data.repository.NutritionRepository
import com.simats.enhancedcyclecareai.data.repository.SymptomRepository
import com.simats.enhancedcyclecareai.data.session.SessionManager
import com.simats.enhancedcyclecareai.domain.nutrition.CuisineMealCatalog
import com.simats.enhancedcyclecareai.domain.nutrition.MenstrualHealthScenario
import com.simats.enhancedcyclecareai.domain.nutrition.UserScenarioClassifier
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface PersonalizedMealUiEvent {
    data object NavigateBack : PersonalizedMealUiEvent
    data object OpenMealPlanner : PersonalizedMealUiEvent
    data class ViewMealDetails(val mealTitle: String) : PersonalizedMealUiEvent
    data class ReplaceMeal(val mealTitle: String) : PersonalizedMealUiEvent
    data class ShowToast(val message: String) : PersonalizedMealUiEvent
}

class PersonalizedMealViewModel(
    private val repository: NutritionRepository = NutritionRepository(),
    private val cycleRepository: CycleRepository = CycleRepository(),
    private val symptomRepository: SymptomRepository = SymptomRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(PersonalizedMealUiState())
    val uiState: StateFlow<PersonalizedMealUiState> = _uiState.asStateFlow()

    private val _selectedTab = MutableStateFlow("Nutrition")
    val selectedTab: StateFlow<String> = _selectedTab.asStateFlow()

    private val _uiEvent = MutableSharedFlow<PersonalizedMealUiEvent>()
    val uiEvent: SharedFlow<PersonalizedMealUiEvent> = _uiEvent.asSharedFlow()

    private var currentContext: Context? = null

    init {
        // Initialize with authentic default meals
        populateDefaultMeals(
            scenario = MenstrualHealthScenario.SCENARIO_A_GENERAL,
            cuisine = "Indian",
            isVeg = true,
            allergies = listOf("Peanuts"),
            restrictions = listOf("No eggs"),
            disliked = listOf("Mushrooms")
        )
    }

    fun populateDefaultMeals(
        scenario: MenstrualHealthScenario,
        cuisine: String,
        isVeg: Boolean,
        allergies: List<String>,
        restrictions: List<String>,
        disliked: List<String>
    ) {
        val session = try {
            SessionManager.getInstance(currentContext)
        } catch (_: Exception) {
            null
        }

        val catalogMeals = CuisineMealCatalog.getRecommendedMeals(
            scenario = scenario,
            cuisine = cuisine,
            isVegetarian = isVeg,
            allergies = allergies,
            restrictions = restrictions,
            disliked = disliked
        )

        // Read active meal slots from SessionManager to stay in 100% sync with Nutrition Home
        val categories = listOf("BREAKFAST", "LUNCH", "SNACK", "DINNER")
        val finalMeals = categories.mapNotNull { cat ->
            val activeTitle = session?.getActiveMealSlot(cat) ?: session?.getMealSlotPreference(cat)
            if (activeTitle != null) {
                CuisineMealCatalog.getMealDetails(activeTitle, cuisine, isVeg)
            } else {
                catalogMeals.firstOrNull { it.category.equals(cat, ignoreCase = true) }
            }
        }

        val mapped = finalMeals.map { m ->
            MealItemData(
                category = m.category.uppercase(),
                title = m.title,
                ingredients = m.ingredientsSummary,
                nutritionHighlight = m.nutritionHighlight,
                tags = m.tags,
                iconRes = CuisineMealCatalog.getFoodImageRes(m.title)
            )
        }

        val cuisineLabel = if (cuisine.contains("Indian", ignoreCase = true)) "Indian home-style" else "wholesome"
        val dietLabel = if (isVeg) "vegetarian" else "balanced"

        val intro = when (scenario) {
            MenstrualHealthScenario.SCENARIO_B_IRREGULAR_OR_SYMPTOMS ->
                "Low-GI, blood-glucose stabilizing meal ideas to support regular energy and symptom comfort. Portions and replacements are fully flexible."
            MenstrualHealthScenario.SCENARIO_C_DIAGNOSED_PCOS ->
                "Nutrient-dense, insulin-supportive meal ideas to complement your clinical PCOS care with balanced home-style nutrition."
            MenstrualHealthScenario.SCENARIO_A_GENERAL ->
                "Four everyday recommendations to sustain steady cycle vitality and replenish essential iron across monthly phases."
            MenstrualHealthScenario.SCENARIO_D_AWARENESS ->
                "Simple, well-balanced meal ideas to help you build proactive body literacy and steady daily nutritional habits."
        }

        val tags = mutableListOf<String>()
        when (scenario) {
            MenstrualHealthScenario.SCENARIO_B_IRREGULAR_OR_SYMPTOMS -> {
                tags.add("Low-GI Support")
                tags.add("Hormonal Balance")
            }
            MenstrualHealthScenario.SCENARIO_C_DIAGNOSED_PCOS -> {
                tags.add("PCOS Supportive")
                tags.add("Insulin Sensitivity")
            }
            MenstrualHealthScenario.SCENARIO_A_GENERAL -> {
                tags.add("Cycle Vitality")
                tags.add("Iron Replenishment")
            }
            MenstrualHealthScenario.SCENARIO_D_AWARENESS -> {
                tags.add("Everyday Balance")
                tags.add("Proactive Habits")
            }
        }

        if (cuisine.contains("Indian", ignoreCase = true)) {
            tags.add("Indian Home-style")
        } else {
            tags.add(cuisine.split("·").first().trim())
        }
        tags.add(if (isVeg) "Vegetarian" else "Non-Vegetarian")
        if (allergies.isNotEmpty()) {
            tags.add("${allergies.first()} excluded")
        }

        val recentLifestyle = session?.getAllLifestyleRecords()?.firstOrNull()
        if (recentLifestyle != null) {
            if (recentLifestyle.sleepHours in 1..6 || recentLifestyle.stressLevel >= 4) {
                tags.add("Rest & Stress Support")
            }
            if (recentLifestyle.hydration in 1..5) {
                tags.add("Hydration Focus")
            }
        }

        val warning = when (scenario) {
            MenstrualHealthScenario.SCENARIO_B_IRREGULAR_OR_SYMPTOMS ->
                "CycleCare AI does not diagnose PCOS. Nutrition suggestions support everyday wellbeing; speak with a healthcare provider for diagnosis or medical treatment."
            MenstrualHealthScenario.SCENARIO_C_DIAGNOSED_PCOS ->
                "Foods do not treat or cure PCOS. Nutrition recommendations support everyday wellness and insulin sensitivity alongside your healthcare provider's care."
            else ->
                "Foods do not treat or cure conditions. Recipes support everyday balanced eating, not a medical diet. Check ingredient labels for allergens."
        }

        _uiState.value = _uiState.value.copy(
            introText = intro,
            topTags = tags,
            meals = mapped,
            warningText = warning
        )
    }

    fun loadMeals(context: Context? = null, category: String? = null) {
        if (context != null) currentContext = context

        val session = try {
            SessionManager.getInstance(currentContext)
        } catch (_: Exception) {
            null
        }

        val userId = session?.getUserId() ?: -1
        val preferredStyle = session?.getPreferredMealStyle() ?: "Indian · Home-style · Quick meals"
        val dietaryPref = session?.getDietaryPreference() ?: "Vegetarian"
        val isVeg = dietaryPref.contains("Vegetarian", ignoreCase = true)
        val allergies = (session?.getFoodAllergies() ?: "Peanuts").split(",").map { it.trim() }.filter { it.isNotBlank() }
        val restrictions = (session?.getFoodRestrictions() ?: "No eggs").split(",").map { it.trim() }.filter { it.isNotBlank() }
        val disliked = (session?.getDislikedFoods() ?: "Mushrooms").split(",").map { it.trim() }.filter { it.isNotBlank() }
        val rawDiagnosis = session?.getPreviousPcosDiagnosis()
        val typicalCycleLengthDays = session?.getTypicalCycleLength()?.toIntOrNull()
        val lifestyleRecords = session?.getAllLifestyleRecords() ?: emptyList()

        // Immediate session-backed population so UI displays personalized meals instantly
        val initialClassification = UserScenarioClassifier.classify(
            pcosDiagnosis = rawDiagnosis,
            cycles = emptyList(),
            symptoms = emptyList(),
            typicalCycleLengthDays = typicalCycleLengthDays,
            lifestyleRecords = lifestyleRecords
        )
        populateDefaultMeals(
            scenario = initialClassification.scenario,
            cuisine = preferredStyle,
            isVeg = isVeg,
            allergies = allergies,
            restrictions = restrictions,
            disliked = disliked
        )

        viewModelScope.launch {
            val cycles = if (userId > 0) {
                cycleRepository.getCycleHistory(userId).getOrDefault(emptyList())
            } else emptyList()

            val remoteSymptoms = if (userId > 0) {
                symptomRepository.getSymptomHistory(userId).getOrDefault(emptyList())
            } else emptyList()

            val symptoms = if (remoteSymptoms.isEmpty()) {
                val recentSymptom = session?.getRecentSymptomTitle()
                if (!recentSymptom.isNullOrBlank() && !recentSymptom.contains("fatigue", ignoreCase = true)) {
                    listOf(com.simats.enhancedcyclecareai.data.model.SymptomRecord(id = -1, userId = userId, symptomName = recentSymptom, severity = "6", symptomDate = "2026-01-01", notes = null, createdAt = null))
                } else emptyList()
            } else remoteSymptoms

            val patternResult = if (cycles.isNotEmpty() || symptoms.isNotEmpty()) {
                com.simats.enhancedcyclecareai.domain.analysis.SymptomPatternAnalyzer.analyze(userId, cycles, symptoms)
            } else null

            val classification = UserScenarioClassifier.classify(
                pcosDiagnosis = rawDiagnosis,
                cycles = cycles,
                symptoms = symptoms,
                typicalCycleLengthDays = typicalCycleLengthDays,
                lifestyleRecords = lifestyleRecords,
                existingPatternResult = patternResult
            )

            populateDefaultMeals(
                scenario = classification.scenario,
                cuisine = preferredStyle,
                isVeg = isVeg,
                allergies = allergies,
                restrictions = restrictions,
                disliked = disliked
            )
        }
    }

    fun onBackClicked() {
        viewModelScope.launch {
            _uiEvent.emit(PersonalizedMealUiEvent.NavigateBack)
        }
    }

    fun onOpenMealPlannerClicked() {
        viewModelScope.launch {
            _uiEvent.emit(PersonalizedMealUiEvent.ShowToast("Opening My Meal Planner..."))
            _uiEvent.emit(PersonalizedMealUiEvent.OpenMealPlanner)
        }
    }

    fun onViewMealDetails(mealTitle: String) {
        try {
            SessionManager.getInstance(currentContext).saveSelectedMealTitle(mealTitle)
        } catch (_: Exception) {}

        viewModelScope.launch {
            _uiEvent.emit(PersonalizedMealUiEvent.ShowToast("Viewing details for $mealTitle"))
            _uiEvent.emit(PersonalizedMealUiEvent.ViewMealDetails(mealTitle))
        }
    }

    fun onReplaceMeal(category: String, mealTitle: String) {
        try {
            val session = SessionManager.getInstance(currentContext)
            session.saveReplacingMealInfo(category, mealTitle)
            session.saveSelectedMealTitle(mealTitle)
        } catch (_: Exception) {}

        viewModelScope.launch {
            _uiEvent.emit(PersonalizedMealUiEvent.ShowToast("Replacing $category: $mealTitle..."))
            _uiEvent.emit(PersonalizedMealUiEvent.ReplaceMeal(mealTitle))
        }
    }

    fun onReplaceMeal(mealTitle: String) {
        val cat = _uiState.value.meals.firstOrNull { it.title.equals(mealTitle, ignoreCase = true) }?.category ?: "Meal"
        onReplaceMeal(cat, mealTitle)
    }

    fun onTabSelected(tab: String) {
        _selectedTab.value = tab
    }
}

data class MealItemData(
    val category: String, // BREAKFAST, LUNCH, SNACK, DINNER
    val title: String,
    val ingredients: String,
    val nutritionHighlight: String,
    val tags: List<String>,
    val iconRes: Int
)

data class PersonalizedMealUiState(
    val subtitle: String = "YOUR MEAL PLAN • CYCLECARE AI",
    val title: String = "Complete Daily Meal Plan",
    val introText: String = "Four everyday recommendations that fit your preferences. Tap View Recipe for step-by-step cooking or Replace to swap a meal.",
    val topTags: List<String> = listOf("Indian Home-style", "Vegetarian", "Peanuts excluded", "Quick & budget-friendly"),
    val meals: List<MealItemData> = emptyList(),
    val openPlannerButtonText: String = "Open My Meal & Nutrition Log",
    val warningText: String = "Foods do not treat or cure conditions. Recipes support everyday balanced eating, not a medical diet. Check ingredient labels for allergens."
)
