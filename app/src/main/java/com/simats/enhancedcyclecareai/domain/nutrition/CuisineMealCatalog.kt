package com.simats.enhancedcyclecareai.domain.nutrition

import com.simats.enhancedcyclecareai.R
import com.simats.enhancedcyclecareai.data.model.NutritionMealItem
import com.simats.enhancedcyclecareai.data.model.NutritionStep
import com.simats.enhancedcyclecareai.ui.screens.nutrition.FoodAlternativeItem
import java.util.Locale

/**
 * Complete, balanced, and culturally authentic meal catalog supporting
 * recognizable home-style meals, dietary filtering, and meal-for-meal replacements.
 *
 * Safety & Quality:
 * - Recognizable, practical dishes that ordinary users can prepare at home.
 * - Prioritizes familiar Indian home-style meals (Idli, Poha, Besan Chilla, Upma, Dosa,
 *   Khichdi, Dal Rice, Sambar Rice, Paneer Bhurji, Chana Sundal, Chicken Curry, Fish Curry, etc.).
 * - Complete recipes with exact ingredient quantities, numbered steps, and prep/cook times.
 * - Strict allergen filtering (peanut-free checks).
 * - Strict dietary restriction filtering (vegetarian, egg-free, etc.).
 * - Alternative meals suggested are full meals appropriate to the slot (not raw ingredients).
 */
object CuisineMealCatalog {

    data class EverydayMealIdea(
        val id: String,
        val title: String,
        val category: String, // Breakfast, Lunch, Dinner, Snack
        val iconRes: Int,
        val whySuitable: String,
        val whatMakesItBalanced: String,
        val howItFitsDiet: String,
        val everydayInclusion: String
    )

    data class StructuredIngredient(
        val name: String,
        val quantity: String,
        val iconRes: Int
    )

    // ─────────────────────────────────────────────────────────────
    // 1. RECOGNIZABLE EVERYDAY MEAL IDEAS
    // ─────────────────────────────────────────────────────────────

    private val indianEverydayVegetarianIdeas = listOf(
        EverydayMealIdea(
            id = "ind_ev_1",
            title = "Idli with Sambar & Vegetable Side",
            category = "Breakfast",
            iconRes = R.drawable.ic_food_idli_sambar,
            whySuitable = "Steamed, oil-light, and naturally fermented for gentle digestion during cycle fluctuations.",
            whatMakesItBalanced = "3:1 complex carbohydrate to pulse protein ratio, rich in B-vitamins, bioavailable iron, and gut-friendly probiotics.",
            howItFitsDiet = "100% vegetarian, egg-free, peanut-free. Ready in 15 minutes with prepared fermented batter.",
            everydayInclusion = "Steam 3 idlis; simmer toor dal with drumstick and carrots. Serve with roasted chana or coconut chutney."
        ),
        EverydayMealIdea(
            id = "ind_ev_2",
            title = "Steamed Rice with Dal Tadka & Beans Poriyal",
            category = "Lunch",
            iconRes = R.drawable.ic_food_dal_rice,
            whySuitable = "Classic pulse-and-grain synergy delivers a complete amino acid profile to sustain afternoon mental focus and prevent energy slumps.",
            whatMakesItBalanced = "Yellow dal provides soluble fiber and protein, French beans & carrot poriyal deliver insoluble fiber, carotenoids, and healthy fats from fresh coconut.",
            howItFitsDiet = "Home-style Indian vegetarian, egg-free, peanut-free, comfortably digestible without refined sugars.",
            everydayInclusion = "Pair 1 cup cooked brown or steamed rice with 1 cup cumin-garlic dal and a generous portion of lightly steamed seasonal poriyal."
        ),
        EverydayMealIdea(
            id = "ind_ev_3",
            title = "Spiced Chickpea & Moong Sundal",
            category = "Snack",
            iconRes = R.drawable.ic_food_sundal,
            whySuitable = "High-satiety dry pulse preparation that satisfies 4 PM cravings without spikes in blood glucose.",
            whatMakesItBalanced = "Delivers 8g plant protein, 7g prebiotic fiber, magnesium, and healthy fats from fresh grated coconut.",
            howItFitsDiet = "Naturally vegan, gluten-free, egg-free, peanut-free. Lightly tempered in coconut or sesame oil.",
            everydayInclusion = "Boil soaked chickpeas or green moong ahead; temper with mustard, curry leaves, hing, and grated coconut."
        ),
        EverydayMealIdea(
            id = "ind_ev_4",
            title = "Vegetable Moong Dal Khichdi with Curd",
            category = "Dinner",
            iconRes = R.drawable.ic_food_khichdi,
            whySuitable = "Warm, easily digestible one-pot comfort food ideal for dinner when digestive fire is naturally lower.",
            whatMakesItBalanced = "Equal parts split yellow moong dal and rice cooked soft with cumin, turmeric, ginger, and diced vegetables. Accompanied by probiotic curd.",
            howItFitsDiet = "Traditional Ayurvedic balancing meal, vegetarian, egg-free, peanut-free.",
            everydayInclusion = "Pressure cook 1:1 rice and moong dal with turmeric and carrots; temper with cumin and ghee. Serve with fresh homemade dahi."
        )
    )

    private val indianPcosSupportiveVegetarianIdeas = listOf(
        EverydayMealIdea(
            id = "ind_pcos_1",
            title = "Besan Chilla with Mint Chutney",
            category = "Breakfast",
            iconRes = R.drawable.ic_food_besan_chilla,
            whySuitable = "Low glycemic index gram flour pancake provides steady glucose release and supports insulin sensitivity.",
            whatMakesItBalanced = "Rich in plant protein, magnesium, and prebiotic fiber; seasoned with anti-inflammatory turmeric and cumin.",
            howItFitsDiet = "100% vegetarian, egg-free, peanut-free. Quick 15-minute home skillet preparation.",
            everydayInclusion = "Whisk gram flour with ajwain, turmeric, grated veggies, and water. Cook on low oil; serve with fresh mint chutney."
        ),
        EverydayMealIdea(
            id = "ind_pcos_2",
            title = "Whole-Wheat Chapati with Paneer Bhurji & Veggies",
            category = "Lunch",
            iconRes = R.drawable.ic_food_paneer,
            whySuitable = "High-protein and fiber combination dampens post-meal glucose spikes and sustains afternoon mental clarity.",
            whatMakesItBalanced = "Fresh paneer delivers satiating protein and calcium, sautéed bell peppers provide vitamin C, and whole wheat provides slow-digesting complex carbs.",
            howItFitsDiet = "Vegetarian, egg-free, peanut-free; customizable with low-fat paneer or tofu.",
            everydayInclusion = "Crumble paneer and sauté with onions, tomatoes, turmeric, and capsicum. Pair with 2 hot whole-wheat phulkas."
        ),
        EverydayMealIdea(
            id = "ind_pcos_3",
            title = "Spiced Chickpea & Moong Sundal",
            category = "Snack",
            iconRes = R.drawable.ic_food_sundal,
            whySuitable = "High-satiety dry pulse snack that prevents afternoon blood sugar drops and cravings without energy crashes.",
            whatMakesItBalanced = "Delivers 8g plant protein, 7g prebiotic fiber, magnesium, and healthy fats from fresh grated coconut.",
            howItFitsDiet = "Naturally vegan, gluten-free, egg-free, peanut-free. Lightly tempered in coconut or sesame oil.",
            everydayInclusion = "Boil soaked chickpeas or moong ahead; temper with mustard, curry leaves, hing, and grated coconut."
        ),
        EverydayMealIdea(
            id = "ind_pcos_4",
            title = "Vegetable Moong Dal Khichdi with Curd",
            category = "Dinner",
            iconRes = R.drawable.ic_food_khichdi,
            whySuitable = "Light, soothing one-pot comfort food paired with probiotic curd to support gut health and hormonal ease.",
            whatMakesItBalanced = "Split yellow moong dal and rice cooked soft with digestive cumin, ginger, and diced vegetables. Paired with fresh homemade dahi.",
            howItFitsDiet = "Traditional balancing meal, vegetarian, egg-free, peanut-free.",
            everydayInclusion = "Pressure cook 1:1 rice and moong dal with turmeric and carrots; temper with cumin and ghee. Serve with curd."
        )
    )

    fun getEverydayMealIdeas(
        scenario: MenstrualHealthScenario = MenstrualHealthScenario.SCENARIO_A_GENERAL,
        cuisine: String = "Indian",
        isVegetarian: Boolean = true,
        allergies: List<String> = listOf("Peanuts")
    ): List<EverydayMealIdea> {
        return when (scenario) {
            MenstrualHealthScenario.SCENARIO_B_IRREGULAR_OR_SYMPTOMS,
            MenstrualHealthScenario.SCENARIO_C_DIAGNOSED_PCOS -> indianPcosSupportiveVegetarianIdeas
            MenstrualHealthScenario.SCENARIO_A_GENERAL,
            MenstrualHealthScenario.SCENARIO_D_AWARENESS -> indianEverydayVegetarianIdeas
        }
    }

    fun getEverydayMealIdeas(
        cuisine: String,
        isVegetarian: Boolean = true,
        allergies: List<String> = listOf("Peanuts")
    ): List<EverydayMealIdea> {
        return getEverydayMealIdeas(
            scenario = MenstrualHealthScenario.SCENARIO_A_GENERAL,
            cuisine = cuisine,
            isVegetarian = isVegetarian,
            allergies = allergies
        )
    }

    // ─────────────────────────────────────────────────────────────
    // 2. MASTER MEAL CATALOG WITH COMPLETE RECIPES
    // ─────────────────────────────────────────────────────────────

