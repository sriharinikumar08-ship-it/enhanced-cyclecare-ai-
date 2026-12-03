package com.simats.enhancedcyclecareai.domain.guidance

import com.simats.enhancedcyclecareai.data.model.CycleRecord
import com.simats.enhancedcyclecareai.data.model.SymptomRecord
import com.simats.enhancedcyclecareai.data.session.SessionManager
import com.simats.enhancedcyclecareai.domain.analysis.ProlongedCycleAlertLevel
import com.simats.enhancedcyclecareai.domain.analysis.ProlongedCycleEvaluator
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

enum class DataCompleteness {
    COMPLETE,
    PARTIAL,
    LIMITED
}

data class PersonalizedExerciseReason(
    val exerciseId: String,
    val reasonEn: String,
    val reasonTa: String
)

data class PersonalizedMovementProfile(
    val dataCompleteness: DataCompleteness,
    val isLimitedData: Boolean,
    val cycleRecordsCount: Int,
    val symptomRecordsCount: Int,
    val lifestyleRecordsCount: Int,
    val cycleSummaryEn: String,
    val cycleSummaryTa: String,
    val symptomSummaryEn: String,
    val symptomSummaryTa: String,
    val lifestyleSummaryEn: String,
    val lifestyleSummaryTa: String,
    val limitedDataNoticeEn: String?,
    val limitedDataNoticeTa: String?,
    val todayFocusTitleEn: String,
    val todayFocusTitleTa: String,
    val personalizedPlanRationaleEn: String,
    val personalizedPlanRationaleTa: String,
    val cautionNoteEn: String?,
    val cautionNoteTa: String?,
    val weeklyPlan: List<DailyExercisePlanDay>,
    val exerciseReasons: Map<String, PersonalizedExerciseReason>,
    val recommendedYogaIds: List<String>,
    val recommendedRelaxationIds: List<String>,
    val recommendedBreathingId: String,
    val recommendedBreathingReasonEn: String,
    val recommendedBreathingReasonTa: String
) {
    fun displayCycleSummary(lang: String): String = if (lang == "ta") cycleSummaryTa else cycleSummaryEn
    fun displaySymptomSummary(lang: String): String = if (lang == "ta") symptomSummaryTa else symptomSummaryEn
    fun displayLifestyleSummary(lang: String): String = if (lang == "ta") lifestyleSummaryTa else lifestyleSummaryEn
    fun displayLimitedDataNotice(lang: String): String? = if (lang == "ta") limitedDataNoticeTa else limitedDataNoticeEn
    fun displayTodayFocusTitle(lang: String): String = if (lang == "ta") todayFocusTitleTa else todayFocusTitleEn
    fun displayPlanRationale(lang: String): String = if (lang == "ta") personalizedPlanRationaleTa else personalizedPlanRationaleEn
    fun displayCautionNote(lang: String): String? = if (lang == "ta") cautionNoteTa else cautionNoteEn
    fun displayBreathingReason(lang: String): String = if (lang == "ta") recommendedBreathingReasonTa else recommendedBreathingReasonEn

    fun reasonForExercise(id: String, lang: String): String? {
        val reason = exerciseReasons[id] ?: return null
        return if (lang == "ta") reason.reasonTa else reason.reasonEn
    }
}

/**
 * Generates personalized beginner-friendly (~10 min each, 2/day) PCOS Exercise Care,
 * Yoga, and Breathing recommendations directly from the user's Cycle, Symptom, and
 * Lifestyle tracking records—never claiming to diagnose or cure PCOS.
 */
object PersonalizedPcosMovementEngine {

    private data class CycleObservations(
        val validCycles: List<CycleRecord>,
        val completedLengths: List<Int>,
        val avgLength: Int?,
        val minLength: Int?,
        val maxLength: Int?,
        val variationDays: Int,
        val isMenstrualWindow: Boolean,
        val isIrregularOrLong: Boolean,
        val isProlonged60: Boolean,
        val isProlonged90: Boolean,
        val currentCycleDay: Int,
        val lastStartFormatted: String,
        val summaryEn: String,
        val summaryTa: String
    )

    private data class SymptomObservations(
        val validSymptoms: List<SymptomRecord>,
        val topSymptoms: List<String>,
        val peakSeverity: Float,
        val recentAvgSeverity: Float,
        val trend: String, // "ELEVATED", "IMPROVING", "STEADY", "NONE"
        val hasCrampsOrPelvicPain: Boolean,
        val hasBloating: Boolean,
        val hasFatigue: Boolean,
        val hasStressMoodOrHeadache: Boolean,
        val isSevereTrend: Boolean,
        val summaryEn: String,
        val summaryTa: String
    )

    private data class LifestyleObservations(
        val validRecords: List<SessionManager.LifestyleRecord>,
        val avgSleepHours: Double?,
        val latestSleepHours: Int?,
        val avgStressLevel: Double?,
        val latestStressLevel: Int?,
        val avgActiveMinutes: Double?,
        val walkingCount: Int,
        val yogaCount: Int,
        val workoutCount: Int,
        val breathingCount: Int,
        val restDayCount: Int,
        val isHighStress: Boolean,
        val isShortSleep: Boolean,
        val isSedentaryOrLowActivity: Boolean,
        val isAlreadyActive: Boolean,
        val summaryEn: String,
        val summaryTa: String
    )

