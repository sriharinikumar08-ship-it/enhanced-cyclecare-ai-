package com.simats.enhancedcyclecareai

import com.simats.enhancedcyclecareai.ui.screens.dashboard.HomeViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class HomeDashboardDateCalculationTest {

    private val apiDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH)

    @Test
    fun testEstimatedNextPeriodWith34DayCycleLength() {
        val viewModel = HomeViewModel()

        // Profile baseline: Period started 15 October 2026, cycle length 34 days
        val startDateStr = "2026-10-15"
        val cycleLengthDays = 34
        val periodLengthDays = 7

        // On 2026-11-23 (Cycle Day 40)
        val testToday = apiDateFormat.parse("2026-11-23")!!

        viewModel.computeAndSetCycleInfo(
            startDateStr = startDateStr,
            periodLengthDays = periodLengthDays,
            cycleLengthDays = cycleLengthDays,
            actualEndDateStr = null,
            referenceDate = testToday
        )

        // Verify last period range is 15-21 Oct
        assertEquals("15-21 Oct", viewModel.lastPeriodText.value)

        // Verify cycle day is 40 (17 days in Oct + 23 days in Nov = 40)
        assertEquals(40, viewModel.cycleDay.value)

        // Verify next period starts on 18 Nov (15 Oct + 34 days = 18 Nov)
        // AND verify it does NOT show 12 Nov (which is the erroneous 28-day calculation)
        assertTrue("Next period must contain 18 Nov", viewModel.nextPeriodText.value.contains("18 Nov"))
        assertNotEquals("Must not use 28-day 12 Nov calculation", "12 Nov · today", viewModel.nextPeriodText.value)

        // Verify that because 18 Nov has passed relative to 23 Nov, it shows overdue instead of misleading 'today'
        assertEquals("18 Nov · 5 days overdue", viewModel.nextPeriodText.value)
    }

    @Test
    fun testEstimatedNextPeriodWhenDateIsToday() {
        val viewModel = HomeViewModel()

        val startDateStr = "2026-10-15"
        val cycleLengthDays = 34
        val periodLengthDays = 7

        // Reference date is exactly the estimated next period date (18 Nov 2026)
        val testToday = apiDateFormat.parse("2026-11-18")!!

        viewModel.computeAndSetCycleInfo(
            startDateStr = startDateStr,
            periodLengthDays = periodLengthDays,
            cycleLengthDays = cycleLengthDays,
            actualEndDateStr = null,
            referenceDate = testToday
        )

        assertEquals("18 Nov · today", viewModel.nextPeriodText.value)
    }

    @Test
    fun testEstimatedNextPeriodWhenDateIsInFuture() {
        val viewModel = HomeViewModel()

        val startDateStr = "2026-10-15"
        val cycleLengthDays = 34
        val periodLengthDays = 7

        // Reference date is 10 Nov 2026 (8 days before 18 Nov 2026)
        val testToday = apiDateFormat.parse("2026-11-10")!!

        viewModel.computeAndSetCycleInfo(
            startDateStr = startDateStr,
            periodLengthDays = periodLengthDays,
            cycleLengthDays = cycleLengthDays,
            actualEndDateStr = null,
            referenceDate = testToday
        )

        assertEquals("18 Nov · in 8 days", viewModel.nextPeriodText.value)
    }

    @Test
    fun testEstimatedNextPeriodWhenDateIsTomorrow() {
        val viewModel = HomeViewModel()

        val startDateStr = "2026-10-15"
        val cycleLengthDays = 34
        val periodLengthDays = 7

        // Reference date is 17 Nov 2026 (1 day before 18 Nov 2026)
        val testToday = apiDateFormat.parse("2026-11-17")!!

        viewModel.computeAndSetCycleInfo(
            startDateStr = startDateStr,
            periodLengthDays = periodLengthDays,
            cycleLengthDays = cycleLengthDays,
            actualEndDateStr = null,
            referenceDate = testToday
        )

        assertEquals("18 Nov · tomorrow", viewModel.nextPeriodText.value)
    }

    @Test
    fun testEstimatedNextPeriodWithCustomCycleLength30Days() {
        val viewModel = HomeViewModel()

        // 15 Oct + 30 days = 14 Nov
        val startDateStr = "2026-10-15"
        val cycleLengthDays = 30
        val periodLengthDays = 5

        val testToday = apiDateFormat.parse("2026-11-10")!!

        viewModel.computeAndSetCycleInfo(
            startDateStr = startDateStr,
            periodLengthDays = periodLengthDays,
            cycleLengthDays = cycleLengthDays,
            actualEndDateStr = null,
            referenceDate = testToday
        )

        assertEquals("15-19 Oct", viewModel.lastPeriodText.value)
        assertEquals("14 Nov · in 4 days", viewModel.nextPeriodText.value)
    }

    @Test
    fun testDateStringParsingSupport() {
        val viewModel = HomeViewModel()

        // Test with human readable date format "15 October 2026"
        val startDateStr = "15 October 2026"
        val cycleLengthDays = 34
        val periodLengthDays = 7
        val testToday = apiDateFormat.parse("2026-11-18")!!

        viewModel.computeAndSetCycleInfo(
            startDateStr = startDateStr,
            periodLengthDays = periodLengthDays,
            cycleLengthDays = cycleLengthDays,
            actualEndDateStr = null,
            referenceDate = testToday
        )

        assertEquals("18 Nov · today", viewModel.nextPeriodText.value)
    }
}
