package com.simats.enhancedcyclecareai

import com.simats.enhancedcyclecareai.data.model.CycleRecord
import com.simats.enhancedcyclecareai.data.model.SymptomRecord
import com.simats.enhancedcyclecareai.domain.nutrition.CuisineMealCatalog
import com.simats.enhancedcyclecareai.domain.nutrition.MenstrualHealthScenario
import com.simats.enhancedcyclecareai.domain.nutrition.ScenarioClassificationResult
import com.simats.enhancedcyclecareai.domain.nutrition.UserScenarioClassifier
import com.simats.enhancedcyclecareai.ui.screens.nutrition.PersonalizedNutritionUiState
import com.simats.enhancedcyclecareai.ui.screens.nutrition.PersonalizedNutritionViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Verification test suite for 4 Menstrual Health User Scenarios:
 * 1. Scenario A: General menstrual health user (regular cycles, no PCOS symptoms, no diagnosis).
 * 2. Scenario B: User with irregular cycles or PCOS-associated symptoms (no confirmed diagnosis).
 * 3. Scenario C: User with a confirmed PCOS diagnosis.
 * 4. Scenario D: Proactive menstrual health awareness user (new/incomplete, unsure/undisclosed, proactive habits).
 */
class ScenarioNutritionPersonalizationTest {

    // ─────────────────────────────────────────────────────────────
    // TEST 1: SCENARIO A — GENERAL MENSTRUAL HEALTH USER
    // ─────────────────────────────────────────────────────────────
    @Test
    fun testScenarioA_GeneralMenstrualHealthUser() {
        // User with regular cycles (28-29 days), no PCOS symptoms, no PCOS diagnosis
        val regularCycles = listOf(
            CycleRecord(id = 1, userId = 1, periodStartDate = "2026-08-01", periodEndDate = "2026-08-05"),
            CycleRecord(id = 2, userId = 1, periodStartDate = "2026-08-29", periodEndDate = "2026-09-02"),
            CycleRecord(id = 3, userId = 1, periodStartDate = "2026-09-27", periodEndDate = "2026-10-01")
        )
        val generalSymptoms = listOf(
            SymptomRecord(id = 1, userId = 1, symptomDate = "2026-08-28", symptomName = "Mild Fatigue", severity = "2", notes = null, createdAt = null),
            SymptomRecord(id = 2, userId = 1, symptomDate = "2026-09-26", symptomName = "Mild Cramps", severity = "3", notes = null, createdAt = null)
        )

        val result: ScenarioClassificationResult = UserScenarioClassifier.classify(
            pcosDiagnosis = "No, I have not been diagnosed.",
            cycles = regularCycles,
            symptoms = generalSymptoms,
            typicalCycleLengthDays = 28
        )

        assertEquals("Should classify as Scenario A", MenstrualHealthScenario.SCENARIO_A_GENERAL, result.scenario)
        assertFalse("Must NOT claim confirmed diagnosis", result.hasConfirmedDiagnosis)
        assertFalse("Must NOT mark cycles as irregular", result.hasIrregularCycles)
        assertFalse("Must NOT flag PCOS symptoms", result.hasPcosSymptoms)

        // Check meal plan recommendations for Scenario A
        val meals = CuisineMealCatalog.getRecommendedMeals(
            scenario = result.scenario,
            cuisine = "Indian",
            isVegetarian = true,
            allergies = listOf("Peanuts"),
            restrictions = listOf("No eggs")
        )

        assertEquals("Must return 4 meals", 4, meals.size)
        // General vitality meals
        val breakfast = meals.first { it.category.equals("BREAKFAST", ignoreCase = true) }
        assertTrue("Breakfast should be Idli or Vegetable Poha for general vitality",
            breakfast.title.contains("Idli") || breakfast.title.contains("Poha"))

        val snack = meals.first { it.category.equals("SNACK", ignoreCase = true) }
        assertTrue("Snack should be chana, sundal or fresh fruit with seeds",
            snack.title.contains("Chana") || snack.title.contains("Sundal") || snack.title.contains("Fruit"))

        // Check ViewModel mapping
        val viewModel = PersonalizedNutritionViewModel()
        viewModel.applyPersonalizedScenario(
            session = null,
            classification = result,
            preferredStyle = "Indian · Home-style",
            dietaryPref = "Vegetarian",
            allergies = "Peanuts",
            restrictions = "No eggs",
            isVeg = true
        )

        val state = viewModel.uiState.value
        assertEquals("Screen title should reflect menstrual health", "Menstrual Health Nutrition", state.title)
        assertTrue("Daily tip badge should reflect cycle vitality", state.dailyTipBadge.contains("CYCLE VITALITY"))
        assertTrue("Disclaimer must be non-diagnostic", state.warningText.contains("not a medical diet"))
    }

