package com.simats.enhancedcyclecareai.domain.nutrition

import com.simats.enhancedcyclecareai.R
import com.simats.enhancedcyclecareai.data.model.NutritionMealItem
import com.simats.enhancedcyclecareai.data.model.NutritionStep
import java.util.Locale

data class PcosIngredientItem(
    val nameEn: String,
    val nameTa: String,
    val quantityEn: String,
    val quantityTa: String,
    val iconRes: Int
)

data class PcosPrepStep(
    val stepNumber: Int,
    val titleEn: String,
    val titleTa: String,
    val instructionEn: String,
    val instructionTa: String
)

data class PcosMealRecipe(
    val id: Int,
    val mealKey: String,
    val category: String, // BREAKFAST, LUNCH, SNACK, DINNER
    val titleEn: String,
    val titleTa: String,
    val summaryEn: String,
    val summaryTa: String,
    val prepTimeMinutes: Int,
    val calories: Int,
    val proteinGrams: Int,
    val fiberGrams: Int,
    val balanceNoteEn: String,
    val balanceNoteTa: String,
    val whyHelpfulEn: String,
    val whyHelpfulTa: String,
    val imageRes: Int,
    val isVegetarian: Boolean = true,
    val containsDairy: Boolean = false,
    val containsEgg: Boolean = false,
    val containsFish: Boolean = false,
    val containsChicken: Boolean = false,
    val containsGluten: Boolean = false,
    val containsNuts: Boolean = false,
    val containsSoy: Boolean = false,
    val ingredients: List<PcosIngredientItem>,
    val steps: List<PcosPrepStep>,
    val suitableAlternativeKeys: List<String> = emptyList()
) {
    fun displayTitle(lang: String): String = if (lang == "ta") titleTa else titleEn
    fun displaySummary(lang: String): String = if (lang == "ta") summaryTa else summaryEn
    fun displayBalanceNote(lang: String): String = if (lang == "ta") balanceNoteTa else balanceNoteEn
    fun displayWhyHelpful(lang: String): String = if (lang == "ta") whyHelpfulTa else whyHelpfulEn
    fun secondaryTitle(lang: String): String = if (lang == "ta") titleEn else titleTa
    fun resolvedPhotoRes(): Int = com.simats.enhancedcyclecareai.domain.media.MediaCatalog.forMeal(titleEn).photoRes
    fun resolvedMediaAsset(): com.simats.enhancedcyclecareai.domain.media.MediaAsset =
        com.simats.enhancedcyclecareai.domain.media.MediaCatalog.forMeal(titleEn)
}

data class PcosDayPlan(
    val dayNumber: Int,
    val dayLabelEn: String,
    val dayLabelTa: String,
    val themeEn: String,
    val themeTa: String,
    val breakfast: PcosMealRecipe,
    val lunch: PcosMealRecipe,
    val snack: PcosMealRecipe,
    val dinner: PcosMealRecipe
) {
    fun getMealForSlot(category: String): PcosMealRecipe = when (category.uppercase(Locale.ENGLISH)) {
        "BREAKFAST" -> breakfast
        "LUNCH" -> lunch
        "SNACK" -> snack
        else -> dinner
    }
}

data class PcosEducationCard(
    val id: String,
    val badgeEn: String,
    val badgeTa: String,
    val titleEn: String,
    val titleTa: String,
    val summaryEn: String,
    val summaryTa: String,
    val actionTipEn: String,
    val actionTipTa: String
)

object PcosNutritionCatalog {

    val nutritionEducationCards: List<PcosEducationCard> = listOf(
        PcosEducationCard(
            id = "balanced_plate",
            badgeEn = "PLATE BALANCE",
            badgeTa = "சமச்சீர் தட்டு",
            titleEn = "Build a Balanced PCOS Plate",
            titleTa = "சமச்சீரான PCOS உணவுத் தட்டை அமைத்தல்",
            summaryEn = "Aim for half your plate with non-starchy vegetables (poriyal, kootu, salad), a quarter with protein (dal, sundal, paneer, egg, or fish), and a quarter with whole grains or millets.",
            summaryTa = "உங்கள் தட்டில் பாதி பகுதியை கீரை, பொரியல் போன்ற காய்கறிகளுக்கும், கால் பகுதியை பருப்பு, சுண்டல், முட்டை போன்ற புரதத்திற்கும், கால் பகுதியை சிறுதானியம் அல்லது கைக்குத்தல் அரிசிக்கும் ஒதுக்கலாம்.",
            actionTipEn = "Pair every grain portion with a protein side to support steadier daily energy.",
            actionTipTa = "தானிய உணவுடன் எப்போதும் ஒரு புரத உணவைச் சேர்த்து சாப்பிடுங்கள்."
        ),
        PcosEducationCard(
            id = "fiber_focus",
            badgeEn = "FIBER RICH",
            badgeTa = "நார்ச்சத்து",
            titleEn = "Why Dietary Fiber Helps",
            titleTa = "நார்ச்சத்து ஏன் உதவுகிறது",
            summaryEn = "Fiber from whole millets, pulses with skin (moong, horsegram, black-eyed peas), and vegetables slows digestion and promotes comfortable fullness between meals.",
            summaryTa = "கேழ்வரகு, கம்பு, தினை, தோலுடன் கூடிய பயறு வகைகள் மற்றும் காய்கறிகளில் உள்ள நார்ச்சத்து செரிமானத்தை மெதுவாக்கி நீண்ட நேரம் பசியின்றி இருக்க உதவுகிறது.",
            actionTipEn = "Keep skins on apples/guavas when safe, and add a spoon of flax or pumpkin seeds.",
            actionTipTa = "பழங்கள் மற்றும் காய்கறிகளுடன் சிறிது விதைகள் அல்லது சுண்டல் சேர்க்கலாம்."
        ),
        PcosEducationCard(
            id = "protein_anchor",
            badgeEn = "STEADY PROTEIN",
            badgeTa = "புரத ஆதாரம்",
            titleEn = "Include Protein in Every Meal",
            titleTa = "ஒவ்வொரு உணவிலும் புரதம் சேர்த்தல்",
            summaryEn = "Including dal, sambar, curd, paneer, roasted chana, sundal, eggs, or fish helps curb sudden evening cravings and supports muscle maintenance alongside exercise.",
            summaryTa = "பருப்பு, சாம்பார், தயிர், பன்னீர், சுண்டல், முட்டை அல்லது மீன் போன்ற புரதம் மாலை நேரப் பசியைக் குறைத்து உடலுக்கு வலு சேர்க்கும்.",
            actionTipEn = "Try starting breakfast with Pesarattu, Adai, Besan Chilla, or Egg Bhurji instead of plain refined flour.",
            actionTipTa = "காலை உணவில் பெசரட்டு, அடை, கடலை மாவு தோசை அல்லது முட்டை சேர்த்துக்கொள்ளலாம்."
        ),
        PcosEducationCard(
            id = "leafy_non_starchy",
            badgeEn = "GREENS & VEGGIES",
            badgeTa = "கீரை & காய்கறிகள்",
            titleEn = "Leafy Greens & Non-Starchy Vegetables",
            titleTa = "கீரை வகைகள் மற்றும் நார்ச்சத்து காய்கறிகள்",
            summaryEn = "Murungai keerai, arai keerai, palak, bottle gourd, snake gourd, okra, and beans add micronutrients and volume without heavy calories.",
            summaryTa = "முருங்கைக்கீரை, பாலக்கீரை, சுரைக்காய், புடலங்காய், வெண்டைக்காய் மற்றும் பீன்ஸ் ஆகியவை குறைந்த கலோரியில் அதிக சத்துக்களைத் தருகின்றன.",
            actionTipEn = "Cook poriyal with light steaming, minimal oil, and fresh grated coconut.",
            actionTipTa = "காய்கறிகளை குறைந்த எண்ணெயில் ஆவியில் வேகவைத்து தேங்காய் துருவலுடன் சமைக்கவும்."
        ),
        PcosEducationCard(
            id = "millets_whole_grains",
            badgeEn = "WHOLE GRAINS",
            badgeTa = "சிறுதானியங்கள்",
            titleEn = "Traditional Millets & Whole Grains",
            titleTa = "பாரம்பரிய சிறுதானியங்கள் & முழு தானியங்கள்",
            summaryEn = "Rotating Ragi (finger millet), Kambu (pearl millet), Thinai (foxtail millet), Varagu (kodo millet), oats, and hand-pounded rice gives varied minerals and gentler energy release.",
            summaryTa = "கேழ்வரகு, கம்பு, தினை, வரகு, ஓட்ஸ் மற்றும் கைக்குத்தல் அரிசியை மாற்றி மாற்றி சாப்பிடுவது சீரான ஆற்றலைத் தரும்.",
            actionTipEn = "Soak whole millets 4–6 hours before cooking for easier digestion.",
            actionTipTa = "சிறுதானியங்களை சமைக்கும் முன் 4–6 மணி நேரம் ஊறவைத்தால் எளிதில் செரிமானமாகும்."
        ),
        PcosEducationCard(
            id = "meal_consistency",
            badgeEn = "ROUTINE TIMING",
            badgeTa = "சீரான உணவு நேரம்",
            titleEn = "Consistent Meal Timing",
            titleTa = "ஒழுங்கான நேரத்தில் உணவு உண்பது",
            summaryEn = "Eating breakfast, lunch, a modest afternoon snack, and a lighter early dinner around consistent hours helps avoid late-night hunger spikes.",
            summaryTa = "காலை, மதியம், மாலை சிற்றுண்டி மற்றும் இரவு உணவை சரியான நேரத்தில் எடுத்துக்கொள்வது திடீர் பசியையும் இரவு அதிகம் சாப்பிடுவதையும் தவிர்க்க உதவும்.",
            actionTipEn = "Keep dinner light and aim to finish 2–3 hours before sleep when practical.",
            actionTipTa = "இரவு உணவை எளிமையாகவும் தூங்குவதற்கு 2–3 மணி நேரம் முன்பாகவும் முடிப்பது நல்லது."
        ),
        PcosEducationCard(
            id = "hydration_support",
            badgeEn = "HYDRATION",
            badgeTa = "நீர்ச்சத்து",
            titleEn = "Stay Hydrated All Day",
            titleTa = "நாள் முழுவதும் போதிய நீர்ச்சத்து",
            summaryEn = "Water, spiced buttermilk (Neer Mor), jeera water, and warm rasam support digestion, especially when eating higher-fiber millet and legume dishes.",
            summaryTa = "தண்ணீர், மசாலா மோர் (நீர் மோர்), சீரகத் தண்ணீர் மற்றும் ரசம் ஆகியவை நார்ச்சத்து உணவுகள் எளிதில் செரிக்க உதவும்.",
            actionTipEn = "Choose plain water or buttermilk instead of packaged sweet beverages.",
            actionTipTa = "இனிப்பு பானங்களுக்கு பதிலாக தண்ணீர் அல்லது நீர்மோர் குடிக்கலாம்."
        ),
        PcosEducationCard(
            id = "weekly_variety",
            badgeEn = "LOCAL VARIETY",
            badgeTa = "வாராந்திர பன்முக உணவு",
            titleEn = "Rotate Ingredients Across the Week",
            titleTa = "வாரத்தில் வெவ்வேறு உணவுகளை மாற்றி உண்பது",
            summaryEn = "Using different grains, lentils, and vegetables across 7 days prevents food boredom and gives a broader mix of iron, magnesium, and B vitamins.",
            summaryTa = "7 நாட்களுக்கும் வெவ்வேறு தானியங்கள், பருப்புகள் மற்றும் காய்கறிகளைச் சேர்ப்பதால் சலிப்பின்றி பலவகை ஊட்டச்சத்துக்கள் கிடைக்கும்.",
            actionTipEn = "Use the Replace option when an ingredient isn't at home—consistency beats perfection.",
            actionTipTa = "வீட்டில் உள்ள பொருட்களுக்கு ஏற்ப 'Replace' வசதியைப் பயன்படுத்தி உணவை மாற்றலாம்."
        ),
        PcosEducationCard(
            id = "gentle_habits",
            badgeEn = "SUSTAINABLE HABITS",
            badgeTa = "நீடித்த பழக்கங்கள்",
            titleEn = "Avoid Extreme Crash Diets",
            titleTa = "கடுமையான உணவுக் கட்டுப்பாட்டைத் தவிர்த்தல்",
            summaryEn = "Skipping meals or cutting entire food groups often increases fatigue and cravings. Small, repeatable upgrades to familiar home-cooked meals are easier to keep long term.",
            summaryTa = "உணவைத் தவிர்ப்பது அல்லது கடுமையான டயட் இருப்பது சோர்வை அதிகரிக்கும். வீட்டு உணவில் சிறு ஆரோக்கிய மாற்றங்களைச் செய்வதே நீண்ட நாளுக்கு சிறந்தது.",
            actionTipEn = "Focus on adding vegetables, dal, or seeds rather than harsh restriction.",
            actionTipTa = "உணவைக் குறைப்பதை விட காய்கறிகள், பருப்பு மற்றும் விதைகளைச் சேர்ப்பதில் கவனம் செலுத்துங்கள்."
        ),
        PcosEducationCard(
            id = "supportive_disclaimer",
            badgeEn = "SUPPORTIVE CARE",
            badgeTa = "ஆதரவு பராமரிப்பு",
            titleEn = "Supportive Nutrition, Not a Medical Cure",
            titleTa = "ஆரோக்கிய ஆதரவு மட்டுமே, மருத்துவ சிகிச்சைக்கு மாற்று அல்ல",
            summaryEn = "Balanced PCOS-supportive eating can help daily energy, fullness, and overall wellness alongside exercise and sleep, but food does not cure PCOS or replace medical guidance.",
            summaryTa = "சமச்சீரான உணவு அன்றாட ஆற்றலுக்கும் நல்வாழ்விற்கும் உதவும்; ஆனால் உணவு PCOS-ஐ குணப்படுத்தாது மற்றும் மருத்துவரின் ஆலோசனைக்கு மாற்றாகாது.",
            actionTipEn = "Discuss individualized lab results, deficiencies, or symptoms with your healthcare provider.",
            actionTipTa = "உங்கள் மருத்துவரிடம் தனிப்பட்ட ஊட்டச்சத்து தேவைகளைக் கலந்து ஆலோசியுங்கள்."
        )
    )