    val fullMealsList = listOf(
        // ── BREAKFAST (Indian Vegetarian) ──
        NutritionMealItem(
            id = 101,
            mealKey = "idli_sambar",
            category = "BREAKFAST",
            title = "Idli with Sambar & Vegetable Side",
            description = "Traditional steamed fermented rice and pulse cakes served with mixed vegetable toor dal sambar and coconut-coriander chutney.",
            ingredientsSummary = "3 steamed idlis, 1 cup mixed vegetable toor dal sambar, 2 tbsp coconut chutney",
            nutritionHighlight = "Protein + bioavailable iron · about 340 kcal",
            kcal = "340",
            protein = "12 g",
            fiber = "8 g",
            tags = listOf("Indian Home-style", "Vegetarian", "No eggs", "Peanut-free", "15 min"),
            ingredients = listOf(
                "3 fresh steamed idlis - fermented rice & urad dal batter",
                "1 cup vegetable sambar - yellow toor dal with drumstick, carrots, tomatoes & shallots",
                "2 tbsp coconut chutney - fresh grated coconut, roasted gram, green chili & curry leaves",
                "1 tsp gingelly (sesame) oil - for seasoning"
            ),
            instructions = listOf(
                NutritionStep(1, "Steam Idlis", "Pour fermented idli batter into greased idli molds and steam on high for 10-12 minutes until soft and fluffy."),
                NutritionStep(2, "Prepare Sambar", "Cook toor dal with turmeric. Add drumsticks, shallots, carrots, tamarind extract, and sambar powder. Simmer for 10 minutes until aromatic."),
                NutritionStep(3, "Tempering", "Heat 1 tsp oil, splutter mustard seeds, curry leaves, and a pinch of hing; pour hot tempering over the sambar."),
                NutritionStep(4, "Assemble & Serve", "Arrange 3 warm idlis on a plate, pour hot vegetable sambar generously over them, and serve with fresh coconut chutney.")
            ),
            substitutionsText = "Can replace white rice idli with ragi idli, oats idli, or foxtail millet idli for higher dietary fiber."
        ),

        NutritionMealItem(
            id = 102,
            mealKey = "veg_poha",
            category = "BREAKFAST",
            title = "Vegetable Poha with Peas & Herbs",
            description = "Light and savory flattened rice sautéed with turmeric, mustard seeds, curry leaves, crunchy green peas, and diced carrots, finished with fresh lemon juice.",
            ingredientsSummary = "1.5 cups medium flattened rice (poha), ½ cup green peas & diced carrots, curry leaves, lemon",
            nutritionHighlight = "Iron & complex carbs · about 310 kcal",
            kcal = "310",
            protein = "7 g",
            fiber = "6 g",
            tags = listOf("Indian Home-style", "Vegetarian", "No eggs", "Peanut-free", "15 min"),
            ingredients = listOf(
                "1.5 cups thick or medium poha (flattened rice) - rinsed in water and drained for 5 minutes",
                "½ cup boiled green peas and finely diced carrots - fresh or steamed",
                "1 medium red onion - finely sliced",
                "1 green chili and ½ inch ginger - finely chopped",
                "1 sprig fresh curry leaves - washed",
                "½ tsp mustard seeds and ½ tsp turmeric powder - whole spices",
                "1 tbsp fresh lemon juice and 2 tbsp chopped coriander leaves - for finishing",
                "1 tsp vegetable oil or cold-pressed mustard oil - for sautéing"
            ),
            instructions = listOf(
                NutritionStep(1, "Rinse Poha", "Place flattened rice in a colander, rinse gently under running water for 30 seconds, drain well, and sprinkle with a pinch of turmeric and salt."),
                NutritionStep(2, "Temper Spices", "Heat 1 tsp oil in a pan. Splutter mustard seeds and curry leaves; add chopped green chili, ginger, and sliced onions. Sauté until translucent."),
                NutritionStep(3, "Cook Vegetables", "Add green peas and diced carrots. Cook on medium flame for 3 minutes until tender."),
                NutritionStep(4, "Combine & Steam", "Add the drained poha gently into the pan. Toss lightly on low heat for 2 minutes to blend flavors. Squeeze fresh lemon juice and garnish with coriander.")
            ),
            substitutionsText = "Add roasted sunflower or pumpkin seeds for extra zinc and crunch without any peanut allergens."
        ),

        NutritionMealItem(
            id = 103,
            mealKey = "besan_chilla",
            category = "BREAKFAST",
            title = "Besan Chilla with Mint Chutney",
            description = "Wholesome, protein-dense savory crepes made from seasoned chickpea flour (besan), grated carrots, onions, ajwain, and ginger, served with homemade mint chutney.",
            ingredientsSummary = "2 medium besan chillas, 2 tbsp mint-coriander chutney, grated veggies",
            nutritionHighlight = "High plant protein · about 320 kcal",
            kcal = "320",
            protein = "14 g",
            fiber = "7 g",
            tags = listOf("Indian Home-style", "Vegetarian", "No eggs", "Peanut-free", "15 min"),
            ingredients = listOf(
                "Besan (chickpea / gram flour) - ¾ cup sieved",
                "Onion - 2 tbsp finely chopped",
                "Tomato - 2 tbsp finely chopped",
                "Carrot - 3 tbsp finely grated",
                "Coriander leaves - 2 tbsp chopped (plus ½ cup for chutney)",
                "Turmeric & cumin (jeera) - ¼ tsp turmeric, ½ tsp cumin, ¼ tsp ajwain",
                "Green chili (optional) - ½ to 1 finely minced",
                "Salt & water - Salt to taste and ½–⅔ cup water for batter",
                "Cooking oil - 1 tsp for tawa roasting",
                "Mint chutney ingredients - ½ cup mint leaves, ½ cup coriander, 1 tbsp lemon juice, optional green chili, salt, 2–3 tbsp water"
            ),
            instructions = listOf(
                NutritionStep(1, "Prepare Batter", "Whisk besan, turmeric, cumin, ajwain, salt, and water gradually into a smooth lump-free pouring batter; rest 5 minutes."),
                NutritionStep(2, "Mix Vegetables", "Fold finely chopped onion, tomato, grated carrot, coriander leaves, and optional green chili gently into the batter."),
                NutritionStep(3, "Prepare Mint Chutney", "Blend washed mint leaves, coriander leaves, lemon juice, optional green chili, salt, and 2–3 tbsp water until smooth."),
                NutritionStep(4, "Preheat Pan & Spread", "Heat a flat tawa on medium-low flame, brush ½ tsp oil, pour 1 ladle batter, and spread thinly in circles."),
                NutritionStep(5, "Flip & Cook Other Side", "Cook 2–3 minutes until top sets dry and edges lift, flip smoothly, and cook 1½–2 minutes until golden brown."),
                NutritionStep(6, "Serve Warm", "Fold the crisp besan chillas onto a warm plate and serve immediately with fresh mint chutney.")
            ),
            substitutionsText = "Can blend 2 tbsp sprouted moong paste into the batter for even higher micronutrient bioavailability."
        ),

        NutritionMealItem(
            id = 104,
            mealKey = "veg_rava_upma",
            category = "BREAKFAST",
            title = "Vegetable Rava Upma with Coconut Chutney",
            description = "Fluffy roasted semolina tempered with mustard seeds, curry leaves, ginger, and tender vegetables, accompanied by fresh coconut chutney.",
            ingredientsSummary = "1 cup roasted rava upma with carrots, peas and beans, 2 tbsp coconut chutney",
            nutritionHighlight = "Balanced energy · about 300 kcal",
            kcal = "300",
            protein = "8 g",
            fiber = "5 g",
            tags = listOf("Indian Home-style", "Vegetarian", "No eggs", "Peanut-free", "15 min"),
            ingredients = listOf(
                "½ cup semolina (rava / sooji) - dry roasted until fragrant",
                "1 cup water - for cooking",
                "½ cup mixed diced carrots, French beans, and green peas - steamed",
                "1 small onion, 1 green chili, 1 tsp grated ginger - aromatics",
                "½ tsp mustard seeds, 1 tsp chana dal, 1 sprig curry leaves - tempering",
                "1 tsp ghee or coconut oil - healthy cooking fat",
                "2 tbsp fresh coconut chutney - side dip"
            ),
            instructions = listOf(
                NutritionStep(1, "Roast Rava", "Dry roast semolina on medium heat for 3-4 minutes until lightly aromatic; transfer to a plate."),
                NutritionStep(2, "Temper & Sauté", "Heat 1 tsp oil in a pan. Splutter mustard seeds, chana dal, curry leaves, green chili, and ginger. Sauté onions until soft."),
                NutritionStep(3, "Simmer Vegetables", "Add diced carrots, beans, and green peas with 1 cup water and salt. Bring to a rolling boil."),
                NutritionStep(4, "Cook Upma", "Lower heat, slowly pour in roasted rava while stirring continuously to prevent lumps. Cover with lid and cook on low for 3 minutes. Fluff with a fork and serve with coconut chutney.")
            ),
            substitutionsText = "Can use broken wheat (dalia) or foxtail millet rava for a lower glycemic index."
        ),

        NutritionMealItem(
            id = 105,
            mealKey = "crisp_dosa_sambar",
            category = "BREAKFAST",
            title = "Crisp Dosa with Sambar & Chutney",
            description = "Traditional crispy fermented crepe made from rice and urad dal, served with mixed vegetable toor dal sambar and freshly ground mint-coconut chutney.",
            ingredientsSummary = "2 medium crisp dosas, 1 cup vegetable sambar, 2 tbsp chutney",
            nutritionHighlight = "Probiotics + plant protein · about 330 kcal",
            kcal = "330",
            protein = "10 g",
            fiber = "6 g",
            tags = listOf("Indian Home-style", "Vegetarian", "No eggs", "Peanut-free", "15 min"),
            ingredients = listOf(
                "1 cup naturally fermented dosa batter - rice and black gram (urad dal)",
                "1 cup hot vegetable sambar - lentils, drumsticks, pumpkin, shallots",
                "2 tbsp coconut & roasted gram chutney - fresh tempering",
                "1 tsp gingelly oil or ghee - for crisping the edges"
            ),
            instructions = listOf(
                NutritionStep(1, "Heat Tawa", "Heat a cast iron tawa or non-stick griddle over medium-high heat. Lightly wipe with oil."),
                NutritionStep(2, "Spread Batter", "Pour a ladle of batter in the center and spread in quick concentric circles from inside out into a thin crepe."),
                NutritionStep(3, "Crisp", "Drizzle ½ tsp oil or ghee around the perimeter. Cook until golden brown and crispy underneath."),
                NutritionStep(4, "Fold & Serve", "Fold the dosa into a roll or triangle. Serve hot with a steaming bowl of vegetable sambar and chutney.")
            ),
            substitutionsText = "Can use whole green moong (Pesarattu) or ragi flour for a nutrient-dense variation."
        ),

        NutritionMealItem(
            id = 106,
            mealKey = "egg_bhurji_chapati",
            category = "BREAKFAST",
            title = "Egg Bhurji with Whole-Wheat Chapati",
            description = "Spiced Indian-style scrambled eggs cooked with diced onions, juicy tomatoes, turmeric, and fresh cilantro, paired with two soft phulkas.",
            ingredientsSummary = "2 whole eggs bhurji, 2 soft whole-wheat chapatis, onion-tomato masala",
            nutritionHighlight = "High quality protein + choline · about 380 kcal",
            kcal = "380",
            protein = "18 g",
            fiber = "6 g",
            tags = listOf("Indian Home-style", "Non-Vegetarian", "Contains Eggs", "Peanut-free", "15 min"),
            ingredients = listOf(
                "2 farm-fresh eggs - whisked lightly with a pinch of turmeric and salt",
                "2 soft whole-wheat chapatis (phulkas) - hand-rolled without oil",
                "1 medium onion and 1 ripe tomato - finely chopped",
                "1 green chili and ½ tsp cumin seeds - for tempering",
                "2 tbsp fresh chopped coriander - for garnish",
                "1 tsp cold-pressed vegetable oil - for cooking"
            ),
            instructions = listOf(
                NutritionStep(1, "Sauté Aromatics", "Heat 1 tsp oil in a pan. Add cumin seeds, chopped green chili, and onions. Sauté until light golden."),
                NutritionStep(2, "Cook Masala", "Add chopped tomatoes, turmeric, and salt. Cook for 2-3 minutes until tomatoes turn soft and pulpy."),
                NutritionStep(3, "Scramble Eggs", "Pour in the whisked eggs. Stir gently on medium-low heat for 2 minutes until soft, fluffy curds form."),
                NutritionStep(4, "Garnish & Serve", "Remove from heat while moist, sprinkle fresh coriander, and serve warm with 2 fresh whole-wheat chapatis.")
            ),
            substitutionsText = "For vegetarian preference, replace eggs with crumbled fresh paneer or firm tofu (Paneer Bhurji)."
        ),

        NutritionMealItem(
            id = 107,
            mealKey = "veg_oats_porridge",
            category = "BREAKFAST",
            title = "Savory Vegetable Oats Porridge",
            description = "Warm, savory rolled oats cooked in water with turmeric, cumin, green peas, carrots, and curry leaves for gentle soluble fiber.",
            ingredientsSummary = "¾ cup rolled oats, ½ cup steamed vegetables, cumin-turmeric tempering",
            nutritionHighlight = "Beta-glucan fiber · about 290 kcal",
            kcal = "290",
            protein = "9 g",
            fiber = "7 g",
            tags = listOf("Indian Home-style", "Vegetarian", "No eggs", "Peanut-free", "15 min"),
            ingredients = listOf(
                "¾ cup whole rolled oats - unflavored",
                "1.5 cups water - for boiling",
                "½ cup finely diced carrots, green peas, and beans",
                "½ tsp cumin seeds, 1 sprig curry leaves, pinch of hing",
                "¼ tsp turmeric powder and ½ tsp grated ginger",
                "1 tsp ghee or sesame oil - for tempering"
            ),
            instructions = listOf(
                NutritionStep(1, "Sauté Veggies", "Heat 1 tsp ghee, add cumin seeds, hing, curry leaves, and ginger. Add diced vegetables and sauté for 2 minutes."),
                NutritionStep(2, "Boil Water", "Add 1.5 cups water, salt, and turmeric. Bring to a gentle boil."),
                NutritionStep(3, "Cook Oats", "Add rolled oats and stir well. Cook on low heat for 4-5 minutes until creamy and tender."),
                NutritionStep(4, "Serve", "Garnish with freshly chopped coriander and serve warm.")
            ),
            substitutionsText = "Can use broken wheat (dalia) or steel-cut oats if preferred."
        ),

        // ── LUNCH (Indian Vegetarian & Non-Vegetarian) ──
        NutritionMealItem(
            id = 201,
            mealKey = "rice_dal_poriyal",
            category = "LUNCH",
            title = "Steamed Rice with Dal Tadka & Beans Poriyal",
            description = "A wholesome, complete-protein plate pairing steamed rice with comforting yellow moong/toor dal and crisp French beans & carrot poriyal.",
            ingredientsSummary = "1 cup steamed rice, 1 cup yellow dal tadka, 1 cup French beans & carrot poriyal",
            nutritionHighlight = "Plant protein + dietary fiber · about 480 kcal",
            kcal = "480",
            protein = "18 g",
            fiber = "11 g",
            tags = listOf("Indian Home-style", "Vegetarian", "No eggs", "Peanut-free", "25 min"),
            ingredients = listOf(
                "1 cup cooked steamed white or brown rice - warm",
                "1 cup cooked yellow toor/moong dal - tempered with cumin, garlic & turmeric",
                "1 cup French beans and carrot poriyal - steamed and tossed with 1 tbsp fresh coconut",
                "1 tsp pure cow ghee - drizzled over warm dal",
                "1 lemon wedge - for vitamin C absorption"
            ),
            instructions = listOf(
                NutritionStep(1, "Cook Dal", "Pressure cook toor dal with water, turmeric, and crushed garlic. Whisk until smooth."),
                NutritionStep(2, "Temper Dal", "Heat ½ tsp ghee, splutter cumin seeds, dry red chili, and curry leaves; pour over dal."),
                NutritionStep(3, "Cook Poriyal", "Steam finely chopped French beans and carrots. Heat ½ tsp oil with mustard seeds, toss veggies, and finish with grated coconut."),
                NutritionStep(4, "Serve Plate", "Serve 1 cup warm rice topped with dal, side of poriyal, and a squeeze of fresh lemon.")
            ),
            substitutionsText = "Can swap white rice for Kerala red matta rice or foxtail millet for lower glycemic impact."
        ),

        NutritionMealItem(
            id = 202,
            mealKey = "sambar_rice_poriyal",
            category = "LUNCH",
            title = "Steamed Rice with Vegetable Sambar & Poriyal",
            description = "Authentic South Indian lunch featuring toor dal sambar rich in drumsticks and shallots, paired with steamed rice, cabbage poriyal, and buttermilk.",
            ingredientsSummary = "1 cup rice, 1 cup drumstick-carrot sambar, ½ cup cabbage poriyal, ½ cup chaas",
            nutritionHighlight = "Soluble fiber + iron · about 460 kcal",
            kcal = "460",
            protein = "16 g",
            fiber = "10 g",
            tags = listOf("Indian Home-style", "Vegetarian", "No eggs", "Peanut-free", "25 min"),
            ingredients = listOf(
                "1 cup cooked steamed rice",
                "1 cup vegetable sambar - yellow lentils simmered with drumsticks, carrots, shallots, tamarind",
                "½ cup shredded cabbage & green pea poriyal - tempered with mustard and coconut",
                "½ cup fresh spiced buttermilk (chaas) - digestive drink"
            ),
            instructions = listOf(
                NutritionStep(1, "Simmer Sambar", "Cook toor dal with shallots, drumstick, and sambar masala. Simmer with tamarind until fragrant."),
                NutritionStep(2, "Sauté Poriyal", "Steam shredded cabbage and peas with mustard seeds, curry leaves, and grated coconut."),
                NutritionStep(3, "Plate Lunch", "Serve hot steamed rice with generous sambar, cabbage poriyal, and a glass of cooling chaas.")
            ),
            substitutionsText = "Use brown rice or millets if managing post-meal blood sugar levels."
        ),

        NutritionMealItem(
            id = 203,
            mealKey = "chapati_paneer_bhurji",
            category = "LUNCH",
            title = "Whole-Wheat Chapati with Paneer Bhurji & Veggies",
            description = "Two soft handmade chapatis served with spiced scrambled cottage cheese (paneer), diced capsicum, onions, and a side of sliced cucumber salad.",
            ingredientsSummary = "2 whole-wheat chapatis, 1 cup spiced paneer bhurji, fresh cucumber & carrot sticks",
            nutritionHighlight = "High calcium + 20g protein · about 490 kcal",
            kcal = "490",
            protein = "20 g",
            fiber = "8 g",
            tags = listOf("Indian Home-style", "Vegetarian", "No eggs", "Peanut-free", "20 min"),
            ingredients = listOf(
                "2 soft whole-wheat chapatis (phulkas) - prepared with whole grain atta",
                "100g fresh paneer (cottage cheese) - crumbled",
                "½ cup diced onions, tomatoes, and green bell peppers",
                "½ tsp cumin seeds, ¼ tsp turmeric, ½ tsp garam masala",
                "1 tsp oil or ghee - for sautéing",
                "1 small cucumber - sliced fresh with lemon"
            ),
            instructions = listOf(
                NutritionStep(1, "Sauté Masala", "Heat 1 tsp oil, add cumin seeds, diced onions, and capsicum. Sauté for 3 minutes until crisp-tender."),
                NutritionStep(2, "Add Paneer", "Stir in tomatoes, turmeric, and garam masala. Add crumbled paneer and toss on medium-low for 2 minutes."),
                NutritionStep(3, "Warm Chapatis", "Warm whole-wheat chapatis on tawa until soft."),
                NutritionStep(4, "Serve", "Serve hot paneer bhurji with warm chapatis and sliced cucumber salad.")
            ),
            substitutionsText = "For a vegan alternative, substitute paneer with firm crumbled tofu (Tofu Bhurji)."
        ),

        NutritionMealItem(
            id = 204,
            mealKey = "chana_masala_chapati",
            category = "LUNCH",
            title = "Chana Masala with Whole-Wheat Chapati",
            description = "Tender white chickpeas simmered in a spiced tomato, onion, and ginger-garlic gravy, paired with two soft chapatis and lemon onion salad.",
            ingredientsSummary = "1 cup chana masala, 2 whole-wheat chapatis, onion-lemon salad",
            nutritionHighlight = "High prebiotic fiber · about 470 kcal",
            kcal = "470",
            protein = "17 g",
            fiber = "12 g",
            tags = listOf("Indian Home-style", "Vegetarian", "No eggs", "Peanut-free", "25 min"),
            ingredients = listOf(
                "1 cup boiled white chickpeas (kabuli chana) - cooked soft",
                "1 cup tomato-onion-ginger gravy - seasoned with cumin, coriander & amchur",
                "2 soft whole-wheat chapatis",
                "1 small red onion - sliced into rings with lemon and chaat masala",
                "1 tsp vegetable oil - for gravy base"
            ),
            instructions = listOf(
                NutritionStep(1, "Prepare Gravy", "Sauté chopped onions, ginger, and garlic in 1 tsp oil until golden. Add pureed tomatoes, coriander powder, and turmeric."),
                NutritionStep(2, "Simmer Chickpeas", "Add boiled chickpeas with ½ cup cooking water. Mash a few chickpeas with back of spoon to thicken gravy; simmer for 10 minutes."),
                NutritionStep(3, "Finish & Plate", "Sprinkle fresh coriander and amchur (dry mango powder). Serve with 2 warm whole-wheat chapatis and onion rings.")
            ),
            substitutionsText = "Can replace chana with rajma (kidney beans) or black chickpeas (kala chana)."
        ),

        NutritionMealItem(
            id = 205,
            mealKey = "chicken_curry_rice",
            category = "LUNCH",
            title = "Home-style Chicken Curry with Steamed Rice",
            description = "Tender skinless chicken pieces simmered in an aromatic homestyle onion, ginger, garlic, and tomato curry, served over steamed rice with sliced cucumbers.",
            ingredientsSummary = "120g chicken curry, 1 cup steamed rice, fresh cucumber slices",
            nutritionHighlight = "High lean protein · about 510 kcal",
            kcal = "510",
            protein = "28 g",
            fiber = "5 g",
            tags = listOf("Indian Home-style", "Non-Vegetarian", "Peanut-free", "No eggs", "30 min"),
            ingredients = listOf(
                "120g skinless chicken pieces - curry cut, washed and drained",
                "1 cup steamed white or brown rice - warm",
                "1 medium onion and 1 ripe tomato - finely chopped",
                "1 tsp ginger-garlic paste and 1 green chili",
                "½ tsp turmeric, 1 tsp coriander powder, ½ tsp garam masala",
                "1 tsp cold-pressed oil - for curry base",
                "Fresh cucumber slices - for cooling side"
            ),
            instructions = listOf(
                NutritionStep(1, "Brown Aromatics", "Heat 1 tsp oil in a heavy pot. Add whole spices, chopped onions, and ginger-garlic paste; sauté until golden brown."),
                NutritionStep(2, "Add Chicken & Spices", "Add chicken pieces, turmeric, coriander powder, and salt. Sauté on medium flame for 5 minutes until chicken is sealed."),
                NutritionStep(3, "Simmer Curry", "Add pureed tomato and ¾ cup warm water. Cover with lid and simmer on low for 15-18 minutes until chicken is tender and juicy."),
                NutritionStep(4, "Garnish & Serve", "Stir in garam masala and fresh coriander. Serve hot over steamed rice with crisp cucumber slices.")
            ),
            substitutionsText = "Can use boneless chicken breast chunks or mutton if allowed by personal preferences."
        ),

        NutritionMealItem(
            id = 207,
            mealKey = "banana_poriyal_rice",
            category = "LUNCH",
            title = "Raw Banana (Vazhakkai) Stir-Fry with Dal & Steamed Rice",
            description = "Steamed green plantain sautéed with mustard seeds, curry leaves, and freshly grated coconut, served with golden dal and warm rice.",
            ingredientsSummary = "1 cup raw banana stir-fry, ½ cup toor dal, 1 cup steamed rice",
            nutritionHighlight = "Resistant starch + gentle gut nourishment · about 430 kcal",
            kcal = "430",
            protein = "12 g",
            fiber = "9 g",
            tags = listOf("Indian Home-style", "Vegetarian", "No eggs", "Peanut-free", "20 min"),
            ingredients = listOf(
                "1 medium raw green plantain (banana) - peeled and diced",
                "1 cup steamed rice - warm",
                "½ cup cooked toor dal - seasoned with turmeric and cumin",
                "1 tsp mustard seeds, 1 sprig curry leaves, pinch of hing",
                "1 tbsp grated fresh coconut",
                "1 tsp coconut or sesame oil"
            ),
            instructions = listOf(
                NutritionStep(1, "Steam Plantain", "Steam or parboil diced raw banana with pinch of turmeric and salt until just tender."),
                NutritionStep(2, "Temper & Toss", "Heat oil, add mustard seeds and curry leaves. Add steamed raw banana and toss on medium for 3 minutes. Finish with grated coconut."),
                NutritionStep(3, "Serve", "Serve with hot steamed rice and golden toor dal.")
            ),
            substitutionsText = "Can use yam (senai kizhangu) or bottle gourd poriyal."
        ),

        NutritionMealItem(
            id = 206,
            mealKey = "lentil_spinach_bowl",
            category = "LUNCH",
            title = "Lentil & spinach bowl",
            description = "A deeply comforting, iron-dense bowl of golden lentils simmered with tender baby spinach, tempered with cumin, crushed garlic, and lemon juice.",
            ingredientsSummary = "1 cup yellow lentils cooked with fresh spinach, 1 cup steamed rice or 2 phulkas",
            nutritionHighlight = "Iron & plant protein · about 360 kcal",
            kcal = "360",
            protein = "15 g",
            fiber = "9 g",
            tags = listOf("Indian Home-style", "Vegetarian", "No eggs", "Vegetarian · No eggs", "Peanut-free", "20 min"),
            ingredients = listOf(
                "¾ cup yellow moong or toor dal - boiled soft with turmeric",
                "1.5 cups fresh baby spinach leaves - washed and roughly chopped",
                "1 cup steamed rice or 2 soft whole-wheat phulkas",
                "3 cloves garlic - crushed, and 1 tsp cumin seeds",
                "1 tsp ghee or sesame oil - for tempering",
                "1 tbsp fresh lemon juice - enhances iron bioavailability"
            ),
            instructions = listOf(
                NutritionStep(1, "Cook Dal & Spinach", "Boil yellow dal until tender. Add chopped spinach and cook for 3 minutes until vibrant green."),
                NutritionStep(2, "Prepare Tadka", "Heat 1 tsp ghee, add cumin seeds, crushed garlic, and dry chili until golden and aromatic."),
                NutritionStep(3, "Finish", "Pour tadka over dal-spinach, add lemon juice and salt. Serve hot with rice or phulkas.")
            ),
            substitutionsText = "Can use red masoor dal or substitute spinach with tender methi (fenugreek) leaves."
        ),

        // ── SNACKS (Indian Vegetarian & Nut-Safe) ──
        NutritionMealItem(
            id = 301,
            mealKey = "chickpea_sundal",
            category = "SNACK",
            title = "Spiced Chickpea & Moong Sundal",
            description = "Traditional South Indian pulse snack made with boiled white/kala chana, tempered with mustard seeds, curry leaves, hing, and fresh grated coconut.",
            ingredientsSummary = "1 cup cooked sundal (chickpeas & moong), 1 tbsp grated coconut",
            nutritionHighlight = "Sustained afternoon satiety · about 220 kcal",
            kcal = "220",
            protein = "9 g",
            fiber = "7 g",
            tags = listOf("Indian Home-style", "Vegetarian", "No eggs", "Peanut-free", "10 min"),
            ingredients = listOf(
                "1 cup boiled chickpeas (white or black chana) - drained",
                "1 tbsp fresh grated coconut",
                "½ tsp mustard seeds, 1 green chili, 1 sprig curry leaves",
                "Pinch of asafoetida (hing) and salt",
                "½ tsp coconut oil or sesame oil - for tempering",
                "1 tsp lemon juice - for tangy finish"
            ),
            instructions = listOf(
                NutritionStep(1, "Temper", "Heat ½ tsp oil in a pan. Splutter mustard seeds, green chili, curry leaves, and hing."),
                NutritionStep(2, "Toss Chickpeas", "Add boiled chickpeas and salt. Toss on medium heat for 2 minutes."),
                NutritionStep(3, "Finish & Serve", "Turn off heat, stir in fresh grated coconut and a squeeze of lemon juice. Serve warm.")
            ),
            substitutionsText = "Can prepare with boiled sweet corn, sprouted green gram (moong), or black-eyed peas (lobia)."
        ),

        NutritionMealItem(
            id = 302,
            mealKey = "roasted_chana_chaat",
            category = "SNACK",
            title = "Roasted Chana & Cucumber Chaat",
            description = "Crunchy dry-roasted Bengal gram tossed with diced cucumber, tomatoes, green chilies, fresh coriander, and a pinch of tangy chaat masala.",
            ingredientsSummary = "½ cup roasted chana, ½ cup diced cucumber & tomato, chaat masala, lemon",
            nutritionHighlight = "Zero-oil high protein crunch · about 190 kcal",
            kcal = "190",
            protein = "9 g",
            fiber = "6 g",
            tags = listOf("Indian Home-style", "Vegetarian", "No eggs", "Peanut-free", "5 min"),
            ingredients = listOf(
                "½ cup dry-roasted yellow chana (without skin or with light skin) - crisp",
                "½ cup finely diced English cucumber and ripe tomato",
                "1 tbsp fresh chopped cilantro",
                "¼ tsp chaat masala and pinch of black salt (kala namak)",
                "1 tbsp fresh lemon juice"
            ),
            instructions = listOf(
                NutritionStep(1, "Chop", "Dice cucumber and tomato into fine pieces; place in a bowl."),
                NutritionStep(2, "Mix", "Add roasted chana, chopped cilantro, chaat masala, and black salt."),
                NutritionStep(3, "Toss & Eat", "Drizzle fresh lemon juice, toss thoroughly, and eat immediately while chana remains crunchy.")
            ),
            substitutionsText = "Can add 2 tbsp boiled sweet corn or pomegranate seeds for a burst of sweet-tart flavor."
        ),

        NutritionMealItem(
            id = 303,
            mealKey = "fruit_seeds_snack",
            category = "SNACK",
            title = "Seasonal Fresh Fruit with Spiced Seeds",
            description = "A refreshing bowl of freshly cut seasonal papaya or crisp apple wedges sprinkled with roasted pumpkin and sunflower seeds and a touch of chaat masala.",
            ingredientsSummary = "1 cup diced papaya or apple, 1 tbsp roasted pumpkin & sunflower seeds",
            nutritionHighlight = "Enzymes + dietary fiber · about 160 kcal",
            kcal = "160",
            protein = "4 g",
            fiber = "5 g",
            tags = listOf("Indian Home-style", "Vegetarian", "No eggs", "Peanut-free", "5 min"),
            ingredients = listOf(
                "1 cup fresh diced ripe papaya, guava, or crisp apple",
                "1 tbsp dry-roasted pumpkin and sunflower seeds - zinc & magnesium rich",
                "A pinch of roasted cumin powder and black salt (kala namak)"
            ),
            instructions = listOf(
                NutritionStep(1, "Cut Fruit", "Wash, peel, and cut fresh seasonal fruit into bite-sized pieces."),
                NutritionStep(2, "Garnish", "Scatter roasted seeds on top and dust with a pinch of roasted cumin and black salt."),
                NutritionStep(3, "Enjoy", "Serve fresh for gentle digestion and energy rejuvenation.")
            ),
            substitutionsText = "Can use pomegranate arils, pears, or seasonal sweet citrus fruits."
        ),

        NutritionMealItem(
            id = 304,
            mealKey = "chaas_makhana_snack",
            category = "SNACK",
            title = "Spiced Buttermilk (Chaas) with Roasted Makhana",
            description = "A cooling glass of churned curd spiced with roasted cumin, ginger, and curry leaves, served alongside crunchy dry-roasted foxnuts (makhana).",
            ingredientsSummary = "1 glass spiced buttermilk, 1 cup roasted crunchy makhana",
            nutritionHighlight = "Probiotics + light mineral crunch · about 180 kcal",
            kcal = "180",
            protein = "7 g",
            fiber = "4 g",
            tags = listOf("Indian Home-style", "Vegetarian", "No eggs", "Peanut-free", "5 min"),
            ingredients = listOf(
                "½ cup fresh homemade curd whisked with 1 cup cold water - smooth chaas",
                "¼ tsp roasted cumin powder, pinch of black salt, few bruised curry leaves",
                "1 cup plain foxnuts (phool makhana) - dry roasted in pan with pinch of turmeric and salt"
            ),
            instructions = listOf(
                NutritionStep(1, "Roast Makhana", "Dry roast foxnuts on low heat for 4 minutes until crisp when pressed."),
                NutritionStep(2, "Blend Chaas", "Whisk curd, cold water, cumin powder, ginger juice, and black salt until frothy."),
                NutritionStep(3, "Serve", "Pour spiced chaas into a tall glass and serve alongside warm crispy makhana.")
            ),
            substitutionsText = "Can replace makhana with roasted puffed rice (murmura) or roasted chana."
        ),

        // ── DINNER (Indian Vegetarian & Non-Vegetarian) ──
        NutritionMealItem(
            id = 401,
            mealKey = "veg_moong_khichdi",
            category = "DINNER",
            title = "Vegetable Moong Dal Khichdi with Curd",
            description = "Comforting, warm one-pot khichdi prepared with equal parts yellow split moong dal and rice, soft carrots, green peas, and digestive cumin-ghee tadka, paired with fresh dahi.",
            ingredientsSummary = "1.5 cups vegetable moong khichdi, ½ cup fresh curd, roasted papad",
            nutritionHighlight = "Easy evening digestion · about 420 kcal",
            kcal = "420",
            protein = "15 g",
            fiber = "8 g",
            tags = listOf("Indian Home-style", "Vegetarian", "No eggs", "Peanut-free", "20 min"),
            ingredients = listOf(
                "½ cup rice and ½ cup yellow moong dal - washed together",
                "½ cup diced carrots, green beans, and peas - soft cooked",
                "3 cups water - for soft porridge consistency",
                "1 tsp pure cow ghee, ½ tsp cumin seeds, pinch of hing",
                "½ tsp grated ginger and ¼ tsp turmeric powder",
                "½ cup fresh plain dahi (curd) - accompaniment"
            ),
            instructions = listOf(
                NutritionStep(1, "Pressure Cook", "In a pressure cooker, add rinsed rice, moong dal, diced vegetables, turmeric, salt, and 3 cups water. Cook for 3-4 whistles until soft and porridge-like."),
                NutritionStep(2, "Tadka", "Heat 1 tsp ghee in a small pan. Add cumin seeds, hing, and grated ginger. Let it sizzle for 30 seconds."),
                NutritionStep(3, "Combine", "Pour the hot ghee tadka into the cooked khichdi and mix gently."),
                NutritionStep(4, "Serve", "Serve warm in a bowl accompanied by fresh probiotic curd.")
            ),
            substitutionsText = "Can use broken wheat (dalia) or foxtail millet instead of rice for high-fiber variations."
        ),

        NutritionMealItem(
            id = 402,
            mealKey = "phulka_dal_palak",
            category = "DINNER",
            title = "Phulka with Dal Palak & Vegetable Sabzi",
            description = "Two light puffed whole-wheat phulkas served with garlic-tempered spinach dal (dal palak) and a side of sautéed bottle gourd (lauki) or bhindi.",
            ingredientsSummary = "2 soft phulkas, 1 cup spinach dal, ½ cup light seasonal sabzi",
            nutritionHighlight = "Iron & balanced evening protein · about 410 kcal",
            kcal = "410",
            protein = "16 g",
            fiber = "9 g",
            tags = listOf("Indian Home-style", "Vegetarian", "No eggs", "Peanut-free", "20 min"),
            ingredients = listOf(
                "2 soft whole-wheat phulkas - prepared on tawa and open flame without oil",
                "1 cup dal palak - toor/moong dal cooked with spinach, garlic, and cumin",
                "½ cup light bottle gourd (lauki) or French beans sabzi - mildly spiced",
                "1 tsp ghee - light brush over warm phulkas"
            ),
            instructions = listOf(
                NutritionStep(1, "Cook Dal Palak", "Simmer cooked yellow dal with finely chopped spinach leaves and turmeric for 5 minutes."),
                NutritionStep(2, "Temper", "Heat ½ tsp ghee with cumin seeds and minced garlic; pour over dal palak."),
                NutritionStep(3, "Cook Sabzi", "Steam-sauté lauki or beans with cumin, turmeric, and pinch of coriander powder for 8 minutes."),
                NutritionStep(4, "Serve", "Serve 2 hot puffed phulkas with dal palak and warm sabzi.")
            ),
            substitutionsText = "Can use methi (fenugreek) leaves or amaranth leaves in place of spinach."
        ),

        NutritionMealItem(
            id = 403,
            mealKey = "paneer_capsicum_phulka",
            category = "DINNER",
            title = "Paneer & Bell Pepper Sabzi with Soft Phulkas",
            description = "Lightly sautéed paneer cubes tossed with crunchy green bell peppers, cumin, and mild home-style gravy, served with two warm chapatis.",
            ingredientsSummary = "1 cup paneer capsicum sabzi (80g paneer), 2 whole-wheat phulkas",
            nutritionHighlight = "High evening calcium + protein · about 430 kcal",
            kcal = "430",
            protein = "18 g",
            fiber = "7 g",
            tags = listOf("Indian Home-style", "Vegetarian", "No eggs", "Peanut-free", "20 min"),
            ingredients = listOf(
                "80g fresh soft paneer - cubed into bite-sized pieces",
                "½ cup diced green bell pepper and onion",
                "2 whole-wheat chapatis - soft",
                "1 small pureed tomato, ½ tsp cumin seeds, ¼ tsp turmeric, ½ tsp coriander powder",
                "1 tsp vegetable oil or ghee - for sautéing"
            ),
            instructions = listOf(
                NutritionStep(1, "Sauté Vegetables", "Heat 1 tsp oil, add cumin seeds and diced onions and bell peppers. Sauté for 3 minutes until crisp-tender."),
                NutritionStep(2, "Add Gravy & Paneer", "Stir in tomato puree and spices; simmer for 2 minutes. Add paneer cubes and coat in gravy."),
                NutritionStep(3, "Serve", "Remove from heat while paneer is tender. Serve with 2 warm soft phulkas.")
            ),
            substitutionsText = "Can swap paneer with boiled chickpeas or extra-firm tofu."
        ),

        NutritionMealItem(
            id = 404,
            mealKey = "egg_curry_rice",
            category = "DINNER",
            title = "Home-style Egg Curry with Steamed Rice or Chapati",
            description = "Two hard-boiled eggs simmered in a comforting home-style onion, tomato, and ginger curry, accompanied by warm steamed rice or two soft phulkas.",
            ingredientsSummary = "2 boiled eggs in curry gravy, 1 cup rice or 2 phulkas",
            nutritionHighlight = "Complete protein + choline · about 440 kcal",
            kcal = "440",
            protein = "20 g",
            fiber = "5 g",
            tags = listOf("Indian Home-style", "Non-Vegetarian", "Contains Eggs", "Peanut-free", "25 min"),
            ingredients = listOf(
                "2 hard-boiled eggs - peeled and lightly pricked with fork",
                "1 cup steamed rice or 2 whole-wheat chapatis",
                "1 medium onion and 1 tomato - pureed into smooth curry base",
                "1 tsp ginger-garlic paste, ½ tsp cumin seeds, ¼ tsp turmeric, ½ tsp garam masala",
                "1 tsp oil - for gravy"
            ),
            instructions = listOf(
                NutritionStep(1, "Sauté Gravy", "Heat 1 tsp oil. Sauté ginger-garlic paste and pureed onion until golden brown. Add pureed tomato and spices."),
                NutritionStep(2, "Simmer Eggs", "Add ½ cup water and bring curry to a boil. Add boiled eggs and simmer on low for 5 minutes so eggs absorb the spices."),
                NutritionStep(3, "Serve", "Garnish with fresh coriander. Serve hot with steamed rice or warm chapatis.")
            ),
            substitutionsText = "For vegetarian preference, use boiled baby potatoes and paneer in the same curry base."
        ),

        NutritionMealItem(
            id = 405,
            mealKey = "fish_curry_rice",
            category = "DINNER",
            title = "South Indian Fish Curry with Steamed Rice",
            description = "Fresh fish fillets gently simmered in a fragrant South Indian tamarind, shallot, garlic, and fenugreek curry, served over warm steamed rice.",
            ingredientsSummary = "120g fresh fish curry, 1 cup steamed rice",
            nutritionHighlight = "Omega-3 fatty acids + lean protein · about 460 kcal",
            kcal = "460",
            protein = "26 g",
            fiber = "4 g",
            tags = listOf("Indian Home-style", "Non-Vegetarian", "Fish", "Peanut-free", "No eggs", "25 min"),
            ingredients = listOf(
                "120g firm white fish fillets (kingfish, rohu, or sea bass) - cleaned",
                "1 cup cooked steamed white or brown rice",
                "½ cup small shallots (sambar onions) and 6 cloves garlic",
                "1 tbsp tamarind extract, 1 sprig curry leaves, ½ tsp fenugreek seeds",
                "1 tsp chili-coriander powder blend, ¼ tsp turmeric",
                "1 tsp cold-pressed sesame oil - for authentic flavor"
            ),
            instructions = listOf(
                NutritionStep(1, "Temper", "Heat 1 tsp sesame oil in an earthen pot or pan. Add fenugreek seeds, curry leaves, crushed garlic, and shallots. Sauté until translucent."),
                NutritionStep(2, "Simmer Broth", "Add tamarind extract, spice powders, salt, and 1 cup water. Bring to a rolling simmer for 10 minutes until raw tamarind aroma disappears."),
                NutritionStep(3, "Cook Fish", "Gently place fish pieces into the bubbling curry. Cover and cook on low heat for 6-8 minutes until fish flakes easily."),
                NutritionStep(4, "Serve", "Let rest for 5 minutes for flavors to settle. Serve over warm steamed rice.")
            ),
            substitutionsText = "Can use salmon or mackerel for even higher anti-inflammatory omega-3 content."
        ),

        NutritionMealItem(
            id = 406,
            mealKey = "millet_khichdi",
            category = "DINNER",
            title = "Foxtail Millet Khichdi with Mixed Vegetables",
            description = "Slow-cooked foxtail millet (thinai) and yellow moong dal prepared with tender carrots, green beans, ginger, and cumin, served with fresh curd.",
            ingredientsSummary = "1.5 cups foxtail millet khichdi, ½ cup homemade curd",
            nutritionHighlight = "Low glycemic index + magnesium · about 390 kcal",
            kcal = "390",
            protein = "14 g",
            fiber = "10 g",
            tags = listOf("Indian Home-style", "Vegetarian", "No eggs", "Peanut-free", "25 min"),
            ingredients = listOf(
                "½ cup foxtail millet (or little millet/kodo millet) - washed and soaked for 20 mins",
                "½ cup yellow split moong dal - rinsed",
                "½ cup chopped vegetables (carrots, beans, peas)",
                "3 cups water",
                "1 tsp ghee, ½ tsp cumin seeds, 1 tsp grated ginger, pinch of hing",
                "½ cup fresh homemade curd"
            ),
            instructions = listOf(
                NutritionStep(1, "Cook Millet & Dal", "In a pressure cooker, cook soaked millet, moong dal, vegetables, turmeric, and 3 cups water for 3 whistles."),
                NutritionStep(2, "Temper Ghee", "Heat 1 tsp ghee, add cumin seeds, ginger, and hing until fragrant; pour over the soft khichdi."),
                NutritionStep(3, "Serve", "Mix gently and serve warm with a side of cool probiotic curd.")
            ),
            substitutionsText = "Can use barnyard millet (samvat) or brown rice if foxtail millet is unavailable."
        ),

        NutritionMealItem(
            id = 407,
            mealKey = "lauki_moong_dal",
            category = "DINNER",
            title = "Bottle Gourd (Lauki) Moong Dal with Soft Phulkas",
            description = "Tender diced bottle gourd simmered in golden yellow moong dal with cumin, turmeric, and fresh cilantro, served with 2 warm whole-wheat phulkas.",
            ingredientsSummary = "1 cup lauki moong dal, 2 whole-wheat phulkas",
            nutritionHighlight = "Gentle digestion + high hydration · about 360 kcal",
            kcal = "360",
            protein = "13 g",
            fiber = "9 g",
            tags = listOf("Indian Home-style", "Vegetarian", "No eggs", "Peanut-free", "20 min"),
            ingredients = listOf(
                "1 cup peeled and cubed tender bottle gourd (lauki/doodhi)",
                "½ cup yellow moong dal - rinsed",
                "2 warm whole-wheat phulkas (rotis)",
                "1 tsp cumin seeds, ½ inch grated ginger, 1 green chili",
                "½ tsp turmeric, salt to taste, 1 tsp ghee for tadka",
                "Fresh coriander leaves and lemon squeeze"
            ),
            instructions = listOf(
                NutritionStep(1, "Cook Dal & Lauki", "Pressure cook moong dal with diced bottle gourd, turmeric, and 2 cups water for 2 whistles until soft."),
                NutritionStep(2, "Temper", "Heat 1 tsp ghee, add cumin seeds, ginger, green chili, and pour into simmering dal."),
                NutritionStep(3, "Serve", "Garnish with fresh coriander and serve warm with 2 soft phulkas.")
            ),
            substitutionsText = "Can use ridge gourd (turai) or yellow pumpkin instead of bottle gourd."
        ),

        // ── WESTERN / MEDITERRANEAN OPTIONS (If user prefers Western/Continental) ──
        NutritionMealItem(
            id = 501,
            mealKey = "warm_oatmeal_berries",
            category = "BREAKFAST",
            title = "Warm Oatmeal Bowl with Stewed Berries & Seeds",
            description = "Slow-simmered whole rolled oats served warm with stewed berries, pumpkin seeds, and a sprinkle of ground cinnamon for sustained morning satiety.",
            ingredientsSummary = "¾ cup rolled oats, ½ cup stewed berries, 1 tbsp pumpkin seeds",
            nutritionHighlight = "Heart-healthy beta-glucan · about 320 kcal",
            kcal = "320",
            protein = "10 g",
            fiber = "8 g",
            tags = listOf("Continental", "Vegetarian", "No eggs", "Peanut-free", "15 min"),
            ingredients = listOf(
                "¾ cup whole rolled oats - simmered in water or plant milk",
                "½ cup mixed berries (blueberries or strawberries) - gently warmed",
                "1 tbsp roasted pumpkin & sunflower seeds",
                "¼ tsp ground cinnamon"
            ),
            instructions = listOf(
                NutritionStep(1, "Simmer Oats", "Cook rolled oats in 1.5 cups water or milk on medium-low for 5 minutes until creamy."),
                NutritionStep(2, "Top & Serve", "Transfer to bowl, top with stewed berries and crunchy seeds, dust with cinnamon.")
            ),
            substitutionsText = "Can use sliced banana or stewed apples."
        ),

        NutritionMealItem(
            id = 502,
            mealKey = "med_chickpea_bowl",
            category = "LUNCH",
            title = "Mediterranean Quinoa & Chickpea Bowl",
            description = "A vibrant bowl of cooked brown rice or quinoa, seasoned boiled chickpeas, diced cucumbers, cherry tomatoes, and olive oil lemon dressing.",
            ingredientsSummary = "1 cup chickpeas & quinoa, diced cucumber, tomatoes, olive oil dressing",
            nutritionHighlight = "Plant protein + polyphenols · about 460 kcal",
            kcal = "460",
            protein = "16 g",
            fiber = "11 g",
            tags = listOf("Mediterranean", "Vegetarian", "No eggs", "Peanut-free", "20 min"),
            ingredients = listOf(
                "1 cup cooked brown rice or quinoa",
                "¾ cup boiled chickpeas - tossed with oregano and lemon",
                "½ cup diced cucumber and cherry tomatoes",
                "1 tbsp extra-virgin olive oil and lemon juice dressing"
            ),
            instructions = listOf(
                NutritionStep(1, "Assemble Base", "Place warm grains in bowl."),
                NutritionStep(2, "Layer & Dress", "Add chickpeas and fresh vegetables. Drizzle with olive oil and lemon.")
            ),
            substitutionsText = "Can add crumbled feta cheese if dairy is permitted."
        ),

        NutritionMealItem(
            id = 503,
            mealKey = "apple_sunflower_seeds",
            category = "SNACK",
            title = "Sliced Crisp Apple with Roasted Sunflower Seeds",
            description = "Crisp, tart apple slices served with crunchy roasted sunflower and pumpkin seeds for a quick mineral-rich snack.",
            ingredientsSummary = "1 crisp apple, 2 tbsp roasted sunflower seeds",
            nutritionHighlight = "Quick natural energy + vitamin E · about 170 kcal",
            kcal = "170",
            protein = "4 g",
            fiber = "5 g",
            tags = listOf("Continental", "Vegetarian", "No eggs", "Peanut-free", "5 min"),
            ingredients = listOf(
                "1 medium crisp red or green apple - sliced",
                "2 tbsp dry-roasted sunflower seeds"
            ),
            instructions = listOf(
                NutritionStep(1, "Slice & Serve", "Core and slice apple; arrange on plate and scatter roasted seeds on top.")
            ),
            substitutionsText = "Can use fresh pear or seasonal orange slices."
        ),

        NutritionMealItem(
            id = 504,
            mealKey = "lentil_vegetable_soup",
            category = "DINNER",
            title = "Hearty Lentil Vegetable Soup with Sourdough",
            description = "A warm, rustic stew of simmered brown lentils, diced carrots, celery, and tomatoes, served with a slice of whole-grain toasted bread.",
            ingredientsSummary = "1.5 cups hearty lentil soup, 1 slice toasted sourdough bread",
            nutritionHighlight = "High fiber & iron · about 380 kcal",
            kcal = "380",
            protein = "16 g",
            fiber = "12 g",
            tags = listOf("Continental", "Vegetarian", "No eggs", "Peanut-free", "25 min"),
            ingredients = listOf(
                "1.5 cups brown lentil and vegetable soup - simmered with thyme and bay leaf",
                "1 slice whole-wheat or sourdough toast - warm",
                "1 tsp olive oil - drizzled on top"
            ),
            instructions = listOf(
                NutritionStep(1, "Simmer Soup", "Simmer cooked lentils with diced carrots and celery for 15 minutes."),
                NutritionStep(2, "Toast & Serve", "Toast bread lightly. Ladle soup into a bowl and serve hot.")
            ),
            substitutionsText = "Can substitute lentils with cannellini beans or green split peas."
        )
    )

