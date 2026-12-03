package com.simats.enhancedcyclecareai.domain.guidance

import com.simats.enhancedcyclecareai.data.model.NutritionMealItem
import com.simats.enhancedcyclecareai.domain.nutrition.CuisineMealCatalog
import com.simats.enhancedcyclecareai.domain.nutrition.PcosMealRecipe
import com.simats.enhancedcyclecareai.domain.nutrition.PcosNutritionCatalog
import java.util.Locale

enum class AttachmentKind {
    PHOTO,
    PDF,
    TEXT_DOCUMENT,
    VIDEO,
    UNSUPPORTED
}

data class ChatAttachmentContext(
    val displayName: String,
    val mimeType: String,
    val sizeBytes: Long,
    val kind: AttachmentKind,
    val extractedText: String? = null,
    val pageCount: Int? = null,
    val mediaDurationMs: Long? = null
)

/**
 * Context-aware nutrition, cooking, and cycle-supportive assistant engine.
 *
 * Designed to answer the user's exact practical question first—covering Indian recipes,
 * spices/masalas, ingredient swaps, vegetable prep, heat/time cues, menstrual-cycle
 * symptom support, and verified attachment content—without returning canned prompt menus.
 */
object AiAssistantEngine {

    private data class UnifiedDish(
        val key: String,
        val title: String,
        val description: String,
        val kcal: String,
        val protein: String,
        val fiber: String,
        val prepMinutes: Int,
        val cookMinutes: Int,
        val ingredients: List<String>,
        val steps: List<Pair<String, String>>,
        val tags: List<String>,
        val substitutionsText: String,
        val pcosNote: String = ""
    )

    fun generateReply(
        query: String,
        activeMealTitle: String? = null,
        conversationHistory: List<Pair<String, String>> = emptyList(),
        attachmentContext: ChatAttachmentContext? = null
    ): String {
        val trimmed = query.trim()

        if (attachmentContext != null) {
            return handleAttachmentQuery(trimmed, activeMealTitle, conversationHistory, attachmentContext)
        }

        if (trimmed.isEmpty()) {
            return "Ask me a direct cooking, recipe, ingredient substitution, or cycle-nutrition question and I will answer right away."
        }

        val q = trimmed.lowercase(Locale.ENGLISH)

        // 1. Standalone greetings
        if (isGreeting(q)) {
            return handleGreeting(activeMealTitle)
        }

        // 2. Resolve active dish context from query -> recent chat -> currently viewed recipe
        val dishFromQuery = findDishInText(q)
        val dishFromSession = findDishByTitle(activeMealTitle)
        val dishFromHistory = findRecentDishInHistory(conversationHistory)
        val contextDish = dishFromQuery ?: dishFromSession ?: dishFromHistory

        // 3. Dedicated chutney queries or combined chilla+chutney full recipe BEFORE ingredient-question routing
        val asksBothChillaAndChutney = ("chilla" in q || "cheela" in q) && "chutney" in q && isFullRecipeRequest(q)
        if (asksBothChillaAndChutney) {
            return buildBesanChillaWithMintChutneyGuide()
        }
        if ("chutney" in q && isChutneyDirectQuestion(q)) {
            return handleChutneyQuestion(q)
        }

        // 4. Specific practical cooking / spice / substitution / timing / prep questions
        // Checked BEFORE generic full-recipe dump so "Can I add masalas to veggies in besan chilla?"
        // or "How much time should I cook the chilla?" gets a direct, concise answer first!
        if (isSpecificCookingQuestion(q)) {
            return handleSpecificCookingQuestion(q, contextDish)
        }

        // 5. Full recipe request or dish-named guide
        if (isFullRecipeRequest(q) || dishFromQuery != null) {
            val target = dishFromQuery ?: contextDish
            if (target != null) {
                return buildDetailedRecipeResponse(target)
            }
            if (hasGenericIndianDishCategory(q)) {
                return handleGenericIndianDishQuestion(q)
            }
            return "Which dish are you preparing? Tell me the dish name (for example Besan Chilla, Vegetable Poha, Idli with Sambar, Dosa, Moong Dal Khichdi, Dal Rice, Roti with Sabzi, Paneer Bhurji, or Mint Chutney) and I will walk you through exact ingredients, heat level, and steps."
        }

        // 6. Menstrual & PCOS Nutrition / Symptom Questions
        if (isPcosQuery(q)) return handlePcosNutrition(q)
        if (isPeriodBloatingQuery(q)) return handlePeriodBloating()
        if (isIrregularPeriodsQuery(q)) return handleIrregularPeriods()
        if (isPeriodCrampsQuery(q)) return handlePeriodCramps()
        if (isPeriodFatigueQuery(q)) return handlePeriodFatigue()
        if (isCyclePhaseQuery(q)) return handleCyclePhases(q)
        if (isHydrationQuery(q)) return handleHydration()
        if (isSleepQuery(q)) return handleSleep()
        if (isAppFeatureQuery(q)) return handleAppNavigation(q)

        // 7. Generic Indian dish staples (roti, sabzi, curry, sambar, dal, rice)
        if (hasGenericIndianDishCategory(q)) {
            return handleGenericIndianDishQuestion(q)
        }

        // 8. General food, protein, fiber, breakfast/lunch/dinner/snack questions
        if (isGeneralNutritionOrMealTimeQuery(q)) {
            return handleGeneralFoodInquiry(q, contextDish)
        }

        // 9. Context dish fallback if user asked an open question while viewing a recipe
        if (contextDish != null) {
            return "For **${contextDish.title}**, keep the pan on medium heat, adjust mild digestive spices (cumin, turmeric, ginger, coriander) to taste, and pair with fiber-rich veggies or protein (${contextDish.protein} protein, ${contextDish.fiber} fiber). Tell me if you want a quick substitution, spice change, or step simplification for this dish."
        }

        // 10. Direct non-menu fallback
        return "I can answer practical cooking questions, Indian home-style recipes, spice/ingredient swaps, and menstrual or PCOS-supportive nutrition directly. Ask your specific question—for example, which spice you want to add, which ingredient you want to replace, or which symptom you are managing—and I will give you a direct answer."
    }

    // ─────────────────────────────────────────────────────────────
    // ATTACHMENT HANDLING (HONEST, GROUNDED, NO FAKE VISION)
    // ─────────────────────────────────────────────────────────────