    val allPcosRecipes: List<PcosMealRecipe> = listOf(
        // ── BREAKFAST (9 varied dishes) ──
        PcosMealRecipe(
            id = 5001,
            mealKey = "kambu_dosai_mint",
            category = "BREAKFAST",
            titleEn = "Kambu (Pearl Millet) Dosai with Mint Chutney",
            titleTa = "கம்பு தோசை மற்றும் புதினா சட்னி",
            summaryEn = "Crisp fermented pearl millet crepes paired with cooling mint-coriander chutney.",
            summaryTa = "சத்து நிறைந்த கம்பு மாவில் செய்த மொறுமொறுப்பான தோசை மற்றும் புதினா-கொத்தமல்லி சட்னி.",
            prepTimeMinutes = 15,
            calories = 310,
            proteinGrams = 11,
            fiberGrams = 7,
            balanceNoteEn = "Whole millet carbs + fermented lentil protein · moderate glycemic load",
            balanceNoteTa = "கம்பு நார்ச்சத்து + உளுந்து புரதம் · சமச்சீரான காலை உணவு",
            whyHelpfulEn = "Pearl millet provides magnesium and slow-digesting starch compared to refined rice-only batters.",
            whyHelpfulTa = "கம்பில் உள்ள மக்னீசியம் மற்றும் நார்ச்சத்து காலை முழுவதும் சீரான ஆற்றலைத் தரும்.",
            imageRes = R.drawable.ic_food_kambu_dosai,
            ingredients = listOf(
                PcosIngredientItem("Pearl millet (Kambu) & urad batter", "கம்பு மற்றும் உளுந்து மாவு", "1.5 ladles (fermented)", "1.5 கரண்டி (புளித்த மாவு)", R.drawable.ic_ing_rice),
                PcosIngredientItem("Fresh mint & coriander leaves", "புதினா மற்றும் கொத்தமல்லி இலை", "1 cup packed", "1 கப்", R.drawable.ic_ing_spinach),
                PcosIngredientItem("Roasted chana dal (Pottukadalai)", "பொட்டுக்கடலை", "2 tbsp", "2 மேசைக்கரண்டி", R.drawable.ic_ing_lentil),
                PcosIngredientItem("Small onion, ginger & green chili", "சின்ன வெங்காயம், இஞ்சி, பச்சை மிளகாய்", "1 small + 1 piece", "சிறிது", R.drawable.ic_ing_veggies),
                PcosIngredientItem("Cold-pressed sesame oil", "நல்லெண்ணெய்", "1 tsp", "1 தேக்கரண்டி", R.drawable.ic_ing_oil_ghee)
            ),
            steps = listOf(
                PcosPrepStep(1, "Grind Mint Chutney", "புதினா சட்னி அரைக்கவும்", "Blend fresh mint, coriander, roasted chana dal, green chili, ginger, salt, and water into a smooth chutney.", "புதினா, கொத்தமல்லி, பொட்டுக்கடலை, இஞ்சி, பச்சை மிளகாய் மற்றும் உப்பு சேர்த்து நன்கு அரைக்கவும்."),
                PcosPrepStep(2, "Heat Tawa", "தோசைக்கல்லை சூடாக்கவும்", "Heat a cast-iron tawa on medium flame and lightly brush with sesame oil.", "தோசைக்கல்லை மிதமான தீயில் சூடாக்கி சிறிது நல்லெண்ணெய் தடவவும்."),
                PcosPrepStep(3, "Spread & Roast", "தோசை ஊற்றி வேகவிடவும்", "Spread kambu-urad batter in thin circles, cook until edges lift cleanly and both sides are lightly crisp.", "கம்பு மாவை வட்டமாக பரப்பி, இருபுறமும் பொன்னிறமாக வேகவைத்து எடுக்கவும்."),
                PcosPrepStep(4, "Serve Fresh", "பரிமாறவும்", "Serve 2 crisp kambu dosais warm with a generous bowl of mint chutney.", "சூடான கம்பு தோசையை புதினா சட்னியுடன் பரிமாறவும்.")
            ),
            suitableAlternativeKeys = listOf("pesarattu_ginger", "ragi_idli_sambar", "adai_avial")
        ),
        PcosMealRecipe(
            id = 5002,
            mealKey = "pesarattu_ginger",
            category = "BREAKFAST",
            titleEn = "Green Moong Pesarattu with Ginger Chutney",
            titleTa = "பாசிப்பயறு பெசரட்டு & இஞ்சி சட்னி",
            summaryEn = "Protein-packed whole green moong dosa topped with finely chopped onions and cumin.",
            summaryTa = "முழு பாசிப்பயறில் தயாரான புரதச்சத்து மிகுந்த பெசரட்டு மற்றும் இஞ்சி சட்னி.",
            prepTimeMinutes = 15,
            calories = 320,
            proteinGrams = 15,
            fiberGrams = 9,
            balanceNoteEn = "Legume-first high protein & fiber · no refined rice flour needed",
            balanceNoteTa = "பாசிப்பயறு புரதம் & நார்ச்சத்து · அதிக புரத காலை உணவு",
            whyHelpfulEn = "Whole green moong delivers plant protein and soluble fiber to keep morning hunger steady.",
            whyHelpfulTa = "முழு பாசிப்பயறு அதிக புரதமும் நார்ச்சத்தும் தருவதால் பசியை நீண்ட நேரம் கட்டுப்படுத்தும்.",
            imageRes = R.drawable.ic_food_pesarattu,
            ingredients = listOf(
                PcosIngredientItem("Soaked whole green moong dal", "ஊறவைத்த முழு பாசிப்பயறு", "1 cup", "1 கப்", R.drawable.ic_ing_lentil),
                PcosIngredientItem("Fresh ginger & green chili", "இஞ்சி மற்றும் பச்சை மிளகாய்", "1 inch + 1 chili", "1 துண்டு + 1 மிளகாய்", R.drawable.ic_ing_spices),
                PcosIngredientItem("Finely chopped onion & coriander", "பொடியாக நறுக்கிய வெங்காயம் & கொத்தமல்லி", "3 tbsp", "3 மேசைக்கரண்டி", R.drawable.ic_ing_veggies),
                PcosIngredientItem("Cumin seeds", "சீரகம்", "½ tsp", "½ தேக்கரண்டி", R.drawable.ic_ing_spices),
                PcosIngredientItem("Sesame or groundnut oil", "சமையல் எண்ணெய்", "1 tsp", "1 தேக்கரண்டி", R.drawable.ic_ing_oil_ghee)
            ),
            steps = listOf(
                PcosPrepStep(1, "Grind Moong Batter", "பாசிப்பயறு அரைக்கவும்", "Blend soaked green moong, ginger, cumin, green chili, and salt into a smooth pouring batter.", "ஊறவைத்த பாசிப்பயறு, இஞ்சி, சீரகம், பச்சை மிளகாய் மற்றும் உப்பு சேர்த்து தோசை மாவு பதத்திற்கு அரைக்கவும்."),
                PcosPrepStep(2, "Spread on Tawa", "தோசைக்கல்லில் பரப்பவும்", "Pour a ladle of batter onto a hot griddle and spread evenly.", "சூடான தோசைக்கல்லில் மாவை மெலிதாக பரப்பவும்."),
                PcosPrepStep(3, "Add Onion Topping", "வெங்காயம் தூவவும்", "Sprinkle chopped onion and coriander, drizzle ½ tsp oil, and roast until crisp.", "நறுக்கிய வெங்காயம், கொத்தமல்லி தூவி, அரை தேக்கரண்டி எண்ணெய் விட்டு மொறுமொறுப்பாக வேகவிடவும்."),
                PcosPrepStep(4, "Serve with Chutney", "இஞ்சி சட்னியுடன் பரிமாறவும்", "Fold and serve warm with tangy ginger or tomato chutney.", "சூடான பெசரட்டை இஞ்சி சட்னியுடன் பரிமாறவும்.")
            ),
            suitableAlternativeKeys = listOf("kambu_dosai_mint", "besan_chilla_pcos", "oats_murungai_adai")
        ),
        PcosMealRecipe(
            id = 5003,
            mealKey = "ragi_idli_sambar",
            category = "BREAKFAST",
            titleEn = "Ragi Vegetable Idli with Drumstick Sambar",
            titleTa = "கேழ்வரகு காய்கறி இட்லி & முருங்கைக்காய் சாம்பார்",
            summaryEn = "Steamed finger-millet idlis flecked with carrots alongside warm lentil sambar.",
            summaryTa = "கேரட் கலந்த ஆவியில் வெந்த கேழ்வரகு இட்லி மற்றும் முருங்கைக்காய் சாம்பார்.",
            prepTimeMinutes = 20,
            calories = 330,
            proteinGrams = 12,
            fiberGrams = 8,
            balanceNoteEn = "Steamed millet + toor dal sambar · calcium & fiber rich",
            balanceNoteTa = "கேழ்வரகு கால்சியம் + பருப்பு சாம்பார்",
            whyHelpfulEn = "Steamed ragi offers natural calcium and fiber while sambar contributes legume protein.",
            whyHelpfulTa = "ஆவியில் வெந்த கேழ்வரகு எளிதில் செரிமானமாகி கால்சியம் மற்றும் நார்ச்சத்து தரும்.",
            imageRes = R.drawable.ic_food_idli_sambar,
            ingredients = listOf(
                PcosIngredientItem("Ragi & urad idli batter", "கேழ்வரகு இட்லி மாவு", "1.5 cups", "1.5 கப்", R.drawable.ic_ing_rice),
                PcosIngredientItem("Grated carrot & curry leaves", "துருவிய கேரட் & கறிவேப்பிலை", "3 tbsp", "3 மேசைக்கரண்டி", R.drawable.ic_ing_veggies),
                PcosIngredientItem("Cooked toor dal & drumstick sambar", "துவரம் பருப்பு முருங்கை சாம்பார்", "1 bowl", "1 கிண்ணம்", R.drawable.ic_ing_lentil),
                PcosIngredientItem("Mustard seeds & hing tempering", "கடுகு & பெருங்காயம்", "½ tsp", "½ தேக்கரண்டி", R.drawable.ic_ing_spices)
            ),
            steps = listOf(
                PcosPrepStep(1, "Mix Veggies", "காய்கறி கலக்கவும்", "Fold grated carrot, mustard tempering, and chopped curry leaves into the fermented ragi batter.", "புளித்த கேழ்வரகு மாவில் துருவிய கேரட், கடுகு தாளிப்பு மற்றும் கறிவேப்பிலை சேர்க்கவும்."),
                PcosPrepStep(2, "Steam Idlis", "இட்லி அவிக்கவும்", "Pour into greased moulds and steam on medium heat for 10–12 minutes until fluffy.", "இட்லி தட்டில் ஊற்றி 10–12 நிமிடம் ஆவியில் வேகவிடவும்."),
                PcosPrepStep(3, "Warm Sambar", "சாம்பார் தயார் செய்யவும்", "Simmer cooked toor dal with drumstick pieces, tomato, sambar powder, and tamarind extract.", "துவரம் பருப்புடன் முருங்கைக்காய், தக்காளி, சாம்பார் பொடி சேர்த்து கொதிக்கவிடவும்."),
                PcosPrepStep(4, "Serve Together", "பரிமாறவும்", "Serve 3 warm ragi idlis topped generously with drumstick sambar.", "சூடான 3 கேழ்வரகு இட்லிகளை முருங்கை சாம்பாருடன் பரிமாறவும்.")
            ),
            suitableAlternativeKeys = listOf("kambu_dosai_mint", "thinai_ven_pongal", "pesarattu_ginger")
        ),
        PcosMealRecipe(
            id = 5004,
            mealKey = "thinai_ven_pongal",
            category = "BREAKFAST",
            titleEn = "Thinai (Foxtail Millet) Pongal with Brinjals Kosthu",
            titleTa = "தினை வெண் பொங்கல் & கத்திரிக்காய் கொத்சு",
            summaryEn = "Comforting pepper-cumin foxtail millet and moong dal pongal paired with brinjal kosthu.",
            summaryTa = "மிளகு, சீரகம் தாளித்த தினை-பாசிப்பருப்பு பொங்கல் மற்றும் கத்திரிக்காய் கொத்சு.",
            prepTimeMinutes = 25,
            calories = 340,
            proteinGrams = 13,
            fiberGrams = 8,
            balanceNoteEn = "Foxtail millet + yellow moong dal · comforting and balanced",
            balanceNoteTa = "தினை சிறுதானியம் + பாசிப்பயறு பருப்பு",
            whyHelpfulEn = "Replacing raw white rice with foxtail millet preserves Tamil comfort taste with higher fiber.",
            whyHelpfulTa = "அரிசிக்கு பதில் தினை பயன்படுத்துவதால் பாரம்பரிய சுவையுடன் கூடுதல் நார்ச்சத்து கிடைக்கும்.",
            imageRes = R.drawable.ic_food_millet_pongal,
            containsDairy = false,
            ingredients = listOf(
                PcosIngredientItem("Foxtail millet (Thinai)", "தினை அரிசி", "½ cup", "½ கப்", R.drawable.ic_ing_rice),
                PcosIngredientItem("Split yellow moong dal", "பாசிப்பருப்பு", "¼ cup", "¼ கப்", R.drawable.ic_ing_lentil),
                PcosIngredientItem("Crushed black pepper & cumin", "மிளகு மற்றும் சீரகம்", "1 tsp", "1 தேக்கரண்டி", R.drawable.ic_ing_spices),
                PcosIngredientItem("Brinjal, tomato & onion kosthu", "கத்திரிக்காய் கொத்சு", "¾ cup", "¾ கப்", R.drawable.ic_ing_veggies),
                PcosIngredientItem("Ghee or sesame oil", "நெய் அல்லது நல்லெண்ணெய்", "1 tsp", "1 தேக்கரண்டி", R.drawable.ic_ing_oil_ghee)
            ),
            steps = listOf(
                PcosPrepStep(1, "Rinse & Soak", "கழுவி ஊறவைக்கவும்", "Rinse foxtail millet and dry-roast moong dal lightly for aroma; soak for 20 minutes.", "தினையையும் வறுத்த பாசிப்பருப்பையும் கழுவி 20 நிமிடம் ஊறவைக்கவும்."),
                PcosPrepStep(2, "Pressure Cook", "குக்கரில் வேகவைக்கவும்", "Cook millet and dal with 3 cups water and salt for 3–4 whistles until soft.", "3 கப் தண்ணீர் மற்றும் உப்பு சேர்த்து 3–4 விசில் வரை வேகவிடவும்."),
                PcosPrepStep(3, "Prepare Tempering", "தாளிப்பு சேர்க்கவும்", "Temper cracked black pepper, cumin seeds, ginger, and curry leaves in 1 tsp ghee or oil and mix in.", "நெய்/எண்ணெயில் மிளகு, சீரகம், இஞ்சி, கறிவேப்பிலை தாளித்து பொங்கலில் கலக்கவும்."),
                PcosPrepStep(4, "Serve with Kosthu", "கொத்சுடன் பரிமாறவும்", "Serve hot alongside tangy brinjal-tomato kosthu.", "சூடான தினை பொங்கலை கத்திரிக்காய் கொத்சுடன் பரிமாறவும்.")
            ),
            suitableAlternativeKeys = listOf("ragi_idli_sambar", "savory_oats_upma", "pesarattu_ginger")
        ),
        PcosMealRecipe(
            id = 5005,
            mealKey = "methi_thepla_curd",
            category = "BREAKFAST",
            titleEn = "Methi Whole-Wheat Thepla with Curd",
            titleTa = "வெந்தயக்கீரை தேப்லா & தயிர்",
            summaryEn = "Soft fenugreek-leaf flatbreads lightly spiced with turmeric and ajwain, served with curd.",
            summaryTa = "மஞ்சள், ஓமம் சேர்த்த வெந்தயக்கீரை சப்பாத்தி மற்றும் புரதத் தயிர்.",
            prepTimeMinutes = 20,
            calories = 330,
            proteinGrams = 12,
            fiberGrams = 7,
            balanceNoteEn = "Whole-wheat + fresh fenugreek leaves + curd probiotic protein",
            balanceNoteTa = "கோதுமை + வெந்தயக்கீரை + தயிர்",
            whyHelpfulEn = "Fresh methi (fenugreek) leaves add iron and soluble fiber, balanced by cooling curd.",
            whyHelpfulTa = "வெந்தயக்கீரை இரும்புச்சத்து மற்றும் நார்ச்சத்து தருகிறது; தயிர் வயிற்றுக்கு இதமான புரதம் தரும்.",
            imageRes = R.drawable.ic_food_methi_thepla,
            containsDairy = true,
            containsGluten = true,
            ingredients = listOf(
                PcosIngredientItem("Whole-wheat flour & 1 tbsp besan", "கோதுமை மாவு & கடலை மாவு", "¾ cup + 1 tbsp", "¾ கப் + 1 மேசைக்கரண்டி", R.drawable.ic_ing_rice),
                PcosIngredientItem("Fresh chopped methi (fenugreek) leaves", "நறுக்கிய வெந்தயக்கீரை", "½ cup", "½ கப்", R.drawable.ic_ing_spinach),
                PcosIngredientItem("Turmeric, ajwain & cumin", "மஞ்சள் தூள், ஓமம், சீரகம்", "½ tsp total", "½ தேக்கரண்டி", R.drawable.ic_ing_spices),
                PcosIngredientItem("Fresh homemade curd", "தயிர்", "½ cup", "½ கப்", R.drawable.ic_ing_curd)
            ),
            steps = listOf(
                PcosPrepStep(1, "Knead Dough", "மாவு பிசையவும்", "Mix wheat flour, besan, chopped methi leaves, spices, and warm water into a soft dough.", "கோதுமை மாவு, கடலை மாவு, வெந்தயக்கீரை மற்றும் மசாலா சேர்த்து மென்மையாக பிசையவும்."),
                PcosPrepStep(2, "Roll Thinly", "தேப்லாவாக இடவும்", "Divide into 2–3 balls and roll out evenly into thin rounds.", "சிறு உருண்டைகளாக பிரித்து மெல்லிய சப்பாத்தியாக இடவும்."),
                PcosPrepStep(3, "Cook on Tawa", "தோசைக்கல்லில் சுடவும்", "Cook on a hot tawa brushing ½ tsp oil per thepla until golden spots appear.", "சூடான கல்லில் இருபுறமும் பொன்னிறமாக சுட்டு எடுக்கவும்."),
                PcosPrepStep(4, "Serve with Curd", "தயிருடன் பரிமாறவும்", "Serve warm with a bowl of plain or cumin-spiced curd.", "சூடான தேப்லாவை சீரகம் சேர்த்த தயிருடன் பரிமாறவும்.")
            ),
            suitableAlternativeKeys = listOf("pesarattu_ginger", "besan_chilla_pcos", "kambu_dosai_mint")
        ),
        PcosMealRecipe(
            id = 5006,
            mealKey = "oats_murungai_adai",
            category = "BREAKFAST",
            titleEn = "Oats & Murungai Keerai Lentil Adai",
            titleTa = "ஓட்ஸ் & முருங்கைக்கீரை பருப்பு அடை",
            summaryEn = "Savory pan-roasted lentil and rolled oats crepe enriched with drumstick leaves.",
            summaryTa = "முருங்கைக்கீரை, பருப்பு மற்றும் ஓட்ஸ் சேர்த்த சத்தான அடை தோசை.",
            prepTimeMinutes = 20,
            calories = 340,
            proteinGrams = 15,
            fiberGrams = 9,
            balanceNoteEn = "Mixed dals + rolled oats + drumstick leaves · iron & protein boost",
            balanceNoteTa = "கலவை பருப்பு + ஓட்ஸ் + முருங்கைக்கீரை",
            whyHelpfulEn = "Murungai keerai brings iron and antioxidants while mixed dals sustain steady energy.",
            whyHelpfulTa = "முருங்கைக்கீரையில் உள்ள இரும்புச்சத்தும் பருப்பு புரதமும் அன்றாட சுறுசுறுப்புக்கு உதவும்.",
            imageRes = R.drawable.ic_food_adai_avial,
            ingredients = listOf(
                PcosIngredientItem("Mixed chana, toor & moong dals (soaked)", "ஊறவைத்த கலவை பருப்பு", "½ cup", "½ கப்", R.drawable.ic_ing_lentil),
                PcosIngredientItem("Rolled oats", "ஓட்ஸ்", "¼ cup", "¼ கப்", R.drawable.ic_ing_rice),
                PcosIngredientItem("Fresh drumstick (Murungai) leaves", "முருங்கைக்கீரை", "½ cup", "½ கப்", R.drawable.ic_ing_spinach),
                PcosIngredientItem("Fennel seeds, dried red chili & hing", "சோம்பு, காய்ந்த மிளகாய், பெருங்காயம்", "1 tsp", "1 தேக்கரண்டி", R.drawable.ic_ing_spices)
            ),
            steps = listOf(
                PcosPrepStep(1, "Coarse Grind", "கரகரப்பாக அரைக்கவும்", "Blend soaked dals, oats, red chili, and fennel into a slightly coarse batter.", "ஊறவைத்த பருப்புகள், ஓட்ஸ், மிளகாய், சோம்பு சேர்த்து கரகரப்பாக அரைக்கவும்."),
                PcosPrepStep(2, "Fold Greens", "முருங்கைக்கீரை சேர்க்கவும்", "Stir fresh murungai keerai leaves, chopped shallots, and salt into the batter.", "மாவுடன் முருங்கைக்கீரை, சின்ன வெங்காயம், உப்பு சேர்த்து கலக்கவும்."),
                PcosPrepStep(3, "Cook Adai", "அடையாக ஊற்றவும்", "Spread thick crepes on medium heat with ½ tsp oil until golden crisp on both sides.", "மிதமான தீயில் சற்று தடிமனாக ஊற்றி இருபுறமும் பொன்னிறமாக வேகவிடவும்."),
                PcosPrepStep(4, "Serve Warm", "பரிமாறவும்", "Serve warm with mild onion chutney or warm sambar.", "சூடான அடையை வெங்காய சட்னியுடன் பரிமாறவும்.")
            ),
            suitableAlternativeKeys = listOf("pesarattu_ginger", "kambu_dosai_mint", "savory_oats_upma")
        ),
        PcosMealRecipe(
            id = 5007,
            mealKey = "savory_oats_upma",
            category = "BREAKFAST",
            titleEn = "Vegetable Oats & Roasted Chana Upma",
            titleTa = "காய்கறி ஓட்ஸ் & பொட்டுக்கடலை உப்புமா",
            summaryEn = "Warm savory oats tossed with beans, carrots, curry leaves, and crunchy peanuts-free seeds.",
            summaryTa = "கேரட், பீன்ஸ், கறிவேப்பிலை மற்றும் வறுத்த விதைகளுடன் கூடிய காய்கறி ஓட்ஸ் உப்புமா.",
            prepTimeMinutes = 15,
            calories = 295,
            proteinGrams = 10,
            fiberGrams = 8,
            balanceNoteEn = "Soluble beta-glucan fiber + steamed veggies + gentle spices",
            balanceNoteTa = "ஓட்ஸ் நார்ச்சத்து + காய்கறிகள்",
            whyHelpfulEn = "Quick 15-minute breakfast with soluble fiber and zero added sugar.",
            whyHelpfulTa = "15 நிமிடத்தில் தயாராகும் நார்ச்சத்து நிறைந்த, சர்க்கரை இல்லாத காலை உணவு.",
            imageRes = R.drawable.ic_food_upma,
            ingredients = listOf(
                PcosIngredientItem("Rolled oats (dry roasted)", "வறுத்த ஓட்ஸ்", "¾ cup", "¾ கப்", R.drawable.ic_ing_rice),
                PcosIngredientItem("Mixed diced beans, carrot & peas", "நறுக்கிய பீன்ஸ், கேரட் & பட்டாணி", "¾ cup", "¾ கப்", R.drawable.ic_ing_veggies),
                PcosIngredientItem("Mustard, urad dal & curry leaves", "கடுகு, உளுத்தம் பருப்பு, கறிவேப்பிலை", "1 tsp", "1 தேக்கரண்டி", R.drawable.ic_ing_spices),
                PcosIngredientItem("Roasted pumpkin seeds (optional crunch)", "வறுத்த பூசணி விதை", "1 tbsp", "1 மேசைக்கரண்டி", R.drawable.ic_ing_lentil)
            ),
            steps = listOf(
                PcosPrepStep(1, "Dry Roast Oats", "ஓட்ஸை வறுக்கவும்", "Dry roast rolled oats for 3 minutes until fragrant and set aside.", "ஓட்ஸை வாசனை வரும் வரை 3 நிமிடம் வறுத்து தனியே வைக்கவும்."),
                PcosPrepStep(2, "Sauté Veggies", "காய்கறிகளை வதக்கவும்", "Temper mustard seeds, urad dal, ginger, green chili, and curry leaves; sauté diced veggies 3 minutes.", "கடுகு, உளுந்து, இஞ்சி, கறிவேப்பிலை தாளித்து காய்கறிகளை 3 நிமிடம் வதக்கவும்."),
                PcosPrepStep(3, "Simmer Oats", "ஓட்ஸ் சேர்த்து வேகவிடவும்", "Pour 1.25 cups water, bring to boil, add roasted oats and cook 3 minutes until fluffy.", "1.25 கப் தண்ணீர் ஊற்றி கொதித்ததும் ஓட்ஸ் சேர்த்து 3 நிமிடம் வேகவிடவும்."),
                PcosPrepStep(4, "Garnish & Serve", "பரிமாறவும்", "Finish with lemon juice, coriander, and toasted pumpkin seeds.", "எலுமிச்சை சாறு, கொத்தமல்லி மற்றும் விதைகள் தூவி சூடாக பரிமாறவும்.")
            ),
            suitableAlternativeKeys = listOf("ragi_idli_sambar", "kambu_dosai_mint", "egg_bhurji_phulka")
        ),
        PcosMealRecipe(
            id = 5008,
            mealKey = "egg_bhurji_phulka",
            category = "BREAKFAST",
            titleEn = "Spinach Egg Bhurji with Whole-Wheat Phulka",
            titleTa = "கீரை முட்டை பொரியல் & கோதுமை சப்பாத்தி",
            summaryEn = "Soft spiced scrambled eggs folded with baby spinach and paired with two phulkas.",
            summaryTa = "பாலக்கீரை சேர்த்து செய்த சுவையான முட்டை பொரியல் மற்றும் 2 கோதுமை சப்பாத்தி.",
            prepTimeMinutes = 15,
            calories = 370,
            proteinGrams = 19,
            fiberGrams = 6,
            balanceNoteEn = "Complete egg protein + leafy greens + whole wheat",
            balanceNoteTa = "முட்டை புரதம் + கீரை + முழு கோதுமை",
            whyHelpfulEn = "High-satiety morning protein with iron-rich spinach for busy mornings.",
            whyHelpfulTa = "காலையில் நிறைந்த புரதமும் இரும்புச்சத்தும் தந்து சோர்வைக் குறைக்க உதவும்.",
            imageRes = R.drawable.ic_food_egg_bhurji,
            isVegetarian = false,
            containsEgg = true,
            containsGluten = true,
            ingredients = listOf(
                PcosIngredientItem("Whole eggs with turmeric", "முட்டை & மஞ்சள்", "2 whole eggs", "2 முட்டை", R.drawable.ic_ing_default),
                PcosIngredientItem("Chopped palak / baby spinach", "நறுக்கிய பாலக்கீரை", "½ cup", "½ கப்", R.drawable.ic_ing_spinach),
                PcosIngredientItem("Onion, tomato & green chili", "வெங்காயம், தக்காளி, பச்சை மிளகாய்", "1 small each", "தலா 1", R.drawable.ic_ing_veggies),
                PcosIngredientItem("Whole-wheat phulkas", "கோதுமை சப்பாத்தி", "2 soft phulkas", "2 சப்பாத்தி", R.drawable.ic_ing_rice)
            ),
            steps = listOf(
                PcosPrepStep(1, "Sauté Base", "வெங்காயம் வதக்கவும்", "Sauté onion, chili, and tomato in 1 tsp oil with turmeric and cumin.", "1 தேக்கரண்டி எண்ணெயில் வெங்காயம், தக்காளி, மஞ்சள் சேர்த்து வதக்கவும்."),
                PcosPrepStep(2, "Wilt Spinach", "கீரை சேர்க்கவும்", "Add chopped spinach and stir 1 minute until just wilted.", "பாலக்கீரை சேர்த்து 1 நிமிடம் வதக்கவும்."),
                PcosPrepStep(3, "Scramble Eggs", "முட்டை கிளறவும்", "Pour beaten eggs and stir softly over low heat until moist and fluffy.", "அடித்த முட்டையை ஊற்றி மென்மையான பொரியலாக கிளறி இறக்கவும்."),
                PcosPrepStep(4, "Serve with Phulkas", "சப்பாத்தியுடன் பரிமாறவும்", "Serve warm with 2 freshly puffed whole-wheat phulkas.", "சூடான 2 கோதுமை சப்பாத்திகளுடன் பரிமாறவும்.")
            ),
            suitableAlternativeKeys = listOf("pesarattu_ginger", "kambu_dosai_mint")
        ),

        // ── LUNCH (9 varied dishes) ──
        PcosMealRecipe(
            id = 5101,
            mealKey = "handpounded_keerai_kootu",
            category = "LUNCH",
            titleEn = "Hand-Pounded Rice with Keerai Kootu & Beans Poriyal",
            titleTa = "கைக்குத்தல் அரிசி சாதம், கீரை கூட்டு & பீன்ஸ் பொரியல்",
            summaryEn = "Classic Tamil balanced thali pairing unpolished rice with moong-spinach kootu and beans poriyal.",
            summaryTa = "பாசிப்பருப்பு-கீரை கூட்டு மற்றும் பீன்ஸ் பொரியலுடன் சமச்சீரான கைக்குத்தல் அரிசி மதிய உணவு.",
            prepTimeMinutes = 25,
            calories = 450,
            proteinGrams = 17,
            fiberGrams = 11,
            balanceNoteEn = "Measured grain portion + rich lentil kootu + half-plate vegetables",
            balanceNoteTa = "அளவான கைக்குத்தல் அரிசி + பருப்பு கூட்டு + காய்கறி பொரியல்",
            whyHelpfulEn = "Unpolished rice + dal + abundant keerai slows post-lunch drowsiness.",
            whyHelpfulTa = "கைக்குத்தல் அரிசி மற்றும் கீரை கூட்டு மதிய உணவிற்குப் பின் சோர்வின்றி இருக்க உதவும்.",
            imageRes = R.drawable.ic_food_keerai_kootu,
            ingredients = listOf(
                PcosIngredientItem("Cooked hand-pounded / brown rice", "வேகவைத்த கைக்குத்தல் அரிசி", "¾ cup", "¾ கப்", R.drawable.ic_ing_rice),
                PcosIngredientItem("Arai keerai / palak with moong dal", "அரைக்கீரை & பாசிப்பருப்பு கூட்டு", "1 cup", "1 கப்", R.drawable.ic_ing_spinach),
                PcosIngredientItem("French beans & carrot poriyal", "பீன்ஸ் கேரட் பொரியல்", "1 cup", "1 கப்", R.drawable.ic_ing_veggies),
                PcosIngredientItem("Grated coconut & cumin paste", "தேங்காய் & சீரக விழுது", "1.5 tbsp", "1.5 மேசைக்கரண்டி", R.drawable.ic_ing_spices)
            ),
            steps = listOf(
                PcosPrepStep(1, "Simmer Kootu Dal", "பருப்பு வேகவைக்கவும்", "Cook yellow moong dal with turmeric until soft; add chopped keerai and simmer 5 minutes.", "பாசிப்பருப்பை மஞ்சள் சேர்த்து வேகவைத்து, கீரை சேர்த்து 5 நிமிடம் சமைக்கவும்."),
                PcosPrepStep(2, "Finish Kootu", "கூட்டு தாளிக்கவும்", "Stir ground coconut-cumin paste and temper with mustard, urad dal, and curry leaves.", "தேங்காய்-சீரகம் சேர்த்து கடுகு, உளுந்து, கறிவேப்பிலை தாளித்துக் கொட்டவும்."),
                PcosPrepStep(3, "Steam Poriyal", "பொரியல் செய்யவும்", "Steam diced beans and carrots, then toss lightly with mustard tempering and coconut.", "பீன்ஸ், கேரட்டை ஆவியில் வேகவைத்து தாளித்து தேங்காய் சேர்க்கவும்."),
                PcosPrepStep(4, "Assemble Plate", "தட்டில் பரிமாறவும்", "Serve ¾ cup warm rice with plenty of keerai kootu and beans poriyal.", "சூடான கைக்குத்தல் சாதத்தை கீரை கூட்டு மற்றும் பொரியலுடன் பரிமாறவும்.")
            ),
            suitableAlternativeKeys = listOf("kollu_rasam_thoran", "varagu_sambar_poriyal", "chana_masala_phulka")
        ),
        PcosMealRecipe(
            id = 5102,
            mealKey = "kollu_rasam_thoran",
            category = "LUNCH",
            titleEn = "Kollu (Horsegram) Rasam Rice with Beetroot Thoran",
            titleTa = "கொள்ளு ரசம் சாதம் & பீட்ரூட் பொரியல்",
            summaryEn = "Peppery horsegram rasam served over brown rice alongside iron-rich beetroot coconut poriyal.",
            summaryTa = "மிளகு-பூண்டு மணக்கும் கொள்ளு ரசம் சாதம் மற்றும் சத்தான பீட்ரூட் பொரியல்.",
            prepTimeMinutes = 25,
            calories = 430,
            proteinGrams = 15,
            fiberGrams = 10,
            balanceNoteEn = "Horsegram legume protein + comforting spices + colorful roots",
            balanceNoteTa = "கொள்ளு புரதம் + பீட்ரூட் நார்ச்சத்து",
            whyHelpfulEn = "Horsegram (kollu) is high in protein and fiber and adds warmth and light digestion.",
            whyHelpfulTa = "கொள்ளு சிறந்த தாவரப் புரதத்தையும் நார்ச்சத்தையும் தந்து செரிமானத்திற்கு உதவுகிறது.",
            imageRes = R.drawable.ic_food_kollu_rasam,
            ingredients = listOf(
                PcosIngredientItem("Cooked horsegram (Kollu) & broth", "வேகவைத்த கொள்ளு & தண்ணீர்", "1 cup", "1 கப்", R.drawable.ic_ing_lentil),
                PcosIngredientItem("Hand-pounded / red matta rice", "கைக்குத்தல் / மட்ட அரிசி", "¾ cup", "¾ கப்", R.drawable.ic_ing_rice),
                PcosIngredientItem("Grated beetroot & cabbage thoran", "துருவிய பீட்ரூட் பொரியல்", "1 cup", "1 கப்", R.drawable.ic_ing_veggies),
                PcosIngredientItem("Crushed garlic, black pepper, cumin", "பூண்டு, மிளகு, சீரகம்", "1 tsp each", "தலா 1 தேக்கரண்டி", R.drawable.ic_ing_spices)
            ),
            steps = listOf(
                PcosPrepStep(1, "Boil Kollu", "கொள்ளு வேகவைக்கவும்", "Pressure cook soaked horsegram; grind a spoon of cooked kollu with black pepper, cumin, and garlic.", "ஊறவைத்த கொள்ளை வேகவைத்து, சிறிது கொள்ளுடன் மிளகு, சீரகம், பூண்டு சேர்த்து அரைக்கவும்."),
                PcosPrepStep(2, "Simmer Rasam", "கொள்ளு ரசம் வைக்கவும்", "Simmer kollu stock with crushed tomato, tamarind water, turmeric, and ground masala until frothy.", "கொள்ளு நீரில் தக்காளி, புளி கரைசல் மற்றும் மசாலா சேர்த்து கொதிக்கவிடவும்."),
                PcosPrepStep(3, "Make Beetroot Poriyal", "பீட்ரூட் பொரியல்", "Steam grated beetroot and cabbage; toss with mustard tempering and grated coconut.", "பீட்ரூட்டை ஆவியில் வேகவைத்து கடுகு தாளித்து தேங்காய் சேர்க்கவும்."),
                PcosPrepStep(4, "Serve Warm", "பரிமாறவும்", "Serve warm rice soaked with peppery kollu rasam and beetroot poriyal.", "சூடான சாதத்துடன் கொள்ளு ரசம் மற்றும் பீட்ரூட் பொரியல் பரிமாறவும்.")
            ),
            suitableAlternativeKeys = listOf("handpounded_keerai_kootu", "varagu_sambar_poriyal")
        ),
        PcosMealRecipe(
            id = 5103,
            mealKey = "varagu_sambar_poriyal",
            category = "LUNCH",
            titleEn = "Varagu (Kodo Millet) Sambar Sadam & Snake Gourd",
            titleTa = "வரகு சாம்பார் சாதம் & புடலங்காய் கூட்டு",
            summaryEn = "One-pot comforting Kodo millet and vegetable sambar rice with light snake gourd poriyal.",
            summaryTa = "காய்கறி பருப்புடன் வரகு சாம்பார் சாதம் மற்றும் லேசான புடலங்காய் கூட்டு.",
            prepTimeMinutes = 25,
            calories = 440,
            proteinGrams = 16,
            fiberGrams = 10,
            balanceNoteEn = "Whole kodo millet + toor dal + watery gourds for gentle balance",
            balanceNoteTa = "வரகு சிறுதானியம் + துவரம் பருப்பு + புடலங்காய்",
            whyHelpfulEn = "Varagu millet pairs naturally with traditional sambar flavors while increasing dietary fiber.",
            whyHelpfulTa = "வரகு அரிசி சாம்பார் சாதம் பாரம்பரிய சுவையோடு அதிக நார்ச்சத்தையும் தரும்.",
            imageRes = R.drawable.ic_food_dal_rice,
            ingredients = listOf(
                PcosIngredientItem("Kodo millet (Varagu) & toor dal", "வரகு அரிசி & துவரம் பருப்பு", "½ cup + ⅓ cup", "½ கப் + ⅓ கப்", R.drawable.ic_ing_rice),
                PcosIngredientItem("Drumstick, carrot, brinjal pieces", "முருங்கைக்காய், கேரட், கத்திரிக்காய்", "1 cup mixed", "1 கப்", R.drawable.ic_ing_veggies),
                PcosIngredientItem("Snake gourd (Pudalangai) kootu", "புடலங்காய் கூட்டு", "¾ cup", "¾ கப்", R.drawable.ic_ing_veggies),
                PcosIngredientItem("Sambar powder & curry leaves", "சாம்பார் பொடி & கறிவேப்பிலை", "1.5 tsp", "1.5 தேக்கரண்டி", R.drawable.ic_ing_spices)
            ),
            steps = listOf(
                PcosPrepStep(1, "Soak & Prep", "ஊறவைக்கவும்", "Rinse varagu millet and toor dal thoroughly and soak for 20 minutes.", "வரகு அரிசி மற்றும் துவரம் பருப்பை 20 நிமிடம் ஊறவைக்கவும்."),
                PcosPrepStep(2, "Cook Together", "குக்கரில் வேகவிடவும்", "Pressure cook millet, dal, chopped sambar vegetables, turmeric, and sambar powder with 3.5 cups water.", "மிலட், பருப்பு, காய்கறி மற்றும் சாம்பார் பொடி சேர்த்து நன்கு வேகவிடவும்."),
                PcosPrepStep(3, "Temper & Fold", "தாளிப்பு சேர்க்கவும்", "Add light tamarind water, simmer 2 minutes, and finish with mustard-hing-curry leaf tempering.", "சிறிது புளி நீர் சேர்த்து கொதிக்கவிட்டு கடுகு-பெருங்காயம் தாளிக்கவும்."),
                PcosPrepStep(4, "Serve with Gourd", "புடலங்காயுடன் பரிமாறவும்", "Serve warm with snake gourd kootu.", "புடலங்காய் கூட்டுடன் சூடாக பரிமாறவும்.")
            ),
            suitableAlternativeKeys = listOf("handpounded_keerai_kootu", "moong_khichdi_bhindi")
        ),
        PcosMealRecipe(
            id = 5104,
            mealKey = "chana_masala_phulka",
            category = "LUNCH",
            titleEn = "Kabuli Chana Masala with Phulkas & Cucumber Salad",
            titleTa = "கொண்டைக்கடலை மசாலா, கோதுமை சப்பாத்தி & வெள்ளரி சாலட்",
            summaryEn = "Spiced chickpea curry paired with two whole-wheat phulkas and crisp cucumber kosambari.",
            summaryTa = "சுவையான வெள்ளை கொண்டைக்கடலை கிரேவி, 2 சப்பாத்தி மற்றும் வெள்ளரி சாலட்.",
            prepTimeMinutes = 25,
            calories = 460,
            proteinGrams = 18,
            fiberGrams = 12,
            balanceNoteEn = "Chickpea protein + whole wheat + raw vegetable crunch",
            balanceNoteTa = "கொண்டைக்கடலை புரதம் + கோதுமை + பச்சை காய்கறி",
            whyHelpfulEn = "Chickpeas supply slow-release energy and folate, balanced cleanly by fresh raw salad.",
            whyHelpfulTa = "கொண்டைக்கடலை நிறைந்த புரதமும் நார்ச்சத்தும் தந்து மதியம் முழுவதும் ஆற்றல் தரும்.",
            imageRes = R.drawable.ic_food_vegetable_kurma,
            containsGluten = true,
            ingredients = listOf(
                PcosIngredientItem("Boiled Kabuli chana (chickpeas)", "வேகவைத்த கொண்டைக்கடலை", "1 cup", "1 கப்", R.drawable.ic_ing_lentil),
                PcosIngredientItem("Whole-wheat phulkas", "கோதுமை சப்பாத்தி", "2 phulkas", "2 சப்பாத்தி", R.drawable.ic_ing_rice),
                PcosIngredientItem("Cucumber, carrot & lemon salad", "வெள்ளரி & கேரட் சாலட்", "1 cup", "1 கப்", R.drawable.ic_ing_veggies),
                PcosIngredientItem("Onion-tomato ginger garlic masala", "வெங்காயம்-தக்காளி மசாலா", "½ cup", "½ கப்", R.drawable.ic_ing_spices)
            ),
            steps = listOf(
                PcosPrepStep(1, "Simmer Masala", "மசாலா வதக்கவும்", "Sauté onion, ginger-garlic paste, tomato puree, cumin, and coriander powder until rich.", "வெங்காயம், இஞ்சி-பூண்டு, தக்காளி விழுது மற்றும் மசாலாவை பச்சை வாசனை போக வதக்கவும்."),
                PcosPrepStep(2, "Add Chickpeas", "கொண்டைக்கடலை சேர்க்கவும்", "Fold in boiled chana and ½ cup chana stock; simmer 8 minutes for flavors to meld.", "வேகவைத்த கொண்டைக்கடலையை சேர்த்து 8 நிமிடம் கொதிக்கவிடவும்."),
                PcosPrepStep(3, "Toss Salad", "சாலட் தயாரிக்கவும்", "Toss diced cucumber and carrot with lemon juice, salt, and coriander leaves.", "வெள்ளரி, கேரட்டில் எலுமிச்சை சாறு மற்றும் கொத்தமல்லி சேர்க்கவும்."),
                PcosPrepStep(4, "Serve Hot", "பரிமாறவும்", "Serve warm chana masala alongside 2 phulkas and crisp salad.", "சூடான சப்பாத்தி மற்றும் சாலட்டுடன் பரிமாறவும்.")
            ),
            suitableAlternativeKeys = listOf("paneer_bhurji_cabbage", "handpounded_keerai_kootu")
        ),
        PcosMealRecipe(
            id = 5105,
            mealKey = "paneer_bhurji_cabbage",
            category = "LUNCH",
            titleEn = "Spiced Paneer Bhurji, Chapatis & Cabbage Poriyal",
            titleTa = "பன்னீர் புர்ஜி, சப்பாத்தி & முட்டைக்கோஸ் பொரியல்",
            summaryEn = "Crumbled homemade paneer sautéed with bell peppers, soft chapatis, and peppered cabbage.",
            summaryTa = "குடைமிளகாய் சேர்த்த பன்னீர் புர்ஜி, 2 சப்பாத்தி மற்றும் முட்டைக்கோஸ் பொரியல்.",
            prepTimeMinutes = 20,
            calories = 470,
            proteinGrams = 21,
            fiberGrams = 9,
            balanceNoteEn = "High vegetarian protein + colorful peppers & cruciferous cabbage",
            balanceNoteTa = "அதிக புரத பன்னீர் + முட்டைக்கோஸ் நார்ச்சத்து",
            whyHelpfulEn = "Combines calcium-rich paneer protein with light cruciferous cabbage fiber.",
            whyHelpfulTa = "பன்னீரின் புரதமும் முட்டைக்கோஸின் நார்ச்சத்தும் சிறந்த மதிய உணவாக அமையும்.",
            imageRes = R.drawable.ic_food_paneer,
            containsDairy = true,
            containsGluten = true,
            ingredients = listOf(
                PcosIngredientItem("Crumbled fresh low-fat paneer", "துருவிய பன்னீர்", "90 g", "90 கிராம்", R.drawable.ic_ing_curd),
                PcosIngredientItem("Finely shredded cabbage & peas", "நறுக்கிய முட்டைக்கோஸ் & பட்டாணி", "1 cup", "1 கப்", R.drawable.ic_ing_veggies),
                PcosIngredientItem("Capsicum, onion & tomato", "குடைமிளகாய், வெங்காயம், தக்காளி", "½ cup", "½ கப்", R.drawable.ic_ing_veggies),
                PcosIngredientItem("Whole-wheat chapatis", "கோதுமை சப்பாத்தி", "2 chapatis", "2 சப்பாத்தி", R.drawable.ic_ing_rice)
            ),
            steps = listOf(
                PcosPrepStep(1, "Make Cabbage Poriyal", "முட்டைக்கோஸ் பொரியல்", "Temper mustard seeds, curry leaves, and chana dal; sauté shredded cabbage until tender-crisp.", "கடுகு, கடலைப்பருப்பு தாளித்து முட்டைக்கோஸை ஆவியில் வேகவிட்டு வதக்கவும்."),
                PcosPrepStep(2, "Sauté Aromatics", "காய்கறிகள் வதக்கவும்", "Sauté onion, bell pepper, tomato, turmeric, and cumin in 1 tsp oil.", "வெங்காயம், குடைமிளகாய், தக்காளி மற்றும் மஞ்சள் வதக்கவும்."),
                PcosPrepStep(3, "Fold Paneer", "பன்னீர் சேர்க்கவும்", "Add crumbled paneer, toss gently for 2 minutes, and garnish with coriander.", "துருவிய பன்னீரை சேர்த்து 2 நிமிடம் கிளறி கொத்தமல்லி தூவவும்."),
                PcosPrepStep(4, "Serve Balanced Plate", "பரிமாறவும்", "Serve paneer bhurji with 2 chapatis and cabbage poriyal.", "சப்பாத்தி மற்றும் முட்டைக்கோஸ் பொரியலுடன் பரிமாறவும்.")
            ),
            suitableAlternativeKeys = listOf("chana_masala_phulka", "tamil_fish_curry_rice", "moong_khichdi_bhindi")
        ),
        PcosMealRecipe(
            id = 5106,
            mealKey = "moong_khichdi_bhindi",
            category = "LUNCH",
            titleEn = "Whole Green Moong Khichdi with Roasted Bhindi",
            titleTa = "பாசிப்பயறு கிச்சடி & வெண்டைக்காய் பொரியல்",
            summaryEn = "Comforting whole-moong and millet khichdi served with lightly sautéed okra poriyal.",
            summaryTa = "முழு பாசிப்பயறு சிறுதானிய கிச்சடி மற்றும் லேசாக வதக்கிய வெண்டைக்காய் பொரியல்.",
            prepTimeMinutes = 25,
            calories = 420,
            proteinGrams = 16,
            fiberGrams = 10,
            balanceNoteEn = "Easy-to-digest green moong + bhindi soluble fiber",
            balanceNoteTa = "முழு பாசிப்பயறு புரதம் + வெண்டைக்காய் நார்ச்சத்து",
            whyHelpfulEn = "Gentle on digestion while keeping afternoon fullness steady without refined starch.",
            whyHelpfulTa = "எளிதில் செரிமானமாகும் பாசிப்பயறு மற்றும் வெண்டைக்காய் மதியம் சுறுசுறுப்பாக வைத்திருக்கும்.",
            imageRes = R.drawable.ic_food_khichdi,
            ingredients = listOf(
                PcosIngredientItem("Whole green moong & foxtail millet", "பாசிப்பயறு & தினை அரிசி", "½ cup + ⅓ cup", "½ கப் + ⅓ கப்", R.drawable.ic_ing_lentil),
                PcosIngredientItem("Okra (Ladies finger / Vendakkai)", "நறுக்கிய வெண்டைக்காய்", "1.5 cups", "1.5 கப்", R.drawable.ic_ing_veggies),
                PcosIngredientItem("Cumin, garlic, turmeric & ginger", "சீரகம், பூண்டு, மஞ்சள், இஞ்சி", "1 tsp", "1 தேக்கரண்டி", R.drawable.ic_ing_spices)
            ),
            steps = listOf(
                PcosPrepStep(1, "Pressure Cook Khichdi", "கிச்சடி சமைக்கவும்", "Cook soaked green moong, millet, diced carrot, turmeric, and salt for 3 whistles.", "பாசிப்பயறு, தினை, கேரட் மற்றும் மஞ்சள் சேர்த்து குக்கரில் 3 விசில் வேகவிடவும்."),
                PcosPrepStep(2, "Roast Bhindi", "வெண்டைக்காய் வதக்கவும்", "Sauté dry-wiped okra with onion, turmeric, and a drop of lemon so it stays crisp and non-sticky.", "நறுக்கிய வெண்டைக்காயை வெங்காயம், மஞ்சள் மற்றும் எலுமிச்சை துளியுடன் வதக்கவும்."),
                PcosPrepStep(3, "Temper", "தாளிப்பு", "Add cumin-curry leaf tempering over khichdi.", "சீரகம்-கறிவேப்பிலை தாளிப்பை கிச்சடியில் சேர்க்கவும்."),
                PcosPrepStep(4, "Serve Together", "பரிமாறவும்", "Serve warm khichdi alongside crisp roasted bhindi.", "சூடான கிச்சடியை வெண்டைக்காய் பொரியலுடன் பரிமாறவும்.")
            ),
            suitableAlternativeKeys = listOf("varagu_sambar_poriyal", "handpounded_keerai_kootu")
        ),
        PcosMealRecipe(
            id = 5107,
            mealKey = "lemon_pepper_millet_chickpea",
            category = "LUNCH",
            titleEn = "Black-Pepper Millet Pulao with Chickpea Raita",
            titleTa = "மிளகு சிறுதானிய புலாவ் & சுண்டல் தயிர் பச்சடி",
            summaryEn = "Fragrant vegetable millet pulao paired with boiled chickpea cucumber raita.",
            summaryTa = "காய்கறி மிளகு சிறுதானிய புலாவ் மற்றும் கொண்டைக்கடலை வெள்ளரி பச்சடி.",
            prepTimeMinutes = 25,
            calories = 450,
            proteinGrams = 16,
            fiberGrams = 10,
            balanceNoteEn = "Whole millet + legume protein + probiotic cooling raita",
            balanceNoteTa = "சிறுதானிய புலாவ் + கொண்டைக்கடலை தயிர் பச்சடி",
            whyHelpfulEn = "Balanced spice and cooling raita offer a satisfying Sunday lunch with steady carbs.",
            whyHelpfulTa = "காய்கறி புலாவும் கொண்டைக்கடலை பச்சடியும் வார இறுதி மதிய உணவிற்குச் சிறந்தது.",
            imageRes = R.drawable.ic_food_curd_rice,
            containsDairy = true,
            ingredients = listOf(
                PcosIngredientItem("Little millet (Samai) or quinoa", "சாமை அரிசி", "¾ cup", "¾ கப்", R.drawable.ic_ing_rice),
                PcosIngredientItem("Boiled chickpeas & curd", "வேகவைத்த கடலை & தயிர்", "½ cup + ½ cup", "½ கப் + ½ கப்", R.drawable.ic_ing_curd),
                PcosIngredientItem("Peas, beans, carrot & mint", "பட்டாணி, பீன்ஸ், கேரட், புதினா", "¾ cup", "¾ கப்", R.drawable.ic_ing_veggies),
                PcosIngredientItem("Black pepper, bay leaf & cloves", "மிளகு, பிரியாணி இலை, கிராம்பு", "1 tsp", "1 தேக்கரண்டி", R.drawable.ic_ing_spices)
            ),
            steps = listOf(
                PcosPrepStep(1, "Sauté Spices & Veggies", "மசாலா & காய்கறி வதக்கவும்", "Sauté bay leaf, black pepper, onion, beans, peas, and carrots in 1 tsp ghee/oil.", "மசாலா, வெங்காயம் மற்றும் காய்கறிகளை 1 தேக்கரண்டி நெய்யில் வதக்கவும்."),
                PcosPrepStep(2, "Cook Samai Pulao", "சாமை வேகவிடவும்", "Add soaked samai millet and 1.5 cups water; cook covered until fluffy.", "ஊறவைத்த சாமை மற்றும் 1.5 கப் தண்ணீர் சேர்த்து மூடி வேகவிடவும்."),
                PcosPrepStep(3, "Mix Chickpea Raita", "பச்சடி செய்யவும்", "Fold boiled chickpeas, diced cucumber, and roasted cumin into whisked curd.", "தயிரில் வேகவைத்த கடலை, வெள்ளரி மற்றும் வறுத்த சீரகத் தூள் கலக்கவும்."),
                PcosPrepStep(4, "Serve Together", "பரிமாறவும்", "Serve warm millet pulao with cool chickpea raita.", "சூடான சாமை புலாவை குளிர்ந்த பச்சடியுடன் பரிமாறவும்.")
            ),
            suitableAlternativeKeys = listOf("chana_masala_phulka", "chicken_pepper_roast_rice", "tamil_fish_curry_rice")
        ),
        PcosMealRecipe(
            id = 5108,
            mealKey = "tamil_fish_curry_rice",
            category = "LUNCH",
            titleEn = "Tamil Meen Kuzhambu (Fish Curry) & Hand-Pounded Rice",
            titleTa = "தமிழ் மீன் குழம்பு & கைக்குத்தல் அரிசி சாதம்",
            summaryEn = "Tangy tamarind and fenugreek fish curry served with unpolished rice and greens.",
            summaryTa = "வெந்தயம், பூண்டு சேர்த்த பாரம்பரிய மீன் குழம்பு மற்றும் கைக்குத்தல் சாதம்.",
            prepTimeMinutes = 25,
            calories = 460,
            proteinGrams = 26,
            fiberGrams = 7,
            balanceNoteEn = "Omega-3 rich fish protein + unpolished rice + steamed greens",
            balanceNoteTa = "மீன் புரதம் (ஒமேகா-3) + கைக்குத்தல் அரிசி",
            whyHelpfulEn = "Fatty coastal fish supplies omega-3 fats and clean protein for non-vegetarian users.",
            whyHelpfulTa = "மீனில் உள்ள ஒமேகா-3 மற்றும் உயர்தரப் புரதம் உடல் நலத்திற்கு உறுதுணையாக இருக்கும்.",
            imageRes = R.drawable.ic_food_fish_curry,
            isVegetarian = false,
            containsFish = true,
            ingredients = listOf(
                PcosIngredientItem("Fresh mackerel / seer fish cuts", "சுத்தமான மீன் துண்டுகள்", "140 g", "140 கிராம்", R.drawable.ic_ing_default),
                PcosIngredientItem("Shallots, garlic, tomato & tamarind", "சின்ன வெங்காயம், பூண்டு, தக்காளி, புளி", "1 cup", "1 கப்", R.drawable.ic_ing_veggies),
                PcosIngredientItem("Fenugreek seeds, curry leaf & turmeric", "வெந்தயம், கறிவேப்பிலை, மஞ்சள்", "1 tsp", "1 தேக்கரண்டி", R.drawable.ic_ing_spices),
                PcosIngredientItem("Hand-pounded rice + beans poriyal", "கைக்குத்தல் சாதம் & பீன்ஸ்", "¾ cup + ½ cup", "¾ கப் + ½ கப்", R.drawable.ic_ing_rice)
            ),
            steps = listOf(
                PcosPrepStep(1, "Temper Fenugreek & Garlic", "தாளிக்கவும்", "Heat sesame oil, splutter mustard & fenugreek seeds, then sauté shallots, garlic, and curry leaves.", "நல்லெண்ணெயில் கடுகு, வெந்தயம் தாளித்து சின்ன வெங்காயம், பூண்டு, கறிவேப்பிலை வதக்கவும்."),
                PcosPrepStep(2, "Simmer Tamarind Gravy", "குழம்பு கொதிக்கவிடவும்", "Add chopped tomato, sambar/chili powder, turmeric, and tamarind extract; boil 7 minutes.", "தக்காளி, குழம்பு தூள் மற்றும் புளி நீர் சேர்த்து 7 நிமிடம் கொதிக்கவிடவும்."),
                PcosPrepStep(3, "Poach Fish", "மீன் சேர்க்கவும்", "Gently slide in fish pieces and simmer 6–7 minutes without stirring hard.", "மீன் துண்டுகளை சேர்த்து 6–7 நிமிடம் மிதமான தீயில் வேகவிடவும்."),
                PcosPrepStep(4, "Serve with Side Greens", "பரிமாறவும்", "Serve with ¾ cup hand-pounded rice and a side of beans or keerai poriyal.", "கைக்குத்தல் சாதம் மற்றும் பீன்ஸ் பொரியலுடன் பரிமாறவும்.")
            ),
            suitableAlternativeKeys = listOf("chicken_pepper_roast_rice", "handpounded_keerai_kootu")
        ),
        PcosMealRecipe(
            id = 5109,
            mealKey = "chicken_pepper_roast_rice",
            category = "LUNCH",
            titleEn = "Curry-Leaf Pepper Chicken with Millet Rice & Salad",
            titleTa = "மிளகு-கறிவேப்பிலை சிக்கன், சிறுதானிய சாதம் & சாலட்",
            summaryEn = "Lightly roasted black-pepper chicken with shallots, served alongside millet rice and cucumber.",
            summaryTa = "சின்ன வெங்காயம், மிளகு சேர்த்த சிக்கன் வறுவல், சிறுதானிய சாதம் & வெள்ளரி சாலட்.",
            prepTimeMinutes = 25,
            calories = 465,
            proteinGrams = 28,
            fiberGrams = 7,
            balanceNoteEn = "Lean poultry protein + black pepper + portioned grain",
            balanceNoteTa = "கொழுப்பு குறைந்த சிக்கன் புரதம் + சிறுதானிய சாதம்",
            whyHelpfulEn = "Lean chicken provides high satiety protein without heavy cream gravies.",
            whyHelpfulTa = "அதிக எண்ணெயின்றி சமைத்த மிளகு சிக்கன் நிறைந்த புரதத்தைத் தரும்.",
            imageRes = R.drawable.ic_food_chicken_curry,
            isVegetarian = false,
            containsChicken = true,
            ingredients = listOf(
                PcosIngredientItem("Skinless chicken breast/thigh cubes", "எலும்பில்லாத சிக்கன் துண்டுகள்", "130 g", "130 கிராம்", R.drawable.ic_ing_default),
                PcosIngredientItem("Crushed black pepper, fennel & turmeric", "மிளகு, சோம்பு, மஞ்சள்", "1.5 tsp", "1.5 தேக்கரண்டி", R.drawable.ic_ing_spices),
                PcosIngredientItem("Shallots, curry leaves & ginger", "சின்ன வெங்காயம், கறிவேப்பிலை, இஞ்சி", "½ cup", "½ கப்", R.drawable.ic_ing_veggies),
                PcosIngredientItem("Cooked millet/brown rice & cucumber", "சிறுதானிய சாதம் & வெள்ளரி", "¾ cup + ½ cup", "¾ கப் + ½ கப்", R.drawable.ic_ing_rice)
            ),
            steps = listOf(
                PcosPrepStep(1, "Marinate Lightly", "ஊறவைக்கவும்", "Toss chicken cubes with turmeric, ginger-garlic paste, lemon, and pinch of salt for 10 minutes.", "சிக்கனில் மஞ்சள், இஞ்சி-பூண்டு, எலுமிச்சை மற்றும் உப்பு தடவி 10 நிமிடம் வைக்கவும்."),
                PcosPrepStep(2, "Sauté Shallots", "சின்ன வெங்காயம் வதக்கவும்", "Sauté shallots and fresh curry leaves in 1.5 tsp oil until translucent.", "சின்ன வெங்காயம், கறிவேப்பிலையை 1.5 தேக்கரண்டி எண்ணெயில் வதக்கவும்."),
                PcosPrepStep(3, "Roast with Pepper", "மிளகு சேர்த்து சமைக்கவும்", "Cook chicken covered 10–12 minutes until tender, then toss with freshly cracked black pepper.", "சிக்கனை மூடி வேகவைத்து கடைசியில் மிளகுத் தூள் சேர்த்து கிளறவும்."),
                PcosPrepStep(4, "Serve Complete Plate", "பரிமாறவும்", "Serve with ¾ cup warm millet/brown rice and fresh cucumber salad.", "சிறுதானிய சாதம் மற்றும் வெள்ளரி சாலட்டுடன் பரிமாறவும்.")
            ),
            suitableAlternativeKeys = listOf("tamil_fish_curry_rice", "paneer_bhurji_cabbage")
        ),

        // ── EVENING SNACKS (7 varied dishes) ──
        PcosMealRecipe(
            id = 5201,
            mealKey = "karamani_sundal",
            category = "SNACK",
            titleEn = "Karamani (Black-Eyed Pea) & Coconut Sundal",
            titleTa = "காராமணி சுண்டல் & தேங்காய் துருவல்",
            summaryEn = "Steamed black-eyed peas tempered with mustard seeds, curry leaves, and fresh coconut.",
            summaryTa = "கடுகு, கறிவேப்பிலை தாளித்து தேங்காய் துருவல் சேர்த்த காராமணி சுண்டல்.",
            prepTimeMinutes = 12,
            calories = 185,
            proteinGrams = 9,
            fiberGrams = 6,
            balanceNoteEn = "Clean legume snack · replaces fried bakery snacks",
            balanceNoteTa = "சத்தான பயறு மாலை சிற்றுண்டி",
            whyHelpfulEn = "Traditional Tamil sundal bridges the 4 PM hunger gap with protein and fiber.",
            whyHelpfulTa = "மாலை நேரப் பசிக்கு பஜ்ஜி, பிஸ்கட்டுக்கு பதிலாக சுண்டல் சிறந்த தேர்வாகும்.",
            imageRes = R.drawable.ic_food_sundal,
            ingredients = listOf(
                PcosIngredientItem("Boiled black-eyed peas (Karamani)", "வேகவைத்த காராமணி", "¾ cup", "¾ கப்", R.drawable.ic_ing_lentil),
                PcosIngredientItem("Fresh grated coconut", "துருவிய தேங்காய்", "1.5 tbsp", "1.5 மேசைக்கரண்டி", R.drawable.ic_ing_veggies),
                PcosIngredientItem("Mustard, green chili, curry leaves & hing", "கடுகு, பச்சை மிளகாய், கறிவேப்பிலை, பெருங்காயம்", "½ tsp", "½ தேக்கரண்டி", R.drawable.ic_ing_spices)
            ),
            steps = listOf(
                PcosPrepStep(1, "Cook Peas", "காராமணி வேகவைக்கவும்", "Boil soaked karamani until tender yet firm (not mushy) and drain completely.", "ஊறவைத்த காராமணியை குழையாமல் வேகவைத்து வடிகட்டவும்."),
                PcosPrepStep(2, "Temper Spices", "தாளிக்கவும்", "Heat ½ tsp oil, crackle mustard seeds, green chili, hing, and fresh curry leaves.", "அரை தேக்கரண்டி எண்ணெயில் கடுகு, மிளகாய், பெருங்காயம், கறிவேப்பிலை தாளிக்கவும்."),
                PcosPrepStep(3, "Toss & Garnish", "தேங்காய் சேர்க்கவும்", "Toss boiled peas for 2 minutes, turn off heat, and mix in grated coconut.", "காராமணியை சேர்த்து 2 நிமிடம் கிளறி தேங்காய் துருவல் தூவி இறக்கவும்.")
            ),
            suitableAlternativeKeys = listOf("sprouts_pomegranate_chaat", "neer_mor_makhana", "chana_sundal_pcos")
        ),
        PcosMealRecipe(
            id = 5202,
            mealKey = "sprouts_pomegranate_chaat",
            category = "SNACK",
            titleEn = "Sprouted Green Moong & Pomegranate Bowl",
            titleTa = "முளைகட்டிய பாசிப்பயறு & மாதுளை சாலட்",
            summaryEn = "Steamed or crisp green moong sprouts tossed with cucumber, pomegranate, lemon, and pepper.",
            summaryTa = "மாதுளை, வெள்ளரி, எலுமிச்சை சாறு கலந்த முளைகட்டிய பாசிப்பயறு கிண்ணம்.",
            prepTimeMinutes = 10,
            calories = 175,
            proteinGrams = 9,
            fiberGrams = 7,
            balanceNoteEn = "Antioxidant fruit + live legume protein · refreshing afternoon bowl",
            balanceNoteTa = "மாதுளை + முளைகட்டிய பயறு புரதம்",
            whyHelpfulEn = "Light, hydrating, and naturally rich in vitamin C and folate.",
            whyHelpfulTa = "இயற்கையான வைட்டமின் C மற்றும் புரதம் நிறைந்த புத்துணர்ச்சி தரும் சிற்றுண்டி.",
            imageRes = R.drawable.ic_food_sprouts_salad,
            ingredients = listOf(
                PcosIngredientItem("Steamed green moong sprouts", "லேசாக வேகவைத்த முளைப்பயறு", "¾ cup", "¾ கப்", R.drawable.ic_ing_lentil),
                PcosIngredientItem("Fresh pomegranate arils", "மாதுளை முத்துக்கள்", "2 tbsp", "2 மேசைக்கரண்டி", R.drawable.ic_ing_veggies),
                PcosIngredientItem("Diced cucumber & mint", "நறுக்கிய வெள்ளரி & புதினா", "⅓ cup", "⅓ கப்", R.drawable.ic_ing_veggies),
                PcosIngredientItem("Lemon juice & black pepper", "எலுமிச்சை சாறு & மிளகுத் தூள்", "1 tsp", "1 தேக்கரண்டி", R.drawable.ic_ing_lemon)
            ),
            steps = listOf(
                PcosPrepStep(1, "Lightly Steam Sprouts", "ஆவியில் வேகவிடவும்", "Steam sprouted moong for 3–4 minutes for gentle digestion and let cool slightly.", "முளைகட்டிய பயறை 3–4 நிமிடம் ஆவியில் வேகவிட்டு ஆறவைக்கவும்."),
                PcosPrepStep(2, "Toss Fruit & Veggies", "கலக்கவும்", "Combine sprouts with diced cucumber, pomegranate seeds, mint, black pepper, and lemon.", "வெள்ளரி, மாதுளை, புதினா, மிளகுத் தூள் மற்றும் எலுமிச்சை சாறு சேர்த்து கலக்கவும்."),
                PcosPrepStep(3, "Serve Fresh", "பரிமாறவும்", "Enjoy immediately as a crisp evening snack.", "புத்துணர்ச்சியான மாலை சிற்றுண்டியாகப் பரிமாறவும்.")
            ),
            suitableAlternativeKeys = listOf("karamani_sundal", "cucumber_pumpkin_seeds")
        ),
        PcosMealRecipe(
            id = 5203,
            mealKey = "neer_mor_makhana",
            category = "SNACK",
            titleEn = "Neer Mor (Spiced Buttermilk) with Roasted Makhana",
            titleTa = "மசாலா நீர்மோர் & வறுத்த தாமரை விதை (மக்கானா)",
            summaryEn = "Cooling ginger-curry-leaf buttermilk paired with crunchy dry-roasted foxnuts.",
            summaryTa = "இஞ்சி, கறிவேப்பிலை சேர்த்த நீர்மோர் மற்றும் மிளகு வறுத்த மக்கானா.",
            prepTimeMinutes = 10,
            calories = 165,
            proteinGrams = 6,
            fiberGrams = 4,
            balanceNoteEn = "Hydrating probiotic drink + light roasted crunch",
            balanceNoteTa = "நீர்ச்சத்து மோர் + மொறுமொறுப்பான மக்கானா",
            whyHelpfulEn = "Replaces sweet tea/biscuits with hydration, probiotics, and controlled crunch.",
            whyHelpfulTa = "இனிப்பு தேநீர், பிஸ்கட்டுக்கு பதிலாக நீர்ச்சத்தும் நார்ச்சத்தும் தரும் சிற்றுண்டி.",
            imageRes = R.drawable.ic_food_roasted_makhana,
            containsDairy = true,
            ingredients = listOf(
                PcosIngredientItem("Foxnuts (Makhana) dry-roasted", "வறுத்த மக்கானா", "1 cup", "1 கப்", R.drawable.ic_ing_rice),
                PcosIngredientItem("Spiced Neer Mor (thin buttermilk)", "தாளித்த நீர்மோர்", "1 tall glass", "1 குவளை", R.drawable.ic_ing_curd),
                PcosIngredientItem("Crushed ginger, curry leaf & cumin", "இஞ்சி, கறிவேப்பிலை, சீரகம்", "½ tsp", "½ தேக்கரண்டி", R.drawable.ic_ing_spices)
            ),
            steps = listOf(
                PcosPrepStep(1, "Crisp Makhana", "மக்கானா வறுக்கவும்", "Dry roast makhana on low heat 5–6 minutes with ½ tsp ghee, turmeric, and black pepper until crunchy.", "குறைந்த தீயில் மக்கானாவை அரை தேக்கரண்டி நெய், மஞ்சள், மிளகு சேர்த்து மொறுமொறுப்பாக வறுக்கவும்."),
                PcosPrepStep(2, "Whisk Neer Mor", "நீர்மோர் தயாரிக்கவும்", "Whisk 2 tbsp fresh curd with 1 cup water, grated ginger, crushed curry leaves, hing, and salt.", "தயிருடன் தண்ணீர், இஞ்சி, கறிவேப்பிலை, பெருங்காயம் சேர்த்து கடையவும்."),
                PcosPrepStep(3, "Serve Together", "பரிமாறவும்", "Sip cool neer mor with crispy pepper makhana.", "சூப்பரான மாலை உணவாக நீர்மோருடன் மக்கானாவைச் சாப்பிடவும்.")
            ),
            suitableAlternativeKeys = listOf("karamani_sundal", "roasted_chana_guava")
        ),
        PcosMealRecipe(
            id = 5204,
            mealKey = "roasted_chana_guava",
            category = "SNACK",
            titleEn = "Roasted Bengal Gram with Fresh Guava Slices",
            titleTa = "பொட்டுக்கடலை / வறுத்த கடலை & கொய்யாப்பழம்",
            summaryEn = "Zero-cook combo of crunchy roasted chana and vitamin-C rich guava wedges.",
            summaryTa = "சமைக்கத் தேவையில்லாத வறுத்த கொண்டைக்கடலை மற்றும் கொய்யாப்பழத் துண்டுகள்.",
            prepTimeMinutes = 5,
            calories = 180,
            proteinGrams = 8,
            fiberGrams = 7,
            balanceNoteEn = "Whole fruit fiber + legume protein · zero added sugar",
            balanceNoteTa = "கொய்யா நார்ச்சத்து + கடலை புரதம்",
            whyHelpfulEn = "Guava is naturally high in fiber and vitamin C while roasted chana prevents blood sugar dips.",
            whyHelpfulTa = "கொய்யாவில் உள்ள நார்ச்சத்தும் வறுத்த கடலையின் புரதமும் நீண்ட நேரம் பசியின்றி இருக்க உதவும்.",
            imageRes = R.drawable.ic_food_fruit_snack,
            ingredients = listOf(
                PcosIngredientItem("Whole medium guava (sliced)", "நறுக்கிய கொய்யாப்பழம்", "1 medium fruit", "1 பழம்", R.drawable.ic_ing_veggies),
                PcosIngredientItem("Unsalted roasted chana / pottukadalai", "உப்பில்லாத வறுத்த கடலை", "3 tbsp", "3 மேசைக்கரண்டி", R.drawable.ic_ing_lentil),
                PcosIngredientItem("Pinch of roasted cumin & chili", "சீரகத் தூள் & மிளகாய் தூள்", "1 pinch", "சிறிது", R.drawable.ic_ing_spices)
            ),
            steps = listOf(
                PcosPrepStep(1, "Slice Guava", "பழம் நறுக்கவும்", "Wash and slice crisp guava into bite-size wedges.", "கொய்யாப்பழத்தை கழுவி துண்டுகளாக நறுக்கவும்."),
                PcosPrepStep(2, "Season Lightly", "மசாலா தூவவும்", "Sprinkle a pinch of roasted cumin powder over the guava.", "சீரகத் தூள் சிறிது தூவவும்."),
                PcosPrepStep(3, "Pair & Enjoy", "சேர்த்து உண்ணவும்", "Enjoy together with crunchy roasted chana.", "வறுத்த கடலையுடன் சேர்த்து மாலை சிற்றுண்டியாக உண்ணவும்.")
            ),
            suitableAlternativeKeys = listOf("cucumber_pumpkin_seeds", "sprouts_pomegranate_chaat")
        ),
        PcosMealRecipe(
            id = 5205,
            mealKey = "chana_sundal_pcos",
            category = "SNACK",
            titleEn = "Kadalai (Brown Chickpea) Masala Sundal",
            titleTa = "கொண்டைக்கடலை மசாலா சுண்டல்",
            summaryEn = "Fiber-rich black chana tempered with curry leaves, ginger, and grated raw mango or lemon.",
            summaryTa = "இஞ்சி, கறிவேப்பிலை மற்றும் எலுமிச்சை சாறு சேர்த்த கருப்பு கொண்டைக்கடலை சுண்டல்.",
            prepTimeMinutes = 12,
            calories = 190,
            proteinGrams = 10,
            fiberGrams = 7,
            balanceNoteEn = "Whole dark chana · high magnesium and steady protein",
            balanceNoteTa = "கருப்பு கடலை · அதிக நார்ச்சத்து மற்றும் புரதம்",
            whyHelpfulEn = "Kala chana offers deep fullness before dinner and keeps evening snacking wholesome.",
            whyHelpfulTa = "கருப்பு கொண்டைக்கடலை இரவு அதிகம் சாப்பிடுவதைத் தவிர்க்க உதவும் சிறந்த மாலை உணவு.",
            imageRes = R.drawable.ic_food_sundal,
            ingredients = listOf(
                PcosIngredientItem("Boiled black chickpeas (Kala chana)", "வேகவைத்த கருப்பு கடலை", "¾ cup", "¾ கப்", R.drawable.ic_ing_lentil),
                PcosIngredientItem("Ginger, green chili & curry leaves", "இஞ்சி, பச்சை மிளகாய், கறிவேப்பிலை", "1 tsp", "1 தேக்கரண்டி", R.drawable.ic_ing_spices),
                PcosIngredientItem("Grated carrot & lemon juice", "துருவிய கேரட் & எலுமிச்சை சாறு", "2 tbsp + 1 tsp", "2 மேசைக்கரண்டி", R.drawable.ic_ing_lemon)
            ),
            steps = listOf(
                PcosPrepStep(1, "Temper", "தாளிக்கவும்", "Heat ½ tsp oil, splutter mustard seeds, chopped ginger, and curry leaves.", "கடுகு, இஞ்சி மற்றும் கறிவேப்பிலை தாளிக்கவும்."),
                PcosPrepStep(2, "Toss Boiled Chana", "கடலை சேர்க்கவும்", "Add boiled black chana and salt; sauté 2 minutes.", "வேகவைத்த கருப்பு கடலை மற்றும் உப்பு சேர்த்து 2 நிமிடம் கிளறவும்."),
                PcosPrepStep(3, "Finish Fresh", "பரிமாறவும்", "Garnish with grated carrot, coriander, and lemon squeeze.", "துருவிய கேரட் மற்றும் எலுமிச்சை சாறு சேர்த்து பரிமாறவும்.")
            ),
            suitableAlternativeKeys = listOf("karamani_sundal", "sprouts_pomegranate_chaat")
        ),
        PcosMealRecipe(
            id = 5206,
            mealKey = "cucumber_pumpkin_seeds",
            category = "SNACK",
            titleEn = "Cucumber Carrot Sticks with Roasted Pumpkin & Flax Seeds",
            titleTa = "வெள்ளரி-கேரட் துண்டுகள் & வறுத்த பூசணி-ஆளி விதைகள்",
            summaryEn = "Crunchy hydrating vegetable batons served with zinc-rich roasted seeds.",
            summaryTa = "நீர்ச்சத்துள்ள வெள்ளரி, கேரட் மற்றும் துத்தநாகம் நிறைந்த பூசணி-ஆளி விதைகள்.",
            prepTimeMinutes = 5,
            calories = 160,
            proteinGrams = 7,
            fiberGrams = 5,
            balanceNoteEn = "Zinc & omega-3 seed fats + zero-cook hydration",
            balanceNoteTa = "பூசணி & ஆளி விதை சத்துக்கள் + காய்கறிகள்",
            whyHelpfulEn = "Pumpkin and flax seeds supply plant omega-3 and zinc while veggies hydrate.",
            whyHelpfulTa = "பூசணி மற்றும் ஆளி விதைகளில் உள்ள நல்ல கொழுப்பு மற்றும் துத்தநாகம் உடல் நலத்திற்கு உதவும்.",
            imageRes = R.drawable.ic_food_fruit_snack,
            ingredients = listOf(
                PcosIngredientItem("Cucumber & carrot sticks", "நறுக்கிய வெள்ளரி & கேரட்", "1 cup", "1 கப்", R.drawable.ic_ing_veggies),
                PcosIngredientItem("Dry-roasted pumpkin & flax seeds", "வறுத்த பூசணி & ஆளி விதை", "2 tbsp", "2 மேசைக்கரண்டி", R.drawable.ic_ing_lentil),
                PcosIngredientItem("Black pepper & lemon juice", "மிளகு & எலுமிச்சை சாறு", "½ tsp", "½ தேக்கரண்டி", R.drawable.ic_ing_lemon)
            ),
            steps = listOf(
                PcosPrepStep(1, "Slice Veggies", "நறுக்கவும்", "Cut washed cucumber and carrot into crisp sticks.", "வெள்ளரி மற்றும் கேரட்டை நீளவாக்கில் நறுக்கவும்."),
                PcosPrepStep(2, "Toast Seeds", "விதைகள் வறுக்கவும்", "Dry toast pumpkin seeds 2 minutes in a pan if raw.", "பூசணி விதைகளை 2 நிமிடம் லேசாக வறுக்கவும்."),
                PcosPrepStep(3, "Serve Together", "பரிமாறவும்", "Sprinkle lemon and pepper on veggie sticks and enjoy with seeds.", "எலுமிச்சை, மிளகு தூவி விதைகளுடன் பரிமாறவும்.")
            ),
            suitableAlternativeKeys = listOf("roasted_chana_guava", "sprouts_pomegranate_chaat")
        ),
        PcosMealRecipe(
            id = 5207,
            mealKey = "steamed_sweet_potato_cup",
            category = "SNACK",
            titleEn = "Steamed Sweet Potato Chaat with Pepper & Lemon",
            titleTa = "ஆவியில் வேகவைத்த சர்க்கரைவள்ளிக்கிழங்கு & மிளகு",
            summaryEn = "Warm steamed sweet potato cubes tossed with roasted cumin, lemon, and coriander.",
            summaryTa = "சீரகத் தூள், மிளகு மற்றும் எலுமிச்சை சாறு சேர்த்த சர்க்கரைவள்ளிக்கிழங்கு.",
            prepTimeMinutes = 15,
            calories = 185,
            proteinGrams = 4,
            fiberGrams = 5,
            balanceNoteEn = "Whole-root potassium & beta-carotene · oil-free snack",
            balanceNoteTa = "எண்ணெயில்லா வேகவைத்த கிழங்கு சிற்றுண்டி",
            whyHelpfulEn = "Warm, naturally comforting snack without refined flour or deep frying.",
            whyHelpfulTa = "எண்ணெயில் பொரிக்காத இயற்கையான மாலை நேர சிற்றுண்டி.",
            imageRes = R.drawable.ic_food_fruit_snack,
            ingredients = listOf(
                PcosIngredientItem("Sweet potato (Sarkarai valli kizhangu)", "சர்க்கரைவள்ளிக்கிழங்கு", "1 small (120 g)", "1 சிறியது", R.drawable.ic_ing_veggies),
                PcosIngredientItem("Roasted cumin, black pepper & salt", "சீரகத் தூள், மிளகு, உப்பு", "½ tsp", "½ தேக்கரண்டி", R.drawable.ic_ing_spices),
                PcosIngredientItem("Fresh coriander & lemon juice", "கொத்தமல்லி & எலுமிச்சை சாறு", "1 tbsp + 1 tsp", "சிறிது", R.drawable.ic_ing_lemon)
            ),
            steps = listOf(
                PcosPrepStep(1, "Steam Cubes", "ஆவியில் வேகவிடவும்", "Steam sweet potato cubes 10–12 minutes until fork-tender.", "சர்க்கரைவள்ளிக்கிழங்கை துண்டுகளாக்கி 10–12 நிமிடம் ஆவியில் வேகவிடவும்."),
                PcosPrepStep(2, "Season Warm", "மசாலா கலக்கவும்", "Toss warm cubes with black pepper, roasted cumin, chopped coriander, and lemon juice.", "சூடான கிழங்கில் மிளகு, சீரகம், கொத்தமல்லி மற்றும் எலுமிச்சை சாறு சேர்த்து கலக்கவும்.")
            ),
            suitableAlternativeKeys = listOf("karamani_sundal", "neer_mor_makhana")
        ),

        // ── DINNER (8 varied dishes) ──
        PcosMealRecipe(
            id = 5301,
            mealKey = "ragi_roti_surakkai_dal",
            category = "DINNER",
            titleEn = "Ragi-Wheat Chapatis with Surakkai (Bottle Gourd) Dal",
            titleTa = "கேழ்வரகு-கோதுமை சப்பாத்தி & சுரைக்காய் பாசிப்பருப்பு கூட்டு",
            summaryEn = "Light evening flatbreads made with ragi and wheat paired with soothing bottle gourd moong dal.",
            summaryTa = "லேசான கேழ்வரகு-கோதுமை சப்பாத்தியுடன் செரிமானத்திற்கு ஏற்ற சுரைக்காய் பருப்பு கூட்டு.",
            prepTimeMinutes = 25,
            calories = 390,
            proteinGrams = 15,
            fiberGrams = 9,
            balanceNoteEn = "Light gourd vegetables + moong dal + ragi-wheat balance",
            balanceNoteTa = "சுரைக்காய் + பாசிப்பருப்பு + கேழ்வரகு சப்பாத்தி",
            whyHelpfulEn = "Easy to digest before sleep while keeping protein and fiber balanced.",
            whyHelpfulTa = "இரவு நேரத்தில் எளிதில் செரிமானமாகி நல்ல தூக்கத்திற்கும் உதவும் லேசான உணவு.",
            imageRes = R.drawable.ic_food_dal_rice,
            containsGluten = true,
            ingredients = listOf(
                PcosIngredientItem("Bottle gourd (Surakkai) cubes", "நறுக்கிய சுரைக்காய்", "1.5 cups", "1.5 கப்", R.drawable.ic_ing_veggies),
                PcosIngredientItem("Yellow moong dal", "பாசிப்பருப்பு", "⅓ cup", "⅓ கப்", R.drawable.ic_ing_lentil),
                PcosIngredientItem("50:50 Ragi & whole-wheat chapatis", "கேழ்வரகு-கோதுமை சப்பாத்தி", "2 soft chapatis", "2 சப்பாத்தி", R.drawable.ic_ing_rice),
                PcosIngredientItem("Cumin, garlic & curry leaves", "சீரகம், பூண்டு, கறிவேப்பிலை", "1 tsp", "1 தேக்கரண்டி", R.drawable.ic_ing_spices)
            ),
            steps = listOf(
                PcosPrepStep(1, "Cook Gourd & Dal", "சுரைக்காய் பருப்பு வேகவைக்கவும்", "Pressure cook chopped bottle gourd and moong dal with turmeric and tomato for 2 whistles.", "சுரைக்காய், பாசிப்பருப்பு, மஞ்சள் மற்றும் தக்காளி சேர்த்து குக்கரில் 2 விசில் வேகவிடவும்."),
                PcosPrepStep(2, "Temper Gently", "தாளிக்கவும்", "Temper cumin seeds, crushed garlic, and curry leaves in ½ tsp ghee/oil and pour into the dal.", "சீரகம், பூண்டு, கறிவேப்பிலை தாளித்து பருப்பில் சேர்க்கவும்."),
                PcosPrepStep(3, "Make Ragi-Wheat Chapatis", "சப்பாத்தி சுடவும்", "Roll kneaded ragi-wheat dough and cook 2 soft chapatis on a dry hot tawa.", "கேழ்வரகு-கோதுமை மாவில் 2 மென்மையான சப்பாத்திகள் சுட்டு எடுக்கவும்."),
                PcosPrepStep(4, "Serve Light Dinner", "பரிமாறவும்", "Serve warm bottle gourd dal with the 2 chapatis.", "சூடான சுரைக்காய் கூட்டுடன் 2 சப்பாத்தி பரிமாறவும்.")
            ),
            suitableAlternativeKeys = listOf("adai_avial", "millet_veg_khichdi_rasam", "besan_chilla_pcos")
        ),
        PcosMealRecipe(
            id = 5302,
            mealKey = "adai_avial",
            category = "DINNER",
            titleEn = "Multi-Lentil Adai with Mixed Vegetable Avial",
            titleTa = "பருப்பு அடை & காய்கறி அவியல்",
            summaryEn = "Golden multi-dal savory pancakes paired with coconut-yogurt vegetable avial.",
            summaryTa = "பல பருப்புகள் சேர்ந்த சத்தான அடை மற்றும் காய்கறி அவியல்.",
            prepTimeMinutes = 25,
            calories = 420,
            proteinGrams = 18,
            fiberGrams = 10,
            balanceNoteEn = "Four-lentil plant protein + diverse steamed vegetables",
            balanceNoteTa = "பருப்பு புரதம் + பல காய்கறி அவியல்",
            whyHelpfulEn = "A rich source of South Indian vegetarian protein and colorful vegetable fiber for dinner.",
            whyHelpfulTa = "இரவு உணவில் நிறைந்த தாவரப் புரதமும் பலவகை காய்கறிகளும் இதில் கிடைக்கும்.",
            imageRes = R.drawable.ic_food_adai_avial,
            containsDairy = true,
            ingredients = listOf(
                PcosIngredientItem("Adai batter (toor, chana, urad, moong + red rice)", "அடை மாவு (பருப்பு வகைகள்)", "1.5 ladles", "1.5 கரண்டி", R.drawable.ic_ing_lentil),
                PcosIngredientItem("Mixed avial veggies (carrot, beans, drumstick, ash gourd)", "அவியல் காய்கறிகள்", "1.25 cups", "1.25 கப்", R.drawable.ic_ing_veggies),
                PcosIngredientItem("Grated coconut, cumin & 2 tbsp curd", "தேங்காய், சீரகம் & தயிர்", "3 tbsp", "3 மேசைக்கரண்டி", R.drawable.ic_ing_curd)
            ),
            steps = listOf(
                PcosPrepStep(1, "Steam Avial Veggies", "காய்கறி வேகவைக்கவும்", "Simmer chopped avial veggies with turmeric, green chili, and salt until tender.", "அவியல் காய்கறிகளை மஞ்சள், பச்சை மிளகாய் சேர்த்து வேகவிடவும்."),
                PcosPrepStep(2, "Finish Avial", "அவியல் முடிக்கவும்", "Stir in coarsely ground coconut-cumin paste, curd, curry leaves, and 1 tsp coconut oil.", "அரைத்த தேங்காய்-சீரகம், தயிர், கறிவேப்பிலை மற்றும் தேங்காய் எண்ணெய் சேர்த்து இறக்கவும்."),
                PcosPrepStep(3, "Roast Adai", "அடை சுடவும்", "Cook 2 crisp lentil adais on a medium griddle.", "2 பருப்பு அடைகளை மிதமான தீயில் சுட்டு எடுக்கவும்."),
                PcosPrepStep(4, "Serve Classic Duo", "பரிமாறவும்", "Serve warm adais with generous vegetable avial.", "சூடான அடையை அவியலுடன் பரிமாறவும்.")
            ),
            suitableAlternativeKeys = listOf("ragi_roti_surakkai_dal", "besan_chilla_pcos")
        ),
        PcosMealRecipe(
            id = 5303,
            mealKey = "millet_veg_khichdi_rasam",
            category = "DINNER",
            titleEn = "Foxtail Millet & Vegetable Khichdi with Warm Rasam",
            titleTa = "தினை காய்கறி கிச்சடி & மிளகு ரசம்",
            summaryEn = "Light one-pot millet khichdi with carrots and peas paired with soothing garlic-pepper rasam.",
            summaryTa = "கேரட், பட்டாணி சேர்த்த தினை கிச்சடி மற்றும் சூடான மிளகு-பூண்டு ரசம்.",
            prepTimeMinutes = 20,
            calories = 380,
            proteinGrams = 14,
            fiberGrams = 9,
            balanceNoteEn = "Gluten-free millet dinner · warm & easy to digest",
            balanceNoteTa = "லேசான தினை கிச்சடி · இரவு செரிமானத்திற்கு ஏற்றது",
            whyHelpfulEn = "Warm spiced rasam and soft millet khichdi soothe evening bloating and fatigue.",
            whyHelpfulTa = "இரவு வயிறு உப்புசமின்றி லேசாக உணர தினை கிச்சடியும் ரசமும் உதவும்.",
            imageRes = R.drawable.ic_food_khichdi,
            ingredients = listOf(
                PcosIngredientItem("Foxtail millet (Thinai) & yellow moong dal", "தினை & பாசிப்பருப்பு", "⅓ cup + ¼ cup", "⅓ கப் + ¼ கப்", R.drawable.ic_ing_rice),
                PcosIngredientItem("Diced carrot, green peas & beans", "நறுக்கிய கேரட், பட்டாணி, பீன்ஸ்", "¾ cup", "¾ கப்", R.drawable.ic_ing_veggies),
                PcosIngredientItem("Warm tomato pepper rasam", "தக்காளி மிளகு ரசம்", "1 cup", "1 கப்", R.drawable.ic_ing_spices)
            ),
            steps = listOf(
                PcosPrepStep(1, "Cook Millet & Dal", "கிச்சடி வேகவைக்கவும்", "Pressure cook soaked foxtail millet, moong dal, veggies, and turmeric for 3 whistles.", "தினை, பாசிப்பருப்பு, காய்கறி மற்றும் மஞ்சள் சேர்த்து 3 விசில் வேகவிடவும்."),
                PcosPrepStep(2, "Simmer Rasam", "ரசம் வைக்கவும்", "Boil crushed tomato, pepper-cumin-garlic mix, tamarind water, and coriander until aromatic.", "தக்காளி, மிளகு-சீரகம்-பூண்டு மற்றும் புளி நீர் சேர்த்து ரசம் தயாரிக்கவும்."),
                PcosPrepStep(3, "Serve Warm", "பரிமாறவும்", "Serve warm khichdi with a comforting cup of pepper rasam.", "சூடான கிச்சடியை மிளகு ரசத்துடன் பரிமாறவும்.")
            ),
            suitableAlternativeKeys = listOf("ragi_roti_surakkai_dal", "lentil_drumstick_soup_idli")
        ),
        PcosMealRecipe(
            id = 5304,
            mealKey = "palak_dal_phulka_salad",
            category = "DINNER",
            titleEn = "Spinach Dal Tadka with Phulkas & Carrot Salad",
            titleTa = "பாலக்கீரை பருப்பு, கோதுமை சப்பாத்தி & கேரட் சாலட்",
            summaryEn = "Comforting yellow moong dal simmered with spinach, served with two thin phulkas.",
            summaryTa = "பாலக்கீரை சேர்த்த பாசிப்பருப்பு, 2 மெல்லிய சப்பாத்தி மற்றும் கேரட் சாலட்.",
            prepTimeMinutes = 20,
            calories = 400,
            proteinGrams = 16,
            fiberGrams = 9,
            balanceNoteEn = "Iron-rich spinach + dal protein + measured phulkas",
            balanceNoteTa = "பாலக்கீரை இரும்புச்சத்து + பருப்பு புரதம்",
            whyHelpfulEn = "Light yet filling dinner combining plant iron, vitamin C from lemon, and protein.",
            whyHelpfulTa = "இரும்புச்சத்து, புரதம் மற்றும் நார்ச்சத்து நிறைந்த இரவு உணவு.",
            imageRes = R.drawable.ic_food_lentil_spinach,
            containsGluten = true,
            ingredients = listOf(
                PcosIngredientItem("Moong/masoor dal with chopped palak", "பாலக்கீரை & பருப்பு", "1 cup", "1 கப்", R.drawable.ic_ing_spinach),
                PcosIngredientItem("Whole-wheat phulkas", "கோதுமை சப்பாத்தி", "2 thin phulkas", "2 சப்பாத்தி", R.drawable.ic_ing_rice),
                PcosIngredientItem("Grated carrot & lemon salad", "துருவிய கேரட் சாலட்", "½ cup", "½ கப்", R.drawable.ic_ing_veggies)
            ),
            steps = listOf(
                PcosPrepStep(1, "Cook Dal", "பருப்பு சமைக்கவும்", "Boil moong dal with turmeric and garlic until soft.", "பாசிப்பருப்பை மஞ்சள், பூண்டு சேர்த்து வேகவிடவும்."),
                PcosPrepStep(2, "Simmer Spinach", "பாலக்கீரை சேர்க்கவும்", "Fold in chopped spinach and simmer 4 minutes; finish with cumin tempering.", "பாலக்கீரை சேர்த்து 4 நிமிடம் வேகவைத்து சீரகம் தாளிக்கவும்."),
                PcosPrepStep(3, "Serve with Phulkas", "பரிமாறவும்", "Serve warm with 2 thin phulkas and lemon-tossed carrot salad.", "2 சப்பாத்தி மற்றும் கேரட் சாலட்டுடன் பரிமாறவும்.")
            ),
            suitableAlternativeKeys = listOf("ragi_roti_surakkai_dal", "besan_chilla_pcos")
        ),
        PcosMealRecipe(
            id = 5305,
            mealKey = "besan_chilla_pcos",
            category = "DINNER",
            titleEn = "Vegetable Besan Chilla with Fresh Mint Chutney",
            titleTa = "காய்கறி கடலை மாவு தோசை & புதினா சட்னி",
            summaryEn = "Two savory chickpea-flour pancakes mixed with onion, tomato, grated carrot, and gentle spices, served with fresh mint-coriander chutney.",
            summaryTa = "வெங்காயம், தக்காளி, கேரட் மற்றும் மிதமான மசாலா சேர்த்த கடலை மாவு தோசை & புதிய புதினா சட்னி.",
            prepTimeMinutes = 20,
            calories = 345,
            proteinGrams = 15,
            fiberGrams = 8,
            balanceNoteEn = "Wheat-free chickpea flour base · high protein & light",
            balanceNoteTa = "கடலை மாவு புரதம் + காய்கறிகள் · இரவுக்கு ஏற்றது",
            whyHelpfulEn = "Chickpea flour cooks in ~15–20 minutes and delivers steady plant protein and fiber without heaviness.",
            whyHelpfulTa = "15–20 நிமிடத்தில் தயாராகும் புரதச்சத்து மிக்க இலகுவான சத்தான உணவு.",
            imageRes = R.drawable.ic_food_besan_chilla,
            ingredients = listOf(
                PcosIngredientItem("Besan (chickpea / gram flour)", "கடலை மாவு", "¾ cup", "¾ கப்", R.drawable.ic_ing_besan),
                PcosIngredientItem("Onion (finely chopped)", "பொடியாக நறுக்கிய வெங்காயம்", "2 tbsp", "2 மேசைக்கரண்டி", R.drawable.ic_ing_veggies),
                PcosIngredientItem("Tomato (finely chopped)", "நறுக்கிய தக்காளி", "2 tbsp", "2 மேசைக்கரண்டி", R.drawable.ic_ing_veggies),
                PcosIngredientItem("Carrot (finely grated)", "துருவிய கேரட்", "3 tbsp", "3 மேசைக்கரண்டி", R.drawable.ic_ing_veggies),
                PcosIngredientItem("Fresh coriander leaves (chilla + chutney)", "கொத்தமல்லி இலை", "2 tbsp + ½ cup", "2 மேசைக்கரண்டி + ½ கப்", R.drawable.ic_ing_spinach),
                PcosIngredientItem("Green chilli (optional)", "பச்சை மிளகாய் (விருப்பம்)", "½–1 small", "½–1 சிறியது", R.drawable.ic_ing_veggies),
                PcosIngredientItem("Turmeric, cumin & ajwain", "மஞ்சள், சீரகம் & ஓமம்", "¼ tsp + ½ tsp + ¼ tsp", "¼ + ½ + ¼ தேக்கரண்டி", R.drawable.ic_ing_spices),
                PcosIngredientItem("Salt & water (for batter)", "உப்பு & தண்ணீர் (மாவுக்கு)", "To taste + ½–⅔ cup", "தேவைக்கேற்ப + ½–⅔ கப்", R.drawable.ic_ing_default),
                PcosIngredientItem("Cooking oil or ghee", "சமையல் எண்ணெய் / நெய்", "1–1½ tsp", "1–1½ தேக்கரண்டி", R.drawable.ic_ing_oil_ghee),
                PcosIngredientItem("Mint Chutney: mint, lemon juice, salt & water", "புதினா சட்னி: புதினா, எலுமிச்சை, உப்பு, நீர்", "½ cup mint + 1 tbsp lemon + 2–3 tbsp water", "½ கப் புதினா + 1 மேசைக்கரண்டி எலுமிச்சை", R.drawable.ic_ing_lemon)
            ),
            steps = listOf(
                PcosPrepStep(1, "Whisk Batter", "மாவு கலக்கவும்", "Whisk besan, turmeric, cumin, ajwain, and salt with ½–⅔ cup water into a smooth lump-free batter; rest 5 minutes.", "கடலை மாவில் மஞ்சள், சீரகம், ஓமம், உப்பு மற்றும் தண்ணீர் சேர்த்து கட்டியில்லாமல் கரைத்து 5 நிமிடம் வைக்கவும்."),
                PcosPrepStep(2, "Mix Finely Chopped Veggies", "காய்கறி சேர்க்கவும்", "Fold finely chopped onion, tomato, grated carrot, coriander, and optional green chilli into the rested batter.", "பொடியாக நறுக்கிய வெங்காயம், தக்காளி, துருவிய கேரட், கொத்தமல்லி சேர்த்துக் கலக்கவும்."),
                PcosPrepStep(3, "Prepare Mint Chutney", "புதினா சட்னி அரைக்கவும்", "Blend ½ cup mint leaves, ½ cup coriander, lemon juice, pinch of salt, optional green chilli, and 2–3 tbsp water until smooth.", "புதினா, கொத்தமல்லி, எலுமிச்சை சாறு, உப்பு மற்றும் 2–3 மேசைக்கரண்டி நீர் சேர்த்து அரைக்கவும்."),
                PcosPrepStep(4, "Preheat Pan & Spread Batter", "தோசைக்கல்லில் ஊற்றவும்", "Warm a non-stick or iron tawa on medium-low heat, brush ½ tsp oil, pour 1 ladle batter, and spread gently into a thin circle.", "மிதமான தீயில் தவாவை சூடாக்கி ½ தேக்கரண்டி எண்ணெய் தடவி மாவை வட்டமாகப் பரப்பவும்."),
                PcosPrepStep(5, "Cook & Flip Both Sides", "இருபுறமும் திருப்பிச் சுடவும்", "Cook 2–3 mins until top sets dry and edges lift, flip gently, drizzle drops of oil, and cook 1½–2 mins until golden.", "2–3 நிமிடம் வேகவிட்டு மேற்புறம் உலர்ந்ததும் திருப்பிப் போட்டு 2 நிமிடம் பொன்னிறமாகச் சுடவும்."),
                PcosPrepStep(6, "Serve Warm", "சூடாகப் பரிமாறவும்", "Serve 2 warm besan chillas immediately with fresh mint-coriander chutney.", "புதிய புதினா சட்னியுடன் சூடாகப் பரிமாறவும்.")
            ),
            suitableAlternativeKeys = listOf("adai_avial", "millet_veg_khichdi_rasam")
        ),
        PcosMealRecipe(
            id = 5306,
            mealKey = "lentil_drumstick_soup_idli",
            category = "DINNER",
            titleEn = "Moong & Drumstick Vegetable Soup with 2 Ragi Idlis",
            titleTa = "பாசிப்பருப்பு முருங்கைக்காய் சூப் & 2 கேழ்வரகு இட்லி",
            summaryEn = "Nourishing spiced yellow dal and drumstick soup paired with two soft steamed ragi idlis.",
            summaryTa = "சத்து நிறைந்த பாசிப்பருப்பு-முருங்கைக்காய் சூப் மற்றும் 2 ஆவியில் வெந்த கேழ்வரகு இட்லி.",
            prepTimeMinutes = 20,
            calories = 335,
            proteinGrams = 14,
            fiberGrams = 8,
            balanceNoteEn = "Warm hydrating soup + steamed fermented millet · gentle dinner",
            balanceNoteTa = "சூடான சூப் + கேழ்வரகு இட்லி",
            whyHelpfulEn = "An ultra-gentle, comforting dinner option that hydrates and digests easily.",
            whyHelpfulTa = "இரவு நேரத்தில் வயிற்றுக்கு இதமாகவும் சத்துள்ளதாகவும் இருக்கும்.",
            imageRes = R.drawable.ic_food_idli_sambar,
            ingredients = listOf(
                PcosIngredientItem("Moong dal, carrot & drumstick pulp soup", "பாசிப்பருப்பு முருங்கை சூப்", "1.5 cups", "1.5 கப்", R.drawable.ic_ing_lentil),
                PcosIngredientItem("Steamed ragi idlis", "கேழ்வரகு இட்லி", "2 idlis", "2 இட்லி", R.drawable.ic_ing_rice),
                PcosIngredientItem("Crushed black pepper, garlic & coriander", "மிளகு, பூண்டு, கொத்தமல்லி", "1 tsp", "1 தேக்கரண்டி", R.drawable.ic_ing_spices)
            ),
            steps = listOf(
                PcosPrepStep(1, "Simmer Soup", "சூப் தயாரிக்கவும்", "Boil moong dal, carrot, onion, garlic, and drumstick pieces; blend lightly or mash pulp.", "பாசிப்பருப்பு, கேரட், பூண்டு, முருங்கை சேர்த்து வேகவைத்து மசிக்கவும்."),
                PcosPrepStep(2, "Season", "மிளகு சேர்க்கவும்", "Simmer with black pepper, cumin, and fresh coriander leaves.", "மிளகுத் தூள், சீரகம் மற்றும் கொத்தமல்லி சேர்த்து கொதிக்கவிடவும்."),
                PcosPrepStep(3, "Serve with Ragi Idlis", "இட்லியுடன் பரிமாறவும்", "Serve steaming soup alongside 2 warm steamed ragi idlis.", "சூடான 2 கேழ்வரகு இட்லிகளுடன் பரிமாறவும்.")
            ),
            suitableAlternativeKeys = listOf("millet_veg_khichdi_rasam", "besan_chilla_pcos")
        ),
        PcosMealRecipe(
            id = 5307,
            mealKey = "paneer_bellpepper_phulka",
            category = "DINNER",
            titleEn = "Paneer & Bell Pepper Skillet with 2 Soft Phulkas",
            titleTa = "பன்னீர் குடைமிளகாய் வறுவல் & 2 கோதுமை சப்பாத்தி",
            summaryEn = "Lightly sautéed paneer cubes and crunchy colorful capsicum with two whole-wheat phulkas.",
            summaryTa = "வண்ண குடைமிளகாய் சேர்த்த பன்னீர் வறுவல் மற்றும் 2 கோதுமை சப்பாத்தி.",
            prepTimeMinutes = 20,
            calories = 410,
            proteinGrams = 19,
            fiberGrams = 7,
            balanceNoteEn = "High-protein vegetarian dinner · minimal oil",
            balanceNoteTa = "புரதச்சத்து நிறைந்த பன்னீர் இரவு உணவு",
            whyHelpfulEn = "Satisfying protein + vitamin C peppers keeps late-evening snack cravings away.",
            whyHelpfulTa = "இரவு பசியின்றி நல்ல புரதத்தைத் தரும் சுவையான உணவு.",
            imageRes = R.drawable.ic_food_paneer,
            containsDairy = true,
            containsGluten = true,
            ingredients = listOf(
                PcosIngredientItem("Fresh paneer cubes", "பன்னீர் துண்டுகள்", "85 g", "85 கிராம்", R.drawable.ic_ing_curd),
                PcosIngredientItem("Red, yellow & green bell peppers + onion", "குடைமிளகாய் & வெங்காயம்", "1 cup", "1 கப்", R.drawable.ic_ing_veggies),
                PcosIngredientItem("Whole-wheat phulkas", "கோதுமை சப்பாத்தி", "2 phulkas", "2 சப்பாத்தி", R.drawable.ic_ing_rice),
                PcosIngredientItem("Kasuri methi, cumin & turmeric", "கஸ்தூரி மேத்தி, சீரகம், மஞ்சள்", "1 tsp", "1 தேக்கரண்டி", R.drawable.ic_ing_spices)
            ),
            steps = listOf(
                PcosPrepStep(1, "Sauté Peppers", "குடைமிளகாய் வதக்கவும்", "Stir-fry diced bell peppers and onion on medium-high heat in 1 tsp oil so they stay crisp.", "குடைமிளகாய் மற்றும் வெங்காயத்தை 1 தேக்கரண்டி எண்ணெயில் மொறுமொறுப்பாக வதக்கவும்."),
                PcosPrepStep(2, "Toss Paneer & Spices", "பன்னீர் சேர்க்கவும்", "Add paneer cubes, turmeric, cumin, and crushed kasuri methi; toss gently 3 minutes.", "பன்னீர், மஞ்சள், சீரகம், கஸ்தூரி மேத்தி சேர்த்து 3 நிமிடம் கிளறவும்."),
                PcosPrepStep(3, "Serve with Phulkas", "சப்பாத்தியுடன் பரிமாறவும்", "Serve warm alongside 2 whole-wheat phulkas.", "சூடான 2 கோதுமை சப்பாத்திகளுடன் பரிமாறவும்.")
            ),
            suitableAlternativeKeys = listOf("palak_dal_phulka_salad", "egg_curry_phulka", "besan_chilla_pcos")
        ),
        PcosMealRecipe(
            id = 5308,
            mealKey = "egg_curry_phulka",
            category = "DINNER",
            titleEn = "Pepper-Onion Boiled Egg Roast with 2 Phulkas",
            titleTa = "மிளகு முட்டை மசாலா & 2 கோதுமை சப்பாத்தி",
            summaryEn = "Hard-boiled eggs tossed in a light Tamil onion-tomato-pepper masala with whole-wheat phulkas.",
            summaryTa = "வெங்காயம், தக்காளி, மிளகு சேர்த்த முட்டை மசாலா மற்றும் 2 கோதுமை சப்பாத்தி.",
            prepTimeMinutes = 20,
            calories = 400,
            proteinGrams = 18,
            fiberGrams = 6,
            balanceNoteEn = "Whole egg protein + minimal oil masala + phulkas",
            balanceNoteTa = "முட்டை புரதம் + அளவான கோதுமை சப்பாத்தி",
            whyHelpfulEn = "Easy high-protein dinner option for non-vegetarians and eggetarians.",
            whyHelpfulTa = "முட்டை உண்பவர்களுக்கு எளிதில் செய்யக்கூடிய புரதச்சத்து இரவு உணவு.",
            imageRes = R.drawable.ic_food_egg_bhurji,
            isVegetarian = false,
            containsEgg = true,
            containsGluten = true,
            ingredients = listOf(
                PcosIngredientItem("Boiled eggs (halved)", "வேகவைத்த முட்டை", "2 eggs", "2 முட்டை", R.drawable.ic_ing_default),
                PcosIngredientItem("Onion, tomato, ginger & curry leaves", "வெங்காயம், தக்காளி, கறிவேப்பிலை", "¾ cup", "¾ கப்", R.drawable.ic_ing_veggies),
                PcosIngredientItem("Black pepper, fennel & turmeric", "மிளகு, சோம்பு, மஞ்சள்", "1 tsp", "1 தேக்கரண்டி", R.drawable.ic_ing_spices),
                PcosIngredientItem("Whole-wheat phulkas", "கோதுமை சப்பாத்தி", "2 phulkas", "2 சப்பாத்தி", R.drawable.ic_ing_rice)
            ),
            steps = listOf(
                PcosPrepStep(1, "Sauté Masala", "மசாலா வதக்கவும்", "Sauté sliced onion, ginger, curry leaves, and chopped tomato with turmeric and fennel.", "வெங்காயம், இஞ்சி, கறிவேப்பிலை, தக்காளி மற்றும் மசாலா வதக்கவும்."),
                PcosPrepStep(2, "Fold Eggs", "முட்டை சேர்க்கவும்", "Add halved boiled eggs, crushed black pepper, and toss 2 minutes to coat.", "வேகவைத்த முட்டை மற்றும் மிளகுத் தூள் சேர்த்து 2 நிமிடம் பிரட்டவும்."),
                PcosPrepStep(3, "Serve Warm", "பரிமாறவும்", "Serve warm with 2 freshly cooked phulkas.", "சூடான 2 சப்பாத்திகளுடன் பரிமாறவும்.")
            ),
            suitableAlternativeKeys = listOf("palak_dal_phulka_salad", "besan_chilla_pcos")
        )
    )

