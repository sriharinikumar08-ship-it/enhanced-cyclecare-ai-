package com.simats.enhancedcyclecareai.data.repository

import com.simats.enhancedcyclecareai.data.api.ApiClient
import com.simats.enhancedcyclecareai.data.api.ApiService
import com.simats.enhancedcyclecareai.data.model.CycleRecord
import com.simats.enhancedcyclecareai.data.model.PersonalizedGuidanceData
import com.simats.enhancedcyclecareai.data.model.SymptomRecord
import com.simats.enhancedcyclecareai.data.session.SessionManager
import com.simats.enhancedcyclecareai.domain.guidance.RecommendationEngine
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

data class UserTrackingSnapshot(
    val cycles: List<CycleRecord> = emptyList(),
    val symptoms: List<SymptomRecord> = emptyList(),
    val lifestyleRecords: List<SessionManager.LifestyleRecord> = emptyList(),
    val exerciseLogs: List<SessionManager.ExerciseLogRecord> = emptyList()
)

/**
 * Repository responsible for personalized action-oriented recommendations:
 * - Queries guidance/personalized_recommendations.php backend endpoint.
 * - Falls back to local explainable RecommendationEngine when offline or unreachable.
 */
class GuidanceRepository(
    private val apiService: ApiService = ApiClient.createService(),
    private val cycleRepository: CycleRepository = CycleRepository(),
    private val symptomRepository: SymptomRepository = SymptomRepository(),
    private val lifestyleRepository: LifestyleRepository = LifestyleRepository()
) {

    suspend fun loadUserTrackingSnapshot(
        userId: Int,
        session: SessionManager?
    ): UserTrackingSnapshot = coroutineScope {
        val cyclesDeferred = async {
            if (userId > 0) cycleRepository.getCycleHistory(userId).getOrNull() else null
        }
        val symptomsDeferred = async {
            if (userId > 0) symptomRepository.getSymptomHistory(userId).getOrNull() else null
        }
        val lifestyleDeferred = async {
            if (userId > 0) lifestyleRepository.getLifestyleHistory(userId).getOrNull() else null
        }

        val remoteCycles = cyclesDeferred.await().orEmpty()
        val cycles = if (remoteCycles.isNotEmpty()) {
            remoteCycles
        } else {
            val fallbackStart = session?.getMostRecentPeriod()?.trim().orEmpty()
            if (fallbackStart.isNotBlank()) {
                listOf(CycleRecord(id = 0, userId = userId, periodStartDate = fallbackStart, periodEndDate = null, createdAt = null, updatedAt = null))
            } else emptyList()
        }

        val symptoms = symptomsDeferred.await().orEmpty()

        val remoteLifestyle = lifestyleDeferred.await()?.map { api ->
            SessionManager.LifestyleRecord(
                sleepHours = api.sleepHours,
                stressLevel = api.stressLevel,
                activity = api.activity,
                activeMinutes = api.activeMinutes,
                hydration = api.hydrationGlasses,
                observations = api.observations.orEmpty(),
                date = api.recordDate,
                id = "api_${api.id}",
                backendId = api.id,
                isSynced = true
            )
        }.orEmpty()

        if (userId > 0 && remoteLifestyle.isNotEmpty()) {
            try {
                session?.cacheSyncedLifestyleRecords(userId, remoteLifestyle)
            } catch (_: Exception) {}
        }

        val localLifestyle = session?.getAllLifestyleRecords().orEmpty()
        val mergedLifestyle = (remoteLifestyle + localLifestyle)
            .distinctBy { rec ->
                if (rec.backendId > 0) "b_${rec.backendId}"
                else "${SessionManager.normalizeLifestyleDateKey(rec.date)}_${rec.activity.lowercase()}_${rec.stressLevel}_${rec.sleepHours}"
            }

        UserTrackingSnapshot(
            cycles = cycles,
            symptoms = symptoms,
            lifestyleRecords = mergedLifestyle,
            exerciseLogs = session?.getExerciseLogs().orEmpty()
        )
    }

    suspend fun getPersonalizedGuidance(
        userId: Int,
        userName: String?,
        preferredCuisine: String = "Indian",
        dietaryPreference: String = "Vegetarian",
        pcosDiagnosis: String? = null,
        lifestyleRecords: List<SessionManager.LifestyleRecord> = emptyList(),
        foodAllergies: List<String> = emptyList(),
        foodRestrictions: List<String> = emptyList()
    ): Result<PersonalizedGuidanceData> {
        // Try backend endpoint
        try {
            val response = apiService.getPersonalizedRecommendations(userId)
            if (response.success && response.data != null) {
                return Result.success(response.data)
            }
        } catch (_: Exception) {
            // Backend offline or unreachable — seamlessly compute with local engine
        }

        // Fallback: fetch user's cycles and symptoms, generate with local engine
        return try {
            val cyclesResult = cycleRepository.getCycleHistory(userId)
            val symptomsResult = symptomRepository.getSymptomHistory(userId)

            val cycles = cyclesResult.getOrDefault(emptyList())
            val symptoms = symptomsResult.getOrDefault(emptyList())

            val localGuidance = RecommendationEngine.generate(
                userId = userId,
                userName = userName,
                cycles = cycles,
                symptoms = symptoms,
                preferredCuisine = preferredCuisine,
                dietaryPreference = dietaryPreference,
                pcosDiagnosis = pcosDiagnosis,
                lifestyleRecords = lifestyleRecords,
                foodAllergies = foodAllergies,
                foodRestrictions = foodRestrictions
            )
            Result.success(localGuidance)
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Failed to generate recommendations"))
        }
    }
}

