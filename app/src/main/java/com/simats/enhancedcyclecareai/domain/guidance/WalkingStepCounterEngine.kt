package com.simats.enhancedcyclecareai.domain.guidance

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class WalkingCompletionStatus {
    IN_PROGRESS,
    REACHED,
    EXCEEDED
}

enum class StepSensorAvailability {
    CHECKING,
    AVAILABLE_STEP_COUNTER,
    AVAILABLE_STEP_DETECTOR,
    UNAVAILABLE
}

enum class ActivityPermissionStatus {
    NOT_REQUIRED,
    GRANTED,
    DENIED
}

data class WalkingSessionRecord(
    val id: String,
    val dateKey: String,
    val dateDisplay: String,
    val startTimeMillis: Long,
    val endTimeMillis: Long,
    val sessionSteps: Int,
    val durationSeconds: Int,
    val goalStepsAtTime: Int,
    val goalCompleted: Boolean
)

data class WalkingDayRecord(
    val dateKey: String,
    val totalSteps: Int,
    val goalSteps: Int,
    val goalReached: Boolean,
    val goalExceeded: Boolean,
    val sessionCount: Int,
    val totalDurationSeconds: Int,
    val updatedAtMillis: Long
)

data class ActiveWalkingSession(
    val sessionId: String,
    val startTimeMillis: Long,
    val isPaused: Boolean = false,
    val bankedSteps: Int = 0,
    val segmentStartRawCounter: Long? = null,
    val bankedDurationSeconds: Int = 0,
    val lastResumedAtMillis: Long? = null
)

data class WalkingDailyState(
    val dateKey: String = WalkingStepCounterReducer.formatDateKey(System.currentTimeMillis()),
    val dailyGoalSteps: Int = WalkingStepCounterReducer.DEFAULT_GOAL,
    val todayTotalSteps: Int = 0,
    val lastRawCounterValue: Long? = null,
    val goalNotifiedForDate: Boolean = false,
    val activeSession: ActiveWalkingSession? = null
) {
    val remainingSteps: Int
        get() = (dailyGoalSteps - todayTotalSteps).coerceAtLeast(0)

    val progressFraction: Float
        get() = if (dailyGoalSteps <= 0) 0f else (todayTotalSteps.toFloat() / dailyGoalSteps).coerceIn(0f, 1f)

    val progressPercent: Int
        get() = if (dailyGoalSteps <= 0) 0 else ((todayTotalSteps.toLong() * 100L) / dailyGoalSteps).toInt().coerceIn(0, 100)

    val completionStatus: WalkingCompletionStatus
        get() = when {
            dailyGoalSteps > 0 && todayTotalSteps > dailyGoalSteps -> WalkingCompletionStatus.EXCEEDED
            dailyGoalSteps > 0 && todayTotalSteps == dailyGoalSteps -> WalkingCompletionStatus.REACHED
            else -> WalkingCompletionStatus.IN_PROGRESS
        }

    fun currentSessionSteps(): Int {
        val s = activeSession ?: return 0
        if (s.isPaused || s.segmentStartRawCounter == null || lastRawCounterValue == null) {
            return s.bankedSteps
        }
        val segment = if (lastRawCounterValue >= s.segmentStartRawCounter) {
            (lastRawCounterValue - s.segmentStartRawCounter).toInt()
        } else {
            0
        }
        return (s.bankedSteps + segment).coerceAtLeast(0)
    }

    fun currentSessionDurationSeconds(nowMillis: Long): Int {
        val s = activeSession ?: return 0
        if (s.isPaused || s.lastResumedAtMillis == null) {
            return s.bankedDurationSeconds.coerceAtLeast(0)
        }
        val runningSecs = ((nowMillis - s.lastResumedAtMillis).coerceAtLeast(0L) / 1000L).toInt()
        return (s.bankedDurationSeconds + runningSecs).coerceAtLeast(0)
    }
}

data class WalkingProgressSummary(
    val rangeLabel: String,
    val totalSteps: Int,
    val completedSessions: Int,
    val totalDurationMinutes: Int,
    val goalReachedDays: Int,
    val activeDays: Int
)

data class StepUpdateOutcome(
    val updatedState: WalkingDailyState,
    val updatedHistoryDays: List<WalkingDayRecord>,
    val shouldNotifyGoalReached: Boolean
)

data class FinishSessionOutcome(
    val updatedState: WalkingDailyState,
    val updatedHistoryDays: List<WalkingDayRecord>,
    val updatedSessions: List<WalkingSessionRecord>,
    val completedSession: WalkingSessionRecord,
    val shouldNotifyGoalReached: Boolean
)