    // ─────────────────────────────────────────────────────────────
    // TEST 2: SCENARIO B — IRREGULAR CYCLES OR PCOS SYMPTOMS (NO DIAGNOSIS)
    // ─────────────────────────────────────────────────────────────
    @Test
    fun testScenarioB_UserWithIrregularCyclesAndNoDiagnosis() {
        // User with irregular cycle variation (24 to 45 days, variation >= 9), no diagnosis
        val irregularCycles = listOf(
            CycleRecord(id = 1, userId = 1, periodStartDate = "2026-06-01", periodEndDate = "2026-06-06"),
            CycleRecord(id = 2, userId = 1, periodStartDate = "2026-06-25", periodEndDate = "2026-06-30"),
            CycleRecord(id = 3, userId = 1, periodStartDate = "2026-08-09", periodEndDate = "2026-08-14")
        )

        val result = UserScenarioClassifier.classify(
            pcosDiagnosis = "No, I have not been diagnosed.",
            cycles = irregularCycles,
            symptoms = emptyList(),
            typicalCycleLengthDays = 38
        )

        assertEquals("Should classify as Scenario B", MenstrualHealthScenario.SCENARIO_B_IRREGULAR_OR_SYMPTOMS, result.scenario)
        assertTrue("Should detect irregular cycles", result.hasIrregularCycles)
        assertFalse("Must NOT claim confirmed diagnosis", result.hasConfirmedDiagnosis)
        // Must not diagnose PCOS
        assertFalse("Must not claim patient has PCOS", result.disclaimerText.contains("You have PCOS"))
        assertTrue("Must emphasize non-diagnostic supportive nature", result.disclaimerText.contains("does not diagnose PCOS"))

        // Nutrition recommendations should prioritize Low-GI & steady glucose
        val meals = CuisineMealCatalog.getRecommendedMeals(
            scenario = result.scenario,
            cuisine = "Indian",
            isVegetarian = true,
            allergies = listOf("Peanuts"),
            restrictions = listOf("No eggs")
        )

        val breakfast = meals.first { it.category.equals("BREAKFAST", ignoreCase = true) }
        assertEquals("Besan Chilla with Mint Chutney", breakfast.title)
        assertTrue("Nutrition highlight must emphasize low GI or plant protein",
            breakfast.nutritionHighlight.contains("Low GI", ignoreCase = true) ||
                    breakfast.nutritionHighlight.contains("protein", ignoreCase = true))

        val snack = meals.first { it.category.equals("SNACK", ignoreCase = true) }
        assertEquals("Spiced Chickpea & Moong Sundal", snack.title)

        // ViewModel verification
        val viewModel = PersonalizedNutritionViewModel()
        viewModel.applyPersonalizedScenario(
            session = null,
            classification = result,
            preferredStyle = "Indian · Home-style",
            dietaryPref = "Vegetarian",
            allergies = "Peanuts",
            restrictions = "No eggs",
            isVeg = true
        )

        val state = viewModel.uiState.value
        assertEquals("Cycle & Symptom Nutrition Care", state.title)
        assertTrue("Daily tip must focus on low-GI & blood sugar stability",
            state.dailyTipBadge.contains("LOW-GI") || state.dailyTipTitle.contains("low glycemic"))
        assertTrue("Must warn that it does not diagnose PCOS",
            state.warningText.contains("does not diagnose PCOS"))
    }

