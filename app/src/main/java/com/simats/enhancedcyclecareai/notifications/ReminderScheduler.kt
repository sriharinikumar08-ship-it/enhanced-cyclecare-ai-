package com.simats.enhancedcyclecareai.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.simats.enhancedcyclecareai.data.model.ActivityReminderFocus
import com.simats.enhancedcyclecareai.data.model.CycleRecord
import com.simats.enhancedcyclecareai.data.model.EstimatedPeriodPrediction
import com.simats.enhancedcyclecareai.data.model.MealReminderSlot
import com.simats.enhancedcyclecareai.data.model.ReminderFrequency
import com.simats.enhancedcyclecareai.data.model.ReminderItemConfig
import com.simats.enhancedcyclecareai.data.model.ReminderPreferences
import com.simats.enhancedcyclecareai.data.model.ReminderType
import com.simats.enhancedcyclecareai.data.model.SmartReminderConfig
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

object ReminderScheduler {

    const val ACTION_TRIGGER_REMINDER = "com.simats.enhancedcyclecareai.ACTION_TRIGGER_REMINDER"
    const val EXTRA_REMINDER_TYPE = "extra_reminder_type"
    const val EXTRA_REMINDER_TITLE = "extra_reminder_title"
    const val EXTRA_REMINDER_MESSAGE = "extra_reminder_message"
    const val EXTRA_SLOT_KEY = "extra_slot_key"
    const val EXTRA_REQUEST_CODE = "extra_request_code"
    const val EXTRA_TARGET_ROUTE = "extra_target_route"
    const val EXTRA_TARGET_FOCUS = "extra_target_focus"
    const val EXTRA_PREDICTION_DATE = "extra_prediction_date"

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH)

    fun calculateEstimatedUpcomingPeriod(
        cycles: List<CycleRecord>,
        referenceDate: Date = Date()
    ): EstimatedPeriodPrediction {
        val validCycles = cycles.mapNotNull { record ->
            parseDate(record.periodStartDate)?.let { date -> Pair(record, date) }
        }.sortedBy { it.second }

        if (validCycles.size < 2) {
            return EstimatedPeriodPrediction.InsufficientData(
                recordedCyclesCount = validCycles.size,
                reason = "At least 2 recorded cycles are needed to estimate your upcoming cycle window."
            )
        }

        val intervals = mutableListOf<Long>()
        for (i in 0 until validCycles.size - 1) {
            val start1 = validCycles[i].second
            val start2 = validCycles[i + 1].second
            val diffMs = start2.time - start1.time
            val days = TimeUnit.MILLISECONDS.toDays(diffMs)
            if (days in 15..60) {
                intervals.add(days)
            }
        }

        if (intervals.isEmpty()) {
            return EstimatedPeriodPrediction.InsufficientData(
                recordedCyclesCount = validCycles.size,
                reason = "Cycle intervals vary significantly or fall outside typical physiological ranges (15-60 days) to project an estimate safely."
            )
        }

        val averageCycleDays = intervals.average().roundToInt()
        val latestCycleStart = validCycles.last().second

        val nextCal = Calendar.getInstance().apply {
            time = latestCycleStart
            add(Calendar.DAY_OF_YEAR, averageCycleDays)
        }

        val todayCal = Calendar.getInstance().apply {
            time = referenceDate
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        while (nextCal.before(todayCal)) {
            nextCal.add(Calendar.DAY_OF_YEAR, averageCycleDays)
        }

        val estimatedNextStartDate = nextCal.time
        val diffMs = estimatedNextStartDate.time - todayCal.time.time
        val daysUntil = TimeUnit.MILLISECONDS.toDays(diffMs).toInt()

        val reminderCal = Calendar.getInstance().apply {
            time = estimatedNextStartDate
            add(Calendar.DAY_OF_YEAR, -2)
        }

        return EstimatedPeriodPrediction.PredictionAvailable(
            estimatedNextStartDate = dateFormat.format(estimatedNextStartDate),
            estimatedReminderDate = dateFormat.format(reminderCal.time),
            daysUntilEstimatedPeriod = daysUntil,
            averageCycleDays = averageCycleDays,
            cyclesAnalyzedCount = validCycles.size,
            disclaimer = "Estimated based on your previous ${validCycles.size} cycles (avg $averageCycleDays days). Cycle timing naturally fluctuates; this is an estimate and not a medical guarantee."
        )
    }

    /**
     * Checks whether [hour] in local time is comfortable for the reminder category.
     * Daytime/wellness reminders warn between 11:00 PM and 5:59 AM; sleep bedtime targets evening/night.
     */
    fun isAppropriateReminderHour(type: ReminderType, hour: Int): Boolean {
        val normalized = hour.coerceIn(0, 23)
        return if (type == ReminderType.SLEEP_SCHEDULE) {
            normalized >= 19 || normalized <= 1
        } else {
            normalized in 6..22
        }
    }

    /**
     * Pure local-timezone computation of the next trigger timestamp (millis) strictly after [nowMillis].
     */
    fun computeNextTriggerMillis(
        hour: Int,
        minute: Int,
        frequency: ReminderFrequency,
        selectedDaysOfWeek: List<Int> = ReminderItemConfig.ALL_WEEKDAYS,
        weeklyDayOfWeek: Int = Calendar.SUNDAY,
        nowMillis: Long = System.currentTimeMillis()
    ): Long? {
        val h = hour.coerceIn(0, 23)
        val m = minute.coerceIn(0, 59)

        val candidate = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, h)
            set(Calendar.MINUTE, m)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        return when (frequency) {
            ReminderFrequency.DAILY,
            ReminderFrequency.ONE_TIME -> {
                if (candidate.timeInMillis <= nowMillis) {
                    candidate.add(Calendar.DAY_OF_YEAR, 1)
                }
                candidate.timeInMillis
            }
            ReminderFrequency.WEEKLY -> {
                val targetDow = if (weeklyDayOfWeek in Calendar.SUNDAY..Calendar.SATURDAY) weeklyDayOfWeek else Calendar.SUNDAY
                for (offset in 0..7) {
                    val probe = Calendar.getInstance().apply {
                        timeInMillis = candidate.timeInMillis
                        add(Calendar.DAY_OF_YEAR, offset)
                    }
                    if (probe.get(Calendar.DAY_OF_WEEK) == targetDow && probe.timeInMillis > nowMillis) {
                        return probe.timeInMillis
                    }
                }
                null
            }
            ReminderFrequency.SELECTED_DAYS -> {
                val allowed = selectedDaysOfWeek.filter { it in Calendar.SUNDAY..Calendar.SATURDAY }.toSet()
                if (allowed.isEmpty()) return null
                for (offset in 0..7) {
                    val probe = Calendar.getInstance().apply {
                        timeInMillis = candidate.timeInMillis
                        add(Calendar.DAY_OF_YEAR, offset)
                    }
                    if (probe.get(Calendar.DAY_OF_WEEK) in allowed && probe.timeInMillis > nowMillis) {
                        return probe.timeInMillis
                    }
                }
                null
            }
        }
    }

    fun scheduleDailyReminder(
        context: Context,
        type: ReminderType,
        hour: Int,
        minute: Int,
        title: String? = null,
        message: String? = null
    ) {
        val triggerAt = computeNextTriggerMillis(
            hour = hour,
            minute = minute,
            frequency = ReminderFrequency.DAILY
        ) ?: return
        scheduleAlarmAt(
            context = context,
            triggerAtMillis = triggerAt,
            type = type,
            requestCode = type.requestCode,
            slotKey = type.name,
            title = title ?: type.title,
            message = message ?: NotificationHelper.defaultMessageFor(type),
            targetRoute = type.targetRoute,
            targetFocus = type.targetFocus
        )
    }

    fun scheduleConfiguredReminder(
        context: Context,
        item: ReminderItemConfig,
        title: String = item.type.title,
        message: String = NotificationHelper.defaultMessageFor(item.type),
        requestCode: Int = item.type.requestCode,
        slotKey: String = item.type.name,
        targetRoute: String = item.type.targetRoute,
        targetFocus: String? = item.type.targetFocus
    ) {
        val triggerAt = computeNextTriggerMillis(
            hour = item.hour,
            minute = item.minute,
            frequency = item.frequency,
            selectedDaysOfWeek = item.selectedDaysOfWeek,
            weeklyDayOfWeek = item.weeklyDayOfWeek
        ) ?: return

        scheduleAlarmAt(
            context = context,
            triggerAtMillis = triggerAt,
            type = item.type,
            requestCode = requestCode,
            slotKey = slotKey,
            title = title,
            message = message,
            targetRoute = targetRoute,
            targetFocus = targetFocus
        )
    }

    private fun scheduleAlarmAt(
        context: Context,
        triggerAtMillis: Long,
        type: ReminderType,
        requestCode: Int,
        slotKey: String,
        title: String,
        message: String,
        targetRoute: String,
        targetFocus: String? = null,
        predictionDate: String? = null
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return

        val intent = Intent(context, ReminderBroadcastReceiver::class.java).apply {
            action = ACTION_TRIGGER_REMINDER
            putExtra(EXTRA_REMINDER_TYPE, type.name)
            putExtra(EXTRA_REMINDER_TITLE, title)
            putExtra(EXTRA_REMINDER_MESSAGE, message)
            putExtra(EXTRA_SLOT_KEY, slotKey)
            putExtra(EXTRA_REQUEST_CODE, requestCode)
            putExtra(EXTRA_TARGET_ROUTE, targetRoute)
            if (!targetFocus.isNullOrBlank()) {
                putExtra(EXTRA_TARGET_FOCUS, targetFocus)
            }
            if (!predictionDate.isNullOrBlank()) {
                putExtra(EXTRA_PREDICTION_DATE, predictionDate)
            }
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            } else {
                alarmManager.setExact(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            }
        } catch (_: SecurityException) {
            alarmManager.set(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        }
    }

    fun scheduleUpcomingPeriodReminder(
        context: Context,
        reminderDateString: String,
        hour: Int,
        minute: Int,
        estimatedNextStartDate: String = reminderDateString
    ) {
        val date = parseDate(reminderDateString) ?: return
        val safeHour = hour.coerceIn(7, 21)

        val calendar = Calendar.getInstance().apply {
            time = date
            set(Calendar.HOUR_OF_DAY, safeHour)
            set(Calendar.MINUTE, minute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        if (calendar.before(Calendar.getInstance())) {
            return
        }

        val type = ReminderType.UPCOMING_PERIOD
        scheduleAlarmAt(
            context = context,
            triggerAtMillis = calendar.timeInMillis,
            type = type,
            requestCode = type.requestCode,
            slotKey = type.name,
            title = "${type.title} (Estimate)",
            message = "Your next cycle is estimated around $estimatedNextStartDate (estimate only based on your logs, not guaranteed).",
            targetRoute = type.targetRoute,
            targetFocus = type.targetFocus,
            predictionDate = estimatedNextStartDate
        )
    }

    fun cancelReminder(context: Context, type: ReminderType) {
        cancelByRequestCode(context, type.requestCode, type)
    }

    fun cancelByRequestCode(
        context: Context,
        requestCode: Int,
        type: ReminderType = ReminderType.PERIOD_TRACKING
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, ReminderBroadcastReceiver::class.java).apply {
            action = ACTION_TRIGGER_REMINDER
            putExtra(EXTRA_REMINDER_TYPE, type.name)
            putExtra(EXTRA_REQUEST_CODE, requestCode)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }

    /**
     * Synchronizes all 10 Smart Reminders plus multi-meal and multi-activity slots cleanly,
     * cancelling disabled items and avoiding duplicate upcoming-period notifications.
     */
    fun scheduleSmartAll(
        context: Context,
        config: SmartReminderConfig,
        cycles: List<CycleRecord>
    ) {
        val normalized = config.normalized()

        // 1. Standard single-slot reminders
        listOf(
            ReminderType.PERIOD_TRACKING,
            ReminderType.SYMPTOM_LOGGING,
            ReminderType.DAILY_WELLNESS,
            ReminderType.HYDRATION,
            ReminderType.SLEEP_SCHEDULE,
            ReminderType.STRESS_RELIEF,
            ReminderType.WEEKLY_PROGRESS
        ).forEach { type ->
            val item = normalized.itemFor(type)
            if (item.enabled) {
                scheduleConfiguredReminder(context, item)
            } else {
                cancelReminder(context, type)
            }
        }

        // 2. Upcoming Period Estimate (only once per predicted cycle start date)
        val upcomingItem = normalized.itemFor(ReminderType.UPCOMING_PERIOD)
        if (upcomingItem.enabled) {
            when (val prediction = calculateEstimatedUpcomingPeriod(cycles)) {
                is EstimatedPeriodPrediction.PredictionAvailable -> {
                    val alreadyNotified =
                        normalized.lastUpcomingNotifiedPredictionDate == prediction.estimatedNextStartDate
                    if (alreadyNotified) {
                        cancelReminder(context, ReminderType.UPCOMING_PERIOD)
                    } else {
                        scheduleUpcomingPeriodReminder(
                            context = context,
                            reminderDateString = prediction.estimatedReminderDate,
                            hour = upcomingItem.hour,
                            minute = upcomingItem.minute,
                            estimatedNextStartDate = prediction.estimatedNextStartDate
                        )
                    }
                }
                is EstimatedPeriodPrediction.InsufficientData -> {
                    cancelReminder(context, ReminderType.UPCOMING_PERIOD)
                }
            }
        } else {
            cancelReminder(context, ReminderType.UPCOMING_PERIOD)
        }

        // 3. PCOS Physical Activity (single combined schedule OR per-activity times)
        val activityItem = normalized.itemFor(ReminderType.PCOS_PHYSICAL_ACTIVITY)
        if (!activityItem.enabled) {
            cancelReminder(context, ReminderType.PCOS_PHYSICAL_ACTIVITY)
            ActivityReminderFocus.entries.forEach {
                cancelByRequestCode(context, it.requestCode, ReminderType.PCOS_PHYSICAL_ACTIVITY)
            }
        } else if (normalized.useSeparateActivityTimes) {
            cancelReminder(context, ReminderType.PCOS_PHYSICAL_ACTIVITY)
            ActivityReminderFocus.entries.forEach { focus ->
                val slotConfig = normalized.activityFor(focus)
                if (slotConfig.enabled) {
                    val slotItem = activityItem.copy(hour = slotConfig.hour, minute = slotConfig.minute)
                    scheduleConfiguredReminder(
                        context = context,
                        item = slotItem,
                        title = "Physical Activity · ${focus.label}",
                        message = "Time for your gentle ${focus.label.lowercase(Locale.ENGLISH)} routine.",
                        requestCode = focus.requestCode,
                        slotKey = "ACTIVITY_${focus.key}",
                        targetRoute = "ExerciseGuidance",
                        targetFocus = if (focus == ActivityReminderFocus.BREATHING) "BREATHING" else "TODAY"
                    )
                } else {
                    cancelByRequestCode(context, focus.requestCode, ReminderType.PCOS_PHYSICAL_ACTIVITY)
                }
            }
        } else {
            ActivityReminderFocus.entries.forEach {
                cancelByRequestCode(context, it.requestCode, ReminderType.PCOS_PHYSICAL_ACTIVITY)
            }
            val selectedLabels = normalized.activityFocusSchedules
                .filter { it.enabled }
                .joinToString(", ") { it.focus.label }
                .ifBlank { "Walking, gentle exercises, yoga & breathing" }
            scheduleConfiguredReminder(
                context = context,
                item = activityItem,
                title = ReminderType.PCOS_PHYSICAL_ACTIVITY.title,
                message = "Gentle activity check-in: $selectedLabels."
            )
        }

        // 4. Nutrition & Meal Reminder (individual slots for Breakfast, Lunch, Snacks, Dinner)
        val mealItem = normalized.itemFor(ReminderType.NUTRITION_MEAL)
        cancelReminder(context, ReminderType.NUTRITION_MEAL)
        if (!mealItem.enabled) {
            MealReminderSlot.entries.forEach {
                cancelByRequestCode(context, it.requestCode, ReminderType.NUTRITION_MEAL)
            }
        } else {
            MealReminderSlot.entries.forEach { slot ->
                val mealConfig = normalized.mealFor(slot)
                if (mealConfig.enabled) {
                    val slotItem = mealItem.copy(hour = mealConfig.hour, minute = mealConfig.minute)
                    scheduleConfiguredReminder(
                        context = context,
                        item = slotItem,
                        title = "${slot.label} Nutrition Reminder",
                        message = when (slot) {
                            MealReminderSlot.BREAKFAST -> "Start steady with a balanced, low-GI wholesome breakfast."
                            MealReminderSlot.LUNCH -> "Enjoy a fiber-rich, protein-balanced lunch from your Meal Planner."
                            MealReminderSlot.SNACKS -> "Time for a gentle, blood-sugar-friendly snack break."
                            MealReminderSlot.DINNER -> "Wind down with a warm, wholesome dinner check-in."
                        },
                        requestCode = slot.requestCode,
                        slotKey = "MEAL_${slot.key}",
                        targetRoute = slot.targetRoute,
                        targetFocus = null
                    )
                } else {
                    cancelByRequestCode(context, slot.requestCode, ReminderType.NUTRITION_MEAL)
                }
            }
        }
    }

    /**
     * Backward-compatible scheduling entry point for legacy 4-toggle callers/tests.
     */
    fun scheduleAll(
        context: Context,
        preferences: ReminderPreferences,
        cycles: List<CycleRecord>
    ) {
        val migrated = SmartReminderConfig(
            userId = preferences.userId,
            items = SmartReminderConfig.defaultItems(preferences)
        ).normalized(preferences)
        scheduleSmartAll(context, migrated, cycles)
    }

    private fun parseDate(str: String): Date? {
        return try {
            dateFormat.parse(str)
        } catch (_: Exception) {
            null
        }
    }
}
