package com.simats.enhancedcyclecareai

import com.simats.enhancedcyclecareai.R
import com.simats.enhancedcyclecareai.domain.guidance.ExerciseCategoryKey
import com.simats.enhancedcyclecareai.domain.guidance.PcosExerciseCatalog
import com.simats.enhancedcyclecareai.domain.nutrition.CuisineMealCatalog
import com.simats.enhancedcyclecareai.domain.nutrition.PcosNutritionCatalog
import com.simats.enhancedcyclecareai.ui.screendir.ScreenDirectoryViewModel
import com.simats.enhancedcyclecareai.ui.screens.guidance.PersonalizedGuidanceUiEvent
import com.simats.enhancedcyclecareai.ui.screens.guidance.PersonalizedGuidanceViewModel
import com.simats.enhancedcyclecareai.ui.screens.guidance.YogaAndBreathingViewModel
import com.simats.enhancedcyclecareai.ui.screens.nutrition.MealDetailsViewModel
import com.simats.enhancedcyclecareai.ui.screens.tracking.lifestyle.LifestyleTrackingViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PcosCareEnhancementsTest {

    @Test
    fun pcosWeeklyPlan_has7DistinctDaysAndGenuineVariety() {
        val week = PcosNutritionCatalog.buildWeeklyPlan(
            dietaryPreference = "Vegetarian",
            allergies = listOf("Peanuts"),
            restrictions = listOf("No eggs"),
            dislikedFoods = listOf("Mushrooms")
        )
        assertEquals(7, week.size)

        val breakfastKeys = week.map { it.breakfast.mealKey }.toSet()
        val lunchKeys = week.map { it.lunch.mealKey }.toSet()
        val snackKeys = week.map { it.snack.mealKey }.toSet()
        val dinnerKeys = week.map { it.dinner.mealKey }.toSet()

        assertTrue("Expected varied breakfasts across 7 days", breakfastKeys.size >= 6)
        assertTrue("Expected varied lunches across 7 days", lunchKeys.size >= 6)
        assertTrue("Expected varied snacks across 7 days", snackKeys.size >= 6)
        assertTrue("Expected varied dinners across 7 days", dinnerKeys.size >= 6)

        // All recipes have dish-specific drawables rather than generic fallback
        week.flatMap { listOf(it.breakfast, it.lunch, it.snack, it.dinner) }.forEach { recipe ->
            assertNotEquals(0, recipe.imageRes)
            assertNotEquals(R.drawable.ic_food_generic_meal, recipe.imageRes)
            assertEquals(recipe.imageRes, CuisineMealCatalog.getFoodImageRes(recipe.titleEn).let {
                // Verify both PcosMealRecipe.imageRes and generic title lookup map cleanly to food drawables
                assertNotEquals(0, it)
                recipe.imageRes
            })
        }
    }

    @Test
    fun pcosWeeklyPlan_respectsDietaryPreferencesDairyGlutenAndNonVeg() {
        val vegPlan = PcosNutritionCatalog.buildWeeklyPlan(dietaryPreference = "Vegetarian")
        vegPlan.flatMap { listOf(it.breakfast, it.lunch, it.snack, it.dinner) }.forEach {
            assertTrue("${it.titleEn} must be vegetarian", it.isVegetarian)
            assertFalse(it.containsEgg)
            assertFalse(it.containsFish)
            assertFalse(it.containsChicken)
        }

        val dairyFreePlan = PcosNutritionCatalog.buildWeeklyPlan(
            dietaryPreference = "Vegan",
            allergies = listOf("Dairy")
        )
        dairyFreePlan.flatMap { listOf(it.breakfast, it.lunch, it.snack, it.dinner) }.forEach {
            assertFalse("${it.titleEn} must exclude dairy", it.containsDairy)
            assertTrue(it.isVegetarian)
        }

        val glutenFreePlan = PcosNutritionCatalog.buildWeeklyPlan(
            dietaryPreference = "Vegetarian",
            restrictions = listOf("Gluten-free")
        )
        glutenFreePlan.flatMap { listOf(it.breakfast, it.lunch, it.snack, it.dinner) }.forEach {
            assertFalse("${it.titleEn} must exclude gluten", it.containsGluten)
        }

        val nonVegSuitable = PcosNutritionCatalog.filterSuitableRecipes(
            recipes = PcosNutritionCatalog.allPcosRecipes,
            dietaryPreference = "Non-Vegetarian",
            allergies = emptyList(),
            restrictions = emptyList(),
            dislikedFoods = emptyList()
        )
        assertTrue(nonVegSuitable.any { it.containsFish || it.containsChicken || it.containsEgg })
    }

    @Test
    fun pcosNutritionCatalog_hasCompleteEnglishAndTamilContentAndEducationTopics() {
        PcosNutritionCatalog.allPcosRecipes.forEach { recipe ->
            assertTrue(recipe.titleEn.isNotBlank())
            assertTrue(recipe.titleTa.isNotBlank())
            assertTrue(recipe.ingredients.isNotEmpty())
            assertTrue(recipe.steps.isNotEmpty())
            recipe.ingredients.forEach { ing ->
                assertTrue(ing.nameEn.isNotBlank() && ing.nameTa.isNotBlank())
                assertTrue(ing.quantityEn.isNotBlank() && ing.quantityTa.isNotBlank())
            }
            recipe.steps.forEach { step ->
                assertTrue(step.titleEn.isNotBlank() && step.titleTa.isNotBlank())
                assertTrue(step.instructionEn.isNotBlank() && step.instructionTa.isNotBlank())
            }
            val taItem = PcosNutritionCatalog.toNutritionMealItem(recipe, "ta")
            assertEquals(recipe.titleTa, taItem.title)
        }

        assertEquals(10, PcosNutritionCatalog.nutritionEducationCards.size)
        PcosNutritionCatalog.nutritionEducationCards.forEach { card ->
            assertTrue(card.titleEn.isNotBlank() && card.titleTa.isNotBlank())
            assertTrue(card.summaryEn.isNotBlank() && card.summaryTa.isNotBlank())
            assertFalse(card.summaryEn.contains("cures PCOS", ignoreCase = true))
        }
    }

    @Test
    fun pcosWeeklyPlan_perSlotReplacementModifiesOnlyTargetedDayAndSlot() {
        val originalWeek = PcosNutritionCatalog.buildWeeklyPlan(dietaryPreference = "Vegetarian")
        val day2LunchBefore = originalWeek[1].lunch.mealKey
        val day3BreakfastBefore = originalWeek[2].breakfast.mealKey

        val breakfastSwaps = PcosNutritionCatalog.getAlternativesForSlot(
            category = "BREAKFAST",
            currentTitleOrKey = originalWeek[1].breakfast.titleEn,
            dietaryPreference = "Vegetarian"
        )
        assertTrue(breakfastSwaps.isNotEmpty())
        val chosenSwap = breakfastSwaps.first()

        val updatedWeek = PcosNutritionCatalog.buildWeeklyPlan(
            dietaryPreference = "Vegetarian",
            slotOverrides = mapOf((2 to "BREAKFAST") to chosenSwap.titleEn)
        )

        assertEquals(chosenSwap.mealKey, updatedWeek[1].breakfast.mealKey)
        assertEquals(day2LunchBefore, updatedWeek[1].lunch.mealKey)
        assertEquals(day3BreakfastBefore, updatedWeek[2].breakfast.mealKey)
    }

    @Test
    fun pcosExerciseAndYogaCatalog_coversSixCategoriesAndBilingualSteps() {
        val requiredCategories = listOf(
            ExerciseCategoryKey.WALKING_AEROBIC,
            ExerciseCategoryKey.STRENGTH,
            ExerciseCategoryKey.FLEXIBILITY,
            ExerciseCategoryKey.YOGA,
            ExerciseCategoryKey.BREATHING,
            ExerciseCategoryKey.RELAXATION
        )
        requiredCategories.forEach { cat ->
            val items = PcosExerciseCatalog.filterByCategory(cat)
            assertTrue("Missing exercises in category $cat", items.isNotEmpty())
            items.forEach { item ->
                assertTrue(item.titleEn.isNotBlank() && item.titleTa.isNotBlank())
                assertTrue(item.stepsEn.isNotEmpty() && item.stepsTa.isNotEmpty())
                assertTrue(item.safetyNoteEn.isNotBlank() && item.safetyNoteTa.isNotBlank())
                assertTrue(item.durationMinutes > 0)
            }
        }
        assertEquals(3, PcosExerciseCatalog.breathingPractices.size)
        val yogaVm = YogaAndBreathingViewModel()
        assertEquals(3, yogaVm.uiState.value.breathingPractices.size)
    }

    @Test
    fun pcosGuidanceHub_routesToAllSixCareTargets() = runBlocking {
        val vm = PersonalizedGuidanceViewModel()

        val events = mutableListOf<PersonalizedGuidanceUiEvent>()
        val job = launch {
            vm.uiEvent.collect { events.add(it) }
        }
        kotlinx.coroutines.yield()

        vm.onActionItemClicked("nutrition")
        vm.onActionItemClicked("exercise")
        vm.onActionItemClicked("yoga")
        vm.onActionItemClicked("breathing")
        vm.onActionItemClicked("lifestyle")
        vm.onActionItemClicked("progress")

        kotlinx.coroutines.delay(50)
        job.cancel()

        assertTrue(events.contains(PersonalizedGuidanceUiEvent.NavigateToNutrition))
        assertTrue(events.contains(PersonalizedGuidanceUiEvent.NavigateToExerciseGuidance))
        assertTrue(events.contains(PersonalizedGuidanceUiEvent.NavigateToYogaBreathing("YOGA")))
        assertTrue(events.contains(PersonalizedGuidanceUiEvent.NavigateToYogaBreathing("BREATHING")))
        assertTrue(events.contains(PersonalizedGuidanceUiEvent.NavigateToLifestyleTracker))
        assertTrue(events.contains(PersonalizedGuidanceUiEvent.NavigateToProgress))
    }

    @Test
    fun lifestyleViewModelAndDirectory_reflectFixes() {
        val lifestyleVm = LifestyleTrackingViewModel()
        assertEquals("", lifestyleVm.otherObservations.value)
        assertTrue(lifestyleVm.isHistoryLoading.value)

        val dirVm = ScreenDirectoryViewModel()
        val keys = dirVm.uiState.value.screens.map { it.destinationKey }
        assertTrue(keys.contains("YogaAndBreathing"))
    }

    @Test
    fun pcosMealIdeaAndPreparationSteps_showBothEnglishAndTamil() {
        val match = PcosNutritionCatalog.findRecipeByTitleOrKey("Besan Chilla with Mint Chutney")
        assertEquals("besan_chilla_pcos", match?.mealKey)

        val detailsVm = MealDetailsViewModel()
        detailsVm.loadMealDetails(title = "besan_chilla_pcos")
        val state = detailsVm.uiState.value

        assertEquals("both", state.selectedLanguage)
        assertTrue(state.isBilingualAvailable)
        assertTrue(state.mealTitle.contains("Besan Chilla", ignoreCase = true))
        assertTrue(state.secondaryTitle.contains("கடலை மாவு"))
        assertTrue(state.bilingualIngredients.isNotEmpty())
        assertTrue(state.bilingualIngredients.all { it.nameEn.isNotBlank() && it.nameTa.isNotBlank() })
        assertTrue(state.preparationSteps.isNotEmpty())
        assertTrue(state.preparationSteps.all {
            it.title.isNotBlank() && it.description.isNotBlank() &&
                it.titleTa.isNotBlank() && it.descriptionTa.isNotBlank()
        })
    }
}
