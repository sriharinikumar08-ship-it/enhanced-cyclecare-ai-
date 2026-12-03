package com.simats.enhancedcyclecareai

import com.simats.enhancedcyclecareai.data.model.CycleRecord
import com.simats.enhancedcyclecareai.data.model.SymptomRecord
import com.simats.enhancedcyclecareai.domain.reports.HealthReportGenerator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HealthReportGeneratorTest {

    @Test
    fun testEmptyReportData() {
        val result = HealthReportGenerator.generateReportData(
            userId = 42,
            userName = "Test User",
            cycles = emptyList(),
            symptoms = emptyList()
        )

        assertEquals(42, result.userId)
        assertEquals("Test User", result.patientName)
        assertEquals("No recorded entries", result.dataSummary)
        assertTrue(result.cycleLengths.isEmpty())
        assertTrue(result.symptomFrequencies.isEmpty())
        assertTrue(result.progressRecommendation.contains("More cycle and symptom records are needed"))
    }

    @Test
    fun testMultipleCycleRecords() {
        val cycles = listOf(
            CycleRecord(id = 1, userId = 1, periodStartDate = "2026-07-01", periodEndDate = "2026-07-05", createdAt = null, updatedAt = null),
            CycleRecord(id = 2, userId = 1, periodStartDate = "2026-07-29", periodEndDate = "2026-08-03", createdAt = null, updatedAt = null),
            CycleRecord(id = 3, userId = 1, periodStartDate = "2026-08-31", periodEndDate = "2026-09-05", createdAt = null, updatedAt = null)
        )

        val result = HealthReportGenerator.generateReportData(
            userId = 1,
            userName = "Ananya",
            cycles = cycles,
            symptoms = emptyList()
        )

        assertEquals(2, result.cycleLengths.size)
        assertEquals(28, result.cycleLengths[0]) // Jul 1 to Jul 29 = 28 days
        assertEquals(33, result.cycleLengths[1]) // Jul 29 to Aug 31 = 33 days
        val cycleHistItem = result.cycleHistoryItems.firstOrNull { it.key == "Completed intervals" }
        assertNotNull(cycleHistItem)
        assertEquals("2 cycle intervals evaluated", cycleHistItem!!.value)
    }

    @Test
    fun testSymptomFrequencyCalculations() {
        val symptoms = listOf(
            SymptomRecord(id = 1, userId = 1, symptomName = "Cramps", severity = "5", symptomDate = "2026-08-01", notes = null, createdAt = null),
            SymptomRecord(id = 2, userId = 1, symptomName = "Cramps", severity = "6", symptomDate = "2026-08-02", notes = null, createdAt = null),
            SymptomRecord(id = 3, userId = 1, symptomName = "Cramps", severity = "7", symptomDate = "2026-08-29", notes = null, createdAt = null),
            SymptomRecord(id = 4, userId = 1, symptomName = "Fatigue", severity = "4", symptomDate = "2026-08-29", notes = null, createdAt = null),
            SymptomRecord(id = 5, userId = 1, symptomName = "Headache", severity = "3", symptomDate = "2026-08-30", notes = null, createdAt = null)
        )

        val result = HealthReportGenerator.generateReportData(
            userId = 1,
            userName = "Priya",
            cycles = emptyList(),
            symptoms = symptoms
        )

        assertEquals(3, result.symptomFrequencies["Cramps"])
        assertEquals(1, result.symptomFrequencies["Fatigue"])
        assertEquals(1, result.symptomFrequencies["Headache"])

        val freqItem = result.symptomLifestyleItems.firstOrNull { it.key == "Frequently logged" }
        assertNotNull(freqItem)
        assertTrue(freqItem!!.value.startsWith("Cramps"))
    }

    @Test
    fun testSeverityTrendCalculations() {
        val incSymptoms = listOf(
            SymptomRecord(id = 1, userId = 1, symptomName = "Cramps", severity = "2", symptomDate = "2026-08-01", notes = null, createdAt = null),
            SymptomRecord(id = 2, userId = 1, symptomName = "Cramps", severity = "3", symptomDate = "2026-08-05", notes = null, createdAt = null),
            SymptomRecord(id = 3, userId = 1, symptomName = "Cramps", severity = "7", symptomDate = "2026-08-10", notes = null, createdAt = null),
            SymptomRecord(id = 4, userId = 1, symptomName = "Cramps", severity = "8", symptomDate = "2026-08-15", notes = null, createdAt = null)
        )

        val result = HealthReportGenerator.generateReportData(1, "User", emptyList(), incSymptoms)
        val trendItem = result.symptomLifestyleItems.firstOrNull { it.key == "Severity progression" }
        assertNotNull(trendItem)
        assertEquals("Increasing", trendItem!!.value)
    }

    @Test
    fun testMissingOrInvalidDates() {
        val corruptCycles = listOf(
            CycleRecord(id = 1, userId = 1, periodStartDate = "corrupted", periodEndDate = null, createdAt = null, updatedAt = null)
        )
        val corruptSymptoms = listOf(
            SymptomRecord(id = 1, userId = 1, symptomName = "Pain", severity = "invalid", symptomDate = "not-a-date", notes = null, createdAt = null)
        )

        val result = HealthReportGenerator.generateReportData(1, "User", corruptCycles, corruptSymptoms)
        assertNotNull(result)
        assertEquals("No recorded entries", result.dataSummary)
        assertTrue(result.cycleLengths.isEmpty())
        assertTrue(result.symptomFrequencies.isEmpty())
    }

    @Test
    fun testUserSpecificDataHandling() {
        val result = HealthReportGenerator.generateReportData(
            userId = 999,
            userName = "Dr. Maya Angelou",
            cycles = emptyList(),
            symptoms = emptyList()
        )

        assertEquals(999, result.userId)
        assertEquals("Dr. Maya Angelou", result.patientName)
    }

    @Test
    fun testReportGenerationWithInsufficientData() {
        val singleCycle = listOf(
            CycleRecord(id = 1, userId = 1, periodStartDate = "2026-09-01", periodEndDate = null, createdAt = null, updatedAt = null)
        )
        val result = HealthReportGenerator.generateReportData(1, "Test", singleCycle, emptyList())

        assertTrue(result.progressRecommendation.contains("More cycle and symptom records are needed"))
        val cycleHist = result.cycleHistoryItems.firstOrNull { it.key == "Average cycle length" }
        assertNotNull(cycleHist)
        assertEquals("Requires >= 2 cycles", cycleHist!!.value)
    }
}

