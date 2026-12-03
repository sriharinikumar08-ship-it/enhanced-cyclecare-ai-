package com.simats.enhancedcyclecareai

import android.app.Application
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.simats.enhancedcyclecareai.data.model.ActivityReminderFocus
import com.simats.enhancedcyclecareai.data.model.CycleRecord
import com.simats.enhancedcyclecareai.data.model.MealReminderSlot
import com.simats.enhancedcyclecareai.data.model.ReminderFrequency
import com.simats.enhancedcyclecareai.data.model.ReminderPreferences
import com.simats.enhancedcyclecareai.data.model.ReminderType
import com.simats.enhancedcyclecareai.data.repository.ReminderRepository
import com.simats.enhancedcyclecareai.notifications.NotificationDeepLinkRouter
import com.simats.enhancedcyclecareai.notifications.NotificationHelper
import com.simats.enhancedcyclecareai.notifications.ReminderBroadcastReceiver
import com.simats.enhancedcyclecareai.notifications.ReminderScheduler
import com.simats.enhancedcyclecareai.ui.screens.reminders.SmartRemindersViewModel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.util.Calendar

@RunWith(AndroidJUnit4::class)
class SmartRemindersInstrumentedTest {

    private lateinit var context: Context
    private lateinit var repo: ReminderRepository

    @Before
    fun setUp() {
        context = InstrumentationRegistry.getInstrumentation().targetContext
        repo = ReminderRepository.getInstance(context)
        clearTestUserPrefs(9001)
        clearTestUserPrefs(9002)
    }

    @After
    fun tearDown() {
        clearTestUserPrefs(9001)
        clearTestUserPrefs(9002)
        val activeConfig = repo.getSmartReminderConfig()
        ReminderScheduler.scheduleSmartAll(context, activeConfig, emptyList())
    }

    private fun clearTestUserPrefs(userId: Int) {
        val prefs = context.getSharedPreferences("cyclecare_reminder_prefs", Context.MODE_PRIVATE)
        val prefix = "user_${userId}_"
        val editor = prefs.edit()
        prefs.all.keys.filter { it.startsWith(prefix) }.forEach { editor.remove(it) }
        editor.apply()
    }