    private fun handleAttachmentQuery(
        query: String,
        activeMealTitle: String?,
        history: List<Pair<String, String>>,
        attachment: ChatAttachmentContext
    ): String {
        val sb = StringBuilder()
        val sizeKb = (attachment.sizeBytes / 1024L).coerceAtLeast(1L)

        when (attachment.kind) {
            AttachmentKind.TEXT_DOCUMENT -> {
                val content = attachment.extractedText?.trim().orEmpty()
                if (content.isNotBlank()) {
                    sb.append("**Document Read: ${attachment.displayName} (${sizeKb} KB)**\n\n")
                    sb.append(analyzePlainTextDocument(content, query, activeMealTitle))
                } else {
                    sb.append("I received **${attachment.displayName}**, but it appears empty or had no readable plain text. Please paste the recipe or nutrition text directly in chat so I can help.")
                }
                return sb.toString()
            }

            AttachmentKind.PDF -> {
                val pagesLabel = attachment.pageCount?.let { "$it page${if (it == 1) "" else "s"}" } ?: "PDF document"
                sb.append("**PDF Attached: ${attachment.displayName} ($pagesLabel · ${sizeKb} KB)**\n\n")
                sb.append("• **Transparency Note**: This app runs locally on your device without a cloud PDF OCR/vision service, so I cannot read text inside compressed PDF pages.\n")
                sb.append("• **How I Can Still Help Right Now**: Paste key ingredients/lines into the chat (or upload a `.txt` version of the recipe), and I can simplify steps, suggest spices, or check PCOS nutrition balance.\n")
            }

            AttachmentKind.PHOTO -> {
                sb.append("**Photo Attached: ${attachment.displayName} (${sizeKb} KB)**\n\n")
                sb.append("• **Transparency Note**: Your photo is saved cleanly in this conversation, but CycleCare AI currently runs locally without a cloud image-vision API, so I cannot inspect objects or ingredients inside the picture—and I will not guess or diagnose anything from a photo.\n")
                sb.append("• **Next Step**: Reply with the dish or ingredient name (for example: *\"besan chilla\"*, *\"idli sambar\"*, *\"methi\"*, or *\"paneer curry\"*), and I will immediately check how to prepare it and how it fits a balanced PCOS-supportive meal plan.\n")
            }

            AttachmentKind.VIDEO -> {
                val durSec = attachment.mediaDurationMs?.let { "${(it / 1000L).coerceAtLeast(1L)}s" } ?: "video clip"
                sb.append("**Video Attached: ${attachment.displayName} ($durSec · ${sizeKb} KB)**\n\n")
                sb.append("• **Transparency Note**: Automatic video frame/audio analysis is not enabled on this device without a cloud multimodal API.\n")
            }

            AttachmentKind.UNSUPPORTED -> {
                return "Unsupported attachment (**${attachment.displayName}**). Supported files are JPG/PNG/WebP photos, PDF documents, and TXT/CSV recipe files."
            }
        }

        if (query.isNotBlank() && !isGenericAttachmentPrompt(query)) {
            sb.append("\n---\n")
            sb.append(generateReply(query, activeMealTitle, history, attachmentContext = null))
        }
        return sb.toString()
    }

    private fun isGenericAttachmentPrompt(q: String): Boolean {
        val lower = q.lowercase(Locale.ENGLISH)
        return lower == "please review this attached file" ||
                lower == "review attachment" ||
                lower == "check this attachment"
    }

    private fun analyzePlainTextDocument(content: String, userQuestion: String, activeMealTitle: String?): String {
        val q = userQuestion.lowercase(Locale.ENGLISH)
        val lines = content.lines().map { it.trim() }.filter { it.isNotEmpty() }
        val lowerContent = content.lowercase(Locale.ENGLISH)

        val matchedDish = findDishInText(lowerContent) ?: findDishByTitle(activeMealTitle)
        val detectedIngredients = listOf(
            "besan", "gram flour", "poha", "moong", "dal", "rice", "idli", "dosa", "oats",
            "ragi", "millet", "paneer", "egg", "chicken", "fish", "spinach", "palak", "onion",
            "tomato", "carrot", "mint", "coriander", "turmeric", "cumin", "ajwain", "sugar",
            "maida", "refined flour", "deep fried", "peanut", "milk", "curd"
        ).filter { it in lowerContent }

        val sb = StringBuilder()
        when {
            "simpl" in q || "easy" in q || "quick" in q || "summarize" in q -> {
                sb.append("**Direct Summary & Simplified Steps (from your text file):**\n")
                if (matchedDish != null) {
                    sb.append("• **Detected Dish Style**: ${matchedDish.title}\n")
                }
                if (detectedIngredients.isNotEmpty()) {
                    sb.append("• **Key Ingredients Found**: ${detectedIngredients.joinToString(", ")}\n")
                }
                val actionLines = lines.take(8)
                sb.append("\n**Simplified Order:**\n")
                sb.append("1. **Prep & Group**: Wash, chop, or measure your dry spices and core ingredients (${detectedIngredients.take(4).joinToString(", ").ifBlank { "listed items" }}).\n")
                sb.append("2. **Cook in One Stage**: Keep medium heat, sauté aromatics/spices lightly for 1–2 minutes, then cook the main protein/grain until tender.\n")
                sb.append("\n**Lines Read (${lines.size} total lines in file):**\n")
                actionLines.forEach { line -> sb.append("• $line\n") }
            }

            "pcos" in q || "suitable" in q || "healthy" in q || "good" in q -> {
                val hasRefined = "maida" in lowerContent || "sugar" in lowerContent || "deep fried" in lowerContent
                val hasFiberProtein = listOf("besan", "moong", "dal", "oats", "ragi", "millet", "paneer", "egg", "spinach", "carrot").any { it in lowerContent }
                sb.append("**PCOS-Supportive Review (based on your uploaded text):**\n")
                if (hasFiberProtein) {
                    sb.append("• **Strengths**: Contains supportive whole-food fiber/protein ingredients (${detectedIngredients.filter { it in setOf("besan", "moong", "dal", "oats", "ragi", "millet", "paneer", "egg", "spinach", "carrot", "turmeric", "cumin") }.joinToString(", ")}).\n")
                } else {
                    sb.append("• **Protein & Fiber Check**: Consider pairing with a clear protein/fiber side (dal, sprouts, paneer, eggs, or leafy vegetables).\n")
                }
                if (hasRefined) {
                    sb.append("• **Gentle Swap**: Notice refined sugar/maida or heavy frying in the file—try swapping white flour with besan, whole wheat, or millet and pan-roasting with 1 tsp oil instead.\n")
                }
                sb.append("• *Note: Supportive everyday meal balance only—food does not cure PCOS or replace medical care.*\n")
            }

            else -> {
                sb.append("**Direct Answer from Your Document (${lines.size} lines read):**\n")
                if (detectedIngredients.isNotEmpty()) {
                    sb.append("• **Ingredients Mentioned**: ${detectedIngredients.joinToString(", ")}\n")
                }
                lines.take(6).forEach { sb.append("• $it\n") }
                if (userQuestion.isNotBlank()) {
                    sb.append("\n")
                    sb.append(generateReply(userQuestion, matchedDish?.title ?: activeMealTitle, emptyList(), null))
                }
            }
        }
        return sb.toString().trim()
    }

    // ─────────────────────────────────────────────────────────────
    // GREETINGS
    // ─────────────────────────────────────────────────────────────

    private fun isGreeting(q: String): Boolean {
        val greetings = listOf("hi", "hello", "hey", "good morning", "good afternoon", "good evening", "namaste", "hola")
        return greetings.any { q == it || q.startsWith("$it ") || q.startsWith("$it!") || q.startsWith("$it,") }
    }

