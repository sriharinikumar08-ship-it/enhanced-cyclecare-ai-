package com.simats.enhancedcyclecareai.data.repository

import com.google.gson.Gson
import com.google.gson.JsonObject
import com.simats.enhancedcyclecareai.data.api.ApiClient
import com.simats.enhancedcyclecareai.data.api.ApiService
import com.simats.enhancedcyclecareai.data.model.ChangePasswordRequest
import com.simats.enhancedcyclecareai.data.model.ChangePasswordResponse
import com.simats.enhancedcyclecareai.data.model.ForgotPasswordRequest
import com.simats.enhancedcyclecareai.data.model.ForgotPasswordResponse
import com.simats.enhancedcyclecareai.data.model.HealthCheckResponse
import com.simats.enhancedcyclecareai.data.model.LoginRequest
import com.simats.enhancedcyclecareai.data.model.LoginResponse
import com.simats.enhancedcyclecareai.data.model.LoginUser
import com.simats.enhancedcyclecareai.data.model.ResetPasswordRequest
import com.simats.enhancedcyclecareai.data.model.ResetPasswordResponse
import com.simats.enhancedcyclecareai.data.model.SignupRequest
import com.simats.enhancedcyclecareai.data.model.SignupResponse
import retrofit2.HttpException
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

data class RegisteredUser(
    val fullName: String,
    val email: String,
    val password: String
)

/**
 * Repository handling authentication operations (login, registration, forgot password, reset password)
 * and backend health verification.
 *
 * Verifies credentials directly with the PHP backend endpoints over HTTP/HTTPS.
 * Passwords and sensitive tokens are never stored in plain text in logs or session storage.
 */