    fun analyzeAndRecommend(
        cycles: List<CycleRecord>,
        symptoms: List<SymptomRecord>,
        lifestyleRecords: List<SessionManager.LifestyleRecord>,
        completedExerciseLogs: List<SessionManager.ExerciseLogRecord> = emptyList(),
        todayDayOfWeek: Int = Calendar.getInstance().get(Calendar.DAY_OF_WEEK),
        referenceToday: Date = Date()
    ): PersonalizedMovementProfile {
        val cycleObs = analyzeCycles(cycles, referenceToday)
        val symptomObs = analyzeSymptoms(symptoms, referenceToday)
        val lifestyleObs = analyzeLifestyle(lifestyleRecords, completedExerciseLogs)

        val presentSources = listOf(
            cycleObs.validCycles.isNotEmpty(),
            symptomObs.validSymptoms.isNotEmpty(),
            lifestyleObs.validRecords.isNotEmpty()
        ).count { it }

        val completeness = when (presentSources) {
            3 -> DataCompleteness.COMPLETE
            0 -> DataCompleteness.LIMITED
            else -> DataCompleteness.PARTIAL
        }

        val isLimitedData = presentSources < 3
        val (noticeEn, noticeTa) = buildLimitedDataNotice(cycleObs, symptomObs, lifestyleObs, completeness)

        val allExercises = PcosExerciseCatalog.allPcosExercises
        val scoreById = mutableMapOf<String, Int>()
        val reasonById = mutableMapOf<String, PersonalizedExerciseReason>()

        allExercises.forEach { item ->
            val (score, reason) = scoreExercise(item, cycleObs, symptomObs, lifestyleObs)
            scoreById[item.id] = score
            reasonById[item.id] = reason
        }

        val todayDayNumber = PcosExerciseCatalog.resolveTodayDayNumber(todayDayOfWeek)
        val weeklyPlan = buildPersonalizedWeeklyPlan(
            todayDayNumber = todayDayNumber,
            scoreById = scoreById,
            cycle = cycleObs,
            symptom = symptomObs,
            lifestyle = lifestyleObs
        )

        val todayDay = weeklyPlan.first { it.dayNumber == todayDayNumber }
        val (rationaleEn, rationaleTa) = buildOverallRationale(cycleObs, symptomObs, lifestyleObs, todayDay)
        val (cautionEn, cautionTa) = buildCautionNote(cycleObs, symptomObs)

        val recommendedYogaIds = allExercises
            .filter { it.category == ExerciseCategoryKey.YOGA || it.category == ExerciseCategoryKey.FLEXIBILITY }
            .sortedByDescending { scoreById[it.id] ?: 0 }
            .map { it.id }

        val recommendedRelaxationIds = allExercises
            .filter { it.category == ExerciseCategoryKey.RELAXATION || it.category == ExerciseCategoryKey.BREATHING }
            .sortedByDescending { scoreById[it.id] ?: 0 }
            .map { it.id }

        val (breathingId, breathReasonEn, breathReasonTa) = chooseBestBreathingPractice(cycleObs, symptomObs, lifestyleObs)

        return PersonalizedMovementProfile(
            dataCompleteness = completeness,
            isLimitedData = isLimitedData,
            cycleRecordsCount = cycleObs.validCycles.size,
            symptomRecordsCount = symptomObs.validSymptoms.size,
            lifestyleRecordsCount = lifestyleObs.validRecords.size,
            cycleSummaryEn = cycleObs.summaryEn,
            cycleSummaryTa = cycleObs.summaryTa,
            symptomSummaryEn = symptomObs.summaryEn,
            symptomSummaryTa = symptomObs.summaryTa,
            lifestyleSummaryEn = lifestyleObs.summaryEn,
            lifestyleSummaryTa = lifestyleObs.summaryTa,
            limitedDataNoticeEn = noticeEn,
            limitedDataNoticeTa = noticeTa,
            todayFocusTitleEn = todayDay.focusTitleEn,
            todayFocusTitleTa = todayDay.focusTitleTa,
            personalizedPlanRationaleEn = rationaleEn,
            personalizedPlanRationaleTa = rationaleTa,
            cautionNoteEn = cautionEn,
            cautionNoteTa = cautionTa,
            weeklyPlan = weeklyPlan,
            exerciseReasons = reasonById,
            recommendedYogaIds = recommendedYogaIds,
            recommendedRelaxationIds = recommendedRelaxationIds,
            recommendedBreathingId = breathingId,
            recommendedBreathingReasonEn = breathReasonEn,
            recommendedBreathingReasonTa = breathReasonTa
        )
    }

