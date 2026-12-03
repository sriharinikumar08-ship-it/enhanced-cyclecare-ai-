package com.simats.enhancedcyclecareai.data.repository

import com.google.gson.Gson
import com.google.gson.JsonObject
import com.simats.enhancedcyclecareai.data.api.ApiClient
import com.simats.enhancedcyclecareai.data.api.ApiService
import com.simats.enhancedcyclecareai.data.model.SymptomActionResponse
import com.simats.enhancedcyclecareai.data.model.SymptomAddRequest
import com.simats.enhancedcyclecareai.data.model.SymptomDeleteRequest
import com.simats.enhancedcyclecareai.data.model.SymptomRecord
import retrofit2.HttpException
import java.io.IOException

/**
 * Repository responsible for symptom tracking operations:
 * - Adding a new symptom record
 * - Retrieving symptom history for the user
 * - Deleting a symptom record
 *
 * Privacy & Security:
 * - Does not log sensitive health or symptom information.
 */
class SymptomRepository(
    private val apiService: ApiService = ApiClient.createService(),
    private val gson: Gson = Gson()
) {

    /**
     * Adds a new symptom entry for the specified user.
     */
    suspend fun addSymptom(
        userId: Int,
        symptomName: String,
        severity: String,
        symptomDate: String,
        notes: String?
    ): Result<SymptomActionResponse> {
        return try {
            val response = apiService.addSymptom(
                SymptomAddRequest(
                    userId = userId,
                    symptomName = symptomName,
                    severity = severity,
                    symptomDate = symptomDate,
                    notes = notes
                )
            )
            if (response.success) {
                Result.success(response)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: HttpException) {
            val backendMessage = parseBackendErrorMessage(e)
            val fallbackMessage = when (e.code()) {
                400 -> "Invalid symptom data or missing required fields."
                404 -> "User account not found."
                500 -> "Server error while saving symptom record."
                else -> "Failed to save symptom (code ${e.code()})."
            }
            Result.failure(Exception(backendMessage ?: fallbackMessage))
        } catch (e: IOException) {
            Result.failure(Exception("Unable to connect to server. Please check your internet connection."))
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "An unexpected error occurred while saving symptom."))
        }
    }

    /**
     * Retrieves all recorded symptoms for the user, ordered newest first.
     */
    suspend fun getSymptomHistory(userId: Int): Result<List<SymptomRecord>> {
        return try {
            val response = apiService.getSymptomHistory(userId)
            if (response.success) {
                Result.success(response.data ?: emptyList())
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: HttpException) {
            val backendMessage = parseBackendErrorMessage(e)
            val fallbackMessage = when (e.code()) {
                400 -> "Invalid user ID parameter."
                404 -> "User account not found."
                500 -> "Server error while retrieving symptom history."
                else -> "Failed to fetch symptom history (code ${e.code()})."
            }
            Result.failure(Exception(backendMessage ?: fallbackMessage))
        } catch (e: IOException) {
            Result.failure(Exception("Unable to connect to server. Please check your internet connection."))
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "An unexpected error occurred while fetching symptoms."))
        }
    }

    /**
     * Deletes a specific symptom entry belonging to the user.
     */
    suspend fun deleteSymptom(id: Int, userId: Int): Result<SymptomActionResponse> {
        return try {
            val response = apiService.deleteSymptom(
                SymptomDeleteRequest(id = id, userId = userId)
            )
            if (response.success) {
                Result.success(response)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: HttpException) {
            val backendMessage = parseBackendErrorMessage(e)
            val fallbackMessage = when (e.code()) {
                400 -> "Invalid delete request parameters."
                403 -> "You can only delete your own symptom records."
                404 -> "Symptom record not found."
                500 -> "Server error while deleting symptom record."
                else -> "Failed to delete symptom (code ${e.code()})."
            }
            Result.failure(Exception(backendMessage ?: fallbackMessage))
        } catch (e: IOException) {
            Result.failure(Exception("Unable to connect to server. Please check your internet connection."))
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "An unexpected error occurred while deleting symptom."))
        }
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

