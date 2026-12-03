package com.simats.enhancedcyclecareai.data.model

import com.google.gson.annotations.SerializedName
import java.util.Calendar

// ─────────────────────────────────────────────────────────────
// Reminder Preferences & Scheduling Models (Batch 15 + PCOS Upgrade)
// ─────────────────────────────────────────────────────────────

data class ReminderPreferences(
    @SerializedName("user_id")
    val userId: Int = 0,
    @SerializedName("period_tracking_enabled")
    val periodTrackingEnabled: Boolean = true,
    @SerializedName("symptom_logging_enabled")
    val symptomLoggingEnabled: Boolean = true,
    @SerializedName("daily_wellness_enabled")
    val dailyWellnessEnabled: Boolean = false,
    @SerializedName("upcoming_period_enabled")
    val upcomingPeriodEnabled: Boolean = true,
    @SerializedName("reminder_hour")
    val reminderHour: Int = 20,
    @SerializedName("reminder_minute")
    val reminderMinute: Int = 0
)

data class ReminderPreferencesRequest(
    @SerializedName("user_id")
    val userId: Int,
    @SerializedName("period_tracking_enabled")
    val periodTrackingEnabled: Boolean,
    @SerializedName("symptom_logging_enabled")
    val symptomLoggingEnabled: Boolean,
    @SerializedName("daily_wellness_enabled")
    val dailyWellnessEnabled: Boolean,
    @SerializedName("upcoming_period_enabled")
    val upcomingPeriodEnabled: Boolean,
    @SerializedName("reminder_hour")
    val reminderHour: Int,
    @SerializedName("reminder_minute")
    val reminderMinute: Int
)

data class ReminderPreferencesResponse(
    @SerializedName("success")
    val success: Boolean,
    @SerializedName("message")
    val message: String,
    @SerializedName("data")
    val data: ReminderPreferences? = null
)

enum class ReminderCategory(val title: String, val subtitle: String) {
    MENSTRUAL_HEALTH(
        title = "Menstrual Health",
        subtitle = "Cycle tracking, estimated period notices, and symptom logs"
    ),
    DAILY_WELLNESS(
        title = "Daily Wellness",
        subtitle = "Daily self-care, hydration, and optional sleep routine"
    ),
    PCOS_CARE(
        title = "PCOS Care",
        subtitle = "Physical activity, balanced meals, and calm stress breaks"
    ),
    HEALTH_PROGRESS(
        title = "Health Progress",
        subtitle = "Weekly reflection across your wellness records"
    )
}

enum class ReminderFrequency(val label: String) {
    DAILY("Daily"),
    SELECTED_DAYS("Selected days"),
    WEEKLY("Weekly"),
    ONE_TIME("One-time")
}

enum class MealReminderSlot(
    val key: String,
    val label: String,
    val defaultHour: Int,
    val defaultMinute: Int,
    val requestCode: Int,
    val targetRoute: String
) {
    BREAKFAST("breakfast", "Breakfast", 8, 30, 10071, "PersonalizedMeal"),
    LUNCH("lunch", "Lunch", 13, 0, 10072, "PersonalizedMeal"),
    SNACKS("snacks", "Snacks", 16, 30, 10073, "PersonalizedNutrition"),
    DINNER("dinner", "Dinner", 19, 30, 10074, "PersonalizedMeal")
}

enum class ActivityReminderFocus(
    val key: String,
    val label: String,
    val defaultHour: Int,
    val defaultMinute: Int,
    val requestCode: Int
) {
    WALKING("walking", "Walking", 7, 30, 10061),
    PCOS_EXERCISES("pcos_exercises", "PCOS Exercises", 17, 30, 10062),
    YOGA_STRETCHING("yoga_stretching", "Yoga & Stretching", 18, 30, 10063),
    BREATHING("breathing", "Breathing", 20, 15, 10064)
}

