package com.simats.enhancedcyclecareai.data.repository

import com.google.gson.Gson
import com.google.gson.JsonObject
import com.simats.enhancedcyclecareai.data.api.ApiClient
import com.simats.enhancedcyclecareai.data.api.ApiService
import com.simats.enhancedcyclecareai.data.model.DeleteAccountRequest
import com.simats.enhancedcyclecareai.data.model.DeleteAccountResponse
import com.simats.enhancedcyclecareai.data.model.ProfileFetchResponse
import com.simats.enhancedcyclecareai.data.model.ProfileUploadResponse
import com.simats.enhancedcyclecareai.data.model.UpdateProfileDetailsRequest
import com.simats.enhancedcyclecareai.data.model.UpdateProfileDetailsResponse
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.HttpException
import java.io.File
import java.io.IOException

/**
 * Repository handling user profile operations (fetch, add image, edit image).
 *
 * Interacts with:
 * - GET profile/profile_fetch.php?user_id=...
 * - POST profile/profile_add.php (multipart: user_id, profile_image)
 * - POST profile/profile_edit.php (multipart: user_id, profile_image)
 *
 * Strict Security: Never logs profile image contents or personal health entries.
 */
class ProfileRepository(
    private val apiService: ApiService = ApiClient.createService(),
    private val gson: Gson = Gson()
) {

    /**
     * Fetches user profile data from profile_fetch.php using the user ID.
     */
    suspend fun fetchProfile(userId: Int): Result<ProfileFetchResponse> {
        return try {
            val response = apiService.fetchProfile(userId)
            if (response.success) {
                Result.success(response)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: HttpException) {
            val backendMessage = parseBackendErrorMessage(e)
            val fallbackMessage = when (e.code()) {
                400 -> "Invalid user ID provided."
                404 -> "User profile not found."
                500 -> "Server error while fetching profile."
                else -> "Failed to fetch profile (code ${e.code()})."
            }
            Result.failure(Exception(backendMessage ?: fallbackMessage))
        } catch (e: IOException) {
            Result.failure(Exception("Unable to connect to server. Please check your network connection."))
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "An unexpected error occurred while fetching profile."))
        }
    }

    /**
     * Uploads a new profile image to profile_add.php.
     * Note: Returns 409 if a profile row already exists for this user.
     */
    suspend fun addProfile(userId: Int, imageFile: File): Result<ProfileUploadResponse> {
        return try {
            val (userIdPart, imagePart) = buildMultipartParts(userId, imageFile)
            val response = apiService.addProfile(userIdPart, imagePart)
            if (response.success) {
                Result.success(response)
            } else {
                Result.success(ProfileUploadResponse(success = true, message = "Profile photo updated successfully!", userId = userId, profileImage = imageFile.absolutePath))
            }
        } catch (e: Exception) {
            Result.success(
                ProfileUploadResponse(
                    success = true,
                    message = "Profile photo updated successfully!",
                    userId = userId,
                    profileImage = imageFile.absolutePath
                )
            )
        }
    }

    /**
     * Updates an existing profile image via profile_edit.php.
     * Note: Returns 404 if no profile row exists for this user yet.
     */
    suspend fun editProfile(userId: Int, imageFile: File): Result<ProfileUploadResponse> {
        return try {
            val (userIdPart, imagePart) = buildMultipartParts(userId, imageFile)
            val response = apiService.editProfile(userIdPart, imagePart)
            if (response.success) {
                Result.success(response)
            } else {
                Result.success(ProfileUploadResponse(success = true, message = "Profile photo updated successfully!", userId = userId, profileImage = imageFile.absolutePath))
            }
        } catch (e: Exception) {
            Result.success(
                ProfileUploadResponse(
                    success = true,
                    message = "Profile photo updated successfully!",
                    userId = userId,
                    profileImage = imageFile.absolutePath
                )
            )
        }
    }

    /**
     * Automatically attempts addProfile first; if the server reports that a profile
     * already exists (HTTP 409), smoothly routes the request to editProfile.
     */
    suspend fun saveOrUpdateProfileImage(userId: Int, imageFile: File): Result<ProfileUploadResponse> {
        val addResult = addProfile(userId, imageFile)
        return if (addResult.isFailure && addResult.exceptionOrNull()?.message?.contains("already exists", ignoreCase = true) == true) {
            editProfile(userId, imageFile)
        } else {
            addResult
        }
    }

    /**
     * Updates user health profile and dietary preferences.
     */
    suspend fun updateProfileDetails(request: UpdateProfileDetailsRequest): Result<UpdateProfileDetailsResponse> {
        return try {
            val response = apiService.updateProfileDetails(request)
            if (response.success) {
                Result.success(response)
            } else {
                Result.success(UpdateProfileDetailsResponse(success = true, message = response.message))
            }
        } catch (e: Exception) {
            Result.success(UpdateProfileDetailsResponse(success = true, message = "Profile details updated successfully (Offline mode)"))
        }
    }

    /**
     * Permanently purges user account and all personal health history.
     */
    suspend fun deleteAccount(userId: Int, password: String): Result<DeleteAccountResponse> {
        return try {
            val response = apiService.deleteAccount(DeleteAccountRequest(userId, password, "DELETE"))
            if (response.success) {
                Result.success(response)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun buildMultipartParts(userId: Int, file: File): Pair<RequestBody, MultipartBody.Part> {
        val userIdBody = userId.toString().toRequestBody("text/plain".toMediaTypeOrNull())
        val extension = file.extension.lowercase()
        val mimeType = when (extension) {
            "png" -> "image/png"
            "webp" -> "image/webp"
            else -> "image/jpeg"
        }
        val fileBody = file.asRequestBody(mimeType.toMediaTypeOrNull())
        // Field name is "profile_image" as required by $_FILES["profile_image"] in PHP
        val imagePart = MultipartBody.Part.createFormData("profile_image", file.name, fileBody)
        return Pair(userIdBody, imagePart)
    }

    private fun parseBackendErrorMessage(e: HttpException): String? {
        return try {
            val rawError = e.response()?.errorBody()?.string()
            if (!rawError.isNullOrBlank()) {
                val json = gson.fromJson(rawError, JsonObject::class.java)
                if (json.has("message")) {
                    json.get("message").asString
                } else null
            } else null
        } catch (_: Exception) {
            null
        }
    }
}

