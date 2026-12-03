package com.simats.enhancedcyclecareai

import com.simats.enhancedcyclecareai.domain.guidance.RecommendationEngine
import com.simats.enhancedcyclecareai.domain.nutrition.CuisineMealCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests verifying Indian Cuisine Personalisation, Dietary Filtering,
 * Realistic Quantities, Preparation Instructions, and Alternative Cuisines.
 */
class CuisinePersonalisationTest {

    @Test
    fun indianVegetarian_returnsAuthenticIndianMeals() {
        val meals = CuisineMealCatalog.getRecommendedMeals(
            cuisine = "Indian",
            isVegetarian = true,
            allergies = listOf("Peanuts"),
            restrictions = listOf("No eggs"),
            disliked = listOf("Mushrooms")
        )

        assertEquals(4, meals.size)
        val titles = meals.map { it.title }

        // Must contain authentic Indian dishes
        assertTrue("Expected Indian breakfast", titles.any { it.contains("Idli", ignoreCase = true) || it.contains("Pongal", ignoreCase = true) })
        assertTrue("Expected Indian lunch", titles.any { it.contains("Dal", ignoreCase = true) || it.contains("Poriyal", ignoreCase = true) })
        assertTrue("Expected Indian snack", titles.any { it.contains("Sundal", ignoreCase = true) || it.contains("Chana", ignoreCase = true) })
        assertTrue("Expected Indian dinner", titles.any { it.contains("Khichdi", ignoreCase = true) || it.contains("Phulka", ignoreCase = true) })

        // Must NOT contain generic Western dishes
        for (meal in meals) {
            val lower = meal.title.lowercase()
            assertFalse("Should not suggest overnight oats for Indian style", lower.contains("overnight oats"))
            assertFalse("Should not suggest soy yogurt for Indian style", lower.contains("soy yogurt"))
            assertFalse("Should not suggest sunflower seed butter for Indian style", lower.contains("sunflower seed butter"))
        }
    }

    @Test
    fun indianVegetarian_everydayMealIdeas_haveRequiredExplanations() {
        val ideas = CuisineMealCatalog.getEverydayMealIdeas(
            cuisine = "Indian",
            isVegetarian = true,
            allergies = listOf("Peanuts")
        )

        assertTrue(ideas.isNotEmpty())
        for (idea in ideas) {
            // Must have: (1) Why suitable, (2) What makes it balanced, (3) How it fits dietary preferences, (4) How to include in everyday routine
            assertTrue("Why suitable must be present", idea.whySuitable.isNotBlank())
            assertTrue("Balanced explanation must be present", idea.whatMakesItBalanced.isNotBlank())
            assertTrue("Dietary fit must be present", idea.howItFitsDiet.isNotBlank())
            assertTrue("Everyday routine must be present", idea.everydayInclusion.isNotBlank())
        }
    }

    @Test
    fun mealDetails_providesRealisticQuantitiesAndInstructions() {
        val detail = CuisineMealCatalog.getMealDetails("Idli with Sambar & Vegetable Side")

        assertNotNull(detail)
        assertEquals("Idli with Sambar & Vegetable Side", detail.title)
        assertEquals("340", detail.kcal)
        assertEquals("12 g", detail.protein)
        assertEquals("8 g", detail.fiber)

        // Realistic quantities in ingredients
        assertTrue("Ingredients must contain idlis with quantity", detail.ingredients.any { it.contains("3", ignoreCase = true) && it.contains("idli", ignoreCase = true) })
        assertTrue("Ingredients must contain 1 cup sambar", detail.ingredients.any { it.contains("1 cup", ignoreCase = true) && it.contains("sambar", ignoreCase = true) })
        assertTrue("Ingredients must contain chutney with quantity", detail.ingredients.any { it.contains("2 tbsp", ignoreCase = true) && it.contains("chutney", ignoreCase = true) })

        // Clear step-by-step instructions
        assertTrue("Instructions must have multiple steps", detail.instructions.size >= 3)
        assertEquals(1, detail.instructions[0].stepNumber)
        assertTrue(detail.instructions[0].description.isNotBlank())

        // Sensible substitutions
        assertTrue("Substitutions text must be present", detail.substitutionsText.isNotBlank())
        assertTrue("Should suggest millet/oats idli substitution", detail.substitutionsText.contains("millet", ignoreCase = true) || detail.substitutionsText.contains("oats", ignoreCase = true))
    }

    @Test
    fun peanutAllergy_strictlyFiltersOutPeanuts() {
        val meals = CuisineMealCatalog.getRecommendedMeals(
            cuisine = "Indian",
            isVegetarian = true,
            allergies = listOf("Peanuts"),
            restrictions = listOf("No eggs"),
            disliked = emptyList()
        )

        for (meal in meals) {
            val text = (meal.title + " " + meal.description + " " + meal.ingredients.joinToString(" ")).lowercase()
            assertFalse("Peanut ingredient found in meal: ${meal.title}", text.contains("peanut") || text.contains("groundnut"))
        }
    }

    @Test
    fun eggRestriction_strictlyFiltersOutEggs() {
        val meals = CuisineMealCatalog.getRecommendedMeals(
            cuisine = "Indian",
            isVegetarian = true,
            allergies = emptyList(),
            restrictions = listOf("No eggs"),
            disliked = emptyList()
        )

        for (meal in meals) {
            val text = (meal.title + " " + meal.description + " " + meal.ingredients.joinToString(" ")).lowercase()
            assertFalse("Egg found in egg-free meal: ${meal.title}", text.contains("egg") || text.contains("scrambled egg"))
        }
    }