    fun filterSuitableRecipes(
        recipes: List<PcosMealRecipe>,
        dietaryPreference: String,
        allergies: List<String>,
        restrictions: List<String>,
        dislikedFoods: List<String>
    ): List<PcosMealRecipe> {
        val prefLower = dietaryPreference.lowercase(Locale.ENGLISH)
        val combinedBlocked = (allergies + restrictions + dislikedFoods)
            .map { it.trim().lowercase(Locale.ENGLISH) }
            .filter { it.isNotEmpty() && it != "none" && !it.startsWith("none ") }

        val wantsVegan = prefLower.contains("vegan")
        val wantsVegOnly = wantsVegan ||
                (prefLower.contains("vegetarian") && !prefLower.contains("non-veg") && !prefLower.contains("non vegetarian")) ||
                prefLower.contains("pure veg")
        val allowsEgg = !wantsVegOnly && !wantsVegan &&
                combinedBlocked.none { it.contains("egg") }
        val allowsMeatFish = !wantsVegOnly && !wantsVegan &&
                !prefLower.contains("eggetarian")

        val noDairy = wantsVegan || combinedBlocked.any {
            it.contains("dairy") || it.contains("milk") || it.contains("lactose") || it.contains("curd") || it.contains("paneer")
        }
        val noGluten = combinedBlocked.any {
            it.contains("gluten") || it.contains("wheat") || it.contains("chapati") || it.contains("roti")
        }
        val noFish = !allowsMeatFish || combinedBlocked.any { it.contains("fish") || it.contains("seafood") }
        val noChicken = !allowsMeatFish || combinedBlocked.any { it.contains("chicken") || it.contains("meat") }
        val noSoy = combinedBlocked.any { it.contains("soy") || it.contains("tofu") }
        val noEgg = !allowsEgg || combinedBlocked.any { it.contains("egg") }

        val filtered = recipes.filter { meal ->
            if (wantsVegOnly && !meal.isVegetarian) return@filter false
            if (noEgg && meal.containsEgg) return@filter false
            if (noFish && meal.containsFish) return@filter false
            if (noChicken && meal.containsChicken) return@filter false
            if (noDairy && meal.containsDairy) return@filter false
            if (noGluten && meal.containsGluten) return@filter false
            if (noSoy && meal.containsSoy) return@filter false

            val searchable = (meal.titleEn + " " + meal.ingredients.joinToString(" ") { it.nameEn }).lowercase(Locale.ENGLISH)
            val hitsDisliked = combinedBlocked.any { blocked ->
                when {
                    blocked.contains("mushroom") -> searchable.contains("mushroom")
                    blocked.contains("peanut") -> searchable.contains("peanut")
                    blocked.contains("brinjal") || blocked.contains("eggplant") -> searchable.contains("brinjal")
                    blocked.contains("okra") || blocked.contains("bhindi") -> searchable.contains("okra") || searchable.contains("bhindi")
                    blocked.contains("paneer") -> searchable.contains("paneer")
                    blocked.contains("beetroot") -> searchable.contains("beetroot")
                    else -> blocked.length > 3 && searchable.contains(blocked)
                }
            }
            !hitsDisliked
        }
        return if (filtered.isNotEmpty()) filtered else recipes.filter { it.isVegetarian && !it.containsDairy && !it.containsGluten }
    }

