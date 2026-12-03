package com.simats.enhancedcyclecareai.ui.screens.nutrition

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.enhancedcyclecareai.R
import com.simats.enhancedcyclecareai.data.model.CycleRecord
import com.simats.enhancedcyclecareai.data.model.SymptomRecord
import com.simats.enhancedcyclecareai.data.repository.CycleRepository
import com.simats.enhancedcyclecareai.data.repository.NutritionRepository
import com.simats.enhancedcyclecareai.data.repository.SymptomRepository
import com.simats.enhancedcyclecareai.data.session.SessionManager
import com.simats.enhancedcyclecareai.domain.nutrition.CuisineMealCatalog
import com.simats.enhancedcyclecareai.domain.nutrition.MenstrualHealthScenario
import com.simats.enhancedcyclecareai.domain.nutrition.PcosDayPlan
import com.simats.enhancedcyclecareai.domain.nutrition.PcosEducationCard
import com.simats.enhancedcyclecareai.domain.nutrition.PcosMealRecipe
import com.simats.enhancedcyclecareai.domain.nutrition.PcosNutritionCatalog
import com.simats.enhancedcyclecareai.domain.nutrition.ScenarioClassificationResult
import com.simats.enhancedcyclecareai.domain.nutrition.UserScenarioClassifier
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Locale

sealed interface PersonalizedNutritionUiEvent {
    data object NavigateBack : PersonalizedNutritionUiEvent
    data object SeeRecommendedMeals : PersonalizedNutritionUiEvent
    data class ViewRecipe(val mealTitle: String) : PersonalizedNutritionUiEvent
    data class ReplaceMeal(val mealTitle: String) : PersonalizedNutritionUiEvent
    data object OpenMealLog : PersonalizedNutritionUiEvent
    data class ShowToast(val message: String) : PersonalizedNutritionUiEvent
}

data class MealPlanPreviewItem(
    val category: String, // Breakfast, Lunch, Snacks, Dinner
    val title: String,
    val description: String,
    val nutritionHighlight: String,
    val foodImageRes: Int
)

data class WhyExplanationItem(
    val title: String,
    val description: String,
    val iconRes: Int
)

data class PersonalizedNutritionUiState(
    val subtitle: String = "NUTRITION • CYCLECARE AI",
    val title: String = "Nutrition Care",
    val introText: String = "Eat well, care for yourself. Explore simple meal ideas, recipes and food tracking to help you understand your eating habits.",
    val scenario: MenstrualHealthScenario = MenstrualHealthScenario.SCENARIO_A_GENERAL,
    val scenarioBadge: String = "",
    val scenarioRationale: String = "",

    // Section A: Daily Nutrition Tip
    val dailyTipBadge: String = "DAILY NUTRITION TIP",
    val dailyTipTitle: String = "Add variety to your plate",
    val dailyTipBody: String = "Include grains, vegetables and protein-rich foods in your meals to help provide a variety of nutrients throughout your day.",
    val dailyTipExplanation: String = "Pairing lentils or pulses with whole grains and seasonal greens provides natural fiber and balanced energy without requiring complicated diet rules.",
    val dailyTipFoodImageRes: Int = R.drawable.ic_food_lentil_spinach,
    val dailyTipExampleMeal: String = "Lentil & spinach bowl",
    val dailyTipDisclaimer: String = "Nutritional tips support everyday eating, not a medical treatment.",

    // Section B: Your Meal Plan
    val mealPlanItems: List<MealPlanPreviewItem> = emptyList(),

    // Section C: Why These Meals?
    val whyItems: List<WhyExplanationItem> = emptyList(),

    // Section D: Meal Journal
    val todayLogTitle: String = "Log Today's Meals",
    val todayLogDesc: String = "Record what you actually ate today and whether you followed or replaced your recommended meal.",
    val pastLogTitle: String = "Log Past Meals",
    val pastLogDesc: String = "Record meals you remember eating on previous dates, even if you didn't have a meal plan.",
    val todayLoggedCount: Int = 0,

    // Dedicated PCOS 7-Day Nutrition Care state
    val isPcosExperience: Boolean = false,
    val selectedLanguage: String = "en", // "en" or "ta"
    val selectedPcosSection: String = "TODAY", // TODAY, WEEKLY, CATEGORIES, EDUCATION
    val selectedDayNumber: Int = 1,
    val selectedMealTypeFilter: String = "ALL", // ALL, BREAKFAST, LUNCH, SNACK, DINNER
    val weeklyPlan: List<PcosDayPlan> = emptyList(),
    val categoryMeals: List<PcosMealRecipe> = emptyList(),
    val educationCards: List<PcosEducationCard> = PcosNutritionCatalog.nutritionEducationCards,
    val dietaryComplianceSummary: String = "",

    val warningText: String = "Foods do not treat or cure PCOS or other conditions. Nutrition ideas support everyday eating, not a medical diet. Check labels for allergens."
)

