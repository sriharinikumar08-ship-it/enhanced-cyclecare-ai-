package com.simats.enhancedcyclecareai

import com.simats.enhancedcyclecareai.data.model.CycleRecord
import com.simats.enhancedcyclecareai.data.model.SymptomRecord
import com.simats.enhancedcyclecareai.data.session.SessionManager.LifestyleRecord
import com.simats.enhancedcyclecareai.domain.guidance.DataCompleteness
import com.simats.enhancedcyclecareai.domain.guidance.PcosExerciseCatalog
import com.simats.enhancedcyclecareai.domain.guidance.PersonalizedPcosMovementEngine
import com.simats.enhancedcyclecareai.ui.screens.guidance.ExerciseGuidanceViewModel
import com.simats.enhancedcyclecareai.ui.screens.guidance.YogaAndBreathingViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class PersonalizedPcosMovementTest {

    private fun daysAgoIso(daysAgo: Int, ref: Date): String {
        val cal = Calendar.getInstance().apply {
            time = ref
            add(Calendar.DAY_OF_MONTH, -daysAgo)
        }
        return SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).format(cal.time)
    }

    @Test
    fun missingRecords_disclosesLimitedInformationWithoutInventingData() {
        val profile = PersonalizedPcosMovementEngine.analyzeAndRecommend(
            cycles = emptyList(),
            symptoms = emptyList(),
            lifestyleRecords = emptyList(),
            todayDayOfWeek = Calendar.MONDAY
        )

        assertEquals(DataCompleteness.LIMITED, profile.dataCompleteness)
        assertTrue(profile.isLimitedData)
        assertNotNull(profile.limitedDataNoticeEn)
        assertTrue(profile.limitedDataNoticeEn!!.contains("Limited information", ignoreCase = true))
        assertTrue(profile.cycleSummaryEn.contains("No Cycle Tracking entries", ignoreCase = true))
        assertTrue(profile.symptomSummaryEn.contains("No Symptom Tracking entries", ignoreCase = true))
        assertTrue(profile.lifestyleSummaryEn.contains("No Lifestyle Tracking records", ignoreCase = true))

        assertEquals(7, profile.weeklyPlan.size)
        profile.weeklyPlan.forEach { day ->
            assertEquals(2, day.exerciseIds.size)
            day.exerciseIds.forEach { id ->
                val item = PcosExerciseCatalog.findById(id)
                assertNotNull(item)
                assertTrue("Expected ~10-min beginner duration for $id", item!!.durationMinutes in 6..12)
                assertTrue(item.stepsEn.isNotEmpty())
            }
        }
    }

    @Test
    fun partialRecords_explicitlyNamesMissingRecordSources() {
        val ref = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).parse("2026-12-01")!!
        val cycles = listOf(
            CycleRecord(1, 17, daysAgoIso(45, ref), daysAgoIso(40, ref), null, null),
            CycleRecord(2, 17, daysAgoIso(12, ref), daysAgoIso(7, ref), null, null)
        )

        val profile = PersonalizedPcosMovementEngine.analyzeAndRecommend(
            cycles = cycles,
            symptoms = emptyList(),
            lifestyleRecords = emptyList(),
            referenceToday = ref
        )

        assertEquals(DataCompleteness.PARTIAL, profile.dataCompleteness)
        assertTrue(profile.isLimitedData)
        assertNotNull(profile.limitedDataNoticeEn)
        assertTrue(profile.limitedDataNoticeEn!!.contains("partial information", ignoreCase = true))
        assertTrue(profile.limitedDataNoticeEn!!.contains("Symptom", ignoreCase = true))
        assertTrue(profile.limitedDataNoticeEn!!.contains("Lifestyle", ignoreCase = true))
    }

    @Test
    fun distinctUserProfiles_receiveDifferentTailoredDailyRoutinesAndBreathing() {
        val ref = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).parse("2026-12-01")!!

        // User A: Irregular cycles + high stress (5/5) + short sleep (5h) + fatigue
        val userACycles = listOf(
            CycleRecord(1, 1, daysAgoIso(95, ref), daysAgoIso(90, ref), null, null),
            CycleRecord(2, 1, daysAgoIso(66, ref), daysAgoIso(61, ref), null, null),
            CycleRecord(3, 1, daysAgoIso(22, ref), daysAgoIso(17, ref), null, null)
        )
        val userASymptoms = listOf(
            SymptomRecord(id = 1, userId = 1, symptomName = "Fatigue", severity = "8 / 10 · Severe", symptomDate = daysAgoIso(2, ref), notes = "exhausted", createdAt = null),
            SymptomRecord(id = 2, userId = 1, symptomName = "Anxiety", severity = "7 / 10 · Severe", symptomDate = daysAgoIso(1, ref), notes = "poor sleep", createdAt = null)
        )
        val userALifestyle = listOf(
            LifestyleRecord(sleepHours = 5, stressLevel = 5, activity = "Rest Day", activeMinutes = "0 min", hydration = 5, observations = "Very stressed", date = daysAgoIso(1, ref)),
            LifestyleRecord(sleepHours = 5, stressLevel = 4, activity = "Rest Day", activeMinutes = "10 min", hydration = 6, observations = "Late night", date = daysAgoIso(2, ref))
        )

        // User B: Regular cycles (not on period) + sedentary desk lifestyle + mild stress
        val userBCycles = listOf(
            CycleRecord(1, 2, daysAgoIso(70, ref), daysAgoIso(65, ref), null, null),
            CycleRecord(2, 2, daysAgoIso(41, ref), daysAgoIso(36, ref), null, null),
            CycleRecord(3, 2, daysAgoIso(12, ref), daysAgoIso(7, ref), null, null)
        )
        val userBSymptoms = listOf(
            SymptomRecord(id = 1, userId = 2, symptomName = "Bloating", severity = "4 / 10 · Mild", symptomDate = daysAgoIso(3, ref), notes = "after sitting at desk", createdAt = null)
        )
        val userBLifestyle = listOf(
            LifestyleRecord(sleepHours = 8, stressLevel = 3, activity = "Rest Day", activeMinutes = "0 min", hydration = 7, observations = "Desk work and sitting all day", date = daysAgoIso(1, ref)),
            LifestyleRecord(sleepHours = 8, stressLevel = 3, activity = "Rest Day", activeMinutes = "5 min", hydration = 7, observations = "Office sitting", date = daysAgoIso(2, ref))
        )

        val profileA = PersonalizedPcosMovementEngine.analyzeAndRecommend(
            cycles = userACycles,
            symptoms = userASymptoms,
            lifestyleRecords = userALifestyle,
            todayDayOfWeek = Calendar.TUESDAY,
            referenceToday = ref
        )
        val profileB = PersonalizedPcosMovementEngine.analyzeAndRecommend(
            cycles = userBCycles,
            symptoms = userBSymptoms,
            lifestyleRecords = userBLifestyle,
            todayDayOfWeek = Calendar.TUESDAY,
            referenceToday = ref
        )

        val todayA = profileA.weeklyPlan.first { it.dayNumber == 2 }
        val todayB = profileB.weeklyPlan.first { it.dayNumber == 2 }

        assertNotEquals(
            "High-stress poor-sleep user and sedentary desk user should not receive identical routines",
            todayA.exerciseIds.toSet(),
            todayB.exerciseIds.toSet()
        )
        assertEquals("breath_478", profileA.recommendedBreathingId)
        assertEquals("breath_box", profileB.recommendedBreathingId)
        assertTrue(profileA.isLimitedData.not())
        assertTrue(profileB.isLimitedData.not())
        assertTrue(profileA.cautionNoteEn!!.contains("higher-intensity", ignoreCase = true))

        // Safety guardrail checks
        val combinedText = "${profileA.personalizedPlanRationaleEn} ${profileA.cautionNoteEn} ${profileB.personalizedPlanRationaleEn}"
        assertFalse(combinedText.contains("cures PCOS", ignoreCase = true))
        assertFalse(combinedText.contains("you have PCOS", ignoreCase = true))
    }

    @Test
    fun menstrualCrampsAndViewModels_prioritizePelvicComfortAndGentleBellyBreath() {
        val ref = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).parse("2026-12-01")!!
        val cycles = listOf(
            CycleRecord(1, 3, daysAgoIso(32, ref), daysAgoIso(27, ref), null, null),
            CycleRecord(2, 3, daysAgoIso(2, ref), null, null, null) // Active Day 3 of period
        )
        val symptoms = listOf(
            SymptomRecord(id = 1, userId = 3, symptomName = "Cramps", severity = "6 / 10 · Moderate", symptomDate = daysAgoIso(1, ref), notes = "lower pelvic pain", createdAt = null),
            SymptomRecord(id = 2, userId = 3, symptomName = "Back pain", severity = "5 / 10 · Moderate", symptomDate = daysAgoIso(0, ref), notes = null, createdAt = null)
        )
        val lifestyle = listOf(
            LifestyleRecord(sleepHours = 7, stressLevel = 3, activity = "Walking", activeMinutes = "20 min", hydration = 7, observations = "Mild cramps", date = daysAgoIso(1, ref))
        )

        val exerciseVm = ExerciseGuidanceViewModel()
        exerciseVm.applyTrackingSnapshot(cycles, symptoms, lifestyle, todayDayOfWeek = Calendar.WEDNESDAY)
        val exState = exerciseVm.uiState.value
        val todayIds = exState.weeklyPlan.first { it.dayNumber == exState.todayDayNumber }.exerciseIds

        assertEquals(2, todayIds.size)
        assertEquals(DataCompleteness.COMPLETE, exState.personalization.dataCompleteness)
        assertTrue(
            "Active menstrual cramps should recommend restorative pelvic/calm practices",
            todayIds.any {
                it in setOf("pcos_yoga_childs_pose", "pcos_yoga_legs_wall", "pcos_yoga_butterfly", "pcos_pelvic_tilt_bridge", "pcos_breath_478", "pcos_relax_body_scan")
            }
        )

        val yogaVm = YogaAndBreathingViewModel()
        yogaVm.applyTrackingSnapshot(cycles, symptoms, lifestyle)
        val yogaState = yogaVm.uiState.value

        assertEquals("breath_belly", yogaState.selectedBreathingId)
        assertEquals("breath_belly", yogaState.breathingPractices.first().id)
        assertTrue(yogaState.personalization.recommendedBreathingReasonEn.contains("cramps", ignoreCase = true))
        assertTrue(yogaState.yogaAndMobilityItems.isNotEmpty())
        assertTrue(yogaState.relaxationItems.isNotEmpty())
    }
}