    private fun handleGreeting(activeMealTitle: String?): String {
        val mealNotice = if (!activeMealTitle.isNullOrBlank()) {
            " I see you're exploring '$activeMealTitle' today! "
        } else " "

        return "Hello! I am your CycleCare AI Assistant.$mealNotice" +
                "You can ask me anything about:\n\n" +
                "• **Meal Preparation & Recipes** (e.g. \"How can I prepare besan chilla?\", \"How to make poha?\")\n" +
                "• **Ingredient Questions** (e.g. \"Can I add masalas to veggies?\", \"Can I replace coriander with mint?\")\n" +
                "• **Menstrual Health & Nutrition** (e.g. \"What to eat when bloated?\", \"Why are my periods irregular?\")\n" +
                "• **Symptom & Cycle Guidance** (cramps, fatigue, cycle phases, hydration)\n\n" +
                "How can I assist you right now?"
    }

    // ─────────────────────────────────────────────────────────────
    // DISH & RECIPE MATCHING (GENERAL + PCOS CATALOGS)
    // ─────────────────────────────────────────────────────────────

    private fun allUnifiedDishes(): List<UnifiedDish> {
        val general = CuisineMealCatalog.fullMealsList.map { m ->
            val isQuick = m.tags.any { "15" in it || "10" in it }
            UnifiedDish(
                key = m.mealKey,
                title = m.title,
                description = m.description,
                kcal = m.kcal,
                protein = m.protein,
                fiber = m.fiber,
                prepMinutes = if (isQuick) 5 else 10,
                cookMinutes = if (isQuick) 10 else 15,
                ingredients = m.ingredients,
                steps = m.instructions.map { it.title to it.description },
                tags = m.tags,
                substitutionsText = m.substitutionsText
            )
        }
        val pcos = PcosNutritionCatalog.allPcosRecipes.map { r ->
            val prep = (r.prepTimeMinutes / 2).coerceAtLeast(5)
            val cook = (r.prepTimeMinutes - prep).coerceAtLeast(5)
            UnifiedDish(
                key = r.mealKey,
                title = r.titleEn,
                description = r.summaryEn,
                kcal = r.calories.toString(),
                protein = "${r.proteinGrams} g",
                fiber = "${r.fiberGrams} g",
                prepMinutes = prep,
                cookMinutes = cook,
                ingredients = r.ingredients.map { "${it.nameEn} - ${it.quantityEn}" },
                steps = r.steps.map { it.titleEn to it.instructionEn },
                tags = listOfNotNull(
                    if (r.isVegetarian) "Vegetarian" else null,
                    if (!r.containsNuts) "Peanut-free" else null,
                    if (!r.containsEgg) "No eggs" else null,
                    "PCOS Supportive"
                ),
                substitutionsText = "Try swapping similar lentils/millets or seasonal leafy greens while keeping 1 protein + 1 vegetable portion.",
                pcosNote = r.whyHelpfulEn
            )
        }
        return general + pcos
    }

    private fun findDishInText(text: String): UnifiedDish? {
        val all = allUnifiedDishes()
        val pcosFirst = all.filter { it.pcosNote.isNotBlank() }

        return when {
            "besan chilla" in text || "chilla" in text || "cheela" in text || "கடலை மாவு தோசை" in text ->
                pcosFirst.firstOrNull { it.key == "besan_chilla_pcos" } ?: all.firstOrNull { it.key == "besan_chilla" }
            "pesarattu" in text -> pcosFirst.firstOrNull { it.key == "green_moong_pesarattu" }
            "pongal" in text || "thinai" in text -> pcosFirst.firstOrNull { it.key == "thinai_pongal" }
            "thepla" in text || "methi" in text -> pcosFirst.firstOrNull { it.key == "methi_thepla" }
            "adai" in text || "avial" in text -> pcosFirst.firstOrNull { it.key == "adai_avial" }
            "poha" in text || "flattened rice" in text -> all.firstOrNull { it.key == "veg_poha" }
            "ragi" in text && "idli" in text -> pcosFirst.firstOrNull { it.key == "ragi_veg_idli" }
            "idli" in text -> all.firstOrNull { it.key == "idli_sambar" } ?: pcosFirst.firstOrNull { it.key == "ragi_veg_idli" }
            "kambu" in text -> pcosFirst.firstOrNull { it.key == "kambu_dosai" }
            "dosa" in text || "dosai" in text -> all.firstOrNull { it.key == "crisp_dosa" } ?: pcosFirst.firstOrNull { it.key == "kambu_dosai" }
            "khichdi" in text || "khichri" in text -> pcosFirst.firstOrNull { it.key == "green_moong_khichdi" } ?: all.firstOrNull { it.key == "moong_khichdi" }
            "upma" in text -> pcosFirst.firstOrNull { it.key == "oats_chana_upma" } ?: all.firstOrNull { it.key == "veg_rava_upma" }
            "paneer bhurji" in text -> pcosFirst.firstOrNull { it.key == "paneer_bhurji_chapatis" } ?: all.firstOrNull { it.key == "chapati_paneer_bhurji" }
            "egg bhurji" in text -> pcosFirst.firstOrNull { it.key == "spinach_egg_bhurji" } ?: all.firstOrNull { it.key == "egg_bhurji_chapati" }
            "kollu" in text || "rasam" in text -> pcosFirst.firstOrNull { it.key == "kollu_rasam_rice" }
            "keerai" in text || "kootu" in text -> pcosFirst.firstOrNull { it.key == "keerai_kootu_lunch" }
            "dal palak" in text || "palak dal" in text || "spinach dal" in text -> pcosFirst.firstOrNull { it.key == "palak_dal_phulka" } ?: all.firstOrNull { it.key == "phulka_dal_palak" }
            "dal tadka" in text || "dal rice" in text -> all.firstOrNull { it.key == "rice_dal_tadka" }
            "sambar rice" in text || "sambar sadam" in text -> pcosFirst.firstOrNull { it.key == "varagu_sambar_sadam" } ?: all.firstOrNull { it.key == "rice_sambar_poriyal" }
            "chana masala" in text -> pcosFirst.firstOrNull { it.key == "kabuli_chana_masala" } ?: all.firstOrNull { it.key == "chapati_chana_masala" }
            "meen kuzhambu" in text || "fish curry" in text -> pcosFirst.firstOrNull { it.key == "meen_kuzhambu_rice" } ?: all.firstOrNull { it.key == "fish_curry_rice" }
            "chicken" in text -> pcosFirst.firstOrNull { it.key == "pepper_chicken_millet" } ?: all.firstOrNull { it.key == "chicken_curry_rice" }
            "sundal" in text -> pcosFirst.firstOrNull { it.key == "karamani_sundal" } ?: all.firstOrNull { it.key == "chickpea_sundal" }
            "makhana" in text || "neer mor" in text || "chaas" in text || "buttermilk" in text -> pcosFirst.firstOrNull { it.key == "neer_mor_makhana" } ?: all.firstOrNull { it.key == "buttermilk_makhana" }
            "sprout" in text -> pcosFirst.firstOrNull { it.key == "moong_sprouts_bowl" }
            "sweet potato" in text -> pcosFirst.firstOrNull { it.key == "sweet_potato_chaat" }
            "oats" in text || "porridge" in text || "oatmeal" in text -> pcosFirst.firstOrNull { it.key == "oats_murungai_adai" } ?: all.firstOrNull { it.key == "veg_oats_porridge" }
            "paneer" in text -> pcosFirst.firstOrNull { it.key == "paneer_bhurji_chapatis" } ?: all.firstOrNull { it.key == "paneer_bellpepper_sabzi" }
            else -> all.firstOrNull { item ->
                val tl = item.title.lowercase(Locale.ENGLISH)
                tl in text || (text.length >= 6 && text in tl)
            }
        }
    }

