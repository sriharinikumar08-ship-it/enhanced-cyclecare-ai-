package com.simats.enhancedcyclecareai

import com.simats.enhancedcyclecareai.data.model.CycleRecord
import com.simats.enhancedcyclecareai.data.session.SessionManager.UserExperienceType
import com.simats.enhancedcyclecareai.domain.nutrition.UserScenarioClassifier
import com.simats.enhancedcyclecareai.ui.screendir.ScreenDirectoryViewModel
import com.simats.enhancedcyclecareai.ui.screens.analysis.DataSummaryUiEvent
import com.simats.enhancedcyclecareai.ui.screens.analysis.DataSummaryViewModel
import com.simats.enhancedcyclecareai.ui.screens.guidance.ExerciseGuidanceViewModel
import com.simats.enhancedcyclecareai.ui.screens.nutrition.PersonalizedNutritionViewModel
import com.simats.enhancedcyclecareai.ui.screens.tracking.cycle.CycleDetailsViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase1TwoExperiencesAuditTest {

    @Test
    fun userExperienceType_mapsConfirmedPcosDiagnosisToSupportiveCareOnly() {
        assertEquals(
            UserExperienceType.PCOS_SUPPORTIVE_CARE,
            UserScenarioClassifier.getUserExperienceType("Yes, diagnosed by a healthcare professional.")
        )
        assertEquals(
            UserExperienceType.PCOS_SUPPORTIVE_CARE,
            UserScenarioClassifier.getUserExperienceType("yes")
        )

        assertEquals(
            UserExperienceType.GENERAL_MENSTRUAL_HEALTH,
            UserScenarioClassifier.getUserExperienceType("No, I have not been diagnosed.")
        )
        assertEquals(
            UserExperienceType.GENERAL_MENSTRUAL_HEALTH,
            UserScenarioClassifier.getUserExperienceType("No, not diagnosed.")
        )
        assertEquals(
            UserExperienceType.GENERAL_MENSTRUAL_HEALTH,
            UserScenarioClassifier.getUserExperienceType("I'm unsure.")
        )
        assertEquals(
            UserExperienceType.GENERAL_MENSTRUAL_HEALTH,
            UserScenarioClassifier.getUserExperienceType("Prefer not to disclose.")
        )
        assertEquals(
            UserExperienceType.GENERAL_MENSTRUAL_HEALTH,
            UserScenarioClassifier.getUserExperienceType(null)
        )
        assertEquals(
            UserExperienceType.GENERAL_MENSTRUAL_HEALTH,
            UserScenarioClassifier.getUserExperienceType("")
        )
    }

    @Test
    fun personalizedNutrition_distinguishesExperienceAAndExperienceB() {
        val nutritionVm = PersonalizedNutritionViewModel()

        val generalClassification = UserScenarioClassifier.classify(
            pcosDiagnosis = "No, I have not been diagnosed.",
            cycles = listOf(
                CycleRecord(1, 1, "2026-08-01", "2026-08-05", null, null),
                CycleRecord(2, 1, "2026-08-29", "2026-09-02", null, null),
                CycleRecord(3, 1, "2026-09-26", "2026-09-30", null, null)
            ),
            symptoms = emptyList(),
            typicalCycleLengthDays = 28
        )
        nutritionVm.applyPersonalizedScenario(session = null, classification = generalClassification)
        assertEquals("GENERAL MENSTRUAL HEALTH • NUTRITION", nutritionVm.uiState.value.subtitle)
        assertFalse(nutritionVm.uiState.value.title.contains("PCOS"))

        val pcosClassification = UserScenarioClassifier.classify(
            pcosDiagnosis = "Yes, diagnosed by a healthcare professional.",
            cycles = emptyList(),
            symptoms = emptyList(),
            typicalCycleLengthDays = 34
        )
        nutritionVm.applyPersonalizedScenario(session = null, classification = pcosClassification)
        assertEquals("PCOS SUPPORTIVE CARE • NUTRITION", nutritionVm.uiState.value.subtitle)
        assertEquals("PCOS Supportive Nutrition", nutritionVm.uiState.value.title)
        assertTrue(nutritionVm.uiState.value.warningText.contains("do not treat or cure PCOS"))
    }

    @Test
    fun screenDirectory_excludesRetiredPredictionScreensAndIncludesExerciseGuidance() {
        val directoryVm = ScreenDirectoryViewModel()
        val keys = directoryVm.uiState.value.screens.map { it.destinationKey }.toSet()

        assertFalse(keys.contains("DataPreprocessing"))
        assertFalse(keys.contains("AiHealthAnalysis"))
        assertFalse(keys.contains("PatternDetection"))
        assertFalse(keys.contains("PcosRelatedPattern"))
        assertFalse(keys.contains("GeneralMenstrualPattern"))
        assertTrue(keys.contains("ExerciseGuidance"))
        assertTrue(keys.contains("PersonalizedGuidance"))
        assertTrue(keys.contains("PersonalizedNutrition"))
    }

    @Test
    fun cycleDetails_usesPlainUnderstandableLabels() {
        val cycleDetailsVm = CycleDetailsViewModel()
        val state = cycleDetailsVm.uiState.value

        assertEquals("Average cycle length", state.averageCycleLabel)
        assertEquals("Cycle variation", state.variationLabel)
        assertFalse(state.averageCycleLabel.contains("P25"))
        assertFalse(state.footerDisclaimer.contains("predict PCOS", ignoreCase = true))
    }

    @Test
    fun dataSummary_onGuidanceClicked_emitsNavigateToGuidance() = runBlocking {
        val vm = DataSummaryViewModel()
        vm.onGuidanceClicked()
        assertEquals(DataSummaryUiEvent.NavigateToGuidance, vm.uiEvent.first())
    }

    @Test
    fun exerciseGuidance_defaultStateMatchesGeneralMenstrualHealth() {
        val vm = ExerciseGuidanceViewModel()
        assertEquals(UserExperienceType.GENERAL_MENSTRUAL_HEALTH, vm.uiState.value.experienceType)
        assertTrue(vm.uiState.value.categories.contains("Yoga & Stretch"))
        assertTrue(vm.uiState.value.categories.contains("Rest & Recovery"))
    }
}
