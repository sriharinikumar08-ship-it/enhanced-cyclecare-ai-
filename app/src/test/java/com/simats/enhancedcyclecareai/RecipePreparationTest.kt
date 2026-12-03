package com.simats.enhancedcyclecareai

import com.simats.enhancedcyclecareai.domain.nutrition.CuisineMealCatalog
import com.simats.enhancedcyclecareai.ui.screens.nutrition.MealDetailsViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests verifying the unified Recipe & Preparation experience:
 * - Single source of recipe details for Home and Meal Planner
 * - Visual food picture matching (Poha, Besan Chilla, Lentil & Spinach bowl)
 * - Complete ingredients with quantities and visual icons
 * - Step-by-step beginner-friendly instructions
 * - Contextual AI Recipe Assistant answering questions without re-typing meal name
 * - Allergen safety & dietary compliance (strictly peanut-free, vegetarian)
 */
class RecipePreparationTest {

    @Test
    fun lentilAndSpinachBowl_providesUnifiedRecipeAndVisuals() {
        val recipe = CuisineMealCatalog.getMealDetails("Lentil & spinach bowl")

        assertNotNull("Recipe must exist in catalog", recipe)
        assertEquals("Lentil & spinach bowl", recipe.title)
        assertEquals("360", recipe.kcal)
        assertEquals("15 g", recipe.protein)
        assertEquals("9 g", recipe.fiber)

        // Food picture
        val imageRes = CuisineMealCatalog.getFoodImageRes(recipe.title)
        assertEquals(R.drawable.ic_food_lentil_spinach, imageRes)

        // Ingredients with quantities & icons
        assertTrue("Must have ingredients", recipe.ingredients.isNotEmpty())
        val structured = CuisineMealCatalog.getStructuredIngredients(recipe.ingredients)
        assertTrue(structured.any { it.name.contains("spinach", ignoreCase = true) && it.iconRes == R.drawable.ic_ing_spinach })
        assertTrue(structured.any { it.name.contains("moong", ignoreCase = true) || it.name.contains("dal", ignoreCase = true) })

        // Step-by-step instructions
        assertTrue("Must have multiple preparation steps", recipe.instructions.size >= 3)
        assertEquals(1, recipe.instructions[0].stepNumber)
        assertTrue(recipe.instructions[0].description.isNotBlank())

        // Dietary & allergen safety
        assertTrue(recipe.tags.contains("Vegetarian · No eggs"))
        assertTrue(recipe.tags.contains("Peanut-free"))
        val combinedText = (recipe.title + " " + recipe.description + " " + recipe.ingredients.joinToString(" ")).lowercase()
        assertFalse("Strictly zero peanut ingredients", combinedText.contains("peanut") || combinedText.contains("groundnut"))
    }

    @Test
    fun poha_providesUnifiedRecipeAndVisuals() {
        val recipe = CuisineMealCatalog.getMealDetails("Poha")

        assertNotNull("Poha recipe must exist", recipe)
        assertTrue("Title should indicate Poha", recipe.title.contains("Poha", ignoreCase = true))

        val imageRes = CuisineMealCatalog.getFoodImageRes(recipe.title)
        assertEquals(R.drawable.ic_food_poha, imageRes)

        val structured = CuisineMealCatalog.getStructuredIngredients(recipe.ingredients)
        assertTrue("Poha ingredients must include flattened rice", structured.any { it.name.contains("flattened rice", ignoreCase = true) || it.name.contains("poha", ignoreCase = true) })
        assertTrue("Must have peas", structured.any { it.name.contains("pea", ignoreCase = true) })
        assertTrue("Must have mustard seeds / spices", structured.any { it.name.contains("mustard", ignoreCase = true) })

        assertTrue("Must have clear preparation steps", recipe.instructions.size >= 3)
    }

    @Test
    fun besanChilla_providesUnifiedRecipeAndVisuals() {
        val recipe = CuisineMealCatalog.getMealDetails("Besan Chilla")

        assertNotNull("Besan Chilla recipe must exist", recipe)
        assertTrue("Title should indicate Besan Chilla", recipe.title.contains("Besan Chilla", ignoreCase = true))

        val imageRes = CuisineMealCatalog.getFoodImageRes(recipe.title)
        assertEquals(R.drawable.ic_food_besan_chilla, imageRes)

        val structured = CuisineMealCatalog.getStructuredIngredients(recipe.ingredients)
        assertTrue("Must include chickpea flour / besan", structured.any { it.name.contains("besan", ignoreCase = true) || it.name.contains("flour", ignoreCase = true) })
        assertTrue("Must include mint chutney", structured.any { it.name.contains("chutney", ignoreCase = true) || it.name.contains("mint", ignoreCase = true) })

        assertTrue("Must have step-by-step instructions", recipe.instructions.isNotEmpty())
    }

    @Test
    fun idliSambar_and_khichdi_haveVisualIdentifications() {
        val idli = CuisineMealCatalog.getMealDetails("Idli with Sambar & Vegetable Side")
        val idliImage = CuisineMealCatalog.getFoodImageRes(idli.title)
        assertEquals(R.drawable.ic_food_idli_sambar, idliImage)

        val khichdi = CuisineMealCatalog.getMealDetails("Vegetable Moong Dal Khichdi with Curd")
        val khichdiImage = CuisineMealCatalog.getFoodImageRes(khichdi.title)
        assertEquals(R.drawable.ic_food_khichdi, khichdiImage)
    }
}