    private fun analyzeCycles(cycles: List<CycleRecord>, referenceToday: Date): CycleObservations {
        val validCycles = cycles
            .mapNotNull { rec -> ProlongedCycleEvaluator.parseAnyDate(rec.periodStartDate)?.let { rec to it } }
            .sortedBy { it.second.time }
            .map { it.first }

        if (validCycles.isEmpty()) {
            return CycleObservations(
                validCycles = emptyList(),
                completedLengths = emptyList(),
                avgLength = null,
                minLength = null,
                maxLength = null,
                variationDays = 0,
                isMenstrualWindow = false,
                isIrregularOrLong = false,
                isProlonged60 = false,
                isProlonged90 = false,
                currentCycleDay = 0,
                lastStartFormatted = "",
                summaryEn = "No Cycle Tracking entries recorded yet.",
                summaryTa = "மாதவிடாய் சுழற்சிப் பதிவுகள் இன்னும் சேர்க்கப்படவில்லை."
            )
        }

        val completedLengths = mutableListOf<Int>()
        for (i in 0 until validCycles.size - 1) {
            val d1 = ProlongedCycleEvaluator.parseAnyDate(validCycles[i].periodStartDate)
            val d2 = ProlongedCycleEvaluator.parseAnyDate(validCycles[i + 1].periodStartDate)
            if (d1 != null && d2 != null && d2.after(d1)) {
                val days = ((d2.time - d1.time) / (1000L * 60 * 60 * 24)).toInt()
                if (days in 15..120) completedLengths.add(days)
            }
        }

        val status = ProlongedCycleEvaluator.evaluate(validCycles, referenceToday = referenceToday)
        val latest = validCycles.last()
        val latestStart = ProlongedCycleEvaluator.parseAnyDate(latest.periodStartDate)
        val latestEnd = latest.periodEndDate?.let { ProlongedCycleEvaluator.parseAnyDate(it) }
        val todayNorm = normalizeMidnight(referenceToday)
        val isMenstrualWindow = status.daysSinceLastStart in 0..5 ||
            (latestStart != null && latestEnd != null && !todayNorm.before(normalizeMidnight(latestStart)) && !todayNorm.after(normalizeMidnight(latestEnd)))

        val minLen = completedLengths.minOrNull()
        val maxLen = completedLengths.maxOrNull()
        val avgLen = if (completedLengths.isNotEmpty()) completedLengths.average().roundToInt() else null
        val variation = if (minLen != null && maxLen != null) maxLen - minLen else 0
        val isProlonged60 = status.alertLevel != ProlongedCycleAlertLevel.NONE
        val isProlonged90 = status.alertLevel == ProlongedCycleAlertLevel.STRONG_90
        val isIrregularOrLong = variation >= 8 || (avgLen != null && (avgLen > 35 || avgLen < 22)) || status.daysSinceLastStart >= 45 || isProlonged60

        val summaryEn = buildString {
            when {
                completedLengths.size >= 2 -> {
                    val rhythmLabel = if (isIrregularOrLong) "Irregular/variable rhythm" else "Consistent rhythm"
                    append("$rhythmLabel (${completedLengths.size} cycles: $minLen–$maxLen days, avg ${avgLen}d). ")
                }
                completedLengths.size == 1 -> {
                    append("1 completed cycle recorded (${completedLengths.first()} days). ")
                }
                else -> {
                    append("1 cycle start recorded (${status.lastStartFormatted}). ")
                }
            }
            append("Ongoing Cycle Day ${status.currentCycleDay}")
            if (isMenstrualWindow) append(" · active period window")
            else if (isProlonged60) append(" · ${status.daysSinceLastStart} days since last period")
            append(".")
        }

        val summaryTa = buildString {
            when {
                completedLengths.size >= 2 -> {
                    val rhythmLabel = if (isIrregularOrLong) "மாறுபடும் சுழற்சி" else "சீரான சுழற்சி"
                    append("$rhythmLabel (${completedLengths.size} சுழற்சிகள்: $minLen–$maxLen நாட்கள், சராசரி ${avgLen} நாள்). ")
                }
                else -> append("சுழற்சிப் பதிவுகள் (${validCycles.size}) உள்ளன. ")
            }
            append("தற்போதைய சுழற்சி நாள் ${status.currentCycleDay}.")
        }

        return CycleObservations(
            validCycles = validCycles,
            completedLengths = completedLengths,
            avgLength = avgLen,
            minLength = minLen,
            maxLength = maxLen,
            variationDays = variation,
            isMenstrualWindow = isMenstrualWindow,
            isIrregularOrLong = isIrregularOrLong,
            isProlonged60 = isProlonged60,
            isProlonged90 = isProlonged90,
            currentCycleDay = status.currentCycleDay,
            lastStartFormatted = status.lastStartFormatted,
            summaryEn = summaryEn,
            summaryTa = summaryTa
        )
    }

    private fun analyzeSymptoms(symptoms: List<SymptomRecord>, referenceToday: Date): SymptomObservations {
        val validSymptoms = symptoms
            .mapNotNull { rec -> ProlongedCycleEvaluator.parseAnyDate(rec.symptomDate)?.let { rec to it } }
            .sortedBy { it.second.time }

        if (validSymptoms.isEmpty()) {
            return SymptomObservations(
                validSymptoms = emptyList(),
                topSymptoms = emptyList(),
                peakSeverity = 0f,
                recentAvgSeverity = 0f,
                trend = "NONE",
                hasCrampsOrPelvicPain = false,
                hasBloating = false,
                hasFatigue = false,
                hasStressMoodOrHeadache = false,
                isSevereTrend = false,
                summaryEn = "No Symptom Tracking entries recorded yet.",
                summaryTa = "அறிகுறிப் பதிவுகள் இன்னும் சேர்க்கப்படவில்லை."
            )
        }

        val freqMap = mutableMapOf<String, Int>()
        var peakSeverity = 0f
        val recentCutoffMs = referenceToday.time - 14L * 24 * 60 * 60 * 1000
        val recentSev = mutableListOf<Float>()
        val priorSev = mutableListOf<Float>()

        var cramps = false
        var bloating = false
        var fatigue = false
        var stressMoodHead = false

        validSymptoms.forEach { (rec, date) ->
            val cleanName = rec.symptomName.trim().ifBlank { "General discomfort" }
            freqMap[cleanName] = (freqMap[cleanName] ?: 0) + 1
            val sev = parseSeverity(rec.severity)
            if (sev > peakSeverity) peakSeverity = sev
            if (date.time >= recentCutoffMs) recentSev.add(sev) else priorSev.add(sev)

            val lower = "${cleanName} ${rec.notes.orEmpty()}".lowercase(Locale.ENGLISH)
            if (lower.containsAny("cramp", "pelvic", "back", "ache", "pain", "heavy flow")) cramps = true
            if (lower.containsAny("bloat", "gas", "digest", "stomach", "nausea")) bloating = true
            if (lower.containsAny("fatigue", "tired", "exhaust", "weak", "dizzy", "low energy")) fatigue = true
            if (lower.containsAny("stress", "anxiety", "mood", "irritab", "sad", "headache", "migraine", "insomnia", "sleep")) stressMoodHead = true
        }

        val topSymptoms = freqMap.entries.sortedByDescending { it.value }.map { it.key }.take(3)
        val recentAvg = if (recentSev.isNotEmpty()) recentSev.average().toFloat() else validSymptoms.map { parseSeverity(it.first.severity) }.average().toFloat()
        val priorAvg = if (priorSev.isNotEmpty()) priorSev.average().toFloat() else recentAvg
        val trend = when {
            priorSev.isNotEmpty() && recentSev.isNotEmpty() && recentAvg - priorAvg >= 1.0f -> "ELEVATED"
            priorSev.isNotEmpty() && recentSev.isNotEmpty() && priorAvg - recentAvg >= 1.0f -> "IMPROVING"
            else -> "STEADY"
        }
        val isSevereTrend = peakSeverity >= 7f || recentAvg >= 6.5f

        val trendLabelEn = when (trend) {
            "ELEVATED" -> "recent intensity elevated"
            "IMPROVING" -> "recent intensity easing"
            else -> "steady severity"
        }
        val topText = topSymptoms.joinToString(", ")
        val summaryEn = "${validSymptoms.size} logs · Top: $topText (peak ${peakSeverity.roundToInt()}/10, $trendLabelEn)."
        val summaryTa = "${validSymptoms.size} அறிகுறிகள் · முக்கியம்: $topText (அதிகபட்சம் ${peakSeverity.roundToInt()}/10)."

        return SymptomObservations(
            validSymptoms = validSymptoms.map { it.first },
            topSymptoms = topSymptoms,
            peakSeverity = peakSeverity,
            recentAvgSeverity = recentAvg,
            trend = trend,
            hasCrampsOrPelvicPain = cramps,
            hasBloating = bloating,
            hasFatigue = fatigue,
            hasStressMoodOrHeadache = stressMoodHead,
            isSevereTrend = isSevereTrend,
            summaryEn = summaryEn,
            summaryTa = summaryTa
        )
    }