    @Test
    fun testScenarioB_UserWithPcosAssociatedSymptomsAndNoDiagnosis() {
        // User with regular cycle length but recurring PCOS-associated symptoms (Acne & Facial hair)
        val regularCycles = listOf(
            CycleRecord(id = 1, userId = 1, periodStartDate = "2026-08-01", periodEndDate = "2026-08-05"),
            CycleRecord(id = 2, userId = 1, periodStartDate = "2026-08-29", periodEndDate = "2026-09-02")
        )
        val pcosSymptoms = listOf(
            SymptomRecord(id = 1, userId = 1, symptomDate = "2026-08-10", symptomName = "Acne breakout", severity = "7", notes = null, createdAt = null),
            SymptomRecord(id = 2, userId = 1, symptomDate = "2026-08-20", symptomName = "Acne breakout", severity = "6", notes = null, createdAt = null),
            SymptomRecord(id = 3, userId = 1, symptomDate = "2026-08-15", symptomName = "Excess facial hair", severity = "5", notes = null, createdAt = null)
        )

        val result = UserScenarioClassifier.classify(
            pcosDiagnosis = "I'm unsure.",
            cycles = regularCycles,
            symptoms = pcosSymptoms,
            typicalCycleLengthDays = 28
        )

        assertEquals("Should classify as Scenario B due to symptoms", MenstrualHealthScenario.SCENARIO_B_IRREGULAR_OR_SYMPTOMS, result.scenario)
        assertTrue("Should detect PCOS-associated symptoms", result.hasPcosSymptoms)
        assertEquals("Should identify both symptoms", 2, result.identifiedPcosSymptoms.size)
        assertFalse("Must NOT claim confirmed diagnosis", result.hasConfirmedDiagnosis)
    }

    // ─────────────────────────────────────────────────────────────
    // TEST 3: SCENARIO C — DIAGNOSED PCOS USER
    // ─────────────────────────────────────────────────────────────
    @Test
    fun testScenarioC_DiagnosedPcosUser() {
        // Voluntary confirmed PCOS diagnosis by a healthcare professional
        val result = UserScenarioClassifier.classify(
            pcosDiagnosis = "Yes, diagnosed by a healthcare professional.",
            cycles = emptyList(),
            symptoms = emptyList(),
            typicalCycleLengthDays = 32
        )

        assertEquals("Should classify as Scenario C", MenstrualHealthScenario.SCENARIO_C_DIAGNOSED_PCOS, result.scenario)
        assertTrue("Has confirmed diagnosis voluntarily reported", result.hasConfirmedDiagnosis)
        assertTrue("Disclaimer must clarify nutrition does not cure PCOS",
            result.disclaimerText.contains("Nutrition does not treat or cure PCOS"))

        // Meals should be PCOS-supportive
        val meals = CuisineMealCatalog.getRecommendedMeals(
            scenario = result.scenario,
            cuisine = "Indian",
            isVegetarian = true,
            allergies = listOf("Peanuts"),
            restrictions = listOf("No eggs")
        )

        val breakfast = meals.first { it.category.equals("BREAKFAST", ignoreCase = true) }
        assertEquals("Besan Chilla with Mint Chutney", breakfast.title)

        val lunch = meals.first { it.category.equals("LUNCH", ignoreCase = true) }
        assertTrue("Lunch should be paneer bhurji, dal or chana",
            lunch.title.contains("Paneer") || lunch.title.contains("Dal") || lunch.title.contains("Chana"))

        // ViewModel verification
        val viewModel = PersonalizedNutritionViewModel()
        viewModel.applyPersonalizedScenario(
            session = null,
            classification = result,
            preferredStyle = "Indian · Home-style",
            dietaryPref = "Vegetarian",
            allergies = "Peanuts",
            restrictions = "No eggs",
            isVeg = true
        )

        val state = viewModel.uiState.value
        assertEquals("PCOS Supportive Nutrition", state.title)
        assertTrue("Tip badge should reflect PCOS & insulin care", state.dailyTipBadge.contains("PCOS NUTRITION"))
        assertTrue("Warning must clarify foods do not treat or cure PCOS",
            state.warningText.contains("Foods do not treat or cure PCOS"))
    }

