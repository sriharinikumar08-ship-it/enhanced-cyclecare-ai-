package com.simats.enhancedcyclecareai.domain.analysis

import com.simats.enhancedcyclecareai.data.model.AnalysisCard
import com.simats.enhancedcyclecareai.data.model.CycleRecord
import com.simats.enhancedcyclecareai.data.model.PatternAnalysisData
import com.simats.enhancedcyclecareai.data.model.SymptomRecord
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Transparent, explainable rule-based pattern analyzer.
 *
 * Safety & Medical Guardrails:
 * - Does NOT diagnose PCOS, endometriosis, or any other disease.
 * - Explains patterns strictly from recorded user dates, lengths, and severities.
 * - Flags insufficient data transparently.
 */
object SymptomPatternAnalyzer {

    private val apiDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH)
    private val displayDateFormat = SimpleDateFormat("d MMM yyyy", Locale.ENGLISH)

    fun analyze(
        userId: Int,
        cycles: List<CycleRecord>,
        symptoms: List<SymptomRecord>
    ): PatternAnalysisData {
        val sortedCycles = cycles.filter { isValidDate(it.periodStartDate) }
            .sortedBy { it.periodStartDate }

        val sortedSymptoms = symptoms.filter { isValidDate(it.symptomDate) }
            .sortedBy { it.symptomDate }

        val cycleCount = sortedCycles.size
        val symptomCount = sortedSymptoms.size
        val hasSufficientData = (cycleCount >= 2 || symptomCount >= 3)
        val insufficientReason = if (!hasSufficientData) {
            "More cycle and symptom records are needed to identify a reliable pattern."
        } else null

        // 1. Period Analyzed Range
        val allDates = mutableListOf<Date>()
        sortedCycles.forEach { c ->
            parseDate(c.periodStartDate)?.let { allDates.add(it) }
        }
        sortedSymptoms.forEach { s ->
            parseDate(s.symptomDate)?.let { allDates.add(it) }
        }
        allDates.sort()

        val periodAnalyzed = if (allDates.isEmpty()) {
            "No records"
        } else {
            val first = displayDateFormat.format(allDates.first())
            val last = displayDateFormat.format(allDates.last())
            if (first == last) first else "$first – $last"
        }

        // 2. Cycle Pattern Analysis
        val cycleLengths = mutableListOf<Int>()
        for (i in 0 until sortedCycles.size - 1) {
            val d1 = parseDate(sortedCycles[i].periodStartDate)
            val d2 = parseDate(sortedCycles[i + 1].periodStartDate)
            if (d1 != null && d2 != null && d2.after(d1)) {
                val diffDays = ((d2.time - d1.time) / (1000 * 60 * 60 * 24)).toInt()
                if (diffDays in 15..100) {
                    cycleLengths.add(diffDays)
                }
            }
        }

        val cycleCard: AnalysisCard
        if (cycleLengths.size >= 2) {
            val minLen = cycleLengths.minOrNull() ?: 28
            val maxLen = cycleLengths.maxOrNull() ?: 28
            val avgLen = (cycleLengths.sum().toDouble() / cycleLengths.size).roundToInt()
            val variation = maxLen - minLen

            val (badgeText, badgeCategory, desc) = when {
                variation <= 5 && avgLen in 24..35 -> Triple(
                    "Regular",
                    "Normal",
                    "Cycle lengths are consistent with an average of $avgLen days (ranging from $minLen to $maxLen days)."
                )
                variation <= 8 -> Triple(
                    "Moderate Variation",
                    "Moderate",
                    "Moderate variation observed across cycles, ranging from $minLen to $maxLen days (average $avgLen days)."
                )
                else -> Triple(
                    "Irregular Variation",
                    "Warning",
                    "Noticeable cycle length variation detected ($minLen to $maxLen days, $variation days variation)."
                )
            }

            cycleCard = AnalysisCard(
                title = "Cycle Pattern",
                badgeText = badgeText,
                badgeCategory = badgeCategory,
                description = desc,
                footerText = "${cycleLengths.size} completed cycles analyzed",
                iconName = "calendar"
            )
        } else {
            val desc = if (cycleCount >= 1) {
                "1 cycle record logged. Track upcoming cycles to calculate length consistency and variation."
            } else {
                "At least 3 cycle records (2 completed cycles) are required to evaluate cycle length variations."
            }
            cycleCard = AnalysisCard(
                title = "Cycle Pattern",
                badgeText = "Insufficient Data",
                badgeCategory = "Moderate",
                description = desc,
                footerText = "$cycleCount recorded cycle" + if (cycleCount == 1) "" else "s",
                iconName = "calendar"
            )
        }

        // 3. Symptom Pattern & Timing Analysis
        data class SymptomStat(
            var count: Int = 0,
            var maxSeverity: Float = 0f,
            var premenstrualCount: Int = 0,
            var menstrualCount: Int = 0
        )

        val symptomStats = mutableMapOf<String, SymptomStat>()
        val parsedSeverities = mutableListOf<Float>()

        for (sym in sortedSymptoms) {
            val name = sym.symptomName.trim()
            val sDate = parseDate(sym.symptomDate)
            val sev = parseSeverity(sym.severity)
            parsedSeverities.add(sev)

            val stat = symptomStats.getOrPut(name) { SymptomStat() }
            stat.count++
            if (sev > stat.maxSeverity) stat.maxSeverity = sev

            if (sDate != null) {
                for (cycle in sortedCycles) {
                    val cStart = parseDate(cycle.periodStartDate) ?: continue
                    val cEnd = parseDate(cycle.periodEndDate ?: "")
                        ?: Date(cStart.time + 5L * 24 * 60 * 60 * 1000)

                    // Menstrual window
                    if (!sDate.before(cStart) && !sDate.after(cEnd)) {
                        stat.menstrualCount++
                        break
                    }

                    // Pre-menstrual window: 1 to 7 days before period start
                    val preStart = Date(cStart.time - 7L * 24 * 60 * 60 * 1000)
                    if (!sDate.before(preStart) && sDate.before(cStart)) {
                        stat.premenstrualCount++
                        break
                    }
                }
            }
        }

        val recurringSymptoms = symptomStats.filter { it.value.count >= 2 }.map { it.key }
        val premenstrualSymptoms = symptomStats.filter { it.value.premenstrualCount >= 1 }.map { it.key }
        val menstrualSymptoms = symptomStats.filter { it.value.menstrualCount >= 1 }.map { it.key }

        val symptomCard: AnalysisCard
        if (symptomCount >= 2) {
            if (recurringSymptoms.isNotEmpty()) {
                val topSymptom = recurringSymptoms.first()
                val topStat = symptomStats[topSymptom]!!
                val peak = topStat.maxSeverity.roundToInt()

                val (badge, desc) = when {
                    topStat.menstrualCount > 0 -> Pair(
                        "Menstrual Timing",
                        "$topSymptom commonly recurs during your period (peak intensity $peak/10)."
                    )
                    topStat.premenstrualCount > 0 -> Pair(
                        "Pre-Menstrual Timing",
                        "$topSymptom frequently appears in the days leading up to menstruation (peak $peak/10)."
                    )
                    else -> Pair(
                        "Recurring",
                        "$topSymptom was recorded multiple times with peak intensity $peak/10."
                    )
                }

                symptomCard = AnalysisCard(
                    title = "Symptom Pattern",
                    badgeText = badge,
                    badgeCategory = "Moderate",
                    description = desc,
                    footerText = "${recurringSymptoms.size} recurring symptom" + if (recurringSymptoms.size == 1) "" else "s" + " identified",
                    iconName = "symptoms"
                )
            } else {
                symptomCard = AnalysisCard(
                    title = "Symptom Pattern",
                    badgeText = "Low",
                    badgeCategory = "Normal",
                    description = "$symptomCount symptoms recorded with no repeated occurrences across dates.",
                    footerText = "$symptomCount symptom entries recorded",
                    iconName = "symptoms"
                )
            }
        } else {
            symptomCard = AnalysisCard(
                title = "Symptom Pattern",
                badgeText = "Low",
                badgeCategory = "Normal",
                description = "No recurring symptom patterns identified yet. Daily check-ins will help identify patterns.",
                footerText = "$symptomCount symptom entries recorded",
                iconName = "symptoms"
            )
        }

        // 4. Severity Trend
        val severityTrend = if (parsedSeverities.size >= 4) {
            val half = parsedSeverities.size / 2
            val firstHalf = parsedSeverities.subList(0, half)
            val secondHalf = parsedSeverities.subList(half, parsedSeverities.size)
            val avg1 = firstHalf.sum() / firstHalf.size
            val avg2 = secondHalf.sum() / secondHalf.size

            when {
                avg2 - avg1 >= 1.0f -> "Increasing"
                avg1 - avg2 >= 1.0f -> "Decreasing"
                else -> "Stable"
            }
        } else {
            "Insufficient Data"
        }

        // 5. Repeated Symptom Combinations
        val dateGrouped = sortedSymptoms.groupBy { it.symptomDate }
        val pairCounts = mutableMapOf<String, Int>()

        for ((_, dayList) in dateGrouped) {
            val distinctNames = dayList.map { it.symptomName.trim() }.distinct().sorted()
            val n = distinctNames.size
            if (n >= 2) {
                for (i in 0 until n) {
                    for (j in i + 1 until n) {
                        val pairKey = "${distinctNames[i]} + ${distinctNames[j]}"
                        pairCounts[pairKey] = (pairCounts[pairKey] ?: 0) + 1
                    }
                }
            }
        }

        val repeatedCombos = pairCounts.filter { it.value >= 2 }
            .map { "${it.key} (${it.value} times)" }

        val combinationCard = AnalysisCard(
            title = "Symptom Combinations",
            badgeText = if (repeatedCombos.isEmpty()) "None" else "Identified",
            badgeCategory = if (repeatedCombos.isEmpty()) "Normal" else "Moderate",
            description = if (repeatedCombos.isEmpty()) {
                "No recurring symptom pairs recorded on the same day yet."
            } else {
                "Frequently co-occurring: ${repeatedCombos.joinToString(", ")}."
            },
            footerText = "${repeatedCombos.size} frequent combination" + if (repeatedCombos.size == 1) "" else "s",
            iconName = "lifestyle"
        )

        // 6. Educational Awareness Card (Never Medical Diagnosis)
        val hasHighVariation = cycleLengths.size >= 2 && (cycleLengths.maxOrNull()!! - cycleLengths.minOrNull()!!) >= 9
        val awarenessCard = AnalysisCard(
            title = "Pattern Awareness",
            badgeText = if (hasHighVariation) "Cycle Variation" else "Monitoring",
            badgeCategory = "Moderate",
            description = if (hasHighVariation) {
                "Cycle variations were noted across your entries. Keep tracking and share observational patterns with a healthcare provider."
            } else {
                "Recorded patterns provide observational insights only. Symptoms alone cannot diagnose PCOS or other conditions."
            },
            footerText = "Informational tracking only • Consult a doctor",
            iconName = "sparkles"
        )

        val cards = listOf(cycleCard, symptomCard, awarenessCard, combinationCard)

        return PatternAnalysisData(
            userId = userId,
            hasSufficientData = hasSufficientData,
            insufficientDataReason = insufficientReason,
            periodAnalyzed = periodAnalyzed,
            cycleCount = cycleCount,
            symptomCount = symptomCount,
            severityTrend = severityTrend,
            recurringSymptoms = recurringSymptoms,
            premenstrualSymptoms = premenstrualSymptoms,
            menstrualSymptoms = menstrualSymptoms,
            repeatedCombinations = repeatedCombos,
            cards = cards
        )
    }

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

