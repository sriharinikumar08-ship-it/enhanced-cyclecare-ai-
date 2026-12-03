package com.simats.enhancedcyclecareai.ui.screens.nutrition

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.enhancedcyclecareai.R
import com.simats.enhancedcyclecareai.data.repository.NutritionRepository
import com.simats.enhancedcyclecareai.data.session.SessionManager
import com.simats.enhancedcyclecareai.domain.nutrition.CuisineMealCatalog
import com.simats.enhancedcyclecareai.domain.nutrition.PcosNutritionCatalog
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface FoodAlternativesUiEvent {
    data object NavigateBack : FoodAlternativesUiEvent
    data object SavePreference : FoodAlternativesUiEvent
    data class ViewRecipe(val mealTitle: String) : FoodAlternativesUiEvent
    data class ShowToast(val message: String) : FoodAlternativesUiEvent
}

data class FoodAlternativeItem(
    val id: String,
    val insteadOf: String,
    val title: String,
    val subtitle: String,
    val description: String,
    val tags: List<String>,
    val isSelected: Boolean,
    val iconRes: Int,
    val prepTime: String = "15-20 min",
    val mealCategory: String = "MEAL",
    val ingredientsSummary: String = ""
)

data class FoodAlternativesUiState(
    val subtitle: String = "NUTRITION • CYCLECARE AI",
    val title: String = "Replace Meal",
    val introText: String = "Choose a practical, recognizable home-style meal to replace your current selection.",
    val targetCategory: String = "BREAKFAST",
    val originalMealTitle: String = "",
    val categories: List<String> = listOf("All", "Breakfast", "Lunch", "Snacks", "Dinner"),
    val selectedCategory: String = "Breakfast",
    val alternatives: List<FoodAlternativeItem> = emptyList(),
    val warningText: String = "Allergies and dietary restrictions are strictly respected. Peanut allergens and non-preferred ingredients are excluded.",
    val rememberChoiceTitle: String = "Remember this choice for future recommendations",
    val rememberChoiceSubtitle: String = "When checked, saves this meal as your preferred choice for future recommendations. Uncheck to replace only today's meal.",
    val isRememberChoiceChecked: Boolean = false
)

