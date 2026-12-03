package com.simats.enhancedcyclecareai.ui.screens.profile

import android.content.Context
import androidx.lifecycle.ViewModel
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
import java.io.File

sealed interface HealthProfileUiEvent {
    data object NavigateToNextStep : HealthProfileUiEvent
    data object NavigateBack : HealthProfileUiEvent
    data class ShowMessage(val message: String) : HealthProfileUiEvent
}

class HealthProfileViewModel(
    private val profileRepository: ProfileRepository = ProfileRepository()
) : ViewModel() {

    private val _userFullName = MutableStateFlow("")
    val userFullName: StateFlow<String> = _userFullName.asStateFlow()

    private val _userEmail = MutableStateFlow("")
    val userEmail: StateFlow<String> = _userEmail.asStateFlow()

    private val _profileImageUrl = MutableStateFlow<String?>(null)
    val profileImageUrl: StateFlow<String?> = _profileImageUrl.asStateFlow()

    private val _selectedImageFile = MutableStateFlow<File?>(null)
    val selectedImageFile: StateFlow<File?> = _selectedImageFile.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage.asStateFlow()

    private val _age = MutableStateFlow("")
    val age: StateFlow<String> = _age.asStateFlow()

    private val _cycleLength = MutableStateFlow("")
    val cycleLength: StateFlow<String> = _cycleLength.asStateFlow()

    private val _periodLength = MutableStateFlow("")
    val periodLength: StateFlow<String> = _periodLength.asStateFlow()

    private val _mostRecentPeriod = MutableStateFlow("")
    val mostRecentPeriod: StateFlow<String> = _mostRecentPeriod.asStateFlow()

    private val _dietaryPreference = MutableStateFlow("")
    val dietaryPreference: StateFlow<String> = _dietaryPreference.asStateFlow()

    private val _foodAllergies = MutableStateFlow("")
    val foodAllergies: StateFlow<String> = _foodAllergies.asStateFlow()

    private val _foodRestrictions = MutableStateFlow("")
    val foodRestrictions: StateFlow<String> = _foodRestrictions.asStateFlow()

    private val _preferredMealStyle = MutableStateFlow("")
    val preferredMealStyle: StateFlow<String> = _preferredMealStyle.asStateFlow()

    private fun normalizePcosDiagnosis(raw: String?): String? {
        if (raw.isNullOrBlank()) return null
        val clean = raw.trim().lowercase(java.util.Locale.ENGLISH)
        return when {
            clean.startsWith("yes") -> "Yes, diagnosed by a healthcare professional."
            clean.startsWith("no") -> "No, I have not been diagnosed."
            clean.contains("unsure") -> "I'm unsure."
            clean.contains("disclose") -> "Prefer not to disclose."
            else -> raw
        }
    }

    private val _previousPcosDiagnosis = MutableStateFlow<String?>(null)
    val previousPcosDiagnosis: StateFlow<String?> = _previousPcosDiagnosis.asStateFlow()

    private val _uiEvent = MutableSharedFlow<HealthProfileUiEvent>()
    val uiEvent: SharedFlow<HealthProfileUiEvent> = _uiEvent.asSharedFlow()

    /**
     * Loads the logged-in user profile from profile_fetch.php using the ID in SessionManager.
     */
    fun loadUserProfile(context: Context? = null) {
        val userId = try {
            val session = SessionManager.getInstance(context)
            _userFullName.value = session.getUserFullName() ?: ""
            _userEmail.value = session.getUserEmail() ?: ""
            _profileImageUrl.value = session.getProfileImage()
            session.getUserAge()?.let { if (it.isNotBlank()) _age.value = it }
            session.getTypicalCycleLength()?.let { if (it.isNotBlank()) _cycleLength.value = it }
            session.getPeriodLength()?.let { if (it.isNotBlank()) _periodLength.value = it }
            session.getMostRecentPeriod()?.let { if (it.isNotBlank()) _mostRecentPeriod.value = it }
            val savedDiagnosis = normalizePcosDiagnosis(session.getPreviousPcosDiagnosis())
            if (savedDiagnosis != null) {
                _previousPcosDiagnosis.value = savedDiagnosis
            }
            session.getUserId()
        } catch (_: Exception) {
            -1
        }

        if (userId > 0) {
            viewModelScope.launch {
                _isLoading.value = true
                val result = profileRepository.fetchProfile(userId)
                _isLoading.value = false

                result.onSuccess { response ->
                    response.profile?.let { profile ->
                        _userFullName.value = profile.fullName
                        _userEmail.value = profile.email
                        _profileImageUrl.value = profile.profileImage
                        _age.value = profile.age ?: ""
                        _cycleLength.value = profile.cycleLength ?: ""
                        _periodLength.value = profile.periodLength ?: ""
                        _mostRecentPeriod.value = profile.mostRecentPeriod ?: ""
                        _dietaryPreference.value = profile.dietaryPreference ?: ""
                        _foodAllergies.value = profile.foodAllergies ?: ""
                        _foodRestrictions.value = profile.foodRestrictions ?: ""
                        _preferredMealStyle.value = profile.preferredMealStyle ?: ""
                        val normalizedDiagnosis = normalizePcosDiagnosis(profile.previousPcosDiagnosis?.ifBlank { null })
                        _previousPcosDiagnosis.value = normalizedDiagnosis
                        try {
                            val session = SessionManager.getInstance(context)
                            session.saveUserAge(profile.age ?: "")
                            session.saveTypicalCycleLength(profile.cycleLength ?: "")
                            session.savePeriodLength(profile.periodLength ?: "")
                            session.saveMostRecentPeriod(profile.mostRecentPeriod ?: "")
                            session.saveDietaryProfile(
                                dietaryPreference = profile.dietaryPreference,
                                foodAllergies = profile.foodAllergies,
                                foodRestrictions = profile.foodRestrictions,
                                preferredMealStyle = profile.preferredMealStyle,
                                eatingStyle = profile.eatingStyle,
                                dislikedFoods = profile.dislikedFoods,
                                prepTime = profile.prepTime
                            )
                            session.savePreviousPcosDiagnosis(userId, normalizedDiagnosis)
                            session.updateUserProfile(
                                fullName = profile.fullName,
                                email = profile.email,
                                profileImage = profile.profileImage
                            )
                        } catch (_: Exception) {}
                    }
                }.onFailure { error ->
                    // Do not block UI if fetch fails due to connectivity; keep cached session data
                }
            }
        }
    }

    fun onImageSelected(file: File) {
        _selectedImageFile.value = file
        if (_errorMessage.value != null) _errorMessage.value = null
    }

    fun onAgeChange(value: String) {
        _age.value = value
        if (_errorMessage.value != null) _errorMessage.value = null
    }

    fun onCycleLengthChange(value: String) {
        _cycleLength.value = value
        if (_errorMessage.value != null) _errorMessage.value = null
    }

    fun onPeriodLengthChange(value: String) {
        _periodLength.value = value
        if (_errorMessage.value != null) _errorMessage.value = null
    }

    fun onMostRecentPeriodChange(value: String) {
        _mostRecentPeriod.value = value
        if (_errorMessage.value != null) _errorMessage.value = null
    }

    fun onDietaryPreferenceChange(value: String) {
        _dietaryPreference.value = value
        if (_errorMessage.value != null) _errorMessage.value = null
    }

    fun onFoodAllergiesChange(value: String) {
        _foodAllergies.value = value
        if (_errorMessage.value != null) _errorMessage.value = null
    }

    fun onFoodRestrictionsChange(value: String) {
        _foodRestrictions.value = value
        if (_errorMessage.value != null) _errorMessage.value = null
    }

    fun onPreferredMealStyleChange(value: String) {
        _preferredMealStyle.value = value
        if (_errorMessage.value != null) _errorMessage.value = null
    }

    fun onPreviousPcosDiagnosisChange(value: String?) {
        // Tapping the currently selected option deselects it, allowing the patient to skip/clear
        val normalized = normalizePcosDiagnosis(value)
        _previousPcosDiagnosis.value = if (_previousPcosDiagnosis.value == normalized) null else normalized
        if (_errorMessage.value != null) _errorMessage.value = null
    }

    fun onSaveAndContinueClicked(context: Context? = null) {
        // Prevent repeated submissions while request is ongoing
        if (_isLoading.value) return

        // Validate required cycle fields
        if (_age.value.isBlank() || _cycleLength.value.isBlank() || _periodLength.value.isBlank()) {
            val msg = "Please enter your age and typical cycle details"
            _errorMessage.value = msg
            viewModelScope.launch { _uiEvent.emit(HealthProfileUiEvent.ShowMessage(msg)) }
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            _successMessage.value = null

            val imageFile = _selectedImageFile.value
            val session = SessionManager.getInstance(context)
            val userId = try {
                session.getUserId()
            } catch (_: Exception) {
                -1
            }

            // Normalize PCOS diagnosis string to match backend accepted variants
            val normalizedDiagnosis = normalizePcosDiagnosis(_previousPcosDiagnosis.value)
            val pcosDiagnosisToSend = normalizedDiagnosis ?: ""

            // Always persist confirmed values to local session first (ensures offline reliability)
            try {
                session.saveUserAge(_age.value.trim())
                session.saveTypicalCycleLength(_cycleLength.value.trim())
                session.savePeriodLength(_periodLength.value.trim())
                session.saveMostRecentPeriod(_mostRecentPeriod.value.trim())
                session.savePreviousPcosDiagnosis(userId, normalizedDiagnosis)
                session.saveDietaryProfile(
                    dietaryPreference = _dietaryPreference.value.trim(),
                    foodAllergies = _foodAllergies.value.trim(),
                    foodRestrictions = _foodRestrictions.value.trim(),
                    preferredMealStyle = _preferredMealStyle.value.trim()
                )
            } catch (_: Exception) {}

            if (userId <= 0) {
                _isLoading.value = false
                _successMessage.value = "Health profile saved locally."
                _uiEvent.emit(HealthProfileUiEvent.ShowMessage("Health profile saved locally."))
                _uiEvent.emit(HealthProfileUiEvent.NavigateToNextStep)
                return@launch
            }

            val updateReq = UpdateProfileDetailsRequest(
                userId = userId,
                age = _age.value.trim(),
                cycleLength = _cycleLength.value.trim(),
                periodLength = _periodLength.value.trim(),
                mostRecentPeriod = _mostRecentPeriod.value.trim(),
                dietaryPreference = _dietaryPreference.value.trim(),
                foodAllergies = _foodAllergies.value.trim(),
                foodRestrictions = _foodRestrictions.value.trim(),
                preferredMealStyle = _preferredMealStyle.value.trim(),
                previousPcosDiagnosis = pcosDiagnosisToSend
            )

            val updateResult = profileRepository.updateProfileDetails(updateReq)
            if (updateResult.isFailure) {
                _isLoading.value = false
                _successMessage.value = "Health profile saved locally."
                _uiEvent.emit(HealthProfileUiEvent.ShowMessage("Health profile saved locally."))
                _uiEvent.emit(HealthProfileUiEvent.NavigateToNextStep)
                return@launch
            }

            // If an image was selected, upload via multipart
            if (imageFile != null) {
                val uploadResult = profileRepository.saveOrUpdateProfileImage(userId, imageFile)
                _isLoading.value = false

                uploadResult.onSuccess { response ->
                    _successMessage.value = response.message
                    _profileImageUrl.value = response.profileImage
                    try {
                        session.saveProfileImage(response.profileImage)
                    } catch (_: Exception) {}
                    loadUserProfile(context)
                    _uiEvent.emit(HealthProfileUiEvent.NavigateToNextStep)
                }.onFailure { error ->
                    val errorMsg = error.message ?: "Profile saved, but failed to upload photo."
                    _errorMessage.value = errorMsg
                    _uiEvent.emit(HealthProfileUiEvent.ShowMessage(errorMsg))
                }
            } else {
                _isLoading.value = false
                loadUserProfile(context)
                _uiEvent.emit(HealthProfileUiEvent.NavigateToNextStep)
            }
        }
    }

    fun onBackClicked() {
        viewModelScope.launch {
            _uiEvent.emit(HealthProfileUiEvent.NavigateBack)
        }
    }
}
