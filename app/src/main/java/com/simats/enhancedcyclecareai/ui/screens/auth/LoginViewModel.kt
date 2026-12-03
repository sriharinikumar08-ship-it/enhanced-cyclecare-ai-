package com.simats.enhancedcyclecareai.ui.screens.auth

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.enhancedcyclecareai.data.model.LoginRequest
import com.simats.enhancedcyclecareai.data.model.ResetPasswordRequest
import com.simats.enhancedcyclecareai.data.repository.AuthRepository
import com.simats.enhancedcyclecareai.data.repository.ProfileRepository
import com.simats.enhancedcyclecareai.data.session.SessionManager
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface LoginUiEvent {
    data object NavigateToHome : LoginUiEvent
    data object NavigateToHealthProfile : LoginUiEvent
    data object NavigateToRegister : LoginUiEvent
    data object NavigateBack : LoginUiEvent
    data class ShowError(val message: String) : LoginUiEvent
    data class ShowToast(val message: String) : LoginUiEvent
}

class LoginViewModel(
    private val authRepository: AuthRepository = AuthRepository(),
    private val profileRepository: ProfileRepository = ProfileRepository()
) : ViewModel() {

    private val _emailOrMobile = MutableStateFlow("")
    val emailOrMobile: StateFlow<String> = _emailOrMobile.asStateFlow()

    private val _password = MutableStateFlow("")
    val password: StateFlow<String> = _password.asStateFlow()

    private val _isPasswordVisible = MutableStateFlow(false)
    val isPasswordVisible: StateFlow<Boolean> = _isPasswordVisible.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _isResetPasswordDialogVisible = MutableStateFlow(false)
    val isResetPasswordDialogVisible: StateFlow<Boolean> = _isResetPasswordDialogVisible.asStateFlow()

    private val _isResettingPassword = MutableStateFlow(false)
    val isResettingPassword: StateFlow<Boolean> = _isResettingPassword.asStateFlow()

    private val _resetPasswordError = MutableStateFlow<String?>(null)
    val resetPasswordError: StateFlow<String?> = _resetPasswordError.asStateFlow()

    private val _uiEvent = MutableSharedFlow<LoginUiEvent>()
    val uiEvent: SharedFlow<LoginUiEvent> = _uiEvent.asSharedFlow()

    fun onEmailOrMobileChange(value: String) {
        _emailOrMobile.value = value
        if (_errorMessage.value != null) _errorMessage.value = null
    }

    fun onPasswordChange(value: String) {
        _password.value = value
        if (_errorMessage.value != null) _errorMessage.value = null
    }

    fun togglePasswordVisibility() {
        _isPasswordVisible.value = !_isPasswordVisible.value
    }

    fun onLoginClicked(context: Context? = null) {
        // Prevent repeated submissions while request is ongoing
        if (_isLoading.value) return

        val email = _emailOrMobile.value.trim()
        val pwd = _password.value

        if (email.isBlank()) {
            val msg = "Please enter your email"
            _errorMessage.value = msg
            viewModelScope.launch { _uiEvent.emit(LoginUiEvent.ShowError(msg)) }
            return
        }

        if (pwd.isBlank()) {
            val msg = "Please enter your password"
            _errorMessage.value = msg
            viewModelScope.launch { _uiEvent.emit(LoginUiEvent.ShowError(msg)) }
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            val result = authRepository.login(LoginRequest(email = email, password = pwd))
            _isLoading.value = false

            result.onSuccess { response ->
                val user = response.user
                if (user != null) {
                    val session = try {
                        SessionManager.getInstance(context)
                    } catch (_: Exception) {
                        null
                    }
                    session?.saveUserSession(
                        id = user.id,
                        fullName = user.fullName,
                        email = user.email
                    )

                    // Always sync the logged-in user's backend profile (including previous PCOS diagnosis & preferences)
                    val isLocallyCompleted = session?.isOnboardingCompleted(user.id) == true
                    val profileResult = profileRepository.fetchProfile(user.id)
                    var hasProfileData = false
                    profileResult.onSuccess { profileResp ->
                        val p = profileResp.profile
                        if (p != null) {
                            hasProfileData = !p.mostRecentPeriod.isNullOrBlank()
                            if (hasProfileData) {
                                session?.setOnboardingCompleted(user.id, true)
                            }
                            session?.saveUserAge(p.age ?: "")
                            session?.saveTypicalCycleLength(p.cycleLength ?: "")
                            session?.savePeriodLength(p.periodLength ?: "")
                            session?.saveMostRecentPeriod(p.mostRecentPeriod ?: "")
                            session?.saveDietaryProfile(
                                dietaryPreference = p.dietaryPreference,
                                foodAllergies = p.foodAllergies,
                                foodRestrictions = p.foodRestrictions,
                                preferredMealStyle = p.preferredMealStyle,
                                eatingStyle = p.eatingStyle,
                                dislikedFoods = p.dislikedFoods,
                                prepTime = p.prepTime
                            )
                            val normalizedDiag = p.previousPcosDiagnosis?.trim()?.ifBlank { null }
                            session?.savePreviousPcosDiagnosis(user.id, normalizedDiag)
                            session?.updateUserProfile(
                                fullName = p.fullName,
                                email = p.email,
                                profileImage = p.profileImage
                            )
                        }
                    }

                    if (isLocallyCompleted || hasProfileData) {
                        _uiEvent.emit(LoginUiEvent.NavigateToHome)
                    } else {
                        _uiEvent.emit(LoginUiEvent.NavigateToHealthProfile)
                    }
                } else {
                    _uiEvent.emit(LoginUiEvent.NavigateToHome)
                }
            }.onFailure { exception ->
                val errorMsg = exception.message ?: "Login failed. Please try again."
                _errorMessage.value = errorMsg
                _uiEvent.emit(LoginUiEvent.ShowError(errorMsg))
            }
        }
    }

    fun onForgotPasswordClicked() {
        _resetPasswordError.value = null
        _isResetPasswordDialogVisible.value = true
    }

    fun onDismissResetPasswordDialog() {
        if (!_isResettingPassword.value) {
            _isResetPasswordDialogVisible.value = false
            _resetPasswordError.value = null
        }
    }

    fun onResetPassword(
        email: String,
        newPassword: String,
        confirmPassword: String
    ) {
        if (_isResettingPassword.value) return

        viewModelScope.launch {
            _isResettingPassword.value = true
            _resetPasswordError.value = null

            val result = authRepository.resetPassword(
                ResetPasswordRequest(
                    email = email,
                    newPassword = newPassword,
                    confirmPassword = confirmPassword
                )
            )

            _isResettingPassword.value = false

            result.onSuccess { response ->
                _isResetPasswordDialogVisible.value = false
                _resetPasswordError.value = null
                _emailOrMobile.value = email
                _password.value = ""
                val successMsg = if (response.message.isNotBlank()) response.message else "Password Updated Successfully"
                _uiEvent.emit(LoginUiEvent.ShowToast(successMsg))
            }.onFailure { exception ->
                _resetPasswordError.value = exception.message ?: "Failed to reset password. Please try again."
            }
        }
    }

    fun onCreateAccountClicked() {
        viewModelScope.launch {
            _uiEvent.emit(LoginUiEvent.NavigateToRegister)
        }
    }

    fun onBackClicked() {
        viewModelScope.launch {
            _uiEvent.emit(LoginUiEvent.NavigateBack)
        }
    }
}