    // ─────────────────────────────────────────────────────────────
    // TEST 4: SCENARIO D — PROACTIVE HEALTH AWARENESS USER
    // ─────────────────────────────────────────────────────────────
    @Test
    fun testScenarioD_ProactiveHealthAwarenessUser() {
        // New or proactive tracking user with no diagnosis, no recurring symptoms, wanting proactive habits
        val result = UserScenarioClassifier.classify(
            pcosDiagnosis = "No, I have not been diagnosed.",
            cycles = listOf(CycleRecord(id = 1, userId = 1, periodStartDate = "2026-09-01", periodEndDate = "2026-09-05")), // only 1 cycle
            symptoms = emptyList(),
            typicalCycleLengthDays = 28
        )

        assertEquals("Should classify as Scenario D", MenstrualHealthScenario.SCENARIO_D_AWARENESS, result.scenario)
        assertFalse("Must not have confirmed diagnosis", result.hasConfirmedDiagnosis)
        assertFalse("Must not have irregular cycles", result.hasIrregularCycles)
        assertFalse("Must not have PCOS symptoms", result.hasPcosSymptoms)

        // ViewModel verification
        val viewModel = PersonalizedNutritionViewModel()
        viewModel.applyPersonalizedScenario(
            session = null,
            classification = result,
            preferredStyle = "Indian · Home-style",
            dietaryPref = "Vegetarian",
            allergies = "Peanuts",
            restrictions = "No eggs",
            isVeg = true
        )

        val state = viewModel.uiState.value
        assertEquals("Proactive Health & Nutrition", state.title)
        assertTrue("Tip badge should reflect proactive wellness", state.dailyTipBadge.contains("PROACTIVE WELLNESS"))
        assertTrue("Warning should reflect everyday balanced eating", state.warningText.contains("balanced nutrition"))
    }

    // ─────────────────────────────────────────────────────────────
    // TEST 5: EDGE CASES & SAFE NORMALIZATION
    // ─────────────────────────────────────────────────────────────
    @Test
    fun testEdgeCases_UnsureAndPreferNotToDisclose() {
        // "I'm unsure." with no symptoms -> Scenario D
        val resultUnsure = UserScenarioClassifier.classify(
            pcosDiagnosis = "I'm unsure.",
            cycles = emptyList(),
            symptoms = emptyList()
        )
        assertEquals(MenstrualHealthScenario.SCENARIO_D_AWARENESS, resultUnsure.scenario)

        // "Prefer not to disclose." with no symptoms -> Scenario D
        val resultDisclose = UserScenarioClassifier.classify(
            pcosDiagnosis = "Prefer not to disclose.",
            cycles = emptyList(),
            symptoms = emptyList()
        )
        assertEquals(MenstrualHealthScenario.SCENARIO_D_AWARENESS, resultDisclose.scenario)
    }

    @Test
    fun testEdgeCases_LegacyValuesNormalization() {
        // Legacy "Yes" matches confirmed diagnosis
        assertTrue(UserScenarioClassifier.isConfirmedPcosDiagnosis("Yes"))
        assertTrue(UserScenarioClassifier.isConfirmedPcosDiagnosis("yes"))

        // Legacy "No, not diagnosed." matches explicit non-diagnosis
        assertTrue(UserScenarioClassifier.isExplicitNonDiagnosis("No, not diagnosed."))
        assertTrue(UserScenarioClassifier.isExplicitNonDiagnosis("no"))
        assertFalse(UserScenarioClassifier.isConfirmedPcosDiagnosis("No, not diagnosed."))
    }