    // ─────────────────────────────────────────────────────────────
    // 3. RECOMMENDATION ENGINE (BALANCED 4-MEAL SELECTION)
    // ─────────────────────────────────────────────────────────────

    fun getRecommendedMeals(
        scenario: MenstrualHealthScenario = MenstrualHealthScenario.SCENARIO_A_GENERAL,
        cuisine: String = "Indian",
        isVegetarian: Boolean = true,
        allergies: List<String> = listOf("Peanuts"),
        restrictions: List<String> = listOf("No eggs"),
        disliked: List<String> = listOf("Mushrooms")
    ): List<NutritionMealItem> {
        val isIndian = cuisine.contains("Indian", ignoreCase = true) || cuisine.isBlank()
        val hasPeanutAllergy = allergies.any { it.contains("peanut", ignoreCase = true) }
        val isEggRestricted = restrictions.any { it.contains("egg", ignoreCase = true) }
        val dislikesMushroom = disliked.any { it.contains("mushroom", ignoreCase = true) }

        val filtered = fullMealsList.filter { meal ->
            // 1. Cuisine match
            val mealIsIndian = meal.tags.any { it.contains("Indian", ignoreCase = true) }
            val cuisineMatches = if (isIndian) mealIsIndian else !mealIsIndian

            // 2. Vegetarian check
            val isNonVegMeal = meal.tags.any { it.contains("Non-Vegetarian", ignoreCase = true) }
            val isVegMeal = meal.tags.any { it.contains("Vegetarian", ignoreCase = true) && !it.contains("Non-Vegetarian", ignoreCase = true) }
            if (isVegetarian && (isNonVegMeal || !isVegMeal)) return@filter false

            // 3. Egg restriction
            val hasEggs = meal.ingredients.any { it.contains("egg", ignoreCase = true) } ||
                    meal.title.contains("egg", ignoreCase = true)
            if (isEggRestricted && hasEggs) return@filter false

            // 4. Peanut allergy
            val hasPeanuts = meal.ingredients.any { it.contains("peanut", ignoreCase = true) } ||
                    meal.title.contains("peanut", ignoreCase = true) ||
                    meal.description.contains("peanut", ignoreCase = true)
            if (hasPeanutAllergy && hasPeanuts) return@filter false

            // 5. Disliked items
            if (dislikesMushroom && (meal.ingredients.any { it.contains("mushroom", ignoreCase = true) } || meal.title.contains("mushroom", ignoreCase = true))) {
                return@filter false
            }

            cuisineMatches
        }

        // Return balanced set with 1 of each category: BREAKFAST, LUNCH, SNACK, DINNER
        val categories = listOf("BREAKFAST", "LUNCH", "SNACK", "DINNER")
        val result = mutableListOf<NutritionMealItem>()

        for (cat in categories) {
            val candidateMeals = filtered.filter { it.category.equals(cat, ignoreCase = true) }

            // Priority rankings based on health scenario
            val ranked = when (scenario) {
                MenstrualHealthScenario.SCENARIO_B_IRREGULAR_OR_SYMPTOMS,
                MenstrualHealthScenario.SCENARIO_C_DIAGNOSED_PCOS -> {
                    // Prioritize low-GI, steady glucose, high plant protein, inositol & magnesium rich foods
                    candidateMeals.sortedByDescending { meal ->
                        var score = 0
                        val titleLower = meal.title.lowercase(Locale.ENGLISH)
                        val highlightLower = meal.nutritionHighlight.lowercase(Locale.ENGLISH)
                        val descLower = meal.description.lowercase(Locale.ENGLISH)

                        if (!isVegetarian && meal.tags.any { it.contains("Non-Vegetarian", ignoreCase = true) }) score += 100
                        if (titleLower.contains("besan") || titleLower.contains("chilla")) score += 50
                        if (titleLower.contains("paneer")) score += 45
                        if (titleLower.contains("sundal")) score += 45
                        if (titleLower.contains("khichdi") || titleLower.contains("moong dal")) score += 40
                        if (titleLower.contains("millet")) score += 35
                        if (titleLower.contains("chana")) score += 30
                        if (titleLower.contains("makhana")) score += 30
                        if (highlightLower.contains("low gi") || highlightLower.contains("glycemic")) score += 20
                        if (highlightLower.contains("protein") || highlightLower.contains("insulin")) score += 15
                        if (highlightLower.contains("fiber") || descLower.contains("fiber")) score += 10
                        score
                    }
                }
                MenstrualHealthScenario.SCENARIO_A_GENERAL,
                MenstrualHealthScenario.SCENARIO_D_AWARENESS -> {
                    // Prioritize general balanced variety, gentle digestion, iron replenishment, and wholesome energy
                    candidateMeals.sortedByDescending { meal ->
                        var score = 0
                        val titleLower = meal.title.lowercase(Locale.ENGLISH)
                        val highlightLower = meal.nutritionHighlight.lowercase(Locale.ENGLISH)

                        if (!isVegetarian && meal.tags.any { it.contains("Non-Vegetarian", ignoreCase = true) }) score += 100
                        if (titleLower.contains("idli")) score += 50
                        if (titleLower.contains("poha")) score += 45
                        if (titleLower.contains("dal tadka") || titleLower.contains("beans poriyal")) score += 50
                        if (titleLower.contains("sambar")) score += 45
                        if (titleLower.contains("chana") || titleLower.contains("sundal")) score += 50
                        if (titleLower.contains("fruit") || titleLower.contains("seeds")) score += 40
                        if (titleLower.contains("phulka") || titleLower.contains("palak")) score += 50
                        if (titleLower.contains("khichdi")) score += 45
                        if (highlightLower.contains("iron") || highlightLower.contains("digest")) score += 15
                        if (highlightLower.contains("vitamin") || highlightLower.contains("probiotic")) score += 10
                        score
                    }
                }
            }

            val matching = ranked.firstOrNull() ?: candidateMeals.firstOrNull() ?: fullMealsList.firstOrNull {
                it.category.equals(cat, ignoreCase = true) &&
                        (!isVegetarian || it.tags.any { t -> t.contains("Vegetarian", ignoreCase = true) })
            }
            if (matching != null && !result.any { it.id == matching.id }) {
                result.add(matching)
            }
        }

        return result
    }

