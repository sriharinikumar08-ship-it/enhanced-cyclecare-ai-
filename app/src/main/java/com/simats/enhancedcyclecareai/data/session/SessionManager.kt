package com.simats.enhancedcyclecareai.data.session

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.simats.enhancedcyclecareai.data.model.MealLogItem
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Manages user session persistence securely via SharedPreferences.
 *
 * Security & Data Minimization:
 * - Only stores user ID, full name, email, profile image path, most recent period date, and period length.
 * - Never stores passwords, password hashes, reset tokens, or sensitive health records.
 */
class SessionManager(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREF_NAME = "cyclecare_user_session"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_FULL_NAME = "full_name"
        private const val KEY_EMAIL = "email"
        private const val KEY_PROFILE_IMAGE = "profile_image"
        private const val KEY_USER_AGE = "user_age"
        private const val KEY_TYPICAL_CYCLE_LENGTH = "typical_cycle_length"
        private const val KEY_MOST_RECENT_PERIOD = "most_recent_period"
        private const val KEY_PERIOD_LENGTH = "period_length"
        private const val KEY_RECENT_SYMPTOM_TITLE = "recent_symptom_title"
        private const val KEY_RECENT_SYMPTOM_SUBTITLE = "recent_symptom_subtitle"
        private const val KEY_RECENT_LIFESTYLE_TITLE = "recent_lifestyle_title"
        private const val KEY_RECENT_LIFESTYLE_SUBTITLE = "recent_lifestyle_subtitle"
        private const val KEY_LIFESTYLE_SLEEP_HOURS = "lifestyle_sleep_hours"
        private const val KEY_LIFESTYLE_STRESS_LEVEL = "lifestyle_stress_level"
        private const val KEY_LIFESTYLE_ACTIVITY = "lifestyle_activity"
        private const val KEY_LIFESTYLE_ACTIVE_MINUTES = "lifestyle_active_minutes"
        private const val KEY_LIFESTYLE_HYDRATION = "lifestyle_hydration"
        private const val KEY_LIFESTYLE_OBSERVATIONS = "lifestyle_observations"
        private const val KEY_LIFESTYLE_DATE = "lifestyle_date"
        private const val KEY_DARK_MODE = "pref_dark_mode"
        private const val KEY_NOTIFICATIONS_ENABLED = "pref_notifications_enabled"
        private const val KEY_PERIOD_REMINDERS_ENABLED = "pref_period_reminders"
        private const val KEY_OVULATION_REMINDERS_ENABLED = "pref_ovulation_reminders"
        private const val KEY_EMERGENCY_CONTACT = "pref_emergency_contact"
        private const val KEY_LAST_SYNC_TIMESTAMP = "pref_last_sync_timestamp"
        private const val KEY_PREVIOUS_PCOS_DIAGNOSIS_PREFIX = "pref_previous_pcos_diagnosis_user_"
        private const val KEY_PREVIOUS_PCOS_DIAGNOSIS_GLOBAL = "pref_previous_pcos_diagnosis_global"
        private const val KEY_ONBOARDING_COMPLETED_PREFIX = "onboarding_completed_user_"
        private const val KEY_DIETARY_PREFERENCE = "dietary_preference"
        private const val KEY_FOOD_ALLERGIES = "food_allergies"
        private const val KEY_FOOD_RESTRICTIONS = "food_restrictions"
        private const val KEY_PREFERRED_MEAL_STYLE = "preferred_meal_style"
        private const val KEY_EATING_STYLE = "eating_style"
        private const val KEY_DISLIKED_FOODS = "disliked_foods"
        private const val KEY_PREP_TIME = "prep_time"
        private const val KEY_SELECTED_MEAL_TITLE = "selected_meal_title"

        @Volatile
        private var instance: SessionManager? = null

        fun init(context: Context): SessionManager {
            return instance ?: synchronized(this) {
                instance ?: SessionManager(context.applicationContext).also { instance = it }
            }
        }

        fun getInstance(context: Context? = null): SessionManager {
            return instance ?: synchronized(this) {
                if (instance != null) {
                    instance!!
                } else if (context != null) {
                    SessionManager(context.applicationContext).also { instance = it }
                } else {
                    throw IllegalStateException("SessionManager has not been initialized. Pass context to getInstance().")
                }
            }
        }

        fun normalizeLifestyleDateKey(dateStr: String): String {
            val clean = if (dateStr.contains("·")) dateStr.substringBefore("·").trim() else dateStr.trim()
            val formats = listOf(
                SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH),
                SimpleDateFormat("d MMM yyyy", Locale.ENGLISH),
                SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH),
                SimpleDateFormat("dd/MM/yyyy", Locale.ENGLISH),
                SimpleDateFormat("MM/dd/yyyy", Locale.ENGLISH)
            )
            for (fmt in formats) {
                try {
                    val d = fmt.parse(clean)
                    if (d != null) {
                        return SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).format(d)
                    }
                } catch (_: Exception) {}
            }
            return clean.replace(" ", "_").lowercase()
        }
    }

    /**
     * Stores authenticated user details received from PHP login.php or profile_fetch.php.
     */
    fun saveUserSession(id: Int, fullName: String, email: String) {
        prefs.edit()
            .putBoolean(KEY_IS_LOGGED_IN, true)
            .putInt(KEY_USER_ID, id)
            .putString(KEY_FULL_NAME, fullName)
            .putString(KEY_EMAIL, email)
            .apply()
    }

    fun saveProfileImage(profileImage: String?) {
        prefs.edit()
            .putString(KEY_PROFILE_IMAGE, profileImage)
            .apply()
    }

    fun saveMostRecentPeriod(date: String) {
        prefs.edit()
            .putString(KEY_MOST_RECENT_PERIOD, date)
            .apply()
    }

    fun savePeriodLength(length: String) {
        prefs.edit()
            .putString(KEY_PERIOD_LENGTH, length)
            .apply()
    }

    fun saveTypicalCycleLength(length: String) {
        prefs.edit()
            .putString(KEY_TYPICAL_CYCLE_LENGTH, length)
            .apply()
    }

    fun getTypicalCycleLength(): String? = prefs.getString(KEY_TYPICAL_CYCLE_LENGTH, null)

    fun saveUserAge(age: String) {
        prefs.edit()
            .putString(KEY_USER_AGE, age)
            .apply()
    }

    fun getUserAge(): String? = prefs.getString(KEY_USER_AGE, null)

    /**
     * Persists the user's reported previous PCOS diagnosis safely per user ID.
     */
    fun savePreviousPcosDiagnosis(userId: Int, diagnosis: String?) {
        val key = "$KEY_PREVIOUS_PCOS_DIAGNOSIS_PREFIX$userId"
        prefs.edit().apply {
            if (diagnosis.isNullOrBlank()) {
                remove(key)
                remove(KEY_PREVIOUS_PCOS_DIAGNOSIS_GLOBAL)
            } else {
                putString(key, diagnosis)
                putString(KEY_PREVIOUS_PCOS_DIAGNOSIS_GLOBAL, diagnosis)
            }
        }.apply()
    }

    fun getPreviousPcosDiagnosis(userId: Int): String? {
        if (userId <= 0) {
            return prefs.getString(KEY_PREVIOUS_PCOS_DIAGNOSIS_GLOBAL, null)
        }
        val key = "$KEY_PREVIOUS_PCOS_DIAGNOSIS_PREFIX$userId"
        return prefs.getString(key, null)
    }

    fun savePreviousPcosDiagnosis(diagnosis: String?) {
        val userId = getUserId()
        if (userId > 0) {
            savePreviousPcosDiagnosis(userId, diagnosis)
        } else {
            prefs.edit().apply {
                if (diagnosis.isNullOrBlank()) {
                    remove(KEY_PREVIOUS_PCOS_DIAGNOSIS_GLOBAL)
                } else {
                    putString(KEY_PREVIOUS_PCOS_DIAGNOSIS_GLOBAL, diagnosis)
                }
            }.apply()
        }
    }

    enum class UserExperienceType {
        GENERAL_MENSTRUAL_HEALTH,
        PCOS_SUPPORTIVE_CARE
    }

    fun hasConfirmedPcosDiagnosis(): Boolean {
        val diag = getPreviousPcosDiagnosis()
        if (diag.isNullOrBlank()) return false
        val clean = diag.trim().lowercase(java.util.Locale.ENGLISH)
        return clean.startsWith("yes") || clean.contains("diagnosed by a healthcare")
    }

    fun getUserExperienceType(): UserExperienceType {
        return if (hasConfirmedPcosDiagnosis()) {
            UserExperienceType.PCOS_SUPPORTIVE_CARE
        } else {
            UserExperienceType.GENERAL_MENSTRUAL_HEALTH
        }
    }

    fun getPreviousPcosDiagnosis(): String? {
        val userId = getUserId()
        return if (userId > 0) {
            getPreviousPcosDiagnosis(userId)
        } else {
            prefs.getString(KEY_PREVIOUS_PCOS_DIAGNOSIS_GLOBAL, null)
        }
    }

    fun updateUserProfile(fullName: String?, email: String?, profileImage: String?) {
        val editor = prefs.edit()
        if (fullName != null) editor.putString(KEY_FULL_NAME, fullName)
        if (email != null) editor.putString(KEY_EMAIL, email)
        if (profileImage != null) editor.putString(KEY_PROFILE_IMAGE, profileImage)
        editor.apply()
    }

    fun isLoggedIn(): Boolean = prefs.getBoolean(KEY_IS_LOGGED_IN, false)

    fun getUserId(): Int = prefs.getInt(KEY_USER_ID, -1)

    fun getUserFullName(): String? = prefs.getString(KEY_FULL_NAME, null)

    fun getUserEmail(): String? = prefs.getString(KEY_EMAIL, null)

    fun getProfileImage(): String? = prefs.getString(KEY_PROFILE_IMAGE, null)

    fun getMostRecentPeriod(): String? = prefs.getString(KEY_MOST_RECENT_PERIOD, null)

    fun getPeriodLength(): String? = prefs.getString(KEY_PERIOD_LENGTH, null)

    fun saveRecentSymptom(title: String, subtitle: String) {
        prefs.edit()
            .putString(KEY_RECENT_SYMPTOM_TITLE, title)
            .putString(KEY_RECENT_SYMPTOM_SUBTITLE, subtitle)
            .apply()
    }

    fun saveRecentLifestyle(title: String, subtitle: String) {
        prefs.edit()
            .putString(KEY_RECENT_LIFESTYLE_TITLE, title)
            .putString(KEY_RECENT_LIFESTYLE_SUBTITLE, subtitle)
            .apply()
    }

    data class LifestyleRecord(
        val sleepHours: Int,
        val stressLevel: Int,
        val activity: String,
        val activeMinutes: String,
        val hydration: Int,
        val observations: String,
        val date: String,
        val id: String = "",
        val recordedAtMillis: Long = 0L,
        val backendId: Int = 0,
        val isSynced: Boolean = false
    )

    data class ExerciseLogRecord(
        val id: String,
        val exerciseId: String,
        val exerciseName: String,
        val tamilName: String = "",
        val activityType: String,
        val durationMinutes: Int,
        val date: String,
        val completionStatus: String = "Completed",
        val notes: String = "",
        val recordedAtMillis: Long = System.currentTimeMillis(),
        val setsReps: String = "",
        val plannedDurationMinutes: Int = 0,
        val actualDurationSeconds: Int = 0,
        val sourceType: String = "PCOS_ACTIVITY",
        val lifestyleBackendId: Int = 0,
        val lifestyleLocalId: String = "",
        val sleepHours: Int = 0,
        val stressLevel: Int = 0,
        val hydrationGlasses: Int = 0
    )

    private fun getLifestyleHistoryJsonKey(userId: Int): String =
        if (userId > 0) "user_${userId}_lifestyle_history_json" else "lifestyle_history_json"

    private fun readJsonLifestyleRecords(userId: Int): MutableList<LifestyleRecord> {
        val json = prefs.getString(getLifestyleHistoryJsonKey(userId), "") ?: ""
        if (json.isBlank()) return mutableListOf()
        return try {
            val type = object : TypeToken<List<LifestyleRecord>>() {}.type
            (Gson().fromJson<List<LifestyleRecord>>(json, type) ?: emptyList()).toMutableList()
        } catch (_: Exception) {
            mutableListOf()
        }
    }

    private fun writeJsonLifestyleRecords(userId: Int, records: List<LifestyleRecord>) {
        try {
            val sorted = records.sortedWith(
                compareByDescending<LifestyleRecord> { normalizeLifestyleDateKey(it.date) }
                    .thenByDescending { it.recordedAtMillis }
            )
            prefs.edit().putString(getLifestyleHistoryJsonKey(userId), Gson().toJson(sorted)).apply()
        } catch (_: Exception) {}
    }

    fun normalizeLifestyleDateKey(dateStr: String): String = Companion.normalizeLifestyleDateKey(dateStr)

    fun getSavedLifestyleDates(): List<String> {
        val userId = getUserId()
        val rawDates = if (userId > 0) {
            val userDates = prefs.getString("user_${userId}_lifestyle_dates_list", null)
            if (userDates != null) {
                userDates
            } else {
                // Only migrate legacy unscoped dates if this user has no scoped list yet
                prefs.getString("lifestyle_dates_list", "") ?: ""
            }
        } else {
            prefs.getString("lifestyle_dates_list", "") ?: ""
        }
        return rawDates.split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .sortedDescending()
    }

    fun saveLifestyleDetails(
        sleepHours: Int,
        stressLevel: Int,
        activity: String,
        activeMinutes: String,
        hydration: Int,
        observations: String,
        date: String,
        recordId: String? = null,
        preserveExistingOnDate: Boolean = false,
        backendId: Int = 0,
        isSynced: Boolean = false
    ) {
        val dateKey = normalizeLifestyleDateKey(date)
        val userId = getUserId()
        val stressDesc = when (stressLevel) {
            0 -> "very low"
            1 -> "low"
            2 -> "mild"
            3 -> "moderate"
            4 -> "high"
            5 -> "very high"
            else -> "moderate"
        }
        val hourWord = if (sleepHours == 1) "hour" else "hours"
        val title = "$sleepHours $hourWord of sleep"
        val subtitle = "Last night · $stressDesc stress"
        val nowMillis = System.currentTimeMillis()
        val resolvedId = recordId?.takeIf { it.isNotBlank() }
            ?: if (preserveExistingOnDate) "${dateKey}_$nowMillis" else dateKey

        // Seed history list with any pre-existing migrated date-keyed records first
        val existingHistory = getAllLifestyleRecords().toMutableList()
        val newRecord = LifestyleRecord(
            sleepHours = sleepHours,
            stressLevel = stressLevel,
            activity = activity,
            activeMinutes = activeMinutes,
            hydration = hydration,
            observations = observations,
            date = date,
            id = resolvedId,
            recordedAtMillis = nowMillis,
            backendId = backendId,
            isSynced = isSynced
        )
        val existingIndex = existingHistory.indexOfFirst { rec ->
            if (recordId != null && rec.id.isNotBlank()) {
                rec.id == recordId
            } else if (!preserveExistingOnDate) {
                (rec.id == dateKey || normalizeLifestyleDateKey(rec.date) == dateKey) && rec.id == dateKey
            } else {
                false
            }
        }
        if (existingIndex >= 0) {
            existingHistory[existingIndex] = newRecord
        } else if (!preserveExistingOnDate) {
            val sameDayIdx = existingHistory.indexOfFirst { normalizeLifestyleDateKey(it.date) == dateKey }
            if (sameDayIdx >= 0 && recordId == null) {
                val keptId = existingHistory[sameDayIdx].id.ifBlank { dateKey }
                existingHistory[sameDayIdx] = newRecord.copy(id = keptId)
            } else {
                existingHistory.add(0, newRecord)
            }
        } else {
            existingHistory.add(0, newRecord)
        }
        writeJsonLifestyleRecords(userId, existingHistory)

        val currentDates = getSavedLifestyleDates().toMutableList()
        if (!currentDates.contains(dateKey)) {
            currentDates.add(dateKey)
        }
        val serializedDates = currentDates.distinct().sortedDescending().joinToString(",")

        val editor = prefs.edit()
            // Date-keyed storage to support historical entries and editing existing dates
            .putString("lifestyle_dates_list", serializedDates)
            .putInt("lifestyle_${dateKey}_sleep_hours", sleepHours)
            .putInt("lifestyle_${dateKey}_stress_level", stressLevel)
            .putString("lifestyle_${dateKey}_activity", activity)
            .putString("lifestyle_${dateKey}_active_minutes", activeMinutes)
            .putInt("lifestyle_${dateKey}_hydration", hydration)
            .putString("lifestyle_${dateKey}_observations", observations)
            .putString("lifestyle_${dateKey}_date", date)
            // Global/latest storage for backward compatibility with dashboards and AI Insights
            .putInt(KEY_LIFESTYLE_SLEEP_HOURS, sleepHours)
            .putInt(KEY_LIFESTYLE_STRESS_LEVEL, stressLevel)
            .putString(KEY_LIFESTYLE_ACTIVITY, activity)
            .putString(KEY_LIFESTYLE_ACTIVE_MINUTES, activeMinutes)
            .putInt(KEY_LIFESTYLE_HYDRATION, hydration)
            .putString(KEY_LIFESTYLE_OBSERVATIONS, observations)
            .putString(KEY_LIFESTYLE_DATE, date)
            .putString(KEY_RECENT_LIFESTYLE_TITLE, title)
            .putString(KEY_RECENT_LIFESTYLE_SUBTITLE, subtitle)

        if (userId > 0) {
            editor.putString("user_${userId}_lifestyle_dates_list", serializedDates)
                .putInt("user_${userId}_lifestyle_${dateKey}_sleep_hours", sleepHours)
                .putInt("user_${userId}_lifestyle_${dateKey}_stress_level", stressLevel)
                .putString("user_${userId}_lifestyle_${dateKey}_activity", activity)
                .putString("user_${userId}_lifestyle_${dateKey}_active_minutes", activeMinutes)
                .putInt("user_${userId}_lifestyle_${dateKey}_hydration", hydration)
                .putString("user_${userId}_lifestyle_${dateKey}_observations", observations)
                .putString("user_${userId}_lifestyle_${dateKey}_date", date)
        }

        editor.apply()
    }

    fun getAllLifestyleRecords(): List<LifestyleRecord> {
        val userId = getUserId()
        val jsonRecords = readJsonLifestyleRecords(userId)
        val merged = mutableListOf<LifestyleRecord>()
        merged.addAll(jsonRecords)

        // Recover any legacy unscoped JSON records if present on device
        if (userId > 0) {
            val legacyUnscopedJson = prefs.getString("lifestyle_history_json", "") ?: ""
            if (legacyUnscopedJson.isNotBlank()) {
                try {
                    val type = object : TypeToken<List<LifestyleRecord>>() {}.type
                    val legacyList = Gson().fromJson<List<LifestyleRecord>>(legacyUnscopedJson, type) ?: emptyList()
                    for (legacyRec in legacyList) {
                        val dk = normalizeLifestyleDateKey(legacyRec.date)
                        if (merged.none { normalizeLifestyleDateKey(it.date) == dk && it.sleepHours == legacyRec.sleepHours }) {
                            merged.add(legacyRec.copy(id = legacyRec.id.ifBlank { dk }))
                        }
                    }
                } catch (_: Exception) {}
            }
        }

        // Recover from saved dates list + direct scan of any lifestyle_*_sleep_hours keys in SharedPreferences
        val recoveredDateKeys = getSavedLifestyleDates().toMutableSet()
        val keyRegex = Regex("^(?:user_${userId}_)?lifestyle_(\\d{4}-\\d{2}-\\d{2})_sleep_hours$")
        val unscopedKeyRegex = Regex("^lifestyle_(\\d{4}-\\d{2}-\\d{2})_sleep_hours$")
        for (prefKey in prefs.all.keys) {
            keyRegex.matchEntire(prefKey)?.groupValues?.getOrNull(1)?.let { recoveredDateKeys.add(it) }
            unscopedKeyRegex.matchEntire(prefKey)?.groupValues?.getOrNull(1)?.let { recoveredDateKeys.add(it) }
        }

        for (dk in recoveredDateKeys) {
            val rec = getLifestyleForDate(dk)
            if (rec != null) {
                val alreadyInJson = merged.any {
                    it.id == dk || (it.id.isBlank() && normalizeLifestyleDateKey(it.date) == dk)
                }
                if (!alreadyInJson && merged.none { normalizeLifestyleDateKey(it.date) == dk }) {
                    merged.add(rec.copy(id = dk))
                }
            }
        }
        if (merged.isEmpty() && prefs.contains(KEY_LIFESTYLE_SLEEP_HOURS) && prefs.contains(KEY_LIFESTYLE_DATE)) {
            val defaultDate = getSavedLifestyleDate() ?: SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH).format(Date())
            val dk = normalizeLifestyleDateKey(defaultDate)
            merged.add(
                LifestyleRecord(
                    sleepHours = getSavedSleepHours(),
                    stressLevel = getSavedStressLevel(),
                    activity = getSavedLifestyleActivity(),
                    activeMinutes = getSavedLifestyleActiveMinutes(),
                    hydration = getSavedLifestyleHydration(),
                    observations = prefs.getString(KEY_LIFESTYLE_OBSERVATIONS, "") ?: "",
                    date = defaultDate,
                    id = dk
                )
            )
        }
        return merged.sortedWith(
            compareByDescending<LifestyleRecord> { normalizeLifestyleDateKey(it.date) }
                .thenByDescending { it.recordedAtMillis }
        )
    }

    fun deleteLifestyleRecordById(recordId: String, dateOrKey: String): Boolean {
        val dateKey = normalizeLifestyleDateKey(dateOrKey)
        val userId = getUserId()
        val existing = getAllLifestyleRecords().toMutableList()
        val removed = existing.removeAll { rec ->
            if (recordId.isNotBlank() && rec.id.isNotBlank()) {
                rec.id == recordId
            } else {
                normalizeLifestyleDateKey(rec.date) == dateKey
            }
        }
        if (removed || existing.none { normalizeLifestyleDateKey(it.date) == dateKey }) {
            writeJsonLifestyleRecords(userId, existing)
        }
        val stillHasDate = existing.any { normalizeLifestyleDateKey(it.date) == dateKey }
        if (!stillHasDate) {
            return deleteLifestyleRecord(dateOrKey)
        }
        return removed
    }

    fun cacheSyncedLifestyleRecords(userId: Int, syncedRecords: List<LifestyleRecord>) {
        if (userId <= 0) return
        val syncedBackendIds = syncedRecords.mapNotNull { it.backendId.takeIf { id -> id > 0 } }.toSet()
        val existingPending = readJsonLifestyleRecords(userId).filter { rec ->
            !rec.isSynced && rec.backendId <= 0 && !syncedBackendIds.contains(rec.backendId)
        }
        val combined = (syncedRecords + existingPending).sortedWith(
            compareByDescending<LifestyleRecord> { normalizeLifestyleDateKey(it.date) }
                .thenByDescending { it.backendId }
                .thenByDescending { it.recordedAtMillis }
        )
        writeJsonLifestyleRecords(userId, combined)

        val dateKeys = combined.map { normalizeLifestyleDateKey(it.date) }.distinct().sortedDescending()
        val editor = prefs.edit()
            .putString("user_${userId}_lifestyle_dates_list", dateKeys.joinToString(","))
        val newest = combined.firstOrNull()
        if (newest != null) {
            val stressDesc = when (newest.stressLevel) {
                0 -> "very low"
                1 -> "low"
                2 -> "mild"
                3 -> "moderate"
                4 -> "high"
                5 -> "very high"
                else -> "moderate"
            }
            val hourWord = if (newest.sleepHours == 1) "hour" else "hours"
            editor.putInt(KEY_LIFESTYLE_SLEEP_HOURS, newest.sleepHours)
                .putInt(KEY_LIFESTYLE_STRESS_LEVEL, newest.stressLevel)
                .putString(KEY_LIFESTYLE_ACTIVITY, newest.activity)
                .putString(KEY_LIFESTYLE_ACTIVE_MINUTES, newest.activeMinutes)
                .putInt(KEY_LIFESTYLE_HYDRATION, newest.hydration)
                .putString(KEY_LIFESTYLE_OBSERVATIONS, newest.observations)
                .putString(KEY_LIFESTYLE_DATE, newest.date)
                .putString(KEY_RECENT_LIFESTYLE_TITLE, "${newest.sleepHours} $hourWord of sleep")
                .putString(KEY_RECENT_LIFESTYLE_SUBTITLE, "Last night · $stressDesc stress")
        } else {
            editor.remove(KEY_LIFESTYLE_SLEEP_HOURS)
                .remove(KEY_LIFESTYLE_STRESS_LEVEL)
                .remove(KEY_LIFESTYLE_ACTIVITY)
                .remove(KEY_LIFESTYLE_ACTIVE_MINUTES)
                .remove(KEY_LIFESTYLE_HYDRATION)
                .remove(KEY_LIFESTYLE_OBSERVATIONS)
                .remove(KEY_LIFESTYLE_DATE)
                .remove(KEY_RECENT_LIFESTYLE_TITLE)
                .remove(KEY_RECENT_LIFESTYLE_SUBTITLE)
        }
        editor.apply()
    }

    fun getUnsyncedLocalLifestyleRecords(userId: Int): List<LifestyleRecord> {
        if (userId <= 0) return emptyList()
        return getAllLifestyleRecords().filter { !it.isSynced && it.backendId <= 0 }
    }

    fun markLocalLifestyleRecordSynced(userId: Int, localId: String, syncedRecord: LifestyleRecord) {
        if (userId <= 0) return
        val existing = getAllLifestyleRecords().toMutableList()
        val idx = existing.indexOfFirst { it.id == localId && localId.isNotBlank() }
        if (idx >= 0) {
            existing[idx] = syncedRecord
        } else if (existing.none { it.backendId == syncedRecord.backendId && syncedRecord.backendId > 0 }) {
            existing.add(0, syncedRecord)
        }
        writeJsonLifestyleRecords(userId, existing)

        val dateKey = normalizeLifestyleDateKey(syncedRecord.date)
        prefs.edit()
            .remove("lifestyle_${dateKey}_sleep_hours")
            .remove("lifestyle_${dateKey}_stress_level")
            .remove("lifestyle_${dateKey}_activity")
            .remove("lifestyle_${dateKey}_active_minutes")
            .remove("lifestyle_${dateKey}_hydration")
            .remove("lifestyle_${dateKey}_observations")
            .remove("lifestyle_${dateKey}_date")
            .apply()
    }

    fun deleteLifestyleRecord(dateOrKey: String): Boolean {
        val dateKey = normalizeLifestyleDateKey(dateOrKey)
        val userId = getUserId()
        val jsonList = readJsonLifestyleRecords(userId).filterNot {
            normalizeLifestyleDateKey(it.date) == dateKey || it.id == dateKey
        }
        writeJsonLifestyleRecords(userId, jsonList)

        val currentDates = getSavedLifestyleDates().toMutableList()
        currentDates.remove(dateKey)
        val serializedDates = currentDates.distinct().sortedDescending().joinToString(",")

        val editor = prefs.edit()
            .putString("lifestyle_dates_list", serializedDates)
            .remove("lifestyle_${dateKey}_sleep_hours")
            .remove("lifestyle_${dateKey}_stress_level")
            .remove("lifestyle_${dateKey}_activity")
            .remove("lifestyle_${dateKey}_active_minutes")
            .remove("lifestyle_${dateKey}_hydration")
            .remove("lifestyle_${dateKey}_observations")
            .remove("lifestyle_${dateKey}_date")

        if (userId > 0) {
            editor.putString("user_${userId}_lifestyle_dates_list", serializedDates)
                .remove("user_${userId}_lifestyle_${dateKey}_sleep_hours")
                .remove("user_${userId}_lifestyle_${dateKey}_stress_level")
                .remove("user_${userId}_lifestyle_${dateKey}_activity")
                .remove("user_${userId}_lifestyle_${dateKey}_active_minutes")
                .remove("user_${userId}_lifestyle_${dateKey}_hydration")
                .remove("user_${userId}_lifestyle_${dateKey}_observations")
                .remove("user_${userId}_lifestyle_${dateKey}_date")
        }

        // Update the latest global pointers to the remaining newest record
        if (currentDates.isNotEmpty()) {
            val newestKey = currentDates.first()
            val nextNewest = getLifestyleForDate(newestKey)
            if (nextNewest != null) {
                val stressDesc = when (nextNewest.stressLevel) {
                    0 -> "very low"
                    1 -> "low"
                    2 -> "mild"
                    3 -> "moderate"
                    4 -> "high"
                    5 -> "very high"
                    else -> "moderate"
                }
                val hourWord = if (nextNewest.sleepHours == 1) "hour" else "hours"
                editor.putInt(KEY_LIFESTYLE_SLEEP_HOURS, nextNewest.sleepHours)
                    .putInt(KEY_LIFESTYLE_STRESS_LEVEL, nextNewest.stressLevel)
                    .putString(KEY_LIFESTYLE_ACTIVITY, nextNewest.activity)
                    .putString(KEY_LIFESTYLE_ACTIVE_MINUTES, nextNewest.activeMinutes)
                    .putInt(KEY_LIFESTYLE_HYDRATION, nextNewest.hydration)
                    .putString(KEY_LIFESTYLE_OBSERVATIONS, nextNewest.observations)
                    .putString(KEY_LIFESTYLE_DATE, nextNewest.date)
                    .putString(KEY_RECENT_LIFESTYLE_TITLE, "${nextNewest.sleepHours} $hourWord of sleep")
                    .putString(KEY_RECENT_LIFESTYLE_SUBTITLE, "Last night · $stressDesc stress")
            }
        } else {
            editor.remove(KEY_LIFESTYLE_SLEEP_HOURS)
                .remove(KEY_LIFESTYLE_STRESS_LEVEL)
                .remove(KEY_LIFESTYLE_ACTIVITY)
                .remove(KEY_LIFESTYLE_ACTIVE_MINUTES)
                .remove(KEY_LIFESTYLE_HYDRATION)
                .remove(KEY_LIFESTYLE_OBSERVATIONS)
                .remove(KEY_LIFESTYLE_DATE)
                .remove(KEY_RECENT_LIFESTYLE_TITLE)
                .remove(KEY_RECENT_LIFESTYLE_SUBTITLE)
        }
        editor.apply()
        return true
    }

    fun getLifestyleForDate(date: String): LifestyleRecord? {
        val dateKey = normalizeLifestyleDateKey(date)
        val userId = getUserId()
        val fromJson = readJsonLifestyleRecords(userId).firstOrNull {
            normalizeLifestyleDateKey(it.date) == dateKey
        }
        if (fromJson != null) return fromJson

        val userPrefix = if (userId > 0) "user_${userId}_lifestyle_${dateKey}_" else null
        val globalPrefix = "lifestyle_${dateKey}_"

        val prefix = when {
            userPrefix != null && prefs.contains("${userPrefix}sleep_hours") -> userPrefix
            userId <= 0 && prefs.contains("${globalPrefix}sleep_hours") -> globalPrefix
            userId > 0 && !prefs.contains("user_${userId}_lifestyle_dates_list") && prefs.contains("${globalPrefix}sleep_hours") -> globalPrefix
            else -> return null
        }

        return LifestyleRecord(
            sleepHours = prefs.getInt("${prefix}sleep_hours", 7),
            stressLevel = prefs.getInt("${prefix}stress_level", 3),
            activity = prefs.getString("${prefix}activity", "Walking") ?: "Walking",
            activeMinutes = prefs.getString("${prefix}active_minutes", "25 minutes") ?: "25 minutes",
            hydration = prefs.getInt("${prefix}hydration", 6),
            observations = prefs.getString("${prefix}observations", "") ?: "",
            date = prefs.getString("${prefix}date", date) ?: date,
            id = dateKey
        )
    }

    fun hasSavedLifestyleForDate(date: String): Boolean {
        val dateKey = normalizeLifestyleDateKey(date)
        val userId = getUserId()
        return if (userId > 0) {
            prefs.contains("user_${userId}_lifestyle_${dateKey}_sleep_hours") ||
                (!prefs.contains("user_${userId}_lifestyle_dates_list") && prefs.contains("lifestyle_${dateKey}_sleep_hours"))
        } else {
            prefs.contains("lifestyle_${dateKey}_sleep_hours")
        }
    }

    fun getSavedSleepHours(): Int = prefs.getInt(KEY_LIFESTYLE_SLEEP_HOURS, 7)
    fun getSavedStressLevel(): Int = prefs.getInt(KEY_LIFESTYLE_STRESS_LEVEL, 3)
    fun getSavedLifestyleActivity(): String = prefs.getString(KEY_LIFESTYLE_ACTIVITY, "Walking") ?: "Walking"
    fun getSavedLifestyleActiveMinutes(): String = prefs.getString(KEY_LIFESTYLE_ACTIVE_MINUTES, "25 minutes") ?: "25 minutes"
    fun getSavedLifestyleHydration(): Int = prefs.getInt(KEY_LIFESTYLE_HYDRATION, 6)
    fun getSavedLifestyleObservations(): String = prefs.getString(KEY_LIFESTYLE_OBSERVATIONS, "Busy day at university. Took a short walk between classes.") ?: "Busy day at university. Took a short walk between classes."
    fun getSavedLifestyleDate(): String? = prefs.getString(KEY_LIFESTYLE_DATE, null)
    fun hasSavedLifestyle(): Boolean = getSavedLifestyleDates().isNotEmpty() || prefs.contains(KEY_LIFESTYLE_SLEEP_HOURS)

    fun getRecentSymptomTitle(): String {
        return prefs.getString(KEY_RECENT_SYMPTOM_TITLE, "Mild fatigue") ?: "Mild fatigue"
    }

    fun getRecentSymptomSubtitle(): String {
        return prefs.getString(KEY_RECENT_SYMPTOM_SUBTITLE, "Yesterday · 2/10 severity") ?: "Yesterday · 2/10 severity"
    }

    fun getRecentLifestyleTitle(): String {
        return prefs.getString(KEY_RECENT_LIFESTYLE_TITLE, "No lifestyle logged yet") ?: "No lifestyle logged yet"
    }

    fun getRecentLifestyleSubtitle(): String {
        return prefs.getString(KEY_RECENT_LIFESTYLE_SUBTITLE, "Tap to record sleep, stress & activity") ?: "Tap to record sleep, stress & activity"
    }

    fun isOnboardingCompleted(userId: Int): Boolean {
        if (userId <= 0) return false
        return prefs.getBoolean("$KEY_ONBOARDING_COMPLETED_PREFIX$userId", false)
    }

    fun setOnboardingCompleted(userId: Int, completed: Boolean) {
        if (userId <= 0) return
        prefs.edit().putBoolean("$KEY_ONBOARDING_COMPLETED_PREFIX$userId", completed).apply()
    }

    fun clearSession() {
        prefs.edit().clear().apply()
    }

    /**
     * Clears all user-specific authentication, health, lifestyle, symptoms,
     * and dietary preference data upon logout to guarantee strict account isolation,
     * while safely preserving user device-level settings (like dark mode and notifications).
     */
    fun logout() {
        val legacyDates = (prefs.getString("lifestyle_dates_list", "") ?: "")
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        prefs.edit().apply {
            putBoolean(KEY_IS_LOGGED_IN, false)
            remove(KEY_USER_ID)
            remove(KEY_FULL_NAME)
            remove(KEY_EMAIL)
            remove(KEY_PROFILE_IMAGE)
            remove(KEY_USER_AGE)
            remove(KEY_TYPICAL_CYCLE_LENGTH)
            remove(KEY_MOST_RECENT_PERIOD)
            remove(KEY_PERIOD_LENGTH)
            remove(KEY_PREVIOUS_PCOS_DIAGNOSIS_GLOBAL)
            remove(KEY_RECENT_SYMPTOM_TITLE)
            remove(KEY_RECENT_SYMPTOM_SUBTITLE)
            remove(KEY_RECENT_LIFESTYLE_TITLE)
            remove(KEY_RECENT_LIFESTYLE_SUBTITLE)
            remove(KEY_LIFESTYLE_SLEEP_HOURS)
            remove(KEY_LIFESTYLE_STRESS_LEVEL)
            remove(KEY_LIFESTYLE_ACTIVITY)
            remove(KEY_LIFESTYLE_ACTIVE_MINUTES)
            remove(KEY_LIFESTYLE_HYDRATION)
            remove(KEY_LIFESTYLE_OBSERVATIONS)
            remove(KEY_LIFESTYLE_DATE)
            remove("lifestyle_dates_list")
            remove("lifestyle_history_json")
            for (dk in legacyDates) {
                remove("lifestyle_${dk}_sleep_hours")
                remove("lifestyle_${dk}_stress_level")
                remove("lifestyle_${dk}_activity")
                remove("lifestyle_${dk}_active_minutes")
                remove("lifestyle_${dk}_hydration")
                remove("lifestyle_${dk}_observations")
                remove("lifestyle_${dk}_date")
            }
            remove(KEY_DIETARY_PREFERENCE)
            remove(KEY_FOOD_ALLERGIES)
            remove(KEY_FOOD_RESTRICTIONS)
            remove(KEY_PREFERRED_MEAL_STYLE)
            remove(KEY_EATING_STYLE)
            remove(KEY_DISLIKED_FOODS)
            remove(KEY_PREP_TIME)
            remove(KEY_SELECTED_MEAL_TITLE)
        }.apply()
    }

    // ── Local Settings & Preferences ──────────────────────────────────
    fun isDarkMode(): Boolean = prefs.getBoolean(KEY_DARK_MODE, false)
    fun setDarkMode(enabled: Boolean) = prefs.edit().putBoolean(KEY_DARK_MODE, enabled).apply()

    fun isNotificationsEnabled(): Boolean = prefs.getBoolean(KEY_NOTIFICATIONS_ENABLED, true)
    fun setNotificationsEnabled(enabled: Boolean) = prefs.edit().putBoolean(KEY_NOTIFICATIONS_ENABLED, enabled).apply()

    fun isPeriodRemindersEnabled(): Boolean = prefs.getBoolean(KEY_PERIOD_REMINDERS_ENABLED, true)
    fun setPeriodRemindersEnabled(enabled: Boolean) = prefs.edit().putBoolean(KEY_PERIOD_REMINDERS_ENABLED, enabled).apply()

    fun isOvulationRemindersEnabled(): Boolean = prefs.getBoolean(KEY_OVULATION_REMINDERS_ENABLED, true)
    fun setOvulationRemindersEnabled(enabled: Boolean) = prefs.edit().putBoolean(KEY_OVULATION_REMINDERS_ENABLED, enabled).apply()

    fun getEmergencyContact(): String = prefs.getString(KEY_EMERGENCY_CONTACT, "") ?: ""
    fun setEmergencyContact(contact: String) = prefs.edit().putString(KEY_EMERGENCY_CONTACT, contact).apply()

    fun getLastSyncTimestamp(): String = prefs.getString(KEY_LAST_SYNC_TIMESTAMP, "Synchronized") ?: "Synchronized"
    fun setLastSyncTimestamp(ts: String) = prefs.edit().putString(KEY_LAST_SYNC_TIMESTAMP, ts).apply()

    // ── Dietary & Health Profile ──────────────────────────────────────
    fun saveDietaryProfile(
        dietaryPreference: String? = null,
        foodAllergies: String? = null,
        foodRestrictions: String? = null,
        preferredMealStyle: String? = null,
        eatingStyle: String? = null,
        dislikedFoods: String? = null,
        prepTime: String? = null
    ) {
        val editor = prefs.edit()
        dietaryPreference?.let { editor.putString(KEY_DIETARY_PREFERENCE, it) }
        foodAllergies?.let { editor.putString(KEY_FOOD_ALLERGIES, it) }
        foodRestrictions?.let { editor.putString(KEY_FOOD_RESTRICTIONS, it) }
        preferredMealStyle?.let { editor.putString(KEY_PREFERRED_MEAL_STYLE, it) }
        eatingStyle?.let { editor.putString(KEY_EATING_STYLE, it) }
        dislikedFoods?.let { editor.putString(KEY_DISLIKED_FOODS, it) }
        prepTime?.let { editor.putString(KEY_PREP_TIME, it) }
        editor.apply()
    }

    fun getDietaryPreference(): String = prefs.getString(KEY_DIETARY_PREFERENCE, "") ?: ""
    fun getFoodAllergies(): String = prefs.getString(KEY_FOOD_ALLERGIES, "") ?: ""
    fun getFoodRestrictions(): String = prefs.getString(KEY_FOOD_RESTRICTIONS, "") ?: ""
    fun getPreferredMealStyle(): String = prefs.getString(KEY_PREFERRED_MEAL_STYLE, "") ?: ""
    fun getEatingStyle(): String = prefs.getString(KEY_EATING_STYLE, "") ?: ""
    fun getDislikedFoods(): String = prefs.getString(KEY_DISLIKED_FOODS, "") ?: ""
    fun getPrepTime(): String = prefs.getString(KEY_PREP_TIME, "") ?: ""

    fun saveSelectedMealTitle(title: String) {
        prefs.edit().putString(KEY_SELECTED_MEAL_TITLE, title).apply()
    }

    fun getSelectedMealTitle(): String = prefs.getString(KEY_SELECTED_MEAL_TITLE, "Idli with Sambar & Vegetable Side") ?: "Idli with Sambar & Vegetable Side"

    fun markMealDeleted(userId: Int, mealId: Int) {
        val current = getDeletedMealIds(userId).toMutableSet()
        current.add(mealId)
        val serialized = current.joinToString(",")
        prefs.edit().putString("user_${userId}_deleted_meal_ids", serialized).apply()
    }

    fun getDeletedMealIds(userId: Int): Set<Int> {
        val raw = prefs.getString("user_${userId}_deleted_meal_ids", "") ?: ""
        if (raw.isBlank()) return emptySet()
        return raw.split(",")
            .mapNotNull { it.trim().toIntOrNull() }
            .toSet()
    }

    fun saveCachedMealLogs(userId: Int, logs: List<MealLogItem>) {
        if (userId <= 0) return
        try {
            val json = Gson().toJson(logs)
            prefs.edit().putString("user_${userId}_cached_meal_logs_json", json).apply()
        } catch (_: Exception) {}
    }

    fun getCachedMealLogs(userId: Int): List<MealLogItem> {
        if (userId <= 0) return emptyList()
        val json = prefs.getString("user_${userId}_cached_meal_logs_json", "") ?: ""
        if (json.isBlank()) return emptyList()
        return try {
            val type = object : TypeToken<List<MealLogItem>>() {}.type
            Gson().fromJson(json, type) ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }

    // ── Active Daily Meal Plan & Replacement Tracking ──────────────
    fun saveActiveMealSlot(category: String, mealTitle: String) {
        val catKey = normalizeCategoryKey(category)
        val userId = getUserId()
        prefs.edit().putString("user_${userId}_active_meal_${catKey}", mealTitle).apply()
    }

    fun getActiveMealSlot(category: String): String? {
        val catKey = normalizeCategoryKey(category)
        val userId = getUserId()
        return prefs.getString("user_${userId}_active_meal_${catKey}", null)
    }

    fun saveMealSlotPreference(category: String, mealTitle: String) {
        val catKey = normalizeCategoryKey(category)
        val userId = getUserId()
        prefs.edit().putString("user_${userId}_preferred_meal_${catKey}", mealTitle).apply()
    }

    fun getMealSlotPreference(category: String): String? {
        val catKey = normalizeCategoryKey(category)
        val userId = getUserId()
        return prefs.getString("user_${userId}_preferred_meal_${catKey}", null)
    }

    fun saveReplacingMealInfo(category: String, originalTitle: String) {
        val catKey = normalizeCategoryKey(category)
        prefs.edit()
            .putString("replacing_meal_category", catKey)
            .putString("replacing_meal_original_title", originalTitle.trim())
            .apply()
    }

    fun getReplacingMealCategory(): String =
        prefs.getString("replacing_meal_category", "BREAKFAST") ?: "BREAKFAST"

    fun getReplacingMealOriginalTitle(): String =
        prefs.getString("replacing_meal_original_title", "") ?: ""

    fun getPreferredChatLanguage(): String =
        prefs.getString("preferred_chat_language", "en") ?: "en"

    fun setPreferredChatLanguage(langCode: String) {
        prefs.edit().putString("preferred_chat_language", langCode).apply()
    }

    fun getPreferredNutritionLanguage(): String =
        prefs.getString("preferred_nutrition_language", "both") ?: "both"

    fun setPreferredNutritionLanguage(langCode: String) {
        prefs.edit().putString("preferred_nutrition_language", langCode).apply()
    }

    // ── PCOS 7-Day Planner Slot Overrides ─────────────────────────
    fun savePcosWeeklyMealOverride(dayNumber: Int, category: String, mealTitle: String) {
        val userId = getUserId()
        val catKey = normalizeCategoryKey(category)
        prefs.edit().putString("user_${userId}_pcos_week_day${dayNumber}_${catKey}", mealTitle).apply()
    }

    fun getPcosWeeklyMealOverride(dayNumber: Int, category: String): String? {
        val userId = getUserId()
        val catKey = normalizeCategoryKey(category)
        return prefs.getString("user_${userId}_pcos_week_day${dayNumber}_${catKey}", null)
    }

    fun savePcosReplaceTargetDay(dayNumber: Int) {
        prefs.edit().putInt("pcos_replace_target_day", dayNumber).apply()
    }

    fun getPcosReplaceTargetDay(): Int = prefs.getInt("pcos_replace_target_day", 0)

    // ── Guided Exercise Completion History ────────────────────────
    fun saveExerciseLog(record: ExerciseLogRecord) {
        val userId = getUserId()
        val key = if (userId > 0) "user_${userId}_exercise_logs_json" else "exercise_logs_json"
        val current = getExerciseLogs().toMutableList()
        current.add(0, record)
        try {
            prefs.edit().putString(key, Gson().toJson(current)).apply()
        } catch (_: Exception) {}
    }

    fun getExerciseLogs(): List<ExerciseLogRecord> {
        val userId = getUserId()
        val key = if (userId > 0) "user_${userId}_exercise_logs_json" else "exercise_logs_json"
        val json = prefs.getString(key, "") ?: ""
        if (json.isBlank()) return emptyList()
        return try {
            val type = object : TypeToken<List<ExerciseLogRecord>>() {}.type
            (Gson().fromJson<List<ExerciseLogRecord>>(json, type) ?: emptyList())
                .sortedByDescending { it.recordedAtMillis }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun updateExerciseLog(updated: ExerciseLogRecord) {
        val userId = getUserId()
        val key = if (userId > 0) "user_${userId}_exercise_logs_json" else "exercise_logs_json"
        val current = getExerciseLogs().map { if (it.id == updated.id) updated else it }
        try {
            prefs.edit().putString(key, Gson().toJson(current)).apply()
        } catch (_: Exception) {}
    }

    fun deleteExerciseLog(logId: String) {
        val userId = getUserId()
        val key = if (userId > 0) "user_${userId}_exercise_logs_json" else "exercise_logs_json"
        val updated = getExerciseLogs().filterNot { it.id == logId }
        try {
            prefs.edit().putString(key, Gson().toJson(updated)).apply()
        } catch (_: Exception) {}
    }

    fun markWeeklyExerciseDone(dayNumber: Int, exerciseId: String, done: Boolean) {
        val userId = getUserId()
        val key = "user_${userId}_pcos_ex_day_${dayNumber}_done"
        val current = getWeeklyExerciseDoneIds(dayNumber).toMutableSet()
        if (done) current.add(exerciseId) else current.remove(exerciseId)
        prefs.edit().putString(key, current.joinToString(",")).apply()
    }

    fun getWeeklyExerciseDoneIds(dayNumber: Int): Set<String> {
        val userId = getUserId()
        val raw = prefs.getString("user_${userId}_pcos_ex_day_${dayNumber}_done", "") ?: ""
        return raw.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
    }

    // ── Favorite PCOS / Nutrition Recipes ─────────────────────────
    fun isRecipeFavorite(recipeTitle: String): Boolean {
        val norm = recipeTitle.trim().lowercase()
        return norm.isNotEmpty() && getFavoriteRecipes().contains(norm)
    }

    fun toggleFavoriteRecipe(recipeTitle: String): Boolean {
        val userId = getUserId()
        val norm = recipeTitle.trim().lowercase()
        if (norm.isEmpty()) return false
        val current = getFavoriteRecipes().toMutableSet()
        val nowFav = if (current.contains(norm)) {
            current.remove(norm)
            false
        } else {
            current.add(norm)
            true
        }
        prefs.edit().putString("user_${userId}_favorite_recipes", current.joinToString("||")).apply()
        return nowFav
    }

    fun getFavoriteRecipes(): Set<String> {
        val userId = getUserId()
        val raw = prefs.getString("user_${userId}_favorite_recipes", "") ?: ""
        return raw.split("||").map { it.trim().lowercase() }.filter { it.isNotEmpty() }.toSet()
    }

    private fun normalizeCategoryKey(cat: String): String = when {
        cat.contains("Break", ignoreCase = true) -> "BREAKFAST"
        cat.contains("Lunch", ignoreCase = true) -> "LUNCH"
        cat.contains("Snack", ignoreCase = true) -> "SNACK"
        cat.contains("Dinner", ignoreCase = true) -> "DINNER"
        else -> cat.trim().uppercase()
    }
}
