package com.simats.enhancedcyclecareai.domain.media

import androidx.annotation.DrawableRes
import androidx.annotation.RawRes
import com.simats.enhancedcyclecareai.R
import java.net.URLEncoder
import java.util.Locale

data class MediaAsset(
    @DrawableRes val photoRes: Int,
    @RawRes val videoRawRes: Int? = null,
    val videoStreamUrl: String? = null,
    val videoLabelEn: String = "",
    val videoLabelTa: String = "",
    val attributionText: String,
    val externalVideoQuery: String
) {
    val hasEmbeddedVideo: Boolean
        get() = videoRawRes != null || !videoStreamUrl.isNullOrBlank()

    fun buildExternalYouTubeSearchUrl(): String {
        val encoded = try {
            URLEncoder.encode(externalVideoQuery, "UTF-8")
        } catch (_: Exception) {
            externalVideoQuery.replace(" ", "+")
        }
        return "https://www.youtube.com/results?search_query=$encoded"
    }
}

/**
 * Controlled single source of truth for verified photographs, bundled/open-licensed
 * demonstration videos, and license attributions used across PCOS Exercise Care and
 * PCOS Nutrition Care.
 */
object MediaCatalog {

    private val exerciseAssets: Map<String, MediaAsset> = mapOf(
        "pcos_walk_liss" to MediaAsset(
            photoRes = R.drawable.photo_ex_walking,
            videoRawRes = null,
            videoLabelEn = "",
            videoLabelTa = "",
            attributionText = "Photo: Wikimedia Commons · Automatic Step Counter Mode",
            externalVideoQuery = ""
        ),
        "pcos_step_march" to MediaAsset(
            photoRes = R.drawable.photo_ex_breathing,
            videoRawRes = null,
            videoLabelEn = "",
            videoLabelTa = "",
            attributionText = "Photo: Wikimedia Commons · Automatic Step Counter Mode",
            externalVideoQuery = ""
        ),
        "pcos_pelvic_tilt_bridge" to MediaAsset(
            photoRes = R.drawable.photo_ex_pelvic_tilt,
            videoRawRes = R.raw.video_ex_pilates_stretch,
            videoLabelEn = "Women's Mat Pelvic Release & Breath Video (WebM)",
            videoLabelTa = "பெண்களுக்கான இடுப்பு தளர்வு & சுவாச வீடியோ",
            attributionText = "Photo: Wikimedia Commons · Video: Home Pilates Class (CC BY 3.0)",
            externalVideoQuery = "women gentle pelvic tilt lower back stress relief stretch"
        ),
        "pcos_cobra_stretch" to MediaAsset(
            photoRes = R.drawable.photo_ex_cobra,
            videoRawRes = R.raw.video_ex_yoga_flow,
            videoLabelEn = "Gentle Cobra Stretch Yoga Demo (WebM)",
            videoLabelTa = "மென்மையான புஜங்காசனம் நீட்சி வீடியோ",
            attributionText = "Photo: Nina Mel (CC BY 3.0) · Video: Yoga Series (CC BY-SA 3.0)",
            externalVideoQuery = "bhujangasana gentle cobra pose for pcos stress relief"
        ),
        "pcos_seated_stretch" to MediaAsset(
            photoRes = R.drawable.photo_ex_seated_stretch,
            videoRawRes = R.raw.video_ex_pilates_stretch,
            videoLabelEn = "Seated Head-to-Knee Stretch Demo (WebM)",
            videoLabelTa = "அமர்ந்த நிலை கால் நீட்சி வீடியோ",
            attributionText = "Photo: Nina Mel (CC BY 3.0) · Video: Home Pilates Class (CC BY 3.0)",
            externalVideoQuery = "janu sirsasana gentle seated hamstring stretch women yoga"
        ),
        "pcos_ankle_hamstring_stretch" to MediaAsset(
            photoRes = R.drawable.photo_ex_stretch_mat,
            videoRawRes = R.raw.video_ex_pilates_stretch,
            videoLabelEn = "Gentle Mat Leg & Back Unwind Demo (WebM)",
            videoLabelTa = "பாய் கால் & முதுகு தளர்வு வீடியோ",
            attributionText = "Photo: Shixart1985 (CC BY 2.0) · Video: Home Pilates Class (CC BY 3.0)",
            externalVideoQuery = "gentle mat hamstring knee to chest stretch women stress relief"
        ),
        "pcos_hip_pelvic_stretch" to MediaAsset(
            photoRes = R.drawable.photo_ex_butterfly,
            videoRawRes = R.raw.video_ex_yoga_flow,
            videoLabelEn = "Seated Butterfly Pelvic Stretch Demo (WebM)",
            videoLabelTa = "பட்டாம்பூச்சி இடுப்பு நீட்சி வீடியோ",
            attributionText = "Photo: Wikimedia Commons · Video: Yoga Series (CC BY-SA 3.0)",
            externalVideoQuery = "seated butterfly baddha konasana stretch pcos women"
        ),
        "pcos_neck_shoulder_stretch" to MediaAsset(
            photoRes = R.drawable.photo_ex_cat_cow,
            videoRawRes = R.raw.video_ex_yoga_flow,
            videoLabelEn = "Cat-Cow Spine & Shoulder Unwind Demo (WebM)",
            videoLabelTa = "பூனை-பசு முதுகு & தோள் நீட்சி வீடியோ",
            attributionText = "Photo: Mary O'Neill (Public Domain) · Video: Yoga Series (CC BY-SA 3.0)",
            externalVideoQuery = "cat cow neck shoulder stretch women pcos stress relief"
        ),
        "pcos_yoga_tadasana" to MediaAsset(
            photoRes = R.drawable.photo_ex_tadasana,
            videoRawRes = R.raw.video_ex_yoga_flow,
            videoLabelEn = "Mountain Stretch Yoga Demo (WebM)",
            videoLabelTa = "தாடாசனம் யோகா வீடியோ",
            attributionText = "Photo: Nina Mel (CC BY 3.0) · Video: Yoga Series (CC BY-SA 3.0)",
            externalVideoQuery = "tadasana mountain pose gentle stretch women yoga"
        ),
        "pcos_yoga_trikonasana" to MediaAsset(
            photoRes = R.drawable.photo_ex_trikonasana,
            videoRawRes = R.raw.video_ex_yoga_flow,
            videoLabelEn = "Side Stretch Triangle Yoga Demo (WebM)",
            videoLabelTa = "திரிகோணாசனம் பக்கவாட்டு நீட்சி வீடியோ",
            attributionText = "Photo: Nina Mel (CC BY 3.0) · Video: Yoga Series (CC BY-SA 3.0)",
            externalVideoQuery = "trikonasana triangle pose gentle women yoga stretch"
        ),
        "pcos_yoga_vrikshasana" to MediaAsset(
            photoRes = R.drawable.photo_ex_vrikshasana,
            videoRawRes = R.raw.video_ex_yoga_flow,
            videoLabelEn = "Calm Tree Balance Yoga Demo (WebM)",
            videoLabelTa = "விருக்ஷாசனம் சமநிலை யோகா வீடியோ",
            attributionText = "Photo: Nina Mel (CC BY 3.0) · Video: Yoga Series (CC BY-SA 3.0)",
            externalVideoQuery = "vrikshasana tree pose beginner women yoga calm balance"
        ),
        "pcos_yoga_legs_wall" to MediaAsset(
            photoRes = R.drawable.photo_ex_viparita_karani,
            videoRawRes = R.raw.video_ex_pilates_stretch,
            videoLabelEn = "Restorative Legs-Up-Wall Yoga Demo (WebM)",
            videoLabelTa = "சுவர் மீது கால் உயர்த்தும் அமைதி யோகா வீடியோ",
            attributionText = "Photo: Nina Mel (CC BY 3.0) · Video: Home Pilates Class (CC BY 3.0)",
            externalVideoQuery = "viparita karani legs up the wall restorative yoga women"
        ),
        "pcos_yoga_butterfly" to MediaAsset(
            photoRes = R.drawable.photo_ex_butterfly,
            videoRawRes = R.raw.video_ex_yoga_flow,
            videoLabelEn = "Reclined Butterfly Yoga Flow Demo (WebM)",
            videoLabelTa = "பட்டாம்பூச்சி யோகா வீடியோ",
            attributionText = "Photo: Wikimedia Commons · Video: Yoga Series (CC BY-SA 3.0)",
            externalVideoQuery = "supta baddha konasana reclined butterfly yoga pcos women"
        ),
        "pcos_yoga_childs_pose" to MediaAsset(
            photoRes = R.drawable.photo_ex_child_pose,
            videoRawRes = R.raw.video_ex_yoga_flow,
            videoLabelEn = "Child's Pose Stress-Relief Yoga Demo (WebM)",
            videoLabelTa = "பாலாசனம் மன அமைதி யோகா வீடியோ",
            attributionText = "Photo: Daniel Case (CC BY-SA 3.0) · Video: Yoga Series (CC BY-SA 3.0)",
            externalVideoQuery = "wide knee child pose balasana women stress relief yoga"
        ),
        "pcos_breath_478" to MediaAsset(
            photoRes = R.drawable.photo_ex_breathing,
            videoRawRes = R.raw.video_ex_breathing,
            videoLabelEn = "Calming Nadi Shodhana Breathing Demo (CC0)",
            videoLabelTa = "அமைதி நாடி சுத்தி மூச்சுப்பயிற்சி வீடியோ",
            attributionText = "Photo: Wikimedia Commons · Video: Nadi Shodhana (CC0 Public Domain)",
            externalVideoQuery = "nadi shodhana and 4 7 8 calming breathing guided women"
        ),
        "pcos_relax_body_scan" to MediaAsset(
            photoRes = R.drawable.photo_ex_shavasana,
            videoRawRes = R.raw.video_ex_breathing,
            videoLabelEn = "Evening Slow Breathing & Shavasana Demo (CC0)",
            videoLabelTa = "மாலை மன அமைதி & ஓய்வு வீடியோ",
            attributionText = "Photo: Wikimedia Commons · Video: Nadi Shodhana (CC0 Public Domain)",
            externalVideoQuery = "shavasana guided stress relief relaxation for pcos women"
        )
    )

