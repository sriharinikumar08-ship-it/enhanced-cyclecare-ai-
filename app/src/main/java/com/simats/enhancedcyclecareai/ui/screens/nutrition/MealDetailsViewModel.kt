package com.simats.enhancedcyclecareai.ui.screens.nutrition

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.enhancedcyclecareai.R
import com.simats.enhancedcyclecareai.data.repository.NutritionRepository
import com.simats.enhancedcyclecareai.data.session.SessionManager
import com.simats.enhancedcyclecareai.domain.nutrition.CuisineMealCatalog
import com.simats.enhancedcyclecareai.domain.nutrition.PcosMealRecipe
import com.simats.enhancedcyclecareai.domain.nutrition.PcosNutritionCatalog
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Locale

sealed interface MealDetailsUiEvent {
    data object NavigateBack : MealDetailsUiEvent
    data object AddToMealLog : MealDetailsUiEvent
    data object ReplaceMeal : MealDetailsUiEvent
    data object NavigateToAiAssistant : MealDetailsUiEvent
    data class ShowToast(val message: String) : MealDetailsUiEvent
}

data class PreparationStep(
    val stepNumber: Int,
    val title: String,
    val description: String,
    val titleTa: String = "",
    val descriptionTa: String = "",
    val stepPhotoRes: Int = 0
)

data class BilingualIngredient(
    val nameEn: String,
    val quantityEn: String,
    val nameTa: String,
    val quantityTa: String,
    val iconRes: Int
)

data class RecipeAiAnswer(
    val question: String,
    val answer: String
)

data class MealDetailsUiState(
    val subtitle: String = "NUTRITION • CYCLECARE AI",
    val title: String = "Recipe & Preparation",
    val mealTitle: String = "Lentil & spinach bowl",
    val canonicalTitle: String = "Lentil & spinach bowl",
    val isFavorite: Boolean = false,
    val secondaryTitle: String = "",
    val secondaryDescription: String = "",
    val mealCategory: String = "BREAKFAST",
    val selectedLanguage: String = "both",
    val isBilingualAvailable: Boolean = false,
    val description: String = "A deeply nourishing, iron-dense bowl of golden yellow lentils simmered with fresh tender baby spinach, tempered with cumin, garlic, and fresh lemon juice.",
    val tags: List<String> = listOf("Indian Home-style", "Vegetarian", "No eggs", "Peanut-free"),
    val prepTime: String = "10 mins",
    val cookTime: String = "15 mins",
    val totalTime: String = "25 mins",
    val servings: String = "1 serving",
    val kcal: String = "360",
    val protein: String = "15 g",
    val fiber: String = "9 g",
    val servingNote: String = "Values per standard portion. Gentle on digestion, supports steady blood sugar and natural energy.",
    val foodImageRes: Int = R.drawable.ic_food_lentil_spinach,
    val ingredientsSubtitle: String = "Serves 1 - standard everyday portion",
    val ingredients: List<String> = emptyList(),
    val structuredIngredients: List<CuisineMealCatalog.StructuredIngredient> = emptyList(),
    val bilingualIngredients: List<BilingualIngredient> = emptyList(),
    val preparationSteps: List<PreparationStep> = emptyList(),
    val substitutionTitle: String = "Personalized Substitutions & Safety",
    val substitutionText: String = "Can use red masoor dal or brown lentils. Tender methi or kale can be substituted for spinach.",
    val substitutionFooter: String = "Zero peanuts, peanut oils, or eggs. Formulated safely for your recorded preferences.",
    val quickAiQuestions: List<String> = listOf(
        "Can I add more spices?",
        "Can I skip the green chilli?",
        "Can I replace carrots?",
        "How do I make this recipe quicker?",
        "Can I prepare the batter earlier?"
    ),
    val currentAiAnswer: RecipeAiAnswer? = null,
    val customAiInput: String = "",
    val isAiThinking: Boolean = false,
    val footerDisclaimer: String = "For everyday nourishment and home cooking. Prepared to support steady energy and cycle balance."
)