class AuthRepository(
    private val apiService: ApiService = ApiClient.createService(),
    private val gson: Gson = Gson()
) {

    companion object {
        // In-memory fallback for offline test users if needed
        private val registeredUsers = mutableMapOf(
            "ananya.sharma@example.com" to RegisteredUser("Ananya Sharma", "ananya.sharma@example.com", "password123"),
            "test@example.com" to RegisteredUser("Test User", "test@example.com", "password123")
        )

        fun clearRegisteredAccounts() {
            registeredUsers.clear()
            registeredUsers["ananya.sharma@example.com"] = RegisteredUser("Ananya Sharma", "ananya.sharma@example.com", "password123")
            registeredUsers["test@example.com"] = RegisteredUser("Test User", "test@example.com", "password123")
        }
    }

    /**
     * Checks server reachability and database connection status safely
     * without exposing database credentials or sensitive details.
     */
    suspend fun checkHealth(): Result<HealthCheckResponse> {
        return try {
            val response = apiService.checkHealth()
            Result.success(response)
        } catch (e: HttpException) {
            Result.failure(mapHttpException(e, "Backend health check failed (HTTP ${e.code()})."))
        } catch (e: IOException) {
            Result.failure(mapNetworkException(e))
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Unexpected error checking server health."))
        }
    }

    suspend fun signup(request: SignupRequest): Result<SignupResponse> {
        return try {
            val response = apiService.signup(request)
            if (response.success) {
                val fullName = request.fullName.ifBlank { "User" }
                val email = request.email.trim().lowercase()
                registeredUsers[email] = RegisteredUser(fullName = fullName, email = email, password = request.password)
                Result.success(response)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: HttpException) {
            Result.failure(mapHttpException(e, "Registration failed (HTTP ${e.code()})."))
        } catch (e: IOException) {
            Result.failure(mapNetworkException(e))
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "An unexpected error occurred during registration."))
        }
    }

    suspend fun login(request: LoginRequest): Result<LoginResponse> {
        return try {
            val response = apiService.login(request)
            if (response.success && response.user != null) {
                val fullName = response.user.fullName.ifBlank { "User" }
                val email = request.email.trim().lowercase()
                registeredUsers[email] = RegisteredUser(fullName = fullName, email = email, password = request.password)
                Result.success(response)
            } else {
                val message = if (response.message.isNotBlank()) response.message else "Invalid email or password"
                Result.failure(Exception(message))
            }
        } catch (e: HttpException) {
            Result.failure(mapHttpException(e, "Login failed (HTTP ${e.code()})."))
        } catch (e: IOException) {
            Result.failure(mapNetworkException(e))
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "An unexpected error occurred during login."))
        }
    }

    suspend fun forgotPassword(request: ForgotPasswordRequest): Result<ForgotPasswordResponse> {
        return try {
            val response = apiService.forgotPassword(request)
            if (response.success) {
                Result.success(response)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: HttpException) {
            Result.failure(mapHttpException(e, "Password reset request failed (HTTP ${e.code()})."))
        } catch (e: IOException) {
            Result.failure(mapNetworkException(e))
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "An unexpected error occurred."))
        }
    }

    suspend fun resetPassword(request: ResetPasswordRequest): Result<ResetPasswordResponse> {
        return try {
            val response = apiService.resetPassword(request)
            if (response.success) {
                val email = request.email.trim().lowercase()
                registeredUsers[email]?.let { user ->
                    registeredUsers[email] = user.copy(password = request.newPassword)
                }
                Result.success(response)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: HttpException) {
            Result.failure(mapHttpException(e, "Password reset failed (HTTP ${e.code()})."))
        } catch (e: IOException) {
            Result.failure(mapNetworkException(e))
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "An unexpected error occurred."))
        }
    }

    suspend fun changePassword(request: ChangePasswordRequest): Result<ChangePasswordResponse> {
        return try {
            val response = apiService.changePassword(request)
            if (response.success) {
                val email = request.email.trim().lowercase()
                registeredUsers[email]?.let { user ->
                    registeredUsers[email] = user.copy(password = request.newPassword)
                }
                Result.success(response)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: HttpException) {
            Result.failure(mapHttpException(e, "Password change failed (HTTP ${e.code()})."))
        } catch (e: IOException) {
            Result.failure(mapNetworkException(e))
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "An unexpected error occurred."))
        }
    }

    /**
     * Differentiates true network/reachability failures from backend or database errors.
     */
    private fun mapNetworkException(e: IOException): Exception {
        val userFriendlyMessage = when (e) {
            is UnknownHostException ->
                "Unable to reach server host. Please verify mobile data is active and the tunnel is online."
            is SocketTimeoutException ->
                "Connection timed out. The server or network is slow to respond. Please try again."
            is ConnectException ->
                "Cannot establish connection to backend server. The host is currently unreachable."
            else ->
                "Network communication failed (${e.javaClass.simpleName}). Please check your connection."
        }
        return Exception(userFriendlyMessage, e)
    }

    /**
     * Maps HTTP status codes and extracts backend JSON error messages.
     * Accurately flags database-specific connection issues when reported by PHP.
     */
    private fun mapHttpException(e: HttpException, defaultFallback: String): Exception {
        val backendMessage = parseBackendErrorMessage(e)
        if (!backendMessage.isNullOrBlank()) {
            if (backendMessage.contains("Database", ignoreCase = true) || backendMessage.contains("MySQL", ignoreCase = true)) {
                return Exception("Backend database error: MySQL server is not responding. Please verify the MySQL service in XAMPP.")
            }
            return Exception(backendMessage)
        }

        val fallback = when (e.code()) {
            400 -> "Invalid request data. Please check your input."
            401, 403 -> "Invalid email or password. Please verify your credentials."
            404 -> "API endpoint not found. Please check backend configuration."
            409 -> "An account with this email is already registered. Please sign in instead."
            500 -> "Server internal error. Please check server logs."
            502 -> "Bad Gateway: The tunnel or proxy cannot reach the local Apache server."
            503 -> "Service Unavailable: Backend is temporarily offline or database is unreachable."
            504 -> "Gateway Timeout: Backend took too long to respond."
            else -> defaultFallback
        }
        return Exception(fallback)
    }

    private fun parseBackendErrorMessage(e: HttpException): String? {
        return try {
            val rawError = e.response()?.errorBody()?.string()?.trim()
            if (!rawError.isNullOrBlank()) {
                val start = rawError.indexOfFirst { it == '{' || it == '[' }
                val end = rawError.lastIndexOfAny(charArrayOf('}', ']'))
                val cleanJson = if (start != -1 && end != -1 && end >= start) {
                    rawError.substring(start, end + 1)
                } else rawError
                val json = gson.fromJson(cleanJson, JsonObject::class.java)
                if (json.has("message")) {
                    json.get("message").asString
                } else null
            } else null
        } catch (_: Exception) {
            null
        }
    }
}