    fun forExercise(exerciseId: String, titleHint: String = ""): MediaAsset {
        exerciseAssets[exerciseId]?.let { return it }
        val lower = "$exerciseId $titleHint".lowercase(Locale.ENGLISH)
        return when {
            "pelvic" in lower || "tilt" in lower || "bridge" in lower -> exerciseAssets.getValue("pcos_pelvic_tilt_bridge")
            "cobra" in lower || "bhujanga" in lower -> exerciseAssets.getValue("pcos_cobra_stretch")
            "seated" in lower || "hamstring" in lower -> exerciseAssets.getValue("pcos_seated_stretch")
            "walk" in lower || "cardio" in lower || "march" in lower -> exerciseAssets.getValue("pcos_walk_liss")
            "butterfly" in lower || "hip" in lower -> exerciseAssets.getValue("pcos_hip_pelvic_stretch")
            "cat" in lower || "neck" in lower || "shoulder" in lower -> exerciseAssets.getValue("pcos_neck_shoulder_stretch")
            "wall" in lower || "viparita" in lower -> exerciseAssets.getValue("pcos_yoga_legs_wall")
            "child" in lower || "balasana" in lower -> exerciseAssets.getValue("pcos_yoga_childs_pose")
            "breath" in lower || "pranayama" in lower -> exerciseAssets.getValue("pcos_breath_478")
            "rest" in lower || "relax" in lower || "shavasana" in lower -> exerciseAssets.getValue("pcos_relax_body_scan")
            else -> exerciseAssets.getValue("pcos_yoga_childs_pose")
        }
    }