    private fun findDishByTitle(title: String?): UnifiedDish? {
        if (title.isNullOrBlank()) return null
        return findDishInText(title.lowercase(Locale.ENGLISH))
    }

    private fun findRecentDishInHistory(history: List<Pair<String, String>>): UnifiedDish? {
        for (i in history.indices.reversed()) {
            val dish = findDishInText(history[i].second.lowercase(Locale.ENGLISH))
            if (dish != null) return dish
        }
        return null
    }

    // ─────────────────────────────────────────────────────────────
    // SPECIFIC PRACTICAL COOKING, SPICE, SWAP & TIME LOGIC
    // ─────────────────────────────────────────────────────────────

    private fun isChutneyDirectQuestion(q: String): Boolean {
        return "chutney" in q && (
            "make" in q || "prepare" in q || "recipe" in q || "how" in q || "coconut" in q || "mint" in q || "coriander" in q || "without" in q
        )
    }

    private fun handleChutneyQuestion(q: String): String {
        if ("coconut" in q) {
            return "**Quick Coconut Chutney (4 servings / 10 mins):**\n" +
                    "• **Ingredients**: ½ cup fresh grated coconut, 2 tbsp roasted chana dal (pottukadalai), 1 green chilli (optional), ½-inch ginger, salt to taste, ¼ cup water.\n" +
                    "• **Tempering (Tadka)**: 1 tsp oil, ½ tsp mustard seeds, 1 tsp urad dal, 5–6 curry leaves.\n" +
                    "• **Steps**: 1) Blend coconut, roasted chana dal, chilli, ginger, salt, and water until smooth. 2) Pour mustard + urad + curry-leaf tadka on top.\n" +
                    "• **Tip**: Skip extra coconut if you prefer lighter fat—pair with idli, dosa, pongal, or pesarattu."
        }
        return "**Fresh Mint-Coriander Chutney (5 mins, pairs well with Besan Chilla & Poha):**\n" +
                "• **Ingredients**: ½ cup fresh mint leaves (pudina), ½ cup coriander leaves (dhania), ½–1 green chilli (optional), 1 tbsp fresh lemon juice, pinch of roasted cumin & salt, 2–3 tbsp water.\n" +
                "• **Steps**:\n" +
                "  1. Wash mint and coriander stems cleanly (avoid thick woody mint stems which turn bitter).\n" +
                "  2. Blend everything with 2 tbsp cold water for 20–30 seconds into a bright green dip.\n" +
                "• **Tips**: Keeping equal parts coriander and mint balances cooling freshness without bitterness; add 1 tbsp thick curd for a creamier dip."
    }

    private fun isSpecificCookingQuestion(q: String): Boolean {
        val keywords = listOf(
            "masala", "spice", "turmeric", "haldi", "cumin", "jeera", "ajwain", "garam masala",
            "chilli powder", "less spicy", "can i add", "can i put", "can i use",
            "can i skip", "can i omit", "without ", "substitute", "replace", "instead of",
            "swap", "alternative", "how much time", "how long", "cooking time", "cook time",
            "quicker", "faster", "speed", "batter", "earlier", "ahead", "advance",
            "overnight", "store", "fridge", "reheat", "pack", "flip", "tawa", "flame",
            "temperature", "stick", "tear", "step by step simply", "simpler"
        )
        return keywords.any { it in q }
    }