    @Test
    fun testDietaryRestrictionsPreservedAcrossScenarios() {
        // Non-vegetarian user in Scenario B
        val nonVegMeals = CuisineMealCatalog.getRecommendedMeals(
            scenario = MenstrualHealthScenario.SCENARIO_B_IRREGULAR_OR_SYMPTOMS,
            cuisine = "Indian",
            isVegetarian = false,
            allergies = listOf("Peanuts"),
            restrictions = emptyList()
        )

        assertEquals(4, nonVegMeals.size)
        // Check peanut allergy respected
        for (meal in nonVegMeals) {
            assertFalse("Peanut allergy must be respected",
                meal.ingredients.any { it.contains("peanut", ignoreCase = true) })
        }

        // Egg restriction respected
        val eggRestrictedMeals = CuisineMealCatalog.getRecommendedMeals(
            scenario = MenstrualHealthScenario.SCENARIO_C_DIAGNOSED_PCOS,
            cuisine = "Indian",
            isVegetarian = true,
            allergies = listOf("Peanuts"),
            restrictions = listOf("No eggs")
        )
        for (meal in eggRestrictedMeals) {
            assertFalse("Egg restriction must be respected",
                meal.ingredients.any { it.contains("egg", ignoreCase = true) })
        }
    }

    @Test
    fun testScenarioCategoryAlternativesPrioritizeRelevance() {
        // In Scenario B/C, alternatives should rank low-GI / hormone-supportive meals first
        val alternativesB = CuisineMealCatalog.getCategoryMealAlternatives(
            category = "BREAKFAST",
            scenario = MenstrualHealthScenario.SCENARIO_B_IRREGULAR_OR_SYMPTOMS,
            cuisine = "Indian",
            isVegetarian = true
        )

        assertNotNull("Alternatives must not be empty", alternativesB)
        assertTrue("Should offer alternatives", alternativesB.isNotEmpty())
        assertEquals("First breakfast alternative for Scenario B/C should be Besan Chilla",
            "Besan Chilla with Mint Chutney", alternativesB.first().title)

        // In Scenario A/D, alternatives should prioritize gentle digestion & vitality
        val alternativesA = CuisineMealCatalog.getCategoryMealAlternatives(
            category = "BREAKFAST",
            scenario = MenstrualHealthScenario.SCENARIO_A_GENERAL,
            cuisine = "Indian",
            isVegetarian = true
        )

        assertTrue("First breakfast alternative for Scenario A/D should be Poha or Idli",
            alternativesA.first().title.contains("Poha") || alternativesA.first().title.contains("Idli"))
    }

    // ─────────────────────────────────────────────────────────────
    // TEST 6: MULTI-MODAL LIFESTYLE & PATTERN ANALYSIS INTEGRATION
    // ─────────────────────────────────────────────────────────────
    @Test
    fun testLifestyleRecordsEnrichClassificationAndWhyCards() {
        val lifestyle = listOf(
            com.simats.enhancedcyclecareai.data.session.SessionManager.LifestyleRecord(
                sleepHours = 5,
                stressLevel = 4,
                activity = "Walking",
                activeMinutes = "20 min",
                hydration = 4,
                observations = "Exams week, feeling tired",
                date = "2026-10-01"
            )
        )

        val result = UserScenarioClassifier.classify(
            pcosDiagnosis = "No, I have not been diagnosed.",
            cycles = emptyList(),
            symptoms = emptyList(),
            typicalCycleLengthDays = 28,
            lifestyleRecords = lifestyle
        )

        assertTrue("Should detect sleep deficit", result.hasSleepDeficit)
        assertTrue("Should detect high stress", result.hasHighStress)
        assertTrue("Should detect low hydration", result.hasLowHydration)
        assertNotNull("Should create lifestyle insight", result.lifestyleInsight)
        assertTrue("Insight must mention sleep and stress", result.lifestyleInsight!!.contains("sleep"))

        // Test that ViewModel adds sleep recovery Why card
        val viewModel = PersonalizedNutritionViewModel()
        viewModel.applyPersonalizedScenario(
            session = null,
            classification = result,
            preferredStyle = "Indian · Home-style",
            dietaryPref = "Vegetarian"
        )

        val whyTitles = viewModel.uiState.value.whyItems.map { it.title }
        assertTrue("Should include sleep recovery card",
            whyTitles.any { it.contains("restful sleep", ignoreCase = true) })
    }

