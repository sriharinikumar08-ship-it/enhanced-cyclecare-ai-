package com.simats.enhancedcyclecareai.domain.guidance

import com.simats.enhancedcyclecareai.domain.media.MediaAsset
import com.simats.enhancedcyclecareai.domain.media.MediaCatalog
import java.util.Calendar

enum class ExerciseCategoryKey(
    val titleEn: String,
    val titleTa: String,
    val shortEn: String
) {
    ALL("All Categories", "அனைத்தும்", "All"),
    WALKING_AEROBIC("Mindful Walking & Gentle Flow", "நடைபயிற்சி & மென்மையான இயக்கம்", "Gentle Walk"),
    STRENGTH("Gentle Pelvic & Mat Tone", "மென்மையான இடுப்பு & உடல் தளர்வு", "Pelvic Tone"),
    FLEXIBILITY("Gentle Stretches", "மென்மையான நீட்சிப் பயிற்சி", "Stretches"),
    YOGA("Yoga", "யோகா", "Yoga"),
    BREATHING("Breathing Exercises", "மூச்சுப்பயிற்சி", "Breathing"),
    RELAXATION("Relaxation Practices", "மன அமைதிப் பயிற்சி", "Relaxation")
}

enum class PoseIllustrationType {
    WALKING,
    MARCHING_STEP,
    SQUATS_BRIDGES,
    WALL_PUSHUP_ROW,
    BIRD_DOG,
    HIP_STRETCH,
    CAT_COW,
    LEGS_UP_WALL,
    BUTTERFLY,
    CHILDS_POSE,
    BREATHING_CIRCLE,
    RELAXATION_SHAVASANA
}

data class GuidedExerciseItem(
    val id: String,
    val category: ExerciseCategoryKey,
    val poseType: PoseIllustrationType,
    val titleEn: String,
    val titleTa: String,
    val durationMinutes: Int,
    val durationOrRepsEn: String,
    val durationOrRepsTa: String,
    val restEn: String,
    val restTa: String,
    val intensityEn: String,
    val intensityTa: String,
    val summaryEn: String,
    val summaryTa: String,
    val stepsEn: List<String>,
    val stepsTa: List<String>,
    val safetyNoteEn: String,
    val safetyNoteTa: String,
    val isYogaOrBreathingSection: Boolean = false,
    val setsCount: Int = 2,
    val restSeconds: Int = 45,
    val startingPositionEn: String = "",
    val startingPositionTa: String = "",
    val breathingCueEn: String = "",
    val breathingCueTa: String = "",
    val commonMistakesEn: String = "",
    val commonMistakesTa: String = "",
    val easierModEn: String = "",
    val easierModTa: String = "",
    val harderVarEn: String = "",
    val harderVarTa: String = ""
) {
    fun displayTitle(lang: String): String = if (lang == "ta") titleTa else titleEn
    fun secondaryTitle(lang: String): String = if (lang == "ta") titleEn else titleTa
    fun displayDuration(lang: String): String = if (lang == "ta") durationOrRepsTa else durationOrRepsEn
    fun displayRest(lang: String): String = if (lang == "ta") restTa else restEn
    fun displayIntensity(lang: String): String = if (lang == "ta") intensityTa else intensityEn
    fun displaySummary(lang: String): String = if (lang == "ta") summaryTa else summaryEn
    fun displaySteps(lang: String): List<String> = if (lang == "ta") stepsTa else stepsEn
    fun displaySafety(lang: String): String = if (lang == "ta") safetyNoteTa else safetyNoteEn
    fun displayStartingPosition(lang: String): String = (if (lang == "ta") startingPositionTa else startingPositionEn)
        .ifBlank { if (lang == "ta") "வசதியான பாயில் அல்லது சமதளத் தரையில் சமநிலையுடன் தொடங்கவும்." else "Begin in a balanced, comfortable posture on a non-slip floor or mat." }
    fun displayBreathingCue(lang: String): String = (if (lang == "ta") breathingCueTa else breathingCueEn)
        .ifBlank { if (lang == "ta") "மூச்சை அடக்காமல் சீராக உள்ளிழுத்து மெதுவாக வெளியிடவும்." else "Breathe smoothly and evenly throughout; never hold your breath during effort." }
    fun displayCommonMistakes(lang: String): String = (if (lang == "ta") commonMistakesTa else commonMistakesEn)
        .ifBlank { if (lang == "ta") "அவசரமாகச் செய்வது அல்லது தோள்களை இறுக்கமாக வைத்திருப்பதைத் தவிர்க்கவும்." else "Avoid rushing repetitions, locking joints, or hunching shoulders forward." }
    fun displayEasierMod(lang: String): String = (if (lang == "ta") easierModTa else easierModEn)
        .ifBlank { if (lang == "ta") "நேரம் அல்லது எண்ணிக்கையைப் பாதியாகக் குறைத்து ஆதரவுடன் செய்யலாம்." else "Reduce repetitions/hold time by half or keep a sturdy chair nearby for support." }
    fun displayHarderVar(lang: String): String = (if (lang == "ta") harderVarTa else harderVarEn)
        .ifBlank { if (lang == "ta") "சௌகரியமாக இருந்தால் மட்டுமே ஒரு கூடுதல் சுற்று சேர்க்கவும்." else "Only if comfortable, add one extra steady set with clean controlled form." }
    fun resolvedMediaAsset(): MediaAsset = MediaCatalog.forExercise(id, titleEn)
}

data class DailyExercisePlanDay(
    val dayNumber: Int, // 1=Mon .. 7=Sun
    val dayLabelEn: String,
    val dayLabelTa: String,
    val focusTitleEn: String,
    val focusTitleTa: String,
    val isRestDay: Boolean,
    val restNoteEn: String,
    val restNoteTa: String,
    val exerciseIds: List<String>
) {
    fun displayDayLabel(lang: String): String = if (lang == "ta") dayLabelTa else dayLabelEn
    fun displayFocusTitle(lang: String): String = if (lang == "ta") focusTitleTa else focusTitleEn
    fun displayRestNote(lang: String): String = if (lang == "ta") restNoteTa else restNoteEn
}

data class BreathingPractice(
    val id: String,
    val titleEn: String,
    val titleTa: String,
    val subtitleEn: String,
    val subtitleTa: String,
    val inhaleSec: Int,
    val holdSec: Int,
    val exhaleSec: Int,
    val recommendedRounds: Int,
    val guidanceEn: String,
    val guidanceTa: String,
    val cautionEn: String,
    val cautionTa: String
)

object PcosExerciseCatalog {

