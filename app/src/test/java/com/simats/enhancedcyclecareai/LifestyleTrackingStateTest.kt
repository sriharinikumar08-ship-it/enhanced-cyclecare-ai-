package com.simats.enhancedcyclecareai

import androidx.compose.ui.graphics.Color
import com.simats.enhancedcyclecareai.ui.screens.tracking.lifestyle.LifestyleTrackingViewModel
import com.simats.enhancedcyclecareai.ui.theme.AppThemeState
import com.simats.enhancedcyclecareai.ui.theme.BabyPinkPrimary
import com.simats.enhancedcyclecareai.ui.theme.CardSurface
import com.simats.enhancedcyclecareai.ui.theme.PrimaryPurple
import com.simats.enhancedcyclecareai.ui.theme.SplashBackground
import com.simats.enhancedcyclecareai.ui.theme.TitleDark
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class LifestyleTrackingStateTest {

    private lateinit var viewModel: LifestyleTrackingViewModel

    @Before
    fun setUp() {
        viewModel = LifestyleTrackingViewModel()
    }

    @Test
    fun sleepHours_requiredTestCases() {
        // Test cases explicitly required by user:
        // Set 1 -> displays 1 hour
        viewModel.onSleepHoursChange(1f)
        assertEquals(1, viewModel.sleepHours.value)
        assertEquals("1 hour", viewModel.formatSleepHours(viewModel.sleepHours.value))

        // Set 2 -> displays 2 hours
        viewModel.onSleepHoursChange(2f)
        assertEquals(2, viewModel.sleepHours.value)
        assertEquals("2 hours", viewModel.formatSleepHours(viewModel.sleepHours.value))

        // Set 3 -> displays 3 hours
        viewModel.onSleepHoursChange(3f)
        assertEquals(3, viewModel.sleepHours.value)
        assertEquals("3 hours", viewModel.formatSleepHours(viewModel.sleepHours.value))

        // Set 6 -> displays 6 hours
        viewModel.onSleepHoursChange(6f)
        assertEquals(6, viewModel.sleepHours.value)
        assertEquals("6 hours", viewModel.formatSleepHours(viewModel.sleepHours.value))

        // Set 8 -> displays 8 hours
        viewModel.onSleepHoursChange(8f)
        assertEquals(8, viewModel.sleepHours.value)
        assertEquals("8 hours", viewModel.formatSleepHours(viewModel.sleepHours.value))

        // Set 24 -> displays 24 hours
        viewModel.onSleepHoursChange(24f)
        assertEquals(24, viewModel.sleepHours.value)
        assertEquals("24 hours", viewModel.formatSleepHours(viewModel.sleepHours.value))

        // Set 0 -> displays 0 hours
        viewModel.onSleepHoursChange(0f)
        assertEquals(0, viewModel.sleepHours.value)
        assertEquals("0 hours", viewModel.formatSleepHours(viewModel.sleepHours.value))
    }

    @Test
    fun sleepHours_noUnnecessaryDecimalsAndRounding() {
        // Floating point inputs are rounded to exact whole hours
        viewModel.onSleepHoursChange(6.00000f)
        assertEquals("6 hours", viewModel.formatSleepHours(viewModel.sleepHours.value))

        viewModel.onSleepHoursChange(6.3f)
        assertEquals("6 hours", viewModel.formatSleepHours(viewModel.sleepHours.value))

        viewModel.onSleepHoursChange(6.7f)
        assertEquals("7 hours", viewModel.formatSleepHours(viewModel.sleepHours.value))

        // Bounds clamping (0..24)
        viewModel.onSleepHoursChange(-5f)
        assertEquals(0, viewModel.sleepHours.value)
        assertEquals("0 hours", viewModel.formatSleepHours(viewModel.sleepHours.value))

        viewModel.onSleepHoursChange(30f)
        assertEquals(24, viewModel.sleepHours.value)
        assertEquals("24 hours", viewModel.formatSleepHours(viewModel.sleepHours.value))
    }

    @Test
    fun stressLevel_requiredTestCases() {
        // 0 = Very Low
        viewModel.onStressLevelChange(0f)
        assertEquals(0, viewModel.stressLevel.value)
        assertEquals("Very Low", viewModel.getStressDescription(0))
        assertEquals("0 / 5 – Very Low", viewModel.formatStressLevel(0))

        // 1 = Low
        viewModel.onStressLevelChange(1f)
        assertEquals(1, viewModel.stressLevel.value)
        assertEquals("Low", viewModel.getStressDescription(1))
        assertEquals("1 / 5 – Low", viewModel.formatStressLevel(1))

        // 2 = Mild
        viewModel.onStressLevelChange(2f)
        assertEquals(2, viewModel.stressLevel.value)
        assertEquals("Mild", viewModel.getStressDescription(2))
        assertEquals("2 / 5 – Mild", viewModel.formatStressLevel(2))

        // 3 = Moderate
        viewModel.onStressLevelChange(3f)
        assertEquals(3, viewModel.stressLevel.value)
        assertEquals("Moderate", viewModel.getStressDescription(3))
        assertEquals("3 / 5 – Moderate", viewModel.formatStressLevel(3))

        // 4 = High
        viewModel.onStressLevelChange(4f)
        assertEquals(4, viewModel.stressLevel.value)
        assertEquals("High", viewModel.getStressDescription(4))
        assertEquals("4 / 5 – High", viewModel.formatStressLevel(4))

        // 5 = Very High
        viewModel.onStressLevelChange(5f)
        assertEquals(5, viewModel.stressLevel.value)
        assertEquals("Very High", viewModel.getStressDescription(5))
        assertEquals("5 / 5 – Very High", viewModel.formatStressLevel(5))
    }

    @Test
    fun stressLevel_zeroDisplaysVeryLowExplicitly() {
        // Specific requirement: when the slider is at 0, it MUST display 0 / 5 – Very Low
        viewModel.onStressLevelChange(0f)
        val formatted = viewModel.formatStressLevel(viewModel.stressLevel.value)
        assertEquals("0 / 5 – Very Low", formatted)
    }

    @Test
    fun stressLevel_boundsAndRounding() {
        viewModel.onStressLevelChange(-1f)
        assertEquals(0, viewModel.stressLevel.value)
        assertEquals("0 / 5 – Very Low", viewModel.formatStressLevel(viewModel.stressLevel.value))

        viewModel.onStressLevelChange(6f)
        assertEquals(5, viewModel.stressLevel.value)
        assertEquals("5 / 5 – Very High", viewModel.formatStressLevel(viewModel.stressLevel.value))

        viewModel.onStressLevelChange(2.2f)
        assertEquals(2, viewModel.stressLevel.value)
        assertEquals("2 / 5 – Mild", viewModel.formatStressLevel(viewModel.stressLevel.value))
    }

    @Test
    fun lifestyleActivityOptions_includeFiveRequiredChoicesAndTwoExerciseWorkoutLogging() {
        assertEquals(
            listOf("Walking", "Yoga", "Workout / Exercise", "Rest Day", "Breathing Exercises"),
            LifestyleTrackingViewModel.ACTIVITY_OPTIONS
        )

        // Legacy compatibility for previously stored records
        assertEquals("Workout / Exercise", LifestyleTrackingViewModel.normalizeActivityCategory("Workout"))
        assertEquals("Rest Day", LifestyleTrackingViewModel.normalizeActivityCategory("Rest day"))
        assertEquals("Breathing Exercises", LifestyleTrackingViewModel.normalizeActivityCategory("Breathing Exercises"))

        // Workout / Exercise records 2 exercises + individual durations within backend VARCHAR limits
        viewModel.onActivityChange("Workout / Exercise")
        viewModel.onExercise1NameChange("Pelvic Tilt")
        viewModel.onExercise1MinutesChange("15")
        viewModel.onExercise2NameChange("Child's Pose")
        viewModel.onExercise2MinutesChange("12")

        val (persistedActivity, persistedMins) = LifestyleTrackingViewModel.buildPersistedActivityAndMinutes(
            selectedActivity = viewModel.selectedActivity.value,
            rawMinutes = viewModel.activeMinutes.value,
            ex1Name = viewModel.exercise1Name.value,
            ex1Min = viewModel.exercise1Minutes.value,
            ex2Name = viewModel.exercise2Name.value,
            ex2Min = viewModel.exercise2Minutes.value
        )
        assertEquals("Workout / Exercise: Pelvic Tilt (15m) + Child's Pose (12m)", persistedActivity)
        assertEquals("27 min (15m + 12m)", persistedMins)
        assertTrue(persistedActivity.length <= 100)
        assertTrue(persistedMins.length <= 50)

        // Round-trip parsing restores both exercises and their durations
        val parsed = LifestyleTrackingViewModel.parseActivityDetails(persistedActivity, persistedMins)
        assertEquals("Workout / Exercise", parsed.category)
        assertEquals("Pelvic Tilt", parsed.exercise1Name)
        assertEquals("15", parsed.exercise1Minutes)
        assertEquals("Child's Pose", parsed.exercise2Name)
        assertEquals("12", parsed.exercise2Minutes)
    }

    @Test
    fun lifestyleBreathingExercises_persistsCleanly() {
        viewModel.onActivityChange("Breathing Exercises")
        assertEquals("Breathing Exercises", viewModel.selectedActivity.value)
        assertEquals("10 minutes", viewModel.activeMinutes.value)

        val (activity, mins) = LifestyleTrackingViewModel.buildPersistedActivityAndMinutes(
            selectedActivity = "Breathing Exercises",
            rawMinutes = "15 minutes",
            ex1Name = "",
            ex1Min = "",
            ex2Name = "",
            ex2Min = ""
        )
        assertEquals("Breathing Exercises", activity)
        assertEquals("15 minutes", mins)
    }

    @Test
    fun fullAppTheme_switchesCleanlyBetweenLightBabyPinkAndDarkMode() {
        assertEquals(Color(0xFFEFA6C8), BabyPinkPrimary)

        AppThemeState.setDarkModeForTest(false)
        val lightBg = SplashBackground
        val lightCard = CardSurface
        val lightText = TitleDark
        val lightButton = PrimaryPurple
        assertEquals(Color(0xFFFFF5F9), lightBg)
        assertEquals(Color(0xFFFFFFFF), lightCard)

        AppThemeState.setDarkModeForTest(true)
        val darkBg = SplashBackground
        val darkCard = CardSurface
        val darkText = TitleDark
        val darkButton = PrimaryPurple
        assertEquals(Color(0xFF150E13), darkBg)
        assertEquals(Color(0xFF21161D), darkCard)
        assertNotEquals(lightBg, darkBg)
        assertNotEquals(lightCard, darkCard)
        assertNotEquals(lightText, darkText)
        assertNotEquals(lightButton, darkButton)

        // Restore light mode default
        AppThemeState.setDarkModeForTest(false)
    }
}