enum class ReminderType(
    val title: String,
    val screenTitle: String,
    val shortDescription: String,
    val channelId: String,
    val requestCode: Int,
    val category: ReminderCategory,
    val targetRoute: String,
    val targetFocus: String? = null,
    val isOptional: Boolean = false
) {
    PERIOD_TRACKING(
        title = "Period Tracking Reminder",
        screenTitle = "Period Tracking Reminder",
        shortDescription = "Gentle check-in to record period start, end, or daily flow updates.",
        channelId = "cyclecare_smart_reminders",
        requestCode = 1001,
        category = ReminderCategory.MENSTRUAL_HEALTH,
        targetRoute = "CycleTracking"
    ),
    SYMPTOM_LOGGING(
        title = "Daily Symptom Check-in",
        screenTitle = "Daily Symptom Check-in",
        shortDescription = "Take a moment to log mood, cramps, energy, bloating, or fatigue.",
        channelId = "cyclecare_smart_reminders",
        requestCode = 1002,
        category = ReminderCategory.MENSTRUAL_HEALTH,
        targetRoute = "SymptomTracking"
    ),
    DAILY_WELLNESS(
        title = "Daily Wellness Reminder",
        screenTitle = "Daily Wellness Reminder",
        shortDescription = "Daily self-care check-in for balanced habits, posture, and rest.",
        channelId = "cyclecare_smart_reminders",
        requestCode = 1003,
        category = ReminderCategory.DAILY_WELLNESS,
        targetRoute = "LifestyleTracking"
    ),
    UPCOMING_PERIOD(
        title = "Upcoming Period Notice",
        screenTitle = "Upcoming Period Notice",
        shortDescription = "Advance notice ~2 days before your estimated next cycle window.",
        channelId = "cyclecare_smart_reminders",
        requestCode = 1004,
        category = ReminderCategory.MENSTRUAL_HEALTH,
        targetRoute = "CycleTracking"
    ),
    HYDRATION(
        title = "Hydration Reminder",
        screenTitle = "Hydration Reminder",
        shortDescription = "Stay refreshed with regular water breaks throughout your day.",
        channelId = "cyclecare_smart_reminders",
        requestCode = 1005,
        category = ReminderCategory.DAILY_WELLNESS,
        targetRoute = "LifestyleTracking"
    ),
    SLEEP_SCHEDULE(
        title = "Sleep Schedule Reminder",
        screenTitle = "Sleep Schedule Reminder",
        shortDescription = "Gentle wind-down alert to support a consistent bedtime routine.",
        channelId = "cyclecare_smart_reminders",
        requestCode = 1006,
        category = ReminderCategory.DAILY_WELLNESS,
        targetRoute = "LifestyleTracking",
        isOptional = true
    ),
    PCOS_PHYSICAL_ACTIVITY(
        title = "Physical Activity Check-in",
        screenTitle = "PCOS Physical Activity Reminder",
        shortDescription = "Time for your selected walking, PCOS exercise, yoga, or breathing routine.",
        channelId = "cyclecare_smart_reminders",
        requestCode = 1007,
        category = ReminderCategory.PCOS_CARE,
        targetRoute = "ExerciseGuidance",
        targetFocus = "TODAY"
    ),
    NUTRITION_MEAL(
        title = "Nutrition & Meal Reminder",
        screenTitle = "Nutrition & Meal Reminder",
        shortDescription = "PCOS-supportive meal check-ins for breakfast, lunch, snacks, and dinner.",
        channelId = "cyclecare_smart_reminders",
        requestCode = 1008,
        category = ReminderCategory.PCOS_CARE,
        targetRoute = "PersonalizedMeal"
    ),
    STRESS_RELIEF(
        title = "Stress Relief Reminder",
        screenTitle = "Stress Relief Reminder",
        shortDescription = "Pause for calm breathing, gentle meditation, or relaxation rest.",
        channelId = "cyclecare_smart_reminders",
        requestCode = 1009,
        category = ReminderCategory.PCOS_CARE,
        targetRoute = "ExerciseGuidance",
        targetFocus = "BREATHING"
    ),
    WEEKLY_PROGRESS(
        title = "Weekly Health Progress Reminder",
        screenTitle = "Weekly Health Progress Reminder",
        shortDescription = "Weekly check-in to review cycles, symptoms, lifestyle, nutrition & activity.",
        channelId = "cyclecare_smart_reminders",
        requestCode = 1010,
        category = ReminderCategory.HEALTH_PROGRESS,
        targetRoute = "ProgressDashboard"
    );

    companion object {
        fun fromRequestCode(code: Int): ReminderType? {
            return entries.firstOrNull { it.requestCode == code }
        }
    }
}

