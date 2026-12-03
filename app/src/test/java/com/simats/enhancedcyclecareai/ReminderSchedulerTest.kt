package com.simats.enhancedcyclecareai

import com.google.gson.Gson
import com.simats.enhancedcyclecareai.data.model.ActivityReminderFocus
import com.simats.enhancedcyclecareai.data.model.CycleRecord
import com.simats.enhancedcyclecareai.data.model.EstimatedPeriodPrediction
import com.simats.enhancedcyclecareai.data.model.MealReminderSlot
import com.simats.enhancedcyclecareai.data.model.ReminderCategory
import com.simats.enhancedcyclecareai.data.model.ReminderFrequency
import com.simats.enhancedcyclecareai.data.model.ReminderPreferences
import com.simats.enhancedcyclecareai.data.model.ReminderType
import com.simats.enhancedcyclecareai.data.model.SmartReminderConfig
import com.simats.enhancedcyclecareai.notifications.ReminderScheduler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class ReminderSchedulerTest {

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH)

    @Test
    fun calculateEstimatedUpcomingPeriod_insufficientData_returnsInsufficient() {
        val singleCycle = listOf(
            CycleRecord(id = 1, userId = 10, periodStartDate = "2026-10-01", periodEndDate = "2026-10-05", createdAt = null, updatedAt = null)
        )
        val result = ReminderScheduler.calculateEstimatedUpcomingPeriod(singleCycle)
        assertTrue(result is EstimatedPeriodPrediction.InsufficientData)
        val insufficient = result as EstimatedPeriodPrediction.InsufficientData
        assertEquals(1, insufficient.recordedCyclesCount)
    }

    @Test
    fun calculateEstimatedUpcomingPeriod_emptyList_returnsInsufficient() {
        val result = ReminderScheduler.calculateEstimatedUpcomingPeriod(emptyList())
        assertTrue(result is EstimatedPeriodPrediction.InsufficientData)
    }

    @Test
    fun calculateEstimatedUpcomingPeriod_sufficientData_computesCorrectInterval() {
        val refDate = dateFormat.parse("2026-11-01")!!
        val cycles = listOf(
            CycleRecord(id = 1, userId = 10, periodStartDate = "2026-09-01", periodEndDate = "2026-09-05", createdAt = null, updatedAt = null),
            CycleRecord(id = 2, userId = 10, periodStartDate = "2026-09-29", periodEndDate = "2026-10-03", createdAt = null, updatedAt = null),
            CycleRecord(id = 3, userId = 10, periodStartDate = "2026-10-27", periodEndDate = "2026-10-31", createdAt = null, updatedAt = null)
        )
        val result = ReminderScheduler.calculateEstimatedUpcomingPeriod(cycles, refDate)
        assertTrue(result is EstimatedPeriodPrediction.PredictionAvailable)
        val available = result as EstimatedPeriodPrediction.PredictionAvailable
        assertEquals(28, available.averageCycleDays)
        assertEquals(3, available.cyclesAnalyzedCount)
        assertEquals("2026-11-24", available.estimatedNextStartDate)
        assertEquals("2026-11-22", available.estimatedReminderDate)
        assertTrue(available.disclaimer.contains("estimate", ignoreCase = true))
        assertFalse(available.disclaimer.contains("guaranteed", ignoreCase = true))
    }

    @Test
    fun reminderPreferences_defaults_areSensible() {
        val prefs = ReminderPreferences(userId = 5)
        assertEquals(5, prefs.userId)
        assertTrue(prefs.periodTrackingEnabled)
        assertTrue(prefs.symptomLoggingEnabled)
        assertFalse(prefs.dailyWellnessEnabled)
        assertTrue(prefs.upcomingPeriodEnabled)
        assertEquals(20, prefs.reminderHour)
        assertEquals(0, prefs.reminderMinute)
    }

    @Test
    fun reminderType_andSubSlotRequestCodes_areAllDistinct() {
        val allCodes = ReminderType.entries.map { it.requestCode } +
            MealReminderSlot.entries.map { it.requestCode } +
            ActivityReminderFocus.entries.map { it.requestCode }
        assertEquals(allCodes.distinct().size, allCodes.size)
        assertEquals(10, ReminderType.entries.size)
    }

    @Test
    fun smartReminderGroups_andNavigationRoutes_matchSpecification() {
        val menstrual = ReminderType.entries.filter { it.category == ReminderCategory.MENSTRUAL_HEALTH }
        val wellness = ReminderType.entries.filter { it.category == ReminderCategory.DAILY_WELLNESS }
        val pcos = ReminderType.entries.filter { it.category == ReminderCategory.PCOS_CARE }
        val progress = ReminderType.entries.filter { it.category == ReminderCategory.HEALTH_PROGRESS }

        assertEquals(3, menstrual.size)
        assertEquals(3, wellness.size)
        assertEquals(3, pcos.size)
        assertEquals(1, progress.size)

        assertTrue(ReminderType.SLEEP_SCHEDULE.isOptional)
        assertEquals("ExerciseGuidance", ReminderType.PCOS_PHYSICAL_ACTIVITY.targetRoute)
        assertEquals("TODAY", ReminderType.PCOS_PHYSICAL_ACTIVITY.targetFocus)
        assertEquals("ExerciseGuidance", ReminderType.STRESS_RELIEF.targetRoute)
        assertEquals("BREATHING", ReminderType.STRESS_RELIEF.targetFocus)
        assertEquals("PersonalizedMeal", ReminderType.NUTRITION_MEAL.targetRoute)
        assertEquals("ProgressDashboard", ReminderType.WEEKLY_PROGRESS.targetRoute)
    }

    @Test
    fun smartReminderConfig_preservesLegacyPreferences_andIndividualSlots() {
        val legacy = ReminderPreferences(
            userId = 17,
            periodTrackingEnabled = false,
            symptomLoggingEnabled = true,
            dailyWellnessEnabled = true,
            upcomingPeriodEnabled = false,
            reminderHour = 19,
            reminderMinute = 45
        )
        val config = SmartReminderConfig.fromLegacyPreferences(legacy)
        assertEquals(17, config.userId)
        assertFalse(config.itemFor(ReminderType.PERIOD_TRACKING).enabled)
        assertTrue(config.itemFor(ReminderType.SYMPTOM_LOGGING).enabled)
        assertTrue(config.itemFor(ReminderType.DAILY_WELLNESS).enabled)
        assertFalse(config.itemFor(ReminderType.UPCOMING_PERIOD).enabled)
        assertEquals(19, config.itemFor(ReminderType.PERIOD_TRACKING).hour)
        assertEquals(45, config.itemFor(ReminderType.PERIOD_TRACKING).minute)
        assertFalse(config.itemFor(ReminderType.SLEEP_SCHEDULE).enabled)
        assertEquals(4, config.mealSchedules.size)
        assertEquals(4, config.activityFocusSchedules.size)
    }

    @Test
    fun smartReminderConfig_jsonRoundTrip_preservesCustomTimesAndUserId() {
        val base = SmartReminderConfig(userId = 42).normalized()
        val updatedMeals = base.mealSchedules.map {
            if (it.slot == MealReminderSlot.LUNCH) it.copy(hour = 13, minute = 30, enabled = true) else it
        }
        val custom = base.copy(
            mealSchedules = updatedMeals,
            useSeparateActivityTimes = true,
            lastUpcomingNotifiedPredictionDate = "2026-12-30"
        )
        val json = Gson().toJson(custom)
        val restored = Gson().fromJson(json, SmartReminderConfig::class.java).normalized()
        assertEquals(42, restored.userId)
        assertTrue(restored.useSeparateActivityTimes)
        assertEquals("2026-12-30", restored.lastUpcomingNotifiedPredictionDate)
        val lunch = restored.mealFor(MealReminderSlot.LUNCH)
        assertEquals(13, lunch.hour)
        assertEquals(30, lunch.minute)
    }

    @Test
    fun computeNextTriggerMillis_respectsDailySelectedDaysWeeklyAndOneTime() {
        val monMorning = Calendar.getInstance().apply {
            set(2026, Calendar.NOVEMBER, 30, 9, 0, 0) // Monday 09:00
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        // Daily: 08:30 already passed on Monday -> Tuesday 08:30
        val dailyNext = ReminderScheduler.computeNextTriggerMillis(
            hour = 8,
            minute = 30,
            frequency = ReminderFrequency.DAILY,
            nowMillis = monMorning
        )
        assertNotNull(dailyNext)
        val dailyCal = Calendar.getInstance().apply { timeInMillis = dailyNext!! }
        assertEquals(Calendar.TUESDAY, dailyCal.get(Calendar.DAY_OF_WEEK))
        assertEquals(8, dailyCal.get(Calendar.HOUR_OF_DAY))
        assertEquals(30, dailyCal.get(Calendar.MINUTE))

        // Weekly Sunday 09:00 from Monday -> 6 days later on Sunday
        val weeklyNext = ReminderScheduler.computeNextTriggerMillis(
            hour = 9,
            minute = 0,
            frequency = ReminderFrequency.WEEKLY,
            weeklyDayOfWeek = Calendar.SUNDAY,
            nowMillis = monMorning
        )
        assertNotNull(weeklyNext)
        val weeklyCal = Calendar.getInstance().apply { timeInMillis = weeklyNext!! }
        assertEquals(Calendar.SUNDAY, weeklyCal.get(Calendar.DAY_OF_WEEK))

        // Selected days (Wed + Fri) from Monday -> Wednesday
        val selectedNext = ReminderScheduler.computeNextTriggerMillis(
            hour = 18,
            minute = 0,
            frequency = ReminderFrequency.SELECTED_DAYS,
            selectedDaysOfWeek = listOf(Calendar.WEDNESDAY, Calendar.FRIDAY),
            nowMillis = monMorning
        )
        assertNotNull(selectedNext)
        val selectedCal = Calendar.getInstance().apply { timeInMillis = selectedNext!! }
        assertEquals(Calendar.WEDNESDAY, selectedCal.get(Calendar.DAY_OF_WEEK))
    }

    @Test
    fun isAppropriateReminderHour_distinguishesSleepVsDaytime() {
        assertTrue(ReminderScheduler.isAppropriateReminderHour(ReminderType.NUTRITION_MEAL, 13))
        assertFalse(ReminderScheduler.isAppropriateReminderHour(ReminderType.NUTRITION_MEAL, 2))
        assertTrue(ReminderScheduler.isAppropriateReminderHour(ReminderType.SLEEP_SCHEDULE, 22))
        assertFalse(ReminderScheduler.isAppropriateReminderHour(ReminderType.SLEEP_SCHEDULE, 14))
    }
}
