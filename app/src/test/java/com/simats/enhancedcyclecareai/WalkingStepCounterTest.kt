package com.simats.enhancedcyclecareai

import com.simats.enhancedcyclecareai.domain.guidance.WalkingCompletionStatus
import com.simats.enhancedcyclecareai.domain.guidance.WalkingDailyState
import com.simats.enhancedcyclecareai.domain.guidance.WalkingDayRecord
import com.simats.enhancedcyclecareai.domain.guidance.WalkingSessionRecord
import com.simats.enhancedcyclecareai.domain.guidance.WalkingStepCounterReducer
import com.simats.enhancedcyclecareai.domain.media.MediaCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class WalkingStepCounterTest {

    private fun epochFor(year: Int, month: Int, day: Int, hour: Int, minute: Int): Long {
        return Calendar.getInstance().apply {
            set(year, month, day, hour, minute, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    @Test
    fun walkingMediaCatalog_hasNoVideos_andPreservesExistingImages() {
        val walkAsset = MediaCatalog.forExercise("pcos_walk_liss", "Gentle Post-Meal Walk")
        val marchAsset = MediaCatalog.forExercise("pcos_step_march", "Indoor Marching")

        assertFalse(walkAsset.hasEmbeddedVideo)
        assertNull(walkAsset.videoRawRes)
        assertTrue(walkAsset.externalVideoQuery.isBlank())
        assertEquals(R.drawable.photo_ex_walking, walkAsset.photoRes)

        assertFalse(marchAsset.hasEmbeddedVideo)
        assertNull(marchAsset.videoRawRes)
        assertTrue(marchAsset.externalVideoQuery.isBlank())
        assertEquals(R.drawable.photo_ex_breathing, marchAsset.photoRes)
    }

    @Test
    fun stepCounterDetection_customGoal_goalCompletionAndExceeding_notifyOnlyOncePerDay() {
        val dayKey = "2026-12-03"
        val t0 = epochFor(2026, Calendar.DECEMBER, 3, 8, 0)
        var state = WalkingDailyState(dateKey = dayKey, dailyGoalSteps = 1000)
        var history = emptyList<WalkingDayRecord>()
        val sessions = emptyList<WalkingSessionRecord>()

        // 1. Baseline reading anchors cumulative counter (5000) -> 0 today steps
        val r0 = WalkingStepCounterReducer.onStepCounterSensorReading(state, 5000L, dayKey, history, sessions, t0)
        state = r0.updatedState
        history = r0.updatedHistoryDays
        assertEquals(0, state.todayTotalSteps)
        assertFalse(r0.shouldNotifyGoalReached)

        // 2. Walk 750 steps -> 75% progress, 250 remaining
        val r1 = WalkingStepCounterReducer.onStepCounterSensorReading(state, 5750L, dayKey, history, sessions, t0 + 300_000L)
        state = r1.updatedState
        history = r1.updatedHistoryDays
        assertEquals(750, state.todayTotalSteps)
        assertEquals(250, state.remainingSteps)
        assertEquals(75, state.progressPercent)
        assertEquals(WalkingCompletionStatus.IN_PROGRESS, state.completionStatus)
        assertFalse(r1.shouldNotifyGoalReached)

        // 3. Walk 250 more steps -> exact goal 1,000 -> REACHED & single notification
        val r2 = WalkingStepCounterReducer.onStepCounterSensorReading(state, 6000L, dayKey, history, sessions, t0 + 500_000L)
        state = r2.updatedState
        history = r2.updatedHistoryDays
        assertEquals(1000, state.todayTotalSteps)
        assertEquals(0, state.remainingSteps)
        assertEquals(100, state.progressPercent)
        assertEquals(WalkingCompletionStatus.REACHED, state.completionStatus)
        assertTrue(r2.shouldNotifyGoalReached)

        // 4. Exceeding goal (1,250) -> EXCEEDED, progress stays 100%, NO repeat notification
        val r3 = WalkingStepCounterReducer.onStepCounterSensorReading(state, 6250L, dayKey, history, sessions, t0 + 700_000L)
        state = r3.updatedState
        assertEquals(1250, state.todayTotalSteps)
        assertEquals(100, state.progressPercent)
        assertEquals(WalkingCompletionStatus.EXCEEDED, state.completionStatus)
        assertFalse(r3.shouldNotifyGoalReached)

        // 5. Custom goal update mid-day works immediately (e.g. set custom goal 2,500)
        val gCustom = WalkingStepCounterReducer.updateDailyGoal(state, 2500, dayKey, history, sessions, t0 + 750_000L)
        state = gCustom.updatedState
        assertEquals(2500, state.dailyGoalSteps)
        assertEquals(50, state.progressPercent)
        assertEquals(1250, state.remainingSteps)
    }

    @Test
    fun pauseResumeAndFinishSession_excludeStepsTakenDuringPause() {
        val dayKey = "2026-12-03"
        val t0 = epochFor(2026, Calendar.DECEMBER, 3, 9, 0)
        var state = WalkingDailyState(dateKey = dayKey, dailyGoalSteps = 3000, lastRawCounterValue = 1000L)
        var history = emptyList<WalkingDayRecord>()
        var sessions = emptyList<WalkingSessionRecord>()

        // Start session at raw = 1000
        state = WalkingStepCounterReducer.startSession(state, t0)
        assertNotNull(state.activeSession)

        // Walk 200 steps in 120 seconds (raw = 1200)
        state = WalkingStepCounterReducer.onStepCounterSensorReading(
            state, 1200L, dayKey, history, sessions, t0 + 120_000L
        ).updatedState
        assertEquals(200, state.currentSessionSteps())

        // Pause at t + 120s
        state = WalkingStepCounterReducer.pauseSession(state, t0 + 120_000L)
        assertTrue(state.activeSession!!.isPaused)
        assertEquals(200, state.currentSessionSteps())

        // Unrelated 150 steps happen while paused (raw = 1350): todayTotal updates, session stays 200!
        state = WalkingStepCounterReducer.onStepCounterSensorReading(
            state, 1350L, dayKey, history, sessions, t0 + 300_000L
        ).updatedState
        assertEquals(350, state.todayTotalSteps)
        assertEquals(200, state.currentSessionSteps())
        assertEquals(120, state.currentSessionDurationSeconds(t0 + 300_000L))

        // Resume at t + 300s (re-anchors to 1350)
        state = WalkingStepCounterReducer.resumeSession(state, t0 + 300_000L)
        assertFalse(state.activeSession!!.isPaused)

        // Walk 100 more steps over next 60s (raw = 1450)
        state = WalkingStepCounterReducer.onStepCounterSensorReading(
            state, 1450L, dayKey, history, sessions, t0 + 360_000L
        ).updatedState
        assertEquals(450, state.todayTotalSteps)
        assertEquals(300, state.currentSessionSteps())
        assertEquals(180, state.currentSessionDurationSeconds(t0 + 360_000L))

        // Finish walking session
        val finished = WalkingStepCounterReducer.finishSession(state, t0 + 360_000L, history, sessions)!!
        assertNull(finished.updatedState.activeSession)
        assertEquals(300, finished.completedSession.sessionSteps)
        assertEquals(180, finished.completedSession.durationSeconds)

        // Subsequent ambient steps (raw = 1600) do not alter finished session record
        val afterFinish = WalkingStepCounterReducer.onStepCounterSensorReading(
            finished.updatedState, 1600L, dayKey, finished.updatedHistoryDays, finished.updatedSessions, t0 + 600_000L
        )
        assertEquals(600, afterFinish.updatedState.todayTotalSteps)
        assertEquals(300, finished.updatedSessions.first().sessionSteps)
    }

    @Test
    fun deviceReboot_andMidnightDateReset_preserveHistoryWithoutDoubleCounting() {
        val dec2 = "2026-12-02"
        val dec3 = "2026-12-03"
        val tDec2 = epochFor(2026, Calendar.DECEMBER, 2, 18, 0)
        val tDec3 = epochFor(2026, Calendar.DECEMBER, 3, 7, 30)

        var state = WalkingDailyState(dateKey = dec2, dailyGoalSteps = 2000, todayTotalSteps = 1200, lastRawCounterValue = 8000L)
        var history = emptyList<WalkingDayRecord>()
        val sessions = emptyList<WalkingSessionRecord>()

        // Reboot happens on same day (hardware cumulative counter drops from 8000 -> 400)
        val rebootOutcome = WalkingStepCounterReducer.onStepCounterSensorReading(
            state, 400L, dec2, history, sessions, tDec2 + 60_000L
        )
        state = rebootOutcome.updatedState
        history = rebootOutcome.updatedHistoryDays
        assertEquals(1600, state.todayTotalSteps) // 1200 + 400 preserved cleanly!

        // Cross local midnight into Dec 3 with next reading raw = 500 -> archives Dec 2 (1600), Dec 3 gets only delta (100), goal notification reset
        val nextDayOutcome = WalkingStepCounterReducer.onStepCounterSensorReading(
            state, 500L, dec3, history, sessions, tDec3
        )
        assertEquals(dec3, nextDayOutcome.updatedState.dateKey)
        assertEquals(100, nextDayOutcome.updatedState.todayTotalSteps)
        assertFalse(nextDayOutcome.updatedState.goalNotifiedForDate)
        val archivedDec2 = nextDayOutcome.updatedHistoryDays.firstOrNull { it.dateKey == dec2 }
        assertNotNull(archivedDec2)
        assertEquals(1600, archivedDec2!!.totalSteps)
    }

    @Test
    fun weeklyAndMonthlyProgressSummary_computesExactTotals() {
        val now = epochFor(2026, Calendar.DECEMBER, 15, 12, 0)
        val days = listOf(
            WalkingDayRecord("2026-12-15", 4000, 3000, goalReached = true, goalExceeded = true, sessionCount = 1, totalDurationSeconds = 1800, updatedAtMillis = now),
            WalkingDayRecord("2026-12-12", 2500, 3000, goalReached = false, goalExceeded = false, sessionCount = 1, totalDurationSeconds = 1200, updatedAtMillis = now),
            WalkingDayRecord("2026-11-28", 5000, 3000, goalReached = true, goalExceeded = true, sessionCount = 2, totalDurationSeconds = 2400, updatedAtMillis = now),
            WalkingDayRecord("2026-11-01", 9000, 3000, goalReached = true, goalExceeded = true, sessionCount = 2, totalDurationSeconds = 3600, updatedAtMillis = now)
        )
        val sessions = emptyList<WalkingSessionRecord>()

        val weekly = WalkingStepCounterReducer.summarizeForProgress(days, sessions, 7, now)
        assertEquals("Weekly", weekly.rangeLabel)
        assertEquals(6500, weekly.totalSteps) // Dec 15 + Dec 12
        assertEquals(2, weekly.completedSessions)
        assertEquals(50, weekly.totalDurationMinutes)
        assertEquals(1, weekly.goalReachedDays)

        val monthly = WalkingStepCounterReducer.summarizeForProgress(days, sessions, 30, now)
        assertEquals("Monthly", monthly.rangeLabel)
        assertEquals(11500, monthly.totalSteps) // Dec 15 + Dec 12 + Nov 28 (Nov 1 is >30 days ago)
        assertEquals(4, monthly.completedSessions)
        assertEquals(2, monthly.goalReachedDays)
    }
}
