package com.simats.enhancedcyclecareai

import com.simats.enhancedcyclecareai.ui.screens.nutrition.DayItem
import com.simats.enhancedcyclecareai.ui.screens.nutrition.MealAndNutritionLogViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class MealAndNutritionLogUnitTest {

    private lateinit var viewModel: MealAndNutritionLogViewModel

    @Before
    fun setup() {
        viewModel = MealAndNutritionLogViewModel()
    }

    @Test
    fun testCalendarGeneratesSevenDays() {
        val state = viewModel.uiState.value
        assertEquals(7, state.days.size)
        assertTrue(state.dateRangeHeader.isNotBlank())
        assertTrue(state.selectedDateString.isNotBlank())

        val selectedDay = state.days.firstOrNull { it.isSelected }
        assertNotNull(selectedDay)
        assertEquals(state.selectedDateString, selectedDay?.dateString)
    }

    @Test
    fun testDaySelectionUpdatesState() {
        val state = viewModel.uiState.value
        val targetDay = state.days.last()

        viewModel.onDaySelected(targetDay.dateString)

        val updatedState = viewModel.uiState.value
        assertEquals(targetDay.dateString, updatedState.selectedDateString)
        assertTrue(updatedState.days.last().isSelected)
        assertFalse(updatedState.days.first().isSelected)
    }

    @Test
    fun testCategoryFiltering() {
        // Default category is "All"
        assertEquals("All", viewModel.uiState.value.selectedCategory)
        // With "All", should display 4 meal categories: Breakfast, Lunch, Snacks, Dinner
        assertEquals(4, viewModel.uiState.value.categorySections.size)

        // Select Breakfast
        viewModel.onCategorySelected("Breakfast")
        val updated = viewModel.uiState.value
        assertEquals("Breakfast", updated.selectedCategory)
        assertEquals(1, updated.categorySections.size)
        assertEquals("Breakfast", updated.categorySections.first().categoryName)

        // Select Snacks
        viewModel.onCategorySelected("Snacks")
        val snackState = viewModel.uiState.value
        assertEquals(1, snackState.categorySections.size)
        assertEquals("Snacks", snackState.categorySections.first().categoryName)
    }

    @Test
    fun testWeekNavigation() {
        val initialHeader = viewModel.uiState.value.dateRangeHeader

        viewModel.previousWeek()
        val prevHeader = viewModel.uiState.value.dateRangeHeader
        assertTrue(prevHeader != initialHeader)

        viewModel.nextWeek()
        val nextHeader = viewModel.uiState.value.dateRangeHeader
        assertEquals(initialHeader, nextHeader)
    }

    @Test
    fun testOpenAndCloseAddMealDialog() {
        assertFalse(viewModel.uiState.value.isAddMealDialogVisible)

        viewModel.onOpenAddMealDialog("Lunch")
        assertTrue(viewModel.uiState.value.isAddMealDialogVisible)
        assertEquals("Lunch", viewModel.uiState.value.prefilledCategory)

        viewModel.onCloseAddMealDialog()
        assertFalse(viewModel.uiState.value.isAddMealDialogVisible)
    }

    @Test
    fun testOpenAndCloseEditMealDialog() {
        assertFalse(viewModel.uiState.value.isEditMealDialogVisible)
        val testMeal = com.simats.enhancedcyclecareai.ui.screens.nutrition.LoggedMealItem(
            id = 101,
            category = "Breakfast",
            categoryTime = "Breakfast · 2026-08-21",
            title = "Oatmeal",
            statusTag = "Followed",
            date = "2026-08-21"
        )

        viewModel.onOpenEditMealDialog(testMeal)
        assertTrue(viewModel.uiState.value.isEditMealDialogVisible)
        assertEquals(testMeal, viewModel.uiState.value.editingMeal)

        viewModel.onCloseEditMealDialog()
        assertFalse(viewModel.uiState.value.isEditMealDialogVisible)
        assertEquals(null, viewModel.uiState.value.editingMeal)
    }

    @Test
    fun testSelectDateFromHistory_updatesSelectedDate() {
        val targetDate = "2026-08-21"
        viewModel.onSelectDateFromHistory(targetDate)
        assertEquals(targetDate, viewModel.uiState.value.selectedDateString)
    }

    @Test
    fun testTodayMealSlots_initializedWithAiRecommendations() {
        viewModel.refreshTodayMealSlots(null)
        val slots = viewModel.uiState.value.todayMealSlots
        assertEquals(4, slots.size)

        val categories = slots.map { it.category }
        assertTrue(categories.contains("Breakfast"))
        assertTrue(categories.contains("Lunch"))
        assertTrue(categories.contains("Snacks"))
        assertTrue(categories.contains("Dinner"))

        for (slot in slots) {
            assertTrue("Slot ${slot.category} must have recognizable recommendation", slot.recommendedMealTitle.isNotBlank())
            assertFalse("Slot must not have generic placeholder", slot.recommendedMealTitle.contains("Recommended Meal", ignoreCase = true))
            assertTrue("Slot must have food image", slot.foodImageRes > 0)
        }
    }

    @Test
    fun testSaveDailyMealSlot_Followed_recordsRecommendedFoodAutomatically() {
        viewModel.refreshTodayMealSlots(null)
        val breakfastSlot = viewModel.uiState.value.todayMealSlots.first { it.category == "Breakfast" }
        val recommendedFood = breakfastSlot.recommendedMealTitle

        viewModel.onSaveDailyMealSlot(
            context = null,
            category = "Breakfast",
            status = "Followed",
            actualFoodInput = ""
        )

        val updatedSlot = viewModel.uiState.value.todayMealSlots.first { it.category == "Breakfast" }
        assertEquals("Followed", updatedSlot.currentStatus)
        assertEquals(recommendedFood, updatedSlot.actualFoodEaten)
        assertTrue(updatedSlot.isSaved)

        val historyBreakfast = viewModel.uiState.value.mealHistories
            .flatMap { it.allMeals }
            .firstOrNull { it.category == "Breakfast" && it.statusTag == "Followed" }
        assertNotNull(historyBreakfast)
        assertEquals(recommendedFood, historyBreakfast?.title)
        assertEquals(recommendedFood, historyBreakfast?.aiRecommendedMeal)
    }

    @Test
    fun testSaveDailyMealSlot_NotFollowed_storesActualFoodAndDistinguishesRecommendation() {
        viewModel.refreshTodayMealSlots(null)
        val lunchSlot = viewModel.uiState.value.todayMealSlots.first { it.category == "Lunch" }
        val originalRec = lunchSlot.recommendedMealTitle

        viewModel.onSaveDailyMealSlot(
            context = null,
            category = "Lunch",
            status = "Not Followed",
            actualFoodInput = "2 Idlis with Sambar"
        )

        val updatedSlot = viewModel.uiState.value.todayMealSlots.first { it.category == "Lunch" }
        assertEquals("Not Followed", updatedSlot.currentStatus)
        assertEquals("2 Idlis with Sambar", updatedSlot.actualFoodEaten)

        val historyLunch = viewModel.uiState.value.mealHistories
            .flatMap { it.allMeals }
            .firstOrNull { it.category == "Lunch" && it.statusTag == "Not Followed" }
        assertNotNull(historyLunch)
        assertEquals("2 Idlis with Sambar", historyLunch?.title)
        assertEquals(originalRec, historyLunch?.aiRecommendedMeal)
    }

    @Test
    fun testSaveDailyMealSlot_Skipped_recordsNoFoodConsumed() {
        viewModel.refreshTodayMealSlots(null)
        viewModel.onSaveDailyMealSlot(
            context = null,
            category = "Snacks",
            status = "Skipped",
            actualFoodInput = ""
        )

        val updatedSlot = viewModel.uiState.value.todayMealSlots.first { it.category == "Snacks" }
        assertEquals("Skipped", updatedSlot.currentStatus)
        assertEquals("", updatedSlot.actualFoodEaten)

        val historySnack = viewModel.uiState.value.mealHistories
            .flatMap { it.allMeals }
            .firstOrNull { it.category == "Snacks" && it.statusTag == "Skipped" }
        assertNotNull(historySnack)
        assertEquals("Skipped", historySnack?.title)
        assertEquals("None (Skipped)", historySnack?.actualFoodEaten)
    }

    @Test
    fun testSaveDailyMealSlot_Replaced_storesReplacementFoodSeparately() {
        viewModel.refreshTodayMealSlots(null)
        val dinnerSlot = viewModel.uiState.value.todayMealSlots.first { it.category == "Dinner" }
        val originalRec = dinnerSlot.recommendedMealTitle

        viewModel.onSaveDailyMealSlot(
            context = null,
            category = "Dinner",
            status = "Replaced",
            actualFoodInput = "Vegetable Dosa"
        )

        val updatedSlot = viewModel.uiState.value.todayMealSlots.first { it.category == "Dinner" }
        assertEquals("Replaced", updatedSlot.currentStatus)
        assertEquals("Vegetable Dosa", updatedSlot.actualFoodEaten)

        val historyDinner = viewModel.uiState.value.mealHistories
            .flatMap { it.allMeals }
            .firstOrNull { it.category == "Dinner" && it.statusTag == "Replaced" }
        assertNotNull(historyDinner)
        assertEquals("Vegetable Dosa", historyDinner?.title)
        assertEquals(originalRec, historyDinner?.aiRecommendedMeal)
    }

    @Test
    fun testUpdateMealSlot_doesNotCreateDuplicateRecord() {
        viewModel.refreshTodayMealSlots(null)

        // 1. First record Breakfast as Followed
        viewModel.onSaveDailyMealSlot(
            context = null,
            category = "Breakfast",
            status = "Followed",
            actualFoodInput = ""
        )
        val countAfterFirst = viewModel.uiState.value.mealHistories
            .flatMap { it.allMeals }
            .count { it.category == "Breakfast" }
        assertEquals(1, countAfterFirst)

        // 2. Now user changes Breakfast to Not Followed with "2 Parathas"
        viewModel.onSaveDailyMealSlot(
            context = null,
            category = "Breakfast",
            status = "Not Followed",
            actualFoodInput = "2 Parathas with Curd"
        )

        val countAfterUpdate = viewModel.uiState.value.mealHistories
            .flatMap { it.allMeals }
            .count { it.category == "Breakfast" }
        assertEquals("Should NOT create duplicate breakfast entry for same day", 1, countAfterUpdate)

        val updatedItem = viewModel.uiState.value.mealHistories
            .flatMap { it.allMeals }
            .first { it.category == "Breakfast" }
        assertEquals("Not Followed", updatedItem.statusTag)
        assertEquals("2 Parathas with Curd", updatedItem.title)
    }

    @Test
    fun testSaveIndependentManualEntry_recordsFoodWithoutAiRecommendationOrAdherenceStatus() {
        viewModel.onSaveMeal(
            context = null,
            mealTitle = "Lemon Rice",
            mealCategory = "Lunch",
            status = "Historical",
            notes = "Homemade, eaten at home",
            date = "2026-11-20",
            isHistorical = true,
            portion = "1 bowl"
        )

        val historyItem = viewModel.uiState.value.mealHistories
            .flatMap { it.allMeals }
            .firstOrNull { it.title == "Lemon Rice" }

        assertNotNull("Manual entry must appear in meal history", historyItem)
        assertEquals("Lunch", historyItem?.category)
        assertEquals("Lemon Rice", historyItem?.actualFoodEaten)
        assertEquals("Manual Entry must have tag 'Manual Entry'", "Manual Entry", historyItem?.statusTag)
        assertTrue("Must be flagged as historical", historyItem?.isHistorical == true)
        assertTrue("Must be flagged as manual entry", historyItem?.isManualEntry == true)
        assertEquals("No fake AI recommendation may be assigned", null, historyItem?.aiRecommendedMeal)
        assertEquals("1 bowl", historyItem?.portion)
        assertEquals("Homemade, eaten at home", historyItem?.subtitle)
    }

    @Test
    fun testEditIndependentManualEntry_updatesFieldsWithoutCreatingDuplicate() {
        // 1. Save original manual entry
        viewModel.onSaveMeal(
            context = null,
            mealTitle = "Idli with Sambar",
            mealCategory = "Breakfast",
            status = "Historical",
            notes = "Homemade",
            date = "2026-11-18",
            isHistorical = true,
            portion = "2 pieces"
        )

        val originalItem = viewModel.uiState.value.mealHistories
            .flatMap { it.allMeals }
            .first { it.title == "Idli with Sambar" }

        // 2. Edit the manual entry: update food to "Vegetable Dosa", category to "Dinner", date, portion, and notes
        viewModel.onUpdateMeal(
            context = null,
            mealId = originalItem.id,
            newTitle = "Vegetable Dosa",
            newCategory = "Dinner",
            newStatus = "Manual Entry",
            newNotes = "Crispy dosa with chutney",
            newDate = "2026-11-19",
            isHistorical = true,
            newPortion = "1 large dosa"
        )

        val allHistoryMeals = viewModel.uiState.value.mealHistories.flatMap { it.allMeals }
        val matchingMeals = allHistoryMeals.filter { it.id == originalItem.id }
        assertEquals("Editing manual meal must not create duplicate", 1, matchingMeals.size)

        val updatedMeal = matchingMeals.first()
        assertEquals("Vegetable Dosa", updatedMeal.title)
        assertEquals("Dinner", updatedMeal.category)
        assertEquals("2026-11-19", updatedMeal.date)
        assertEquals("1 large dosa", updatedMeal.portion)
        assertEquals("Crispy dosa with chutney", updatedMeal.subtitle)
        assertEquals("Manual Entry", updatedMeal.statusTag)
        assertEquals(null, updatedMeal.aiRecommendedMeal)
    }

    @Test
    fun testDeleteIndependentManualEntry_removesOnlySelectedRecord() {
        // Save manual meal 1
        viewModel.onSaveMeal(
            context = null,
            mealTitle = "Curd Rice",
            mealCategory = "Lunch",
            status = "Historical",
            notes = "With pomegranate",
            date = "2026-11-15",
            isHistorical = true,
            portion = "1 plate"
        )

        // Save manual meal 2
        viewModel.onSaveMeal(
            context = null,
            mealTitle = "Chapati with Vegetable Curry",
            mealCategory = "Dinner",
            status = "Historical",
            notes = "",
            date = "2026-11-15",
            isHistorical = true,
            portion = "2 chapatis"
        )

        val curdRice = viewModel.uiState.value.mealHistories
            .flatMap { it.allMeals }
            .first { it.title == "Curd Rice" }

        // Delete meal 1
        viewModel.onDeleteMeal(context = null, mealId = curdRice.id)

        val remainingTitles = viewModel.uiState.value.mealHistories
            .flatMap { it.allMeals }
            .map { it.title }

        assertFalse("Curd Rice should be deleted", remainingTitles.contains("Curd Rice"))
        assertTrue("Chapati with Vegetable Curry must remain intact", remainingTitles.contains("Chapati with Vegetable Curry"))
    }

    @Test
    fun testHistoryDisplay_distinguishesManualEntryFromAiAssociatedEntry() {
        // 1. AI-associated entry for today (Followed)
        viewModel.refreshTodayMealSlots(null)
        val recBreakfast = viewModel.uiState.value.todayMealSlots.first { it.category == "Breakfast" }.recommendedMealTitle
        viewModel.onSaveDailyMealSlot(
            context = null,
            category = "Breakfast",
            status = "Followed",
            actualFoodInput = ""
        )

        // 2. Independent manual entry
        viewModel.onSaveMeal(
            context = null,
            mealTitle = "Lemon Rice",
            mealCategory = "Lunch",
            status = "Historical",
            notes = "Homemade",
            date = "2026-11-10",
            isHistorical = true,
            portion = "1 bowl"
        )

        val allHistoryMeals = viewModel.uiState.value.mealHistories.flatMap { it.allMeals }

        val aiMeal = allHistoryMeals.firstOrNull { it.category == "Breakfast" }
        assertNotNull("AI-associated meal should exist", aiMeal)
        assertEquals("Followed", aiMeal?.statusTag)
        assertEquals(recBreakfast, aiMeal?.aiRecommendedMeal)
        assertFalse(aiMeal?.isManualEntry == true)

        val manualMeal = allHistoryMeals.firstOrNull { it.title == "Lemon Rice" }
        assertNotNull("Manual entry should exist", manualMeal)
        assertEquals("Manual Entry", manualMeal?.statusTag)
        assertEquals(null, manualMeal?.aiRecommendedMeal)
        assertTrue(manualMeal?.isManualEntry == true)
    }
}