    @Test
    fun testPatternAnalysisFeedsIntoClassification() {
        val patternCard = com.simats.enhancedcyclecareai.data.model.AnalysisCard(
            title = "Cycle Pattern",
            badgeText = "Irregular Variation",
            badgeCategory = "Warning",
            description = "Cycle length variation of 14 days detected across recorded periods.",
            footerText = "Track upcoming dates",
            iconName = "calendar"
        )
        val patternData = com.simats.enhancedcyclecareai.data.model.PatternAnalysisData(
            userId = 1,
            hasSufficientData = true,
            insufficientDataReason = null,
            periodAnalyzed = "Aug - Oct 2026",
            cycleCount = 3,
            symptomCount = 5,
            severityTrend = "Stable",
            recurringSymptoms = listOf("Acne"),
            premenstrualSymptoms = emptyList(),
            menstrualSymptoms = emptyList(),
            repeatedCombinations = emptyList(),
            cards = listOf(patternCard)
        )

        val result = UserScenarioClassifier.classify(
            pcosDiagnosis = "No, I have not been diagnosed.",
            cycles = emptyList(),
            symptoms = emptyList(),
            existingPatternResult = patternData
        )

        assertEquals("Pattern analysis irregularity should activate Scenario B",
            MenstrualHealthScenario.SCENARIO_B_IRREGULAR_OR_SYMPTOMS, result.scenario)
        assertTrue("Must indicate irregular cycles", result.hasIrregularCycles)
        assertNotNull("Must include pattern summary", result.patternAnalysisSummary)
        assertTrue(result.patternAnalysisSummary!!.contains("Irregular Variation"))
    }

    @Test
    fun testRecommendationEnginePersonalizesNutritionPerScenario() {
        // Test Scenario C in RecommendationEngine
        val guidanceC = com.simats.enhancedcyclecareai.domain.guidance.RecommendationEngine.generate(
            userId = 1,
            userName = "Ananya",
            cycles = emptyList(),
            symptoms = emptyList(),
            preferredCuisine = "Indian",
            dietaryPreference = "Vegetarian",
            pcosDiagnosis = "Yes, diagnosed by a healthcare professional."
        )

        val nutRecC = guidanceC.recommendations.first { it.category == "Nutrition" }
        assertTrue("Title must reflect PCOS-supportive care", nutRecC.title.contains("PCOS-Supportive"))
        assertTrue("Description must mention low-GI meals like besan chilla",
            nutRecC.description.contains("besan chilla", ignoreCase = true) || nutRecC.description.contains("low-GI", ignoreCase = true))

        // Test Scenario B in RecommendationEngine
        val irregularCycles = listOf(
            CycleRecord(id = 1, userId = 1, periodStartDate = "2026-06-01", periodEndDate = "2026-06-05"),
            CycleRecord(id = 2, userId = 1, periodStartDate = "2026-06-25", periodEndDate = "2026-06-30"),
            CycleRecord(id = 3, userId = 1, periodStartDate = "2026-08-09", periodEndDate = "2026-08-14")
        )
        val guidanceB = com.simats.enhancedcyclecareai.domain.guidance.RecommendationEngine.generate(
            userId = 1,
            userName = "Priya",
            cycles = irregularCycles,
            symptoms = emptyList(),
            preferredCuisine = "Indian",
            dietaryPreference = "Vegetarian",
            pcosDiagnosis = "No, not diagnosed."
        )

        val nutRecB = guidanceB.recommendations.first { it.category == "Nutrition" }
        assertTrue("Title must reflect cycle & glucose support", nutRecB.title.contains("Cycle & Glucose"))
        assertTrue("Must mention low-GI staples without claiming diagnosis",
            nutRecB.description.contains("low-GI", ignoreCase = true) && !nutRecB.reason.contains("You have PCOS"))
    }
}
