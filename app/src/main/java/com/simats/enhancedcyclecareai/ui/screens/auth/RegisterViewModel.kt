package com.simats.enhancedcyclecareai.ui.screens.auth

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.enhancedcyclecareai.data.model.SignupRequest
import com.simats.enhancedcyclecareai.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface RegisterUiEvent {
    data object NavigateToHome : RegisterUiEvent
    data object NavigateToLogin : RegisterUiEvent
    data object NavigateBack : RegisterUiEvent
    data class ShowError(val message: String) : RegisterUiEvent
}

class RegisterViewModel(
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _fullName = MutableStateFlow("")
    val fullName: StateFlow<String> = _fullName.asStateFlow()

    private val _emailOrPhone = MutableStateFlow("")
    val emailOrPhone: StateFlow<String> = _emailOrPhone.asStateFlow()

    private val _password = MutableStateFlow("")
    val password: StateFlow<String> = _password.asStateFlow()

    private val _confirmPassword = MutableStateFlow("")
    val confirmPassword: StateFlow<String> = _confirmPassword.asStateFlow()

    private val _isTermsAccepted = MutableStateFlow(false)
    val isTermsAccepted: StateFlow<Boolean> = _isTermsAccepted.asStateFlow()

    private val _isPasswordVisible = MutableStateFlow(false)
    val isPasswordVisible: StateFlow<Boolean> = _isPasswordVisible.asStateFlow()

    private val _isConfirmPasswordVisible = MutableStateFlow(false)
    val isConfirmPasswordVisible: StateFlow<Boolean> = _isConfirmPasswordVisible.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage.asStateFlow()

    private val _uiEvent = MutableSharedFlow<RegisterUiEvent>()
    val uiEvent: SharedFlow<RegisterUiEvent> = _uiEvent.asSharedFlow()

    fun onFullNameChange(value: String) {
        _fullName.value = value
        if (_errorMessage.value != null) _errorMessage.value = null
    }

    fun onEmailOrPhoneChange(value: String) {
        _emailOrPhone.value = value
        if (_errorMessage.value != null) _errorMessage.value = null
    }

    fun onPasswordChange(value: String) {
        _password.value = value
        if (_errorMessage.value != null) _errorMessage.value = null
    }

    fun onConfirmPasswordChange(value: String) {
        _confirmPassword.value = value
        if (_errorMessage.value != null) _errorMessage.value = null
    }

    fun onTermsAcceptedChange(value: Boolean) {
        _isTermsAccepted.value = value
        if (_errorMessage.value != null) _errorMessage.value = null
    }

    fun togglePasswordVisibility() {
        _isPasswordVisible.value = !_isPasswordVisible.value
    }

    fun toggleConfirmPasswordVisibility() {
        _isConfirmPasswordVisible.value = !_isConfirmPasswordVisible.value
    }

    fun onRegisterClicked() {
        // Prevent repeated submissions while request is ongoing
        if (_isLoading.value) return

        val name = _fullName.value.trim()
        val email = _emailOrPhone.value.trim()
        val pwd = _password.value
        val confirmPwd = _confirmPassword.value

        if (!_isTermsAccepted.value) {
            val msg = "Please agree to the Terms and Privacy Notice"
            _errorMessage.value = msg
            viewModelScope.launch { _uiEvent.emit(RegisterUiEvent.ShowError(msg)) }
            return
        }

        if (name.isBlank()) {
            val msg = "Please enter your full name"
            _errorMessage.value = msg
            viewModelScope.launch { _uiEvent.emit(RegisterUiEvent.ShowError(msg)) }
            return
        }

        if (email.isBlank() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            val msg = "Please enter a valid email address"
            _errorMessage.value = msg
            viewModelScope.launch { _uiEvent.emit(RegisterUiEvent.ShowError(msg)) }
            return
        }

        if (pwd.isBlank()) {
            val msg = "Please enter a password"
            _errorMessage.value = msg
            viewModelScope.launch { _uiEvent.emit(RegisterUiEvent.ShowError(msg)) }
            return
        }

        if (pwd.length < 8) {
            val msg = "Password must be at least 8 characters long"
            _errorMessage.value = msg
            viewModelScope.launch { _uiEvent.emit(RegisterUiEvent.ShowError(msg)) }
            return
        }

        if (pwd != confirmPwd) {
            val msg = "Passwords do not match"
            _errorMessage.value = msg
            viewModelScope.launch { _uiEvent.emit(RegisterUiEvent.ShowError(msg)) }
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            _successMessage.value = null

            val result = authRepository.signup(
                SignupRequest(
                    fullName = name,
                    email = email,
                    password = pwd,
                    confirmPassword = confirmPwd
                )
            )

            _isLoading.value = false

            result.onSuccess { response ->
                _successMessage.value = response.message
                // PHP signup does not return user authentication data, navigate user to login
                _uiEvent.emit(RegisterUiEvent.NavigateToLogin)
            }.onFailure { exception ->
                val errorMsg = exception.message ?: "Registration failed. Please try again."
                _errorMessage.value = errorMsg
                _uiEvent.emit(RegisterUiEvent.ShowError(errorMsg))
            }
        }
    }

    fun onLoginClicked() {
        viewModelScope.launch {
            _uiEvent.emit(RegisterUiEvent.NavigateToLogin)
        }
    }

    fun onBackClicked() {
        viewModelScope.launch {
            _uiEvent.emit(RegisterUiEvent.NavigateBack)
        }
    }
}