    private fun handleSpecificCookingQuestion(q: String, dish: UnifiedDish?): String {
        val dishName = dish?.title ?: "home-style Indian dishes"
        val isChilla = dish?.key?.contains("besan_chilla") == true || "chilla" in q || "cheela" in q

        // 1. Spices & Masalas to vegetables / batter
        if ("masala" in q || "spice" in q || "turmeric" in q || "cumin" in q || "ajwain" in q || "garam masala" in q || "chilli powder" in q) {
            return if (isChilla) {
                "**Direct Answer: Yes, you can definitely add masalas to the vegetables and batter in Besan Chilla!** Adding mild spices boosts flavor, reduces chickpea heaviness, and pairs well with chopped onions, tomatoes, and grated carrot.\n\n" +
                        "**Recommended Spices (for ¾–1 cup besan / 2 chillas):**\n" +
                        "• **Turmeric (Haldi)**: ¼ tsp — gives golden color and anti-inflammatory warmth.\n" +
                        "• **Cumin Seeds (Jeera) or Roasted Cumin Powder**: ½ tsp — earthy aroma.\n" +
                        "• **Ajwain (Carom Seeds)**: ¼ tsp, crushed lightly between palms — classic aid for digesting chickpea flour smoothly.\n" +
                        "• **Optional Heat/Flavor**: ¼ tsp Kashmiri red chilli powder or mild garam masala + ½ tsp grated ginger.\n\n" +
                        "**How to Mix & Prepare Batter:**\n" +
                        "1. Whisk besan, salt, and all dry spices with ½–¾ cup water first so there are zero lumps.\n" +
                        "2. Fold in finely chopped onion, tomato, grated carrot, coriander leaves, and optional green chilli.\n" +
                        "3. Let batter rest 5 minutes, check flowing pancake consistency, and roast on medium-low heat 2–3 minutes per side.\n" +
                        "• *Tip*: Avoid excess chaat masala or heavy chilli right on dry veggies if your stomach feels sensitive during menstruation."
            } else {
                "**Direct Answer: Yes, adding balanced Indian masalas to vegetables in $dishName enhances both flavor and digestion.**\n\n" +
                        "**Suggested Spice Balance (per 1–2 servings):**\n" +
                        "• **Everyday Base**: ¼ tsp turmeric, ½ tsp cumin seeds or cumin powder, ¼ tsp crushed black pepper.\n" +
                        "• **Flavor Boost**: ½ tsp coriander powder (dhania) or a mild pinch (¼ tsp) of garam masala when sautéing veggies.\n\n" +
                        "**Tip**: Warm whole cumin or mustard seeds in 1 tsp oil first for 20 seconds, add onions/veggies until softened, then sprinkle ground spices on low flame so they don't scorch."
            }
        }

        // 2. Skip / Substitute Green Chilli, Coriander, Mint, Carrots, Onion, Curd, Paneer, Besan
        if ("coriander" in q && ("mint" in q || "replace" in q || "substitute" in q || "instead" in q)) {
            return "**Direct Answer: Yes, you can replace coriander with mint (and vice versa).**\n\n" +
                    "• **Ratio**: Replace **1:1**, or use **half coriander + half mint** if you have both.\n" +
                    "• **Taste Difference**: Mint has a stronger, cooling menthol aroma than mild coriander—start with slightly less (about ¾ amount) in cooked chillas/sabzis or add ½ tsp lemon juice in chutneys for bright balance.\n" +
                    "• **Other Easy Herb Swaps**: Chopped curry leaves (for tempering), fresh spinach strips (for color), or ¼ tsp dried kasuri methi in dals and paneer."
        }

        if (("skip" in q || "omit" in q || "without" in q || "less spicy" in q) && ("chilli" in q || "chili" in q || "spicy" in q || "pepper" in q)) {
            return "**Direct Answer: Yes, you can completely skip green chilli in $dishName without losing the dish's structure or nutrition.**\n\n" +
                    "• **Alternative Mild Flavor**: Add **½ tsp grated fresh ginger**, a pinch of **black pepper**, or extra **lemon juice + coriander** for brightness without chilli heat.\n" +
                    "• **Digestive Tip**: Skipping green chilli is actually helpful on crampy or bloated cycle days."
        }

        if ("carrot" in q && ("replace" in q || "substitute" in q || "without" in q || "instead" in q || "skip" in q)) {
            return "**Direct Answer: Yes, you can easily replace grated carrots in $dishName!**\n\n" +
                    "**Best 1:1 Substitutes (same grated/finely chopped texture):**\n" +
                    "• **Grated bottle gourd (lauki/surakkai)** or **zucchini** — adds moisture and lightness.\n" +
                    "• **Finely chopped spinach/methi leaves** or **finely diced bell pepper (capsicum)** — great iron & crunch.\n" +
                    "• **Grated cabbage** or **finely chopped French beans** — works cleanly in chillas, poha, and upma."
        }

        // 3. Cooking Time & Pan / Tawa Temperature / Flipping
        if ("how much time" in q || "how long" in q || "cooking time" in q || "cook time" in q || "flame" in q || "heat" in q || "temperature" in q || "flip" in q || "tawa" in q || "stick" in q) {
            if (isChilla) {
                return "**Direct Answer: A Besan Chilla takes ~4–6 minutes per pancake on the pan (about 15 minutes total for prep + 2 chillas).**\n\n" +
                        "**Heat & Step Timing:**\n" +
                        "• **Pan Prep**: Preheat a non-stick or seasoned cast-iron tawa on **medium-low heat** for 1 minute and brush lightly with ½ tsp oil.\n" +
                        "• **Side 1 (2.5–3 mins)**: Pour 1 ladle of batter, spread gently outward, drizzle 2–3 drops of oil around edges, and cook uncovered on medium-low until the wet shine disappears and edges lift easily.\n" +
                        "• **Flip & Side 2 (1.5–2 mins)**: Slide a flat spatula underneath, flip smoothly, and press lightly until golden brown spots appear.\n" +
                        "• *Prevent Tearing/Sticking*: Make sure veggies are chopped very fine and wait until the top looks dry/matte before flipping."
            }
            if (dish != null) {
                return "**Direct Answer: ${dish.title} takes ~${dish.prepMinutes} minutes prep + ~${dish.cookMinutes} minutes cooking (~${dish.prepMinutes + dish.cookMinutes} minutes total).**\n\n" +
                        "• **Heat Guide**: Start on **medium heat** when tempering whole spices/onions (60–90s), then reduce to **medium-low** while simmering or pan-roasting so proteins and nutrients cook evenly without burning.\n" +
                        "• *Tip*: Prep and chop vegetables before turning on the stove to keep active cooking crisp and predictable."
            }
        }

        // 4. Preparing batter earlier / Storage / Quick shortcuts
        if ("batter" in q || "earlier" in q || "ahead" in q || "advance" in q || "overnight" in q || "store" in q || "fridge" in q || "pack" in q) {
            return if (isChilla) {
                "**Direct Answer: Yes, you can prep the dry mix or plain besan batter ahead—just add chopped vegetables and salt right before cooking.**\n\n" +
                        "• **Best Way (up to 12–24 hrs in fridge)**: Whisk besan + turmeric + cumin + ajwain + water into a smooth batter, cover, and refrigerate. Let it sit 10 mins at room temp, whisk with a splash of water if thickened, then fold in chopped onion, tomato, carrot, and salt just before pouring on the tawa.\n" +
                        "• **Why**: Onions and tomatoes release water and turn the batter thin/watery if soaked overnight.\n" +
                        "• **Packing Cooked Chillas**: Cool slightly first, pack in a clean container with mint chutney separately, and eat within 4–6 hours."
            } else {
                "**Direct Answer: Yes, you can prep $dishName components ahead safely.**\n\n" +
                        "• Chop firm veggies (carrots, beans, onions) up to 24 hours ahead in an airtight box, or refrigerate cooked dish cleanly for up to 24 hours and reheat gently with 1–2 tbsp water.\n" +
                        "• Keep chutneys, curd, or lemon garnish separate until ready to eat."
            }
        }

        if ("quicker" in q || "faster" in q || "speed" in q || "simpler" in q || "step by step simply" in q) {
            val stepsText = dish?.steps?.take(3)?.mapIndexed { i, s -> "${i + 1}. **${s.first}**: ${s.second}" }?.joinToString("\n")
            return "**Quick Way to Make $dishName (~10–12 mins):**\n" +
                    "• Grate carrots/veggies instead of dicing, or use quick-cooking greens (spinach/coriander) to cut chopping time in half.\n" +
                    "• Whisk dry spices directly into the base before heating the pan.\n" +
                    (stepsText?.let { "\n**Simplified Steps:**\n$it" } ?: "")
        }

        // 5. Adding Onions / Vegetables
        if ("onion" in q) {
            return if (isChilla) {
                "**Yes, adding finely chopped onion to Besan Chilla** adds crunch, mild natural sweetness, and prebiotic fiber.\n" +
                        "• Use **2–3 tbsp very finely chopped onion** per ¾ cup besan so the batter spreads thinly and smoothly on the tawa without tearing."
            } else {
                "**Yes, finely chopped onion works great in $dishName.** Sauté it on medium heat with ½ tsp oil until translucent before mixing into the main dish to add sweetness and gut-friendly fiber."
            }
        }

        if ("more vegetable" in q || "veggies" in q || "veggie" in q || "tomato" in q || "spinach" in q || "capsicum" in q || "carrot" in q) {
            return "**Direct Answer: Yes, you can add extra vegetables to $dishName!**\n\n" +
                    "• **Best Choices**: Grated carrot, finely chopped capsicum, spinach/methi leaves, grated bottle gourd, or finely diced deseeded tomato (about **½ to ¾ cup total finely chopped veggies** per serving).\n" +
                    "• **Important Texture Tip**: Chop or grate vegetables finely and avoid adding too many watery veggies at once so the dish holds together and cooks evenly.\n" +
                    "• **PCOS Nutrition Bonus**: Extra non-starchy fiber slows glucose absorption and keeps you fuller longer."
        }

        // 6. Oil / Ghee
        if ("oil" in q || "ghee" in q) {
            return "**Cooking Oil Guide for $dishName:**\n" +
                    "• Use **1 teaspoon cold-pressed oil or cow ghee** per serving (brush thinly over a warm non-stick or seasoned iron tawa).\n" +
                    "• Using a little healthy fat helps absorb fat-soluble nutrients (like turmeric/carotenoids) without making the meal greasy."
        }

        // 7. Generic substitution fallback with dish context
        if (dish != null && ("substitute" in q || "replace" in q || "swap" in q || "instead" in q || "alternative" in q)) {
            return "**Substitutions for ${dish.title}:**\n" +
                    "• ${dish.substitutionsText}\n" +
                    "• Core balance: keep 1 fiber source (millet/whole grain/besan/veggies) paired with 1 clear protein (dal/paneer/eggs/fish/chicken)."
        }

        return "**Cooking Answer for $dishName:**\n" +
                "• Adjust spices (turmeric, cumin, coriander, ginger) gently to suit digestion, chop vegetables finely for even cooking, and keep pan heat on medium-low.\n" +
                "• If you have a specific ingredient swap or step in mind, name the ingredient and I will give exact quantities!"
    }