    fun buildWeeklyPlan(
        dietaryPreference: String = "Vegetarian",
        allergies: List<String> = emptyList(),
        restrictions: List<String> = emptyList(),
        dislikedFoods: List<String> = emptyList(),
        slotOverrides: Map<Pair<Int, String>, String> = emptyMap()
    ): List<PcosDayPlan> {
        val suitable = filterSuitableRecipes(allPcosRecipes, dietaryPreference, allergies, restrictions, dislikedFoods)
        val breakfasts = suitable.filter { it.category == "BREAKFAST" }.ifEmpty { allPcosRecipes.filter { it.category == "BREAKFAST" && it.isVegetarian } }
        val lunches = suitable.filter { it.category == "LUNCH" }.ifEmpty { allPcosRecipes.filter { it.category == "LUNCH" && it.isVegetarian } }
        val snacks = suitable.filter { it.category == "SNACK" }.ifEmpty { allPcosRecipes.filter { it.category == "SNACK" && it.isVegetarian } }
        val dinners = suitable.filter { it.category == "DINNER" }.ifEmpty { allPcosRecipes.filter { it.category == "DINNER" && it.isVegetarian } }

        val themes = listOf(
            "Pearl Millet & Greens Kickoff" to "கம்பு & கீரை ஆரோக்கிய தொடக்கம்",
            "Plant Protein & Kollu Balance" to "பயறு புரதம் & கொள்ளு சமநிலை",
            "Steamed Millet & Gut Comfort" to "சிறுதானிய இட்லி & செரிமான ஆதரவு",
            "Chana, Dal & Iron Focus" to "கொண்டைக்கடலை & இரும்புச்சத்து நாள்",
            "Methi, Chickpea & Fresh Herbs" to "வெந்தயக்கீரை & புரத உணவு நாள்",
            "Leafy Greens & Light Hydration" to "முருங்கைக்கீரை & நீர்ச்சத்து நாள்",
            "Wholesome Variety & Recovery" to "பன்முக ஊட்டச்சத்து & ஓய்வு நாள்"
        )

        return (1..7).map { day ->
            val idx = day - 1
            val defaultB = breakfasts[idx % breakfasts.size]
            val defaultL = lunches[idx % lunches.size]
            val defaultS = snacks[idx % snacks.size]
            val defaultD = dinners[idx % dinners.size]

            val overrideB = slotOverrides[day to "BREAKFAST"]?.let { findRecipeByTitleOrKey(it) }
            val overrideL = slotOverrides[day to "LUNCH"]?.let { findRecipeByTitleOrKey(it) }
            val overrideS = slotOverrides[day to "SNACK"]?.let { findRecipeByTitleOrKey(it) }
            val overrideD = slotOverrides[day to "DINNER"]?.let { findRecipeByTitleOrKey(it) }

            val theme = themes[idx]
            PcosDayPlan(
                dayNumber = day,
                dayLabelEn = "Day $day",
                dayLabelTa = "நாள் $day",
                themeEn = theme.first,
                themeTa = theme.second,
                breakfast = overrideB ?: defaultB,
                lunch = overrideL ?: defaultL,
                snack = overrideS ?: defaultS,
                dinner = overrideD ?: defaultD
            )
        }
    }