    private fun analyzeLifestyle(
        records: List<SessionManager.LifestyleRecord>,
        completedExerciseLogs: List<SessionManager.ExerciseLogRecord>
    ): LifestyleObservations {
        if (records.isEmpty() && completedExerciseLogs.isEmpty()) {
            return LifestyleObservations(
                validRecords = emptyList(),
                avgSleepHours = null,
                latestSleepHours = null,
                avgStressLevel = null,
                latestStressLevel = null,
                avgActiveMinutes = null,
                walkingCount = 0,
                yogaCount = 0,
                workoutCount = 0,
                breathingCount = 0,
                restDayCount = 0,
                isHighStress = false,
                isShortSleep = false,
                isSedentaryOrLowActivity = false,
                isAlreadyActive = false,
                summaryEn = "No Lifestyle Tracking records logged yet.",
                summaryTa = "வாழ்க்கை முறைப் பதிவுகள் இன்னும் சேர்க்கப்படவில்லை."
            )
        }

        val sorted = records.sortedByDescending {
            ProlongedCycleEvaluator.parseAnyDate(it.date)?.time ?: it.recordedAtMillis
        }
        val recent = sorted.take(10)

        val sleepList = recent.mapNotNull { rec -> rec.sleepHours.takeIf { it in 1..24 } }
        val stressList = recent.mapNotNull { rec -> rec.stressLevel.takeIf { it in 1..5 } }
        val avgSleep = if (sleepList.isNotEmpty()) sleepList.average() else null
        val latestSleep = sleepList.firstOrNull()
        val avgStress = if (stressList.isNotEmpty()) stressList.average() else null
        val latestStress = stressList.firstOrNull()

        var walk = 0
        var yoga = 0
        var workout = 0
        var breathing = 0
        var rest = 0
        var deskSignal = false
        val minuteSamples = mutableListOf<Int>()

        recent.forEach { rec ->
            val act = rec.activity.lowercase(Locale.ENGLISH)
            val obs = rec.observations.lowercase(Locale.ENGLISH)
            val parsedMins = extractLeadingMinutes(rec.activeMinutes)
            when {
                act.contains("rest") || act.contains("sedentary") || act.contains("none") -> {
                    rest++
                    minuteSamples.add(0)
                }
                act.contains("walk") -> {
                    walk++
                    minuteSamples.add(parsedMins ?: 15)
                }
                act.contains("yoga") -> {
                    yoga++
                    minuteSamples.add(parsedMins ?: 15)
                }
                act.contains("breath") || act.contains("relax") -> {
                    breathing++
                    minuteSamples.add(parsedMins ?: 10)
                }
                act.contains("workout") || act.contains("exercise") -> {
                    workout++
                    minuteSamples.add(parsedMins ?: 20)
                }
                else -> {
                    if ((parsedMins ?: 0) > 0) minuteSamples.add(parsedMins!!) else rest++
                }
            }
            if (obs.containsAny("desk", "sitting", "sedentary", "university", "office", "busy", "tired", "no walk")) {
                deskSignal = true
            }
        }

        val avgMins = if (minuteSamples.isNotEmpty()) minuteSamples.average() else null
        val isHighStress = (latestStress != null && latestStress >= 4) || (avgStress != null && avgStress >= 3.5)
        val isShortSleep = (latestSleep != null && latestSleep <= 6) || (avgSleep != null && avgSleep < 6.5)
        val activeSessions = walk + yoga + workout + completedExerciseLogs.size
        val isSedentaryOrLowActivity = recent.isNotEmpty() && (
            rest >= (recent.size + 1) / 2 ||
                (avgMins != null && avgMins < 15.0 && activeSessions == 0) ||
                (deskSignal && (avgMins == null || avgMins < 20.0))
            )
        val isAlreadyActive = activeSessions >= 2 && (avgMins == null || avgMins >= 20.0) && !isSedentaryOrLowActivity

        val partsEn = mutableListOf<String>()
        val partsTa = mutableListOf<String>()
        if (recent.isNotEmpty()) {
            partsEn.add("${recent.size} logs")
            partsTa.add("${recent.size} பதிவுகள்")
        }
        avgStress?.let {
            partsEn.add("stress ${String.format(Locale.ENGLISH, "%.1f", it)}/5")
            partsTa.add("மன அழுத்தம் ${String.format(Locale.ENGLISH, "%.1f", it)}/5")
        }
        avgSleep?.let {
            partsEn.add("sleep ${String.format(Locale.ENGLISH, "%.1f", it)}h")
            partsTa.add("தூக்கம் ${String.format(Locale.ENGLISH, "%.1f", it)} மணி")
        }
        when {
            isSedentaryOrLowActivity -> {
                partsEn.add("sedentary/rest-heavy pattern")
                partsTa.add("ஓய்வு/உட்கார்ந்த வேலை அதிகம்")
            }
            isAlreadyActive -> {
                partsEn.add("active ($walk walk, $yoga yoga, $workout workout)")
                partsTa.add("சுறுசுறுப்பான இயக்கம்")
            }
            else -> {
                partsEn.add("mixed light activity")
                partsTa.add("மிதமான இயக்கம்")
            }
        }
        if (completedExerciseLogs.isNotEmpty()) {
            partsEn.add("${completedExerciseLogs.size} guided sessions completed")
        }

        return LifestyleObservations(
            validRecords = sorted,
            avgSleepHours = avgSleep,
            latestSleepHours = latestSleep,
            avgStressLevel = avgStress,
            latestStressLevel = latestStress,
            avgActiveMinutes = avgMins,
            walkingCount = walk,
            yogaCount = yoga,
            workoutCount = workout,
            breathingCount = breathing,
            restDayCount = rest,
            isHighStress = isHighStress,
            isShortSleep = isShortSleep,
            isSedentaryOrLowActivity = isSedentaryOrLowActivity,
            isAlreadyActive = isAlreadyActive,
            summaryEn = partsEn.joinToString(" · ") + ".",
            summaryTa = partsTa.joinToString(" · ") + "."
        )
    }

