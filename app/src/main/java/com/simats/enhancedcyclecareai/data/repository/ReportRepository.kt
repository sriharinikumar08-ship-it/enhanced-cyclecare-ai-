package com.simats.enhancedcyclecareai.data.repository

import com.simats.enhancedcyclecareai.data.api.ApiClient
import com.simats.enhancedcyclecareai.data.api.ApiService
import com.simats.enhancedcyclecareai.data.model.HealthReportData
import com.simats.enhancedcyclecareai.domain.reports.HealthReportGenerator

/**
 * Repository responsible for progress monitoring & health reports:
 * - Queries reports/health_report.php from the backend.
 * - Falls back to local HealthReportGenerator when offline or unreachable.
 */
class ReportRepository(
    private val apiService: ApiService = ApiClient.createService(),
    private val cycleRepository: CycleRepository = CycleRepository(),
    private val symptomRepository: SymptomRepository = SymptomRepository()
) {

    suspend fun getHealthReport(userId: Int, userName: String?): Result<HealthReportData> {
        // Attempt backend endpoint
        try {
            val response = apiService.getHealthReport(userId)
            if (response.success && response.data != null) {
                return Result.success(response.data)
            }
        } catch (_: Exception) {
            // Backend offline or unreachable — seamlessly compute with local engine
        }

        // Fallback: fetch user's cycle & symptom records, generate locally
        return try {
            val cycles = cycleRepository.getCycleHistory(userId).getOrDefault(emptyList())
            val symptoms = symptomRepository.getSymptomHistory(userId).getOrDefault(emptyList())

            val reportData = HealthReportGenerator.generateReportData(
                userId = userId,
                userName = userName,
                cycles = cycles,
                symptoms = symptoms
            )
            Result.success(reportData)
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Failed to generate health report"))
        }
    }
}