    fun getAlternativesForSlot(
        category: String,
        currentTitleOrKey: String,
        dietaryPreference: String = "Vegetarian",
        allergies: List<String> = emptyList(),
        restrictions: List<String> = emptyList(),
        dislikedFoods: List<String> = emptyList()
    ): List<PcosMealRecipe> {
        val normCat = when {
            category.contains("Break", ignoreCase = true) -> "BREAKFAST"
            category.contains("Lunch", ignoreCase = true) -> "LUNCH"
            category.contains("Snack", ignoreCase = true) -> "SNACK"
            category.contains("Dinner", ignoreCase = true) -> "DINNER"
            else -> "BREAKFAST"
        }
        val suitable = filterSuitableRecipes(allPcosRecipes, dietaryPreference, allergies, restrictions, dislikedFoods)
            .filter { it.category == normCat }
        val cleanQuery = currentTitleOrKey.trim().lowercase(Locale.ENGLISH)
        return suitable.filterNot {
            it.mealKey.equals(cleanQuery, ignoreCase = true) ||
                it.titleEn.equals(cleanQuery, ignoreCase = true) ||
                it.titleTa.equals(cleanQuery, ignoreCase = true)
        }
    }

    fun findRecipeByTitleOrKey(query: String): PcosMealRecipe? {
        val clean = query.trim().lowercase(Locale.ENGLISH)
        if (clean.isEmpty()) return null
        return allPcosRecipes.firstOrNull { r ->
            r.mealKey.equals(clean, ignoreCase = true) ||
                r.titleEn.equals(clean, ignoreCase = true) ||
                r.titleTa.equals(clean, ignoreCase = true) ||
                r.titleEn.lowercase(Locale.ENGLISH).contains(clean) ||
                clean.contains(r.titleEn.lowercase(Locale.ENGLISH))
        } ?: when {
            "besan" in clean && "chilla" in clean -> allPcosRecipes.firstOrNull { it.mealKey == "besan_chilla_pcos" }
            "kambu" in clean -> allPcosRecipes.firstOrNull { it.mealKey == "kambu_dosai_mint" }
            "pesarattu" in clean -> allPcosRecipes.firstOrNull { it.mealKey == "pesarattu_ginger" }
            "ragi" in clean && "idli" in clean -> allPcosRecipes.firstOrNull { it.mealKey == "ragi_idli_sambar" }
            "pongal" in clean -> allPcosRecipes.firstOrNull { it.mealKey == "thinai_ven_pongal" }
            "thepla" in clean -> allPcosRecipes.firstOrNull { it.mealKey == "methi_thepla_curd" }
            "keerai" in clean || "kootu" in clean -> allPcosRecipes.firstOrNull { it.mealKey == "handpounded_keerai_kootu" }
            "kollu" in clean -> allPcosRecipes.firstOrNull { it.mealKey == "kollu_rasam_thoran" }
            "sundal" in clean -> allPcosRecipes.firstOrNull { it.mealKey == "karamani_sundal" }
            "khichdi" in clean -> allPcosRecipes.firstOrNull { it.mealKey == "moong_khichdi_bhindi" }
            "lentil" in clean && "spinach" in clean -> allPcosRecipes.firstOrNull { it.mealKey == "palak_dal_phulka_salad" }
            else -> null
        }
    }

