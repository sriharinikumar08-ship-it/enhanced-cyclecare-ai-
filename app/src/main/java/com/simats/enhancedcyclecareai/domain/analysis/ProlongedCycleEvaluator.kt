package com.simats.enhancedcyclecareai.domain.analysis

import com.simats.enhancedcyclecareai.data.model.CycleRecord
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

enum class ProlongedCycleAlertLevel {
    NONE,
    WARNING_60,
    STRONG_90
}

data class ProlongedCycleStatus(
    val lastRecordedStartDate: String = "",
    val lastStartFormatted: String = "",
    val daysSinceLastStart: Int = 0,
    val currentCycleDay: Int = 1,
    val alertLevel: ProlongedCycleAlertLevel = ProlongedCycleAlertLevel.NONE,
    val isOngoingCycle: Boolean = false,
    val bannerTitle: String = "",
    val bannerMessage: String = "",
    val calendarIndicatorExplanation: String = ""
)

/**
 * Evaluates current ongoing cycle length strictly from the user's latest recorded
 * period_start_date (never period_end_date or predicted next period date).
 *
 * Ensures completed historical cycles are never flagged as ongoing, and resets
 * automatically as soon as a newer period start date is recorded.
 */
object ProlongedCycleEvaluator {

    const val THRESHOLD_60_DAYS = 60
    const val THRESHOLD_90_DAYS = 90

