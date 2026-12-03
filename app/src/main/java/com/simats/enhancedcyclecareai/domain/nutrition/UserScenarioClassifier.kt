package com.simats.enhancedcyclecareai.domain.nutrition

import com.simats.enhancedcyclecareai.data.model.CycleRecord
import com.simats.enhancedcyclecareai.data.model.PatternAnalysisData
import com.simats.enhancedcyclecareai.data.model.SymptomRecord
import com.simats.enhancedcyclecareai.data.session.SessionManager
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Transparent, explainable classifier for the 4 Menstrual Health User Scenarios:
 *
 * 1. SCENARIO_A_GENERAL:
 *    General menstrual health user with regular cycles (variation <= 5-8 days),
 *    no recurring PCOS-associated symptoms, and no clinical PCOS diagnosis.
 *
 * 2. SCENARIO_B_IRREGULAR_OR_SYMPTOMS:
 *    User experiencing irregular menstrual cycles or recurring PCOS-associated symptoms
 *    (acne, hirsutism/excess hair, weight changes, hair thinning, irregular bleeding, pelvic pain)
 *    without a confirmed PCOS diagnosis.
 *    Important: Does NOT diagnose PCOS or claim "You have PCOS". Provides supportive, low-GI nutrition
 *    and encourages medical consultation.
 *
 * 3. SCENARIO_C_DIAGNOSED_PCOS:
 *    User who voluntarily reported a PCOS diagnosis confirmed by a healthcare professional.
 *    Provides tailored PCOS-supportive nutrition while emphasizing medical follow-up
 *    and clarifying that nutrition does not cure PCOS.
 *
 * 4. SCENARIO_D_AWARENESS:
 *    Proactive menstrual health awareness user who does not have a PCOS diagnosis or
 *    recurring symptoms, seeking proactive tracking, everyday balance, and wellness habits.
 */
enum class MenstrualHealthScenario {
    SCENARIO_A_GENERAL,
    SCENARIO_B_IRREGULAR_OR_SYMPTOMS,
    SCENARIO_C_DIAGNOSED_PCOS,
    SCENARIO_D_AWARENESS
}

data class ScenarioClassificationResult(
    val scenario: MenstrualHealthScenario,
    val summaryTitle: String,
    val rationale: String,
    val hasConfirmedDiagnosis: Boolean,
    val hasIrregularCycles: Boolean,
    val hasPcosSymptoms: Boolean,
    val identifiedPcosSymptoms: List<String>,
    val disclaimerText: String,
    val identifiedGeneralSymptoms: List<String> = emptyList(),
    val lifestyleInsight: String? = null,
    val hasSleepDeficit: Boolean = false,
    val hasHighStress: Boolean = false,
    val hasLowHydration: Boolean = false,
    val patternAnalysisSummary: String? = null,
    val userExperienceType: SessionManager.UserExperienceType = if (hasConfirmedDiagnosis) SessionManager.UserExperienceType.PCOS_SUPPORTIVE_CARE else SessionManager.UserExperienceType.GENERAL_MENSTRUAL_HEALTH
)

object UserScenarioClassifier {