    // ─────────────────────────────────────────────────────────────
    // FULL STRUCTURED RECIPE GENERATION
    // ─────────────────────────────────────────────────────────────

    private fun isFullRecipeRequest(q: String): Boolean {
        return "recipe" in q || "how to prepare" in q || "how can i prepare" in q ||
                "how to make" in q || "how can i make" in q || "how to cook" in q ||
                "how do i prepare" in q || "how do i make" in q || "preparation" in q ||
                "ingredients" in q || "steps" in q || "instructions" in q
    }

    private fun buildBesanChillaWithMintChutneyGuide(): String {
        return "🍲 **Besan Vegetable Chilla with Fresh Mint Chutney**\n" +
                "A high-protein, gluten-free, low-GI savory chickpea pancake paired with cooling herb chutney.\n\n" +
                "⏱ **Cooking Time:**\n" +
                "• Prep time: 10 minutes | Cook time: 10 minutes | Total time: ~20 minutes (Makes 2 chillas / 1 serving)\n\n" +
                "🥗 **Chilla Ingredients (for 2 pancakes):**\n" +
                "• Besan (chickpea / gram flour) — ¾ cup\n" +
                "• Onion (finely chopped) — 2 tbsp\n" +
                "• Tomato (finely chopped, deseeded) — 2 tbsp\n" +
                "• Carrot (finely grated) — 3 tbsp\n" +
                "• Fresh coriander leaves (chopped) — 2 tbsp\n" +
                "• Green chilli (finely chopped, optional) — ½ to 1 small\n" +
                "• Turmeric powder — ¼ tsp | Cumin seeds (jeera) — ½ tsp | Crushed ajwain — ¼ tsp | Salt — to taste\n" +
                "• Water — ½ to ⅔ cup | Cooking oil or ghee — 1 to 1½ tsp\n\n" +
                "🌿 **Mint Chutney Ingredients:**\n" +
                "• Fresh mint leaves — ½ cup | Coriander leaves — ½ cup\n" +
                "• Lemon juice — 1 tbsp | Green chilli (optional) — ½ | Salt — pinch | Water — 2–3 tbsp\n\n" +
                "👩‍🍳 **Step-by-Step Instructions:**\n" +
                "1. **Prepare Smooth Batter**: Whisk besan, turmeric, cumin, ajwain, and salt with water gradually until lump-free (flowing pancake consistency). Rest 5 minutes.\n" +
                "2. **Fold in Vegetables**: Stir chopped onion, tomato, grated carrot, coriander, and optional green chilli cleanly into the batter.\n" +
                "3. **Blend Mint Chutney**: Grind mint, coriander, lemon juice, optional chilli, salt, and 2 tbsp water into a smooth green chutney.\n" +
                "4. **Preheat Pan & Spread**: Warm a non-stick or seasoned iron tawa on **medium-low heat**, brush lightly with oil, pour 1 ladleful in the center, and spread gently into a thin circle.\n" +
                "5. **Cook & Flip**: Cook 2½–3 minutes until the top looks dry/matte and edges lift easily; flip gently and cook 1½–2 minutes on the other side until golden.\n" +
                "6. **Serve Warm**: Fold and serve immediately with fresh mint chutney.\n\n" +
                "✨ **Nutrition & Swaps:**\n" +
                "• ~345 kcal | 15 g protein | 8 g fiber | Vegetarian | Peanut-free | Gluten-free.\n" +
                "• *PCOS Supportive Note*: Gram flour and vegetable fiber promote slower glucose release compared to refined flour dishes; supportive wellness only, not a medical cure."
    }

    private fun buildDetailedRecipeResponse(meal: UnifiedDish): String {
        val sb = StringBuilder()

        sb.append("🍲 **${meal.title}**\n")
        sb.append("${meal.description}\n\n")

        val total = meal.prepMinutes + meal.cookMinutes
        sb.append("⏱ **Cooking Time:**\n")
        sb.append("• Prep time: ${meal.prepMinutes} minutes\n")
        sb.append("• Cook time: ${meal.cookMinutes} minutes\n")
        sb.append("• Total time: $total minutes\n\n")

        sb.append("🥗 **Ingredients with Approximate Quantities:**\n")
        meal.ingredients.forEach { ing -> sb.append("• $ing\n") }
        sb.append("\n")

        sb.append("👩‍🍳 **Step-by-Step Preparation Instructions:**\n")
        if (meal.steps.isNotEmpty()) {
            meal.steps.forEachIndexed { idx, (stepTitle, stepDesc) ->
                sb.append("${idx + 1}. **$stepTitle**: $stepDesc\n")
            }
        } else {
            sb.append("1. **Prep**: Wash, chop, and measure ingredients.\n")
            sb.append("2. **Cook**: Cook gently on medium-low heat with mild digestive spices.\n")
            sb.append("3. **Serve**: Enjoy warm and balanced.\n")
        }
        sb.append("\n")

        sb.append("✨ **Nutritional Highlights & Dietary Tips:**\n")
        sb.append("• ${meal.kcal} kcal | ${meal.protein} protein | ${meal.fiber} dietary fiber\n")
        sb.append("• Dietary alignment: ${meal.tags.joinToString(", ")}\n")
        if (meal.substitutionsText.isNotBlank()) {
            sb.append("• Ingredient swaps: ${meal.substitutionsText}\n")
        }
        if (meal.pcosNote.isNotBlank()) {
            sb.append("• Why it helps: ${meal.pcosNote} (Supportive nutrition only, not a medical cure.)")
        } else {
            sb.append("• Suitable for cycle-supportive, home-style balanced eating.")
        }

        return sb.toString().trim()
    }