    val allPcosExercises: List<GuidedExerciseItem> = listOf(
        // 1. Walking & Low-Impact Aerobic
        GuidedExerciseItem(
            id = "pcos_walk_liss",
            category = ExerciseCategoryKey.WALKING_AEROBIC,
            poseType = PoseIllustrationType.WALKING,
            titleEn = "Gentle Post-Meal Walk (Beginner LISS)",
            titleTa = "உணவுக்குப் பின் மென்மையான நடைபயிற்சி",
            durationMinutes = 10,
            durationOrRepsEn = "10 mins · Comfortable beginner pace",
            durationOrRepsTa = "10 நிமிடம் · சாதாரண பேச்சு வேகம்",
            restEn = "Slow 2-min cool-down stroll at end",
            restTa = "இறுதியில் 2 நிமிடம் மெதுவாக நடக்கவும்",
            intensityEn = "Low to Moderate",
            intensityTa = "குறைவு முதல் மிதமானது",
            summaryEn = "A beginner-friendly 10-minute gentle walk—ideal after meals—to ease stiffness, support metabolic steadiness, and lift mood without joint strain.",
            summaryTa = "மூட்டுகளில் அழுத்தமின்றி, உணவுக்குப் பின் 10 நிமிடம் மெதுவாக நடப்பது அன்றாட ஆற்றலுக்கும் நலத்திற்கும் உதவும்.",
            stepsEn = listOf(
                "Wear cushioned footwear and stand upright with relaxed shoulders.",
                "Begin with 2 minutes of easy strolling to warm up ankles and hips.",
                "Walk at a steady, conversational pace for 6 minutes, swinging arms naturally.",
                "Slow down gradually for the final 2 minutes and sip plain water."
            ),
            stepsTa = listOf(
                "வசதியான காலணி அணிந்து தோள்களைத் தளர்வாக வைத்து நிமிர்ந்து நிற்கவும்.",
                "முதல் 2 நிமிடம் மெதுவாக நடந்து கால்களைத் தயார்படுத்தவும்.",
                "அடுத்த 6 நிமிடம் மூச்சு வாங்காமல் பேசக்கூடிய வேகத்தில் சீராக நடக்கவும்.",
                "இறுதி 2 நிமிடங்களில் வேகத்தைக் குறைத்து முடித்த பின் தண்ணீர் குடிக்கவும்."
            ),
            safetyNoteEn = "Stop and rest if you feel dizzy, breathless, or pelvic discomfort. Walking at home or corridor counts too.",
            safetyNoteTa = "தலைச்சுற்றல் அல்லது அதிக சோர்வு ஏற்பட்டால் உடனே ஓய்வெடுக்கவும். வீட்டிற்குள்ளேயே கூட மெதுவாக நடக்கலாம்.",
            setsCount = 1,
            restSeconds = 60,
            startingPositionEn = "Stand upright with feet hip-width apart, eyes looking forward, and shoulders dropped comfortably.",
            startingPositionTa = "கால்களை இடுப்பளவு அகலத்தில் வைத்து நேராகவும் தளர்வாகவும் நின்று தொடங்கவும்.",
            breathingCueEn = "Inhale steadily through your nose for 3 steps, exhale smoothly for 3–4 steps.",
            breathingCueTa = "மூக்கின் வழியே 3 அடிக்கு உள்ளிழுத்து, 3–4 அடிக்கு மெதுவாக வெளியிடவும்.",
            commonMistakesEn = "Looking down at a phone, taking overly long heel-jarring strides, or sprinting until breathless.",
            commonMistakesTa = "தலையைக் குனிந்து மொபைல் பார்ப்பது அல்லது மூச்சு வாங்கும்படி மிக வேகமாக நடப்பது.",
            easierModEn = "Walk 10–12 minutes indoors or break into two relaxed 10-minute post-meal walks.",
            easierModTa = "முதலில் 10–12 நிமிடம் மட்டும் வீட்டிற்குள் மெதுவாக நடக்கலாம்.",
            harderVarEn = "Optional: include a gentle 5-minute slightly faster brisk interval once warmed up.",
            harderVarTa = "சௌகரியமாக இருந்தால் நடுவில் 5 நிமிடம் சற்று சுறுசுறுப்பான வேகத்தில் நடக்கலாம்."
        ),
        GuidedExerciseItem(
            id = "pcos_step_march",
            category = ExerciseCategoryKey.WALKING_AEROBIC,
            poseType = PoseIllustrationType.MARCHING_STEP,
            titleEn = "Indoor Low-Impact Marching & Arm Swings",
            titleTa = "வீட்டுக்குள் மென்மையான நடை & கை அசைவுப் பயிற்சி",
            durationMinutes = 10,
            durationOrRepsEn = "2 rounds of 4 mins · 60s calm rest",
            durationOrRepsTa = "4 நிமிடம் × 2 சுற்றுகள் · இடையில் 60 வினாடி ஓய்வு",
            restEn = "60s standing slow breathing between rounds",
            restTa = "சுற்றுகளுக்கு இடையில் 60 வினாடி ஆழமான சுவாச ஓய்வு",
            intensityEn = "Low Impact",
            intensityTa = "மென்மையானது",
            summaryEn = "Zero-jumping indoor aerobic movement ideal for hot weather, busy schedules, or privacy at home.",
            summaryTa = "வீட்டுக்குள்ளேயே குதித்தல் இல்லாமல் செய்யக்கூடிய எளிய இதய ஆரோக்கியப் பயிற்சி.",
            stepsEn = listOf(
                "Stand comfortably on a non-slip mat or clean floor with feet hip-width apart.",
                "Lift knees gently to comfortable hip height, alternating left and right cleanly.",
                "Swing bent elbows rhythmically at your sides without locking shoulders.",
                "Keep landings soft through the balls of your feet; rest 60 seconds after 4 minutes."
            ),
            stepsTa = listOf(
                "நழுவாத தரையில் கால்களை இடுப்பளவு அகலத்தில் வைத்து நேராக நிற்கவும்.",
                "இடது மற்றும் வலது முழங்கால்களை வசதியான உயரத்திற்கு மாற்றி மாற்றித் தூக்கி நடக்கவும்.",
                "கைகளை முழங்கையில் மடக்கித் தாளத்துடன் அசைக்கவும்.",
                "4 நிமிடம் செய்த பின் 60 வினாடி மெதுவாக மூச்சு விட்டு ஓய்வெடுக்கவும்."
            ),
            safetyNoteEn = "Keep lifts low if your knees are sensitive; stay near a chair or wall for steady balance.",
            safetyNoteTa = "முழங்கால் வலி இருந்தால் காலை குறைந்த அளவே உயர்த்தவும்; தேவைப்பட்டால் சுவர் அல்லது நாற்காலியைப் பிடித்துக்கொள்ளலாம்."
        ),

        // 2. Gentle Pelvic & Mat Tone (Stress-Relieving, Women-Centered)
        GuidedExerciseItem(
            id = "pcos_pelvic_tilt_bridge",
            category = ExerciseCategoryKey.STRENGTH,
            poseType = PoseIllustrationType.HIP_STRETCH,
            titleEn = "Gentle Mat Pelvic Tilt & Lower-Back Release",
            titleTa = "பாய் இடுப்பு தளர்வு & கீழ் முதுகுப் பயிற்சி",
            durationMinutes = 10,
            durationOrRepsEn = "2 sets of 8–10 slow breaths · 45s rest",
            durationOrRepsTa = "8–10 மெதுவான மூச்சுகள் × 2 சுற்றுகள் · 45 வினாடி ஓய்வு",
            restEn = "45s hugging knees softly between rounds",
            restTa = "சுற்றுகளுக்கு இடையில் 45 வினாடி தளர்வு",
            intensityEn = "Very Gentle",
            intensityTa = "மிக மென்மையானது",
            summaryEn = "Soothes lower-back stiffness, gently improves pelvic circulation, and calms daily PCOS stress on a comfortable mat.",
            summaryTa = "கீழ் முதுகு இறுக்கத்தைக் குறைத்து இடுப்புப் பகுதிக்கு அமைதி தரும் மென்மையான பாய் பயிற்சி.",
            stepsEn = listOf(
                "Lie comfortably on your back on a soft yoga mat with knees bent and feet flat hip-width apart.",
                "Inhale slowly into your lower belly so shoulders stay completely relaxed.",
                "As you exhale gently, tilt your pelvis slightly so your lower back softens smoothly against the mat.",
                "Hold 2 calm seconds, inhale to release back to neutral, and repeat 8–10 mindful times."
            ),
            stepsTa = listOf(
                "மென்மையான பாயில் மல்லாந்து படுத்து முழங்கால்களை மடக்கி பாதங்களைத் தரையில் வைக்கவும்.",
                "தோள்களைத் தளர்த்தி வயிற்றில் மெதுவாக மூச்சை உள்ளிழுக்கவும்.",
                "மூச்சை வெளியிடும்போது கீழ் முதுகை மென்மையாகப் பாயோடு அழுத்தி இடுப்பைத் தளர்த்தவும்.",
                "2 வினாடி அமைதியாக நிறுத்தி பின் இயல்பு நிலைக்கு வரவும்; 8–10 முறை செய்யவும்."
            ),
            safetyNoteEn = "Keep movements soft and pain-free; place a thin pillow behind your head or knees for comfort.",
            safetyNoteTa = "அழுத்தமின்றி மிக மென்மையாகச் செய்யவும்; தேவைப்பட்டால் தலைக்குக் கீழ் மெல்லிய தலையணை வைக்கவும்.",
            setsCount = 2,
            restSeconds = 45,
            startingPositionEn = "Lie supine on a yoga mat, knees bent comfortably, hands resting softly over your lower abdomen or sides.",
            startingPositionTa = "பாயில் மல்லாந்து படுத்து முழங்கால்களை மடக்கி கைகளை அடிவயிற்றின் மீது மென்மையாக வைக்கவும்.",
            breathingCueEn = "Inhale to soften belly; exhale slowly as lower back melts lightly onto the mat.",
            breathingCueTa = "மூச்சை உள்ளிழுத்து வயிற்றைத் தளர்த்தவும்; மூச்சை வெளியிடும்போது கீழ் முதுகைப் பாயோடு பொருத்தவும்.",
            commonMistakesEn = "Tensing neck and shoulders, lifting hips too aggressively, or holding breath.",
            commonMistakesTa = "கழுத்து மற்றும் தோள்களை இறுக்குவது அல்லது மூச்சைப் பிடித்துக்கொள்வது.",
            easierModEn = "Do 5 ultra-gentle micro pelvic rocks with deep belly breathing.",
            easierModTa = "ஆழமான மூச்சுடன் 5 சிறிய அசைவுகள் மட்டும் மெதுவாகச் செய்யலாம்.",
            harderVarEn = "Optional: add a slow knee-sway side to side between rounds to loosen hips.",
            harderVarTa = "விருப்பமிருந்தால் முழங்கால்களை இடதும் வலதுமாக மெதுவாக அசைத்து இடுப்பைத் தளர்த்தலாம்."
        ),
        GuidedExerciseItem(
            id = "pcos_cobra_stretch",
            category = ExerciseCategoryKey.STRENGTH,
            poseType = PoseIllustrationType.CAT_COW,
            titleEn = "Gentle Cobra Stretch (Bhujangasana)",
            titleTa = "மென்மையான புஜங்காசனம் (மார்பு & முதுகு நீட்சி)",
            durationMinutes = 8,
            durationOrRepsEn = "3 calm holds of 15–20s · 30s rest",
            durationOrRepsTa = "15–20 வினாடி × 3 சுற்றுகள் · 30 வினாடி ஓய்வு",
            restEn = "30s resting cheek on hands between holds",
            restTa = "சுற்றுகளுக்கு இடையில் 30 வினாடி ஓய்வு",
            intensityEn = "Gentle",
            intensityTa = "மென்மையானது",
            summaryEn = "Gently opens the chest after long sitting, eases lower-back tightness, and relieves stress without weights.",
            summaryTa = "நீண்ட நேரம் அமர்வதால் ஏற்படும் முதுகு மற்றும் மார்பு இறுக்கத்தைக் குறைக்கும் மென்மையான நீட்சி.",
            stepsEn = listOf(
                "Lie comfortably face-down on a mat with elbows tucked gently beside ribs and palms flat under shoulders.",
                "Press tops of feet softly onto the mat and relax glutes without squeezing hard.",
                "Inhale slowly and lift your chest only a few inches into a comfortable low baby-cobra.",
                "Keep shoulders down away from ears for 3–4 calm breaths, then rest cheek on stacked hands."
            ),
            stepsTa = listOf(
                "பாயில் குப்புறப் படுத்து உள்ளங்கைகளைத் தோள்களுக்குக் கீழே மென்மையாக வைக்கவும்.",
                "கால் விரல்களைப் பாயில் சௌகரியமாக வைத்து இடுப்பைத் தளர்த்தவும்.",
                "மெதுவாக மூச்சை உள்ளிழுத்து மார்பை மட்டும் சிறிதளவு மேலே உயர்த்தவும்.",
                "தோள்களைக் கீழே இறக்கி 3–4 அமைதியான மூச்சுகளுக்குப் பின் கைகளின் மீது முகத்தை வைத்து ஓய்வெடுக்கவும்."
            ),
            safetyNoteEn = "Stay low in baby cobra if your lower back feels sensitive; never push elbows locked straight.",
            safetyNoteTa = "கீழ் முதுகு வலி இருந்தால் சிறிதளவு மட்டுமே உயர்த்தவும்; கைகளை முழுமையாக நீட்ட வேண்டாம்.",
            setsCount = 3,
            restSeconds = 30,
            startingPositionEn = "Prone on a yoga mat, forehead resting gently down, palms beside chest.",
            startingPositionTa = "பாயில் குப்புறப் படுத்து நெற்றியை மென்மையாகப் பாயில் வைக்கவும்.",
            breathingCueEn = "Inhale to gently lift chest; exhale slowly as you lower down to rest.",
            breathingCueTa = "மார்பை உயர்த்தும்போது உள்ளிழுத்து, இறக்கும்போது மெதுவாக மூச்சை வெளியிடவும்.",
            commonMistakesEn = "Shrugging shoulders up toward ears or pushing too high with locked elbows.",
            commonMistakesTa = "தோள்களைக் காதுகளுக்கு அருகில் உயர்த்துவது அல்லது அதிகமாக வளைப்பது.",
            easierModEn = "Rest forearms softly in Sphinx posture instead of lifting with palms.",
            easierModTa = "முழங்கைகளைப் பாயில் ஊன்றி எளிய ஸ்பிங்க்ஸ் நிலையில் செய்யலாம்.",
            harderVarEn = "Optional: hold 4–5 slow calm breaths before resting.",
            harderVarTa = "விருப்பமிருந்தால் 4–5 ஆழமான மூச்சுகள் வரை அமைதியாக நிற்கலாம்."
        ),

        // 3. Flexibility & Stretching
        GuidedExerciseItem(
            id = "pcos_hip_pelvic_stretch",
            category = ExerciseCategoryKey.FLEXIBILITY,
            poseType = PoseIllustrationType.HIP_STRETCH,
            titleEn = "Seated Butterfly & Hip-Flexor Unwind",
            titleTa = "இடுப்பு மற்றும் தொடை தளர்வுப் பயிற்சி",
            durationMinutes = 10,
            durationOrRepsEn = "Hold each side 30–45s · 2 rounds",
            durationOrRepsTa = "ஒவ்வொரு பக்கமும் 30–45 வினாடி · 2 சுற்றுகள்",
            restEn = "3 slow deep breaths between stretches",
            restTa = "நீட்சிகளுக்கு இடையில் 3 ஆழமான மூச்சுகள்",
            intensityEn = "Gentle",
            intensityTa = "மென்மையானது",
            summaryEn = "Relieves desk-sitting hip stiffness and gently eases lower-back and pelvic tension.",
            summaryTa = "நீண்ட நேரம் அமர்வதால் ஏற்படும் இடுப்பு மற்றும் முதுகு இறுக்கத்தைத் தளர்த்தும் பயிற்சி.",
            stepsEn = listOf(
                "Sit tall on a mat with soles of feet touching comfortably and let knees soften toward the floor.",
                "Keep chest lifted rather than hunching; breathe slowly for 45 seconds.",
                "Next, extend one leg straight, place opposite foot against inner thigh, and hinge forward gently.",
                "Hold 30 seconds each side without bouncing."
            ),
            stepsTa = listOf(
                "பாயில் நிமிர்ந்து அமர்ந்து இரு பாதங்களையும் சேர்த்து முழங்கால்களைப் பக்கவாட்டில் தளர்த்தவும்.",
                "முதுகை வளைக்காமல் நேராக வைத்து 45 வினாடிகள் மெதுவாக மூச்சு விடவும்.",
                "பின் ஒரு காலை நீட்டி, மற்ற பாதத்தைத் தொடையின் அருகே வைத்து மெதுவாக முன்னோக்கிச் சாயவும்.",
                "அழுத்தமின்றி இரு பக்கமும் 30 வினாடி வைத்திருக்கவும்."
            ),
            safetyNoteEn = "Stretch only to a mild warm pull—never sharp pain. Place cushions under knees if hips feel tight.",
            safetyNoteTa = "வலி இல்லாத மென்மையான இழுவை மட்டுமே இருக்க வேண்டும்; தேவைப்பட்டால் முழங்கால்களுக்குக் கீழ் தலையணை வைக்கவும்."
        ),
        GuidedExerciseItem(
            id = "pcos_neck_shoulder_stretch",
            category = ExerciseCategoryKey.FLEXIBILITY,
            poseType = PoseIllustrationType.CAT_COW,
            titleEn = "Neck, Shoulder & Thoracic Spine Flow",
            titleTa = "கழுத்து, தோள்பட்டை & முதுகெலும்பு நெகிழ்வுப் பயிற்சி",
            durationMinutes = 10,
            durationOrRepsEn = "8–10 slow rounds · Continuous breath",
            durationOrRepsTa = "8–10 மெதுவான சுற்றுகள் · சீரான சுவாசம்",
            restEn = "Pause 20s seated comfortably afterward",
            restTa = "பயிற்சிக்குப் பின் 20 வினாடி அமைதியாக அமரவும்",
            intensityEn = "Gentle",
            intensityTa = "மென்மையானது",
            summaryEn = "Combines shoulder rolls with rhythmic Cat-Cow spinal mobility to release upper-body tension.",
            summaryTa = "தோள்பட்டை சுழற்சியுடன் முதுகெலும்பு அசைவை இணைத்து உடல் இறுக்கத்தைக் குறைக்கும் பயிற்சி.",
            stepsEn = listOf(
                "Sit comfortably and roll shoulders backward 8 slow circles, letting chest open.",
                "Move to hands and knees with wrists softly under shoulders.",
                "Inhale: lower belly slightly and lift gaze comfortably (Cow pose).",
                "Exhale: round upper spine smoothly toward ceiling and tuck chin (Cat pose). Repeat 8–10 cycles."
            ),
            stepsTa = listOf(
                "வசதியாக அமர்ந்து தோள்பட்டைகளைப் பின்னோக்கி 8 முறை மெதுவாகச் சுழற்றவும்.",
                "பின் கைகளையும் முழங்கால்களையும் தரையில் ஊன்றி நிற்கவும்.",
                "மூச்சை உள்ளிழுத்து முதுகை லேசாகக் கீழே வளைத்து நேரே பார்க்கவும் (Cow).",
                "மூச்சை வெளியிட்டு முதுகை மேல்நோக்கி வளைக்கவும் (Cat). 8–10 முறை மெதுவாகத் தொடரவும்."
            ),
            safetyNoteEn = "Keep neck neutral if you have cervical sensitivity; avoid forcing extreme arch.",
            safetyNoteTa = "கழுத்து வலி இருந்தால் தலையை அதிகம் உயர்த்தாமல் நேராக வைத்துச் செய்யவும்."
        ),

        // 4. Yoga (also featured in Part C Yoga & Breathing Care)
        GuidedExerciseItem(
            id = "pcos_yoga_legs_wall",
            category = ExerciseCategoryKey.YOGA,
            poseType = PoseIllustrationType.LEGS_UP_WALL,
            titleEn = "Legs-Up-The-Wall (Viparita Karani)",
            titleTa = "சுவரில் கால் உயர்த்தும் யோகா (விபரீத கரணி)",
            durationMinutes = 10,
            durationOrRepsEn = "8–10 mins · Slow restorative hold",
            durationOrRepsTa = "8–10 நிமிடம் · அமைதியான நிலை",
            restEn = "Roll gently to one side for 30s before standing",
            restTa = "முடிக்கும் முன் ஒரு பக்கமாகத் திரும்பி 30 வினாடி படுத்திருக்கவும்",
            intensityEn = "Gentle Restorative",
            intensityTa = "மிக மென்மையானது",
            summaryEn = "A supported gentle inversion that eases tired legs, calms evening tension, and prepares the body for restful sleep.",
            summaryTa = "கால் சோர்வையும் மன அழுத்தத்தையும் தணித்து நிம்மதியான தூக்கத்திற்கு உதவும் எளிய யோகா.",
            stepsEn = listOf(
                "Sit sideways beside an empty wall, then swing both legs gently upward as your back lowers onto the mat.",
                "Keep hips slightly away from the wall if hamstrings feel tight; place a thin pillow under your head if helpful.",
                "Rest palms upward beside your hips and soften your jaw and shoulders.",
                "Breathe slowly for 8–10 minutes; exit by bending knees and rolling gently onto your side."
            ),
            stepsTa = listOf(
                "சுவரின் ஓரமாக அமர்ந்து, முதுகைப் பாயில் சாய்த்தபடியே இரு கால்களையும் சுவரில் மேல்நோக்கி நீட்டவும்.",
                "தொடை பின்புறம் இறுக்கமாக இருந்தால் இடுப்பைச் சுவரிலிருந்து சற்றுத் தள்ளி வைக்கவும்.",
                "கைகளை உடலின் இருபுறமும் தளர்வாக வைத்துக் கண்களை மூடவும்.",
                "8–10 நிமிடம் ஆழமாக மூச்சு விட்டு, பின் முழங்கால்களை மடக்கி ஒரு பக்கமாகப் புரண்டு எழவும்."
            ),
            safetyNoteEn = "Avoid prolonged inversion during very heavy menstrual flow or if experiencing dizziness/glaucoma.",
            safetyNoteTa = "அதிக இரத்தப்போக்கு அல்லது தலைச்சுற்றல் உள்ள நேரங்களில் இதைத் தவிர்த்து சாதாரண ஓய்வு நிலை எடுக்கவும்.",
            isYogaOrBreathingSection = true
        ),
        GuidedExerciseItem(
            id = "pcos_yoga_butterfly",
            category = ExerciseCategoryKey.YOGA,
            poseType = PoseIllustrationType.BUTTERFLY,
            titleEn = "Reclined Butterfly (Supta Baddha Konasana)",
            titleTa = "படுத்த நிலை வண்ணத்துப்பூச்சி ஆசனம்",
            durationMinutes = 8,
            durationOrRepsEn = "5–8 mins · Supported relaxation",
            durationOrRepsTa = "5–8 நிமிடம் · தலையணை ஆதரவுடன்",
            restEn = "Use hands to draw knees gently together",
            restTa = "பயிற்சிக்குப் பின் கைகளால் முழங்கால்களை மெதுவாகச் சேர்க்கவும்",
            intensityEn = "Gentle Restorative",
            intensityTa = "மென்மையானது",
            summaryEn = "Supported pelvic-opening yoga posture that helps soothe abdominal tightness and promotes deep calm.",
            summaryTa = "வயிறு மற்றும் இடுப்புப் பகுதி இறுக்கத்தைத் தளர்த்தி மன அமைதி தரும் எளிய ஆசனம்.",
            stepsEn = listOf(
                "Lie flat on your back with knees bent and place pillows under your outer thighs if desired.",
                "Bring the soles of your feet together and allow knees to open sideways comfortably.",
                "Place one hand lightly over your lower belly and the other over your chest.",
                "Inhale silently for 4 counts, exhale smoothly for 6 counts throughout the hold."
            ),
            stepsTa = listOf(
                "பாயில் மல்லாந்து படுத்து முழங்கால்களை மடக்கி, பாதங்களை ஒன்றாகச் சேர்க்கவும்.",
                "முழங்கால்களை இரு பக்கமும் தளர்வாகத் திறக்கவும்; தேவைப்பட்டால் கீழே தலையணை வைக்கவும்.",
                "ஒரு கையை அடிவயிற்றின் மீதும் மற்றொரு கையை நெஞ்சின் மீதும் மென்மையாக வைக்கவும்.",
                "4 எண்ணிக்கையில் மூச்சை உள்ளிழுத்து, 6 எண்ணிக்கையில் மெதுவாக வெளியிடவும்."
            ),
            safetyNoteEn = "Optional wellness activity—never force knees downward toward the mat.",
            safetyNoteTa = "முழங்கால்களை வலுக்கட்டாயமாகத் தரையில் அழுத்த வேண்டாம்; சௌகரியமான அளவே திறக்கவும்.",
            isYogaOrBreathingSection = true
        ),
        GuidedExerciseItem(
            id = "pcos_yoga_childs_pose",
            category = ExerciseCategoryKey.YOGA,
            poseType = PoseIllustrationType.CHILDS_POSE,
            titleEn = "Wide-Knee Child's Pose (Balasana)",
            titleTa = "குழந்தை ஆசனம் (பாலாசனம்)",
            durationMinutes = 6,
            durationOrRepsEn = "3–5 mins · Gentle holds with slow breaths",
            durationOrRepsTa = "3–5 நிமிடம் · மென்மையான சுவாசத்துடன்",
            restEn = "Slowly walk hands back to seated position",
            restTa = "கைகளைப் பின்னால் நகர்த்தி மெதுவாக எழுந்து அமரவும்",
            intensityEn = "Very Gentle",
            intensityTa = "மிக மென்மையானது",
            summaryEn = "A grounding resting pose that gently lengthens the lower back and quiets racing thoughts.",
            summaryTa = "கீழ் முதுகு வலியைத் தணித்து மனதைச் சாந்தப்படுத்தும் மிக எளிமையான ஆசனம்.",
            stepsEn = listOf(
                "Kneel comfortably on a soft mat with big toes touching and knees separated slightly wide.",
                "Lower your hips gently toward your heels and walk both hands forward.",
                "Rest your forehead lightly on the mat, stacked fists, or a cushion.",
                "Feel your lower ribs expand sideways with each slow breath."
            ),
            stepsTa = listOf(
                "மென்மையான பாயில் முழங்கால்களைச் சற்று அகலமாக வைத்து, கால் கட்டைவிரல்கள் ஒட்டியபடி அமரவும்.",
                "இடுப்பைக் குதிகால்களை நோக்கித் தாழ்த்தி, கைகளை முன்னோக்கி நீட்டவும்.",
                "நெற்றியைப் பாயில் அல்லது ஒரு தலையணையில் அமைதியாக வைக்கவும்.",
                "ஒவ்வொரு மூச்சின்போதும் முதுகு தளர்வதை உணருங்கள்."
            ),
            safetyNoteEn = "If knees or ankles feel uncomfortable, place a rolled blanket behind thighs or practice seated forward fold.",
            safetyNoteTa = "முழங்கால் வலி இருந்தால் மடித்த போர்வையைக் கால்களுக்கு இடையில் வைத்துச் செய்யலாம்.",
            isYogaOrBreathingSection = true
        ),
        GuidedExerciseItem(
            id = "pcos_seated_stretch",
            category = ExerciseCategoryKey.FLEXIBILITY,
            poseType = PoseIllustrationType.HIP_STRETCH,
            titleEn = "Seated Head-to-Knee Stretch (Janu Sirsasana)",
            titleTa = "அமர்ந்த நிலை கால் & இடுப்பு நீட்சி (ஜானு சிரசாசனம்)",
            durationMinutes = 8,
            durationOrRepsEn = "Hold 25–30s each side · 2 gentle rounds",
            durationOrRepsTa = "ஒரு பக்கத்திற்கு 25–30 வினாடி × 2 சுற்றுகள்",
            restEn = "20s seated calm breathing between sides",
            restTa = "இரு பக்கங்களுக்கும் இடையில் 20 வினாடி ஓய்வு",
            intensityEn = "Very Gentle",
            intensityTa = "மிக மென்மையானது",
            summaryEn = "Calming seated stretch that loosens tight hamstrings and hips while easing menstrual and stress discomfort.",
            summaryTa = "கால் மற்றும் இடுப்பு இறுக்கத்தைக் குறைத்து மனதிற்கும் உடலுக்கும் அமைதி தரும் அமர்ந்த நிலை நீட்சி.",
            stepsEn = listOf(
                "Sit comfortably on a mat with right leg extended softly forward and left sole resting gently against right inner thigh.",
                "Inhale to lengthen your spine tall without straining your shoulders.",
                "Exhale and hinge gently forward from the hips toward your shin or ankle.",
                "Breathe calmly for 4–5 slow breaths, sit upright slowly, and switch legs."
            ),
            stepsTa = listOf(
                "பாயில் அமர்ந்து வலது காலை முன்னால் நீட்டி, இடது பாதத்தை வலது தொடையின் உட்புறத்தில் வைக்கவும்.",
                "மூச்சை உள்ளிழுத்து முதுகை நேராக நீட்டவும்.",
                "மூச்சை வெளியிட்டபடி இடுப்பிலிருந்து மெதுவாக முன்னோக்கிச் சாய்ந்து முழங்கால் அல்லது கணுக்காலைத் தொடவும்.",
                "4–5 அமைதியான மூச்சுகளுக்குப் பின் மெதுவாக நிமிர்ந்து மறு காலில் செய்யவும்."
            ),
            safetyNoteEn = "Bend the extended knee slightly or use a soft strap/towel around your foot if hamstrings feel tight.",
            safetyNoteTa = "தொடைப் பின்புறம் இறுக்கமாக இருந்தால் முழங்காலைச் சற்று மடக்கிச் செய்யலாம்.",
            setsCount = 2,
            restSeconds = 20,
            startingPositionEn = "Seated upright on a soft yoga mat, one leg extended, opposite foot tucked gently inward.",
            startingPositionTa = "பாயில் நிமிர்ந்து அமர்ந்து ஒரு காலை நீட்டி மற்ற பாதத்தைத் தொடையின் அருகே வைக்கவும்.",
            breathingCueEn = "Inhale to lengthen torso; exhale softly as you relax deeper into the stretch.",
            breathingCueTa = "முதுகை நீட்டும்போது உள்ளிழுத்து, முன்னால் சாயும்போது மெதுவாக மூச்சை வெளியிடவும்.",
            commonMistakesEn = "Pulling hard on toes or rounding the upper neck forcefully.",
            commonMistakesTa = "கால் விரல்களை வலுக்கட்டாயமாக இழுப்பது அல்லது கழுத்தை வளைப்பது.",
            easierModEn = "Sit on a folded cushion and bend the extended knee slightly for easy comfort.",
            easierModTa = "மடித்த தலையணை மீது அமர்ந்து முழங்காலைச் சற்று மடக்கி எளிதாகச் செய்யலாம்.",
            harderVarEn = "Optional: hold 6 calm slow breaths on each side.",
            harderVarTa = "சௌகரியமாக இருந்தால் ஒவ்வொரு பக்கத்திலும் 6 அமைதியான மூச்சுகள் வரை நிறுத்தலாம்."
        ),
        GuidedExerciseItem(
            id = "pcos_ankle_hamstring_stretch",
            category = ExerciseCategoryKey.FLEXIBILITY,
            poseType = PoseIllustrationType.CHILDS_POSE,
            titleEn = "Gentle Mat Knee-to-Chest & Lower-Back Unwind",
            titleTa = "பாய் முழங்கால் அணைப்பு & முதுகு தளர்வு நீட்சி",
            durationMinutes = 8,
            durationOrRepsEn = "Hold 20–30s each leg · 2 calm sets",
            durationOrRepsTa = "ஒரு காலுக்கு 20–30 வினாடி × 2 சுற்றுகள்",
            restEn = "20s relaxed lying breath between sets",
            restTa = "சுற்றுகளுக்கு இடையில் 20 வினாடி ஓய்வு",
            intensityEn = "Very Gentle",
            intensityTa = "மிக மென்மையானது",
            summaryEn = "Softly decompresses the lower back and releases pelvic cramps and bloating after a busy day.",
            summaryTa = "பகல் நேரச் சோர்விற்குப் பின் கீழ் முதுகு மற்றும் வயிற்றுப் பகுதி இறுக்கத்தைக் குறைக்கும் எளிய நீட்சி.",
            stepsEn = listOf(
                "Lie back softly on a comfortable yoga mat with head resting relaxed.",
                "Gently draw your right knee toward your chest while keeping your left leg relaxed or bent.",
                "Hold behind your thigh (or below the knee) for 4 slow belly breaths without lifting shoulders.",
                "Lower slowly and repeat gently on your left side."
            ),
            stepsTa = listOf(
                "பாயில் தலையைத் தளர்வாக வைத்து மல்லாந்து படுக்கவும்.",
                "வலது முழங்காலை மெதுவாக மார்பை நோக்கி இழுத்து இடது காலைத் தளர்வாக வைக்கவும்.",
                "தோள்களைத் தூக்காமல் 4 அமைதியான மூச்சுகள் வரை மென்மையாகப் பிடித்திருக்கவும்.",
                "மெதுவாகக் காலை இறக்கி இடது காலில் செய்யவும்."
            ),
            safetyNoteEn = "Hold behind your thigh instead of the kneecap if your knee feels sensitive.",
            safetyNoteTa = "முழங்கால் வலி இருந்தால் தொடைக்குப் பின்புறம் கைகளால் பிடித்துச் செய்யவும்.",
            setsCount = 2,
            restSeconds = 20,
            startingPositionEn = "Supine on a mat, shoulders softened downward, legs relaxed.",
            startingPositionTa = "பாயில் தோள்களைத் தளர்த்தி மல்லாந்து படுக்கவும்.",
            breathingCueEn = "Exhale gently as you hug knee close; inhale softening your lower back into the mat.",
            breathingCueTa = "முழங்காலை அணைக்கும்போது மூச்சை வெளியிட்டு, உள்ளிழுக்கும்போது முதுகைத் தளர்த்தவும்.",
            commonMistakesEn = "Lifting head/neck off the mat or pulling the knee tightly.",
            commonMistakesTa = "தலையை மேலே தூக்குவது அல்லது முழங்காலை அதிகமாக அழுத்துவது.",
            easierModEn = "Keep opposite knee bent with foot flat on mat to protect the lower back.",
            easierModTa = "மறு காலை மடக்கிப் பாதத்தைத் தரையில் ஊன்றி மென்மையாகச் செய்யலாம்.",
            harderVarEn = "Optional: hug both knees softly and rock side to side slowly for 20 seconds.",
            harderVarTa = "சௌகரியமாக இருந்தால் இரு முழங்கால்களையும் மெதுவாக அணைத்து இடதும் வலதுமாக அசையலாம்."
        ),
        GuidedExerciseItem(
            id = "pcos_yoga_tadasana",
            category = ExerciseCategoryKey.YOGA,
            poseType = PoseIllustrationType.CHILDS_POSE,
            titleEn = "Mountain Posture Stretch (Tadasana)",
            titleTa = "தாடாசனம் (மலை நிலை நீட்சி யோகா)",
            durationMinutes = 8,
            durationOrRepsEn = "3 slow holds of 45s · Mindful breathing",
            durationOrRepsTa = "45 வினாடி × 3 சுற்றுகள் · சீரான சுவாசம்",
            restEn = "20s relaxed standing between holds",
            restTa = "சுற்றுகளுக்கு இடையில் 20 வினாடி தளர்வு",
            intensityEn = "Gentle",
            intensityTa = "மென்மையானது",
            summaryEn = "Full-body upward stretch and grounding posture that improves spine alignment and reduces shoulder tension.",
            summaryTa = "முதுகெலும்பு நேர்த்தியைச் சீராக்கி தோள் இறுக்கத்தையும் மன அழுத்தத்தையும் குறைக்கும் யோகா.",
            stepsEn = listOf(
                "Stand barefoot or on a mat with feet together or comfortably hip-width apart.",
                "Interlace fingers gently and turn palms upward as you inhale and reach arms overhead.",
                "Softly lengthen spine upward without shrugging shoulders toward your ears.",
                "Hold 5–8 slow breaths, then exhale lowering arms calmly beside your body."
            ),
            stepsTa = listOf(
                "பாயில் கால்களைச் சேர்த்து அல்லது இடுப்பளவு அகலத்தில் நேராக நிற்கவும்.",
                "கை விரல்களைக் கோர்த்து மூச்சை உள்ளிழுத்தபடியே கைகளைத் தலைக்கு மேல் நீட்டவும்.",
                "தோள்களை இறுக்காமல் முதுகெலும்பை மேல்நோக்கி மெதுவாக நீட்டவும்.",
                "5–8 ஆழமான மூச்சுகள் நிறுத்தி, பின் மூச்சை விட்டபடி கைகளைக் கீழே இறக்கவும்."
            ),
            safetyNoteEn = "Keep heels firmly grounded if balancing feels unsteady; lift heels slightly only if steady.",
            safetyNoteTa = "சமநிலை சிரமமாக இருந்தால் குதிகால்களைத் தரையிலேயே ஊன்றிச் செய்யவும்.",
            setsCount = 3,
            restSeconds = 20,
            isYogaOrBreathingSection = true
        ),
        GuidedExerciseItem(
            id = "pcos_yoga_trikonasana",
            category = ExerciseCategoryKey.FLEXIBILITY,
            poseType = PoseIllustrationType.HIP_STRETCH,
            titleEn = "Gentle Triangle Stretch (Trikonasana)",
            titleTa = "திரிகோணாசனம் (பக்கவாட்டு இடுப்பு நீட்சி)",
            durationMinutes = 10,
            durationOrRepsEn = "Hold 30s each side × 2 rounds",
            durationOrRepsTa = "இரு பக்கமும் 30 வினாடி × 2 சுற்றுகள்",
            restEn = "30s upright breath between sides",
            restTa = "பக்கங்களுக்கு இடையில் 30 வினாடி ஓய்வு",
            intensityEn = "Gentle",
            intensityTa = "மென்மையானது",
            summaryEn = "Opens side waist, hips, and hamstrings gently to relieve stiffness and refresh pelvic circulation.",
            summaryTa = "இடுப்பு, பக்கவாட்டு உடல் மற்றும் தொடை இறுக்கத்தை மென்மையாகத் தளர்த்தும் நீட்சி யோகா.",
            stepsEn = listOf(
                "Step feet wide apart comfortably; turn right foot outward 90 degrees and left toes slightly inward.",
                "Extend arms out at shoulder height and reach gently to your right before hinging sideways.",
                "Rest bottom hand comfortably on shin or thigh (never forcing the floor); extend top arm gently or keep hand on hip.",
                "Breathe steadily 30 seconds, press through feet to rise smoothly, and repeat on the left side."
            ),
            stepsTa = listOf(
                "கால்களை வசதியாக அகல வைத்து, வலது பாதத்தை வெளிப்புறமாக 90 டிகிரி திருப்பவும்.",
                "கைகளைத் தோளளவு விரித்து வலது பக்கமாக மெதுவாக வளைந்து கீழ் கையைக் கால் அல்லது தொடையில் வைக்கவும்.",
                "தரையைத் தொட வலுக்கட்டாயம் செய்ய வேண்டாம்; மேல் கையை நேராக அல்லது இடுப்பில் வைக்கவும்.",
                "30 வினாடிகள் மெதுவாக மூச்சு விட்டு பின் எழுந்து இடது புறமும் செய்யவும்."
            ),
            safetyNoteEn = "Keep chest open sideways rather than collapsing forward; look straight ahead if neck feels strained.",
            safetyNoteTa = "கழுத்து வலி இருந்தால் மேல் கையைப் பார்க்காமல் நேராகப் பார்த்தபடியே செய்யவும்.",
            setsCount = 2,
            restSeconds = 30,
            isYogaOrBreathingSection = true
        ),
        GuidedExerciseItem(
            id = "pcos_yoga_vrikshasana",
            category = ExerciseCategoryKey.YOGA,
            poseType = PoseIllustrationType.BUTTERFLY,
            titleEn = "Mindful Tree Balance (Vrikshasana)",
            titleTa = "விருக்ஷாசனம் (மர நிலை சமநிலை யோகா)",
            durationMinutes = 8,
            durationOrRepsEn = "Hold 25–30s per leg × 2 rounds",
            durationOrRepsTa = "ஒரு காலுக்கு 25–30 வினாடி × 2 சுற்றுகள்",
            restEn = "20s standing shake-out between sides",
            restTa = "இரு கால்களுக்கும் இடையில் 20 வினாடி ஓய்வு",
            intensityEn = "Gentle",
            intensityTa = "மென்மையானது",
            summaryEn = "Calming single-leg balance pose that quiets mental chatter, improves ankle/hip stability, and supports stress relief.",
            summaryTa = "மன ஒருமைப்பாட்டையும் கால்-இடுப்பு சமநிலையையும் மேம்படுத்தி மன அமைதி தரும் ஆசனம்.",
            stepsEn = listOf(
                "Stand near a wall or chair for optional fingertip support and shift weight softly onto your left foot.",
                "Place right sole comfortably against your left ankle or inner calf (never directly on the knee joint).",
                "Bring palms together gently at your heart center or raise arms softly overhead.",
                "Focus softly on one steady spot ahead for 4–6 breaths, then lower calmly and switch legs."
            ),
            stepsTa = listOf(
                "தேவைப்பட்டால் சுவர் அருகில் நின்று இடது காலில் உடல் எடையைச் சமன் செய்யவும்.",
                "வலது பாதத்தை இடது கணுக்கால் அல்லது முழங்காலுக்குக் கீழே வைக்கவும் (முழங்கால் மூட்டில் வைக்க வேண்டாம்).",
                "கைகளை நெஞ்சின் முன் நமஸ்கார நிலையில் அல்லது தலைக்கு மேல் வைக்கவும்.",
                "முன்னால் ஒரு புள்ளியைப் பார்த்து 4–6 மூச்சுகள் நின்று, பின் மறு காலில் செய்யவும்."
            ),
            safetyNoteEn = "Keep foot low on the ankle or touch wall gently with one hand whenever needed.",
            safetyNoteTa = "சமநிலை தேவைப்பட்டால் சுவரைத் தொட்டுக்கொண்டே பாதத்தைக் கீழே வைத்துச் செய்யலாம்.",
            setsCount = 2,
            restSeconds = 20,
            isYogaOrBreathingSection = true
        ),

        // 5. Breathing Exercises
        GuidedExerciseItem(
            id = "pcos_breath_478",
            category = ExerciseCategoryKey.BREATHING,
            poseType = PoseIllustrationType.BREATHING_CIRCLE,
            titleEn = "Guided Slow Belly & 4-7-8 Calming Breath",
            titleTa = "வழிகாட்டப்பட்ட 4-7-8 அமைதி மூச்சுப்பயிற்சி",
            durationMinutes = 10,
            durationOrRepsEn = "8–10 mins · 6–8 slow calm rounds",
            durationOrRepsTa = "8–10 நிமிடம் · 6–8 மெதுவான சுற்றுகள்",
            restEn = "Return to effortless natural breath for 1 minute",
            restTa = "பயிற்சிக்குப் பின் 1 நிமிடம் இயல்பான சுவாசத்திற்குத் திரும்பவும்",
            intensityEn = "Very Gentle",
            intensityTa = "மிக மென்மையானது",
            summaryEn = "Lengthening the exhale signals your nervous system to unwind after stress, cravings, or poor sleep.",
            summaryTa = "மூச்சை மெதுவாக வெளியிடும் இந்தப் பயிற்சி மன அழுத்தத்தைக் குறைத்து அமைதியைத் தரும்.",
            stepsEn = listOf(
                "Sit upright or lie comfortably with shoulders dropped away from ears.",
                "Inhale softly through your nose for 4 seconds, letting belly expand naturally.",
                "Hold gently for 4–7 seconds only as long as comfortable—never strain.",
                "Exhale slowly like sighing out through pursed lips for 6–8 seconds."
            ),
            stepsTa = listOf(
                "தோள்களைத் தளர்த்தி வசதியாக அமரவும் அல்லது படுக்கவும்.",
                "மூக்கின் வழியே 4 வினாடிகள் மெதுவாக மூச்சை உள்ளிழுத்து வயிறு விரிவதை உணரவும்.",
                "சௌகரியமான அளவு (4–7 வினாடி) மூச்சை அழுத்தமின்றி நிறுத்தவும்.",
                "6–8 வினாடிகள் வாய்வழியாக அல்லது மூக்கின் வழியே மெதுவாக மூச்சை வெளியிடவும்."
            ),
            safetyNoteEn = "Optional relaxation habit. Shorten hold counts to 2–3 seconds if you ever feel lightheaded.",
            safetyNoteTa = "மூச்சு திணறல் அல்லது தலைச்சுற்றல் தோன்றினால் மூச்சைப் பிடிப்பதைக் குறைத்து இயல்பாகச் சுவாசிக்கவும்.",
            isYogaOrBreathingSection = true
        ),

        // 6. Relaxation Practices
        GuidedExerciseItem(
            id = "pcos_relax_body_scan",
            category = ExerciseCategoryKey.RELAXATION,
            poseType = PoseIllustrationType.RELAXATION_SHAVASANA,
            titleEn = "Evening Progressive Muscle Relaxation",
            titleTa = "மாலை நேர உடல் தசை தளர்வுப் பயிற்சி",
            durationMinutes = 10,
            durationOrRepsEn = "8–10 mins · Before bedtime",
            durationOrRepsTa = "8–10 நிமிடம் · தூங்குவதற்கு முன்",
            restEn = "Stay cozy under a light sheet afterward",
            restTa = "பின் அமைதியாக ஓய்வெடுக்கவும்",
            intensityEn = "Restorative",
            intensityTa = "முழு ஓய்வு",
            summaryEn = "Gently releases jaw, shoulder, abdominal, and leg tension to support deeper evening wind-down.",
            summaryTa = "தாடை, தோள், வயிறு மற்றும் கால்களில் உள்ள இறுக்கத்தை நீக்கி நல்ல தூக்கத்திற்கு உதவும்.",
            stepsEn = listOf(
                "Lie comfortably on your bed or mat and dim bright room lights.",
                "Curl toes and flex calves gently for 3 seconds, then fully let go on an exhale.",
                "Squeeze shoulders slightly toward ears for 3 seconds, then drop them completely heavy.",
                "Unclench jaw, soften forehead, and rest in slow natural breathing for 3 minutes."
            ),
            stepsTa = listOf(
                "அறை விளக்கை மங்கலாக்கி படுக்கையில் அல்லது பாயில் சௌகரியமாகப் படுக்கவும்.",
                "கால் விரல்கள் மற்றும் பாதங்களை 3 வினாடி லேசாக இறுக்கிப் பின் மூச்சோடு முழுமையாகத் தளர்த்தவும்.",
                "தோள்களைக் காதுகளை நோக்கி 3 வினாடி உயர்த்தி, பின் முற்றிலுமாகக் கீழே இறக்கித் தளர்த்தவும்.",
                "பற்களைக் கடிக்காமல் முகத்தைத் தளர்த்தி 3 நிமிடம் இயல்பாக மூச்சு விடவும்."
            ),
            safetyNoteEn = "Supports comfort and sleep hygiene; not a medical treatment or hormone guarantee.",
            safetyNoteTa = "மன அமைதிக்கும் தூக்கத்திற்கும் உதவும் பழக்கம் மட்டுமே; மருத்துவ சிகிச்சைக்கு மாற்று அல்ல.",
            isYogaOrBreathingSection = true
        )
    )

