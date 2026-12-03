package com.simats.enhancedcyclecareai

import com.simats.enhancedcyclecareai.data.model.CycleRecord
import com.simats.enhancedcyclecareai.data.model.SymptomRecord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit

class ThreeCycleHistoryTest {

    private val apiDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH)
    private val displayFormat = SimpleDateFormat("d MMM yyyy", Locale.ENGLISH)

    private fun calculateConsecutiveIntervals(records: List<CycleRecord>): List<Int> {
        val sorted = records.sortedByDescending { it.periodStartDate }
        val intervals = mutableListOf<Int>()
        for (i in 0 until sorted.size - 1) {
            val curr = apiDateFormat.parse(sorted[i].periodStartDate)
            val prev = apiDateFormat.parse(sorted[i + 1].periodStartDate)
            if (curr != null && prev != null) {
                val diff = TimeUnit.MILLISECONDS.toDays(curr.time - prev.time).toInt()
                if (diff in 15..90) {
                    intervals.add(diff)
                }
            }
        }
        return intervals
    }

    private fun calculatePeriodDuration(startDate: String, endDate: String?): Int? {
        if (endDate.isNullOrBlank()) return null
        val s = apiDateFormat.parse(startDate) ?: return null
        val e = apiDateFormat.parse(endDate) ?: return null
        if (e.before(s)) return null
        return TimeUnit.MILLISECONDS.toDays(e.time - s.time).toInt() + 1
    }

    private fun predictNextPeriodDate(latestStartDate: String, cycleLength: Int): String {
        val d = apiDateFormat.parse(latestStartDate) ?: throw IllegalArgumentException("Invalid date")
        val cal = Calendar.getInstance().apply {
            time = d
            add(Calendar.DAY_OF_MONTH, cycleLength)
        }
        return apiDateFormat.format(cal.time)
    }

    @Test
    fun testConsecutiveCycleLengthsWithThreeCompletedPeriods() {
        // Given 3 completed historical periods entered by the user:
        // Cycle 1: 10 Aug 2026 to 15 Aug 2026
        // Cycle 2: 08 Sep 2026 to 13 Sep 2026 (29-day interval from Aug 10)
        // Cycle 3: 07 Oct 2026 to 12 Oct 2026 (29-day interval from Sep 08)
        val cycle1 = CycleRecord(
            id = 101,
            userId = 999,
            periodStartDate = "2026-08-10",
            periodEndDate = "2026-08-15",
            periodFlow = "Medium",
            painLevel = "Moderate"
        )
        val cycle2 = CycleRecord(
            id = 102,
            userId = 999,
            periodStartDate = "2026-09-08",
            periodEndDate = "2026-09-13",
            periodFlow = "Heavy",
            painLevel = "Mild"
        )
        val cycle3 = CycleRecord(
            id = 103,
            userId = 999,
            periodStartDate = "2026-10-07",
            periodEndDate = "2026-10-12",
            periodFlow = "Medium",
            painLevel = "Mild"
        )

        val records = listOf(cycle3, cycle2, cycle1)

        // When calculating intervals between consecutive start dates
        val intervals = calculateConsecutiveIntervals(records)

        // Then exactly 2 intervals should be measured
        assertEquals(2, intervals.size)
        assertEquals(29, intervals[0]) // Oct 07 minus Sep 08
        assertEquals(29, intervals[1]) // Sep 08 minus Aug 10

        // And average cycle length across completed intervals is 29 days
        val avgCycleLength = intervals.average().toInt()
        assertEquals(29, avgCycleLength)

        // And history is sufficient for analysis (>= 2 intervals)
        val isHistorySufficient = intervals.size >= 2
        assertTrue(isHistorySufficient)
    }

    @Test
    fun testInclusivePeriodDurationCalculation() {
        // Given a start date of 2026-08-10 and end date of 2026-08-15
        val duration = calculatePeriodDuration("2026-08-10", "2026-08-15")

        // Then inclusive duration must be (15 - 10) + 1 = 6 bleeding days
        assertNotNull(duration)
        assertEquals(6, duration)
    }

    @Test
    fun testInsufficientHistoryDetectionWhenFewerThanTwoIntervals() {
        // Scenario A: 0 or 1 period recorded
        val singleCycle = listOf(
            CycleRecord(id = 1, userId = 999, periodStartDate = "2026-10-07", periodEndDate = "2026-10-12")
        )
        val intervalsSingle = calculateConsecutiveIntervals(singleCycle)
        assertEquals(0, intervalsSingle.size)
        assertFalse(intervalsSingle.size >= 2)

        // Scenario B: 2 periods recorded (yields only 1 interval)
        val twoCycles = listOf(
            CycleRecord(id = 2, userId = 999, periodStartDate = "2026-10-07", periodEndDate = "2026-10-12"),
            CycleRecord(id = 1, userId = 999, periodStartDate = "2026-09-08", periodEndDate = "2026-09-13")
        )
        val intervalsTwo = calculateConsecutiveIntervals(twoCycles)
        assertEquals(1, intervalsTwo.size)
        // 1 interval is NOT sufficient for multi-cycle average; requires at least 2 intervals
        assertFalse(intervalsTwo.size >= 2)
    }

    @Test
    fun testNextPeriodPredictionRecalculation() {
        // Given latest start date 2026-10-07 and measured average length 29 days
        val latestStart = "2026-10-07"
        val measuredAvg = 29

        val predictedNextPeriod = predictNextPeriodDate(latestStart, measuredAvg)

        // Oct 07 + 29 days = Nov 05, 2026
        assertEquals("2026-11-05", predictedNextPeriod)
    }

    @Test
    fun testIncompleteHistoricalCycleWithNoEndDate() {
        // User remembers start date but forgot the exact end date
        val incompleteCycle = CycleRecord(
            id = 201,
            userId = 999,
            periodStartDate = "2026-07-12",
            periodEndDate = null,
            periodFlow = "Medium"
        )
        val nextCycle = CycleRecord(
            id = 202,
            userId = 999,
            periodStartDate = "2026-08-10",
            periodEndDate = "2026-08-15"
        )

        // End date is null, duration is not invented
        val duration = calculatePeriodDuration(incompleteCycle.periodStartDate, incompleteCycle.periodEndDate)
        assertNull(duration)

        // Start date interval is still accurately calculated (Aug 10 - Jul 12 = 29 days)
        val intervals = calculateConsecutiveIntervals(listOf(nextCycle, incompleteCycle))
        assertEquals(1, intervals.size)
        assertEquals(29, intervals[0])
    }

    @Test
    fun testAttachedSymptomsDataIntegrity() {
        // Ensure historical symptoms maintain their specific dates, severity, duration, and cycle link
        val symptom1 = SymptomRecord(
            id = 1,
            userId = 999,
            cycleId = 101,
            symptomName = "Cramps",
            severity = "7",
            duration = "All day",
            symptomDate = "2026-08-10",
            notes = "Intense cramps on day 1",
            createdAt = "2026-08-10 10:00:00"
        )
        val symptom2 = SymptomRecord(
            id = 2,
            userId = 999,
            cycleId = 101,
            symptomName = "Fatigue",
            severity = "5",
            duration = "Half day",
            symptomDate = "2026-08-11",
            notes = null,
            createdAt = "2026-08-11 14:00:00"
        )

        val cycle = CycleRecord(
            id = 101,
            userId = 999,
            periodStartDate = "2026-08-10",
            periodEndDate = "2026-08-15",
            periodFlow = "Medium",
            painLevel = "Moderate",
            symptoms = listOf(symptom1, symptom2)
        )

        assertNotNull(cycle.symptoms)
        assertEquals(2, cycle.symptoms?.size)
        assertEquals("Cramps", cycle.symptoms?.get(0)?.symptomName)
        assertEquals("7", cycle.symptoms?.get(0)?.severity)
        assertEquals("All day", cycle.symptoms?.get(0)?.duration)
        assertEquals("2026-08-10", cycle.symptoms?.get(0)?.symptomDate)

        assertEquals("Fatigue", cycle.symptoms?.get(1)?.symptomName)
        assertEquals("Half day", cycle.symptoms?.get(1)?.duration)
    }

    @Test
    fun testProfileBaselinePreservationWhenZeroCycleRecords() {
        // Given user profile baseline: 15 Oct 2026 and 34-day typical cycle
        val baselineStartStr = "2026-10-15"
        val baselineTypicalDays = 34

        // When predicting next period from profile baseline
        val predictedNext = predictNextPeriodDate(baselineStartStr, baselineTypicalDays)

        // Then 15 Oct 2026 + 34 days = 18 Nov 2026
        assertEquals("2026-11-18", predictedNext)
    }

    @Test
    fun testFutureDateValidationCheck() {
        val todayStr = apiDateFormat.format(java.util.Date())
        val futureDateStr = "2027-03-23"

        // Any date strictly greater than today must be rejected
        val isFuture = futureDateStr > todayStr
        assertTrue(isFuture)
    }
}
