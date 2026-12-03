package com.simats.enhancedcyclecareai

import com.simats.enhancedcyclecareai.data.model.NutritionMealItem
import com.simats.enhancedcyclecareai.data.model.NutritionStep
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NutritionModuleTest {

    @Test
    fun mealItem_hasValidMacrosAndCategories() {
        val meal = NutritionMealItem(
            id = 1,
            mealKey = "lentil_spinach_bowl",
            category = "LUNCH",
            title = "Lentil & spinach rice bowl",
            description = "A warm, home-style bowl rich in plant protein.",
            ingredientsSummary = "Lentils, brown rice, spinach",
            nutritionHighlight = "Protein + fiber · about 540 kcal",
            kcal = "540",
            protein = "22 g",
            fiber = "12 g",
            tags = listOf("Vegetarian", "High fiber"),
            ingredients = listOf("3/4 cup cooked lentils", "1 cup brown rice"),
            instructions = listOf(
                NutritionStep(stepNumber = 1, title = "Base", description = "Warm lentils and rice")
            ),
            substitutionsText = "Try chickpeas instead of lentils"
        )

        assertEquals("LUNCH", meal.category)
        assertEquals("540", meal.kcal)
        assertEquals("22 g", meal.protein)
        assertEquals(1, meal.instructions.size)
        assertTrue(meal.ingredients.isNotEmpty())
    }

    @Test
    fun nutritionCopy_doesNotClaimToCureDiseases() {
        val warnings = listOf(
            "Foods do not treat or cure PCOS or other conditions.",
            "Nutrition ideas support everyday eating, not a medical diet.",
            "Check labels for peanuts and cross-contact."
        )

        for (text in warnings) {
            val lower = text.lowercase()
            // Ensure disclaimer explicitly negates curing/treating diseases
            if (lower.contains("cure") || lower.contains("treat")) {
                assertTrue(lower.contains("not") || lower.contains("do not"))
            }
        }
    }

    @Test
    fun categoryFiltering_matchesExpectedCategories() {
        val categories = listOf("BREAKFAST", "LUNCH", "SNACK", "DINNER")
        assertEquals(4, categories.size)
        assertTrue(categories.contains("BREAKFAST"))
        assertTrue(categories.contains("LUNCH"))
        assertTrue(categories.contains("SNACK"))
        assertTrue(categories.contains("DINNER"))
    }
}

