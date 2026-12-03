package com.simats.enhancedcyclecareai

import com.simats.enhancedcyclecareai.data.session.SessionManager.ExerciseLogRecord
import com.simats.enhancedcyclecareai.data.session.SessionManager.LifestyleRecord
import com.simats.enhancedcyclecareai.domain.guidance.ActivityHistoryMerger
import com.simats.enhancedcyclecareai.domain.guidance.ActivityTimerReducer
import com.simats.enhancedcyclecareai.domain.guidance.PcosExerciseCatalog
import com.simats.enhancedcyclecareai.domain.guidance.PcosPhysicalActivityHelper
import com.simats.enhancedcyclecareai.domain.guidance.PhysicalActivityCategory
import com.simats.enhancedcyclecareai.domain.guidance.SelectedActivityPlanItem
import com.simats.enhancedcyclecareai.ui.screens.guidance.ExerciseGuidanceViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PcosPhysicalActivityModuleTest {

    @Test
    fun allFivePhysicalActivityCategories_mapExercisesCleanly() {
        assertEquals(5, PhysicalActivityCategory.entries.size)
        listOf(
            PhysicalActivityCategory.WALKING,
            PhysicalActivityCategory.PCOS_EXERCISES,
            PhysicalActivityCategory.YOGA_STRETCHING,
            PhysicalActivityCategory.BREATHING_RELAXATION
        ).forEach { cat ->
            val items = PcosPhysicalActivityHelper.exercisesForCategory(cat)
            assertTrue("Expected activities in $cat", items.isNotEmpty())
        }
        assertTrue(PcosPhysicalActivityHelper.exercisesForCategory(PhysicalActivityCategory.REST_DAY).isEmpty())
    }

    @Test
    fun timerReducer_supportsAutoStartPauseResumeWithoutResetAndEarlyMultiFinish() {
        val walking = PcosExerciseCatalog.findById("pcos_walk_liss")!!
        val yoga = PcosExerciseCatalog.findById("pcos_yoga_butterfly")!!

        val queue = listOf(
            SelectedActivityPlanItem(exercise = walking, plannedMinutes = 20),
            SelectedActivityPlanItem(exercise = yoga, plannedMinutes = 20)
        )

        // 1. Start -> combined 40 min planned, ticking automatically
        var timer = ActivityTimerReducer.startSession(queue)
        assertTrue(timer.isRunning)
        assertEquals(40 * 60, timer.totalPlannedSeconds)
        assertEquals(0, timer.currentElapsedSeconds)
        assertEquals(20 * 60, timer.currentRemainingSeconds)

        // 2. Tick 5 seconds
        repeat(5) { timer = ActivityTimerReducer.tickOneSecond(timer) }
        assertEquals(5, timer.currentElapsedSeconds)
        assertEquals(20 * 60 - 5, timer.currentRemainingSeconds)

        // 3. Pause -> does NOT reset elapsed or remaining; ticks while paused are ignored
        timer = ActivityTimerReducer.pause(timer)
        assertFalse(timer.isRunning)
        timer = ActivityTimerReducer.tickOneSecond(timer)
        assertEquals(5, timer.currentElapsedSeconds)
        assertEquals(20 * 60 - 5, timer.currentRemainingSeconds)

        // 4. Resume -> continues from exact paused state
        timer = ActivityTimerReducer.resume(timer)
        assertTrue(timer.isRunning)
        repeat(3) { timer = ActivityTimerReducer.tickOneSecond(timer) }
        assertEquals(8, timer.currentElapsedSeconds)

        // 5. Finish Walking early -> records actual 8s, automatically advances to Yoga (20 min)
        timer = ActivityTimerReducer.finishCurrentActivity(timer)
        assertFalse(timer.isFinished)
        assertEquals(1, timer.currentIndex)
        assertEquals(1, timer.completedItems.size)
        assertEquals(8, timer.completedItems[0].actualSeconds)
        assertTrue(timer.completedItems[0].finishedEarly)
        assertEquals(20 * 60, timer.currentRemainingSeconds)

        // 6. Tick 4s on Yoga, finish -> session complete, tracks both separately & total 12s
        repeat(4) { timer = ActivityTimerReducer.tickOneSecond(timer) }
        timer = ActivityTimerReducer.finishCurrentActivity(timer)
        assertTrue(timer.isFinished)
        assertEquals(2, timer.completedItems.size)
        assertEquals(12, timer.totalCompletedSeconds)
        assertEquals("pcos_walk_liss", timer.completedItems[0].exercise.id)
        assertEquals("pcos_yoga_butterfly", timer.completedItems[1].exercise.id)
    }

    @Test
    fun activityHistoryMerger_recoversLifestyleRecordsWithoutDuplication() {
        val lifestyleRecords = listOf(
            LifestyleRecord(sleepHours = 7, stressLevel = 4, activity = "Walking", activeMinutes = "25 minutes", hydration = 5, observations = "Evening walk", date = "2026-11-22", id = "api_19", backendId = 19, isSynced = true),
            LifestyleRecord(sleepHours = 7, stressLevel = 3, activity = "Yoga", activeMinutes = "25 minutes", hydration = 4, observations = "", date = "2026-11-21", id = "api_18", backendId = 18, isSynced = true),
            LifestyleRecord(sleepHours = 10, stressLevel = 5, activity = "Rest day", activeMinutes = "25 minutes", hydration = 6, observations = "", date = "2026-10-17", id = "api_13", backendId = 13, isSynced = true)
        )
        val guidedLogs = listOf(
            ExerciseLogRecord(
                id = "walk_1",
                exerciseId = "pcos_walk_liss",
                exerciseName = "Gentle Post-Meal Walk (Beginner LISS)",
                activityType = "Walking",
                durationMinutes = 18,
                date = "02 Dec 2026",
                completionStatus = "Completed Early",
                plannedDurationMinutes = 20,
                actualDurationSeconds = 18 * 60,
                recordedAtMillis = 2000L
            ),
            // Duplicate reference linking backendId 19 should deduplicate cleanly
            ExerciseLogRecord(
                id = "dup_19",
                exerciseId = "lifestyle_recovered",
                exerciseName = "Walking",
                activityType = "Walking",
                durationMinutes = 25,
                date = "22 Nov 2026",
                completionStatus = "Completed",
                sourceType = "LIFESTYLE_RECOVERED",
                lifestyleBackendId = 19,
                recordedAtMillis = 1000L
            )
        )

        val merged = ActivityHistoryMerger.mergeHistory(guidedLogs, lifestyleRecords)
        assertEquals(4, merged.size) // walk_1 + dup_19 (deduped with 19) + api_18 + api_13 = 4 unique entries
        val restEntry = merged.firstOrNull { it.lifestyleBackendId == 13 }
        assertNotNull(restEntry)
        assertEquals("Rest Day", restEntry!!.completionStatus)
        assertEquals(0, restEntry.durationMinutes)
        assertEquals("17 Oct 2026", restEntry.date)
    }

    @Test
    fun viewModel_supportsMultiSelectionCustomDurationsAndInitialCategoryFocus() {
        val vm = ExerciseGuidanceViewModel()
        val walking = PcosExerciseCatalog.findById("pcos_walk_liss")!!
        val yoga = PcosExerciseCatalog.findById("pcos_yoga_butterfly")!!

        vm.setExerciseDuration(walking.id, 20)
        vm.setExerciseDuration(yoga.id, 20)
        vm.toggleActivitySelection(walking)
        vm.toggleActivitySelection(yoga)

        assertEquals(2, vm.uiState.value.selectedQueue.size)
        assertEquals(40, vm.uiState.value.totalPlannedMinutes)

        vm.applyInitialFocus("YOGA")
        assertEquals(PhysicalActivityCategory.YOGA_STRETCHING, vm.uiState.value.selectedCategory)
        vm.applyInitialFocus("BREATHING")
        assertEquals(PhysicalActivityCategory.BREATHING_RELAXATION, vm.uiState.value.selectedCategory)
    }
}
