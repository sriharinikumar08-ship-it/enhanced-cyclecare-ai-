package com.simats.enhancedcyclecareai.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.simats.enhancedcyclecareai.data.session.SessionManager
import com.simats.enhancedcyclecareai.domain.guidance.FinishSessionOutcome
import com.simats.enhancedcyclecareai.domain.guidance.PhysicalActivityCategory
import com.simats.enhancedcyclecareai.domain.guidance.StepUpdateOutcome
import com.simats.enhancedcyclecareai.domain.guidance.WalkingDailyState
import com.simats.enhancedcyclecareai.domain.guidance.WalkingDayRecord
import com.simats.enhancedcyclecareai.domain.guidance.WalkingProgressSummary
import com.simats.enhancedcyclecareai.domain.guidance.WalkingSessionRecord
import com.simats.enhancedcyclecareai.domain.guidance.WalkingStepCounterReducer

class WalkingStepRepository private constructor(
    private val context: Context
) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("cyclecare_walking_steps", Context.MODE_PRIVATE)
    private val gson = Gson()

    private fun prefixFor(userId: Int): String =
        if (userId > 0) "user_${userId}_" else "user_default_"

    private fun currentUserId(): Int =
        SessionManager.getInstance(context).getUserId()

    fun getDailyState(
        userId: Int = currentUserId(),
        nowMillis: Long = System.currentTimeMillis()
    ): WalkingDailyState {
        val prefix = prefixFor(userId)
        val raw = prefs.getString("${prefix}daily_state_json", null)
        val todayKey = WalkingStepCounterReducer.formatDateKey(nowMillis)
        val parsed = if (!raw.isNullOrBlank()) {
            try {
                gson.fromJson(raw, WalkingDailyState::class.java)
            } catch (_: Exception) {
                null
            }
        } else null

        val state = parsed ?: WalkingDailyState(dateKey = todayKey)
        if (state.dateKey != todayKey) {
            val history = getHistoryDays(userId)
            val sessions = getSessionRecords(userId)
            val (rolled, updatedHistory) = WalkingStepCounterReducer.ensureDateRolledOver(
                state = state,
                todayDateKey = todayKey,
                historyDays = history,
                sessions = sessions,
                nowMillis = nowMillis
            )
            saveAll(userId, rolled, updatedHistory, sessions)
            return rolled
        }
        return state
    }

    fun getHistoryDays(userId: Int = currentUserId()): List<WalkingDayRecord> {
        val raw = prefs.getString("${prefixFor(userId)}day_history_json", null) ?: return emptyList()
        return try {
            val type = object : TypeToken<List<WalkingDayRecord>>() {}.type
            gson.fromJson<List<WalkingDayRecord>>(raw, type).orEmpty().sortedByDescending { it.dateKey }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun getSessionRecords(userId: Int = currentUserId()): List<WalkingSessionRecord> {
        val raw = prefs.getString("${prefixFor(userId)}sessions_json", null) ?: return emptyList()
        return try {
            val type = object : TypeToken<List<WalkingSessionRecord>>() {}.type
            gson.fromJson<List<WalkingSessionRecord>>(raw, type).orEmpty().sortedByDescending { it.startTimeMillis }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun saveAll(
        userId: Int,
        state: WalkingDailyState,
        days: List<WalkingDayRecord>,
        sessions: List<WalkingSessionRecord>
    ) {
        val prefix = prefixFor(userId)
        prefs.edit().apply {
            putString("${prefix}daily_state_json", gson.toJson(state))
            putString("${prefix}day_history_json", gson.toJson(days.take(90)))
            putString("${prefix}sessions_json", gson.toJson(sessions.take(150)))
            apply()
        }
    }

    @Synchronized
    fun recordStepCounterReading(
        rawTotalSteps: Long,
        userId: Int = currentUserId(),
        nowMillis: Long = System.currentTimeMillis()
    ): StepUpdateOutcome {
        val state = getDailyState(userId, nowMillis)
        val days = getHistoryDays(userId)
        val sessions = getSessionRecords(userId)
        val outcome = WalkingStepCounterReducer.onStepCounterSensorReading(
            state = state,
            rawTotalSteps = rawTotalSteps,
            todayDateKey = WalkingStepCounterReducer.formatDateKey(nowMillis),
            historyDays = days,
            sessions = sessions,
            nowMillis = nowMillis
        )
        saveAll(userId, outcome.updatedState, outcome.updatedHistoryDays, sessions)
        return outcome
    }

    @Synchronized
    fun recordStepDetectorEvent(
        detectedSteps: Int = 1,
        userId: Int = currentUserId(),
        nowMillis: Long = System.currentTimeMillis()
    ): StepUpdateOutcome {
        val state = getDailyState(userId, nowMillis)
        val days = getHistoryDays(userId)
        val sessions = getSessionRecords(userId)
        val outcome = WalkingStepCounterReducer.onStepDetectorEvent(
            state = state,
            todayDateKey = WalkingStepCounterReducer.formatDateKey(nowMillis),
            historyDays = days,
            sessions = sessions,
            nowMillis = nowMillis,
            detectedSteps = detectedSteps
        )
        saveAll(userId, outcome.updatedState, outcome.updatedHistoryDays, sessions)
        return outcome
    }

    @Synchronized
    fun setDailyGoal(
        goalSteps: Int,
        userId: Int = currentUserId(),
        nowMillis: Long = System.currentTimeMillis()
    ): StepUpdateOutcome {
        val state = getDailyState(userId, nowMillis)
        val days = getHistoryDays(userId)
        val sessions = getSessionRecords(userId)
        val outcome = WalkingStepCounterReducer.updateDailyGoal(
            state = state,
            newGoalSteps = goalSteps,
            todayDateKey = WalkingStepCounterReducer.formatDateKey(nowMillis),
            historyDays = days,
            sessions = sessions,
            nowMillis = nowMillis
        )
        saveAll(userId, outcome.updatedState, outcome.updatedHistoryDays, sessions)
        return outcome
    }

    @Synchronized
    fun startSession(
        userId: Int = currentUserId(),
        nowMillis: Long = System.currentTimeMillis()
    ): WalkingDailyState {
        val state = getDailyState(userId, nowMillis)
        val days = getHistoryDays(userId)
        val sessions = getSessionRecords(userId)
        val next = WalkingStepCounterReducer.startSession(state, nowMillis)
        saveAll(userId, next, days, sessions)
        return next
    }

    @Synchronized
    fun pauseSession(
        userId: Int = currentUserId(),
        nowMillis: Long = System.currentTimeMillis()
    ): WalkingDailyState {
        val state = getDailyState(userId, nowMillis)
        val days = getHistoryDays(userId)
        val sessions = getSessionRecords(userId)
        val next = WalkingStepCounterReducer.pauseSession(state, nowMillis)
        saveAll(userId, next, days, sessions)
        return next
    }

    @Synchronized
    fun resumeSession(
        userId: Int = currentUserId(),
        nowMillis: Long = System.currentTimeMillis()
    ): WalkingDailyState {
        val state = getDailyState(userId, nowMillis)
        val days = getHistoryDays(userId)
        val sessions = getSessionRecords(userId)
        val next = WalkingStepCounterReducer.resumeSession(state, nowMillis)
        saveAll(userId, next, days, sessions)
        return next
    }

    @Synchronized
    fun finishSession(
        userId: Int = currentUserId(),
        nowMillis: Long = System.currentTimeMillis()
    ): FinishSessionOutcome? {
        val state = getDailyState(userId, nowMillis)
        val days = getHistoryDays(userId)
        val sessions = getSessionRecords(userId)
        val outcome = WalkingStepCounterReducer.finishSession(
            state = state,
            nowMillis = nowMillis,
            historyDays = days,
            sessions = sessions
        ) ?: return null

        saveAll(userId, outcome.updatedState, outcome.updatedHistoryDays, outcome.updatedSessions)

        // Append non-duplicate summary into ExerciseLogRecord so Activity History stays unified
        try {
            val sessionMgr = SessionManager.getInstance(context)
            val finished = outcome.completedSession
            val roundedMins = ((finished.durationSeconds + 59) / 60).coerceAtLeast(1)
            val existing = sessionMgr.getExerciseLogs()
            val logId = "walk_step_${finished.id}"
            if (existing.none { it.id == logId }) {
                sessionMgr.saveExerciseLog(
                    SessionManager.ExerciseLogRecord(
                        id = logId,
                        exerciseId = "pcos_walk_liss",
                        exerciseName = "Step Counter Walk (${WalkingStepCounterReducer.formatStepCount(finished.sessionSteps)} steps)",
                        tamilName = "நடைபயிற்சி (${finished.sessionSteps} அடிகள்)",
                        activityType = PhysicalActivityCategory.WALKING.titleEn,
                        durationMinutes = roundedMins,
                        date = finished.dateDisplay,
                        completionStatus = if (finished.goalCompleted) "Goal Reached" else "Completed",
                        notes = "${WalkingStepCounterReducer.formatTimeOfDay(finished.startTimeMillis)} – ${WalkingStepCounterReducer.formatTimeOfDay(finished.endTimeMillis)} · ${finished.sessionSteps} steps",
                        recordedAtMillis = finished.endTimeMillis,
                        setsReps = "${WalkingStepCounterReducer.formatStepCount(finished.sessionSteps)} steps · Goal ${WalkingStepCounterReducer.formatStepCount(finished.goalStepsAtTime)}",
                        plannedDurationMinutes = roundedMins,
                        actualDurationSeconds = finished.durationSeconds,
                        sourceType = "PCOS_ACTIVITY"
                    )
                )
            }
        } catch (_: Exception) {
        }

        return outcome
    }

    fun getProgressSummary(
        rangeDays: Int,
        userId: Int = currentUserId(),
        nowMillis: Long = System.currentTimeMillis()
    ): WalkingProgressSummary {
        // Ensure today's live state is reflected in history
        val state = getDailyState(userId, nowMillis)
        val sessions = getSessionRecords(userId)
        val days = WalkingStepCounterReducer.syncTodayDayRecord(state, getHistoryDays(userId), sessions, nowMillis)
        return WalkingStepCounterReducer.summarizeForProgress(days, sessions, rangeDays, nowMillis)
    }

    companion object {
        @Volatile
        private var instance: WalkingStepRepository? = null

        fun getInstance(context: Context): WalkingStepRepository {
            return instance ?: synchronized(this) {
                instance ?: WalkingStepRepository(context.applicationContext).also { instance = it }
            }
        }
    }
}