    // Overload for positional callers: getRecommendedMeals(cuisine, isVegetarian, ...)
    fun getRecommendedMeals(
        cuisine: String,
        isVegetarian: Boolean = true,
        allergies: List<String> = listOf("Peanuts"),
        restrictions: List<String> = listOf("No eggs"),
        disliked: List<String> = listOf("Mushrooms")
    ): List<NutritionMealItem> {
        return getRecommendedMeals(
            scenario = MenstrualHealthScenario.SCENARIO_A_GENERAL,
            cuisine = cuisine,
            isVegetarian = isVegetarian,
            allergies = allergies,
            restrictions = restrictions,
            disliked = disliked
        )
    }

    // ─────────────────────────────────────────────────────────────
    // 4. RECOGNIZABLE CATEGORY-SPECIFIC MEAL ALTERNATIVES
    // ─────────────────────────────────────────────────────────────

    fun getCategoryMealAlternatives(
        category: String? = null,
        scenario: MenstrualHealthScenario = MenstrualHealthScenario.SCENARIO_A_GENERAL,
        cuisine: String = "Indian",
        isVegetarian: Boolean = true,
        allergies: List<String> = listOf("Peanuts"),
        restrictions: List<String> = listOf("No eggs"),
        currentMealTitle: String? = null
    ): List<FoodAlternativeItem> {
        val isIndian = cuisine.contains("Indian", ignoreCase = true) || cuisine.isBlank()
        val hasPeanutAllergy = allergies.any { it.contains("peanut", ignoreCase = true) }
        val isEggRestricted = restrictions.any { it.contains("egg", ignoreCase = true) }
        val targetCat = when {
            category == null || category.contains("All", ignoreCase = true) -> null
            category.contains("Break", ignoreCase = true) -> "BREAKFAST"
            category.contains("Lunch", ignoreCase = true) -> "LUNCH"
            category.contains("Snack", ignoreCase = true) -> "SNACK"
            category.contains("Dinner", ignoreCase = true) -> "DINNER"
            else -> category.trim().uppercase(Locale.ENGLISH)
        }

        val cleanCurrent = currentMealTitle?.trim()?.lowercase(Locale.ENGLISH) ?: ""

        // Filter meals from fullMealsList
        val matchingMeals = fullMealsList.filter { meal ->
            // Match category if specified
            if (targetCat != null && !meal.category.equals(targetCat, ignoreCase = true)) {
                return@filter false
            }

            // Exclude current meal title so user sees new choices
            if (cleanCurrent.isNotBlank() && meal.title.lowercase(Locale.ENGLISH).contains(cleanCurrent)) {
                return@filter false
            }

            // Cuisine match
            val mealIsIndian = meal.tags.any { it.contains("Indian", ignoreCase = true) }
            val cuisineMatches = if (isIndian) mealIsIndian else !mealIsIndian
            if (!cuisineMatches) return@filter false

            // Vegetarian check
            val isNonVegMeal = meal.tags.any { it.contains("Non-Vegetarian", ignoreCase = true) }
            val isVegMeal = meal.tags.any { it.contains("Vegetarian", ignoreCase = true) && !it.contains("Non-Vegetarian", ignoreCase = true) }
            if (isVegetarian && (isNonVegMeal || !isVegMeal)) return@filter false

            // Egg restriction
            val hasEggs = meal.ingredients.any { it.contains("egg", ignoreCase = true) } ||
                    meal.title.contains("egg", ignoreCase = true)
            if (isEggRestricted && hasEggs) return@filter false

            // Peanut allergy
            val hasPeanuts = meal.ingredients.any { it.contains("peanut", ignoreCase = true) } ||
                    meal.title.contains("peanut", ignoreCase = true)
            if (hasPeanutAllergy && hasPeanuts) return@filter false

            true
        }

        // Rank alternatives according to the scenario
        val sortedMeals = when (scenario) {
            MenstrualHealthScenario.SCENARIO_B_IRREGULAR_OR_SYMPTOMS,
            MenstrualHealthScenario.SCENARIO_C_DIAGNOSED_PCOS -> {
                matchingMeals.sortedByDescending { meal ->
                    var score = 0
                    val titleLower = meal.title.lowercase(Locale.ENGLISH)
                    val highlightLower = meal.nutritionHighlight.lowercase(Locale.ENGLISH)
                    if (titleLower.contains("besan") || titleLower.contains("chilla")) score += 30
                    if (titleLower.contains("paneer") || titleLower.contains("chana")) score += 25
                    if (titleLower.contains("sundal") || titleLower.contains("makhana")) score += 25
                    if (titleLower.contains("millet") || titleLower.contains("khichdi")) score += 20
                    if (highlightLower.contains("low gi") || highlightLower.contains("glycemic")) score += 15
                    if (highlightLower.contains("protein") || highlightLower.contains("insulin")) score += 10
                    score
                }
            }
            MenstrualHealthScenario.SCENARIO_A_GENERAL,
            MenstrualHealthScenario.SCENARIO_D_AWARENESS -> {
                matchingMeals.sortedByDescending { meal ->
                    var score = 0
                    val titleLower = meal.title.lowercase(Locale.ENGLISH)
                    val highlightLower = meal.nutritionHighlight.lowercase(Locale.ENGLISH)
                    if (titleLower.contains("poha") || titleLower.contains("idli")) score += 30
                    if (titleLower.contains("sambar") || titleLower.contains("palak")) score += 25
                    if (titleLower.contains("fruit") || titleLower.contains("seeds")) score += 25
                    if (highlightLower.contains("iron") || highlightLower.contains("digest")) score += 15
                    score
                }
            }
        }

        // Map to FoodAlternativeItem
        return sortedMeals.mapIndexed { index, meal ->
            val insteadLabel = if (!currentMealTitle.isNullOrBlank()) {
                "REPLACE ${meal.category.uppercase()}: $currentMealTitle"
            } else {
                "ALTERNATIVE FOR ${meal.category.uppercase()}"
            }

            FoodAlternativeItem(
                id = "alt_meal_${meal.id}",
                insteadOf = insteadLabel,
                title = meal.title,
                subtitle = meal.nutritionHighlight,
                description = meal.description,
                tags = meal.tags,
                isSelected = (index == 0),
                iconRes = getFoodImageRes(meal.title),
                prepTime = meal.tags.firstOrNull { it.contains("min") } ?: "15-20 min",
                mealCategory = meal.category,
                ingredientsSummary = meal.ingredientsSummary
            )
        }
    }

