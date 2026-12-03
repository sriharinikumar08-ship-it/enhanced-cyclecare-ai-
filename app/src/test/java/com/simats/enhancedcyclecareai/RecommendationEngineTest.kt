package com.simats.enhancedcyclecareai

import com.simats.enhancedcyclecareai.data.model.CycleRecord
import com.simats.enhancedcyclecareai.data.model.SymptomRecord
import com.simats.enhancedcyclecareai.domain.guidance.RecommendationEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RecommendationEngineTest {

    @Test
    fun testInsufficientDataReturnsEducationalSuggestions() {
        val cycles = listOf(
            CycleRecord(id = 1, userId = 1, periodStartDate = "2026-09-01", periodEndDate = "2026-09-05", createdAt = null, updatedAt = null)
        )
        val symptoms = listOf(
            SymptomRecord(id = 1, userId = 1, symptomName = "Headache", severity = "3", symptomDate = "2026-09-02", notes = null, createdAt = null)
        )

        val result = RecommendationEngine.generate(1, "Ananya", cycles, symptoms)

        assertFalse(result.hasSufficientData)
        assertNotNull(result.insufficientDataReason)
        assertTrue(result.insufficientDataReason!!.contains("require more logged records"))
        assertTrue(result.greeting.contains("Ananya"))
        assertTrue(result.recommendations.any { it.title.contains("Log upcoming cycle dates") })
    }

    @Test
    fun testRepeatedSymptomsTailorsContextRecommendation() {
        val cycles = listOf(
            CycleRecord(id = 1, userId = 1, periodStartDate = "2026-08-01", periodEndDate = "2026-08-05", createdAt = null, updatedAt = null),
            CycleRecord(id = 2, userId = 1, periodStartDate = "2026-08-29", periodEndDate = "2026-09-02", createdAt = null, updatedAt = null)
        )
        val symptoms = listOf(
            SymptomRecord(id = 1, userId = 1, symptomName = "Cramps", severity = "5 / 10 · Moderate", symptomDate = "2026-08-02", notes = null, createdAt = null),
            SymptomRecord(id = 2, userId = 1, symptomName = "Cramps", severity = "6 / 10 · Moderate", symptomDate = "2026-08-30", notes = null, createdAt = null),
            SymptomRecord(id = 3, userId = 1, symptomName = "Fatigue", severity = "4 / 10 · Mild", symptomDate = "2026-08-30", notes = null, createdAt = null)
        )

        val result = RecommendationEngine.generate(1, "Priya", cycles, symptoms)

        assertTrue(result.hasSufficientData)
        val crampRec = result.recommendations.firstOrNull { it.title.contains("Cramps") }
        assertNotNull(crampRec)
        assertTrue(crampRec!!.reason.contains("Cramps was recorded 2 times"))
        assertEquals("symptom", crampRec.actionTarget)
    }

    @Test
    fun testDifferentSymptomPatternsSevereSymptomsDoctorAdvice() {
        val cycles = listOf(
            CycleRecord(id = 1, userId = 1, periodStartDate = "2026-08-01", periodEndDate = "2026-08-05", createdAt = null, updatedAt = null),
            CycleRecord(id = 2, userId = 1, periodStartDate = "2026-08-29", periodEndDate = "2026-09-02", createdAt = null, updatedAt = null)
        )
        val severeSymptoms = listOf(
            SymptomRecord(id = 1, userId = 1, symptomName = "Severe Pain", severity = "8 / 10 · Severe", symptomDate = "2026-08-02", notes = null, createdAt = null),
            SymptomRecord(id = 2, userId = 1, symptomName = "Severe Pain", severity = "9 / 10 · Severe", symptomDate = "2026-08-30", notes = null, createdAt = null),
            SymptomRecord(id = 3, userId = 1, symptomName = "Fatigue", severity = "7 / 10 · Severe", symptomDate = "2026-08-31", notes = null, createdAt = null)
        )

        val result = RecommendationEngine.generate(1, "Ananya", cycles, severeSymptoms)

        val doctorRec = result.recommendations.firstOrNull { it.category == "Health Care" }
        assertNotNull(doctorRec)
        assertEquals("High", doctorRec!!.priorityLevel)
        assertTrue(doctorRec.description.contains("qualified healthcare provider"))
    }

    @Test
    fun testGeneralRecommendationsIncluded() {
        val result = RecommendationEngine.generate(1, null, emptyList(), emptyList())

        // Check lifestyle and nutrition are always present
        assertTrue(result.recommendations.any { it.category == "Lifestyle" })
        assertTrue(result.recommendations.any { it.category == "Nutrition" })
        assertEquals("there", result.userName)
    }

    @Test
    fun testInvalidOrMissingRecordsHandledGracefully() {
        val corruptCycles = listOf(
            CycleRecord(id = 1, userId = 1, periodStartDate = "invalid-date", periodEndDate = null, createdAt = null, updatedAt = null)
        )
        val corruptSymptoms = listOf(
            SymptomRecord(id = 1, userId = 1, symptomName = "Headache", severity = "", symptomDate = "bad-date", notes = null, createdAt = null)
        )

        // Must run safely without throwing exceptions
        val result = RecommendationEngine.generate(1, "User", corruptCycles, corruptSymptoms)
        assertNotNull(result)
        assertFalse(result.hasSufficientData)
        assertTrue(result.recommendations.isNotEmpty())
    }

    @Test
    fun testRecommendationsDoNotClaimDiseaseDiagnosis() {
        val cycles = listOf(
            CycleRecord(id = 1, userId = 1, periodStartDate = "2026-08-01", periodEndDate = "2026-08-05", createdAt = null, updatedAt = null),
            CycleRecord(id = 2, userId = 1, periodStartDate = "2026-09-15", periodEndDate = "2026-09-20", createdAt = null, updatedAt = null)
        )
        val symptoms = listOf(
            SymptomRecord(id = 1, userId = 1, symptomName = "Cramps", severity = "8", symptomDate = "2026-08-02", notes = null, createdAt = null),
            SymptomRecord(id = 2, userId = 1, symptomName = "Cramps", severity = "8", symptomDate = "2026-09-16", notes = null, createdAt = null),
            SymptomRecord(id = 3, userId = 1, symptomName = "Bloating", severity = "6", symptomDate = "2026-09-17", notes = null, createdAt = null)
        )

        val result = RecommendationEngine.generate(1, "Sara", cycles, symptoms)

        val combinedText = result.recommendations.joinToString(" ") {
            "${it.title} ${it.description} ${it.reason}"
        }.lowercase()

        // Health guardrail: no claims that recommendations diagnose or cure diseases
        assertFalse(combinedText.contains("you have pcos"))
        assertFalse(combinedText.contains("diagnosed with"))
        assertFalse(combinedText.contains("cures endometriosis"))
        assertFalse(combinedText.contains("guaranteed treatment"))
    }
}

