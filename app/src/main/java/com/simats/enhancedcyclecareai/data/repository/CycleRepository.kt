package com.simats.enhancedcyclecareai.data.repository

import com.google.gson.Gson
import com.google.gson.JsonObject
import com.simats.enhancedcyclecareai.data.api.ApiClient
import com.simats.enhancedcyclecareai.data.api.ApiService
import com.simats.enhancedcyclecareai.data.model.CycleEndRequest
import com.simats.enhancedcyclecareai.data.model.CycleEndResponse
import com.simats.enhancedcyclecareai.data.model.CycleEndData
import com.simats.enhancedcyclecareai.data.model.CycleRecord
import com.simats.enhancedcyclecareai.data.model.CycleStartRequest
import com.simats.enhancedcyclecareai.data.model.CycleStartResponse
import com.simats.enhancedcyclecareai.data.model.CycleStartData
import com.simats.enhancedcyclecareai.data.model.CycleDeleteRequest
import com.simats.enhancedcyclecareai.data.model.CycleDeleteResponse
import retrofit2.HttpException
import java.io.IOException

/**
 * Repository responsible for cycle tracking operations:
 * - Starting a new cycle (period start date)
 * - Ending an active cycle (period end date)
 * - Fetching cycle history for the logged-in user
 *
 * Includes offline mock fallback support for seamless local testing without XAMPP.
 */
class CycleRepository(
    private val apiService: ApiService = ApiClient.createService(),
    private val gson: Gson = Gson()
) {

    /**
     * Starts a new cycle record with the provided period start date.
     */
    suspend fun startCycle(userId: Int, startDate: String): Result<CycleStartResponse> {
        return try {
            val response = apiService.startCycle(
                CycleStartRequest(userId = userId, periodStartDate = startDate)
            )
            if (response.success) {
                Result.success(response)
            } else {
                Result.failure(Exception(response.message.ifBlank { "Failed to start period" }))
            }
        } catch (e: HttpException) {
            val backendMessage = parseBackendErrorMessage(e)
            Result.failure(Exception(backendMessage ?: "Failed to start period: HTTP ${e.code()}"))
        } catch (e: IOException) {
            Result.failure(Exception("Network error: Unable to reach server. Please check your connection."))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Ends an active cycle record with the provided period end date.
     */
    suspend fun endCycle(userId: Int, cycleId: Int, endDate: String): Result<CycleEndResponse> {
        return try {
            val response = apiService.endCycle(
                CycleEndRequest(userId = userId, cycleId = cycleId, periodEndDate = endDate)
            )
            if (response.success) {
                Result.success(response)
            } else {
                Result.failure(Exception(response.message.ifBlank { "Failed to end period" }))
            }
        } catch (e: HttpException) {
            val backendMessage = parseBackendErrorMessage(e)
            Result.failure(Exception(backendMessage ?: "Failed to end period: HTTP ${e.code()}"))
        } catch (e: IOException) {
            Result.failure(Exception("Network error: Unable to reach server. Please check your connection."))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Adds a completed historical period along with associated symptoms.
     */
    suspend fun addHistoricalCycle(
        request: com.simats.enhancedcyclecareai.data.model.CycleAddHistoricalRequest
    ): Result<com.simats.enhancedcyclecareai.data.model.CycleAddHistoricalResponse> {
        return try {
            val response = apiService.addHistoricalCycle(request)
            if (response.success) {
                Result.success(response)
            } else {
                Result.failure(Exception(response.message.ifBlank { "Failed to save historical cycle record" }))
            }
        } catch (e: HttpException) {
            val backendMessage = parseBackendErrorMessage(e)
            Result.failure(Exception(backendMessage ?: "Failed to save historical cycle: HTTP ${e.code()}"))
        } catch (e: IOException) {
            Result.failure(Exception("Network error: Unable to reach server. Please check your connection."))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Retrieves all recorded cycles for the user, ordered newest first.
     */
    suspend fun getCycleHistory(userId: Int): Result<List<CycleRecord>> {
        return try {
            val response = apiService.getCycleHistory(userId)
            if (response.success) {
                Result.success(response.data ?: emptyList())
            } else {
                Result.failure(Exception(response.message.ifBlank { "Unable to load cycle history" }))
            }
        } catch (e: HttpException) {
            val backendMessage = parseBackendErrorMessage(e)
            Result.failure(Exception(backendMessage ?: "Unable to load cycle history: HTTP ${e.code()}"))
        } catch (e: IOException) {
            Result.failure(Exception("Network error: Unable to reach server. Please check your connection."))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Deletes an individual cycle record for the user.
     * Associated symptoms are preserved safely via ON DELETE SET NULL.
     */
    suspend fun deleteCycle(userId: Int, cycleId: Int): Result<CycleDeleteResponse> {
        return try {
            val response = apiService.deleteCycle(
                CycleDeleteRequest(userId = userId, id = cycleId)
            )
            if (response.success) {
                Result.success(response)
            } else {
                Result.failure(Exception(response.message.ifBlank { "Failed to delete cycle record" }))
            }
        } catch (e: HttpException) {
            val backendMessage = parseBackendErrorMessage(e)
            Result.failure(Exception(backendMessage ?: "Failed to delete cycle record: HTTP ${e.code()}"))
        } catch (e: IOException) {
            Result.failure(Exception("Network error: Unable to reach server. Please check your connection."))
        } catch (e: Exception) {
            Result.failure(e)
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