object WalkingStepCounterReducer {
    val SUGGESTED_GOALS = listOf(1000, 2000, 3000, 5000, 7000, 10000)
    const val DEFAULT_GOAL = 3000
    const val MIN_CUSTOM_GOAL = 100
    const val MAX_CUSTOM_GOAL = 100000

    private const val DATE_PATTERN = "yyyy-MM-dd"
    private const val DISPLAY_DATE_PATTERN = "dd MMM yyyy"

    fun formatDateKey(millis: Long): String =
        SimpleDateFormat(DATE_PATTERN, Locale.ENGLISH).format(Date(millis))

    fun formatDisplayDate(millis: Long): String =
        SimpleDateFormat(DISPLAY_DATE_PATTERN, Locale.ENGLISH).format(Date(millis))

    fun formatTimeOfDay(millis: Long): String =
        SimpleDateFormat("hh:mm a", Locale.ENGLISH).format(Date(millis))

    fun formatStepCount(steps: Int): String =
        String.format(Locale.ENGLISH, "%,d", steps.coerceAtLeast(0))

    fun ensureDateRolledOver(
        state: WalkingDailyState,
        todayDateKey: String,
        historyDays: List<WalkingDayRecord>,
        sessions: List<WalkingSessionRecord>,
        nowMillis: Long
    ): Pair<WalkingDailyState, List<WalkingDayRecord>> {
        if (state.dateKey == todayDateKey) {
            return Pair(state, syncTodayDayRecord(state, historyDays, sessions, nowMillis))
        }

        // Preserve yesterday's final daily record before rolling over to the new local date
        val archivedHistory = if (state.todayTotalSteps > 0 || historyDays.any { it.dateKey == state.dateKey }) {
            syncTodayDayRecord(state, historyDays, sessions, nowMillis)
        } else {
            historyDays
        }

        // Preserve hardware baseline cleanly across midnight so pre-midnight cumulative steps are not re-counted today
        val rolledSession = state.activeSession?.let { active ->
            if (!active.isPaused && state.lastRawCounterValue != null) {
                active.copy(
                    bankedSteps = state.currentSessionSteps(),
                    segmentStartRawCounter = state.lastRawCounterValue
                )
            } else {
                active
            }
        }

        val rolledState = state.copy(
            dateKey = todayDateKey,
            todayTotalSteps = 0,
            goalNotifiedForDate = false,
            activeSession = rolledSession
        )
        return Pair(rolledState, archivedHistory)
    }

    fun onStepCounterSensorReading(
        state: WalkingDailyState,
        rawTotalSteps: Long,
        todayDateKey: String,
        historyDays: List<WalkingDayRecord>,
        sessions: List<WalkingSessionRecord>,
        nowMillis: Long
    ): StepUpdateOutcome {
        val (baseState, rolledHistory) = ensureDateRolledOver(state, todayDateKey, historyDays, sessions, nowMillis)
        val safeRaw = rawTotalSteps.coerceAtLeast(0L)
        val prevRaw = baseState.lastRawCounterValue

        val delta: Int
        val updatedActive: ActiveWalkingSession?

        when {
            prevRaw == null -> {
                // First baseline reading: anchor raw counter without fabricating retroactive steps
                delta = 0
                updatedActive = baseState.activeSession?.let { active ->
                    if (!active.isPaused && active.segmentStartRawCounter == null) {
                        active.copy(segmentStartRawCounter = safeRaw)
                    } else {
                        active
                    }
                }
            }
            safeRaw < prevRaw -> {
                // Device rebooted: hardware cumulative counter restarted at 0
                delta = safeRaw.toInt().coerceAtLeast(0)
                updatedActive = baseState.activeSession?.let { active ->
                    if (!active.isPaused) {
                        val preRebootSegment = active.segmentStartRawCounter?.let { startRaw ->
                            (prevRaw - startRaw).toInt().coerceAtLeast(0)
                        } ?: 0
                        active.copy(
                            bankedSteps = active.bankedSteps + preRebootSegment + delta,
                            segmentStartRawCounter = safeRaw
                        )
                    } else {
                        active
                    }
                }
            }
            else -> {
                delta = (safeRaw - prevRaw).toInt().coerceAtLeast(0)
                updatedActive = baseState.activeSession?.let { active ->
                    if (!active.isPaused && active.segmentStartRawCounter == null) {
                        active.copy(segmentStartRawCounter = prevRaw)
                    } else {
                        active
                    }
                }
            }
        }

        val nextTotal = (baseState.todayTotalSteps + delta).coerceAtLeast(0)
        val shouldNotify = !baseState.goalNotifiedForDate &&
            baseState.dailyGoalSteps > 0 &&
            nextTotal >= baseState.dailyGoalSteps

        val nextState = baseState.copy(
            todayTotalSteps = nextTotal,
            lastRawCounterValue = safeRaw,
            goalNotifiedForDate = baseState.goalNotifiedForDate || shouldNotify,
            activeSession = updatedActive
        )

        val nextHistory = syncTodayDayRecord(nextState, rolledHistory, sessions, nowMillis)
        return StepUpdateOutcome(nextState, nextHistory, shouldNotify)
    }