    val breathingPractices: List<BreathingPractice> = listOf(
        BreathingPractice(
            id = "breath_belly",
            titleEn = "Gentle Belly Breathing (4-6)",
            titleTa = "மென்மையான வயிற்று மூச்சுப்பயிற்சி (4-6)",
            subtitleEn = "Calm, no breath hold · ideal anytime",
            subtitleTa = "மூச்சைப் பிடிக்கத் தேவையில்லை · எப்போது வேண்டுமானாலும் செய்யலாம்",
            inhaleSec = 4,
            holdSec = 0,
            exhaleSec = 6,
            recommendedRounds = 6,
            guidanceEn = "Place one hand on your lower belly. Breathe in softly as your belly rises, and exhale even slower.",
            guidanceTa = "ஒரு கையை வயிற்றில் வைத்து, வயிறு மெதுவாக விரிய மூச்சை இழுத்து நீளமாக வெளியிடவும்.",
            cautionEn = "Keep breathing comfortable and effortless.",
            cautionTa = "மிக இயல்பாகவும் அழுத்தமின்றியும் சுவாசிக்கவும்."
        ),
        BreathingPractice(
            id = "breath_box",
            titleEn = "Balanced Box Breathing (4-4-4-4)",
            titleTa = "சமநிலை பெட்டி மூச்சுப்பயிற்சி (4-4-4)",
            subtitleEn = "Steady rhythm · eases work stress",
            subtitleTa = "சீரான தாளம் · அன்றாட மன அழுத்தத்தைக் குறைக்க",
            inhaleSec = 4,
            holdSec = 4,
            exhaleSec = 4,
            recommendedRounds = 5,
            guidanceEn = "Inhale smoothly 4s, rest comfortably 4s, exhale slowly 4s.",
            guidanceTa = "4 வினாடி உள்ளிழுக்கவும், 4 வினாடி அமைதியாக நிறுத்தவும், 4 வினாடி வெளியிடவும்.",
            cautionEn = "Skip or shorten holds anytime if uncomfortable.",
            cautionTa = "சிரமமாகத் தோன்றினால் மூச்சை நிறுத்தும் நேரத்தைக் குறைக்கவும்."
        ),
        BreathingPractice(
            id = "breath_478",
            titleEn = "Evening Wind-Down Breath (4-5-7)",
            titleTa = "இரவு அமைதி மூச்சுப்பயிற்சி (4-5-7)",
            subtitleEn = "Gentle longer exhale · before sleep",
            subtitleTa = "தூக்கத்திற்கு முன் நீண்ட வெளிச்சுவாசம்",
            inhaleSec = 4,
            holdSec = 5,
            exhaleSec = 7,
            recommendedRounds = 4,
            guidanceEn = "Inhale quietly through the nose, pause lightly, and release air softly over 7 counts.",
            guidanceTa = "மூக்கின் வழியே மென்மையாக இழுத்து, சிறிது நிறுத்தி, 7 எண்ணிக்கையில் அமைதியாக வெளியிடவும்.",
            cautionEn = "Wellness relaxation practice only; never strain or force lungs.",
            cautionTa = "ஓய்விற்கான பழக்கம் மட்டுமே; நுரையீரலை வருத்தாமல் மெதுவாகச் செய்யவும்."
        )
    )

