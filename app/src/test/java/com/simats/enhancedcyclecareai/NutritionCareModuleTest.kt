package com.simats.enhancedcyclecareai

import com.simats.enhancedcyclecareai.domain.nutrition.CuisineMealCatalog
import com.simats.enhancedcyclecareai.ui.screens.nutrition.PersonalizedNutritionUiState
import com.simats.enhancedcyclecareai.ui.screens.nutrition.PersonalizedNutritionViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NutritionCareModuleTest {

    @Test
    fun testNutritionHomeUiStateStructure() {
        val state = PersonalizedNutritionUiState()

        // 1. Heading and Subtitle check
        assertEquals("Nutrition Care", state.title)
        assertTrue(state.introText.contains("Eat well, care for yourself"))
        assertTrue(state.introText.contains("simple meal ideas, recipes and food tracking"))

        // 2. Section A: Daily Nutrition Tip
        assertEquals("DAILY NUTRITION TIP", state.dailyTipBadge)
        assertEquals("Add variety to your plate", state.dailyTipTitle)
        assertTrue(state.dailyTipBody.contains("grains, vegetables and protein-rich foods"))
        assertTrue(state.dailyTipExplanation.contains("natural fiber"))
        assertEquals("Lentil & spinach bowl", state.dailyTipExampleMeal)
        assertTrue(state.dailyTipFoodImageRes > 0)
        assertFalse(state.dailyTipBody.contains("cure", ignoreCase = true))

        // 3. Section B: Your Meal Plan items (Breakfast, Lunch, Snacks, Dinner)
        val vm = PersonalizedNutritionViewModel()
        val vmState = vm.uiState.value
        assertEquals(4, vmState.mealPlanItems.size)
        val categories = vmState.mealPlanItems.map { it.category.uppercase() }
        assertTrue(categories.any { it.contains("BREAKFAST") })
        assertTrue(categories.any { it.contains("LUNCH") })
        assertTrue(categories.any { it.contains("SNACK") })
        assertTrue(categories.any { it.contains("DINNER") })

        // Check food images exist for all 4
        for (item in vmState.mealPlanItems) {
            assertTrue("Food image resource should be valid", item.foodImageRes > 0)
            assertTrue("Item should have title", item.title.isNotBlank())
            assertTrue("Item should have description", item.description.isNotBlank())
        }

        // 4. Section C: Why These Meals? (4 understandable non-medical reasons)
        assertEquals(4, vmState.whyItems.size)
        val whyTitles = vmState.whyItems.map { it.title }
        assertTrue(whyTitles.any { it.contains("food preferences", ignoreCase = true) })
        assertTrue(whyTitles.any { it.contains("routine", ignoreCase = true) })
        assertTrue(whyTitles.any { it.contains("nutritional variety", ignoreCase = true) })
        assertTrue(whyTitles.any { it.contains("recorded", ignoreCase = true) })

        // 5. Section D: Meal Journal
        assertEquals("Log Today's Meals", state.todayLogTitle)
        assertTrue(state.todayLogDesc.contains("Record what you actually ate today"))
        assertEquals("Log Past Meals", state.pastLogTitle)
        assertTrue(state.pastLogDesc.contains("Record meals you remember eating on previous dates"))

        // 6. Non-medical disclaimer
        assertTrue(state.warningText.contains("Foods do not treat or cure"))
    }

    @Test
    fun testFoodImageMapping() {
        val pohaImg = CuisineMealCatalog.getFoodImageRes("Poha with Vegetables")
        val chillaImg = CuisineMealCatalog.getFoodImageRes("Besan Chilla with Mint Chutney")
        val lentilImg = CuisineMealCatalog.getFoodImageRes("Lentil & spinach bowl")
        val idliImg = CuisineMealCatalog.getFoodImageRes("Idli with Sambar")
        val curdRiceImg = CuisineMealCatalog.getFoodImageRes("Curd rice with pomegranate")

        assertTrue(pohaImg > 0)
        assertTrue(chillaImg > 0)
        assertTrue(lentilImg > 0)
        assertTrue(idliImg > 0)
        assertTrue(curdRiceImg > 0)
    }

    @Test
    fun testCategoryMealAlternatives_providesRecognizableMeals() {
        // 1. Breakfast alternatives
        val breakfastAlts = CuisineMealCatalog.getCategoryMealAlternatives(
            category = "Breakfast",
            cuisine = "Indian",
            isVegetarian = true,
            currentMealTitle = "Idli with Sambar"
        )
        assertTrue("Should have breakfast alternatives", breakfastAlts.isNotEmpty())
        assertFalse("Current meal should be excluded", breakfastAlts.any { it.title.equals("Idli with Sambar", ignoreCase = true) })
        assertTrue("Should include recognizable breakfast like Poha, Chilla, or Upma",
            breakfastAlts.any { it.title.contains("Poha", ignoreCase = true) || it.title.contains("Chilla", ignoreCase = true) || it.title.contains("Upma", ignoreCase = true) }
        )
        // Ensure no raw ingredients are presented as meals
        val rawForbidden = listOf("soy yogurt", "sunflower seed butter", "raw chickpeas", "plain yogurt")
        for (alt in breakfastAlts) {
            for (raw in rawForbidden) {
                assertFalse("Alternative '${alt.title}' should not be raw ingredient '$raw'", alt.title.contains(raw, ignoreCase = true))
            }
        }

        // 2. Lunch alternatives
        val lunchAlts = CuisineMealCatalog.getCategoryMealAlternatives(
            category = "Lunch",
            cuisine = "Indian",
            isVegetarian = true,
            currentMealTitle = "Steamed Rice with Dal Tadka & Beans Poriyal"
        )
        assertTrue("Should have lunch alternatives", lunchAlts.isNotEmpty())
        assertFalse("Current meal excluded", lunchAlts.any { it.title.equals("Steamed Rice with Dal Tadka & Beans Poriyal", ignoreCase = true) })
        assertTrue("Should include recognizable lunch like Sambar Rice or Paneer Bhurji",
            lunchAlts.any { it.title.contains("Sambar", ignoreCase = true) || it.title.contains("Paneer", ignoreCase = true) || it.title.contains("Chana", ignoreCase = true) }
        )

        // 3. Snacks alternatives
        val snackAlts = CuisineMealCatalog.getCategoryMealAlternatives(
            category = "Snacks",
            cuisine = "Indian",
            isVegetarian = true,
            currentMealTitle = "Spiced Chickpea & Moong Sundal"
        )
        assertTrue("Should have snack alternatives", snackAlts.isNotEmpty())
        assertTrue("Should include recognizable snack like Roasted Chana Chaat or Fresh Fruit",
            snackAlts.any { it.title.contains("Chana", ignoreCase = true) || it.title.contains("Fruit", ignoreCase = true) || it.title.contains("Buttermilk", ignoreCase = true) }
        )

        // 4. Dinner alternatives
        val dinnerAlts = CuisineMealCatalog.getCategoryMealAlternatives(
            category = "Dinner",
            cuisine = "Indian",
            isVegetarian = true,
            currentMealTitle = "Vegetable Moong Dal Khichdi with Curd"
        )
        assertTrue("Should have dinner alternatives", dinnerAlts.isNotEmpty())
        assertTrue("Should include recognizable dinner like Phulka with Dal Palak or Paneer Sabzi",
            dinnerAlts.any { it.title.contains("Phulka", ignoreCase = true) || it.title.contains("Paneer", ignoreCase = true) || it.title.contains("Khichdi", ignoreCase = true) }
        )
    }

    @Test
    fun testVegetarianFilter() {
        val vegLunch = CuisineMealCatalog.getCategoryMealAlternatives(
            category = "Lunch",
            cuisine = "Indian",
            isVegetarian = true,
            currentMealTitle = ""
        )
        assertFalse("Veg list should not contain Chicken", vegLunch.any { it.title.contains("Chicken", ignoreCase = true) })
        assertFalse("Veg list should not contain Fish", vegLunch.any { it.title.contains("Fish", ignoreCase = true) })

        val nonVegLunch = CuisineMealCatalog.getCategoryMealAlternatives(
            category = "Lunch",
            cuisine = "Indian",
            isVegetarian = false,
            currentMealTitle = ""
        )
        assertTrue("Non-veg list can contain Chicken or Fish", nonVegLunch.any { it.title.contains("Chicken", ignoreCase = true) || it.title.contains("Fish", ignoreCase = true) })
    }

    @Test
    fun testAllMealsHaveCompleteRecipeDetails() {
        for (meal in CuisineMealCatalog.fullMealsList) {
            assertTrue("Meal '${meal.title}' should have ingredients", meal.ingredients.isNotEmpty())
            assertTrue("Meal '${meal.title}' should have instructions", meal.instructions.isNotEmpty())
            assertTrue("Meal '${meal.title}' should have ingredientsSummary", meal.ingredientsSummary.isNotBlank())
            assertTrue("Meal '${meal.title}' should have description", meal.description.isNotBlank())
            assertTrue("Meal '${meal.title}' should have nutritionHighlight", meal.nutritionHighlight.isNotBlank())
            assertTrue("Meal '${meal.title}' should have kcal", meal.kcal.isNotBlank())
            assertTrue("Meal '${meal.title}' should have protein", meal.protein.isNotBlank())
            assertTrue("Meal '${meal.title}' should have fiber", meal.fiber.isNotBlank())
        }
    }
}
