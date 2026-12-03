package com.simats.enhancedcyclecareai

import com.simats.enhancedcyclecareai.data.model.CycleRecord
import com.simats.enhancedcyclecareai.data.model.SymptomRecord
import com.simats.enhancedcyclecareai.domain.analysis.SymptomPatternAnalyzer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SymptomPatternAnalyzerTest {

    @Test
    fun testNoRecordedSymptoms() {
        val cycles = listOf(
            CycleRecord(id = 1, userId = 1, periodStartDate = "2026-08-01", periodEndDate = "2026-08-05", createdAt = null, updatedAt = null),
            CycleRecord(id = 2, userId = 1, periodStartDate = "2026-08-29", periodEndDate = "2026-09-02", createdAt = null, updatedAt = null),
            CycleRecord(id = 3, userId = 1, periodStartDate = "2026-09-27", periodEndDate = "2026-10-01", createdAt = null, updatedAt = null)
        )
        val symptoms = emptyList<SymptomRecord>()

        val result = SymptomPatternAnalyzer.analyze(1, cycles, symptoms)

        assertEquals(0, result.symptomCount)
        assertEquals(3, result.cycleCount)
        assertTrue(result.recurringSymptoms.isEmpty())
        val symptomCard = result.cards.first { it.title == "Symptom Pattern" }
        assertEquals("Low", symptomCard.badgeText)
    }

    @Test
    fun testInsufficientCycleHistory() {
        val cycles = listOf(
            CycleRecord(id = 1, userId = 1, periodStartDate = "2026-08-01", periodEndDate = "2026-08-05", createdAt = null, updatedAt = null)
        )
        val symptoms = listOf(
            SymptomRecord(id = 1, userId = 1, symptomName = "Headache", severity = "3 / 10 · Mild", symptomDate = "2026-08-02", notes = null, createdAt = null)
        )

        val result = SymptomPatternAnalyzer.analyze(1, cycles, symptoms)

        assertFalse(result.hasSufficientData)
        assertNotNull(result.insufficientDataReason)
        val cycleCard = result.cards.first { it.title == "Cycle Pattern" }
        assertEquals("Insufficient Data", cycleCard.badgeText)
    }

    @Test
    fun testRepeatedSymptomsAcrossCycles() {
        val cycles = listOf(
            CycleRecord(id = 1, userId = 1, periodStartDate = "2026-08-01", periodEndDate = "2026-08-05", createdAt = null, updatedAt = null),
            CycleRecord(id = 2, userId = 1, periodStartDate = "2026-08-29", periodEndDate = "2026-09-03", createdAt = null, updatedAt = null)
        )
        val symptoms = listOf(
            SymptomRecord(id = 1, userId = 1, symptomName = "Cramps", severity = "5 / 10 · Moderate", symptomDate = "2026-08-02", notes = null, createdAt = null),
            SymptomRecord(id = 2, userId = 1, symptomName = "Cramps", severity = "7 / 10 · Severe", symptomDate = "2026-08-30", notes = null, createdAt = null)
        )

        val result = SymptomPatternAnalyzer.analyze(1, cycles, symptoms)

        assertTrue(result.recurringSymptoms.contains("Cramps"))
        val symptomCard = result.cards.first { it.title == "Symptom Pattern" }
        assertEquals("Menstrual Timing", symptomCard.badgeText)
    }

    @Test
    fun testDifferentSeverityLevels() {
        val cycles = emptyList<CycleRecord>()

        // 1. Increasing severity trend
        val increasingSymptoms = listOf(
            SymptomRecord(id = 1, userId = 1, symptomName = "Fatigue", severity = "2 / 10 · Mild", symptomDate = "2026-08-01", notes = null, createdAt = null),
            SymptomRecord(id = 2, userId = 1, symptomName = "Fatigue", severity = "3 / 10 · Mild", symptomDate = "2026-08-05", notes = null, createdAt = null),
            SymptomRecord(id = 3, userId = 1, symptomName = "Fatigue", severity = "7 / 10 · Severe", symptomDate = "2026-08-10", notes = null, createdAt = null),
            SymptomRecord(id = 4, userId = 1, symptomName = "Fatigue", severity = "8 / 10 · Severe", symptomDate = "2026-08-15", notes = null, createdAt = null)
        )
        val incResult = SymptomPatternAnalyzer.analyze(1, cycles, increasingSymptoms)
        assertEquals("Increasing", incResult.severityTrend)

        // 2. Decreasing severity trend
        val decreasingSymptoms = listOf(
            SymptomRecord(id = 1, userId = 1, symptomName = "Fatigue", severity = "8 / 10 · Severe", symptomDate = "2026-08-01", notes = null, createdAt = null),
            SymptomRecord(id = 2, userId = 1, symptomName = "Fatigue", severity = "7 / 10 · Severe", symptomDate = "2026-08-05", notes = null, createdAt = null),
            SymptomRecord(id = 3, userId = 1, symptomName = "Fatigue", severity = "3 / 10 · Mild", symptomDate = "2026-08-10", notes = null, createdAt = null),
            SymptomRecord(id = 4, userId = 1, symptomName = "Fatigue", severity = "2 / 10 · Mild", symptomDate = "2026-08-15", notes = null, createdAt = null)
        )
        val decResult = SymptomPatternAnalyzer.analyze(1, cycles, decreasingSymptoms)
        assertEquals("Decreasing", decResult.severityTrend)
    }

    @Test
    fun testInvalidOrMissingDatesHandledGracefully() {
        val corruptCycles = listOf(
            CycleRecord(id = 1, userId = 1, periodStartDate = "not-a-date", periodEndDate = null, createdAt = null, updatedAt = null),
            CycleRecord(id = 2, userId = 1, periodStartDate = "", periodEndDate = null, createdAt = null, updatedAt = null)
        )
        val corruptSymptoms = listOf(
            SymptomRecord(id = 1, userId = 1, symptomName = "Headache", severity = "invalid", symptomDate = "invalid-date", notes = null, createdAt = null),
            SymptomRecord(id = 2, userId = 1, symptomName = "Fatigue", severity = "", symptomDate = "", notes = null, createdAt = null)
        )

        // Must not throw any exception
        val result = SymptomPatternAnalyzer.analyze(1, corruptCycles, corruptSymptoms)
        assertNotNull(result)
        assertEquals(0, result.cycleCount)
        assertEquals(0, result.symptomCount)
        assertEquals("No records", result.periodAnalyzed)
    }

    @Test
    fun testRepeatedSymptomCombinations() {
        val cycles = emptyList<CycleRecord>()
        val symptoms = listOf(
            SymptomRecord(id = 1, userId = 1, symptomName = "Bloating", severity = "4", symptomDate = "2026-10-10", notes = null, createdAt = null),
            SymptomRecord(id = 2, userId = 1, symptomName = "Fatigue", severity = "5", symptomDate = "2026-10-10", notes = null, createdAt = null),
            SymptomRecord(id = 3, userId = 1, symptomName = "Bloating", severity = "4", symptomDate = "2026-10-12", notes = null, createdAt = null),
            SymptomRecord(id = 4, userId = 1, symptomName = "Fatigue", severity = "6", symptomDate = "2026-10-12", notes = null, createdAt = null)
        )

        val result = SymptomPatternAnalyzer.analyze(1, cycles, symptoms)
        assertTrue(result.repeatedCombinations.any { it.contains("Bloating + Fatigue") })
        val comboCard = result.cards.first { it.title == "Symptom Combinations" }
        assertEquals("Identified", comboCard.badgeText)
    }

    @Test
    fun testPremenstrualTimingPattern() {
        val cycles = listOf(
            CycleRecord(id = 1, userId = 1, periodStartDate = "2026-09-10", periodEndDate = "2026-09-15", createdAt = null, updatedAt = null)
        )
        // 3 days before cycle start -> premenstrual window
        val symptoms = listOf(
            SymptomRecord(id = 1, userId = 1, symptomName = "Mood Changes", severity = "4 / 10 · Mild", symptomDate = "2026-09-07", notes = null, createdAt = null),
            SymptomRecord(id = 2, userId = 1, symptomName = "Mood Changes", severity = "5 / 10 · Moderate", symptomDate = "2026-09-08", notes = null, createdAt = null)
        )

        val result = SymptomPatternAnalyzer.analyze(1, cycles, symptoms)
        assertTrue(result.premenstrualSymptoms.contains("Mood Changes"))
        val symptomCard = result.cards.first { it.title == "Symptom Pattern" }
        assertEquals("Pre-Menstrual Timing", symptomCard.badgeText)
    }
}