    private fun hasGenericIndianDishCategory(q: String): Boolean {
        return "roti" in q || "chapati" in q || "phulka" in q || "sambar" in q ||
                "curry" in q || "curries" in q || "sabzi" in q || "dal" in q || "rice" in q
    }

    private fun handleGenericIndianDishQuestion(q: String): String {
        return when {
            "roti" in q || "chapati" in q || "phulka" in q ->
                "**Homemade Soft Whole-Wheat Roti / Phulka:**\n" +
                        "• **Mix**: Knead 1 cup whole wheat or 75% wheat + 25% ragi/besan flour with ~½ cup warm water into a soft dough; rest 15 mins covered.\n" +
                        "• **Cook**: Roll thin rounds, roast on a hot dry tawa ~30s until small bubbles form, flip ~45s, then puff lightly on direct flame or press gently with a folded cloth.\n" +
                        "• **PCOS Tip**: Pair 2 rotis with a protein curry (dal, paneer, egg, or chicken) + cucumber/carrot salad so carbs digest evenly."

            "sambar" in q ->
                "**Homestyle Vegetable & Drumstick Sambar (20–25 mins):**\n" +
                        "• **Base**: Pressure cook ½ cup toor dal with ¼ tsp turmeric and 1½ cups water until soft.\n" +
                        "• **Simmer**: Boil diced vegetables (carrot, drumstick, pumpkin, small onion, tomato) in diluted tamarind water + 1½ tsp sambar powder + salt for 10 mins.\n" +
                        "• **Finish**: Mash cooked dal in, simmer 4 mins, and add mustard, fenugreek (methi), hing & curry leaf tadka. Pairs great with 2–3 ragi/rice idlis or hand-pounded rice."

            "dal" in q || "curry" in q || "curries" in q || "sabzi" in q ->
                "**Balanced Homestyle Vegetable Curry / Dal Guide:**\n" +
                        "• **Temper**: Warm 1 tsp oil/ghee, crackle ½ tsp cumin or mustard seeds with hing and curry leaves.\n" +
                        "• **Sauté & Spices**: Cook chopped onion, tomato, ginger-garlic with ¼ tsp turmeric, ½ tsp coriander powder, and mild red chilli powder until fragrant.\n" +
                        "• **Simmer**: Add vegetables (bhindi, lauki, spinach, beans) or cooked moong/toor dal, cover on medium-low heat 8–12 mins, and finish with fresh coriander + lemon."

            else ->
                "**Balanced Rice Pairing Tip:** Combine **½ bowl cooked rice** (hand-pounded/parboiled rice or millet) with **1 full bowl dal/sambar** and **1 bowl stir-fried vegetable poriyal + fresh salad**. Adding protein and fiber first keeps energy steadier than eating plain rice alone."
        }
    }

    // ─────────────────────────────────────────────────────────────
    // MENSTRUAL HEALTH & SYMPTOM HANDLING
    // ─────────────────────────────────────────────────────────────

    private fun isPcosQuery(q: String): Boolean {
        return "pcos" in q || "pcod" in q || "insulin" in q || "low gi" in q || "glycemic" in q
    }

    private fun handlePcosNutrition(q: String): String {
        return "**Direct Answer — PCOS-Supportive Balanced Nutrition:**\n" +
                "Everyday PCOS nutrition focuses on pairing slow-digesting fiber carbs with reliable protein at each meal to support steady blood sugar and daily energy.\n\n" +
                "• **Smart Carb Choices**: Besan (gram flour), whole moong, millets (ragi, thinai, varagu, kambu), oats, and hand-pounded rice.\n" +
                "• **Protein at Every Meal**: Dal, paneer, sundal/chickpeas, curd/buttermilk, eggs, chicken, or fish.\n" +
                "• **Anti-Inflammatory Spices**: Turmeric, cumin, ginger, ajwain, cinnamon, and leafy greens.\n\n" +
                "🍛 **Practical CycleCare Meal Ideas:**\n" +
                "• *Breakfast*: Vegetable Besan Chilla + Mint Chutney, Green Moong Pesarattu, or Ragi Idli Sambar\n" +
                "• *Lunch*: Palak Dal + Phulkas, Hand-Pounded Rice + Keerai Kootu, or Kollu Rasam\n" +
                "• *Snack*: Sundal, Sprouts Salad, or Roasted Makhana + Neer Mor\n" +
                "• *Dinner*: Whole Moong Khichdi or Paneer Bhurji + Phulkas\n\n" +
                "⚠️ *Supportive wellness guidance only — food supports metabolism and wellness, does not cure PCOS, and does not replace medical care.*"
    }

    private fun isPeriodBloatingQuery(q: String): Boolean {
        return "bloat" in q || "water retention" in q || "gas" in q || "puffy" in q || "acidity" in q
    }

    private fun handlePeriodBloating(): String {
        return "🌸 **Direct Guidance — Period Bloating & Water Retention:**\n" +
                "Fluctuating estrogen and progesterone can slow gut motility and encourage temporary fluid retention.\n\n" +
                "• **Potassium-Rich Foods**: Bananas, tender coconut water, sweet potato, and steamed spinach help balance sodium.\n" +
                "• **Warm Digestive Infusions**: Warm water, ginger tea, or crushed ajwain / jeera / fennel (saunf) water eases gas.\n" +
                "• **Gentle Easy Meals**: Soft moong dal khichdi, steamed idli, or spiced buttermilk (neer mor) instead of salty, deep-fried, or carbonated items.\n\n" +
                "*Safety Note: CycleCare AI provides nutrition support only. If bloating is severe, persistent, or painful after your period ends, consult a gynecologist or healthcare professional.*"
    }

    private fun isIrregularPeriodsQuery(q: String): Boolean {
        return "irregular" in q || "delay" in q || "late period" in q || "missed period" in q || "cycle length" in q
    }

    private fun handleIrregularPeriods(): String {
        return "🌿 **Understanding Irregular Menstrual Cycles:**\n\n" +
                "Your cycle relies on steady hormonal signaling between your brain and ovaries. Common contributing factors include high stress (cortisol), irregular sleep, under-eating, micronutrient gaps (iron, vitamin D, B12), PCOS, or thyroid shifts.\n\n" +
                "• **Supportive Daily Lifestyle Habits**: Eat balanced meals on a steady schedule (protein + fiber + healthy seeds), prioritize 7–8 hours sleep, and choose gentle walking/yoga over extreme workouts.\n" +
                "• **When to Consult a Doctor**: Typical adult cycles span roughly 21–35 days. If your cycle is regularly outside 21–35 days, misses 3 consecutive months, or brings heavy bleeding/severe pain, consult a qualified gynecologist or doctor."
    }