    fun toNutritionMealItem(recipe: PcosMealRecipe, lang: String = "en"): NutritionMealItem {
        val isTa = lang == "ta"
        val tags = buildList {
            add(if (isTa) "PCOS ஆதரவு" else "PCOS Supportive")
            add(if (recipe.isVegetarian) (if (isTa) "சைவம்" else "Vegetarian") else (if (isTa) "அசைவம்" else "Non-Vegetarian"))
            add("${recipe.prepTimeMinutes} min")
        }
        val altSummary = recipe.suitableAlternativeKeys
            .mapNotNull { key -> findRecipeByTitleOrKey(key) }
            .joinToString(", ") { if (isTa) it.titleTa else it.titleEn }
            .ifBlank { if (isTa) "மற்ற சிறுதானிய / பருப்பு உணவுகள்" else "Other millet or lentil-based options" }

        return NutritionMealItem(
            id = recipe.id,
            mealKey = recipe.mealKey,
            category = recipe.category,
            title = if (isTa) recipe.titleTa else recipe.titleEn,
            description = if (isTa) recipe.summaryTa else recipe.summaryEn,
            ingredientsSummary = recipe.ingredients.joinToString(", ") { if (isTa) it.nameTa else it.nameEn },
            nutritionHighlight = "${if (isTa) recipe.balanceNoteTa else recipe.balanceNoteEn} · ~${recipe.calories} kcal",
            kcal = recipe.calories.toString(),
            protein = "${recipe.proteinGrams} g",
            fiber = "${recipe.fiberGrams} g",
            tags = tags,
            ingredients = recipe.ingredients.map {
                if (isTa) "${it.nameTa} - ${it.quantityTa}" else "${it.nameEn} - ${it.quantityEn}"
            },
            instructions = recipe.steps.map {
                NutritionStep(
                    stepNumber = it.stepNumber,
                    title = if (isTa) it.titleTa else it.titleEn,
                    description = if (isTa) it.instructionTa else it.instructionEn
                )
            },
            substitutionsText = if (isTa) "மாற்று உணவுகள்: $altSummary" else "Suitable swaps: $altSummary"
        )
    }
}