    fun filterByCategory(category: ExerciseCategoryKey): List<GuidedExerciseItem> =
        if (category == ExerciseCategoryKey.ALL) allPcosExercises else allPcosExercises.filter { it.category == category }

    fun findById(id: String): GuidedExerciseItem? =
        allPcosExercises.firstOrNull { it.id == id }

    fun resolveTodayDayNumber(dayOfWeek: Int = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)): Int =
        when (dayOfWeek) {
            Calendar.MONDAY -> 1
            Calendar.TUESDAY -> 2
            Calendar.WEDNESDAY -> 3
            Calendar.THURSDAY -> 4
            Calendar.FRIDAY -> 5
            Calendar.SATURDAY -> 6
            else -> 7 // Sunday
        }

    fun buildWeeklyPlan(): List<DailyExercisePlanDay> = listOf(
        DailyExercisePlanDay(
            dayNumber = 1,
            dayLabelEn = "Mon · Day 1",
            dayLabelTa = "திங்கள் · நாள் 1",
            focusTitleEn = "Neck-Shoulder & Butterfly Pelvic Stretch",
            focusTitleTa = "கழுத்து-தோள் & பட்டாம்பூச்சி இடுப்பு நீட்சி",
            isRestDay = false,
            restNoteEn = "",
            restNoteTa = "",
            exerciseIds = listOf("pcos_neck_shoulder_stretch", "pcos_hip_pelvic_stretch")
        ),
        DailyExercisePlanDay(
            dayNumber = 2,
            dayLabelEn = "Tue · Day 2",
            dayLabelTa = "செவ்வாய் · நாள் 2",
            focusTitleEn = "Gentle Pelvic Release & Child's Pose Stress Relief",
            focusTitleTa = "இடுப்பு தளர்வு & பாலாசன மன அமைதிப் பயிற்சி",
            isRestDay = false,
            restNoteEn = "",
            restNoteTa = "",
            exerciseIds = listOf("pcos_pelvic_tilt_bridge", "pcos_yoga_childs_pose")
        ),
        DailyExercisePlanDay(
            dayNumber = 3,
            dayLabelEn = "Wed · Day 3",
            dayLabelTa = "புதன் · நாள் 3",
            focusTitleEn = "Mountain Posture Yoga & Calming Breath",
            focusTitleTa = "தாடாசனம் யோகா & அமைதி சுவாசம்",
            isRestDay = false,
            restNoteEn = "",
            restNoteTa = "",
            exerciseIds = listOf("pcos_yoga_tadasana", "pcos_breath_478")
        ),
        DailyExercisePlanDay(
            dayNumber = 4,
            dayLabelEn = "Thu · Day 4",
            dayLabelTa = "வியாழன் · நாள் 4",
            focusTitleEn = "Active Rest: Legs-Up-Wall & Deep Relaxation",
            focusTitleTa = "ஓய்வு & மன அமைதி மீட்பு நாள்",
            isRestDay = true,
            restNoteEn = "Scheduled rest & stress-recovery day for women with PCOS—let your body unwind with restorative yoga and gentle relaxation.",
            restNoteTa = "உடல் சோர்வைத் தவிர்த்து மன அமைதிக்கும் ஹார்மோன் சமநிலைக்கும் உதவும் ஓய்வு நாள்.",
            exerciseIds = listOf("pcos_yoga_legs_wall", "pcos_relax_body_scan")
        ),
        DailyExercisePlanDay(
            dayNumber = 5,
            dayLabelEn = "Fri · Day 5",
            dayLabelTa = "வெள்ளி · நாள் 5",
            focusTitleEn = "Gentle Cobra & Seated Hip-Hamstring Stretch",
            focusTitleTa = "மென்மையான புஜங்காசனம் & அமர்ந்த நிலை நீட்சி",
            isRestDay = false,
            restNoteEn = "",
            restNoteTa = "",
            exerciseIds = listOf("pcos_cobra_stretch", "pcos_seated_stretch")
        ),
        DailyExercisePlanDay(
            dayNumber = 6,
            dayLabelEn = "Sat · Day 6",
            dayLabelTa = "சனி · நாள் 6",
            focusTitleEn = "Side Stretch Yoga & Mindful Morning Walk",
            focusTitleTa = "பக்கவாட்டு நீட்சி யோகா & அமைதி நடைபயிற்சி",
            isRestDay = false,
            restNoteEn = "",
            restNoteTa = "",
            exerciseIds = listOf("pcos_yoga_trikonasana", "pcos_walk_liss")
        ),
        DailyExercisePlanDay(
            dayNumber = 7,
            dayLabelEn = "Sun · Day 7",
            dayLabelTa = "ஞாயிறு · நாள் 7",
            focusTitleEn = "Rest, Reclined Butterfly & Evening Calm Breath",
            focusTitleTa = "ஓய்வு, பட்டாம்பூச்சி யோகா & மாலை அமைதி சுவாசம்",
            isRestDay = true,
            restNoteEn = "Weekly recovery day! Ease stress gently with Reclined Butterfly stretches and Nadi Shodhana / slow calming breathwork.",
            restNoteTa = "தசைகளும் மனமும் புத்துணர்ச்சி பெறும் ஓய்வு நாள்.",
            exerciseIds = listOf("pcos_yoga_butterfly", "pcos_breath_478")
        )
    )
}
