package com.simats.enhancedcyclecareai

import com.simats.enhancedcyclecareai.data.model.CycleRecord
import com.simats.enhancedcyclecareai.data.model.SymptomRecord
import com.simats.enhancedcyclecareai.domain.analysis.SymptomPatternAnalyzer
import com.simats.enhancedcyclecareai.domain.guidance.RecommendationEngine
import com.simats.enhancedcyclecareai.domain.reports.HealthReportGenerator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppIntegrationTest {

    @Test
    fun fullDataPipeline_cycleToAnalysisToRecommendationsToReport() {
        val userId = 101

        // 1. User records cycles
        val cycles = listOf(
            CycleRecord(id = 1, userId = userId, periodStartDate = "2026-08-01", periodEndDate = "2026-08-05", createdAt = null, updatedAt = null),
            CycleRecord(id = 2, userId = userId, periodStartDate = "2026-08-30", periodEndDate = "2026-09-03", createdAt = null, updatedAt = null),
            CycleRecord(id = 3, userId = userId, periodStartDate = "2026-09-28", periodEndDate = "2026-10-02", createdAt = null, updatedAt = null)
        )

        // 2. User records symptoms
        val symptoms = listOf(
            SymptomRecord(id = 1, userId = userId, symptomName = "Fatigue", severity = "Mild", symptomDate = "2026-09-27", notes = null, createdAt = null),
            SymptomRecord(id = 2, userId = userId, symptomName = "Cramps", severity = "Moderate", symptomDate = "2026-09-28", notes = null, createdAt = null),
            SymptomRecord(id = 3, userId = userId, symptomName = "Headache", severity = "Mild", symptomDate = "2026-09-29", notes = null, createdAt = null)
        )

        // 3. AI Pattern Detection Analysis
        val analysis = SymptomPatternAnalyzer.analyze(userId, cycles, symptoms)
        assertNotNull(analysis)
        assertEquals(userId, analysis.userId)
        assertTrue(analysis.hasSufficientData)

        // 4. Action-Oriented Personalized Recommendations
        val recommendations = RecommendationEngine.generate(userId, "Test User", cycles, symptoms)
        assertNotNull(recommendations)
        assertEquals(userId, recommendations.userId)
        assertTrue(recommendations.hasSufficientData)
        assertTrue(recommendations.recommendations.isNotEmpty())

        // 5. Health Report Generation
        val report = HealthReportGenerator.generateReportData(
            userId = userId,
            userName = "Test User",
            cycles = cycles,
            symptoms = symptoms
        )
        assertNotNull(report)
        assertEquals(userId, report.userId)
        assertEquals("Test User", report.patientName)
        assertTrue(report.cycleHistoryItems.isNotEmpty())
        assertTrue(report.riskPatterns.isNotEmpty())

        // 6. Medical Guardrails Verification
        // No unsupported disease diagnosis percentages
        for (pattern in report.riskPatterns) {
            assertFalse(pattern.status.contains("%"))
        }
    }
}