class FoodAlternativesViewModel(
    private val repository: NutritionRepository = NutritionRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(FoodAlternativesUiState())
    val uiState: StateFlow<FoodAlternativesUiState> = _uiState.asStateFlow()

    private val _selectedTab = MutableStateFlow("Nutrition")
    val selectedTab: StateFlow<String> = _selectedTab.asStateFlow()

    private val _uiEvent = MutableSharedFlow<FoodAlternativesUiEvent>()
    val uiEvent: SharedFlow<FoodAlternativesUiEvent> = _uiEvent.asSharedFlow()

    private var currentContext: Context? = null

    fun loadAlternatives(context: Context? = null, category: String? = null) {
        if (context != null) currentContext = context

        val session = try {
            SessionManager.getInstance(currentContext)
        } catch (_: Exception) {
            null
        }

        val storedCategory = session?.getReplacingMealCategory() ?: "BREAKFAST"
        val originalTitle = session?.getReplacingMealOriginalTitle() ?: ""
        val targetDay = session?.getPcosReplaceTargetDay() ?: 0
        val isPcosExp = session?.getUserExperienceType() == SessionManager.UserExperienceType.PCOS_SUPPORTIVE_CARE
        val lang = session?.getPreferredChatLanguage()?.takeIf { it == "en" || it == "ta" } ?: "en"
        val effectiveCat = category ?: storedCategory

        val preferredStyle = session?.getPreferredMealStyle() ?: "Indian · Home-style · Quick meals"
        val dietaryPref = session?.getDietaryPreference() ?: "Vegetarian"
        val isVeg = dietaryPref.contains("Vegetarian", ignoreCase = true)
        val allergies = (session?.getFoodAllergies() ?: "Peanuts").split(",").map { it.trim() }.filter { it.isNotBlank() }
        val restrictions = (session?.getFoodRestrictions() ?: "No eggs").split(",").map { it.trim() }.filter { it.isNotBlank() }
        val disliked = (session?.getDislikedFoods() ?: "").split(",").map { it.trim() }.filter { it.isNotBlank() }

        val normalizedFilterCat = if (effectiveCat.equals("All", ignoreCase = true)) null else effectiveCat

        val rawDiagnosis = session?.getPreviousPcosDiagnosis()
        val recentSymptom = session?.getRecentSymptomTitle()
        val tempSymptoms = if (!recentSymptom.isNullOrBlank()) {
            listOf(com.simats.enhancedcyclecareai.data.model.SymptomRecord(id = -1, userId = session?.getUserId() ?: -1, symptomName = recentSymptom, severity = "5", symptomDate = "2026-01-01", notes = null, createdAt = null))
        } else emptyList()
        val lifestyleRecords = session?.getAllLifestyleRecords() ?: emptyList()

        val classification = com.simats.enhancedcyclecareai.domain.nutrition.UserScenarioClassifier.classify(
            pcosDiagnosis = rawDiagnosis,
            cycles = emptyList(),
            symptoms = tempSymptoms,
            typicalCycleLengthDays = session?.getTypicalCycleLength()?.toIntOrNull(),
            lifestyleRecords = lifestyleRecords
        )

        val alts = if (isPcosExp && normalizedFilterCat != null) {
            PcosNutritionCatalog.getAlternativesForSlot(
                category = normalizedFilterCat,
                currentTitleOrKey = originalTitle,
                dietaryPreference = dietaryPref,
                allergies = allergies,
                restrictions = restrictions,
                dislikedFoods = disliked
            ).mapIndexed { index, r ->
                FoodAlternativeItem(
                    id = r.mealKey,
                    insteadOf = originalTitle,
                    title = r.titleEn,
                    subtitle = if (lang == "ta") r.titleTa else "${r.titleTa} · ${r.balanceNoteEn}",
                    description = r.displaySummary(lang),
                    tags = listOf("${r.calories} kcal", "${r.proteinGrams}g P", "${r.fiberGrams}g F", "${r.prepTimeMinutes} min"),
                    isSelected = index == 0,
                    iconRes = r.resolvedPhotoRes(),
                    prepTime = "${r.prepTimeMinutes} min",
                    mealCategory = r.category,
                    ingredientsSummary = r.ingredients.joinToString(", ") { if (lang == "ta") it.nameTa else it.nameEn }
                )
            }
        } else {
            CuisineMealCatalog.getCategoryMealAlternatives(
                scenario = classification.scenario,
                category = normalizedFilterCat,
                cuisine = preferredStyle,
                isVegetarian = isVeg,
                allergies = allergies,
                restrictions = restrictions,
                currentMealTitle = if (originalTitle.isNotBlank()) originalTitle else null
            )
        }

        val displayCat = when {
            effectiveCat.contains("Break", ignoreCase = true) -> "Breakfast"
            effectiveCat.contains("Lunch", ignoreCase = true) -> "Lunch"
            effectiveCat.contains("Snack", ignoreCase = true) -> "Snacks"
            effectiveCat.contains("Dinner", ignoreCase = true) -> "Dinner"
            else -> effectiveCat
        }

        val firstSelected = alts.firstOrNull()?.title ?: ""

        val subtitleText = if (firstSelected.isNotBlank()) {
            "When checked, saves '$firstSelected' as your preferred choice for future $displayCat recommendations. Uncheck to replace only today's meal."
        } else {
            "When checked, saves this meal as your preferred choice for future $displayCat recommendations. Uncheck to replace only today's meal."
        }

        val warningMsg = if (allergies.isNotEmpty()) {
            "${allergies.joinToString(", ")} excluded. Recipes are checked for your recorded preferences."
        } else {
            "Recipes are prepared to match your recorded dietary preferences."
        }

        _uiState.value = _uiState.value.copy(
            title = "Replace $displayCat",
            targetCategory = displayCat,
            originalMealTitle = originalTitle,
            selectedCategory = displayCat,
            alternatives = alts,
            warningText = warningMsg,
            rememberChoiceSubtitle = subtitleText
        )
    }

    fun onCategorySelected(category: String) {
        val mappedCat = when (category) {
            "Breakfast" -> "BREAKFAST"
            "Lunch" -> "LUNCH"
            "Snacks" -> "SNACK"
            "Dinner" -> "DINNER"
            else -> "All"
        }
        _uiState.value = _uiState.value.copy(selectedCategory = category)
        loadAlternatives(currentContext, if (mappedCat == "All") null else mappedCat)
    }

    fun onSelectAlternative(id: String) {
        val updated = _uiState.value.alternatives.map { item ->
            item.copy(isSelected = (item.id == id))
        }
        val selectedItem = updated.firstOrNull { it.isSelected }
        val displayCat = _uiState.value.targetCategory

        _uiState.value = _uiState.value.copy(
            alternatives = updated,
            rememberChoiceSubtitle = "When checked, saves '${selectedItem?.title ?: "this choice"}' as your preferred choice for future $displayCat recommendations. Uncheck to replace only today's meal."
        )
    }

    fun onToggleRememberChoice(checked: Boolean) {
        _uiState.value = _uiState.value.copy(isRememberChoiceChecked = checked)
    }

    fun onViewRecipeClicked(mealTitle: String) {
        try {
            SessionManager.getInstance(currentContext).saveSelectedMealTitle(mealTitle)
        } catch (_: Exception) {}
        viewModelScope.launch {
            _uiEvent.emit(FoodAlternativesUiEvent.ViewRecipe(mealTitle))
        }
    }

    fun onBackClicked() {
        viewModelScope.launch {
            _uiEvent.emit(FoodAlternativesUiEvent.NavigateBack)
        }
    }

    fun onSavePreferenceClicked() {
        val selectedItem = _uiState.value.alternatives.firstOrNull { it.isSelected }
        if (selectedItem == null) {
            viewModelScope.launch {
                _uiEvent.emit(FoodAlternativesUiEvent.ShowToast("Please select an alternative meal."))
            }
            return
        }

        val session = try {
            SessionManager.getInstance(currentContext)
        } catch (_: Exception) {
            null
        }

        val cat = _uiState.value.targetCategory
        val targetDay = session?.getPcosReplaceTargetDay() ?: 0
        if (targetDay in 1..7) {
            session?.savePcosWeeklyMealOverride(targetDay, cat, selectedItem.title)
            session?.savePcosReplaceTargetDay(0)
        }
        // 1. Update active meal slot for today's meal plan
        session?.saveActiveMealSlot(cat, selectedItem.title)

        // 2. If user explicitly opted into saving future preference, persist it
        if (_uiState.value.isRememberChoiceChecked) {
            session?.saveMealSlotPreference(cat, selectedItem.title)
        }

        viewModelScope.launch {
            val note = if (_uiState.value.isRememberChoiceChecked) {
                "Replaced $cat with '${selectedItem.title}' and saved for future plans!"
            } else {
                "Replaced today's $cat with '${selectedItem.title}'!"
            }
            _uiEvent.emit(FoodAlternativesUiEvent.ShowToast(note))
            _uiEvent.emit(FoodAlternativesUiEvent.SavePreference)
        }
    }

    fun onTabSelected(tab: String) {
        _selectedTab.value = tab
    }
}
