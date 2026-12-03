package com.simats.enhancedcyclecareai.ui.screens.guidance

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.enhancedcyclecareai.data.model.NutritionMealItem
import com.simats.enhancedcyclecareai.data.model.RecommendationItem
import com.simats.enhancedcyclecareai.data.repository.GuidanceRepository
import com.simats.enhancedcyclecareai.data.session.SessionManager
import com.simats.enhancedcyclecareai.domain.nutrition.CuisineMealCatalog
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface PersonalizedGuidanceUiEvent {
    data object NavigateBack : PersonalizedGuidanceUiEvent
    data object NavigateToCycleTracker : PersonalizedGuidanceUiEvent
    data object NavigateToSymptomTracker : PersonalizedGuidanceUiEvent
    data object NavigateToLifestyleTracker : PersonalizedGuidanceUiEvent
    data object NavigateToNutrition : PersonalizedGuidanceUiEvent
    data object NavigateToExerciseGuidance : PersonalizedGuidanceUiEvent
    data class NavigateToYogaBreathing(val initialTab: String) : PersonalizedGuidanceUiEvent
    data object NavigateToProgress : PersonalizedGuidanceUiEvent
    data object NavigateToAiAssistant : PersonalizedGuidanceUiEvent
    data class NavigateToMealDetails(val mealTitle: String) : PersonalizedGuidanceUiEvent
    data class ShowToast(val message: String) : PersonalizedGuidanceUiEvent
}

data class PersonalizedGuidanceUiState(
    val subtitle: String = "GENERAL MENSTRUAL HEALTH • WELLNESS GUIDANCE",
    val title: String = "Menstrual Wellness Guidance",
    val badgeText: String = "General Menstrual Health · Based on your entries",
    val mainHeading: String = "What Can You Do Now?",
    val mainSubheading: String = "Start small. Here are supportive options that fit what you've recorded.",
    val companionTitle: String = "Your awareness companion",
    val companionQuote: String = "\"Every entry helps build clarity. Start by tracking how you feel each day, and we'll highlight helpful wellness habits over time.\"",
    val warningText: String = "Consider professional advice if pain persists, disrupts your routine, or your cycle changes worry you. Educational guidance does not diagnose or replace medical care.",
    val footerNote: String = "You choose what works for you. Suggestions are optional and can be adjusted as your records change.",
    val foodGuidanceMeals: List<NutritionMealItem> = emptyList(),
    val cuisineStyle: String = "Indian Home-style",
    val isPcosExperience: Boolean = false
)

