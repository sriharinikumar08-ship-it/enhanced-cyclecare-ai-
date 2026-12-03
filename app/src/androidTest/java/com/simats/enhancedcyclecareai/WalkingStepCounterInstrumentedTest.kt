package com.simats.enhancedcyclecareai

import android.content.Context
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.simats.enhancedcyclecareai.data.repository.WalkingStepRepository
import com.simats.enhancedcyclecareai.ui.screens.progress.ProgressDashboardViewModel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WalkingStepCounterInstrumentedTest {

    private lateinit var context: Context
    private lateinit var repo: WalkingStepRepository

    @Before
    fun setUp() {
        context = InstrumentationRegistry.getInstrumentation().targetContext
        repo = WalkingStepRepository.getInstance(context)
        clearTestUser(9101)
        clearTestUser(9102)
    }

    @After
    fun tearDown() {
        clearTestUser(9101)
        clearTestUser(9102)
    }

    private fun clearTestUser(userId: Int) {
        val prefs = context.getSharedPreferences("cyclecare_walking_steps", Context.MODE_PRIVATE)
        val prefix = "user_${userId}_"
        val editor = prefs.edit()
        prefs.all.keys.filter { it.startsWith(prefix) }.forEach { editor.remove(it) }
        editor.apply()
    }

    @Test
    fun stepCounterPersistence_pauseResumeFinish_andProgressSummaryWorkOnAndroid() {
        val now = System.currentTimeMillis()
        // Baseline + goal setup for user 9101
        repo.setDailyGoal(1000, userId = 9101, nowMillis = now)
        repo.recordStepCounterReading(2000L, userId = 9101, nowMillis = now + 1000L)

        // Start session, walk 600 steps, pause, ignore 150 unrelated steps, resume, walk 450 steps, finish
        repo.startSession(userId = 9101, nowMillis = now + 2000L)
        repo.recordStepCounterReading(2600L, userId = 9101, nowMillis = now + 62_000L)
        repo.pauseSession(userId = 9101, nowMillis = now + 63_000L)
        repo.recordStepCounterReading(2750L, userId = 9101, nowMillis = now + 120_000L)
        repo.resumeSession(userId = 9101, nowMillis = now + 121_000L)
        val crossed = repo.recordStepCounterReading(3200L, userId = 9101, nowMillis = now + 181_000L)
        assertTrue(crossed.shouldNotifyGoalReached)

        val finishOutcome = repo.finishSession(userId = 9101, nowMillis = now + 182_000L)
        assertNotNull(finishOutcome)
        assertEquals(1050, finishOutcome!!.completedSession.sessionSteps) // 600 + 450
        assertEquals(1200, finishOutcome.updatedState.todayTotalSteps)    // includes all today's steps

        // Verify persisted across fresh repository reads for user 9101, and user 9102 stays isolated
        val reloaded = repo.getDailyState(userId = 9101, nowMillis = now + 183_000L)
        assertEquals(1200, reloaded.todayTotalSteps)
        assertEquals(1000, reloaded.dailyGoalSteps)
        assertEquals(1, repo.getSessionRecords(userId = 9101).size)
        assertEquals(1, repo.getHistoryDays(userId = 9101).size)

        val otherUser = repo.getDailyState(userId = 9102, nowMillis = now + 183_000L)
        assertEquals(0, otherUser.todayTotalSteps)
        assertFalse(otherUser.goalNotifiedForDate)

        // Verify Weekly & Monthly Your Progress summary aggregation
        val weekly = repo.getProgressSummary(7, userId = 9101, nowMillis = now + 183_000L)
        val monthly = repo.getProgressSummary(30, userId = 9101, nowMillis = now + 183_000L)
        assertEquals(1200, weekly.totalSteps)
        assertEquals(1, weekly.completedSessions)
        assertEquals(1, weekly.goalReachedDays)
        assertEquals(1200, monthly.totalSteps)

        // Also check ProgressDashboardViewModel selection toggle
        val vm = ProgressDashboardViewModel()
        vm.onTimeRangeSelected("Monthly")
        assertEquals("Monthly", vm.uiState.value.selectedTimeRange)
    }
}
