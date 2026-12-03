package com.simats.enhancedcyclecareai.data.repository

import com.simats.enhancedcyclecareai.data.api.ApiClient
import com.simats.enhancedcyclecareai.data.api.ApiService
import com.simats.enhancedcyclecareai.data.model.PatternAnalysisData
import com.simats.enhancedcyclecareai.domain.analysis.SymptomPatternAnalyzer

/**
 * Repository responsible for pattern analysis:
 * - Queries the backend analysis API (analysis/pattern_analysis.php)
 * - Falls back to local explainable rule-based engine (SymptomPatternAnalyzer) when offline or unreachable.
 */
class PatternAnalysisRepository(
    private val apiService: ApiService = ApiClient.createService(),
    private val cycleRepository: CycleRepository = CycleRepository(),
    private val symptomRepository: SymptomRepository = SymptomRepository()
) {

    suspend fun getPatternAnalysis(userId: Int): Result<PatternAnalysisData> {
        // Attempt backend endpoint
        try {
            val response = apiService.getPatternAnalysis(userId)
            if (response.success && response.data != null) {
                return Result.success(response.data)
            }
        } catch (_: Exception) {
            // Backend unreachable or offline — seamlessly compute with local engine
        }

        // Fallback: fetch user cycle and symptom records to analyze locally
        return try {
            val cyclesResult = cycleRepository.getCycleHistory(userId)
            val symptomsResult = symptomRepository.getSymptomHistory(userId)

            val cycles = cyclesResult.getOrDefault(emptyList())
            val symptoms = symptomsResult.getOrDefault(emptyList())

            val localAnalysis = SymptomPatternAnalyzer.analyze(
                userId = userId,
                cycles = cycles,
                symptoms = symptoms
            )
            Result.success(localAnalysis)
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Failed to perform pattern analysis"))
        }
    }
}

