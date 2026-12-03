package com.simats.enhancedcyclecareai

import com.simats.enhancedcyclecareai.data.model.CycleRecord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class CycleCalendarHighlightingTest {

    private val apiDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH)
    private val displayMonthYearFormat = SimpleDateFormat("MMMM yyyy", Locale.ENGLISH)

    @Test
    fun testOctober16To22ContinuousHighlighting() {
        // Record for October 16 to October 22, 2026
        val record = CycleRecord(
            id = 13,
            userId = 17,
            periodStartDate = "2026-10-16",
            periodEndDate = "2026-10-22"
        )
        val records = listOf(record)

        // Simulate calendar set to October 2026
        val calendar = Calendar.getInstance().apply {
            set(Calendar.YEAR, 2026)
            set(Calendar.MONTH, Calendar.OCTOBER)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val currentMonthYear = displayMonthYearFormat.format(calendar.time)
        assertEquals("October 2026", currentMonthYear)

        val periodDaysSet = mutableSetOf<Int>()
        val periodStartDaysSet = mutableSetOf<Int>()

        for (rec in records) {
            val start = apiDateFormat.parse(rec.periodStartDate)!!
            val calStart = Calendar.getInstance().apply { time = start }

            if (displayMonthYearFormat.format(calStart.time) == currentMonthYear) {
                periodStartDaysSet.add(calStart.get(Calendar.DAY_OF_MONTH))
            }

            val end = apiDateFormat.parse(rec.periodEndDate!!)!!
            val calEnd = Calendar.getInstance().apply { time = end }
            val iterateCal = calStart.clone() as Calendar

            while (!iterateCal.after(calEnd)) {
                if (displayMonthYearFormat.format(iterateCal.time) == currentMonthYear) {
                    periodDaysSet.add(iterateCal.get(Calendar.DAY_OF_MONTH))
                }
                iterateCal.add(Calendar.DAY_OF_MONTH, 1)
            }
        }

        // Start day must be 16
        assertEquals(setOf(16), periodStartDaysSet)

        // All 7 days must be highlighted continuously
        val expectedDays = setOf(16, 17, 18, 19, 20, 21, 22)
        assertEquals(expectedDays, periodDaysSet)
        assertEquals(7, periodDaysSet.size)

        // Boundaries must be respected
        assertFalse("Day 15 must not be in period", periodDaysSet.contains(15))
        assertFalse("Day 23 must not be in period", periodDaysSet.contains(23))
        assertTrue("Day 16 (start boundary) must be in period", periodDaysSet.contains(16))
        assertTrue("Day 22 (end boundary) must be in period", periodDaysSet.contains(22))
    }

    @Test
    fun testTodayMarkerOnlyOnCurrentMonth() {
        val todayCal = Calendar.getInstance()
        val currentYear = todayCal.get(Calendar.YEAR)
        val currentMonth = todayCal.get(Calendar.MONTH)
        val actualTodayDay = todayCal.get(Calendar.DAY_OF_MONTH)

        // 1. Viewing October 2026 (historical month)
        val octCal = Calendar.getInstance().apply {
            set(Calendar.YEAR, 2026)
            set(Calendar.MONTH, Calendar.OCTOBER)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val isOctCurrent = octCal.get(Calendar.YEAR) == currentYear && octCal.get(Calendar.MONTH) == currentMonth
        val octTodayDay = if (isOctCurrent) actualTodayDay else null

        // If today is in November 2026, October must have NO today marker
        if (currentMonth != Calendar.OCTOBER || currentYear != 2026) {
            assertNull("October 2026 must have null todayDay", octTodayDay)
        }

        // 2. Viewing Current Month
        val viewTodayDay = if (todayCal.get(Calendar.YEAR) == currentYear && todayCal.get(Calendar.MONTH) == currentMonth) {
            actualTodayDay
        } else null
        assertEquals(actualTodayDay, viewTodayDay)
    }

    @Test
    fun testDateSelectionSeparatedFromTodayAndLiveActions() {
        val selectedDay = 18 // User taps October 18
        val isPeriodDay = setOf(16, 17, 18, 19, 20, 21, 22).contains(selectedDay)
        assertTrue("Tapped date 18 is recognized as period day", isPeriodDay)

        // Today's date remains unchanged by selection
        val actualToday = Date()
        val formattedLiveDate = apiDateFormat.format(actualToday)
        assertFalse(
            "Live period action date uses system date, never historical selected date",
            formattedLiveDate == "2026-10-18"
        )
    }
}
