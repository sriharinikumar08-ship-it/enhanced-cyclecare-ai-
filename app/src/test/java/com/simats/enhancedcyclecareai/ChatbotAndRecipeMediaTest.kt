package com.simats.enhancedcyclecareai

import com.simats.enhancedcyclecareai.domain.guidance.AiAssistantEngine
import com.simats.enhancedcyclecareai.domain.guidance.AttachmentKind
import com.simats.enhancedcyclecareai.domain.guidance.ChatAttachmentContext
import com.simats.enhancedcyclecareai.domain.guidance.ChatAttachmentProcessor
import com.simats.enhancedcyclecareai.domain.media.MediaCatalog
import com.simats.enhancedcyclecareai.domain.nutrition.PcosNutritionCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ChatbotAndRecipeMediaTest {

    @Test
    fun masalaQuestionInBesanChillaGivesDirectSpiceAnswerNotGenericMenu() {
        val reply = AiAssistantEngine.generateReply("Can I add masalas to vegetables in besan chilla?")
        assertTrue(reply.contains("Yes", ignoreCase = true))
        assertTrue(reply.contains("Turmeric", ignoreCase = true) || reply.contains("Cumin", ignoreCase = true))
        assertTrue(reply.contains("Ajwain", ignoreCase = true))
        assertTrue(reply.contains("batter", ignoreCase = true))
        assertFalse("Must not return canned prompt menu", reply.contains("How can I assist you right now?"))
    }

    @Test
    fun besanChillaWithMintChutneyGivesCompleteGuide() {
        val reply = AiAssistantEngine.generateReply("How do I prepare besan chilla with mint chutney?")
        assertTrue(reply.contains("Besan", ignoreCase = true))
        assertTrue(reply.contains("Onion", ignoreCase = true))
        assertTrue(reply.contains("Tomato", ignoreCase = true))
        assertTrue(reply.contains("Carrot", ignoreCase = true))
        assertTrue(reply.contains("Mint Chutney", ignoreCase = true))
        assertTrue(reply.contains("Lemon", ignoreCase = true))
        assertTrue(reply.contains("1.") && reply.contains("4."))
        assertFalse(reply.contains("cure PCOS", ignoreCase = true))
    }

    @Test
    fun corianderReplacementAndCookingTimeGiveDirectAnswers() {
        val herbReply = AiAssistantEngine.generateReply("Can I replace coriander with mint?")
        assertTrue(herbReply.contains("Yes", ignoreCase = true))
        assertTrue(herbReply.contains("mint", ignoreCase = true))
        assertTrue(herbReply.contains("1:1", ignoreCase = true))

        val timeReply = AiAssistantEngine.generateReply("How much time should I cook the chilla?")
        assertTrue(timeReply.contains("medium-low", ignoreCase = true))
        assertTrue(timeReply.contains("min", ignoreCase = true))
        assertTrue(timeReply.contains("flip", ignoreCase = true))
    }

    @Test
    fun recipeContextSupportsAllUserRecipeQuestions() {
        val recipeName = "Vegetable Besan Chilla with Fresh Mint Chutney"

        val questions = listOf(
            "Can I add more spices?" to "turmeric",
            "Can I skip the green chilli?" to "skip",
            "Can I replace carrots?" to "bottle gourd",
            "Can I add more vegetables?" to "finely",
            "How do I make the chutney?" to "mint",
            "Can I prepare the batter earlier?" to "fridge",
            "How do I make this recipe quicker?" to "grate"
        )

        questions.forEach { (q, expectedKeyword) ->
            val reply = AiAssistantEngine.generateReply(query = q, activeMealTitle = recipeName)
            assertTrue(
                "Expected keyword '$expectedKeyword' for '$q' got: $reply",
                reply.contains(expectedKeyword, ignoreCase = true)
            )
            assertFalse("Must not return canned fallback for '$q'", reply.contains("You can ask me:"))
        }
    }

    @Test
    fun pcosBesanChillaContainsAllRequiredIngredientsAndStepPhotos() {
        val chilla = PcosNutritionCatalog.findRecipeByTitleOrKey("Vegetable Besan Chilla with Fresh Mint Chutney")
        assertTrue(chilla != null)
        val joinedIngs = chilla!!.ingredients.joinToString(" ") { it.nameEn.lowercase() }
        listOf("besan", "onion", "tomato", "carrot", "coriander", "green chilli", "turmeric", "salt", "oil", "mint").forEach { req ->
            assertTrue("Missing ingredient '$req' in chilla", joinedIngs.contains(req))
        }
        assertTrue("Expected 6 beginner steps", chilla.steps.size >= 6)

        assertEquals(
            R.drawable.photo_step_batter,
            MediaCatalog.forCookingStep("Whisk Batter", "Whisk chickpea flour", chilla.titleEn)
        )
        assertEquals(
            R.drawable.photo_step_veggies,
            MediaCatalog.forCookingStep("Mix Veggies", "Fold chopped onion and carrot", chilla.titleEn)
        )
        assertEquals(
            R.drawable.photo_step_chutney,
            MediaCatalog.forCookingStep("Prepare Mint Chutney", "Blend mint leaves", chilla.titleEn)
        )
        assertEquals(
            R.drawable.photo_step_tawa,
            MediaCatalog.forCookingStep("Preheat Pan & Spread", "Roast on tawa", chilla.titleEn)
        )
    }

    @Test
    fun attachmentClassificationAndHonestHandlingEnforced() {
        assertEquals(AttachmentKind.PHOTO, ChatAttachmentProcessor.classifyAttachment("image/jpeg", "meal.jpg"))
        assertEquals(AttachmentKind.PDF, ChatAttachmentProcessor.classifyAttachment("application/pdf", "recipe.pdf"))
        assertEquals(AttachmentKind.TEXT_DOCUMENT, ChatAttachmentProcessor.classifyAttachment("text/plain", "notes.txt"))
        assertEquals(AttachmentKind.VIDEO, ChatAttachmentProcessor.classifyAttachment("video/mp4", "cook.mp4"))
        assertEquals(AttachmentKind.UNSUPPORTED, ChatAttachmentProcessor.classifyAttachment("application/zip", "archive.zip"))

        val txtReply = AiAssistantEngine.generateReply(
            query = "Can you make this recipe simpler?",
            attachmentContext = ChatAttachmentContext(
                displayName = "chilla_notes.txt",
                mimeType = "text/plain",
                sizeBytes = 512L,
                kind = AttachmentKind.TEXT_DOCUMENT,
                extractedText = "Besan 1 cup, chopped spinach, turmeric, cumin, cook on tawa."
            )
        )
        assertTrue(txtReply.contains("chilla_notes.txt"))
        assertTrue(txtReply.contains("besan", ignoreCase = true))

        val photoReply = AiAssistantEngine.generateReply(
            query = "Is this meal suitable for my PCOS plan?",
            attachmentContext = ChatAttachmentContext(
                displayName = "lunch.jpg",
                mimeType = "image/jpeg",
                sizeBytes = 120_000L,
                kind = AttachmentKind.PHOTO
            )
        )
        assertTrue("Must transparently disclose local image limit", photoReply.contains("without a cloud image-vision API"))
        assertFalse("Must never pretend to cure PCOS or read pixels", photoReply.contains("I see chicken in your photo"))

        val pdfReply = AiAssistantEngine.generateReply(
            query = "Can you simplify this PDF?",
            attachmentContext = ChatAttachmentContext(
                displayName = "plan.pdf",
                mimeType = "application/pdf",
                sizeBytes = 200_000L,
                kind = AttachmentKind.PDF,
                pageCount = 2
            )
        )
        assertTrue(pdfReply.contains("2 pages"))
        assertTrue(pdfReply.contains("without a cloud PDF OCR/vision service"))
    }
}
