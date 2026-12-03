package com.simats.enhancedcyclecareai.domain.guidance

import com.simats.enhancedcyclecareai.data.model.CycleRecord
import com.simats.enhancedcyclecareai.data.model.PatternAnalysisData
import com.simats.enhancedcyclecareai.data.model.PersonalizedGuidanceData
import com.simats.enhancedcyclecareai.data.model.RecommendationItem
import com.simats.enhancedcyclecareai.data.model.SymptomRecord
import com.simats.enhancedcyclecareai.data.session.SessionManager
import com.simats.enhancedcyclecareai.domain.nutrition.MenstrualHealthScenario
import com.simats.enhancedcyclecareai.domain.nutrition.UserScenarioClassifier
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Transparent, explainable action-oriented recommendation engine.
 *
 * Safety & Medical Guardrails:
 * - Recommendations provide practical, informational lifestyle and wellness guidance.
 * - Does NOT diagnose or treat PCOS, endometriosis, or any clinical condition.
 * - Explains the transparent reason behind every single suggestion.
 * - Encourages consulting qualified medical professionals for severe, persistent, or concerning symptoms.
 */
object RecommendationEngine {

    private val apiDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH)

    fun generate(
        userId: Int,
        userName: String?,
        cycles: List<CycleRecord>,
        symptoms: List<SymptomRecord>,
        preferredCuisine: String = "Indian",
        dietaryPreference: String = "Vegetarian"
    ): PersonalizedGuidanceData {
        return generate(
            userId = userId,
            userName = userName,
            cycles = cycles,
            symptoms = symptoms,
            preferredCuisine = preferredCuisine,
            dietaryPreference = dietaryPreference,
            pcosDiagnosis = null,
            lifestyleRecords = emptyList(),
            foodAllergies = emptyList(),
            foodRestrictions = emptyList(),
            existingPatternResult = null
        )
    }

    fun generate(
        userId: Int,
        userName: String?,
        cycles: List<CycleRecord>,
        symptoms: List<SymptomRecord>,
        preferredCuisine: String = "Indian",
        dietaryPreference: String = "Vegetarian",
        pcosDiagnosis: String? = null,
        lifestyleRecords: List<SessionManager.LifestyleRecord> = emptyList(),
        foodAllergies: List<String> = emptyList(),
        foodRestrictions: List<String> = emptyList(),
        existingPatternResult: PatternAnalysisData? = null
    ): PersonalizedGuidanceData {
        val validCycles = cycles.filter { isValidDate(it.periodStartDate) }
            .sortedBy { it.periodStartDate }

        val validSymptoms = symptoms.filter { isValidDate(it.symptomDate) }
            .sortedBy { it.symptomDate }

        val cycleCount = validCycles.size
        val symptomCount = validSymptoms.size
        val hasSufficientData = (cycleCount >= 2 || symptomCount >= 3)
        val insufficientReason = if (!hasSufficientData) {
            "Personalized patterns require more logged records. General educational wellness suggestions are shown below."
        } else null

        val firstName = if (!userName.isNullOrBlank()) {
            userName.trim().split(" ").first()
        } else {
            "there"
        }

        // 1. Calculate Cycle Lengths
        val cycleLengths = mutableListOf<Int>()
        for (i in 0 until validCycles.size - 1) {
            val d1 = parseDate(validCycles[i].periodStartDate)
            val d2 = parseDate(validCycles[i + 1].periodStartDate)
            if (d1 != null && d2 != null && d2.after(d1)) {
                val diffDays = ((d2.time - d1.time) / (1000 * 60 * 60 * 24)).toInt()
                if (diffDays in 15..100) {
                    cycleLengths.add(diffDays)
                }
            }
        }

        // 2. Calculate Symptom Recurrences & Peak Severity
        data class SymptomInfo(var count: Int = 0, var maxSev: Float = 0f)
        val symptomMap = mutableMapOf<String, SymptomInfo>()
        var maxOverallSeverity = 0f

        for (s in validSymptoms) {
            val name = s.symptomName.trim()
            val sev = parseSeverity(s.severity)
            if (sev > maxOverallSeverity) maxOverallSeverity = sev

            val info = symptomMap.getOrPut(name) { SymptomInfo() }
            info.count++
            if (sev > info.maxSev) info.maxSev = sev
        }

        val recurringSymptoms = symptomMap.filter { it.value.count >= 2 }.keys.toList()

        // 3. Multi-modal Scenario Classification (using all 6 factors)
        val scenarioResult = UserScenarioClassifier.classify(
            pcosDiagnosis = pcosDiagnosis,
            cycles = validCycles,
            symptoms = validSymptoms,
            typicalCycleLengthDays = null,
            lifestyleRecords = lifestyleRecords,
            existingPatternResult = existingPatternResult
        )

        val recommendations = mutableListOf<RecommendationItem>()

        // ── Recommendation 1: Cycle Tracking ──
        if (cycleLengths.size >= 2) {
            val minLen = cycleLengths.minOrNull() ?: 28
            val maxLen = cycleLengths.maxOrNull() ?: 28
            val variation = maxLen - minLen
            val priority = if (variation >= 9) "High" else "Medium"

            recommendations.add(
                RecommendationItem(
                    title = "Keep your cycle story going",
                    description = "Record your next period start and end. Continuing to log helps track consistency over time.",
                    reason = "Your recorded cycle lengths range from $minLen to $maxLen days across ${cycleLengths.size} completed cycles.",
                    relatedPattern = "Cycle length variation",
                    category = "Cycle",
                    priorityLevel = priority,
                    actionText = "Open cycle tracker →",
                    actionTarget = "cycle",
                    iconName = "calendar"
                )
            )
        } else {
            recommendations.add(
                RecommendationItem(
                    title = "Log upcoming cycle dates",
                    description = "Record the start and end of your next period to establish your baseline cycle rhythm.",
                    reason = "At least 2 to 3 completed cycles are needed to evaluate typical cycle lengths and variation.",
                    relatedPattern = null,
                    category = "Cycle",
                    priorityLevel = "Medium",
                    actionText = "Open cycle tracker →",
                    actionTarget = "cycle",
                    iconName = "calendar"
                )
            )
        }

        // ── Recommendation 2: Symptom Tracking ──
        if (recurringSymptoms.isNotEmpty()) {
            val topSymptom = recurringSymptoms.first()
            val topInfo = symptomMap[topSymptom]!!
            val peak = topInfo.maxSev.roundToInt()
            val count = topInfo.count

            recommendations.add(
                RecommendationItem(
                    title = "Give recurring $topSymptom context",
                    description = "Log pain timing, duration, and how it affects daily activities to identify triggers.",
                    reason = "$topSymptom was recorded $count times with a peak intensity of $peak/10.",
                    relatedPattern = "Recurring $topSymptom",
                    category = "Symptoms",
                    priorityLevel = if (peak >= 7) "High" else "Medium",
                    actionText = "Record a symptom →",
                    actionTarget = "symptom",
                    iconName = "symptoms"
                )
            )
        } else if (symptomCount > 0) {
            recommendations.add(
                RecommendationItem(
                    title = "Track symptoms consistently",
                    description = "Check in daily when you notice physical or mood changes, even if symptoms seem mild.",
                    reason = "$symptomCount single symptom entry recorded so far.",
                    relatedPattern = null,
                    category = "Symptoms",
                    priorityLevel = "Medium",
                    actionText = "Record a symptom →",
                    actionTarget = "symptom",
                    iconName = "symptoms"
                )
            )
        } else {
            recommendations.add(
                RecommendationItem(
                    title = "Begin daily symptom tracking",
                    description = "Log how you feel throughout your cycle to identify whether symptoms align with specific cycle phases.",
                    reason = "No symptoms recorded yet. Logging helps build a personal health picture.",
                    relatedPattern = null,
                    category = "Symptoms",
                    priorityLevel = "General",
                    actionText = "Record a symptom →",
                    actionTarget = "symptom",
                    iconName = "symptoms"
                )
            )
        }

        // ── Recommendation 3: Lifestyle Routine (Enriched by Lifestyle Records) ──
        val recentLifestyle = lifestyleRecords.firstOrNull()
        val (lifestyleTitle, lifestyleDesc, lifestyleReason) = when {
            recentLifestyle != null && recentLifestyle.sleepHours in 1..6 -> Triple(
                "Prioritize restorative sleep",
                "Your latest recorded sleep is ${recentLifestyle.sleepHours} hours. Aim for 7–9 hours of consistent sleep to support hypothalamic pituitary ovarian rhythm.",
                "Sufficient sleep helps regulate LH and FSH hormonal pulses for healthy ovulation."
            )
            recentLifestyle != null && recentLifestyle.stressLevel >= 4 -> Triple(
                "Soothe elevated stress levels",
                "Recorded stress is ${recentLifestyle.stressLevel}/5. Gentle movement like 20-min walking and conscious breathing help buffer cortisol surges.",
                "Chronic stress elevates cortisol which can disrupt menstrual cycle regularity."
            )
            recentLifestyle != null && recentLifestyle.hydration in 1..5 -> Triple(
                "Hydrate for cycle vitality",
                "Recorded hydration is ${recentLifestyle.hydration} glasses. Aim for 8+ glasses to support circulation, lymphatic drainage, and reduce bloating.",
                "Adequate hydration eases menstrual fluid retention and promotes digestive comfort."
            )
            else -> Triple(
                "Make room for a restful routine",
                "Prioritize a consistent wind-down routine and gentle restorative movement like light stretching or walking.",
                "Restorative sleep and hydration help regulate energy levels during fluctuating cycle phases."
            )
        }

        recommendations.add(
            RecommendationItem(
                title = lifestyleTitle,
                description = lifestyleDesc,
                reason = lifestyleReason,
                relatedPattern = "Lifestyle and energy balance",
                category = "Lifestyle",
                priorityLevel = if (recentLifestyle != null && (recentLifestyle.sleepHours in 1..6 || recentLifestyle.stressLevel >= 4)) "High" else "General",
                actionText = "Check in on lifestyle →",
                actionTarget = "lifestyle",
                iconName = "clock"
            )
        )

        // ── Recommendation 4: AI Nutrition Recommendation (Scenario & Dietary Adapted) ──
        val isIndian = preferredCuisine.contains("Indian", ignoreCase = true)
        val isVeg = dietaryPreference.contains("Vegetarian", ignoreCase = true)
        val allergenNote = if (foodAllergies.isNotEmpty()) " (${foodAllergies.first()} excluded)" else ""

        val (nutTitle, nutDesc, nutReason, nutPattern) = when (scenarioResult.scenario) {
            MenstrualHealthScenario.SCENARIO_C_DIAGNOSED_PCOS -> {
                val title = if (isIndian) "PCOS-Supportive Indian Nutrition Care" else "PCOS-Supportive Balanced Nutrition"
                val desc = if (isIndian) {
                    if (isVeg) "Focus on low-GI, insulin-sensitizing Indian meals: besan chilla, moong dal khichdi, paneer bhurji, and chickpea sundal with fresh dahi$allergenNote."
                    else "Combine low-GI whole pulses, chicken curry or steamed fish with whole-wheat chapatis and green vegetables to sustain steady insulin$allergenNote."
                } else {
                    "Prioritize high-fiber, low-glycemic meals rich in inositol, healthy fats, and lean protein to support steady insulin sensitivity$allergenNote."
                }
                val reason = "Voluntarily reported PCOS diagnosis: meals emphasize low-glycemic whole foods and inositol-rich legumes to nourish steady glucose without claiming a cure."
                Quadruple(title, desc, reason, "PCOS-Supportive Nutrition")
            }

            MenstrualHealthScenario.SCENARIO_B_IRREGULAR_OR_SYMPTOMS -> {
                val title = if (isIndian) "Cycle & Glucose Harmonizing Indian Nutrition" else "Cycle & Glucose Harmonizing Nutrition"
                val desc = if (isIndian) {
                    if (isVeg) "Emphasize low-GI Indian staples: besan chilla, tempered lentils, and chickpea sundal to prevent sharp insulin spikes and support steady hormone balance$allergenNote."
                    else "Pair lean protein (egg bhurji, chicken curry) with fiber-rich vegetable poriyal and whole-wheat chapatis for steady blood glucose release$allergenNote."
                } else {
                    "Incorporate low glycemic index whole grains, legumes, and anti-inflammatory vegetables to support steady daily energy and hormone balance$allergenNote."
                }
                val reason = if (scenarioResult.identifiedPcosSymptoms.isNotEmpty()) {
                    "Recorded recurring symptoms (${scenarioResult.identifiedPcosSymptoms.joinToString()}) or cycle variation: low-GI whole meals prevent rapid glucose fluctuations."
                } else {
                    "Recorded cycle variation: low-GI whole foods support metabolic steadiness without clinical assumptions."
                }
                Quadruple(title, desc, reason, "Cycle & Glucose Support")
            }

            MenstrualHealthScenario.SCENARIO_A_GENERAL -> {
                val title = if (isIndian) "Home-Style Indian Cycle Vitality" else "Balanced Cycle Vitality Plate"
                val desc = if (isIndian) {
                    if (isVeg) "Build meals around comforting dal, steamed idlis, vegetable poriyal, and soothing khichdi to sustain steady daily energy$allergenNote."
                    else "Combine home-style chicken or fish curries with steamed rice, whole-wheat chapatis, and fresh vegetable sides$allergenNote."
                } else {
                    "Focus on whole grains, adequate lean protein, and leafy vegetables to maintain steady energy throughout your cycle$allergenNote."
                }
                val reason = "Supports regular monthly rhythms with traditional pulse-and-grain synergy, natural iron replenishment, and gentle digestion."
                Quadruple(title, desc, reason, "Balanced Nutrition Support")
            }

            MenstrualHealthScenario.SCENARIO_D_AWARENESS -> {
                val title = if (isIndian) "Everyday Balanced Indian Nutrition" else "Everyday Balanced Nutrition"
                val desc = if (isIndian) {
                    if (isVeg) "Simple, nutrient-dense home meals: vegetable poha, dal tadka, and mixed greens to build consistent everyday nourishment$allergenNote."
                    else "Balanced home-cooked meals pairing quality protein, whole grains, and seasonal vegetables to foster proactive health$allergenNote."
                } else {
                    "Simple, balanced meals with consistent timing to support proactive body literacy and daily wellness$allergenNote."
                }
                val reason = "General proactive nutrition guidance based on available records, without clinical assumptions."
                Quadruple(title, desc, reason, "Proactive Nutrition Balance")
            }
        }

        recommendations.add(
            RecommendationItem(
                title = nutTitle,
                description = nutDesc,
                reason = nutReason,
                relatedPattern = nutPattern,
                category = "Nutrition",
                priorityLevel = if (scenarioResult.scenario == MenstrualHealthScenario.SCENARIO_C_DIAGNOSED_PCOS || scenarioResult.scenario == MenstrualHealthScenario.SCENARIO_B_IRREGULAR_OR_SYMPTOMS) "High" else "General",
                actionText = "Explore nutrition preferences →",
                actionTarget = "nutrition",
                iconName = "leaf"
            )
        )

        // ── Recommendation 5: Healthcare Consultation / AI Support ──
        val hasSevere = maxOverallSeverity >= 7f
        val hasHighVariation = cycleLengths.size >= 2 && (cycleLengths.maxOrNull()!! - cycleLengths.minOrNull()!!) >= 9

        if (hasSevere || hasHighVariation) {
            recommendations.add(
                RecommendationItem(
                    title = "Prepare questions for your doctor",
                    description = "Consider discussing persistent pain or cycle variations with a qualified healthcare provider.",
                    reason = "High symptom intensity (peak ${maxOverallSeverity.roundToInt()}/10) or marked cycle variation is best evaluated in a clinical setting.",
                    relatedPattern = "High intensity or irregular variation",
                    category = "Health Care",
                    priorityLevel = "High",
                    actionText = "Chat with AI Assistant →",
                    actionTarget = "ai_assistant",
                    iconName = "sparkles"
                )
            )
        } else {
            recommendations.add(
                RecommendationItem(
                    title = "Have questions about this guidance?",
                    description = "Chat with the AI Assistant to understand your patterns, explore meal alternatives, or learn more.",
                    reason = "Personalized explanations help you make informed decisions about your daily wellness.",
                    relatedPattern = null,
                    category = "Support",
                    priorityLevel = "General",
                    actionText = "Chat with AI Assistant →",
                    actionTarget = "ai_assistant",
                    iconName = "sparkles"
                )
            )
        }

        val companionQuote = if (hasSufficientData) {
            "\"Your entries show patterns we can learn from. Let's focus on consistent tracking and supportive everyday habits, without jumping to conclusions.\""
        } else {
            "\"Every entry helps build clarity. Start by tracking how you feel each day, and we'll uncover patterns together over time.\""
        }

        val greeting = "Start small, $firstName. Here are a few options that fit what you've recorded."

        return PersonalizedGuidanceData(
            userId = userId,
            userName = firstName,
            greeting = greeting,
            companionTitle = "Your awareness companion",
            companionQuote = companionQuote,
            hasSufficientData = hasSufficientData,
            insufficientDataReason = insufficientReason,
            recommendations = recommendations
        )
    }

    private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

    private fun parseSeverity(str: String?): Float {
        if (str.isNullOrBlank()) return 3f
        val regexMatch = Regex("""(\d+)""").find(str)
        if (regexMatch != null) {
            val num = regexMatch.groupValues[1].toFloatOrNull()
            if (num != null) return num
        }
        val lower = str.lowercase(Locale.ENGLISH)
        return when {
            "severe" in lower -> 8f
            "moderate" in lower -> 5f
            "mild" in lower -> 2f
            else -> 3f
        }
    }

    private fun parseDate(dateStr: String?): Date? {
        if (dateStr.isNullOrBlank()) return null
        return try {
            apiDateFormat.parse(dateStr.trim())
        } catch (_: Exception) {
            null
        }
    }

    private fun isValidDate(dateStr: String?): Boolean {
        return parseDate(dateStr) != null
    }
}