    fun onStepDetectorEvent(
        state: WalkingDailyState,
        todayDateKey: String,
        historyDays: List<WalkingDayRecord>,
        sessions: List<WalkingSessionRecord>,
        nowMillis: Long,
        detectedSteps: Int = 1
    ): StepUpdateOutcome {
        val (baseState, rolledHistory) = ensureDateRolledOver(state, todayDateKey, historyDays, sessions, nowMillis)
        val increment = detectedSteps.coerceAtLeast(0)
        val nextTotal = baseState.todayTotalSteps + increment

        val updatedActive = baseState.activeSession?.let { active ->
            if (!active.isPaused) {
                active.copy(bankedSteps = active.bankedSteps + increment)
            } else {
                active
            }
        }

        val shouldNotify = !baseState.goalNotifiedForDate &&
            baseState.dailyGoalSteps > 0 &&
            nextTotal >= baseState.dailyGoalSteps

        val nextState = baseState.copy(
            todayTotalSteps = nextTotal,
            goalNotifiedForDate = baseState.goalNotifiedForDate || shouldNotify,
            activeSession = updatedActive
        )
        val nextHistory = syncTodayDayRecord(nextState, rolledHistory, sessions, nowMillis)
        return StepUpdateOutcome(nextState, nextHistory, shouldNotify)
    }

    fun updateDailyGoal(
        state: WalkingDailyState,
        newGoalSteps: Int,
        todayDateKey: String,
        historyDays: List<WalkingDayRecord>,
        sessions: List<WalkingSessionRecord>,
        nowMillis: Long
    ): StepUpdateOutcome {
        val (baseState, rolledHistory) = ensureDateRolledOver(state, todayDateKey, historyDays, sessions, nowMillis)
        val clampedGoal = newGoalSteps.coerceIn(MIN_CUSTOM_GOAL, MAX_CUSTOM_GOAL)
        val shouldNotify = !baseState.goalNotifiedForDate && baseState.todayTotalSteps >= clampedGoal

        val nextState = baseState.copy(
            dailyGoalSteps = clampedGoal,
            goalNotifiedForDate = baseState.goalNotifiedForDate || shouldNotify
        )
        val nextHistory = syncTodayDayRecord(nextState, rolledHistory, sessions, nowMillis)
        return StepUpdateOutcome(nextState, nextHistory, shouldNotify)
    }

    fun startSession(state: WalkingDailyState, nowMillis: Long): WalkingDailyState {
        if (state.activeSession != null) return state
        val session = ActiveWalkingSession(
            sessionId = "walk_$nowMillis",
            startTimeMillis = nowMillis,
            isPaused = false,
            bankedSteps = 0,
            segmentStartRawCounter = state.lastRawCounterValue,
            bankedDurationSeconds = 0,
            lastResumedAtMillis = nowMillis
        )
        return state.copy(activeSession = session)
    }

    fun pauseSession(state: WalkingDailyState, nowMillis: Long): WalkingDailyState {
        val active = state.activeSession ?: return state
        if (active.isPaused) return state
        val bankedSteps = state.currentSessionSteps()
        val totalDurationSecs = state.currentSessionDurationSeconds(nowMillis)
        return state.copy(
            activeSession = active.copy(
                isPaused = true,
                bankedSteps = bankedSteps,
                segmentStartRawCounter = null,
                bankedDurationSeconds = totalDurationSecs,
                lastResumedAtMillis = null
            )
        )
    }

    fun resumeSession(state: WalkingDailyState, nowMillis: Long): WalkingDailyState {
        val active = state.activeSession ?: return state
        if (!active.isPaused) return state
        // Re-anchor strictly to latest raw counter so unrelated steps taken during pause are excluded
        return state.copy(
            activeSession = active.copy(
                isPaused = false,
                segmentStartRawCounter = state.lastRawCounterValue,
                lastResumedAtMillis = nowMillis
            )
        )
    }