data class ReminderItemConfig(
    val type: ReminderType,
    val enabled: Boolean,
    val hour: Int,
    val minute: Int,
    val frequency: ReminderFrequency = ReminderFrequency.DAILY,
    val selectedDaysOfWeek: List<Int> = ALL_WEEKDAYS,
    val weeklyDayOfWeek: Int = Calendar.SUNDAY
) {
    fun normalized(): ReminderItemConfig {
        val validDays = selectedDaysOfWeek.distinct().filter { it in Calendar.SUNDAY..Calendar.SATURDAY }
        val validWeekly = if (weeklyDayOfWeek in Calendar.SUNDAY..Calendar.SATURDAY) weeklyDayOfWeek else Calendar.SUNDAY
        return copy(
            hour = hour.coerceIn(0, 23),
            minute = minute.coerceIn(0, 59),
            selectedDaysOfWeek = validDays.ifEmpty { ALL_WEEKDAYS },
            weeklyDayOfWeek = validWeekly
        )
    }

    companion object {
        val ALL_WEEKDAYS = listOf(
            Calendar.MONDAY,
            Calendar.TUESDAY,
            Calendar.WEDNESDAY,
            Calendar.THURSDAY,
            Calendar.FRIDAY,
            Calendar.SATURDAY,
            Calendar.SUNDAY
        )
    }
}

data class MealSlotScheduleConfig(
    val slot: MealReminderSlot,
    val enabled: Boolean = true,
    val hour: Int = slot.defaultHour,
    val minute: Int = slot.defaultMinute
)

data class ActivityFocusScheduleConfig(
    val focus: ActivityReminderFocus,
    val enabled: Boolean = true,
    val hour: Int = focus.defaultHour,
    val minute: Int = focus.defaultMinute
)