    @Test
    fun nonVegetarianPreference_providesCulturallyAppropriateIndianNonVegMeals() {
        val meals = CuisineMealCatalog.getRecommendedMeals(
            cuisine = "Indian",
            isVegetarian = false,
            allergies = listOf("Peanuts"),
            restrictions = emptyList(),
            disliked = emptyList()
        )

        val titles = meals.map { it.title }
        val hasNonVeg = titles.any {
            it.contains("Chicken", ignoreCase = true) ||
                    it.contains("Fish", ignoreCase = true) ||
                    it.contains("Egg", ignoreCase = true)
        }
        assertTrue("Expected at least one authentic Indian non-veg meal (chicken/fish/egg)", hasNonVeg)
    }

    @Test
    fun continentalCuisine_providesTailoredContinentalMeals() {
        val meals = CuisineMealCatalog.getRecommendedMeals(
            cuisine = "Continental",
            isVegetarian = true,
            allergies = listOf("Peanuts"),
            restrictions = listOf("No eggs"),
            disliked = emptyList()
        )

        val titles = meals.map { it.title }
        assertTrue("Expected Mediterranean/Continental dishes", titles.any { it.contains("Quinoa", ignoreCase = true) || it.contains("Oatmeal", ignoreCase = true) })
    }

    @Test
    fun foodAlternatives_providesAuthenticIndianSwaps() {
        val alts = CuisineMealCatalog.getFoodAlternatives(
            cuisine = "Indian",
            category = null,
            allergies = listOf("Peanuts")
        )

        assertTrue(alts.isNotEmpty())
        val titles = alts.map { it.title }

        assertTrue("Expected Indian curd/buttermilk swap", titles.any { it.contains("Buttermilk", ignoreCase = true) || it.contains("Curd", ignoreCase = true) })
        assertTrue("Expected Indian grain swap", titles.any { it.contains("Millet", ignoreCase = true) || it.contains("Matta", ignoreCase = true) })
        assertTrue("Expected Indian legume swap", titles.any { it.contains("Moong", ignoreCase = true) })
        assertTrue("Expected Indian vegetable swap", titles.any { it.contains("Banana", ignoreCase = true) || it.contains("Gourd", ignoreCase = true) })

        // Assert no Western fallback swaps
        assertFalse("Should not suggest fortified soy yogurt for Indian cuisine", titles.any { it.contains("soy yogurt", ignoreCase = true) })
    }

    @Test
    fun recommendationEngine_adaptsForIndianCuisine() {
        val guidance = RecommendationEngine.generate(
            userId = 1,
            userName = "Priya",
            cycles = emptyList(),
            symptoms = emptyList(),
            preferredCuisine = "Indian · Home-style",
            dietaryPreference = "Vegetarian"
        )

        val nutritionRec = guidance.recommendations.firstOrNull { it.category == "Nutrition" }
        assertNotNull("Nutrition recommendation must exist", nutritionRec)
        assertTrue("Title should mention Indian nutrition", nutritionRec!!.title.contains("Indian", ignoreCase = true))
        assertTrue("Description should mention Indian staples", nutritionRec.description.contains("dal", ignoreCase = true) || nutritionRec.description.contains("idli", ignoreCase = true))
    }

    @Test
    fun poha_besanChilla_lentilSpinach_existAndProvideFullRecipe() {
        val poha = CuisineMealCatalog.getMealDetails("Poha")
        assertNotNull("Poha must exist in catalog", poha)
        assertTrue("Poha must have ingredients", poha.ingredients.isNotEmpty())
        assertTrue("Poha must have instructions", poha.instructions.isNotEmpty())
        assertEquals(com.simats.enhancedcyclecareai.R.drawable.ic_food_poha, CuisineMealCatalog.getFoodImageRes("Poha"))

        val chilla = CuisineMealCatalog.getMealDetails("Besan Chilla")
        assertNotNull("Besan Chilla must exist in catalog", chilla)
        assertTrue("Besan Chilla must have ingredients", chilla.ingredients.isNotEmpty())
        assertTrue("Besan Chilla must have instructions", chilla.instructions.isNotEmpty())
        assertEquals(com.simats.enhancedcyclecareai.R.drawable.ic_food_besan_chilla, CuisineMealCatalog.getFoodImageRes("Besan Chilla"))

        val lentilSpinach = CuisineMealCatalog.getMealDetails("Lentil & spinach bowl")
        assertNotNull("Lentil & spinach bowl must exist in catalog", lentilSpinach)
        assertTrue("Lentil & spinach bowl must have ingredients", lentilSpinach.ingredients.isNotEmpty())
        assertTrue("Lentil & spinach bowl must have instructions", lentilSpinach.instructions.isNotEmpty())
        assertEquals(com.simats.enhancedcyclecareai.R.drawable.ic_food_lentil_spinach, CuisineMealCatalog.getFoodImageRes("Lentil & spinach bowl"))
    }

    @Test
    fun structuredIngredients_provideIconsAndQuantities() {
        val detail = CuisineMealCatalog.getMealDetails("Lentil & spinach bowl")
        val structured = CuisineMealCatalog.getStructuredIngredients(detail.ingredients)

        assertTrue(structured.isNotEmpty())
        assertTrue("Expected spinach icon", structured.any { it.name.contains("spinach", ignoreCase = true) && it.iconRes == com.simats.enhancedcyclecareai.R.drawable.ic_ing_spinach })
        assertTrue("Expected lentil icon", structured.any { it.name.contains("moong", ignoreCase = true) || it.name.contains("dal", ignoreCase = true) })
    }
}