    fun finishSession(
        state: WalkingDailyState,
        nowMillis: Long,
        historyDays: List<WalkingDayRecord>,
        sessions: List<WalkingSessionRecord>
    ): FinishSessionOutcome? {
        val active = state.activeSession ?: return null
        val finalSteps = state.currentSessionSteps().coerceAtLeast(0)
        val finalDurationSeconds = state.currentSessionDurationSeconds(nowMillis).coerceAtLeast(1)
        val todayKey = formatDateKey(nowMillis)

        val completedRecord = WalkingSessionRecord(
            id = active.sessionId,
            dateKey = todayKey,
            dateDisplay = formatDisplayDate(nowMillis),
            startTimeMillis = active.startTimeMillis,
            endTimeMillis = nowMillis.coerceAtLeast(active.startTimeMillis),
            sessionSteps = finalSteps,
            durationSeconds = finalDurationSeconds,
            goalStepsAtTime = state.dailyGoalSteps,
            goalCompleted = state.todayTotalSteps >= state.dailyGoalSteps
        )

        val updatedSessions = (listOf(completedRecord) + sessions.filterNot { it.id == completedRecord.id })
            .sortedByDescending { it.startTimeMillis }

        val shouldNotify = !state.goalNotifiedForDate &&
            state.dailyGoalSteps > 0 &&
            state.todayTotalSteps >= state.dailyGoalSteps

        val clearedState = state.copy(
            activeSession = null,
            goalNotifiedForDate = state.goalNotifiedForDate || shouldNotify
        )
        val updatedHistory = syncTodayDayRecord(clearedState, historyDays, updatedSessions, nowMillis)
        return FinishSessionOutcome(
            updatedState = clearedState,
            updatedHistoryDays = updatedHistory,
            updatedSessions = updatedSessions,
            completedSession = completedRecord,
            shouldNotifyGoalReached = shouldNotify
        )
    }

    fun syncTodayDayRecord(
        state: WalkingDailyState,
        historyDays: List<WalkingDayRecord>,
        sessions: List<WalkingSessionRecord>,
        nowMillis: Long
    ): List<WalkingDayRecord> {
        val daySessions = sessions.filter { it.dateKey == state.dateKey }
        if (state.todayTotalSteps <= 0 && daySessions.isEmpty() && historyDays.none { it.dateKey == state.dateKey }) {
            return historyDays.sortedByDescending { it.dateKey }
        }
        val todayRecord = WalkingDayRecord(
            dateKey = state.dateKey,
            totalSteps = state.todayTotalSteps,
            goalSteps = state.dailyGoalSteps,
            goalReached = state.todayTotalSteps >= state.dailyGoalSteps,
            goalExceeded = state.todayTotalSteps > state.dailyGoalSteps,
            sessionCount = daySessions.size,
            totalDurationSeconds = daySessions.sumOf { it.durationSeconds },
            updatedAtMillis = nowMillis
        )
        return (listOf(todayRecord) + historyDays.filterNot { it.dateKey == state.dateKey })
            .sortedByDescending { it.dateKey }
    }

    fun summarizeForProgress(
        historyDays: List<WalkingDayRecord>,
        sessions: List<WalkingSessionRecord>,
        rangeDays: Int,
        nowMillis: Long = System.currentTimeMillis()
    ): WalkingProgressSummary {
        val cutoffCal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            add(Calendar.DAY_OF_YEAR, -(rangeDays - 1).coerceAtLeast(0))
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val cutoffDateKey = formatDateKey(cutoffCal.timeInMillis)
        val todayKey = formatDateKey(nowMillis)

        val scopedDays = historyDays.filter { it.dateKey >= cutoffDateKey && it.dateKey <= todayKey }
        val scopedSessions = sessions.filter { it.dateKey >= cutoffDateKey && it.dateKey <= todayKey }

        val totalSteps = scopedDays.sumOf { it.totalSteps }
        val completedSessions = scopedSessions.size.coerceAtLeast(scopedDays.sumOf { it.sessionCount })
        val totalDurationMinutes = if (scopedSessions.isNotEmpty()) {
            (scopedSessions.sumOf { it.durationSeconds } + 30) / 60
        } else {
            (scopedDays.sumOf { it.totalDurationSeconds } + 30) / 60
        }
        val goalReachedDays = scopedDays.count { it.goalReached }
        val activeDays = scopedDays.count { it.totalSteps > 0 || it.sessionCount > 0 }

        return WalkingProgressSummary(
            rangeLabel = if (rangeDays <= 7) "Weekly" else "Monthly",
            totalSteps = totalSteps,
            completedSessions = completedSessions,
            totalDurationMinutes = totalDurationMinutes,
            goalReachedDays = goalReachedDays,
            activeDays = activeDays
        )
    }
}