    private fun scoreExercise(
        item: GuidedExerciseItem,
        cycle: CycleObservations,
        symptom: SymptomObservations,
        lifestyle: LifestyleObservations
    ): Pair<Int, PersonalizedExerciseReason> {
        var score = 10
        val cuesEn = mutableListOf<String>()
        val cuesTa = mutableListOf<String>()

        fun addCue(points: Int, en: String, ta: String) {
            score += points
            if (en !in cuesEn) cuesEn.add(en)
            if (ta !in cuesTa) cuesTa.add(ta)
        }

        val id = item.id

        // 1. Cycle phase & irregularity matching
        if (cycle.isMenstrualWindow) {
            if (id in setOf("pcos_yoga_childs_pose", "pcos_yoga_legs_wall", "pcos_yoga_butterfly", "pcos_pelvic_tilt_bridge", "pcos_breath_478", "pcos_relax_body_scan")) {
                addCue(42, "gentle comfort during your active period window (Day ${cycle.currentCycleDay})", "மாதவிடாய் நாட்களில் மென்மையான இடுப்பு வசதிக்காக")
            } else if (id in setOf("pcos_step_march", "pcos_yoga_trikonasana", "pcos_yoga_vrikshasana")) {
                score -= 22
            }
        }
        if (cycle.isIrregularOrLong) {
            if (id in setOf("pcos_walk_liss", "pcos_yoga_legs_wall", "pcos_yoga_butterfly", "pcos_breath_478", "pcos_pelvic_tilt_bridge", "pcos_relax_body_scan")) {
                addCue(28, "calming movement for irregular/extended cycles", "மாறுபடும் சுழற்சியில் மன அமைதி & சமநிலைக்கு")
            }
        }

        // 2. Symptom matching
        if (symptom.hasCrampsOrPelvicPain) {
            if (id in setOf("pcos_pelvic_tilt_bridge", "pcos_yoga_childs_pose", "pcos_hip_pelvic_stretch", "pcos_yoga_butterfly", "pcos_ankle_hamstring_stretch", "pcos_yoga_legs_wall")) {
                addCue(44, "targets logged cramps / pelvic & lower-back discomfort", "பதிவு செய்யப்பட்ட இடுப்பு / முதுகு வலி தளர்வுக்கு")
            }
        }
        if (symptom.hasBloating) {
            if (id in setOf("pcos_ankle_hamstring_stretch", "pcos_walk_liss", "pcos_yoga_butterfly", "pcos_seated_stretch")) {
                addCue(36, "eases abdominal bloating and supports comfortable digestion", "வயிற்று உப்புசம் மற்றும் செரிமான வசதிக்கு")
            }
        }
        if (symptom.hasFatigue || symptom.isSevereTrend) {
            if (id in setOf("pcos_yoga_legs_wall", "pcos_relax_body_scan", "pcos_breath_478", "pcos_yoga_childs_pose", "pcos_neck_shoulder_stretch")) {
                addCue(38, "low-strain restorative recovery for fatigue or high symptom severity", "சோர்வு / அதிக அறிகுறி நாட்களில் ஓய்வு தரும் பயிற்சி")
            } else if (id in setOf("pcos_step_march", "pcos_yoga_trikonasana")) {
                score -= 20
            }
        }
        if (symptom.hasStressMoodOrHeadache) {
            if (id in setOf("pcos_neck_shoulder_stretch", "pcos_breath_478", "pcos_relax_body_scan", "pcos_yoga_childs_pose", "pcos_yoga_tadasana")) {
                addCue(34, "releases neck tension and calms headache or mood strain", "தலைவலி, கழுத்து இறுக்கம் மற்றும் மன அழுத்தம் தணிக்க")
            }
        }

        // 3. Lifestyle matching (stress, sleep, sedentary vs active)
        if (lifestyle.isHighStress) {
            if (id in setOf("pcos_breath_478", "pcos_relax_body_scan", "pcos_yoga_legs_wall", "pcos_yoga_childs_pose", "pcos_neck_shoulder_stretch")) {
                addCue(44, "buffers recorded high stress (${lifestyle.latestStressLevel ?: lifestyle.avgStressLevel?.roundToInt()}/5)", "உயர்ந்த மன அழுத்தத்தைக் குறைக்க உதவும்")
            }
        }
        if (lifestyle.isShortSleep) {
            if (id in setOf("pcos_relax_body_scan", "pcos_yoga_legs_wall", "pcos_breath_478")) {
                addCue(40, "supports sleep wind-down with short recorded sleep", "குறைந்த தூக்க நேரத்திற்கு இரவு அமைதிப் பயிற்சி")
            }
        }
        if (lifestyle.isSedentaryOrLowActivity) {
            if (id in setOf("pcos_walk_liss", "pcos_step_march", "pcos_neck_shoulder_stretch", "pcos_hip_pelvic_stretch", "pcos_yoga_tadasana", "pcos_cobra_stretch")) {
                addCue(42, "reduces sedentary stiffness with an approachable 10-min start", "உட்கார்ந்த நிலை இறுக்கத்தை நீக்கும் எளிய 10 நிமிடத் தொடக்கம்")
            }
        } else if (lifestyle.isAlreadyActive) {
            if (id in setOf("pcos_hip_pelvic_stretch", "pcos_seated_stretch", "pcos_cobra_stretch", "pcos_yoga_trikonasana", "pcos_yoga_vrikshasana", "pcos_yoga_butterfly", "pcos_breath_478")) {
                addCue(28, "adds gentle mobility & balance alongside your active lifestyle logs", "உங்கள் வழக்கமான நடை/பயிற்சியுடன் கூடுதல் நெகிழ்வுத்தன்மை")
            }
        }

        // Baseline gentle bonus when data is limited
        if (cuesEn.isEmpty()) {
            if (id in setOf("pcos_walk_liss", "pcos_hip_pelvic_stretch", "pcos_neck_shoulder_stretch", "pcos_yoga_butterfly", "pcos_breath_478")) {
                score += 18
                cuesEn.add("balanced ~10-minute beginner routine while building your history")
                cuesTa.add("தொடக்க நிலைக்கான சமநிலையான ~10 நிமிடப் பயிற்சி")
            } else {
                cuesEn.add("gentle beginner-friendly PCOS wellness option (~${item.durationMinutes} min)")
                cuesTa.add("பெண்களுக்கான மென்மையான ~${item.durationMinutes} நிமிடப் பயிற்சி")
            }
        }

        return score to PersonalizedExerciseReason(
            exerciseId = id,
            reasonEn = cuesEn.take(2).joinToString(" · ").replaceFirstChar { it.uppercase() },
            reasonTa = cuesTa.take(2).joinToString(" · ")
        )
    }

