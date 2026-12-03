package com.simats.enhancedcyclecareai

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.simats.enhancedcyclecareai.data.repository.NutritionRepository
import com.simats.enhancedcyclecareai.data.session.SessionManager
import com.simats.enhancedcyclecareai.ui.screens.nutrition.MealAndNutritionLogViewModel
import com.simats.enhancedcyclecareai.ui.screens.nutrition.MealEntryMode
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MealAndNutritionLogInstrumentedTest {

    private lateinit var repository: NutritionRepository
    private lateinit var session: SessionManager

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        repository = NutritionRepository()
        session = SessionManager.getInstance(context)
    }

    @Test
    fun testGetMealLogsForUser17_returnsExistingSavedMeals() = runBlocking {
        val result = repository.getMealLogs(17)
        assertTrue("Expected API call to succeed", result.isSuccess)
        val logs = result.getOrNull()
        assertNotNull("Expected meal logs list not to be null", logs)
        assertTrue("Expected user 17 to have saved meal records in database", logs!!.isNotEmpty())

        val fullDays = logs.groupBy { it.loggedDate }.entries.filter { it.value.size >= 4 }
        assertTrue("Expected at least one day with 4 meals logged", fullDays.isNotEmpty())

        val sampleDay = fullDays.first()
        val categories = sampleDay.value.map { it.mealCategory.lowercase() }
        assertTrue(categories.any { it.contains("breakfast") })
        assertTrue(categories.any { it.contains("lunch") })
        assertTrue(categories.any { it.contains("snack") })
        assertTrue(categories.any { it.contains("dinner") })
    }

    @Test
    fun testViewModelLoadsMealHistoriesAndGroupsByDate() = runBlocking {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext
        session.saveUserSession(
            id = 17,
            fullName = "SCAD User",
            email = "user@test.com"
        )

        val viewModel = MealAndNutritionLogViewModel(repository)
        instrumentation.runOnMainSync {
            viewModel.loadUserMealLogs(context)
        }

        // Wait for network response and state update
        var attempts = 0
        while (attempts < 20 && viewModel.uiState.value.mealHistories.isEmpty()) {
            kotlinx.coroutines.delay(200)
            attempts++
        }

        val state = viewModel.uiState.value
        val histories = state.mealHistories
        assertTrue("Expected non-empty meal histories", histories.isNotEmpty())

        val fullDayHistory = histories.firstOrNull { it.totalMeals >= 4 }
        assertNotNull("Expected a day with full meal history", fullDayHistory)
        assertTrue("Expected at least 4 meals on this day", fullDayHistory!!.totalMeals >= 4)
        assertTrue("Expected breakfast meal present", fullDayHistory.breakfastMeals.isNotEmpty())
        assertTrue("Expected lunch meal present", fullDayHistory.lunchMeals.isNotEmpty())
        assertTrue("Expected snacks meal present", fullDayHistory.snacksMeals.isNotEmpty())
        assertTrue("Expected dinner meal present", fullDayHistory.dinnerMeals.isNotEmpty())
    }

    @Test
    fun testUpdateMealDoesNotCreateDuplicates() = runBlocking {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext
        session.saveUserSession(
            id = 17,
            fullName = "SCAD User",
            email = "user@test.com"
        )

        val viewModel = MealAndNutritionLogViewModel(repository)
        instrumentation.runOnMainSync {
            viewModel.loadUserMealLogs(context)
        }

        var attempts = 0
        while (attempts < 20 && viewModel.uiState.value.mealHistories.isEmpty()) {
            kotlinx.coroutines.delay(200)
            attempts++
        }

        val initialHistories = viewModel.uiState.value.mealHistories
        val targetDay = initialHistories.first()
        val initialTotal = targetDay.totalMeals
        val mealToUpdate = targetDay.allMeals.first()

        instrumentation.runOnMainSync {
            viewModel.onUpdateMeal(
                context = context,
                mealId = mealToUpdate.id,
                newTitle = "Rava Upma with Chutney",
                newCategory = mealToUpdate.category,
                newStatus = "Followed",
                newNotes = "Extra ghee",
                newDate = targetDay.dateString
            )
        }

        val updatedHistories = viewModel.uiState.value.mealHistories
        val updatedDay = updatedHistories.first { it.dateString == targetDay.dateString }

        // Total count must remain unchanged (NO DUPLICATES CREATED!)
        assertEquals(initialTotal, updatedDay.totalMeals)

        val updatedMeal = updatedDay.allMeals.first { it.id == mealToUpdate.id }
        assertEquals("Rava Upma with Chutney", updatedMeal.title)
        assertEquals("Extra ghee", updatedMeal.subtitle)
    }

    @Test
    fun testHistoricalMealEntrySavesHistoricalDateAndFlagsRecord() = runBlocking {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext
        session.saveUserSession(
            id = 17,
            fullName = "SCAD User",
            email = "user@test.com"
        )

        val viewModel = MealAndNutritionLogViewModel(repository)
        instrumentation.runOnMainSync {
            viewModel.loadUserMealLogs(context)
        }

        var attempts = 0
        while (attempts < 20 && viewModel.uiState.value.mealHistories.isEmpty()) {
            kotlinx.coroutines.delay(200)
            attempts++
        }

        // Open Add Meal Dialog in Historical Mode
        instrumentation.runOnMainSync {
            viewModel.onOpenAddMealDialog(
                category = "Lunch",
                mode = MealEntryMode.HISTORICAL,
                date = "2026-07-15"
            )
        }

        assertEquals(MealEntryMode.HISTORICAL, viewModel.uiState.value.entryMode)
        assertTrue(viewModel.uiState.value.isAddMealDialogVisible)

        // Save a historical meal without adherence status requirement
        instrumentation.runOnMainSync {
            viewModel.onSaveMeal(
                context = context,
                mealTitle = "Curd Rice with Pomegranate",
                mealCategory = "Lunch",
                status = "Historical",
                notes = "Light summer meal",
                date = "2026-07-15",
                isHistorical = true
            )
        }

        var saveAttempts = 0
        while (saveAttempts < 20 && viewModel.uiState.value.mealHistories.none { it.dateString == "2026-07-15" }) {
            kotlinx.coroutines.delay(100)
            saveAttempts++
        }

        val histories = viewModel.uiState.value.mealHistories
        val july15 = histories.firstOrNull { it.dateString == "2026-07-15" }
        assertNotNull("Expected July 15 history entry to be created", july15)
        assertTrue(july15!!.hasHistoricalEntries)

        val curdRice = july15.lunchMeals.firstOrNull { it.title == "Curd Rice with Pomegranate" }
        assertNotNull("Expected curd rice meal to be recorded", curdRice)
        assertTrue(curdRice!!.isHistorical)
        assertEquals("Historical", curdRice.statusTag)
        assertEquals("2026-07-15", curdRice.date)
    }
}
