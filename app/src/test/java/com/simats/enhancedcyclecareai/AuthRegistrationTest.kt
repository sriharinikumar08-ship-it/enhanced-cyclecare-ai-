package com.simats.enhancedcyclecareai

import com.google.gson.Gson
import com.simats.enhancedcyclecareai.data.api.ApiConfig
import com.simats.enhancedcyclecareai.data.model.ChangePasswordRequest
import com.simats.enhancedcyclecareai.data.model.ChangePasswordResponse
import com.simats.enhancedcyclecareai.data.model.ForgotPasswordRequest
import com.simats.enhancedcyclecareai.data.model.ForgotPasswordResponse
import com.simats.enhancedcyclecareai.data.model.LoginRequest
import com.simats.enhancedcyclecareai.data.model.LoginResponse
import com.simats.enhancedcyclecareai.data.model.ResetPasswordRequest
import com.simats.enhancedcyclecareai.data.model.ResetPasswordResponse
import com.simats.enhancedcyclecareai.data.model.SignupRequest
import com.simats.enhancedcyclecareai.data.model.SignupResponse
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthRegistrationTest {

    private val gson = Gson()

    @Test
    fun apiConfig_usesHttpsTunnelAndNotAdbReverse() {
        // Must use secure HTTPS tunnel, not adb reverse (127.0.0.1:8080) or emulator (10.0.2.2)
        assertFalse(ApiConfig.BASE_URL.contains("127.0.0.1"))
        assertFalse(ApiConfig.BASE_URL.contains("10.0.2.2"))
        assertFalse(ApiConfig.BASE_URL.contains(":8080"))
        assertTrue(ApiConfig.BASE_URL.startsWith("https://"))
        assertTrue(ApiConfig.BASE_URL.contains("devtunnels.ms"))
        assertTrue(ApiConfig.BASE_URL.endsWith("/"))
    }

    @Test
    fun signupRequest_matchesBackendPhpJsonKeys() {
        val request = SignupRequest(
            fullName = "Ananya Sharma",
            email = "ananya.sharma@example.com",
            password = "Password123",
            confirmPassword = "Password123"
        )

        val json = gson.toJson(request)
        // Verify JSON keys expected by auth/signup.php
        assertTrue(json.contains("\"full_name\":\"Ananya Sharma\""))
        assertTrue(json.contains("\"email\":\"ananya.sharma@example.com\""))
        assertTrue(json.contains("\"password\":\"Password123\""))
        assertTrue(json.contains("\"confirm_password\":\"Password123\""))
    }

    @Test
    fun signupResponse_deserializesFromBackendPhp() {
        val backendJson = """{"success":true,"message":"Registration successful"}"""
        val response = gson.fromJson(backendJson, SignupResponse::class.java)

        assertTrue(response.success)
        assertEquals("Registration successful", response.message)
    }

    @Test
    fun signupResponse_deserializesConflictErrorFromBackendPhp() {
        val conflictJson = """{"success":false,"message":"Email already registered"}"""
        val response = gson.fromJson(conflictJson, SignupResponse::class.java)

        assertEquals(false, response.success)
        assertEquals("Email already registered", response.message)
    }

    @Test
    fun loginRequest_matchesBackendPhpJsonKeys() {
        val request = LoginRequest(
            email = "shalini456@gmail.com",
            password = "Password123"
        )

        val json = gson.toJson(request)
        assertTrue(json.contains("\"email\":\"shalini456@gmail.com\""))
        assertTrue(json.contains("\"password\":\"Password123\""))
    }

    @Test
    fun loginResponse_deserializesFromBackendPhp() {
        val backendJson = """{"success":true,"message":"Login successful","user":{"id":4,"full_name":"shalini","email":"shalini456@gmail.com"}}"""
        val response = gson.fromJson(backendJson, LoginResponse::class.java)

        assertTrue(response.success)
        assertEquals("Login successful", response.message)
        assertNotNull(response.user)
        assertEquals(4, response.user?.id)
        assertEquals("shalini", response.user?.fullName)
        assertEquals("shalini456@gmail.com", response.user?.email)
    }

    @Test
    fun forgotPassword_matchesBackendPhpJsonKeys() {
        val request = ForgotPasswordRequest(email = "shalini456@gmail.com")
        val json = gson.toJson(request)
        assertTrue(json.contains("\"email\":\"shalini456@gmail.com\""))

        val responseJson = """{"success":true,"message":"Reset code sent"}"""
        val response = gson.fromJson(responseJson, ForgotPasswordResponse::class.java)
        assertTrue(response.success)
    }

    @Test
    fun resetPassword_matchesBackendPhpJsonKeys() {
        val request = ResetPasswordRequest(
            email = "shalini456@gmail.com",
            newPassword = "NewPassword123",
            confirmPassword = "NewPassword123"
        )
        val json = gson.toJson(request)
        assertTrue(json.contains("\"email\":\"shalini456@gmail.com\""))
        assertFalse(json.contains("\"current_password\""))
        assertTrue(json.contains("\"new_password\":\"NewPassword123\""))
        assertTrue(json.contains("\"confirm_password\":\"NewPassword123\""))
    }

    @Test
    fun changePassword_matchesBackendPhpJsonKeys() {
        val request = ChangePasswordRequest(
            email = "shalini456@gmail.com",
            currentPassword = "OldPassword123",
            newPassword = "NewPassword123",
            confirmPassword = "NewPassword123"
        )
        val json = gson.toJson(request)
        assertTrue(json.contains("\"email\":\"shalini456@gmail.com\""))
        assertTrue(json.contains("\"current_password\":\"OldPassword123\""))
        assertTrue(json.contains("\"new_password\":\"NewPassword123\""))
        assertTrue(json.contains("\"confirm_password\":\"NewPassword123\""))
    }

    @Test
    fun cleanJsonResponseBodyConverter_handlesTrailingBackticksAndWhitespace() {
        val adapter = gson.getAdapter(LoginResponse::class.java)
        val converter = com.simats.enhancedcyclecareai.data.api.CleanJsonResponseBodyConverter(adapter)

        val dirtyBackendOutput = "   \r\n\r\n   {\"success\":true,\"message\":\"Login successful\",\"user\":{\"id\":8,\"full_name\":\"menaka\",\"email\":\"menakasham@gmail.com\"}}```\n"
        val responseBody = dirtyBackendOutput.toResponseBody("application/json".toMediaTypeOrNull())

        val response = converter.convert(responseBody)
        assertTrue(response.success)
        assertEquals("Login successful", response.message)
        assertEquals(8, response.user?.id)
        assertEquals("menaka", response.user?.fullName)
        assertEquals("menakasham@gmail.com", response.user?.email)
    }

    @Test
    fun cleanJsonResponseBodyConverter_handlesSignupLeadingWhitespace() {
        val adapter = gson.getAdapter(SignupResponse::class.java)
        val converter = com.simats.enhancedcyclecareai.data.api.CleanJsonResponseBodyConverter(adapter)

        val dirtySignupOutput = " ".repeat(5000) + "{\"success\":true,\"message\":\"Registration successful\"}"
        val responseBody = dirtySignupOutput.toResponseBody("application/json".toMediaTypeOrNull())

        val response = converter.convert(responseBody)
        assertTrue(response.success)
        assertEquals("Registration successful", response.message)
    }
}