    private val apiFormat = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH)
    private val displayDateFormat = SimpleDateFormat("d MMM yyyy", Locale.ENGLISH)

    fun evaluate(
        records: List<CycleRecord>,
        profileFallbackStartDate: String? = null,
        referenceToday: Date = Date()
    ): ProlongedCycleStatus {
        val latestRecordDate = records
            .mapNotNull { rec -> parseAnyDate(rec.periodStartDate)?.let { rec.periodStartDate to it } }
            .maxByOrNull { it.second.time }

        val effectiveStartDate: Pair<String, Date>? = latestRecordDate ?: profileFallbackStartDate
            ?.takeIf { it.isNotBlank() }
            ?.let { raw -> parseAnyDate(raw)?.let { raw to it } }

        if (effectiveStartDate == null) {
            return ProlongedCycleStatus(
                calendarIndicatorExplanation = "Record a period start date to track cycle days. If 60 days pass from your last period start date without a new period, a red indicator appears on the calendar."
            )
        }

        val startNormalized = normalizeToMidnight(effectiveStartDate.second)
        val todayNormalized = normalizeToMidnight(referenceToday)

        val rawElapsedDays = TimeUnit.MILLISECONDS.toDays(todayNormalized.time - startNormalized.time).toInt()
        val daysSinceLastStart = rawElapsedDays.coerceAtLeast(0)
        val cycleDay = daysSinceLastStart + 1
        val formattedStart = synchronized(displayDateFormat) {
            displayDateFormat.format(startNormalized)
        }
        val normalizedApiStart = synchronized(apiFormat) {
            apiFormat.format(startNormalized)
        }

        val alertLevel = when {
            daysSinceLastStart >= THRESHOLD_90_DAYS -> ProlongedCycleAlertLevel.STRONG_90
            daysSinceLastStart >= THRESHOLD_60_DAYS -> ProlongedCycleAlertLevel.WARNING_60
            else -> ProlongedCycleAlertLevel.NONE
        }

        val (title, message) = when (alertLevel) {
            ProlongedCycleAlertLevel.STRONG_90 -> {
                "90+ Days Without a New Period — Medical Check Recommended" to
                    "It has been $daysSinceLastStart days since your last recorded period started ($formattedStart) without a new period recorded. Going 90 days or longer without a period warrants a timely medical evaluation — please consult a qualified healthcare professional or gynecologist."
            }
            ProlongedCycleAlertLevel.WARNING_60 -> {
                "60+ Days Since Last Period Started" to
                    "It has been $daysSinceLastStart days since your last recorded period started ($formattedStart) without a new period recorded. Extended cycles of 60 days or more can happen with stress, PCOS, hormonal shifts, or lifestyle changes. Consider consulting a doctor or gynecologist for supportive medical advice."
            }
            ProlongedCycleAlertLevel.NONE -> "" to ""
        }

        val explanation = when (alertLevel) {
            ProlongedCycleAlertLevel.STRONG_90 ->
                "Red indicator active (90+ days): Highlighted days mark your ongoing cycle past 60 days from your last period start date ($formattedStart). It resets automatically when you record a new period start date. Earlier completed cycles are not marked as ongoing."
            ProlongedCycleAlertLevel.WARNING_60 ->
                "Red indicator active (60+ days): Highlighted days mark your ongoing cycle at 60+ days from your last period start date ($formattedStart). It resets automatically once a new period start date is recorded. Earlier completed cycles are not marked as ongoing."
            ProlongedCycleAlertLevel.NONE ->
                "Currently $daysSinceLastStart days since your last recorded period started ($formattedStart) (Cycle Day $cycleDay). If 60 days pass without recording a new period start date, the calendar highlights the prolonged cycle in red."
        }

        return ProlongedCycleStatus(
            lastRecordedStartDate = normalizedApiStart,
            lastStartFormatted = formattedStart,
            daysSinceLastStart = daysSinceLastStart,
            currentCycleDay = cycleDay,
            alertLevel = alertLevel,
            isOngoingCycle = true,
            bannerTitle = title,
            bannerMessage = message,
            calendarIndicatorExplanation = explanation
        )
    }

    /**
     * Computes which day numbers in [displayedYear, displayedMonth] should show the red
     * prolonged-cycle indicator (>= 60 days since latest recorded period_start_date up to today).
     *
     * Never flags completed historical cycles or days past today.
     */
    fun computeProlongedHighlightDaysForMonth(
        status: ProlongedCycleStatus,
        displayedYear: Int,
        displayedMonth: Int,
        referenceToday: Date = Date()
    ): Set<Int> {
        if (status.alertLevel == ProlongedCycleAlertLevel.NONE || status.lastRecordedStartDate.isBlank()) {
            return emptySet()
        }
        val start = parseAnyDate(status.lastRecordedStartDate) ?: return emptySet()
        val milestone60Cal = Calendar.getInstance().apply {
            time = normalizeToMidnight(start)
            add(Calendar.DAY_OF_MONTH, THRESHOLD_60_DAYS)
        }
        val todayNorm = normalizeToMidnight(referenceToday)
        if (milestone60Cal.time.after(todayNorm)) return emptySet()

        val monthCal = Calendar.getInstance().apply {
            set(Calendar.YEAR, displayedYear)
            set(Calendar.MONTH, displayedMonth)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val maxDays = monthCal.getActualMaximum(Calendar.DAY_OF_MONTH)
        val result = mutableSetOf<Int>()

        for (day in 1..maxDays) {
            monthCal.set(Calendar.DAY_OF_MONTH, day)
            val cellDate = normalizeToMidnight(monthCal.time)
            if (!cellDate.before(milestone60Cal.time) && !cellDate.after(todayNorm)) {
                result.add(day)
            }
        }
        return result
    }

    fun isHistoricalCycleCompleted(sortedDescIndex: Int): Boolean = sortedDescIndex > 0

    private fun normalizeToMidnight(date: Date): Date {
        val cal = Calendar.getInstance().apply {
            time = date
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.time
    }

    fun parseAnyDate(dateStr: String): Date? {
        val trimmed = dateStr.trim()
        if (trimmed.isEmpty()) return null
        val patterns = arrayOf(
            "yyyy-MM-dd",
            "dd MMM yyyy",
            "d MMM yyyy",
            "MMM d, yyyy",
            "dd/MM/yyyy",
            "MM/dd/yyyy"
        )
        for (pattern in patterns) {
            try {
                val fmt = SimpleDateFormat(pattern, Locale.ENGLISH).apply { isLenient = false }
                val parsed = fmt.parse(trimmed)
                if (parsed != null) return parsed
            } catch (_: Exception) {}
        }
        return null
    }
}