    private fun buildPersonalizedWeeklyPlan(
        todayDayNumber: Int,
        scoreById: Map<String, Int>,
        cycle: CycleObservations,
        symptom: SymptomObservations,
        lifestyle: LifestyleObservations
    ): List<DailyExercisePlanDay> {
        val activeCandidates = listOf(
            "pcos_walk_liss",
            "pcos_hip_pelvic_stretch",
            "pcos_neck_shoulder_stretch",
            "pcos_pelvic_tilt_bridge",
            "pcos_cobra_stretch",
            "pcos_seated_stretch",
            "pcos_ankle_hamstring_stretch",
            "pcos_yoga_tadasana",
            "pcos_yoga_trikonasana",
            "pcos_yoga_vrikshasana",
            "pcos_step_march"
        ).sortedByDescending { scoreById[it] ?: 0 }

        val calmCandidates = listOf(
            "pcos_yoga_legs_wall",
            "pcos_yoga_childs_pose",
            "pcos_yoga_butterfly",
            "pcos_breath_478",
            "pcos_relax_body_scan"
        ).sortedByDescending { scoreById[it] ?: 0 }

        val dayHeaders = listOf(
            Triple(1, "Mon · Day 1", "திங்கள் · நாள் 1"),
            Triple(2, "Tue · Day 2", "செவ்வாய் · நாள் 2"),
            Triple(3, "Wed · Day 3", "புதன் · நாள் 3"),
            Triple(4, "Thu · Day 4", "வியாழன் · நாள் 4"),
            Triple(5, "Fri · Day 5", "வெள்ளி · நாள் 5"),
            Triple(6, "Sat · Day 6", "சனி · நாள் 6"),
            Triple(7, "Sun · Day 7", "ஞாயிறு · நாள் 7")
        )

        val needHeavyCalmToday = cycle.isMenstrualWindow || symptom.isSevereTrend || (lifestyle.isHighStress && lifestyle.isShortSleep)
        val usedPairs = mutableSetOf<Set<String>>()
        var activePtr = 0
        var calmPtr = 0

        fun pickPair(preferRestorative: Boolean): List<String> {
            val primaryPool = if (preferRestorative) calmCandidates else activeCandidates
            val secondaryPool = if (preferRestorative) listOf("pcos_breath_478", "pcos_relax_body_scan", "pcos_yoga_butterfly", "pcos_yoga_legs_wall", "pcos_yoga_childs_pose") else calmCandidates + activeCandidates

            for (shift in primaryPool.indices) {
                val idx1 = ((if (preferRestorative) calmPtr else activePtr) + shift) % primaryPool.size
                val first = primaryPool[idx1]
                for (second in secondaryPool) {
                    if (second != first) {
                        val candidateSet = setOf(first, second)
                        if (candidateSet !in usedPairs) {
                            usedPairs.add(candidateSet)
                            if (preferRestorative) calmPtr = (idx1 + 1) % primaryPool.size
                            else activePtr = (idx1 + 1) % primaryPool.size
                            return listOf(first, second)
                        }
                    }
                }
            }
            val a = primaryPool.first()
            val b = secondaryPool.first { it != a }
            return listOf(a, b)
        }

        val restDayNumbers = if (needHeavyCalmToday) setOf(todayDayNumber, ((todayDayNumber + 2) % 7) + 1) else setOf(4, 7)

        return dayHeaders.map { (dayNum, labelEn, labelTa) ->
            val isToday = dayNum == todayDayNumber
            val isRestDay = dayNum in restDayNumbers || (isToday && needHeavyCalmToday)
            val pair = pickPair(preferRestorative = isRestDay)
            val ex1 = PcosExerciseCatalog.findById(pair[0])
            val ex2 = PcosExerciseCatalog.findById(pair[1])

            val focusEn = when {
                isToday && cycle.isMenstrualWindow -> "Period Comfort · 2 Gentle Restorative Picks"
                isToday && lifestyle.isHighStress -> "Stress & Calm · Matched to Your Logs"
                isToday && lifestyle.isSedentaryOrLowActivity -> "Desk Reset · 2 Easy 10-Min Moves"
                isToday && symptom.hasCrampsOrPelvicPain -> "Pelvic Relief · Tailored to Logged Symptoms"
                isRestDay -> "Recovery & Calm · Restorative Yoga & Breath"
                else -> "${ex1?.category?.shortEn ?: "Mobility"} & ${ex2?.category?.shortEn ?: "Yoga"}"
            }
            val focusTa = when {
                isToday && cycle.isMenstrualWindow -> "மாதவிடாய் வசதி · 2 மென்மையான பயிற்சிகள்"
                isToday && lifestyle.isHighStress -> "மன அமைதி · உங்கள் பதிவுகளுக்கேற்ப"
                isRestDay -> "ஓய்வு & மன அமைதி மீட்பு நாள்"
                else -> "${ex1?.category?.titleTa ?: "யோகா"} & ${ex2?.category?.titleTa ?: "நீட்சி"}"
            }

            val restNoteEn = if (isRestDay) {
                when {
                    cycle.isMenstrualWindow && isToday -> "Gentle active recovery tailored for your period window—no strenuous strain."
                    lifestyle.isHighStress || lifestyle.isShortSleep -> "Calming recovery day prioritizing restorative yoga and slow exhale breathing based on your stress/sleep records."
                    else -> "Scheduled PCOS recovery day—unwind gently with calming posture and slow breathing (~10 min each)."
                }
            } else ""

            val restNoteTa = if (isRestDay) {
                "உடல் சோர்வைத் தவிர்த்து மன அமைதிக்கும் தூக்கத்திற்கும் உதவும் மென்மையான ஓய்வு நாள்."
            } else ""

            DailyExercisePlanDay(
                dayNumber = dayNum,
                dayLabelEn = labelEn,
                dayLabelTa = labelTa,
                focusTitleEn = focusEn,
                focusTitleTa = focusTa,
                isRestDay = isRestDay,
                restNoteEn = restNoteEn,
                restNoteTa = restNoteTa,
                exerciseIds = pair
            )
        }
    }