    fun forMeal(mealTitle: String): MediaAsset {
        val lower = mealTitle.lowercase(Locale.ENGLISH)
        return when {
            "idli" in lower || "இட்லி" in lower -> MediaAsset(
                photoRes = R.drawable.photo_food_idli_sambar,
                videoStreamUrl = "https://upload.wikimedia.org/wikipedia/commons/d/dd/Idli_batter_%28cooking%29_2026.webm",
                videoLabelEn = "Idli Batter Preparation Video (CC BY-SA 4.0)",
                videoLabelTa = "இட்லி மாவு தயாரிப்பு வீடியோ",
                attributionText = "Photo & Video: Wikimedia Commons (CC BY-SA 4.0 · Gpkp)",
                externalVideoQuery = "healthy ragi vegetable idli sambar South Indian recipe"
            )
            "pesarattu" in lower || "பெசரட்டு" in lower -> MediaAsset(
                photoRes = R.drawable.photo_food_pesarattu,
                attributionText = "Photo: Wikimedia Commons (CC BY-SA 3.0)",
                externalVideoQuery = "green moong dal pesarattu dosa healthy recipe"
            )
            "adai" in lower || "avial" in lower || "அடை" in lower -> MediaAsset(
                photoRes = R.drawable.photo_food_adai_avial,
                attributionText = "Photo: Sudhan Ram (CC BY-SA 4.0) · Wikimedia Commons",
                externalVideoQuery = "multi lentil adai avial Tamil healthy recipe"
            )
            "dosa" in lower || "dosai" in lower || "தோசை" in lower || "kambu" in lower -> MediaAsset(
                photoRes = R.drawable.photo_food_dosa,
                attributionText = "Photo: Wikimedia Commons (CC BY-SA 4.0)",
                externalVideoQuery = "kambu pearl millet dosai chutney healthy recipe"
            )
            "pongal" in lower || "thinai" in lower || "பொங்கல்" in lower -> MediaAsset(
                photoRes = R.drawable.photo_food_pongal,
                attributionText = "Photo: Wikimedia Commons (CC BY-SA 4.0)",
                externalVideoQuery = "foxtail millet ven pongal South Indian healthy recipe"
            )
            "thepla" in lower || "methi" in lower || "தேப்லா" in lower || "paratha" in lower || "chapati" in lower || "roti" in lower || "phulka" in lower -> {
                if ("palak" in lower || "spinach" in lower || "dal" in lower || "surakkai" in lower) {
                    MediaAsset(
                        photoRes = R.drawable.photo_food_palak_dal,
                        attributionText = "Photo: P1898 (CC BY 4.0) · Wikimedia Commons",
                        externalVideoQuery = "spinach dal tadka with phulka healthy recipe"
                    )
                } else {
                    MediaAsset(
                        photoRes = R.drawable.photo_food_methi_thepla,
                        attributionText = "Photo: Wikimedia Commons (CC BY-SA 4.0)",
                        externalVideoQuery = "methi whole wheat thepla with curd healthy recipe"
                    )
                }
            }
            "upma" in lower || "உப்புமா" in lower -> MediaAsset(
                photoRes = R.drawable.photo_food_upma,
                attributionText = "Photo: Srujanabotcha (CC BY-SA 4.0) · Wikimedia Commons",
                externalVideoQuery = "vegetable oats chana upma healthy breakfast recipe"
            )
            "poha" in lower -> MediaAsset(
                photoRes = R.drawable.photo_food_poha,
                attributionText = "Photo: Wikimedia Commons (CC BY-SA 4.0)",
                externalVideoQuery = "vegetable poha sprouts healthy Indian breakfast"
            )
            "besan" in lower || "chilla" in lower || "கடலை மாவு" in lower -> MediaAsset(
                photoRes = R.drawable.photo_food_besan_chilla,
                attributionText = "Photo: Wikimedia Commons (CC BY-SA 4.0)",
                externalVideoQuery = "vegetable besan chilla coriander chutney recipe"
            )
            "oat" in lower -> MediaAsset(
                photoRes = R.drawable.photo_food_oats_bowl,
                attributionText = "Photo: Status 401 (CC BY-SA 4.0) · Wikimedia Commons",
                externalVideoQuery = "high fiber savory oats bowl healthy breakfast"
            )
            "fish" in lower || "meen" in lower || "மீன்" in lower -> MediaAsset(
                photoRes = R.drawable.photo_food_fish_curry,
                attributionText = "Photo: Kalaiselvi Murugesan (CC BY-SA 4.0)",
                externalVideoQuery = "Tamil meen kuzhambu fish curry traditional healthy recipe"
            )
            "chicken" in lower || "சிக்கன்" in lower -> MediaAsset(
                photoRes = R.drawable.photo_food_chicken_curry,
                attributionText = "Photo: SnapMeUp (CC BY-SA 4.0) · Wikimedia Commons",
                externalVideoQuery = "curry leaf pepper chicken healthy South Indian recipe"
            )
            "egg" in lower || "முட்டை" in lower -> MediaAsset(
                photoRes = R.drawable.photo_food_egg_bhurji,
                attributionText = "Photo: Praveen (CC BY 2.0) · Wikimedia Commons",
                externalVideoQuery = "spinach egg bhurji Indian healthy recipe"
            )
            "paneer" in lower || "பன்னீர்" in lower -> MediaAsset(
                photoRes = R.drawable.photo_food_paneer_bhurji,
                attributionText = "Photo: Wikimedia Commons (CC BY-SA 4.0)",
                externalVideoQuery = "homemade paneer bhurji healthy protein recipe"
            )
            "sundal" in lower || "சுண்டல்" in lower || "karamani" in lower || "kadalai" in lower -> MediaAsset(
                photoRes = R.drawable.photo_food_sundal,
                attributionText = "Photo: Cholena Nashan (CC BY-SA 4.0)",
                externalVideoQuery = "South Indian healthy sundal protein snack recipe"
            )
            "chana" in lower || "chickpea" in lower || "கொண்டைக்கடலை" in lower -> MediaAsset(
                photoRes = R.drawable.photo_food_chana_masala,
                attributionText = "Photo: Andy Li (CC0) · Wikimedia Commons",
                externalVideoQuery = "kabuli chana masala healthy home style recipe"
            )
            "khichdi" in lower || "கிச்சடி" in lower || "pulao" in lower -> MediaAsset(
                photoRes = R.drawable.photo_food_khichdi,
                attributionText = "Photo: Wikimedia Commons (CC BY-SA 4.0)",
                externalVideoQuery = "whole green moong dal khichdi healthy recipe"
            )
            "rasam" in lower || "kollu" in lower || "ரசம்" in lower -> MediaAsset(
                photoRes = R.drawable.photo_food_rasam_rice,
                attributionText = "Photo: V.S.Pooja (CC BY-SA 4.0) · Wikimedia Commons",
                externalVideoQuery = "kollu horsegram rasam healthy Tamil recipe"
            )
            "ragi" in lower || "kelvaragu" in lower || "கேழ்வரகு" in lower -> MediaAsset(
                photoRes = R.drawable.photo_food_ragi_mudde,
                attributionText = "Photo: Vsigamany (CC BY-SA 4.0) · Wikimedia Commons",
                externalVideoQuery = "healthy ragi finger millet balanced meal recipe"
            )
            "keerai" in lower || "palak" in lower || "spinach" in lower || "lentil" in lower || "கீரை" in lower -> MediaAsset(
                photoRes = R.drawable.photo_food_palak_dal,
                attributionText = "Photo: P1898 (CC BY 4.0) · Wikimedia Commons",
                externalVideoQuery = "keerai kootu palak dal healthy Indian recipe"
            )
            "sprout" in lower || "pomegranate" in lower || "cucumber" in lower || "salad" in lower || "முளை" in lower -> MediaAsset(
                photoRes = R.drawable.photo_food_sprouts_salad,
                attributionText = "Photo: Keerthinellikkalaya (CC BY-SA 4.0)",
                externalVideoQuery = "green moong sprouts salad healthy snack recipe"
            )
            "makhana" in lower || "lotus" in lower || "மக்கானா" in lower -> MediaAsset(
                photoRes = R.drawable.photo_food_makhana,
                attributionText = "Photo: Salil Kumar Mukherjee (CC BY-SA 4.0)",
                externalVideoQuery = "roasted spiced makhana fox nuts healthy snack"
            )
            "neer mor" in lower || "chaas" in lower || "buttermilk" in lower || "மோர்" in lower -> MediaAsset(
                photoRes = R.drawable.photo_food_chaas,
                attributionText = "Photo: Kyu3a (CC BY-SA 4.0) · Wikimedia Commons",
                externalVideoQuery = "neer mor spiced buttermilk South Indian recipe"
            )
            "guava" in lower || "bengal gram" in lower || "fruit" in lower || "கொய்யா" in lower -> MediaAsset(
                photoRes = R.drawable.photo_food_guava,
                attributionText = "Photo: GTSPACE (CC BY-SA 4.0) · Wikimedia Commons",
                externalVideoQuery = "guava roasted chana healthy fiber snack"
            )
            "sweet potato" in lower || "சர்க்கரைவள்ளி" in lower -> MediaAsset(
                photoRes = R.drawable.photo_food_sweet_potato,
                attributionText = "Photo: Suleiman213 (CC BY-SA 4.0) · Wikimedia Commons",
                externalVideoQuery = "steamed sweet potato chaat healthy snack recipe"
            )
            "sambar" in lower || "dal" in lower || "curd" in lower || "rice" in lower -> MediaAsset(
                photoRes = R.drawable.photo_food_dal_rice,
                attributionText = "Photo: Wikimedia Commons (CC BY-SA 4.0)",
                externalVideoQuery = "dal rice sambar healthy balanced Indian meal"
            )
            else -> MediaAsset(
                photoRes = R.drawable.photo_food_dal_rice,
                attributionText = "Photo: Wikimedia Commons (CC BY-SA 4.0)",
                externalVideoQuery = "${mealTitle.ifBlank { "healthy Indian PCOS meal" }} recipe"
            )
        }
    }

