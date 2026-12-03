package com.simats.enhancedcyclecareai.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.simats.enhancedcyclecareai.data.api.ApiClient
import com.simats.enhancedcyclecareai.data.api.ApiService
import com.simats.enhancedcyclecareai.data.model.ReminderPreferences
import com.simats.enhancedcyclecareai.data.model.ReminderPreferencesRequest
import com.simats.enhancedcyclecareai.data.model.ReminderType
import com.simats.enhancedcyclecareai.data.model.SmartReminderConfig
import com.simats.enhancedcyclecareai.data.session.SessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ReminderRepository private constructor(
    private val context: Context,
    private val apiService: ApiService = ApiClient.createService()
) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("cyclecare_reminder_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    private fun prefixFor(userId: Int): String =
        if (userId > 0) "user_${userId}_" else "user_default_"

    fun getLocalPreferences(): ReminderPreferences {
        val userId = SessionManager.getInstance(context).getUserId()
        return getLocalPreferencesForUser(userId)
    }

    fun getLocalPreferencesForUser(userId: Int): ReminderPreferences {
        val userPrefix = prefixFor(userId)
        return ReminderPreferences(
            userId = userId,
            periodTrackingEnabled = prefs.getBoolean("${userPrefix}period_tracking", true),
            symptomLoggingEnabled = prefs.getBoolean("${userPrefix}symptom_logging", true),
            dailyWellnessEnabled = prefs.getBoolean("${userPrefix}daily_wellness", false),
            upcomingPeriodEnabled = prefs.getBoolean("${userPrefix}upcoming_period", true),
            reminderHour = prefs.getInt("${userPrefix}reminder_hour", 20),
            reminderMinute = prefs.getInt("${userPrefix}reminder_minute", 0)
        )
    }

    fun saveLocalPreferences(preferences: ReminderPreferences) {
        val userPrefix = prefixFor(preferences.userId)
        prefs.edit().apply {
            putBoolean("${userPrefix}period_tracking", preferences.periodTrackingEnabled)
            putBoolean("${userPrefix}symptom_logging", preferences.symptomLoggingEnabled)
            putBoolean("${userPrefix}daily_wellness", preferences.dailyWellnessEnabled)
            putBoolean("${userPrefix}upcoming_period", preferences.upcomingPeriodEnabled)
            putInt("${userPrefix}reminder_hour", preferences.reminderHour)
            putInt("${userPrefix}reminder_minute", preferences.reminderMinute)
            apply()
        }
    }

    fun getSmartReminderConfig(userId: Int = SessionManager.getInstance(context).getUserId()): SmartReminderConfig {
        val userPrefix = prefixFor(userId)
        val legacy = getLocalPreferencesForUser(userId)
        val rawJson = prefs.getString("${userPrefix}smart_config_json", null)
        if (!rawJson.isNullOrBlank()) {
            try {
                val parsed = gson.fromJson(rawJson, SmartReminderConfig::class.java)
                if (parsed != null) {
                    return parsed.copy(userId = userId).normalized(legacy)
                }
            } catch (_: Exception) {
                // Fall back to migrated defaults if JSON is malformed
            }
        }
        return SmartReminderConfig(
            userId = userId,
            items = SmartReminderConfig.defaultItems(legacy),
            mealSchedules = SmartReminderConfig.defaultMealSchedules(),
            activityFocusSchedules = SmartReminderConfig.defaultActivitySchedules()
        ).normalized(legacy)
    }

    fun saveSmartReminderConfig(config: SmartReminderConfig) {
        val normalized = config.normalized()
        val userPrefix = prefixFor(normalized.userId)
        val legacy = normalized.toLegacyPreferences()
        prefs.edit().apply {
            putString("${userPrefix}smart_config_json", gson.toJson(normalized))
            putBoolean("${userPrefix}smart_config_customized", true)
            putBoolean("${userPrefix}period_tracking", legacy.periodTrackingEnabled)
            putBoolean("${userPrefix}symptom_logging", legacy.symptomLoggingEnabled)
            putBoolean("${userPrefix}daily_wellness", legacy.dailyWellnessEnabled)
            putBoolean("${userPrefix}upcoming_period", legacy.upcomingPeriodEnabled)
            putInt("${userPrefix}reminder_hour", legacy.reminderHour)
            putInt("${userPrefix}reminder_minute", legacy.reminderMinute)
            apply()
        }
    }

    fun hasCustomizedSmartConfig(userId: Int): Boolean {
        return prefs.getBoolean("${prefixFor(userId)}smart_config_customized", false)
    }

    /**
     * Prevents duplicate notifications for the same reminder/slot within the same calendar date
     * (or repeated alerts for the same predicted upcoming cycle start date).
     */
    fun canDispatchNotification(
        userId: Int,
        slotKey: String,
        dateKey: String,
        nowMillis: Long,
        type: ReminderType,
        predictionNextDate: String? = null
    ): Boolean {
        val userPrefix = prefixFor(userId)
        if (type == ReminderType.UPCOMING_PERIOD && !predictionNextDate.isNullOrBlank()) {
            val savedConfig = getSmartReminderConfig(userId)
            if (savedConfig.lastUpcomingNotifiedPredictionDate == predictionNextDate) {
                return false
            }
        }

        val lastDate = prefs.getString("${userPrefix}fired_date_$slotKey", null)
        val lastEpoch = prefs.getLong("${userPrefix}fired_epoch_$slotKey", 0L)
        if (lastDate == dateKey) {
            return false
        }
        if (lastEpoch > 0L && (nowMillis - lastEpoch) in 0 until MIN_DEDUP_WINDOW_MS) {
            return false
        }
        return true
    }

    fun markNotificationDispatched(
        userId: Int,
        slotKey: String,
        dateKey: String,
        nowMillis: Long,
        type: ReminderType,
        predictionNextDate: String? = null
    ) {
        val userPrefix = prefixFor(userId)
        prefs.edit().apply {
            putString("${userPrefix}fired_date_$slotKey", dateKey)
            putLong("${userPrefix}fired_epoch_$slotKey", nowMillis)
            apply()
        }
        if (type == ReminderType.UPCOMING_PERIOD && !predictionNextDate.isNullOrBlank()) {
            val existing = getSmartReminderConfig(userId)
            saveSmartReminderConfig(existing.copy(lastUpcomingNotifiedPredictionDate = predictionNextDate))
        }
    }

    suspend fun fetchPreferences(userId: Int): Result<ReminderPreferences> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getReminderPreferences(userId)
            if (response.success && response.data != null) {
                // Only hydrate local prefs from backend if the user hasn't customized the richer local smart config yet
                if (!hasCustomizedSmartConfig(userId)) {
                    saveLocalPreferences(response.data.copy(userId = userId))
                }
                Result.success(getLocalPreferencesForUser(userId))
            } else {
                Result.success(getLocalPreferencesForUser(userId))
            }
        } catch (_: Exception) {
            // Graceful fallback to offline cached preferences
            Result.success(getLocalPreferencesForUser(userId))
        }
    }

    suspend fun savePreferences(preferences: ReminderPreferences): Result<ReminderPreferences> = withContext(Dispatchers.IO) {
        saveLocalPreferences(preferences)
        syncLegacyPreferencesToRemote(preferences)
    }

    suspend fun saveSmartAndSync(config: SmartReminderConfig): Result<SmartReminderConfig> = withContext(Dispatchers.IO) {
        val normalized = config.normalized()
        saveSmartReminderConfig(normalized)
        syncLegacyPreferencesToRemote(normalized.toLegacyPreferences())
        Result.success(normalized)
    }

    private suspend fun syncLegacyPreferencesToRemote(preferences: ReminderPreferences): Result<ReminderPreferences> {
        return try {
            if (preferences.userId <= 0) return Result.success(preferences)
            val req = ReminderPreferencesRequest(
                userId = preferences.userId,
                periodTrackingEnabled = preferences.periodTrackingEnabled,
                symptomLoggingEnabled = preferences.symptomLoggingEnabled,
                dailyWellnessEnabled = preferences.dailyWellnessEnabled,
                upcomingPeriodEnabled = preferences.upcomingPeriodEnabled,
                reminderHour = preferences.reminderHour,
                reminderMinute = preferences.reminderMinute
            )
            val response = apiService.saveReminderPreferences(req)
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.success(preferences)
            }
        } catch (_: Exception) {
            Result.success(preferences)
        }
    }

    companion object {
        private const val MIN_DEDUP_WINDOW_MS = 10 * 60 * 1000L // 10 minutes minimum gap per slot

        @Volatile
        private var instance: ReminderRepository? = null

        fun getInstance(context: Context): ReminderRepository {
            return instance ?: synchronized(this) {
                instance ?: ReminderRepository(context.applicationContext).also { instance = it }
            }
        }
    }
}
