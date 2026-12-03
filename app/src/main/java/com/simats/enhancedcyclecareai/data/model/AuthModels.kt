package com.simats.enhancedcyclecareai.data.model

import com.google.gson.annotations.SerializedName

// ─────────────────────────────────────────────────────────────
// Login  (POST auth/login.php)
// ─────────────────────────────────────────────────────────────

data class LoginRequest(
    @SerializedName("email")    val email: String,
    @SerializedName("password") val password: String
)

data class LoginUser(
    @SerializedName("id")        val id: Int,
    @SerializedName("full_name") val fullName: String,
    @SerializedName("email")     val email: String
)

data class LoginResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String,
    @SerializedName("user")    val user: LoginUser?
)

// ─────────────────────────────────────────────────────────────
// Signup  (POST auth/signup.php)
// ─────────────────────────────────────────────────────────────

data class SignupRequest(
    @SerializedName("full_name")         val fullName: String,
    @SerializedName("email")             val email: String,
    @SerializedName("password")          val password: String,
    @SerializedName("confirm_password")  val confirmPassword: String
)

data class SignupResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String
)

// ─────────────────────────────────────────────────────────────
// Forgot Password  (POST auth/forgot_password.php)
// ─────────────────────────────────────────────────────────────

data class ForgotPasswordRequest(
    @SerializedName("email") val email: String
)

data class ForgotPasswordResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String
)

// ─────────────────────────────────────────────────────────────
// Reset Password  (POST auth/reset_password.php)
// ─────────────────────────────────────────────────────────────

data class ResetPasswordRequest(
    @SerializedName("email")            val email: String,
    @SerializedName("new_password")     val newPassword: String,
    @SerializedName("confirm_password") val confirmPassword: String
)

data class ResetPasswordResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String
)

// ─────────────────────────────────────────────────────────────
// Change Password  (POST auth/change_password.php)
// ─────────────────────────────────────────────────────────────

data class ChangePasswordRequest(
    @SerializedName("email")            val email: String,
    @SerializedName("current_password") val currentPassword: String,
    @SerializedName("new_password")     val newPassword: String,
    @SerializedName("confirm_password") val confirmPassword: String
)

data class ChangePasswordResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String
)

