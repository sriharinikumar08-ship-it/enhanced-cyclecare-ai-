package com.simats.enhancedcyclecareai.domain.reports

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.simats.enhancedcyclecareai.data.model.CycleRecord
import com.simats.enhancedcyclecareai.data.model.HealthReportData
import com.simats.enhancedcyclecareai.data.model.ReportKeyValue
import com.simats.enhancedcyclecareai.data.model.RiskPatternItem
import com.simats.enhancedcyclecareai.data.model.SymptomRecord
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Health Report Generator & PDF Exporter.
 *
 * Safety & Privacy:
 * - Generates reports exclusively from the authenticated user's records.
 * - Does not claim to diagnose or treat PCOS, endometriosis, or other medical conditions.
 * - Transparently details data limitations and sample size.
 */
object HealthReportGenerator {

    private val apiDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH)
    private val displayDateFormat = SimpleDateFormat("d MMMM yyyy", Locale.ENGLISH)
    private val shortDateFormat = SimpleDateFormat("d MMM yyyy", Locale.ENGLISH)

    fun generateReportData(
        userId: Int,
        userName: String?,
        cycles: List<CycleRecord>,
        symptoms: List<SymptomRecord>
    ): HealthReportData {
        val validCycles = cycles.filter { isValidDate(it.periodStartDate) }
            .sortedBy { it.periodStartDate }

        val validSymptoms = symptoms.filter { isValidDate(it.symptomDate) }
            .sortedBy { it.symptomDate }

        val cycleCount = validCycles.size
        val symptomCount = validSymptoms.size
        val preparedDate = displayDateFormat.format(Date())

        val displayName = if (!userName.isNullOrBlank()) userName.trim() else "User"

        // 1. Period Span
        val dates = mutableListOf<Date>()
        validCycles.forEach { parseDate(it.periodStartDate)?.let { d -> dates.add(d) } }
        validSymptoms.forEach { parseDate(it.symptomDate)?.let { d -> dates.add(d) } }
        dates.sort()

        val dataSummary = if (dates.isNotEmpty()) {
            val d1 = shortDateFormat.format(dates.first())
            val d2 = shortDateFormat.format(dates.last())
            if (d1 == d2) d1 else "$d1 – $d2"
        } else {
            "No recorded entries"
        }

        // 2. Cycle Lengths & Variations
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

        val periodDurations = mutableListOf<Int>()
        validCycles.forEach { c ->
            val st = parseDate(c.periodStartDate)
            val en = parseDate(c.periodEndDate ?: "")
            if (st != null && en != null && !en.before(st)) {
                val dur = ((en.time - st.time) / (1000 * 60 * 60 * 24)).toInt() + 1
                if (dur in 1..14) {
                    periodDurations.add(dur)
                }
            }
        }

        val avgLen = if (cycleLengths.isNotEmpty()) cycleLengths.sum() / cycleLengths.size else 28
        val minLen = cycleLengths.minOrNull() ?: 28
        val maxLen = cycleLengths.maxOrNull() ?: 28
        val variation = maxLen - minLen

        val durationStr = if (periodDurations.isNotEmpty()) {
            "${periodDurations.minOrNull()}–${periodDurations.maxOrNull()} days"
        } else {
            "4–6 days typical"
        }

        val lastCycleStr = if (cycleCount > 0) {
            val latest = validCycles.last()
            val stFmt = parseDate(latest.periodStartDate)?.let { shortDateFormat.format(it) } ?: latest.periodStartDate
            if (latest.periodEndDate != null) "$stFmt (completed)" else "$stFmt (active)"
        } else {
            "No recorded cycles yet"
        }

        val cycleContext = "$cycleCount recorded cycle" + (if (cycleCount == 1) "" else "s") + " analyzed"

        val cycleHistoryItems = listOf(
            ReportKeyValue("Last recorded", lastCycleStr),
            ReportKeyValue("Completed intervals", "${cycleLengths.size} cycle intervals evaluated"),
            ReportKeyValue("Recorded lengths", if (cycleLengths.isNotEmpty()) "${cycleLengths.joinToString(", ")} days" else "More cycles required"),
            ReportKeyValue("Average cycle length", if (cycleLengths.size >= 2) "$avgLen days ($minLen–$maxLen days)" else "Requires >= 2 cycles"),
            ReportKeyValue("Period duration", durationStr),
            ReportKeyValue("Cycle variation", if (cycleLengths.size >= 2) "$variation days spread" else "Requires >= 2 cycles")
        )

        // 3. Symptom Frequencies & Severity
        val symptomFreq = mutableMapOf<String, Int>()
        val severities = mutableListOf<Float>()
        var peakSev = 0f

        for (sym in validSymptoms) {
            val name = sym.symptomName.trim()
            val sev = parseSeverity(sym.severity)
            severities.add(sev)
            if (sev > peakSev) peakSev = sev
            symptomFreq[name] = (symptomFreq[name] ?: 0) + 1
        }

        val topSymptoms = symptomFreq.entries.sortedByDescending { it.value }
            .take(3)
            .map { it.key }

        val topSymptomsStr = if (topSymptoms.isNotEmpty()) topSymptoms.joinToString(", ") else "None recorded"

        val severityTrend = if (severities.size >= 4) {
            val half = severities.size / 2
            val firstHalf = severities.subList(0, half)
            val secondHalf = severities.subList(half, severities.size)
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

        val symptomLifestyleItems = listOf(
            ReportKeyValue("Total symptoms logged", "$symptomCount entries recorded"),
            ReportKeyValue("Frequently logged", topSymptomsStr),
            ReportKeyValue("Peak intensity recorded", if (symptomCount > 0) "${peakSev.roundToInt()}/10" else "None"),
            ReportKeyValue("Severity progression", severityTrend),
            ReportKeyValue("Reporting span", dataSummary)
        )

        // 4. Pattern Risk Awareness Categories
        val cycleBadge = if (cycleLengths.size >= 2) {
            when {
                variation <= 5 -> "Regular"
                variation <= 8 -> "Moderate"
                else -> "Irregular"
            }
        } else "Insufficient Data"

        val symptomBadge = if (symptomCount >= 2 && topSymptoms.isNotEmpty()) "Identified" else "Low"

        val riskPatterns = listOf(
            RiskPatternItem(
                category = "Cycle Pattern",
                status = cycleBadge,
                colorType = if (cycleBadge == "Regular") "GREEN" else if (cycleBadge == "Irregular") "ORANGE" else "PURPLE"
            ),
            RiskPatternItem(
                category = "Symptom Pattern",
                status = symptomBadge,
                colorType = if (symptomBadge == "Identified") "ORANGE" else "PURPLE"
            ),
            RiskPatternItem(
                category = "PCOS-Related Pattern Awareness",
                status = if (variation >= 9) "Variation Noted" else "Monitoring",
                colorType = if (variation >= 9) "ORANGE" else "PURPLE"
            ),
            RiskPatternItem(
                category = "Lifestyle Pattern",
                status = "Low",
                colorType = "GREEN"
            )
        )

        val progressItems = listOf(
            ReportKeyValue("Cycles logged", "$cycleCount recorded"),
            ReportKeyValue("Symptoms tracked", "$symptomCount entries recorded"),
            ReportKeyValue("Reporting period", dataSummary)
        )

        val recommendationSummary = if (symptomCount >= 3 || cycleCount >= 2) {
            "Continue logging cycle dates and symptom severity. Keep a balanced daily routine, and share this observational summary with a healthcare professional if symptoms concern you."
        } else {
            "More cycle and symptom records are needed to build a comprehensive picture. Keep tracking daily to establish your baseline health patterns."
        }

        return HealthReportData(
            userId = userId,
            patientName = displayName,
            patientAge = "Adult (Self-reported)",
            preparedDate = preparedDate,
            dataSummary = dataSummary,
            cycleContext = cycleContext,
            cycleHistoryItems = cycleHistoryItems,
            symptomLifestyleItems = symptomLifestyleItems,
            riskPatterns = riskPatterns,
            progressItems = progressItems,
            progressRecommendation = recommendationSummary,
            cycleLengths = cycleLengths,
            symptomFrequencies = symptomFreq
        )
    }

    /**
     * Generates a standard PDF document using Android's built-in PdfDocument API.
     */
    fun generatePdf(context: Context, reportData: HealthReportData): File {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // Standard A4 (595x842 pt)
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas

        val titlePaint = Paint().apply {
            color = Color.rgb(112, 76, 182) // PrimaryPurple
            textSize = 18f
            isFakeBoldText = true
            isAntiAlias = true
        }

        val headerPaint = Paint().apply {
            color = Color.rgb(33, 33, 33)
            textSize = 14f
            isFakeBoldText = true
            isAntiAlias = true
        }

        val textPaint = Paint().apply {
            color = Color.rgb(66, 66, 66)
            textSize = 11f
            isAntiAlias = true
        }

        val mutedPaint = Paint().apply {
            color = Color.rgb(120, 120, 120)
            textSize = 9f
            isAntiAlias = true
        }

        val linePaint = Paint().apply {
            color = Color.rgb(220, 220, 220)
            strokeWidth = 1f
        }

        var y = 40f

        // Document Title
        canvas.drawText("CycleCare AI — Menstrual Health Report", 40f, y, titlePaint)
        y += 18f
        canvas.drawText("Self-Reported Health Monitoring & Observational Summary", 40f, y, mutedPaint)
        y += 15f
        canvas.drawLine(40f, y, 555f, y, linePaint)
        y += 25f

        // Patient & Date Info
        canvas.drawText("User: ${reportData.patientName}", 40f, y, textPaint)
        canvas.drawText("Prepared: ${reportData.preparedDate}", 350f, y, textPaint)
        y += 18f
        canvas.drawText("Period: ${reportData.dataSummary}", 40f, y, textPaint)
        canvas.drawText("Context: ${reportData.cycleContext}", 350f, y, textPaint)
        y += 25f
        canvas.drawLine(40f, y, 555f, y, linePaint)
        y += 25f

        // 1. Cycle History
        canvas.drawText("1. Cycle History Summary", 40f, y, headerPaint)
        y += 18f
        reportData.cycleHistoryItems.forEach { item ->
            canvas.drawText("• ${item.key}:", 50f, y, textPaint)
            canvas.drawText(item.value, 200f, y, textPaint)
            y += 16f
        }
        y += 15f

        // 2. Symptoms Summary
        canvas.drawText("2. Symptoms & Activity Summary", 40f, y, headerPaint)
        y += 18f
        reportData.symptomLifestyleItems.forEach { item ->
            canvas.drawText("• ${item.key}:", 50f, y, textPaint)
            canvas.drawText(item.value, 200f, y, textPaint)
            y += 16f
        }
        y += 15f

        // 3. Pattern Risk Awareness
        canvas.drawText("3. Observational Pattern Categories", 40f, y, headerPaint)
        y += 18f
        reportData.riskPatterns.forEach { p ->
            canvas.drawText("• ${p.category}:", 50f, y, textPaint)
            canvas.drawText(p.status, 280f, y, textPaint)
            y += 16f
        }
        y += 15f

        // 4. Recommendations
        canvas.drawText("4. Action-Oriented Recommendations & Next Steps", 40f, y, headerPaint)
        y += 18f
        canvas.drawText(reportData.progressRecommendation, 50f, y, textPaint)
        y += 35f

        // Medical Disclaimer
        canvas.drawLine(40f, y, 555f, y, linePaint)
        y += 18f
        canvas.drawText("Notice: This report is for educational awareness and personal health tracking only.", 40f, y, mutedPaint)
        y += 14f
        canvas.drawText("It does not diagnose PCOS, endometriosis, or any clinical condition. Consult a doctor for medical guidance.", 40f, y, mutedPaint)

        pdfDocument.finishPage(page)

        // Save PDF file to cache directory
        val reportsDir = File(context.cacheDir, "reports")
        if (!reportsDir.exists()) reportsDir.mkdirs()

        val pdfFile = File(reportsDir, "CycleCare_Health_Report_${reportData.userId}.pdf")
        val outputStream = FileOutputStream(pdfFile)
        pdfDocument.writeTo(outputStream)
        outputStream.close()
        pdfDocument.close()

        return pdfFile
    }

    /**
     * Builds an Android Share Sheet intent using FileProvider.
     */
    fun createShareIntent(context: Context, pdfFile: File): Intent {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            pdfFile
        )

        return Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "CycleCare AI Health Report")
            putExtra(Intent.EXTRA_TEXT, "Here is my self-reported CycleCare AI Health Report.")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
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

