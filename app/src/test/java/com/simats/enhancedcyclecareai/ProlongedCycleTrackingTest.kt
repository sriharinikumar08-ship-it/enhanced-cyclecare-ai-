package com.simats.enhancedcyclecareai

import com.simats.enhancedcyclecareai.data.model.CycleRecord
import com.simats.enhancedcyclecareai.domain.analysis.ProlongedCycleAlertLevel
import com.simats.enhancedcyclecareai.domain.analysis.ProlongedCycleEvaluator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class ProlongedCycleTrackingTest {

    private val apiDate = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH)

    @Test
    fun below60DaysShowsNoRedAlert() {
        val records = listOf(
            CycleRecord(id = 1, userId = 17, periodStartDate = "2026-09-01", periodEndDate = "2026-09-05")
        )
        val day59 = apiDate.parse("2026-10-30")!! // 59 days after 2026-09-01
        val status = ProlongedCycleEvaluator.evaluate(records, referenceToday = day59)

        assertEquals(59, status.daysSinceLastStart)
        assertEquals(60, status.currentCycleDay)
        assertEquals(ProlongedCycleAlertLevel.NONE, status.alertLevel)
        assertTrue(status.bannerMessage.isBlank())

        val highlights = ProlongedCycleEvaluator.computeProlongedHighlightDaysForMonth(
            status = status,
            displayedYear = 2026,
            displayedMonth = Calendar.OCTOBER,
            referenceToday = day59
        )
        assertTrue(highlights.isEmpty())
    }

    @Test
    fun day60UsesStartDateNotEndDateAndShowsRedIndicatorWithSupportiveMessage() {
        // Notice periodEndDate is 2026-09-25 (only 36 days before Oct 31),
        // while periodStartDate is 2026-09-01 (exactly 60 days before Oct 31).
        val records = listOf(
            CycleRecord(id = 1, userId = 17, periodStartDate = "2026-09-01", periodEndDate = "2026-09-25")
        )
        val day60 = apiDate.parse("2026-10-31")!!
        val status = ProlongedCycleEvaluator.evaluate(records, referenceToday = day60)

        assertEquals(60, status.daysSinceLastStart)
        assertEquals(61, status.currentCycleDay)
        assertEquals(ProlongedCycleAlertLevel.WARNING_60, status.alertLevel)
        assertTrue(status.bannerTitle.contains("60+"))
        assertTrue(status.bannerMessage.contains("60 days", ignoreCase = true))
        assertTrue(status.bannerMessage.contains("doctor", ignoreCase = true) || status.bannerMessage.contains("gynecologist", ignoreCase = true))

        val octHighlights = ProlongedCycleEvaluator.computeProlongedHighlightDaysForMonth(
            status = status,
            displayedYear = 2026,
            displayedMonth = Calendar.OCTOBER,
            referenceToday = day60
        )
        assertEquals(setOf(31), octHighlights)

        // Month where completed start fell has no false red highlight before day 60
        val sepHighlights = ProlongedCycleEvaluator.computeProlongedHighlightDaysForMonth(
            status = status,
            displayedYear = 2026,
            displayedMonth = Calendar.SEPTEMBER,
            referenceToday = day60
        )
        assertTrue(sepHighlights.isEmpty())
    }

    @Test
    fun day90TriggersStrongerHealthcareReminder() {
        val records = listOf(
            CycleRecord(id = 1, userId = 17, periodStartDate = "2026-08-01", periodEndDate = "2026-08-06")
        )
        val day91 = apiDate.parse("2026-10-31")!! // 91 days elapsed since Aug 1
        val status = ProlongedCycleEvaluator.evaluate(records, referenceToday = day91)

        assertEquals(91, status.daysSinceLastStart)
        assertEquals(ProlongedCycleAlertLevel.STRONG_90, status.alertLevel)
        assertTrue(status.bannerTitle.contains("90+"))
        assertTrue(status.bannerMessage.contains("healthcare professional", ignoreCase = true))
    }

    @Test
    fun recordingNewPeriodStartResetsRedIndicatorAndDoesNotFlagCompletedHistory() {
        val olderCompletedCycleMissingEnd = CycleRecord(
            id = 10,
            userId = 17,
            periodStartDate = "2026-07-01",
            periodEndDate = null
        )
        val newPeriodStartedToday = CycleRecord(
            id = 11,
            userId = 17,
            periodStartDate = "2026-10-31",
            periodEndDate = null
        )

        val today = apiDate.parse("2026-10-31")!!
        val status = ProlongedCycleEvaluator.evaluate(
            records = listOf(olderCompletedCycleMissingEnd, newPeriodStartedToday),
            referenceToday = today
        )

        assertEquals("2026-10-31", status.lastRecordedStartDate)
        assertEquals(0, status.daysSinceLastStart)
        assertEquals(1, status.currentCycleDay)
        assertEquals(ProlongedCycleAlertLevel.NONE, status.alertLevel)

        val highlightsJuly = ProlongedCycleEvaluator.computeProlongedHighlightDaysForMonth(
            status = status,
            displayedYear = 2026,
            displayedMonth = Calendar.JULY,
            referenceToday = today
        )
        val highlightsOct = ProlongedCycleEvaluator.computeProlongedHighlightDaysForMonth(
            status = status,
            displayedYear = 2026,
            displayedMonth = Calendar.OCTOBER,
            referenceToday = today
        )
        assertTrue("Historical July must have zero red highlights", highlightsJuly.isEmpty())
        assertTrue("October after reset must have zero red highlights", highlightsOct.isEmpty())
        assertFalse(ProlongedCycleEvaluator.isHistoricalCycleCompleted(sortedDescIndex = 0))
        assertTrue(ProlongedCycleEvaluator.isHistoricalCycleCompleted(sortedDescIndex = 1))
    }
}
