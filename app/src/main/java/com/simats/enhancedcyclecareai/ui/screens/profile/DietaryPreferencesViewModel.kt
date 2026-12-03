package com.simats.enhancedcyclecareai.ui.screens.profile

import androidx.lifecycle.ViewModel
import android.content.Context
import androidx.lifecycle.viewModelScope
import com.simats.enhancedcyclecareai.data.model.UpdateProfileDetailsRequest
import com.simats.enhancedcyclecareai.data.repository.ProfileRepository
import com.simats.enhancedcyclecareai.data.session.SessionManager
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface DietaryPreferencesUiEvent {
    data object NavigateBack : DietaryPreferencesUiEvent
    data object NavigateToHome : DietaryPreferencesUiEvent
    data class ShowToast(val message: String) : DietaryPreferencesUiEvent
}

class DietaryPreferencesViewModel(
    private val profileRepository: ProfileRepository = ProfileRepository()
) : ViewModel() {

    private val _eatingStyle = MutableStateFlow("Vegetarian")
    val eatingStyle: StateFlow<String> = _eatingStyle.asStateFlow()

    private val _foodAllergies = MutableStateFlow("Peanuts")
    val foodAllergies: StateFlow<String> = _foodAllergies.asStateFlow()

    private val _dislikedFoods = MutableStateFlow("Mushrooms")
    val dislikedFoods: StateFlow<String> = _dislikedFoods.asStateFlow()

    private val _restrictions = MutableStateFlow("No eggs")
    val restrictions: StateFlow<String> = _restrictions.asStateFlow()

    private val _preferredCuisine = MutableStateFlow("Indian · Home-style")
    val preferredCuisine: StateFlow<String> = _preferredCuisine.asStateFlow()

    private val _selectedPreferences = MutableStateFlow(setOf("Quick meals", "Budget-friendly", "Mild spice"))
    val selectedPreferences: StateFlow<Set<String>> = _selectedPreferences.asStateFlow()

    private val _prepTime = MutableStateFlow("15–30 minutes")
    val prepTime: StateFlow<String> = _prepTime.asStateFlow()

    private val _previousPcosDiagnosis = MutableStateFlow<String?>(null)
    val previousPcosDiagnosis: StateFlow<String?> = _previousPcosDiagnosis.asStateFlow()

    private val _selectedTab = MutableStateFlow("Nutrition")
    val selectedTab: StateFlow<String> = _selectedTab.asStateFlow()

    private val _uiEvent = MutableSharedFlow<DietaryPreferencesUiEvent>()
    val uiEvent: SharedFlow<DietaryPreferencesUiEvent> = _uiEvent.asSharedFlow()

    fun loadPreferences(context: Context) {
        try {
            val session = SessionManager.getInstance(context)
            _eatingStyle.value = session.getEatingStyle()
            _foodAllergies.value = session.getFoodAllergies()
            _dislikedFoods.value = session.getDislikedFoods()
            _restrictions.value = session.getFoodRestrictions()
            _preferredCuisine.value = session.getPreferredMealStyle()
            _prepTime.value = session.getPrepTime()
            _previousPcosDiagnosis.value = session.getPreviousPcosDiagnosis()
        } catch (_: Exception) {}

        val userId = try {
            SessionManager.getInstance(context).getUserId()
        } catch (_: Exception) {
            -1
        }

        if (userId > 0) {
            viewModelScope.launch {
                val result = profileRepository.fetchProfile(userId)
                result.onSuccess { response ->
                    response.profile?.let { p ->
                        p.eatingStyle?.let { if (it.isNotBlank()) _eatingStyle.value = it }
                        p.preferredMealStyle?.let { if (it.isNotBlank()) _preferredCuisine.value = it }
                        p.foodAllergies?.let { if (it.isNotBlank()) _foodAllergies.value = it }
                        p.foodRestrictions?.let { if (it.isNotBlank()) _restrictions.value = it }
                        p.dislikedFoods?.let { if (it.isNotBlank()) _dislikedFoods.value = it }
                        p.prepTime?.let { if (it.isNotBlank()) _prepTime.value = it }
                        p.previousPcosDiagnosis?.let { if (it.isNotBlank()) _previousPcosDiagnosis.value = it }
                    }
                }
            }
        }
    }

    fun onEatingStyleChange(value: String) {
        _eatingStyle.value = value
    }

    fun onFoodAllergiesChange(value: String) {
        _foodAllergies.value = value
    }

    fun onDislikedFoodsChange(value: String) {
        _dislikedFoods.value = value
    }

    fun onRestrictionsChange(value: String) {
        _restrictions.value = value
    }

    fun onPreferredCuisineChange(value: String) {
        _preferredCuisine.value = value
    }

    fun togglePreference(pref: String) {
        val current = _selectedPreferences.value.toMutableSet()
        if (current.contains(pref)) {
            current.remove(pref)
        } else {
            current.add(pref)
        }
        _selectedPreferences.value = current
    }

    fun onPrepTimeChange(value: String) {
        _prepTime.value = value
    }

    fun onSavePreferences(context: Context? = null) {
        val session = context?.let { SessionManager.getInstance(it) }
        val userId = try {
            session?.getUserId() ?: -1
        } catch (_: Exception) {
            -1
        }

        if (context != null && session != null) {
            try {
                session.saveDietaryProfile(
                    dietaryPreference = _eatingStyle.value,
                    foodAllergies = _foodAllergies.value,
                    foodRestrictions = _restrictions.value,
                    preferredMealStyle = _preferredCuisine.value,
                    eatingStyle = _eatingStyle.value,
                    dislikedFoods = _dislikedFoods.value,
                    prepTime = _prepTime.value
                )
                if (userId > 0) {
                    session.setOnboardingCompleted(userId, true)
                }
            } catch (_: Exception) {}
        }

        viewModelScope.launch {
            if (userId > 0) {
                val savedDiagnosis = session?.getPreviousPcosDiagnosis()
                val result = profileRepository.updateProfileDetails(
                    UpdateProfileDetailsRequest(
                        userId = userId,
                        dietaryPreference = _eatingStyle.value,
                        eatingStyle = _eatingStyle.value,
                        foodAllergies = _foodAllergies.value,
                        dislikedFoods = _dislikedFoods.value,
                        foodRestrictions = _restrictions.value,
                        preferredMealStyle = _preferredCuisine.value,
                        prepTime = _prepTime.value,
                        previousPcosDiagnosis = savedDiagnosis
                    )
                )

                if (result.isSuccess) {
                    _uiEvent.emit(DietaryPreferencesUiEvent.ShowToast("Dietary preferences saved!"))
                    _uiEvent.emit(DietaryPreferencesUiEvent.NavigateToHome)
                } else {
                    _uiEvent.emit(DietaryPreferencesUiEvent.ShowToast("Saved preferences locally."))
                    _uiEvent.emit(DietaryPreferencesUiEvent.NavigateToHome)
                }
            } else {
                _uiEvent.emit(DietaryPreferencesUiEvent.NavigateToHome)
            }
        }
    }

    fun onFinishLater(context: Context? = null) {
        val userId = try {
            SessionManager.getInstance(context).getUserId()
        } catch (_: Exception) {
            -1
        }
        if (context != null && userId > 0) {
            try {
                SessionManager.getInstance(context).setOnboardingCompleted(userId, true)
            } catch (_: Exception) {}
        }
        viewModelScope.launch {
            _uiEvent.emit(DietaryPreferencesUiEvent.NavigateToHome)
        }
    }

    fun onBackClicked() {
        viewModelScope.launch {
            _uiEvent.emit(DietaryPreferencesUiEvent.NavigateBack)
        }
    }
}