    fun getCategoryMealAlternatives(
        category: String? = null,
        cuisine: String = "Indian",
        isVegetarian: Boolean = true,
        allergies: List<String> = listOf("Peanuts"),
        restrictions: List<String> = listOf("No eggs"),
        currentMealTitle: String? = null
    ): List<FoodAlternativeItem> = getCategoryMealAlternatives(
        category = category,
        scenario = MenstrualHealthScenario.SCENARIO_A_GENERAL,
        cuisine = cuisine,
        isVegetarian = isVegetarian,
        allergies = allergies,
        restrictions = restrictions,
        currentMealTitle = currentMealTitle
    )

    fun getFoodAlternatives(
        cuisine: String = "Indian",
        category: String? = null,
        allergies: List<String> = listOf("Peanuts"),
        restrictions: List<String> = listOf("No eggs")
    ): List<FoodAlternativeItem> {
        return getCategoryMealAlternatives(
            category = category,
            cuisine = cuisine,
            isVegetarian = true,
            allergies = allergies,
            restrictions = restrictions
        )
    }

    // ─────────────────────────────────────────────────────────────
    // 5. MEAL DETAILS & STRUCTURED INGREDIENTS
    // ─────────────────────────────────────────────────────────────

    fun getMealDetails(title: String, cuisine: String = "Indian", isVegetarian: Boolean = true): NutritionMealItem {
        val cleanTitle = title.trim().lowercase(Locale.ENGLISH)
        return fullMealsList.firstOrNull {
            val itemTitle = it.title.lowercase(Locale.ENGLISH)
            itemTitle == cleanTitle ||
                    itemTitle.contains(cleanTitle) ||
                    cleanTitle.contains(itemTitle) ||
                    ("poha" in cleanTitle && "poha" in itemTitle) ||
                    ("besan" in cleanTitle && "besan" in itemTitle) ||
                    ("chilla" in cleanTitle && "chilla" in itemTitle) ||
                    ("spinach" in cleanTitle && "lentil" in cleanTitle && "spinach" in itemTitle) ||
                    ("lentil" in cleanTitle && "lentil" in itemTitle) ||
                    ("idli" in cleanTitle && "idli" in itemTitle) ||
                    ("dosa" in cleanTitle && "dosa" in itemTitle) ||
                    ("upma" in cleanTitle && "upma" in itemTitle) ||
                    ("paneer" in cleanTitle && "paneer" in itemTitle) ||
                    ("sundal" in cleanTitle && "sundal" in itemTitle) ||
                    ("chicken" in cleanTitle && "chicken" in itemTitle) ||
                    ("egg" in cleanTitle && "egg" in itemTitle) ||
                    ("fish" in cleanTitle && "fish" in itemTitle) ||
                    ("khichdi" in cleanTitle && "khichdi" in itemTitle) ||
                    ("curd" in cleanTitle && "curd" in itemTitle)
        } ?: getRecommendedMeals(cuisine, isVegetarian).firstOrNull() ?: fullMealsList.first()
    }