class MealDetailsViewModel(
    private val repository: NutritionRepository = NutritionRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(MealDetailsUiState())
    val uiState: StateFlow<MealDetailsUiState> = _uiState.asStateFlow()

    private val _selectedTab = MutableStateFlow("Nutrition")
    val selectedTab: StateFlow<String> = _selectedTab.asStateFlow()

    private val _uiEvent = MutableSharedFlow<MealDetailsUiEvent>()
    val uiEvent: SharedFlow<MealDetailsUiEvent> = _uiEvent.asSharedFlow()

    private var currentContext: Context? = null
    private var activePcosRecipe: PcosMealRecipe? = null

    init {
        loadMealDetails()
    }

    fun setLanguage(langCode: String) {
        val cleanLang = when (langCode) {
            "ta" -> "ta"
            "en" -> "en"
            else -> "both"
        }
        try {
            SessionManager.getInstance(currentContext).setPreferredNutritionLanguage(cleanLang)
        } catch (_: Exception) {}
        _uiState.value = _uiState.value.copy(selectedLanguage = cleanLang)
        activePcosRecipe?.let { applyPcosRecipe(it, cleanLang) }
    }

    fun toggleFavoriteRecipe() {
        val target = _uiState.value.canonicalTitle.ifBlank { _uiState.value.mealTitle }
        val nowFav = try {
            SessionManager.getInstance(currentContext).toggleFavoriteRecipe(target)
        } catch (_: Exception) {
            !_uiState.value.isFavorite
        }
        _uiState.value = _uiState.value.copy(isFavorite = nowFav)
        viewModelScope.launch {
            val msg = if (nowFav) "Saved to Favorite Recipes" else "Removed from Favorite Recipes"
            _uiEvent.emit(MealDetailsUiEvent.ShowToast(msg))
        }
    }

    private fun applyPcosRecipe(recipe: PcosMealRecipe, lang: String) {
        val isTaOnly = lang == "ta"
        val isEnOnly = lang == "en"
        val isBoth = !isTaOnly && !isEnOnly
        val isFav = try {
            SessionManager.getInstance(currentContext).isRecipeFavorite(recipe.titleEn)
        } catch (_: Exception) {
            false
        }
        val item = PcosNutritionCatalog.toNutritionMealItem(recipe, if (isTaOnly) "ta" else "en")
        val structured = recipe.ingredients.map { ing ->
            CuisineMealCatalog.StructuredIngredient(
                name = if (isTaOnly) ing.nameTa else ing.nameEn,
                quantity = if (isTaOnly) ing.quantityTa else ing.quantityEn,
                iconRes = ing.iconRes
            )
        }
        val bilingualIngs = recipe.ingredients.map { ing ->
            BilingualIngredient(
                nameEn = ing.nameEn,
                quantityEn = ing.quantityEn,
                nameTa = ing.nameTa,
                quantityTa = ing.quantityTa,
                iconRes = ing.iconRes
            )
        }
        val prepMin = (recipe.prepTimeMinutes / 2).coerceAtLeast(5)
        val cookMin = (recipe.prepTimeMinutes - prepMin).coerceAtLeast(5)
        _uiState.value = _uiState.value.copy(
            subtitle = when {
                isTaOnly -> "PCOS உணவு செய்முறை • CYCLECARE AI"
                isBoth -> "PCOS RECIPE (EN + தமிழ்) • CYCLECARE AI"
                else -> "PCOS RECIPE • CYCLECARE AI"
            },
            title = when {
                isTaOnly -> "உணவு செய்முறை & தயாரிப்பு"
                isBoth -> "Recipe & Preparation · செய்முறை"
                else -> "Recipe & Preparation"
            },
            mealTitle = if (isTaOnly) recipe.titleTa else recipe.titleEn,
            canonicalTitle = recipe.titleEn,
            isFavorite = isFav,
            secondaryTitle = if (isTaOnly) recipe.titleEn else recipe.titleTa,
            description = if (isTaOnly) recipe.summaryTa else recipe.summaryEn,
            secondaryDescription = if (isBoth) recipe.summaryTa else "",
            mealCategory = recipe.category,
            selectedLanguage = lang,
            isBilingualAvailable = true,
            kcal = recipe.calories.toString(),
            protein = "${recipe.proteinGrams} g",
            fiber = "${recipe.fiberGrams} g",
            servingNote = if (isBoth) "${recipe.balanceNoteEn}\n${recipe.balanceNoteTa}" else recipe.displayBalanceNote(lang),
            tags = item.tags,
            prepTime = "$prepMin mins",
            cookTime = "$cookMin mins",
            totalTime = "${recipe.prepTimeMinutes} mins",
            servings = if (isTaOnly) "1 நபருக்கு" else if (isBoth) "Serves 1 · 1 நபர்" else "Serves 1",
            ingredientsSubtitle = when {
                isTaOnly -> "1 நபருக்கான அளவு"
                isBoth -> "Serves 1 (English & தமிழ்)"
                else -> "Serves 1 - standard everyday portion"
            },
            foodImageRes = recipe.resolvedPhotoRes(),
            ingredients = item.ingredients,
            structuredIngredients = structured,
            bilingualIngredients = bilingualIngs,
            preparationSteps = recipe.steps.map { step ->
                PreparationStep(
                    stepNumber = step.stepNumber,
                    title = if (isTaOnly) step.titleTa else step.titleEn,
                    description = if (isTaOnly) step.instructionTa else step.instructionEn,
                    titleTa = if (isBoth) step.titleTa else "",
                    descriptionTa = if (isBoth) step.instructionTa else "",
                    stepPhotoRes = com.simats.enhancedcyclecareai.domain.media.MediaCatalog.forCookingStep(
                        stepTitle = "${step.titleEn} ${step.titleTa}",
                        stepDescription = "${step.instructionEn} ${step.instructionTa}",
                        dishTitle = recipe.titleEn
                    )
                )
            },
            substitutionTitle = when {
                isTaOnly -> "மாற்று உணவுகள் & சத்து விளக்கம்"
                isBoth -> "Why It Helps & Swaps · நன்மைகள் & மாற்று"
                else -> "Why It Helps & Suitable Swaps"
            },
            substitutionText = if (isBoth) {
                "${recipe.whyHelpfulEn}\n${recipe.whyHelpfulTa}\n${item.substitutionsText}"
            } else {
                "${recipe.displayWhyHelpful(lang)}\n${item.substitutionsText}"
            },
            substitutionFooter = if (isBoth) {
                "Supports daily wellness; does not cure PCOS.\nஉணவு PCOS-ஐ குணப்படுத்தாது; அன்றாட நலனுக்கு உதவும்."
            } else if (isTaOnly) {
                "உணவு PCOS-ஐ குணப்படுத்தாது; அன்றாட நலனுக்கு உதவும்."
            } else {
                "Supports balanced daily nourishment; does not cure PCOS or replace medical care."
            },
            currentAiAnswer = RecipeAiAnswer(
                question = if (isTaOnly) "${recipe.titleTa} பற்றி கேட்கவும்" else "Welcome to ${recipe.titleEn}!",
                answer = if (isTaOnly) {
                    "இந்த உணவில் ${recipe.calories} kcal, ${recipe.proteinGrams}g புரதம் மற்றும் ${recipe.fiberGrams}g நார்ச்சத்து உள்ளது."
                } else {
                    "This PCOS-supportive dish provides ${recipe.calories} kcal, ${recipe.proteinGrams}g protein, and ${recipe.fiberGrams}g fiber in ~${recipe.prepTimeMinutes} minutes."
                }
            )
        )
    }

    fun loadMealDetails(context: Context? = null, title: String? = null) {
        if (context != null) currentContext = context

        val session = try {
            SessionManager.getInstance(currentContext)
        } catch (_: Exception) {
            null
        }

        val targetTitle = title ?: session?.getSelectedMealTitle() ?: _uiState.value.mealTitle
        val savedLang = session?.getPreferredNutritionLanguage()?.takeIf { it == "en" || it == "ta" || it == "both" } ?: "both"

        val pcosMatch = PcosNutritionCatalog.findRecipeByTitleOrKey(targetTitle)
        if (pcosMatch != null) {
            activePcosRecipe = pcosMatch
            applyPcosRecipe(pcosMatch, savedLang)
            return
        }
        activePcosRecipe = null

        val preferredStyle = session?.getPreferredMealStyle() ?: "Indian · Home-style · Quick meals"
        val isVeg = session?.getDietaryPreference()?.contains("Vegetarian", ignoreCase = true) ?: true

        // 1. Fetch rich culinary information from CuisineMealCatalog
        val catalogMeal = CuisineMealCatalog.getMealDetails(
            title = targetTitle,
            cuisine = preferredStyle,
            isVegetarian = isVeg
        )

        val imageRes = CuisineMealCatalog.getFoodPhotoRes(catalogMeal.title)
        val structuredIngs = CuisineMealCatalog.getStructuredIngredients(catalogMeal.ingredients)

        val (prep, cook, total) = calculateTimes(catalogMeal.title, catalogMeal.tags)

        _uiState.value = _uiState.value.copy(
            mealTitle = catalogMeal.title,
            canonicalTitle = catalogMeal.title,
            isFavorite = session?.isRecipeFavorite(catalogMeal.title) ?: false,
            secondaryTitle = "",
            mealCategory = catalogMeal.category,
            selectedLanguage = savedLang,
            isBilingualAvailable = false,
            description = catalogMeal.description,
            kcal = catalogMeal.kcal,
            protein = catalogMeal.protein,
            fiber = catalogMeal.fiber,
            tags = catalogMeal.tags,
            prepTime = prep,
            cookTime = cook,
            totalTime = total,
            servings = "Serves 1",
            foodImageRes = imageRes,
            ingredients = catalogMeal.ingredients,
            structuredIngredients = structuredIngs,
            preparationSteps = catalogMeal.instructions.map { s ->
                PreparationStep(
                    stepNumber = s.stepNumber,
                    title = s.title,
                    description = s.description,
                    stepPhotoRes = com.simats.enhancedcyclecareai.domain.media.MediaCatalog.forCookingStep(
                        stepTitle = s.title,
                        stepDescription = s.description,
                        dishTitle = catalogMeal.title
                    )
                )
            },
            substitutionText = catalogMeal.substitutionsText,
            currentAiAnswer = RecipeAiAnswer(
                question = "Welcome to ${catalogMeal.title}!",
                answer = "Hi! I'm your CycleCare AI Cooking Assistant. Ask me anything about preparing, customizing, or swapping ingredients in this recipe."
            )
        )

        // 2. Query remote server in background
        viewModelScope.launch {
            val result = repository.getMealDetails(title = targetTitle)
            if (result.isSuccess) {
                val detail = result.getOrNull()
                if (detail != null && detail.title.equals(targetTitle, ignoreCase = true)) {
                    val remoteIngs = if (detail.ingredients.isNotEmpty()) detail.ingredients else catalogMeal.ingredients
                    val remoteStructured = CuisineMealCatalog.getStructuredIngredients(remoteIngs)
                    val remoteSteps = if (detail.instructions.isNotEmpty()) {
                        detail.instructions.map { s -> PreparationStep(s.stepNumber, s.title, s.description) }
                    } else _uiState.value.preparationSteps

                    _uiState.value = _uiState.value.copy(
                        mealTitle = detail.title,
                        description = detail.description,
                        kcal = detail.kcal,
                        protein = detail.protein,
                        fiber = detail.fiber,
                        ingredients = remoteIngs,
                        structuredIngredients = remoteStructured,
                        preparationSteps = remoteSteps,
                        substitutionText = if (detail.substitutionsText.isNotBlank()) detail.substitutionsText else _uiState.value.substitutionText
                    )
                }
            }
        }
    }

    private fun calculateTimes(title: String, tags: List<String>): Triple<String, String, String> {
        val lower = title.lowercase(Locale.ENGLISH)
        return when {
            "poha" in lower -> Triple("5 mins", "10 mins", "15 mins")
            "besan" in lower || "chilla" in lower -> Triple("5 mins", "10 mins", "15 mins")
            "spinach" in lower || "lentil" in lower -> Triple("10 mins", "15 mins", "25 mins")
            "idli" in lower -> Triple("10 mins", "12 mins", "22 mins")
            "khichdi" in lower -> Triple("8 mins", "18 mins", "26 mins")
            "curd" in lower -> Triple("5 mins", "5 mins", "10 mins")
            "sundal" in lower -> Triple("5 mins", "7 mins", "12 mins")
            else -> {
                val tagTime = tags.firstOrNull { it.contains("min", ignoreCase = true) } ?: "20 min"
                val minDigits = tagTime.filter { it.isDigit() }.toIntOrNull() ?: 20
                val prep = (minDigits / 2).coerceAtLeast(5)
                val cook = (minDigits - prep).coerceAtLeast(5)
                Triple("$prep mins", "$cook mins", "$minDigits mins")
            }
        }
    }

    fun onCustomInputChanged(text: String) {
        _uiState.value = _uiState.value.copy(customAiInput = text)
    }

    fun onAskAiQuestion(question: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isAiThinking = true)
            delay(250) // Smooth, natural UX transition
            val answer = generateAiRecipeResponse(question)
            _uiState.value = _uiState.value.copy(
                isAiThinking = false,
                currentAiAnswer = RecipeAiAnswer(question = question, answer = answer),
                customAiInput = ""
            )
            _uiEvent.emit(MealDetailsUiEvent.ShowToast("AI Cooking Assistant answered"))
        }
    }

    private fun generateAiRecipeResponse(question: String): String {
        val dishContext = _uiState.value.canonicalTitle.ifBlank { _uiState.value.mealTitle }
        return com.simats.enhancedcyclecareai.domain.guidance.AiAssistantEngine.generateReply(
            query = question,
            activeMealTitle = dishContext,
            conversationHistory = emptyList()
        )
    }

    fun onOpenFullAiChatClicked() {
        val canonical = _uiState.value.canonicalTitle.ifBlank { _uiState.value.mealTitle }
        try {
            SessionManager.getInstance(currentContext).saveSelectedMealTitle(canonical)
        } catch (_: Exception) {}

        viewModelScope.launch {
            _uiEvent.emit(MealDetailsUiEvent.NavigateToAiAssistant)
        }
    }

    fun onBackClicked() {
        viewModelScope.launch {
            _uiEvent.emit(MealDetailsUiEvent.NavigateBack)
        }
    }

    fun onAddToMealLogClicked() {
        val state = _uiState.value
        val logTitle = activePcosRecipe?.titleEn ?: state.mealTitle
        val logCat = when (state.mealCategory.uppercase(Locale.ENGLISH)) {
            "BREAKFAST" -> "Breakfast"
            "LUNCH" -> "Lunch"
            "SNACK" -> "Snacks"
            else -> "Dinner"
        }
        val session = try { SessionManager.getInstance(currentContext) } catch (_: Exception) { null }
        val userId = session?.getUserId() ?: -1
        val today = java.text.SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).format(java.util.Date())

        viewModelScope.launch {
            if (userId > 0) {
                val remote = repository.logMeal(
                    userId = userId,
                    title = logTitle,
                    category = logCat,
                    date = today,
                    notes = "Logged from recipe (${state.kcal} kcal, ${state.protein} protein)"
                ).getOrNull()
                val localEntry = remote ?: com.simats.enhancedcyclecareai.data.model.MealLogItem(
                    id = -(System.currentTimeMillis().toInt() and 0x7FFFFFFF).coerceAtLeast(1),
                    mealTitle = logTitle,
                    mealCategory = logCat,
                    loggedDate = today,
                    notes = "Logged from recipe (${state.kcal} kcal, ${state.protein} protein)"
                )
                val cached = session?.getCachedMealLogs(userId)?.toMutableList() ?: mutableListOf()
                cached.add(0, localEntry)
                session?.saveCachedMealLogs(userId, cached)
            }
            _uiEvent.emit(MealDetailsUiEvent.ShowToast("Added ${state.mealTitle} to meal log!"))
            _uiEvent.emit(MealDetailsUiEvent.AddToMealLog)
        }
    }

    fun onReplaceMealClicked() {
        val state = _uiState.value
        try {
            val session = SessionManager.getInstance(currentContext)
            session.saveReplacingMealInfo(state.mealCategory, activePcosRecipe?.titleEn ?: state.mealTitle)
        } catch (_: Exception) {}
        viewModelScope.launch {
            _uiEvent.emit(MealDetailsUiEvent.ShowToast("Opening meal alternatives..."))
            _uiEvent.emit(MealDetailsUiEvent.ReplaceMeal)
        }
    }

    fun onTabSelected(tab: String) {
        _selectedTab.value = tab
    }
}