    private fun chooseBestBreathingPractice(
        cycle: CycleObservations,
        symptom: SymptomObservations,
        lifestyle: LifestyleObservations
    ): Triple<String, String, String> {
        return when {
            lifestyle.isShortSleep || (lifestyle.isHighStress && cycle.isIrregularOrLong) -> Triple(
                "breath_478",
                "Recommended first because your recent records show elevated stress or shorter sleep—slow 7-count exhales help ease tension before rest.",
                "உங்கள் பதிவுகளில் மன அழுத்தம் அல்லது குறைந்த தூக்கம் உள்ளதால் 4-5-7 அமைதி சுவாசம் முதலில் பரிந்துரைக்கப்படுகிறது."
            )
            lifestyle.isSedentaryOrLowActivity && (lifestyle.avgStressLevel ?: 0.0) >= 3.0 -> Triple(
                "breath_box",
                "Recommended first for your desk/rest-heavy routine—4-4-4 Box Breathing restores steady daytime focus in under 10 minutes.",
                "உட்கார்ந்த வேலை/ஓய்வு அதிகம் உள்ளதால் 4-4-4 சமநிலை மூச்சுப்பயிற்சி பரிந்துரைக்கப்படுகிறது."
            )
            else -> Triple(
                "breath_belly",
                if (cycle.isMenstrualWindow || symptom.hasCrampsOrPelvicPain || symptom.hasBloating) {
                    "Recommended first for cramps, bloating, or period comfort—gentle 4-6 belly breathing avoids breath-holds and relaxes pelvic muscles."
                } else {
                    "Recommended as a gentle daily foundation—effortless 4-6 belly breathing without strain supports calm wellness."
                },
                "வயிற்று இறுக்கம் மற்றும் மன அழுத்தத்தை மென்மையாகக் குறைக்க 4-6 வயிற்று மூச்சுப்பயிற்சி முதலில் பரிந்துரைக்கப்படுகிறது."
            )
        }
    }