class PersonalizedGuidanceViewModel(
    private val guidanceRepository: GuidanceRepository = GuidanceRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(PersonalizedGuidanceUiState())
    val uiState: StateFlow<PersonalizedGuidanceUiState> = _uiState.asStateFlow()

    private val _recommendations = MutableStateFlow<List<RecommendationItem>>(emptyList())
    val recommendations: StateFlow<List<RecommendationItem>> = _recommendations.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _hasSufficientData = MutableStateFlow(true)
    val hasSufficientData: StateFlow<Boolean> = _hasSufficientData.asStateFlow()

    private val _insufficientReason = MutableStateFlow<String?>(null)
    val insufficientReason: StateFlow<String?> = _insufficientReason.asStateFlow()

    private val _selectedTab = MutableStateFlow("Insights")
    val selectedTab: StateFlow<String> = _selectedTab.asStateFlow()

    private val _uiEvent = MutableSharedFlow<PersonalizedGuidanceUiEvent>(replay = 0, extraBufferCapacity = 64)
    val uiEvent: SharedFlow<PersonalizedGuidanceUiEvent> = _uiEvent.asSharedFlow()

    private var currentContext: Context? = null

    fun loadRecommendations(context: Context) {
        currentContext = context
        val session = try {
            SessionManager.getInstance(context)
        } catch (_: Exception) {
            null
        }

        val userId = session?.getUserId() ?: -1
        val fullName = session?.getUserFullName() ?: ""
        val preferredStyle = session?.getPreferredMealStyle() ?: "Indian · Home-style · Quick meals"
        val dietaryPref = session?.getDietaryPreference() ?: "Vegetarian"
        val isVeg = dietaryPref.contains("Vegetarian", ignoreCase = true)
        val allergies = (session?.getFoodAllergies() ?: "Peanuts").split(",").map { it.trim() }
        val restrictions = (session?.getFoodRestrictions() ?: "No eggs").split(",").map { it.trim() }
        val disliked = (session?.getDislikedFoods() ?: "Mushrooms").split(",").map { it.trim() }

        val rawDiagnosis = session?.getPreviousPcosDiagnosis()
        val lifestyleRecords = session?.getAllLifestyleRecords() ?: emptyList()
        val recentSymptom = session?.getRecentSymptomTitle()
        val tempSymptoms = if (!recentSymptom.isNullOrBlank()) {
            listOf(com.simats.enhancedcyclecareai.data.model.SymptomRecord(id = -1, userId = userId, symptomName = recentSymptom, severity = "5", symptomDate = "2026-01-01", notes = null, createdAt = null))
        } else emptyList()

        val classification = com.simats.enhancedcyclecareai.domain.nutrition.UserScenarioClassifier.classify(
            pcosDiagnosis = rawDiagnosis,
            cycles = emptyList(),
            symptoms = tempSymptoms,
            typicalCycleLengthDays = session?.getTypicalCycleLength()?.toIntOrNull(),
            lifestyleRecords = lifestyleRecords
        )

        // Populate AI Insights: Food Ideas & Preparation from CuisineMealCatalog
        val mealIdeas = CuisineMealCatalog.getRecommendedMeals(
            scenario = classification.scenario,
            cuisine = preferredStyle,
            isVegetarian = isVeg,
            allergies = allergies,
            restrictions = restrictions,
            disliked = disliked
        )

        val cuisineLabel = if (preferredStyle.contains("Indian", ignoreCase = true)) "Indian Home-style" else preferredStyle.split("·").first().trim()
        val isPcosExp = session?.getUserExperienceType() == SessionManager.UserExperienceType.PCOS_SUPPORTIVE_CARE

        _uiState.value = _uiState.value.copy(
            isPcosExperience = isPcosExp,
            subtitle = if (isPcosExp) "PCOS SUPPORTIVE CARE • LIFESTYLE GUIDANCE" else "GENERAL MENSTRUAL HEALTH • WELLNESS GUIDANCE",
            title = if (isPcosExp) "PCOS Supportive Guidance" else "Menstrual Wellness Guidance",
            badgeText = if (isPcosExp) "PCOS Supportive Care · Voluntary Clinical Profile" else "General Menstrual Health · Based on your entries",
            mainHeading = if (isPcosExp) "Supportive Care for PCOS" else "Support Your Natural Cycle",
            warningText = if (isPcosExp) {
                "Nutrition, exercise, yoga, and stress care provide supportive lifestyle guidance and do not cure PCOS or replace medical care from your physician."
            } else {
                "Consider professional advice if pain persists, disrupts your routine, or cycle changes worry you. Educational guidance does not diagnose or replace medical care."
            },
            foodGuidanceMeals = mealIdeas,
            cuisineStyle = cuisineLabel
        )

        if (userId <= 0) {
            _uiState.value = _uiState.value.copy(
                mainSubheading = "Log in to receive personalized wellness guidance tailored to your cycle."
            )
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            val result = guidanceRepository.getPersonalizedGuidance(
                userId = userId,
                userName = fullName,
                preferredCuisine = preferredStyle,
                dietaryPreference = dietaryPref,
                pcosDiagnosis = rawDiagnosis,
                lifestyleRecords = lifestyleRecords,
                foodAllergies = allergies,
                foodRestrictions = restrictions
            )
            _isLoading.value = false

            if (result.isSuccess) {
                val data = result.getOrNull()
                if (data != null) {
                    _recommendations.value = data.recommendations
                    _hasSufficientData.value = data.hasSufficientData
                    _insufficientReason.value = data.insufficientDataReason

                    _uiState.value = _uiState.value.copy(
                        mainSubheading = data.greeting,
                        companionTitle = data.companionTitle,
                        companionQuote = data.companionQuote
                    )
                }
            } else {
                _uiEvent.emit(
                    PersonalizedGuidanceUiEvent.ShowToast(
                        result.exceptionOrNull()?.message ?: "Unable to load recommendations"
                    )
                )
            }
        }
    }

    fun onMealItemClicked(mealTitle: String) {
        try {
            SessionManager.getInstance(currentContext).saveSelectedMealTitle(mealTitle)
        } catch (_: Exception) {}

        viewModelScope.launch {
            _uiEvent.emit(PersonalizedGuidanceUiEvent.NavigateToMealDetails(mealTitle))
        }
    }

    fun onActionItemClicked(target: String) {
        when (target.lowercase()) {
            "cycle" -> {
                _uiEvent.tryEmit(PersonalizedGuidanceUiEvent.ShowToast("Opening cycle tracker..."))
                _uiEvent.tryEmit(PersonalizedGuidanceUiEvent.NavigateToCycleTracker)
            }
            "symptom" -> {
                _uiEvent.tryEmit(PersonalizedGuidanceUiEvent.ShowToast("Opening symptom tracker..."))
                _uiEvent.tryEmit(PersonalizedGuidanceUiEvent.NavigateToSymptomTracker)
            }
            "lifestyle" -> {
                _uiEvent.tryEmit(PersonalizedGuidanceUiEvent.ShowToast("Opening lifestyle tracker..."))
                _uiEvent.tryEmit(PersonalizedGuidanceUiEvent.NavigateToLifestyleTracker)
            }
            "nutrition" -> {
                _uiEvent.tryEmit(PersonalizedGuidanceUiEvent.ShowToast("Opening nutrition care..."))
                _uiEvent.tryEmit(PersonalizedGuidanceUiEvent.NavigateToNutrition)
            }
            "exercise" -> {
                _uiEvent.tryEmit(PersonalizedGuidanceUiEvent.NavigateToExerciseGuidance)
            }
            "yoga" -> {
                _uiEvent.tryEmit(PersonalizedGuidanceUiEvent.NavigateToYogaBreathing("YOGA"))
            }
            "breathing" -> {
                _uiEvent.tryEmit(PersonalizedGuidanceUiEvent.NavigateToYogaBreathing("BREATHING"))
            }
            "progress" -> {
                _uiEvent.tryEmit(PersonalizedGuidanceUiEvent.NavigateToProgress)
            }
            "ai_assistant" -> {
                _uiEvent.tryEmit(PersonalizedGuidanceUiEvent.NavigateToAiAssistant)
            }
            else -> {
                _uiEvent.tryEmit(PersonalizedGuidanceUiEvent.ShowToast("Opening guidance details..."))
            }
        }
    }

    fun onBackClicked() {
        viewModelScope.launch {
            _uiEvent.emit(PersonalizedGuidanceUiEvent.NavigateBack)
        }
    }

    fun onOpenCycleTrackerClicked() {
        onActionItemClicked("cycle")
    }

    fun onRecordSymptomClicked() {
        onActionItemClicked("symptom")
    }

    fun onCheckLifestyleClicked() {
        onActionItemClicked("lifestyle")
    }

    fun onExploreNutritionClicked() {
        onActionItemClicked("nutrition")
    }

    fun onExploreExerciseClicked() {
        onActionItemClicked("exercise")
    }

    fun onTabSelected(tab: String) {
        _selectedTab.value = tab
    }
}