class PersonalizedNutritionViewModel(
    private val repository: NutritionRepository = NutritionRepository(),
    private val cycleRepository: CycleRepository = CycleRepository(),
    private val symptomRepository: SymptomRepository = SymptomRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(PersonalizedNutritionUiState())
    val uiState: StateFlow<PersonalizedNutritionUiState> = _uiState.asStateFlow()

    private val _selectedTab = MutableStateFlow("Nutrition")
    val selectedTab: StateFlow<String> = _selectedTab.asStateFlow()

    private val _uiEvent = MutableSharedFlow<PersonalizedNutritionUiEvent>()
    val uiEvent: SharedFlow<PersonalizedNutritionUiEvent> = _uiEvent.asSharedFlow()

    private var currentContext: Context? = null

    init {
        // Initialize default state
        setupDefaultState()
    }

    private fun setupDefaultState() {
        val recommended = CuisineMealCatalog.getRecommendedMeals(
            scenario = MenstrualHealthScenario.SCENARIO_A_GENERAL,
            cuisine = "Indian",
            isVegetarian = true,
            allergies = listOf("Peanuts"),
            restrictions = listOf("No eggs"),
            disliked = listOf("Mushrooms")
        )

        val previewItems = recommended.map { m ->
            MealPlanPreviewItem(
                category = m.category,
                title = m.title,
                description = m.ingredientsSummary,
                nutritionHighlight = m.nutritionHighlight,
                foodImageRes = CuisineMealCatalog.getFoodImageRes(m.title)
            )
        }

        val defaultWhy = listOf(
            WhyExplanationItem(
                title = "Fits your food preferences",
                description = "Recommended meals reflect your recorded vegetarian preferences and Indian home-style cooking.",
                iconRes = R.drawable.ic_leaf
            ),
            WhyExplanationItem(
                title = "Fits your routine",
                description = "Simple 15–20 minute home recipes using everyday ingredients you likely already have.",
                iconRes = R.drawable.ic_home_tab
            ),
            WhyExplanationItem(
                title = "Offers nutritional variety",
                description = "Combines whole grains, plant proteins (lentils, paneer, besan) and vegetables for balanced micronutrients and fiber.",
                iconRes = R.drawable.ic_bowl
            ),
            WhyExplanationItem(
                title = "Uses available recorded information",
                description = "Strictly peanut-free and excludes recorded allergens and dietary restrictions for peace of mind.",
                iconRes = R.drawable.ic_clipboard_info
            )
        )

        _uiState.value = _uiState.value.copy(
            mealPlanItems = previewItems,
            whyItems = defaultWhy
        )
    }

    fun loadPreferences(context: Context) {
        currentContext = context
        val session = try {
            SessionManager.getInstance(context)
        } catch (_: Exception) {
            null
        }

        val isPcosExp = session?.getUserExperienceType() == SessionManager.UserExperienceType.PCOS_SUPPORTIVE_CARE
        val savedLang = session?.getPreferredNutritionLanguage()?.takeIf { it == "en" || it == "ta" || it == "both" } ?: "both"
        val userId = session?.getUserId() ?: -1
        val preferredStyle = session?.getPreferredMealStyle() ?: "Indian · Home-style · Quick meals"
        val dietaryPref = session?.getDietaryPreference() ?: "Vegetarian"
        val allergies = session?.getFoodAllergies() ?: "Peanuts"
        val restrictions = session?.getFoodRestrictions() ?: "No eggs"
        val dislikedFoods = session?.getDislikedFoods() ?: ""
        val rawDiagnosis = session?.getPreviousPcosDiagnosis()
        val typicalCycleLengthDays = session?.getTypicalCycleLength()?.toIntOrNull()
        val lifestyleRecords = session?.getAllLifestyleRecords() ?: emptyList()

        val isVeg = dietaryPref.contains("Vegetarian", ignoreCase = true)
        val allergyList = allergies.split(",").map { it.trim() }.filter { it.isNotBlank() }
        val restrictionList = restrictions.split(",").map { it.trim() }.filter { it.isNotBlank() }
        val dislikedList = dislikedFoods.split(",").map { it.trim() }.filter { it.isNotBlank() }

        if (isPcosExp) {
            loadPcosWeeklyPlanner(
                session = session,
                lang = savedLang,
                dietaryPref = dietaryPref,
                allergyList = allergyList,
                restrictionList = restrictionList,
                dislikedList = dislikedList
            )
        }

        // Immediately apply session-backed classification so UI reflects user state instantly
        val initialClassification = UserScenarioClassifier.classify(
            pcosDiagnosis = rawDiagnosis,
            cycles = emptyList(),
            symptoms = emptyList(),
            typicalCycleLengthDays = typicalCycleLengthDays,
            lifestyleRecords = lifestyleRecords
        )
        applyPersonalizedScenario(
            session = session,
            classification = initialClassification,
            preferredStyle = preferredStyle,
            dietaryPref = dietaryPref,
            allergies = allergies,
            restrictions = restrictions,
            isVeg = isVeg,
            allergyList = allergyList,
            restrictionList = restrictionList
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
                    listOf(SymptomRecord(id = -1, userId = userId, symptomName = recentSymptom, severity = "6", symptomDate = "2026-01-01", notes = null, createdAt = null))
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

            applyPersonalizedScenario(
                session = session,
                classification = classification,
                preferredStyle = preferredStyle,
                dietaryPref = dietaryPref,
                allergies = allergies,
                restrictions = restrictions,
                isVeg = isVeg,
                allergyList = allergyList,
                restrictionList = restrictionList
            )

            // Optionally load today's logged meal count
            if (userId > 0) {
                try {
                    val result = repository.getMealLogs(userId)
                    val logs = result.getOrNull() ?: emptyList()
                    val today = java.text.SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(java.util.Date())
                    val count = logs.count { it.loggedDate == today }
                    _uiState.value = _uiState.value.copy(todayLoggedCount = count)
                } catch (_: Exception) {}
            }
        }
    }

    /**
     * Applies scenario classification and dietary preferences to build cohesive, scenario-specific nutrition UI.
     */
    fun applyPersonalizedScenario(
        session: SessionManager?,
        classification: ScenarioClassificationResult,
        preferredStyle: String = "Indian · Home-style · Quick meals",
        dietaryPref: String = "Vegetarian",
        allergies: String = "Peanuts",
        restrictions: String = "No eggs",
        isVeg: Boolean = true,
        allergyList: List<String> = listOf("Peanuts"),
        restrictionList: List<String> = listOf("No eggs")
    ) {
        val scenario = classification.scenario
        val cuisineLabel = if (preferredStyle.contains("Indian", ignoreCase = true)) "Indian home-style" else preferredStyle
        val allergyNote = if (allergies.isNotBlank()) "Strictly $allergies-free and excludes" else "Excludes"

        // 1. Get scenario-prioritized recommended meals
        val defaultRecommended = CuisineMealCatalog.getRecommendedMeals(
            scenario = scenario,
            cuisine = preferredStyle,
            isVegetarian = isVeg,
            allergies = allergyList,
            restrictions = restrictionList,
            disliked = emptyList()
        )

        // 2. Load active meal replacements from SessionManager if saved, or use scenario defaults
        val categories = listOf("BREAKFAST", "LUNCH", "SNACK", "DINNER")
        val finalMeals = categories.mapNotNull { cat ->
            val activeTitle = session?.getActiveMealSlot(cat) ?: session?.getMealSlotPreference(cat)
            if (activeTitle != null) {
                CuisineMealCatalog.getMealDetails(activeTitle, preferredStyle, isVeg)
            } else {
                defaultRecommended.firstOrNull { it.category.equals(cat, ignoreCase = true) }
            }
        }

        val previewItems = finalMeals.map { m ->
            MealPlanPreviewItem(
                category = m.category,
                title = m.title,
                description = m.ingredientsSummary,
                nutritionHighlight = m.nutritionHighlight,
                foodImageRes = CuisineMealCatalog.getFoodImageRes(m.title)
            )
        }

        // 3. Scenario-tailored Daily Tip, Why Explanations, and Disclaimers
        val (screenTitle, introText, tipBadge, tipTitle, tipBody, tipExpl, tipImg, tipMeal, tipDisclaimer, whyList, warning) = when (scenario) {
            MenstrualHealthScenario.SCENARIO_B_IRREGULAR_OR_SYMPTOMS -> {
                val why = listOf(
                    WhyExplanationItem(
                        title = "Supports steady glucose & insulin",
                        description = "Prioritizes low glycemic index foods (besan, whole pulses, millets) that prevent rapid blood sugar fluctuations.",
                        iconRes = R.drawable.ic_leaf
                    ),
                    WhyExplanationItem(
                        title = "Hormone-supportive plant protein",
                        description = "Whole pulses, chana, and paneer deliver complete protein and inositol to support metabolic and cycle balance.",
                        iconRes = R.drawable.ic_bowl
                    ),
                    WhyExplanationItem(
                        title = "Anti-inflammatory & gut-friendly",
                        description = "Seasoned with turmeric, ginger, and cumin to soothe inflammation and support gentle digestion.",
                        iconRes = R.drawable.ic_home_tab
                    ),
                    WhyExplanationItem(
                        title = "Respects your personal safety",
                        description = "$allergyNote recorded allergens and dietary restrictions ($restrictions).",
                        iconRes = R.drawable.ic_clipboard_info
                    )
                )

                ScenarioUiBundle(
                    screenTitle = "Cycle & Symptom Nutrition Care",
                    introText = "Support steady blood glucose and balanced energy. Explore low-GI meal ideas, anti-inflammatory whole foods, and food tracking tailored to your recorded cycle patterns.",
                    tipBadge = "LOW-GI & HORMONAL BALANCE TIP",
                    tipTitle = "Stabilize energy with low glycemic whole foods",
                    tipBody = "Pairing fiber-rich complex grains with plant proteins and healthy fats helps slow carbohydrate absorption and reduce insulin surges.",
                    tipExplanation = "Besan, moong dal, and whole pulses provide sustained amino acids and bioavailable magnesium without triggering sharp post-meal blood sugar fluctuations.",
                    tipFoodImageRes = R.drawable.photo_food_besan_chilla,
                    tipExampleMeal = "Besan Chilla with Mint Chutney",
                    tipDisclaimer = "Nutritional suggestions support daily wellness and energy; they do not diagnose, treat, or cure PCOS.",
                    whyList = why,
                    warning = "CycleCare AI does not diagnose PCOS or any medical condition. These nutrition ideas support everyday energy and hormonal balance. Consult a healthcare professional for clinical diagnosis or persistent symptoms."
                )
            }

            MenstrualHealthScenario.SCENARIO_C_DIAGNOSED_PCOS -> {
                val why = listOf(
                    WhyExplanationItem(
                        title = "Supports clinical PCOS principles",
                        description = "Prioritizes high-fiber, low-GI foods that promote balanced insulin sensitivity, satiety, and metabolic ease.",
                        iconRes = R.drawable.ic_leaf
                    ),
                    WhyExplanationItem(
                        title = "Rich in inositol, zinc & magnesium",
                        description = "Whole pulses, seeds, and leafy greens provide micronutrients associated with endocrine and ovarian wellness.",
                        iconRes = R.drawable.ic_bowl
                    ),
                    WhyExplanationItem(
                        title = "Anti-inflammatory & digestive ease",
                        description = "Combines soothing spices like ginger, cumin, and turmeric with probiotic accompaniments like fresh dahi.",
                        iconRes = R.drawable.ic_home_tab
                    ),
                    WhyExplanationItem(
                        title = "Respects your personal restrictions",
                        description = "$allergyNote recorded allergens and dietary restrictions ($restrictions).",
                        iconRes = R.drawable.ic_clipboard_info
                    )
                )

                ScenarioUiBundle(
                    screenTitle = "PCOS Supportive Nutrition",
                    introText = "Wholesome, insulin-supportive everyday meal ideas and nutrient-dense recipes designed to complement your voluntary healthcare-confirmed PCOS care.",
                    tipBadge = "PCOS NUTRITION & INSULIN CARE",
                    tipTitle = "Nourish insulin sensitivity at every meal",
                    tipBody = "Focus on high-fiber legumes, steady protein, and colorful vegetables to nourish steady hormonal rhythms and sustained physical energy.",
                    tipExplanation = "Inositol-rich pulses, magnesium-rich seeds, and anti-inflammatory spices like cinnamon and turmeric support metabolic balance and long-term vitality.",
                    tipFoodImageRes = R.drawable.photo_food_besan_chilla,
                    tipExampleMeal = "Besan Chilla with Mint Chutney",
                    tipDisclaimer = "Nutritional ideas support everyday eating and insulin sensitivity; foods do not replace medical management or cure PCOS.",
                    whyList = why,
                    warning = "Foods do not treat or cure PCOS. Nutrition recommendations support everyday wellness and insulin sensitivity alongside your healthcare provider's guidance."
                )
            }

            MenstrualHealthScenario.SCENARIO_A_GENERAL -> {
                val why = listOf(
                    WhyExplanationItem(
                        title = "Sustains natural menstrual cycle energy",
                        description = "Balanced complex carbohydrates from whole grains and pulses provide sustained stamina across cycle phases.",
                        iconRes = R.drawable.ic_leaf
                    ),
                    WhyExplanationItem(
                        title = "Replenishes bioavailable iron & folate",
                        description = "Lentils, seasonal greens, and fresh vegetables help maintain healthy red blood cell production.",
                        iconRes = R.drawable.ic_bowl
                    ),
                    WhyExplanationItem(
                        title = "Gentle home-cooked digestion",
                        description = "Traditional light preparations like steaming and mild tempering keep everyday digestion effortless.",
                        iconRes = R.drawable.ic_home_tab
                    ),
                    WhyExplanationItem(
                        title = "Tailored to your preferences",
                        description = "Reflects your recorded $dietaryPref preferences and $cuisineLabel cooking, strictly avoiding $allergies.",
                        iconRes = R.drawable.ic_clipboard_info
                    )
                )

                ScenarioUiBundle(
                    screenTitle = "Menstrual Health Nutrition",
                    introText = "Wholesome, regular-cycle nutrition to sustain steady vitality, replenish iron, and nourish your natural monthly rhythms with home-style balanced meals.",
                    tipBadge = "CYCLE VITALITY TIP",
                    tipTitle = "Replenish iron & essential micronutrients",
                    tipBody = "Include iron-replenishing greens, wholesome pulses, and vitamin C-rich lemon or tomatoes to sustain daily energy throughout your menstrual cycle.",
                    tipExplanation = "Combining lightly sautéed spinach or dal with fresh lemon juice significantly boosts non-heme iron absorption to maintain healthy ferritin levels.",
                    tipFoodImageRes = R.drawable.photo_food_poha,
                    tipExampleMeal = "Vegetable Poha with Peas & Herbs",
                    tipDisclaimer = "Nutritional tips support everyday eating and vitality throughout your cycle.",
                    whyList = why,
                    warning = "Nutritional ideas support everyday wellness throughout your cycle, not a medical diet or treatment. Check food labels for allergens."
                )
            }

            MenstrualHealthScenario.SCENARIO_D_AWARENESS -> {
                val why = listOf(
                    WhyExplanationItem(
                        title = "Builds balanced, proactive habits",
                        description = "Everyday home meals that supply steady macro and micronutrients to support long-term wellness.",
                        iconRes = R.drawable.ic_leaf
                    ),
                    WhyExplanationItem(
                        title = "Promotes steady daily stamina",
                        description = "Combines wholesome grains and plant proteins to avoid sudden energy drops during busy days.",
                        iconRes = R.drawable.ic_bowl
                    ),
                    WhyExplanationItem(
                        title = "Simple & quick home preparation",
                        description = "Quick 15–20 minute authentic home recipes requiring minimal kitchen effort.",
                        iconRes = R.drawable.ic_home_tab
                    ),
                    WhyExplanationItem(
                        title = "Respects your recorded profile",
                        description = "Aligned with your $dietaryPref preferences and strictly free from recorded allergens ($allergies).",
                        iconRes = R.drawable.ic_clipboard_info
                    )
                )

                ScenarioUiBundle(
                    screenTitle = "Proactive Health & Nutrition",
                    introText = "Build sustainable eating habits and body literacy. Explore simple, nutrient-dense home meals to support everyday vitality and cycle wellness.",
                    tipBadge = "PROACTIVE WELLNESS TIP",
                    tipTitle = "Build consistent everyday meal balance",
                    tipBody = "Consistent meal timing and balanced plates of whole grains, protein, and seasonal vegetables build a strong foundation for hormonal health.",
                    tipExplanation = "Mindful variety ensures a steady supply of essential vitamins, antioxidants, and digestive fiber without requiring restrictive diets.",
                    tipFoodImageRes = R.drawable.photo_food_poha,
                    tipExampleMeal = "Vegetable Poha with Peas & Herbs",
                    tipDisclaimer = "Informational guidance to support proactive wellness and healthy habit formation.",
                    whyList = why,
                    warning = "Informational wellness recommendations to support proactive cycle awareness and balanced nutrition."
                )
            }
        }

        val enrichedWhyList = whyList.toMutableList()
        if (classification.hasSleepDeficit) {
            enrichedWhyList.add(
                WhyExplanationItem(
                    title = "Nourishes restful sleep & recovery",
                    description = "Includes magnesium-rich pulses and slow-release complex carbohydrates that support evening wind-down and nocturnal recovery.",
                    iconRes = R.drawable.ic_clock
                )
            )
        } else if (classification.hasHighStress) {
            enrichedWhyList.add(
                WhyExplanationItem(
                    title = "Buffers elevated stress & cortisol",
                    description = "Balanced low-GI whole foods paired with anti-inflammatory turmeric and ginger help smooth cortisol fluctuations.",
                    iconRes = R.drawable.ic_leaf
                )
            )
        } else if (classification.hasLowHydration) {
            enrichedWhyList.add(
                WhyExplanationItem(
                    title = "Supports cellular hydration & digestion",
                    description = "Features hydrating meal elements (fresh dahi, cucumber, light soups) to support fluid balance and avoid bloating.",
                    iconRes = R.drawable.ic_water_drop
                )
            )
        }

        val isPcosExp = classification.hasConfirmedDiagnosis ||
            session?.getUserExperienceType() == SessionManager.UserExperienceType.PCOS_SUPPORTIVE_CARE
        val currentLang = session?.getPreferredNutritionLanguage()?.takeIf { it == "en" || it == "ta" || it == "both" }
            ?: _uiState.value.selectedLanguage

        _uiState.value = _uiState.value.copy(
            isPcosExperience = isPcosExp,
            selectedLanguage = currentLang,
            subtitle = if (isPcosExp) "PCOS SUPPORTIVE CARE • NUTRITION" else "GENERAL MENSTRUAL HEALTH • NUTRITION",
            title = if (isPcosExp && currentLang == "ta") "PCOS உணவுப் பராமரிப்பு" else if (isPcosExp) "PCOS Supportive Nutrition" else screenTitle,
            introText = introText,
            scenario = scenario,
            scenarioBadge = classification.summaryTitle,
            scenarioRationale = classification.rationale,
            mealPlanItems = if (isPcosExp && _uiState.value.weeklyPlan.isNotEmpty()) _uiState.value.mealPlanItems else previewItems,
            whyItems = enrichedWhyList,
            dailyTipBadge = tipBadge,
            dailyTipTitle = tipTitle,
            dailyTipBody = tipBody,
            dailyTipExplanation = tipExpl,
            dailyTipFoodImageRes = tipImg,
            dailyTipExampleMeal = tipMeal,
            dailyTipDisclaimer = tipDisclaimer,
            warningText = warning
        )
    }

    private data class ScenarioUiBundle(
        val screenTitle: String,
        val introText: String,
        val tipBadge: String,
        val tipTitle: String,
        val tipBody: String,
        val tipExplanation: String,
        val tipFoodImageRes: Int,
        val tipExampleMeal: String,
        val tipDisclaimer: String,
        val whyList: List<WhyExplanationItem>,
        val warning: String
    )

    private fun loadPcosWeeklyPlanner(
        session: SessionManager?,
        lang: String,
        dietaryPref: String,
        allergyList: List<String>,
        restrictionList: List<String>,
        dislikedList: List<String>
    ) {
        val overrides = mutableMapOf<Pair<Int, String>, String>()
        val cats = listOf("BREAKFAST", "LUNCH", "SNACK", "DINNER")
        for (day in 1..7) {
            for (cat in cats) {
                val saved = session?.getPcosWeeklyMealOverride(day, cat)
                if (!saved.isNullOrBlank()) {
                    overrides[day to cat] = saved
                }
            }
        }
        val weekly = PcosNutritionCatalog.buildWeeklyPlan(
            dietaryPreference = dietaryPref,
            allergies = allergyList,
            restrictions = restrictionList,
            dislikedFoods = dislikedList,
            slotOverrides = overrides
        )
        val filteredAll = PcosNutritionCatalog.filterSuitableRecipes(
            recipes = PcosNutritionCatalog.allPcosRecipes,
            dietaryPreference = dietaryPref,
            allergies = allergyList,
            restrictions = restrictionList,
            dislikedFoods = dislikedList
        )
        val dayNum = _uiState.value.selectedDayNumber.coerceIn(1, 7)
        val activeDayPlan = weekly.firstOrNull { it.dayNumber == dayNum } ?: weekly.first()
        val activeDayMeals = listOf(activeDayPlan.breakfast, activeDayPlan.lunch, activeDayPlan.snack, activeDayPlan.dinner)
        val previewItems = activeDayMeals.map { r ->
            MealPlanPreviewItem(
                category = r.category,
                title = r.displayTitle(lang),
                description = r.displaySummary(lang),
                nutritionHighlight = r.displayBalanceNote(lang),
                foodImageRes = r.resolvedPhotoRes()
            )
        }
        val typeFilter = _uiState.value.selectedMealTypeFilter
        val catMeals = if (typeFilter == "ALL") filteredAll else filteredAll.filter { it.category == typeFilter }
        val compSummary = buildString {
            append(if (lang == "ta") "உணவு முறை: $dietaryPref" else "Diet: $dietaryPref")
            if (allergyList.isNotEmpty() && !allergyList.first().equals("None", ignoreCase = true)) {
                append(" · ")
                append(if (lang == "ta") "தவிர்க்கப்பட்டது: ${allergyList.joinToString(", ")}" else "Excludes: ${allergyList.joinToString(", ")}")
            }
        }

        _uiState.value = _uiState.value.copy(
            isPcosExperience = true,
            selectedLanguage = lang,
            weeklyPlan = weekly,
            mealPlanItems = previewItems,
            categoryMeals = catMeals,
            dietaryComplianceSummary = compSummary,
            title = if (lang == "ta") "PCOS உணவுப் பராமரிப்பு" else "PCOS Supportive Nutrition",
            subtitle = if (lang == "ta") "PCOS பராமரிப்பு • 7-நாள் திட்டம்" else "PCOS SUPPORTIVE CARE • NUTRITION"
        )
    }

    fun setLanguage(context: Context, langCode: String) {
        val cleanLang = when (langCode) {
            "ta" -> "ta"
            "en" -> "en"
            else -> "both"
        }
        try {
            SessionManager.getInstance(context).setPreferredNutritionLanguage(cleanLang)
        } catch (_: Exception) {}
        _uiState.value = _uiState.value.copy(selectedLanguage = cleanLang)
        loadPreferences(context)
    }

    fun selectPcosSection(section: String) {
        _uiState.value = _uiState.value.copy(selectedPcosSection = section)
    }

    fun selectPcosDay(dayNumber: Int) {
        val clamped = dayNumber.coerceIn(1, 7)
        val lang = _uiState.value.selectedLanguage
        val plan = _uiState.value.weeklyPlan.firstOrNull { it.dayNumber == clamped }
        val previews = if (plan != null) {
            listOf(plan.breakfast, plan.lunch, plan.snack, plan.dinner).map { r ->
                MealPlanPreviewItem(
                    category = r.category,
                    title = r.displayTitle(lang),
                    description = r.displaySummary(lang),
                    nutritionHighlight = r.displayBalanceNote(lang),
                    foodImageRes = r.resolvedPhotoRes()
                )
            }
        } else _uiState.value.mealPlanItems
        _uiState.value = _uiState.value.copy(
            selectedDayNumber = clamped,
            mealPlanItems = previews
        )
    }

    fun selectMealTypeFilter(category: String) {
        val dietaryPref = currentContext?.let {
            try { SessionManager.getInstance(it).getDietaryPreference() } catch (_: Exception) { "Vegetarian" }
        } ?: "Vegetarian"
        val allergies = currentContext?.let {
            try { SessionManager.getInstance(it).getFoodAllergies().split(",").map { s -> s.trim() }.filter { s -> s.isNotBlank() } } catch (_: Exception) { emptyList() }
        } ?: emptyList()
        val restrictions = currentContext?.let {
            try { SessionManager.getInstance(it).getFoodRestrictions().split(",").map { s -> s.trim() }.filter { s -> s.isNotBlank() } } catch (_: Exception) { emptyList() }
        } ?: emptyList()
        val disliked = currentContext?.let {
            try { SessionManager.getInstance(it).getDislikedFoods().split(",").map { s -> s.trim() }.filter { s -> s.isNotBlank() } } catch (_: Exception) { emptyList() }
        } ?: emptyList()

        val filtered = PcosNutritionCatalog.filterSuitableRecipes(
            recipes = PcosNutritionCatalog.allPcosRecipes,
            dietaryPreference = dietaryPref,
            allergies = allergies,
            restrictions = restrictions,
            dislikedFoods = disliked
        )
        val catMeals = if (category == "ALL") filtered else filtered.filter { it.category == category }
        _uiState.value = _uiState.value.copy(
            selectedMealTypeFilter = category,
            categoryMeals = catMeals
        )
    }

    fun getAlternativesForPcosSlot(category: String, currentTitle: String): List<PcosMealRecipe> {
        val session = currentContext?.let { try { SessionManager.getInstance(it) } catch (_: Exception) { null } }
        val dietaryPref = session?.getDietaryPreference() ?: "Vegetarian"
        val allergies = (session?.getFoodAllergies() ?: "").split(",").map { it.trim() }.filter { it.isNotBlank() }
        val restrictions = (session?.getFoodRestrictions() ?: "").split(",").map { it.trim() }.filter { it.isNotBlank() }
        val disliked = (session?.getDislikedFoods() ?: "").split(",").map { it.trim() }.filter { it.isNotBlank() }
        return PcosNutritionCatalog.getAlternativesForSlot(
            category = category,
            currentTitleOrKey = currentTitle,
            dietaryPreference = dietaryPref,
            allergies = allergies,
            restrictions = restrictions,
            dislikedFoods = disliked
        )
    }

    fun applyInPlaceSlotReplacement(context: Context, dayNumber: Int, category: String, replacement: PcosMealRecipe) {
        val session = try { SessionManager.getInstance(context) } catch (_: Exception) { null }
        session?.savePcosWeeklyMealOverride(dayNumber, category, replacement.titleEn)
        if (dayNumber == _uiState.value.selectedDayNumber) {
            session?.saveActiveMealSlot(category, replacement.titleEn)
        }
        loadPreferences(context)
        val lang = _uiState.value.selectedLanguage
        val msg = if (lang == "ta") {
            "நாள் $dayNumber உணவு மாற்றப்பட்டது: ${replacement.titleTa}"
        } else {
            "Replaced Day $dayNumber ${category.lowercase().replaceFirstChar { it.uppercase() }} with ${replacement.titleEn}"
        }
        viewModelScope.launch {
            _uiEvent.emit(PersonalizedNutritionUiEvent.ShowToast(msg))
        }
    }

    fun quickLogPcosMeal(context: Context, recipe: PcosMealRecipe, dayNumber: Int) {
        val session = try { SessionManager.getInstance(context) } catch (_: Exception) { null }
        val userId = session?.getUserId() ?: -1
        val lang = _uiState.value.selectedLanguage
        val todayDate = java.text.SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).format(java.util.Date())
        val catLabel = when (recipe.category) {
            "BREAKFAST" -> "Breakfast"
            "LUNCH" -> "Lunch"
            "SNACK" -> "Snacks"
            else -> "Dinner"
        }
        val titleToLog = recipe.titleEn
        val noteText = "Followed Day $dayNumber PCOS plan (${recipe.calories} kcal, ${recipe.proteinGrams}g protein)"

        viewModelScope.launch {
            val savedItem = if (userId > 0) {
                repository.logMeal(userId, titleToLog, catLabel, todayDate, noteText).getOrNull()
            } else null

            if (userId > 0) {
                val fallbackItem = savedItem ?: com.simats.enhancedcyclecareai.data.model.MealLogItem(
                    id = -(System.currentTimeMillis().toInt() and 0x7FFFFFFF).coerceAtLeast(1),
                    mealTitle = titleToLog,
                    mealCategory = catLabel,
                    loggedDate = todayDate,
                    notes = noteText
                )
                val existing = session?.getCachedMealLogs(userId)?.toMutableList() ?: mutableListOf()
                existing.add(0, fallbackItem)
                session?.saveCachedMealLogs(userId, existing)
                _uiState.value = _uiState.value.copy(todayLoggedCount = _uiState.value.todayLoggedCount + 1)
            }

            val toastMsg = if (lang == "ta") {
                "${recipe.titleTa} உணவுப் பதிவில் சேர்க்கப்பட்டது!"
            } else {
                "Logged '${recipe.titleEn}' to your Meal History!"
            }
            _uiEvent.emit(PersonalizedNutritionUiEvent.ShowToast(toastMsg))
        }
    }

    fun onBackClicked() {
        viewModelScope.launch {
            _uiEvent.emit(PersonalizedNutritionUiEvent.NavigateBack)
        }
    }

    fun onSeeRecommendedMealsClicked() {
        viewModelScope.launch {
            _uiEvent.emit(PersonalizedNutritionUiEvent.SeeRecommendedMeals)
        }
    }

    fun onSeeExampleMealClicked() {
        try {
            SessionManager.getInstance(currentContext).saveSelectedMealTitle(_uiState.value.dailyTipExampleMeal)
        } catch (_: Exception) {}
        viewModelScope.launch {
            _uiEvent.emit(PersonalizedNutritionUiEvent.ViewRecipe(_uiState.value.dailyTipExampleMeal))
        }
    }

    fun onViewRecipeClicked(mealTitle: String) {
        try {
            SessionManager.getInstance(currentContext).saveSelectedMealTitle(mealTitle)
        } catch (_: Exception) {}
        viewModelScope.launch {
            _uiEvent.emit(PersonalizedNutritionUiEvent.ViewRecipe(mealTitle))
        }
    }

    fun onReplaceMealClicked(category: String, mealTitle: String, dayNumber: Int = 0) {
        try {
            val session = SessionManager.getInstance(currentContext)
            session.saveReplacingMealInfo(category, mealTitle)
            session.saveSelectedMealTitle(mealTitle)
            session.savePcosReplaceTargetDay(dayNumber)
        } catch (_: Exception) {}
        viewModelScope.launch {
            _uiEvent.emit(PersonalizedNutritionUiEvent.ReplaceMeal(mealTitle))
        }
    }

    fun onReplaceMealClicked(mealTitle: String) {
        val cat = _uiState.value.mealPlanItems.firstOrNull { it.title.equals(mealTitle, ignoreCase = true) }?.category ?: "BREAKFAST"
        onReplaceMealClicked(cat, mealTitle, if (_uiState.value.isPcosExperience) _uiState.value.selectedDayNumber else 0)
    }

    fun onOpenMealLogClicked() {
        viewModelScope.launch {
            _uiEvent.emit(PersonalizedNutritionUiEvent.OpenMealLog)
        }
    }

    fun onBottomNavTabSelected(tab: String) {
        _selectedTab.value = tab
    }
}