    private fun buildLimitedDataNotice(
        cycle: CycleObservations,
        symptom: SymptomObservations,
        lifestyle: LifestyleObservations,
        completeness: DataCompleteness
    ): Pair<String?, String?> {
        if (completeness == DataCompleteness.COMPLETE) return null to null

        if (completeness == DataCompleteness.LIMITED) {
            return "Limited information: No Cycle, Symptom, or Lifestyle records are available yet. Showing safe beginner suggestions (~10 min each) without assuming personal health data." to
                "குறைவான தகவல்கள்: சுழற்சி, அறிகுறி மற்றும் வாழ்க்கை முறைப் பதிவுகள் இன்னும் இல்லை. பொதுவான தொடக்கப் பயிற்சிகள் (~10 நிமிடம்) காட்டப்படுகின்றன."
        }

        val missing = mutableListOf<String>()
        val used = mutableListOf<String>()
        if (cycle.validCycles.isNotEmpty()) used.add("Cycle") else missing.add("Cycle")
        if (symptom.validSymptoms.isNotEmpty()) used.add("Symptom") else missing.add("Symptom")
        if (lifestyle.validRecords.isNotEmpty()) used.add("Lifestyle") else missing.add("Lifestyle")

        val en = "Based on partial information: Personalized using your ${used.joinToString(" & ")} records. ${missing.joinToString(" & ")} history is currently missing—log more entries to sharpen suggestions."
        val ta = "கிடைத்த ${used.joinToString(" & ")} பதிவுகளின் அடிப்படையில் பரிந்துரைக்கப்படுகிறது (${missing.joinToString(" & ")} பதிவுகள் இல்லை)."
        return en to ta
    }

    private fun buildOverallRationale(
        cycle: CycleObservations,
        symptom: SymptomObservations,
        lifestyle: LifestyleObservations,
        todayDay: DailyExercisePlanDay
    ): Pair<String, String> {
        val driversEn = mutableListOf<String>()
        if (cycle.isMenstrualWindow) driversEn.add("active period window (Day ${cycle.currentCycleDay})")
        else if (cycle.isIrregularOrLong) driversEn.add("cycle variability (${cycle.variationDays}d spread / Day ${cycle.currentCycleDay})")
        if (symptom.topSymptoms.isNotEmpty()) driversEn.add("logged ${symptom.topSymptoms.take(2).joinToString(" & ").lowercase(Locale.ENGLISH)}")
        if (lifestyle.isHighStress) driversEn.add("elevated stress")
        if (lifestyle.isShortSleep) driversEn.add("short sleep")
        if (lifestyle.isSedentaryOrLowActivity) driversEn.add("sedentary/rest-heavy activity")
        else if (lifestyle.isAlreadyActive) driversEn.add("existing active routine")

        val ex1 = PcosExerciseCatalog.findById(todayDay.exerciseIds.getOrNull(0).orEmpty())?.titleEn ?: "Activity 1"
        val ex2 = PcosExerciseCatalog.findById(todayDay.exerciseIds.getOrNull(1).orEmpty())?.titleEn ?: "Activity 2"

        val en = if (driversEn.isEmpty()) {
            "Today pairs two ~10-minute beginner activities ($ex1 + $ex2) for comfortable, supportive wellness."
        } else {
            "Adapted to your ${driversEn.joinToString(", ")}: today recommends 2 beginner-friendly ~10-min activities ($ex1 + $ex2)."
        }

        val ta = "உங்கள் பதிவுகளின் அடிப்படையில் இன்று ~10 நிமிட 2 எளிய பயிற்சிகள் பரிந்துரைக்கப்பட்டுள்ளன."
        return en to ta
    }

    private fun buildCautionNote(cycle: CycleObservations, symptom: SymptomObservations): Pair<String?, String?> {
        return when {
            cycle.isProlonged90 -> "Note: Your cycle has exceeded 90 days (${cycle.currentCycleDay - 1} days) since ${cycle.lastStartFormatted}. Gentle wellness movement supports comfort, and a timely medical check is recommended." to
                "குறிப்பு: 90 நாட்களுக்கு மேலான இடைவெளி உள்ளதால் மருத்துவரின் ஆலோசனை பெறுவது நல்லது."
            cycle.isProlonged60 -> "Note: It has been ${cycle.currentCycleDay - 1} days since your last recorded period (${cycle.lastStartFormatted}). Keep movement gentle and consider checking in with a healthcare provider." to
                "குறிப்பு: 60 நாட்களுக்கு மேல் சுழற்சி நீடிப்பதால் மென்மையான பயிற்சியுடன் மருத்துவ ஆலோசனையும் உதவியாக இருக்கும்."
            symptom.isSevereTrend -> "Note: You logged higher-intensity symptoms (peak ${symptom.peakSeverity.roundToInt()}/10). Keep activity light and stop anytime if uncomfortable; discuss persistent severe symptoms with a clinician." to
                "குறிப்பு: அதிக அளவு அறிகுறிகள் உள்ளதால் உடலை வருத்தாமல் மிக மென்மையாகச் செய்யவும்."
            else -> null to null
        }
    }

    private fun extractLeadingMinutes(raw: String?): Int? {
        if (raw.isNullOrBlank()) return null
        val match = Regex("""(\d+)""").find(raw) ?: return null
        return match.groupValues[1].toIntOrNull()?.coerceIn(0, 240)
    }

    private fun parseSeverity(raw: String?): Float {
        if (raw.isNullOrBlank()) return 3f
        Regex("""(\d+)""").find(raw)?.groupValues?.get(1)?.toFloatOrNull()?.let { return it.coerceIn(1f, 10f) }
        val lower = raw.lowercase(Locale.ENGLISH)
        return when {
            "severe" in lower -> 8f
            "moderate" in lower -> 5f
            "mild" in lower -> 2f
            else -> 3f
        }
    }

    private fun String.containsAny(vararg keywords: String): Boolean =
        keywords.any { this.contains(it, ignoreCase = true) }

    private fun normalizeMidnight(date: Date): Date {
        val cal = Calendar.getInstance().apply {
            time = date
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.time
    }
}