    /**
     * Maps important cooking stages to verified Wikimedia Commons cooking-stage photographs,
     * falling back cleanly to the dish's finished photograph for plating/serving stages.
     */
    @DrawableRes
    fun forCookingStep(stepTitle: String, stepDescription: String, dishTitle: String = ""): Int {
        val lower = "$stepTitle $stepDescription".lowercase(Locale.ENGLISH)
        return when {
            "chutney" in lower || "mint" in lower || "blend" in lower || "grind" in lower || "புதினா" in lower || "சட்னி" in lower ->
                R.drawable.photo_step_chutney
            "batter" in lower || "whisk" in lower || "dough" in lower || "knead" in lower || "மாவு" in lower ->
                R.drawable.photo_step_batter
            "tawa" in lower || "pan" in lower || "flip" in lower || "roast" in lower || "griddle" in lower || "spread" in lower || "தோசைக்கல்லில்" in lower ->
                R.drawable.photo_step_tawa
            "chop" in lower || "grate" in lower || "veggie" in lower || "vegetable" in lower || "carrot" in lower || "onion" in lower || "காய்கறி" in lower ->
                R.drawable.photo_step_veggies
            "temper" in lower || "tadka" in lower || "mustard" in lower || "splutter" in lower || "தாளி" in lower ->
                R.drawable.photo_step_tadka
            "spice" in lower || "masala" in lower || "turmeric" in lower || "cumin" in lower || "ajwain" in lower || "மசாலா" in lower ->
                R.drawable.photo_step_spices
            "dal" in lower || "lentil" in lower || "simmer" in lower || "boil" in lower || "steam" in lower || "pressure" in lower || "பருப்பு" in lower ->
                R.drawable.photo_step_dal_simmer
            else -> forMeal(dishTitle).photoRes
        }
    }
}
