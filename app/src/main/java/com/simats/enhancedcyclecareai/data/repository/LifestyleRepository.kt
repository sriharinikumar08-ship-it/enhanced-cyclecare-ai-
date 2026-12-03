package com.simats.enhancedcyclecareai.data.repository

import com.google.gson.Gson
import com.google.gson.JsonObject
import com.simats.enhancedcyclecareai.data.api.ApiClient
import com.simats.enhancedcyclecareai.data.api.ApiService
import com.simats.enhancedcyclecareai.data.model.LifestyleActionResponse
import com.simats.enhancedcyclecareai.data.model.LifestyleAddRequest
import com.simats.enhancedcyclecareai.data.model.LifestyleApiRecord
import com.simats.enhancedcyclecareai.data.model.LifestyleDeleteRequest
import com.simats.enhancedcyclecareai.data.session.SessionManager
import retrofit2.HttpException
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LifestyleRepository(
    private val apiService: ApiService = ApiClient.createService(),
    private val gson: Gson = Gson()
) {

    suspend fun saveLifestyleRecord(
        userId: Int,
        recordDate: String,
        sleepHours: Int,
        stressLevel: Int,
        activity: String,
        activeMinutes: String,
        hydrationGlasses: Int,
        observations: String?,
        existingBackendId: Int? = null,
        clientRequestId: String? = null
    ): Result<LifestyleActionResponse> {
        return try {
            val isoDate = SessionManager.normalizeLifestyleDateKey(recordDate)
            val response = apiService.saveLifestyleRecord(
                LifestyleAddRequest(
                    id = existingBackendId?.takeIf { it > 0 },
                    userId = userId,
                    recordDate = isoDate,
                    sleepHours = sleepHours.coerceIn(0, 24),
                    stressLevel = stressLevel.coerceIn(0, 5),
                    activity = activity.trim().ifBlank { "Walking" },
                    activeMinutes = activeMinutes.trim().ifBlank { "25 minutes" },
                    hydrationGlasses = hydrationGlasses.coerceIn(0, 30),
                    observations = observations?.trim()?.takeIf { it.isNotEmpty() },
                    clientRequestId = clientRequestId?.trim()?.takeIf { it.isNotEmpty() }
                )
            )
            if (response.success) {
                Result.success(response)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: HttpException) {
            val backendMsg = parseBackendErrorMessage(e)
            val fallback = when (e.code()) {
                400 -> "Invalid lifestyle entry fields or date."
                404 -> "Lifestyle record or user account not found."
                500 -> "Server error while saving lifestyle record."
                else -> "Failed to save lifestyle record (code ${e.code()})."
            }
            Result.failure(Exception(backendMsg ?: fallback))
        } catch (_: IOException) {
            Result.failure(Exception("Unable to reach server. Please check your internet connection."))
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Unexpected error saving lifestyle record."))
        }
    }

    suspend fun getLifestyleHistory(userId: Int): Result<List<LifestyleApiRecord>> {
        return try {
            val response = apiService.getLifestyleHistory(userId)
            if (response.success) {
                Result.success(response.data ?: emptyList())
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: HttpException) {
            val backendMsg = parseBackendErrorMessage(e)
            val fallback = when (e.code()) {
                400 -> "Invalid user ID parameter."
                404 -> "User account not found."
                500 -> "Server error while retrieving lifestyle history."
                else -> "Failed to load lifestyle history (code ${e.code()})."
            }
            Result.failure(Exception(backendMsg ?: fallback))
        } catch (_: IOException) {
            Result.failure(Exception("Unable to reach server. Please check your internet connection."))
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Unexpected error fetching lifestyle history."))
        }
    }

    suspend fun deleteLifestyleRecord(id: Int, userId: Int): Result<LifestyleActionResponse> {
        return try {
            val response = apiService.deleteLifestyleRecord(
                LifestyleDeleteRequest(id = id, userId = userId)
            )
            if (response.success) {
                Result.success(response)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: HttpException) {
            val backendMsg = parseBackendErrorMessage(e)
            val fallback = when (e.code()) {
                400 -> "Invalid delete request."
                404 -> "Lifestyle record not found or belongs to another user."
                500 -> "Server error while deleting lifestyle record."
                else -> "Failed to delete lifestyle record (code ${e.code()})."
            }
            Result.failure(Exception(backendMsg ?: fallback))
        } catch (_: IOException) {
            Result.failure(Exception("Unable to reach server. Please check your internet connection."))
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Unexpected error deleting lifestyle record."))
        }
    }

    private fun parseBackendErrorMessage(e: HttpException): String? {
        return try {
            val raw = e.response()?.errorBody()?.string()
            if (raw.isNullOrBlank()) return null
            val obj = gson.fromJson(raw, JsonObject::class.java)
            obj?.get("message")?.asString?.takeIf { it.isNotBlank() }
        } catch (_: Exception) {
            null
        }
    }

    companion object {
        fun toSessionRecord(api: LifestyleApiRecord): SessionManager.LifestyleRecord {
            val formattedDate = formatIsoToDisplayDate(api.recordDate)
            val createdMillis = parseTimestampMillis(api.createdAt)
            return SessionManager.LifestyleRecord(
                sleepHours = api.sleepHours,
                stressLevel = api.stressLevel,
                activity = api.activity,
                activeMinutes = api.activeMinutes,
                hydration = api.hydrationGlasses,
                observations = api.observations ?: "",
                date = formattedDate,
                id = "server_${api.id}",
                recordedAtMillis = createdMillis,
                backendId = api.id,
                isSynced = true
            )
        }

        fun formatIsoToDisplayDate(isoDate: String): String {
            return try {
                val parsed = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).parse(isoDate.trim())
                if (parsed != null) {
                    SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH).format(parsed)
                } else {
                    isoDate
                }
            } catch (_: Exception) {
                isoDate
            }
        }

        private fun parseTimestampMillis(ts: String?): Long {
            if (ts.isNullOrBlank()) return 0L
            return try {
                SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ENGLISH).parse(ts.trim())?.time ?: 0L
            } catch (_: Exception) {
                0L
            }
        }
    }
}