    fun getFoodPhotoRes(title: String): Int =
        com.simats.enhancedcyclecareai.domain.media.MediaCatalog.forMeal(title).photoRes

    fun getFoodImageRes(title: String): Int {
        val lower = title.lowercase(Locale.ENGLISH)
        return when {
            "ragi" in lower && ("koozh" in lower || "porridge" in lower) -> R.drawable.ic_food_ragi_koozh
            "kambu" in lower || "pearl millet" in lower || "கம்பு" in lower -> R.drawable.ic_food_kambu_dosai
            "pesarattu" in lower || "பெசரட்டு" in lower -> R.drawable.ic_food_pesarattu
            "pongal" in lower || "thinai" in lower || "பொங்கல்" in lower -> R.drawable.ic_food_millet_pongal
            "adai" in lower || "avial" in lower || "அடை" in lower -> R.drawable.ic_food_adai_avial
            "thepla" in lower || "methi" in lower || "தேப்லா" in lower -> R.drawable.ic_food_methi_thepla
            "keerai" in lower || "kootu" in lower || "கீரை" in lower -> R.drawable.ic_food_keerai_kootu
            "kollu" in lower || "rasam" in lower || "கொள்ளு" in lower -> R.drawable.ic_food_kollu_rasam
            "chana" in lower || "kurma" in lower || "கொண்டைக்கடலை" in lower -> R.drawable.ic_food_vegetable_kurma
            "makhana" in lower || "neer mor" in lower || "chaas" in lower || "மக்கானா" in lower -> R.drawable.ic_food_roasted_makhana
            "sprout" in lower || "pomegranate" in lower || "முளை" in lower -> R.drawable.ic_food_sprouts_salad
            "fish" in lower || "meen" in lower || "மீன்" in lower -> R.drawable.ic_food_fish_curry
            "poha" in lower -> R.drawable.ic_food_poha
            "besan" in lower || "chilla" in lower || "கடலை மாவு" in lower -> R.drawable.ic_food_besan_chilla
            "idli" in lower || "இட்லி" in lower -> R.drawable.ic_food_idli_sambar
            "dosa" in lower || "dosai" in lower || "தோசை" in lower -> R.drawable.ic_food_dosa
            "upma" in lower || "உப்புமா" in lower -> R.drawable.ic_food_upma
            "khichdi" in lower || "கிச்சடி" in lower -> R.drawable.ic_food_khichdi
            "curd rice" in lower || "raita" in lower || "பச்சடி" in lower -> R.drawable.ic_food_curd_rice
            "oat" in lower || "porridge" in lower -> R.drawable.ic_food_oats_bowl
            "paneer" in lower || "பன்னீர்" in lower -> R.drawable.ic_food_paneer
            "sundal" in lower || "சுண்டல்" in lower -> R.drawable.ic_food_sundal
            "chicken" in lower || "சிக்கன்" in lower -> R.drawable.ic_food_chicken_curry
            "egg" in lower || "bhurji" in lower || "முட்டை" in lower -> R.drawable.ic_food_egg_bhurji
            ("dal" in lower && "rice" in lower) || ("sambar" in lower && "rice" in lower) -> R.drawable.ic_food_dal_rice
            "fruit" in lower || "chaat" in lower || "guava" in lower || "sweet potato" in lower || "cucumber" in lower -> R.drawable.ic_food_fruit_snack
            "spinach" in lower || ("lentil" in lower && "bowl" in lower) -> R.drawable.ic_food_lentil_spinach
            "chapati" in lower || "roti" in lower || "phulka" in lower || "சப்பாத்தி" in lower -> R.drawable.ic_food_dal_rice
            else -> R.drawable.ic_food_generic_meal
        }
    }

