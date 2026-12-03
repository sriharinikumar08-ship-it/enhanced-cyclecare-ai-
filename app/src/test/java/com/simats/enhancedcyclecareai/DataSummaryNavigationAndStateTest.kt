package com.simats.enhancedcyclecareai

import com.simats.enhancedcyclecareai.ui.screens.analysis.DataSummaryUiEvent
import com.simats.enhancedcyclecareai.ui.screens.analysis.DataSummaryViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test

class DataSummaryNavigationAndStateTest {

    private lateinit var viewModel: DataSummaryViewModel

    @Before
    fun setup() {
        viewModel = DataSummaryViewModel()
    }

    @Test
    fun editActions_emitCorrectNavigationEvents() = runBlocking {
        // Test 1: Cycle history edit
        viewModel.onEditCycleHistory()
        assertEquals(DataSummaryUiEvent.NavigateToCycleTracking, viewModel.uiEvent.first())

        // Test 2: Symptoms edit
        viewModel.onEditSymptoms()
        assertEquals(DataSummaryUiEvent.NavigateToSymptomTracking, viewModel.uiEvent.first())

        // Test 3: Lifestyle edit
        viewModel.onEditLifestyle()
        assertEquals(DataSummaryUiEvent.NavigateToLifestyleTracking, viewModel.uiEvent.first())

        // Test 4: Dietary preferences edit
        viewModel.onEditDietaryPreferences()
        assertEquals(DataSummaryUiEvent.NavigateToDietaryPreferences, viewModel.uiEvent.first())
    }

    @Test
    fun viewRecordedDetailsActions_emitCorrectNavigationEvents() = runBlocking {
        // Test 5: Cycle history view details
        viewModel.onViewCycleDetails()
        assertEquals(DataSummaryUiEvent.NavigateToCycleDetails, viewModel.uiEvent.first())

        // Test 6: Symptoms view details
        viewModel.onViewSymptomDetails()
        assertEquals(DataSummaryUiEvent.NavigateToSymptomDetails, viewModel.uiEvent.first())

        // Test 7: Lifestyle view details
        viewModel.onViewLifestyleDetails()
        assertEquals(DataSummaryUiEvent.NavigateToLifestyleDetails, viewModel.uiEvent.first())

        // Test 8: Dietary preferences view details
        viewModel.onViewDietaryDetails()
        assertEquals(DataSummaryUiEvent.NavigateToDietaryDetails, viewModel.uiEvent.first())
    }

    @Test
    fun genericSectionDelegators_routeToExactEvents() = runBlocking {
        viewModel.onEditSection("Cycle history")
        assertEquals(DataSummaryUiEvent.NavigateToCycleTracking, viewModel.uiEvent.first())

        viewModel.onViewDetails("Cycle history")
        assertEquals(DataSummaryUiEvent.NavigateToCycleDetails, viewModel.uiEvent.first())

        viewModel.onEditSection("Symptoms")
        assertEquals(DataSummaryUiEvent.NavigateToSymptomTracking, viewModel.uiEvent.first())

        viewModel.onViewDetails("Symptoms")
        assertEquals(DataSummaryUiEvent.NavigateToSymptomDetails, viewModel.uiEvent.first())

        viewModel.onEditSection("Lifestyle")
        assertEquals(DataSummaryUiEvent.NavigateToLifestyleTracking, viewModel.uiEvent.first())

        viewModel.onViewDetails("Lifestyle")
        assertEquals(DataSummaryUiEvent.NavigateToLifestyleDetails, viewModel.uiEvent.first())

        viewModel.onEditSection("Dietary preferences")
        assertEquals(DataSummaryUiEvent.NavigateToDietaryPreferences, viewModel.uiEvent.first())

        viewModel.onViewDetails("Dietary preferences")
        assertEquals(DataSummaryUiEvent.NavigateToDietaryDetails, viewModel.uiEvent.first())
    }

    @Test
    fun navigationButtons_emitBackAndAnalyticsEvents() = runBlocking {
        viewModel.onBackClicked()
        assertEquals(DataSummaryUiEvent.NavigateBack, viewModel.uiEvent.first())

        // Consumed once; re-subscribing must not replay stale NavigateBack when re-entering Insights
        val replayed = kotlinx.coroutines.withTimeoutOrNull(100) { viewModel.uiEvent.first() }
        org.junit.Assert.assertNull("Stale NavigateBack must not replay on tab re-entry", replayed)

        viewModel.onAnalyzePatternsClicked()
        assertEquals(DataSummaryUiEvent.NavigateToPreprocessing, viewModel.uiEvent.first())

        viewModel.onSymptomNutritionClicked()
        assertEquals(DataSummaryUiEvent.NavigateToSymptomNutrition, viewModel.uiEvent.first())
    }

    @Test
    fun initialUiState_containsAllFourConfiguredSections() {
        val state = viewModel.uiState.value
        assertNotNull(state.cycleState)
        assertEquals("Period & Cycle History", state.cycleState.title)

        assertNotNull(state.symptomState)
        assertEquals("Symptoms I Experienced", state.symptomState.title)

        assertNotNull(state.lifestyleState)
        assertEquals("My Lifestyle Records", state.lifestyleState.title)

        assertNotNull(state.dietaryState)
        assertEquals("My Food & Nutrition Records", state.dietaryState.title)
    }
}