data class SmartReminderConfig(
    val userId: Int = 0,
    val items: List<ReminderItemConfig> = defaultItems(),
    val mealSchedules: List<MealSlotScheduleConfig> = defaultMealSchedules(),
    val activityFocusSchedules: List<ActivityFocusScheduleConfig> = defaultActivitySchedules(),
    val useSeparateActivityTimes: Boolean = false,
    val lastUpcomingNotifiedPredictionDate: String? = null
) {
    fun itemFor(type: ReminderType): ReminderItemConfig {
        return items.firstOrNull { it.type == type } ?: defaultItem(type)
    }

    fun mealFor(slot: MealReminderSlot): MealSlotScheduleConfig {
        return mealSchedules.firstOrNull { it.slot == slot } ?: MealSlotScheduleConfig(slot = slot)
    }

    fun activityFor(focus: ActivityReminderFocus): ActivityFocusScheduleConfig {
        return activityFocusSchedules.firstOrNull { it.focus == focus } ?: ActivityFocusScheduleConfig(focus = focus)
    }

    fun normalized(fallbackPrefs: ReminderPreferences? = null): SmartReminderConfig {
        val defaults = defaultItems(fallbackPrefs)
        val mergedItems = defaults.map { def ->
            (items.firstOrNull { it.type == def.type } ?: def).normalized()
        }
        val mergedMeals = MealReminderSlot.entries.map { slot ->
            mealSchedules.firstOrNull { it.slot == slot }?.let {
                it.copy(hour = it.hour.coerceIn(0, 23), minute = it.minute.coerceIn(0, 59))
            } ?: MealSlotScheduleConfig(slot = slot)
        }
        val mergedActivities = ActivityReminderFocus.entries.map { focus ->
            activityFocusSchedules.firstOrNull { it.focus == focus }?.let {
                it.copy(hour = it.hour.coerceIn(0, 23), minute = it.minute.coerceIn(0, 59))
            } ?: ActivityFocusScheduleConfig(focus = focus)
        }
        return copy(
            items = mergedItems,
            mealSchedules = mergedMeals,
            activityFocusSchedules = mergedActivities
        )
    }

    fun toLegacyPreferences(): ReminderPreferences {
        val pt = itemFor(ReminderType.PERIOD_TRACKING)
        val sy = itemFor(ReminderType.SYMPTOM_LOGGING)
        val dw = itemFor(ReminderType.DAILY_WELLNESS)
        val up = itemFor(ReminderType.UPCOMING_PERIOD)
        return ReminderPreferences(
            userId = userId,
            periodTrackingEnabled = pt.enabled,
            symptomLoggingEnabled = sy.enabled,
            dailyWellnessEnabled = dw.enabled,
            upcomingPeriodEnabled = up.enabled,
            reminderHour = pt.hour,
            reminderMinute = pt.minute
        )
    }

    companion object {
        fun fromLegacyPreferences(legacy: ReminderPreferences): SmartReminderConfig {
            return SmartReminderConfig(
                userId = legacy.userId,
                items = defaultItems(legacy),
                mealSchedules = defaultMealSchedules(),
                activityFocusSchedules = defaultActivitySchedules()
            ).normalized(legacy)
        }

        fun defaultItem(type: ReminderType, legacyPrefs: ReminderPreferences? = null): ReminderItemConfig {
            val baseHour = legacyPrefs?.reminderHour ?: 20
            val baseMinute = legacyPrefs?.reminderMinute ?: 0
            return when (type) {
                ReminderType.PERIOD_TRACKING -> ReminderItemConfig(
                    type = type,
                    enabled = legacyPrefs?.periodTrackingEnabled ?: true,
                    hour = baseHour,
                    minute = baseMinute,
                    frequency = ReminderFrequency.DAILY
                )
                ReminderType.UPCOMING_PERIOD -> ReminderItemConfig(
                    type = type,
                    enabled = legacyPrefs?.upcomingPeriodEnabled ?: true,
                    hour = 9,
                    minute = 0,
                    frequency = ReminderFrequency.ONE_TIME
                )
                ReminderType.SYMPTOM_LOGGING -> ReminderItemConfig(
                    type = type,
                    enabled = legacyPrefs?.symptomLoggingEnabled ?: true,
                    hour = baseHour,
                    minute = baseMinute,
                    frequency = ReminderFrequency.DAILY
                )
                ReminderType.DAILY_WELLNESS -> ReminderItemConfig(
                    type = type,
                    enabled = legacyPrefs?.dailyWellnessEnabled ?: false,
                    hour = 14,
                    minute = 0,
                    frequency = ReminderFrequency.DAILY
                )
                ReminderType.HYDRATION -> ReminderItemConfig(
                    type = type,
                    enabled = true,
                    hour = 11,
                    minute = 0,
                    frequency = ReminderFrequency.DAILY
                )
                ReminderType.SLEEP_SCHEDULE -> ReminderItemConfig(
                    type = type,
                    enabled = false,
                    hour = 22,
                    minute = 30,
                    frequency = ReminderFrequency.DAILY
                )
                ReminderType.PCOS_PHYSICAL_ACTIVITY -> ReminderItemConfig(
                    type = type,
                    enabled = true,
                    hour = 17,
                    minute = 30,
                    frequency = ReminderFrequency.DAILY
                )
                ReminderType.NUTRITION_MEAL -> ReminderItemConfig(
                    type = type,
                    enabled = true,
                    hour = 8,
                    minute = 30,
                    frequency = ReminderFrequency.DAILY
                )
                ReminderType.STRESS_RELIEF -> ReminderItemConfig(
                    type = type,
                    enabled = true,
                    hour = 16,
                    minute = 0,
                    frequency = ReminderFrequency.DAILY
                )
                ReminderType.WEEKLY_PROGRESS -> ReminderItemConfig(
                    type = type,
                    enabled = true,
                    hour = 9,
                    minute = 0,
                    frequency = ReminderFrequency.WEEKLY,
                    weeklyDayOfWeek = Calendar.SUNDAY
                )
            }
        }

        fun defaultItems(legacyPrefs: ReminderPreferences? = null): List<ReminderItemConfig> {
            return ReminderType.entries.map { defaultItem(it, legacyPrefs) }
        }

        fun defaultMealSchedules(): List<MealSlotScheduleConfig> {
            return MealReminderSlot.entries.map { MealSlotScheduleConfig(slot = it) }
        }

        fun defaultActivitySchedules(): List<ActivityFocusScheduleConfig> {
            return ActivityReminderFocus.entries.map { ActivityFocusScheduleConfig(focus = it) }
        }
    }
}

sealed interface EstimatedPeriodPrediction {
    data class PredictionAvailable(
        val estimatedNextStartDate: String,
        val estimatedReminderDate: String,
        val daysUntilEstimatedPeriod: Int,
        val averageCycleDays: Int,
        val cyclesAnalyzedCount: Int,
        val disclaimer: String = "Estimated based on your previous cycles. Cycle lengths vary naturally; this is an estimate and not a medical guarantee."
    ) : EstimatedPeriodPrediction

    data class InsufficientData(
        val recordedCyclesCount: Int,
        val reason: String = "At least 2 recorded cycles are needed to estimate your upcoming cycle window."
    ) : EstimatedPeriodPrediction
}