    private fun findPendingBroadcast(requestCode: Int, type: ReminderType): PendingIntent? {
        val intent = Intent(context, ReminderBroadcastReceiver::class.java).apply {
            action = ReminderScheduler.ACTION_TRIGGER_REMINDER
            putExtra(ReminderScheduler.EXTRA_REMINDER_TYPE, type.name)
            putExtra(ReminderScheduler.EXTRA_REQUEST_CODE, requestCode)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
    }

    @Test
    fun perUserIsolation_andLegacyPreservation_workAcrossRestarts() {
        repo.saveLocalPreferences(
            ReminderPreferences(
                userId = 9001,
                periodTrackingEnabled = false,
                symptomLoggingEnabled = true,
                dailyWellnessEnabled = true,
                upcomingPeriodEnabled = false,
                reminderHour = 19,
                reminderMinute = 15
            )
        )

        val migrated9001 = repo.getSmartReminderConfig(9001)
        assertFalse(migrated9001.itemFor(ReminderType.PERIOD_TRACKING).enabled)
        assertTrue(migrated9001.itemFor(ReminderType.SYMPTOM_LOGGING).enabled)
        assertTrue(migrated9001.itemFor(ReminderType.DAILY_WELLNESS).enabled)
        assertEquals(19, migrated9001.itemFor(ReminderType.PERIOD_TRACKING).hour)
        assertEquals(15, migrated9001.itemFor(ReminderType.PERIOD_TRACKING).minute)

        val custom9001 = migrated9001.copy(
            items = migrated9001.items.map {
                when (it.type) {
                    ReminderType.SLEEP_SCHEDULE -> it.copy(
                        enabled = true,
                        hour = 22,
                        minute = 45,
                        frequency = ReminderFrequency.SELECTED_DAYS,
                        selectedDaysOfWeek = listOf(Calendar.MONDAY, Calendar.WEDNESDAY, Calendar.FRIDAY)
                    )
                    ReminderType.WEEKLY_PROGRESS -> it.copy(
                        enabled = true,
                        hour = 10,
                        minute = 30,
                        frequency = ReminderFrequency.WEEKLY,
                        weeklyDayOfWeek = Calendar.SATURDAY
                    )
                    else -> it
                }
            },
            mealSchedules = migrated9001.mealSchedules.map {
                if (it.slot == MealReminderSlot.DINNER) it.copy(hour = 20, minute = 10, enabled = true) else it
            }
        )
        repo.saveSmartReminderConfig(custom9001)

        val config9002 = repo.getSmartReminderConfig(9002)
        assertTrue(config9002.itemFor(ReminderType.PERIOD_TRACKING).enabled)
        assertFalse(config9002.itemFor(ReminderType.SLEEP_SCHEDULE).enabled)
        assertEquals(19, config9002.mealFor(MealReminderSlot.DINNER).hour)
        assertEquals(30, config9002.mealFor(MealReminderSlot.DINNER).minute)

        val reloaded9001 = repo.getSmartReminderConfig(9001)
        val sleep = reloaded9001.itemFor(ReminderType.SLEEP_SCHEDULE)
        assertTrue(sleep.enabled)
        assertEquals(22, sleep.hour)
        assertEquals(45, sleep.minute)
        assertEquals(ReminderFrequency.SELECTED_DAYS, sleep.frequency)
        assertEquals(listOf(Calendar.MONDAY, Calendar.WEDNESDAY, Calendar.FRIDAY), sleep.selectedDaysOfWeek)

        val weekly = reloaded9001.itemFor(ReminderType.WEEKLY_PROGRESS)
        assertEquals(Calendar.SATURDAY, weekly.weeklyDayOfWeek)
        assertEquals(20, reloaded9001.mealFor(MealReminderSlot.DINNER).hour)
        assertEquals(10, reloaded9001.mealFor(MealReminderSlot.DINNER).minute)
    }

    @Test
    fun schedulingAndCancellingReminders_createsAndCancelsPendingIntentsCleanly() {
        var config = repo.getSmartReminderConfig(9001).copy(
            useSeparateActivityTimes = true,
            items = repo.getSmartReminderConfig(9001).items.map {
                it.copy(enabled = true)
            }
        )
        val cycles = listOf(
            CycleRecord(1, 9001, "2026-10-01", "2026-10-05", null, null),
            CycleRecord(2, 9001, "2026-10-29", "2026-11-02", null, null)
        )
        ReminderScheduler.scheduleSmartAll(context, config, cycles)

        assertNotNull(findPendingBroadcast(ReminderType.PERIOD_TRACKING.requestCode, ReminderType.PERIOD_TRACKING))
        assertNotNull(findPendingBroadcast(ReminderType.HYDRATION.requestCode, ReminderType.HYDRATION))
        assertNotNull(findPendingBroadcast(ReminderType.SLEEP_SCHEDULE.requestCode, ReminderType.SLEEP_SCHEDULE))
        assertNotNull(findPendingBroadcast(ReminderType.STRESS_RELIEF.requestCode, ReminderType.STRESS_RELIEF))
        assertNotNull(findPendingBroadcast(ReminderType.WEEKLY_PROGRESS.requestCode, ReminderType.WEEKLY_PROGRESS))
        assertNotNull(findPendingBroadcast(MealReminderSlot.BREAKFAST.requestCode, ReminderType.NUTRITION_MEAL))
        assertNotNull(findPendingBroadcast(ActivityReminderFocus.WALKING.requestCode, ReminderType.PCOS_PHYSICAL_ACTIVITY))

        config = config.copy(
            items = config.items.map {
                if (it.type in setOf(
                        ReminderType.HYDRATION,
                        ReminderType.SLEEP_SCHEDULE,
                        ReminderType.STRESS_RELIEF,
                        ReminderType.NUTRITION_MEAL,
                        ReminderType.PCOS_PHYSICAL_ACTIVITY
                    )
                ) it.copy(enabled = false) else it
            }
        )
        ReminderScheduler.scheduleSmartAll(context, config, cycles)

        assertNull(findPendingBroadcast(ReminderType.HYDRATION.requestCode, ReminderType.HYDRATION))
        assertNull(findPendingBroadcast(ReminderType.SLEEP_SCHEDULE.requestCode, ReminderType.SLEEP_SCHEDULE))
        assertNull(findPendingBroadcast(ReminderType.STRESS_RELIEF.requestCode, ReminderType.STRESS_RELIEF))
        assertNull(findPendingBroadcast(MealReminderSlot.BREAKFAST.requestCode, ReminderType.NUTRITION_MEAL))
        assertNull(findPendingBroadcast(ActivityReminderFocus.WALKING.requestCode, ReminderType.PCOS_PHYSICAL_ACTIVITY))
    }

    @Test
    fun duplicateNotifications_andUpcomingPeriodRepeat_arePrevented() {
        val now = System.currentTimeMillis()
        assertTrue(
            repo.canDispatchNotification(
                userId = 9001,
                slotKey = "HYDRATION",
                dateKey = "2026-12-02",
                nowMillis = now,
                type = ReminderType.HYDRATION
            )
        )
        repo.markNotificationDispatched(
            userId = 9001,
            slotKey = "HYDRATION",
            dateKey = "2026-12-02",
            nowMillis = now,
            type = ReminderType.HYDRATION
        )
        assertFalse(
            repo.canDispatchNotification(
                userId = 9001,
                slotKey = "HYDRATION",
                dateKey = "2026-12-02",
                nowMillis = now + 1000L,
                type = ReminderType.HYDRATION
            )
        )

        assertTrue(
            repo.canDispatchNotification(
                userId = 9001,
                slotKey = ReminderType.UPCOMING_PERIOD.name,
                dateKey = "2026-12-28",
                nowMillis = now,
                type = ReminderType.UPCOMING_PERIOD,
                predictionNextDate = "2026-12-30"
            )
        )
        repo.markNotificationDispatched(
            userId = 9001,
            slotKey = ReminderType.UPCOMING_PERIOD.name,
            dateKey = "2026-12-28",
            nowMillis = now,
            type = ReminderType.UPCOMING_PERIOD,
            predictionNextDate = "2026-12-30"
        )
        assertFalse(
            repo.canDispatchNotification(
                userId = 9001,
                slotKey = ReminderType.UPCOMING_PERIOD.name,
                dateKey = "2026-12-29",
                nowMillis = now + 86_400_000L,
                type = ReminderType.UPCOMING_PERIOD,
                predictionNextDate = "2026-12-30"
            )
        )
    }

    @Test
    fun notificationTapIntent_routesToExpectedScreenAndFocus() {
        NotificationDeepLinkRouter.consume()
        val intent = Intent().apply {
            putExtra(NotificationHelper.EXTRA_NAVIGATE_TO, "ExerciseGuidance")
            putExtra(NotificationHelper.EXTRA_NAVIGATE_FOCUS, "BREATHING")
        }
        NotificationDeepLinkRouter.emitFromIntent(intent)
        val link = NotificationDeepLinkRouter.pendingLink.value
        assertNotNull(link)
        assertEquals("ExerciseGuidance", link?.route)
        assertEquals("BREATHING", link?.focus)
        NotificationDeepLinkRouter.consume()
        assertNull(NotificationDeepLinkRouter.pendingLink.value)
    }

    @Test
    fun smartRemindersViewModel_andBroadcastReceiver_handleAllTenRemindersEndToEnd() {
        val app = context.applicationContext as Application
        lateinit var viewModel: SmartRemindersViewModel
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            viewModel = SmartRemindersViewModel(app)

            // Toggle & customize all new + existing reminder types via ViewModel
            viewModel.toggleReminder(ReminderType.PCOS_PHYSICAL_ACTIVITY, true)
            viewModel.toggleUseSeparateActivityTimes(true)
            viewModel.updateActivityFocusTime(ActivityReminderFocus.YOGA_STRETCHING, 6, 45)
            viewModel.toggleReminder(ReminderType.NUTRITION_MEAL, true)
            viewModel.updateMealSlotTime(MealReminderSlot.BREAKFAST, 8, 15)
            viewModel.toggleReminder(ReminderType.STRESS_RELIEF, true)
            viewModel.updateReminderSchedule(
                type = ReminderType.STRESS_RELIEF,
                hour = 15,
                minute = 30,
                frequency = ReminderFrequency.SELECTED_DAYS,
                selectedDaysOfWeek = listOf(Calendar.TUESDAY, Calendar.THURSDAY),
                weeklyDayOfWeek = Calendar.SUNDAY
            )
            viewModel.toggleReminder(ReminderType.WEEKLY_PROGRESS, true)
            viewModel.toggleReminder(ReminderType.SLEEP_SCHEDULE, true)
            viewModel.updateReminderSchedule(
                type = ReminderType.SLEEP_SCHEDULE,
                hour = 22,
                minute = 15,
                frequency = ReminderFrequency.DAILY,
                selectedDaysOfWeek = listOf(Calendar.MONDAY),
                weeklyDayOfWeek = Calendar.SUNDAY
            )
        }

        val stateConfig = viewModel.uiState.value.config
        assertTrue(stateConfig.useSeparateActivityTimes)
        assertEquals(6, stateConfig.activityFor(ActivityReminderFocus.YOGA_STRETCHING).hour)
        assertEquals(45, stateConfig.activityFor(ActivityReminderFocus.YOGA_STRETCHING).minute)
        assertEquals(8, stateConfig.mealFor(MealReminderSlot.BREAKFAST).hour)
        assertEquals(15, stateConfig.mealFor(MealReminderSlot.BREAKFAST).minute)
        assertEquals(22, stateConfig.itemFor(ReminderType.SLEEP_SCHEDULE).hour)

        // Verify alarms scheduled for new reminders, and disabling cancels cleanly
        assertNotNull(findPendingBroadcast(ActivityReminderFocus.YOGA_STRETCHING.requestCode, ReminderType.PCOS_PHYSICAL_ACTIVITY))
        assertNotNull(findPendingBroadcast(MealReminderSlot.BREAKFAST.requestCode, ReminderType.NUTRITION_MEAL))
        assertNotNull(findPendingBroadcast(ReminderType.STRESS_RELIEF.requestCode, ReminderType.STRESS_RELIEF))
        assertNotNull(findPendingBroadcast(ReminderType.SLEEP_SCHEDULE.requestCode, ReminderType.SLEEP_SCHEDULE))

        // Disabled reminder received by BroadcastReceiver must cancel instead of firing
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            viewModel.toggleReminder(ReminderType.SLEEP_SCHEDULE, false)
        }
        assertNull(findPendingBroadcast(ReminderType.SLEEP_SCHEDULE.requestCode, ReminderType.SLEEP_SCHEDULE))

        val receiver = ReminderBroadcastReceiver()
        val disabledIntent = Intent(context, ReminderBroadcastReceiver::class.java).apply {
            action = ReminderScheduler.ACTION_TRIGGER_REMINDER
            putExtra(ReminderScheduler.EXTRA_REMINDER_TYPE, ReminderType.SLEEP_SCHEDULE.name)
            putExtra(ReminderScheduler.EXTRA_REQUEST_CODE, ReminderType.SLEEP_SCHEDULE.requestCode)
        }
        receiver.onReceive(context, disabledIntent)
        assertNull(findPendingBroadcast(ReminderType.SLEEP_SCHEDULE.requestCode, ReminderType.SLEEP_SCHEDULE))
    }
}