    fun getIngredientIconRes(ingredientText: String): Int {
        val lower = ingredientText.lowercase(Locale.ENGLISH)
        return when {
            "spinach" in lower || "palak" in lower || "green" in lower || "kale" in lower || "methi" in lower || "coriander" in lower || "cilantro" in lower -> R.drawable.ic_ing_spinach
            "poha" in lower || "rice" in lower || "grain" in lower || "oat" in lower || "quinoa" in lower || ("flour" in lower && "besan" !in lower) -> R.drawable.ic_ing_rice
            "besan" in lower || "chickpea flour" in lower || "gram flour" in lower -> R.drawable.ic_ing_besan
            "dal" in lower || "lentil" in lower || "moong" in lower || "toor" in lower || "chana" in lower || "legume" in lower || "chickpea" in lower -> R.drawable.ic_ing_lentil
            "pea" in lower || "carrot" in lower || "potato" in lower || "tomato" in lower || "bean" in lower || "vegetable" in lower || "onion" in lower || "cucumber" in lower -> R.drawable.ic_ing_veggies
            "mustard" in lower || "cumin" in lower || "turmeric" in lower || "spice" in lower || "hing" in lower || "pepper" in lower || "chili" in lower || "ajwain" in lower || "asafoetida" in lower -> R.drawable.ic_ing_spices
            "ghee" in lower || "oil" in lower || "fat" in lower -> R.drawable.ic_ing_oil_ghee
            "curd" in lower || "dahi" in lower || "yogurt" in lower || "milk" in lower || "cheese" in lower || "paneer" in lower -> R.drawable.ic_ing_curd
            "lemon" in lower || "lime" in lower || "citrus" in lower || "tamarind" in lower -> R.drawable.ic_ing_lemon
            else -> R.drawable.ic_ing_default
        }
    }

    fun getStructuredIngredients(rawIngredients: List<String>): List<StructuredIngredient> {
        return rawIngredients.map { raw ->
            val parts = raw.split(" - ", limit = 2)
            val name = parts[0].trim()
            val note = if (parts.size > 1) parts[1].trim() else ""
            val icon = getIngredientIconRes(raw)
            StructuredIngredient(name = name, quantity = note, iconRes = icon)
        }
    }
}
