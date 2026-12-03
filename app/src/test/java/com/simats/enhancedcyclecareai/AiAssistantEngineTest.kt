package com.simats.enhancedcyclecareai

import com.simats.enhancedcyclecareai.domain.guidance.AiAssistantEngine
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AiAssistantEngineTest {

    @Test
    fun testGreetingProvidesSupportiveMenu() {
        val reply = AiAssistantEngine.generateReply("Hi there!")
        assertTrue(reply.contains("CycleCare AI Assistant"))
        assertTrue(reply.contains("Meal Preparation & Recipes"))
        assertTrue(reply.contains("Menstrual Health & Nutrition"))
    }

    @Test
    fun testBesanChillaRecipeProvidesIngredientsTimeAndNumberedInstructions() {
        val reply = AiAssistantEngine.generateReply("How can I prepare besan chilla?")

        // Food Title & Description
        assertTrue(reply.contains("Besan Chilla"))

        // Cooking times
        assertTrue(reply.contains("Cooking Time") || reply.contains("Total time"))
        assertTrue(reply.contains("minutes"))

        // Ingredients with quantities
        assertTrue(reply.contains("Ingredients"))
        assertTrue(reply.contains("besan") || reply.contains("gram flour"))

        // Step-by-step numbered preparation instructions
        assertTrue(reply.contains("Step-by-Step"))
        assertTrue(reply.contains("1."))
        assertTrue(reply.contains("2."))

        // Nutritional highlights & dietary tags
        assertTrue(reply.contains("kcal"))
        assertTrue(reply.contains("protein"))
        assertTrue(reply.contains("Vegetarian"))
        assertTrue(reply.contains("Peanut-free"))
    }

    @Test
    fun testVegetablePohaRecipeReturnsStructuredSteps() {
        val reply = AiAssistantEngine.generateReply("How to prepare vegetable poha?")

        assertTrue(reply.contains("Vegetable Poha"))
        assertTrue(reply.contains("poha") || reply.contains("flattened rice"))
        assertTrue(reply.contains("Cooking Time"))
        assertTrue(reply.contains("Ingredients"))
        assertTrue(reply.contains("Step-by-Step"))
    }

    @Test
    fun testContextualFollowUpAddingOnionToBesanChilla() {
        val history = listOf(
            "user" to "How can I prepare besan chilla?",
            "ai" to "🍲 Besan Chilla with Mint Chutney..."
        )

        val reply = AiAssistantEngine.generateReply(
            query = "Can I add onion?",
            activeMealTitle = "Besan Chilla with Mint Chutney",
            conversationHistory = history
        )

        // Must answer specifically about adding onion to Besan Chilla
        assertTrue(reply.contains("Besan Chilla", ignoreCase = true))
        assertTrue(reply.contains("onion", ignoreCase = true))
        assertTrue(reply.contains("batter") || reply.contains("tawa"))
    }

    @Test
    fun testContextualFollowUpCookingTime() {
        val history = listOf(
            "user" to "How do I make poha?",
            "ai" to "🍲 Vegetable Poha with Peas & Herbs..."
        )

        val reply = AiAssistantEngine.generateReply(
            query = "How much time will it take?",
            activeMealTitle = "Vegetable Poha with Peas & Herbs",
            conversationHistory = history
        )

        assertTrue(reply.contains("Vegetable Poha", ignoreCase = true))
        assertTrue(reply.contains("minutes", ignoreCase = true))
    }

    @Test
    fun testPeriodBloatingProvidesSupportiveNutritionAndMedicalBoundaries() {
        val reply = AiAssistantEngine.generateReply("What can I eat when I feel bloated during my period?")

        // Causes explained
        assertTrue(reply.contains("estrogen") || reply.contains("progesterone") || reply.contains("retention"))

        // Practical supportive nutrition
        assertTrue(reply.contains("Potassium") || reply.contains("Bananas") || reply.contains("coconut water"))
        assertTrue(reply.contains("ginger") || reply.contains("warm water") || reply.contains("herbal"))
        assertTrue(reply.contains("salt") || reply.contains("sodium"))

        // Medical boundary disclaimer
        assertTrue(reply.contains("healthcare professional") || reply.contains("gynecologist") || reply.contains("consult"))
    }

    @Test
    fun testIrregularPeriodsExplainsHormonalRegulationAndEncouragesConsultation() {
        val reply = AiAssistantEngine.generateReply("Why are my periods irregular?")

        // Explains hormonal factors & causes
        assertTrue(reply.contains("hormon") || reply.contains("cycle"))
        assertTrue(reply.contains("Stress") || reply.contains("sleep") || reply.contains("cortisol"))

        // Lifestyle support
        assertTrue(reply.contains("lifestyle") || reply.contains("balanced"))

        // Medical consultation recommendation
        assertTrue(reply.contains("21") || reply.contains("35"))
        assertTrue(reply.contains("gynecologist") || reply.contains("doctor") || reply.contains("consult"))
    }

    @Test
    fun testPeriodCrampsProvidesAntiInflammatoryGuidance() {
        val reply = AiAssistantEngine.generateReply("What helps with period cramps?")

        assertTrue(reply.contains("cramp") || reply.contains("dysmenorrhea"))
        assertTrue(reply.contains("ginger") || reply.contains("turmeric") || reply.contains("magnesium"))
    }

    @Test
    fun testAppNavigationGuidance() {
        val replyLogPast = AiAssistantEngine.generateReply("How do I log past meals?")
        assertTrue(replyLogPast.contains("Log Past Meals") || replyLogPast.contains("Meal & Nutrition Log"))

        val replyLogToday = AiAssistantEngine.generateReply("How do I log today's meal?")
        assertTrue(replyLogToday.contains("Log Today's Meal") || replyLogToday.contains("Followed"))
    }
}