    private val apiDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH)

    fun getUserExperienceType(pcosDiagnosis: String?): SessionManager.UserExperienceType {
        return if (isConfirmedPcosDiagnosis(pcosDiagnosis)) {
            SessionManager.UserExperienceType.PCOS_SUPPORTIVE_CARE
        } else {
            SessionManager.UserExperienceType.GENERAL_MENSTRUAL_HEALTH
        }
    }

    private val PCOS_ASSOCIATED_KEYWORDS = listOf(
        "acne",
        "hirsutism",
        "excess hair",
        "facial hair",
        "weight",
        "hair loss",
        "hair thin",
        "irregular bleeding",
        "spotting",
        "pelvic pain"
    )

    private val GENERAL_SYMPTOM_KEYWORDS = listOf(
        "cramps",
        "bloating",
        "fatigue",
        "headache",
        "mood"
    )

    fun isConfirmedPcosDiagnosis(rawDiagnosis: String?): Boolean {
        if (rawDiagnosis.isNullOrBlank()) return false
        val clean = rawDiagnosis.trim().lowercase(Locale.ENGLISH)
        return clean.startsWith("yes") || clean.contains("diagnosed by a healthcare")
    }

    fun isExplicitNonDiagnosis(rawDiagnosis: String?): Boolean {
        if (rawDiagnosis.isNullOrBlank()) return false
        val clean = rawDiagnosis.trim().lowercase(Locale.ENGLISH)
        return clean.startsWith("no")
    }

    /**
     * Backward-compatible 4-arg classify call.
     */
    fun classify(
        pcosDiagnosis: String?,
        cycles: List<CycleRecord> = emptyList(),
        symptoms: List<SymptomRecord> = emptyList(),
        typicalCycleLengthDays: Int? = null
    ): ScenarioClassificationResult {
        return classify(
            pcosDiagnosis = pcosDiagnosis,
            cycles = cycles,
            symptoms = symptoms,
            typicalCycleLengthDays = typicalCycleLengthDays,
            lifestyleRecords = emptyList(),
            existingPatternResult = null
        )
    }

    /**
     * Comprehensive multi-modal classifier integrating:
     * 1. Menstrual cycle history and irregularity
     * 2. Recurring symptoms (both PCOS-associated and general cycle symptoms)
     * 3. Voluntarily reported PCOS diagnosis status
     * 4. Lifestyle records (sleep, stress, hydration)
     * 5. AI Pattern Analysis detection results
     */
    fun classify(
        pcosDiagnosis: String?,
        cycles: List<CycleRecord> = emptyList(),
        symptoms: List<SymptomRecord> = emptyList(),
        typicalCycleLengthDays: Int? = null,
        lifestyleRecords: List<SessionManager.LifestyleRecord> = emptyList(),
        existingPatternResult: PatternAnalysisData? = null
    ): ScenarioClassificationResult {
        // ── Lifestyle Analysis ──
        var hasSleepDeficit = false
        var hasHighStress = false
        var hasLowHydration = false
        var lifestyleInsightText: String? = null

        val recentLifestyle = lifestyleRecords.firstOrNull()
        if (recentLifestyle != null) {
            if (recentLifestyle.sleepHours in 1..6) hasSleepDeficit = true
            if (recentLifestyle.stressLevel >= 4) hasHighStress = true
            if (recentLifestyle.hydration in 1..5) hasLowHydration = true

            val insights = mutableListOf<String>()
            if (hasSleepDeficit) insights.add("shorter sleep (${recentLifestyle.sleepHours}h)")
            if (hasHighStress) insights.add("elevated stress (${recentLifestyle.stressLevel}/5)")
            if (hasLowHydration) insights.add("low hydration (${recentLifestyle.hydration} glasses)")
            if (insights.isNotEmpty()) {
                lifestyleInsightText = "Incorporates recorded lifestyle factors: ${insights.joinToString(", ")}."
            }
        }

        // ── Pattern Analysis Integration ──
        var patternSummary: String? = null
        var patternIndicatesIrregularity = false
        if (existingPatternResult != null) {
            val cycleCard = existingPatternResult.cards.firstOrNull { it.title.contains("Cycle", ignoreCase = true) }
            if (cycleCard != null) {
                if (cycleCard.badgeText.contains("Irregular", ignoreCase = true) || cycleCard.badgeCategory == "Warning") {
                    patternIndicatesIrregularity = true
                    patternSummary = "AI Pattern Analysis detected: ${cycleCard.badgeText} (${cycleCard.description})"
                }
            }
        }

        // 1. Check for Confirmed Clinical PCOS Diagnosis (Scenario C)
        val hasConfirmedDiagnosis = isConfirmedPcosDiagnosis(pcosDiagnosis)
        if (hasConfirmedDiagnosis) {
            val fullRationale = buildString {
                append("Personalized to support your voluntary healthcare-confirmed PCOS diagnosis with insulin-sensitizing, hormone-supportive, and anti-inflammatory whole meals.")
                if (lifestyleInsightText != null) {
                    append(" ").append(lifestyleInsightText)
                }
            }

            return ScenarioClassificationResult(
                scenario = MenstrualHealthScenario.SCENARIO_C_DIAGNOSED_PCOS,
                summaryTitle = "PCOS Supportive Care",
                rationale = fullRationale,
                hasConfirmedDiagnosis = true,
                hasIrregularCycles = false,
                hasPcosSymptoms = false,
                identifiedPcosSymptoms = emptyList(),
                disclaimerText = "Personalized nutrition, movement, and wellness support everyday energy and insulin sensitivity. Nutrition does not treat or cure PCOS; continue to consult your healthcare provider.",
                lifestyleInsight = lifestyleInsightText,
                hasSleepDeficit = hasSleepDeficit,
                hasHighStress = hasHighStress,
                hasLowHydration = hasLowHydration,
                patternAnalysisSummary = patternSummary
            )
        }

        // 2. Evaluate Cycle Consistency
        val validCycles = cycles.filter { isValidDate(it.periodStartDate) }
            .sortedBy { it.periodStartDate }

        val cycleLengths = mutableListOf<Int>()
        for (i in 0 until validCycles.size - 1) {
            val d1 = parseDate(validCycles[i].periodStartDate)
            val d2 = parseDate(validCycles[i + 1].periodStartDate)
            if (d1 != null && d2 != null && d2.after(d1)) {
                val diffDays = ((d2.time - d1.time) / (1000 * 60 * 60 * 24)).toInt()
                if (diffDays in 15..120) {
                    cycleLengths.add(diffDays)
                }
            }
        }

        var isCycleIrregular = patternIndicatesIrregularity
        var cycleRationale = ""

        if (cycleLengths.isNotEmpty()) {
            val minLen = cycleLengths.minOrNull() ?: 28
            val maxLen = cycleLengths.maxOrNull() ?: 28
            val avgLen = (cycleLengths.sum().toDouble() / cycleLengths.size).roundToInt()
            val variation = maxLen - minLen

            if (variation >= 9 || avgLen > 35 || avgLen < 21 || minLen < 21 || maxLen > 35) {
                isCycleIrregular = true
                cycleRationale = if (cycleLengths.size >= 2) {
                    "Recorded cycles show an irregular pattern ($minLen to $maxLen days, average $avgLen days)."
                } else {
                    "Completed cycle length of $avgLen days is outside the standard 24–35 day range."
                }
            }
        } else if (typicalCycleLengthDays != null && (typicalCycleLengthDays > 35 || typicalCycleLengthDays < 21)) {
            isCycleIrregular = true
            cycleRationale = "Recorded typical cycle length ($typicalCycleLengthDays days) is outside the standard 24–35 day range."
        }

        // 3. Evaluate Symptoms for PCOS Associations & General Cycle Patterns
        val validSymptoms = symptoms.filter { it.symptomName.isNotBlank() }
        val symptomCounts = mutableMapOf<String, Int>()
        val symptomMaxSev = mutableMapOf<String, Float>()

        for (s in validSymptoms) {
            val name = s.symptomName.trim()
            val sev = parseSeverity(s.severity)
            symptomCounts[name] = (symptomCounts[name] ?: 0) + 1
            if (sev > (symptomMaxSev[name] ?: 0f)) {
                symptomMaxSev[name] = sev
            }
        }

        val identifiedPcosSymptoms = mutableListOf<String>()
        val identifiedGeneralSymptoms = mutableListOf<String>()

        for ((name, count) in symptomCounts) {
            val lower = name.lowercase(Locale.ENGLISH)
            val isPcosAssociated = PCOS_ASSOCIATED_KEYWORDS.any { lower.contains(it) }
            val isGeneralCycleSymptom = GENERAL_SYMPTOM_KEYWORDS.any { lower.contains(it) }
            val maxSev = symptomMaxSev[name] ?: 0f

            if (isPcosAssociated && (count >= 2 || maxSev >= 5f)) {
                identifiedPcosSymptoms.add(name)
            } else if (isGeneralCycleSymptom && (count >= 2 || maxSev >= 4f)) {
                identifiedGeneralSymptoms.add(name)
            }
        }

        val hasPcosSymptoms = identifiedPcosSymptoms.isNotEmpty()

        // 4. Scenario B: Irregular Cycles or PCOS-Associated Symptoms (without diagnosis)
        if (isCycleIrregular || hasPcosSymptoms) {
            val rationaleParts = mutableListOf<String>()
            if (isCycleIrregular) rationaleParts.add(cycleRationale)
            if (hasPcosSymptoms) {
                rationaleParts.add("Identified recurring symptoms (${identifiedPcosSymptoms.joinToString(", ")}).")
            }
            if (lifestyleInsightText != null) {
                rationaleParts.add(lifestyleInsightText)
            }

            return ScenarioClassificationResult(
                scenario = MenstrualHealthScenario.SCENARIO_B_IRREGULAR_OR_SYMPTOMS,
                summaryTitle = "General Menstrual Health · Cycle & Symptom Support",
                rationale = "Nutritional focus on blood glucose stability, low glycemic index foods, and anti-inflammatory whole meals based on your ${rationaleParts.joinToString(" ")}",
                hasConfirmedDiagnosis = false,
                hasIrregularCycles = isCycleIrregular,
                hasPcosSymptoms = hasPcosSymptoms,
                identifiedPcosSymptoms = identifiedPcosSymptoms,
                identifiedGeneralSymptoms = identifiedGeneralSymptoms,
                disclaimerText = "CycleCare AI does not diagnose PCOS, detect, or predict conditions. These supportive nutrition ideas support everyday energy and hormonal balance; speak with a doctor for clinical diagnosis or treatment.",
                lifestyleInsight = lifestyleInsightText,
                hasSleepDeficit = hasSleepDeficit,
                hasHighStress = hasHighStress,
                hasLowHydration = hasLowHydration,
                patternAnalysisSummary = patternSummary
            )
        }

        // 5. Scenario A: General Menstrual Health User (regular cycle, sufficient tracking, no PCOS symptoms)
        if (cycleLengths.size >= 2) {
            val minLen = cycleLengths.minOrNull() ?: 28
            val maxLen = cycleLengths.maxOrNull() ?: 28
            val avgLen = (cycleLengths.sum().toDouble() / cycleLengths.size).roundToInt()
            val variation = maxLen - minLen

            if (variation <= 8 && avgLen in 24..35) {
                val rationaleBuilder = buildString {
                    append("Personalized to support regular cycle rhythms ($avgLen days average) with nutrient-dense complex carbs, iron-replenishing pulses, and everyday digestive ease.")
                    if (identifiedGeneralSymptoms.isNotEmpty()) {
                        append(" Includes targeted foods for ${identifiedGeneralSymptoms.joinToString(", ")}.")
                    }
                    if (lifestyleInsightText != null) {
                        append(" ").append(lifestyleInsightText)
                    }
                }

                return ScenarioClassificationResult(
                    scenario = MenstrualHealthScenario.SCENARIO_A_GENERAL,
                    summaryTitle = "General Menstrual Health Nutrition",
                    rationale = rationaleBuilder,
                    hasConfirmedDiagnosis = false,
                    hasIrregularCycles = false,
                    hasPcosSymptoms = false,
                    identifiedPcosSymptoms = emptyList(),
                    identifiedGeneralSymptoms = identifiedGeneralSymptoms,
                    disclaimerText = "Nutrition ideas support everyday wellbeing throughout your regular menstrual cycle. Not intended as medical diagnosis or treatment.",
                    lifestyleInsight = lifestyleInsightText,
                    hasSleepDeficit = hasSleepDeficit,
                    hasHighStress = hasHighStress,
                    hasLowHydration = hasLowHydration,
                    patternAnalysisSummary = patternSummary
                )
            }
        }

        // 6. Scenario D: Proactive Menstrual Health Awareness User
        // (New user, incomplete tracking, 'I'm unsure', 'Prefer not to disclose', or proactive wellness focus)
        val awarenessRationale = buildString {
            append("Designed for proactive cycle tracking and everyday nutrition balance. Helps build steady dietary habits, steady energy, and body literacy.")
            if (lifestyleInsightText != null) {
                append(" ").append(lifestyleInsightText)
            }
        }

        return ScenarioClassificationResult(
            scenario = MenstrualHealthScenario.SCENARIO_D_AWARENESS,
            summaryTitle = "Proactive Menstrual Health Awareness",
            rationale = awarenessRationale,
            hasConfirmedDiagnosis = false,
            hasIrregularCycles = false,
            hasPcosSymptoms = false,
            identifiedPcosSymptoms = emptyList(),
            identifiedGeneralSymptoms = identifiedGeneralSymptoms,
            disclaimerText = "Informational lifestyle guidance to support your proactive cycle awareness and everyday balanced nutrition.",
            lifestyleInsight = lifestyleInsightText,
            hasSleepDeficit = hasSleepDeficit,
            hasHighStress = hasHighStress,
            hasLowHydration = hasLowHydration,
            patternAnalysisSummary = patternSummary
        )
    }

    private fun isValidDate(dateStr: String?): Boolean {
        if (dateStr.isNullOrBlank()) return false
        return try {
            apiDateFormat.isLenient = false
            apiDateFormat.parse(dateStr.trim()) != null
        } catch (_: Exception) {
            false
        }
    }

    private fun parseDate(dateStr: String?): Date? {
        if (dateStr.isNullOrBlank()) return null
        return try {
            apiDateFormat.isLenient = false
            apiDateFormat.parse(dateStr.trim())
        } catch (_: Exception) {
            null
        }
    }

    private fun parseSeverity(raw: Any?): Float {
        return when (raw) {
            is Number -> raw.toFloat()
            is String -> raw.toFloatOrNull() ?: 0f
            else -> 0f
        }
    }
}