    private fun isPeriodCrampsQuery(q: String): Boolean {
        return "cramp" in q || "dysmenorrhea" in q || "period pain" in q || "stomach ache" in q || "pelvic pain" in q
    }

    private fun handlePeriodCramps(): String {
        return "🌺 **Direct Guidance — Easing Period Cramps Naturally:**\n" +
                "Period cramps occur as prostaglandins trigger uterine muscle contractions.\n\n" +
                "• **Supportive Foods**: Fresh ginger tea or warm turmeric milk, magnesium-rich pumpkin seeds/spinach, omega-3 flaxseeds, and warm hydration.\n" +
                "• **Gentle Care**: Warm heating pad for 15–20 minutes on the lower abdomen and soft Child's Pose / Reclined Butterfly stretches.\n" +
                "• *Safety Note: If pain stops normal daily activities, consult a physician to evaluate underlying causes.*"
    }

    private fun isPeriodFatigueQuery(q: String): Boolean {
        return "fatigue" in q || "tired" in q || "exhausted" in q || "low energy" in q || "weak" in q
    }

    private fun handlePeriodFatigue(): String {
        return "⚡ **Restoring Energy During Your Cycle:**\n" +
                "• **Iron + Vitamin C Pairing**: Have moong/masoor dal, spinach, ragi, or beetroot with a squeeze of fresh lemon to improve plant iron absorption.\n" +
                "• **Steady Energy Carbs + Protein**: Oats, millets, paneer, eggs, or sundal help prevent afternoon sugar crashes."
    }

    private fun isCyclePhaseQuery(q: String): Boolean {
        return "follicular" in q || "luteal" in q || "ovulat" in q || "menstrual phase" in q || "phase" in q
    }

    private fun handleCyclePhases(q: String): String {
        return when {
            "follicular" in q -> "🌱 **Follicular Phase (Days 6–13)**: Light fermented staples (idli, dosa), crisp vegetables, sprouted moong, and lean proteins match rising energy."
            "ovulat" in q -> "✨ **Ovulatory Phase (Days 14–16)**: Focus on hydration, fiber-rich greens, guava/berries, and balanced proteins."
            "luteal" in q -> "🍂 **Luteal Phase (Days 17–28)**: Steady complex carbs (millet khichdi, phulka + dal) and magnesium-rich snacks (roasted makhana, pumpkin seeds) help soothe PMS cravings."
            else -> "🌸 **Cycle-Aligned Nutrition**: Menstrual = warm iron-rich dal/khichdi; Follicular = fermented foods + greens; Ovulatory = fiber + hydration; Luteal = slow carbs + magnesium snacks."
        }
    }

    private fun isHydrationQuery(q: String): Boolean =
        "water" in q || "hydration" in q || "how much" in q && "drink" in q || "dehydrat" in q

    private fun handleHydration(): String =
        "💧 **Hydration Guide**: Aim for ~2 to 2.5 liters (8–10 glasses) daily. Plain water, spiced buttermilk (neer mor/chaas), tender coconut water, and ginger-jeera infusions all support digestion and ease cycle bloating."

    private fun isSleepQuery(q: String): Boolean =
        "sleep" in q || "insomnia" in q || "bedtime" in q

    private fun handleSleep(): String =
        "🌙 **Sleep & Hormonal Rhythm**: Aim for 7–9 consistent hours in a cool dark room, finish heavy dinners ~2 hours before bed, and try light evening relaxation like 4-7-8 breathing or Legs-Up-The-Wall."

    private fun isAppFeatureQuery(q: String): Boolean =
        "log" in q || "track" in q || "replace" in q || "screen" in q || "app" in q

    private fun handleAppNavigation(q: String): String {
        return when {
            "past meal" in q || "historical" in q ->
                "📅 **How to Log Past Meals**: Open **Nutrition Care** -> **Meal & Nutrition Log** -> **Log Past Meals**, pick the date & meal slot, enter your meal, and save."
            "today" in q || "log" in q ->
                "📝 **How to Log Today's Meal**: Tap **Log Today's Meal** on Nutrition Care (or tap **Add to Meal Log** right inside any Recipe screen) and mark each slot as **Followed**, **Replaced**, **Not Followed**, or **Skipped**."
            "replace" in q ->
                "🔄 **How to Replace a Meal**: Tap **Replace** on any meal slot in the 7-Day Planner to swap just that day's slot while keeping all previous meal history untouched."
            else ->
                "Use the bottom tabs (Home, Cycle, Nutrition, Insights, Profile) to log cycles, symptoms, lifestyle, exercises, and meals."
        }
    }

    private fun isGeneralNutritionOrMealTimeQuery(q: String): Boolean {
        return listOf("breakfast", "lunch", "dinner", "snack", "diet", "nutrition", "protein", "fiber", "eat", "food", "healthy", "meal", "hungry", "craving").any { it in q }
    }

    private fun handleGeneralFoodInquiry(q: String, contextDish: UnifiedDish?): String {
        return when {
            "breakfast" in q ->
                "**Balanced Breakfast Options (15 mins):**\n" +
                        "• Vegetable Besan Chilla with Mint Chutney (~15g protein)\n" +
                        "• Green Moong Pesarattu with Ginger Chutney\n" +
                        "• 2 Ragi Vegetable Idlis with Sambar\n" +
                        "• Vegetable Poha with sprouted moong or peas\n" +
                        "Tell me which one you'd like the full ingredients & steps for!"
            "lunch" in q ->
                "**Balanced Lunch Options:**\n" +
                        "• 2 Whole-Wheat Phulkas + Palak Dal + Cucumber Salad\n" +
                        "• Hand-Pounded Rice + Keerai Kootu + Beans Poriyal\n" +
                        "• Kabuli Chana Masala / Meen Kuzhambu / Pepper Chicken + Millet Rice"
            "dinner" in q ->
                "**Light Dinner Options (Easy on Digestion):**\n" +
                        "• Whole Green Moong Dal Khichdi\n" +
                        "• 2 Besan Chillas with Mint Chutney\n" +
                        "• Paneer Bhurji or Boiled Egg Roast with 2 soft phulkas"
            "snack" in q || "craving" in q ->
                "**Healthy Evening Snacks:** Chickpea/Karamani Sundal, Sprouted Moong Bowl, Roasted Makhana + Neer Mor (buttermilk), or Guava slices with roasted chana."
            "protein" in q ->
                "**Best Everyday Home Proteins:** Besan (gram flour), moong/toor/masoor dal, chana/rajma/sundal, paneer, probiotic curd, eggs, chicken, and fish. Pair 1 clear protein with each meal for steadier energy and fullness."
            else -> {
                val ctx = contextDish?.let { " You currently have **${it.title}** open (${it.kcal} kcal, ${it.protein} protein, ${it.fiber} fiber)." } ?: ""
                "A steady, cycle-supportive meal pairs **high-fiber whole grains/millets**, **clear protein**, and **cooked or fresh vegetables** with gentle digestive spices (turmeric, cumin, ginger, ajwain).$ctx Tell me what meal or ingredient you're cooking with!"
            }
        }
    }
}
