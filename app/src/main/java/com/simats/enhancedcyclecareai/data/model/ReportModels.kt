package com.simats.enhancedcyclecareai.data.model

import com.google.gson.annotations.SerializedName

// ─────────────────────────────────────────────────────────────
// Health Report & Progress Models (reports/health_report.php)
// ─────────────────────────────────────────────────────────────

data class ReportKeyValue(
    @SerializedName("key")   val key: String,
    @SerializedName("value") val value: String
)

data class RiskPatternItem(
    @SerializedName("category")   val category: String,
    @SerializedName("status")     val status: String,
    @SerializedName("color_type") val colorType: String // "PURPLE", "ORANGE", "GREEN"
)

data class HealthReportData(
    @SerializedName("user_id")                 val userId: Int,
    @SerializedName("patient_name")            val patientName: String,
    @SerializedName("patient_age")             val patientAge: String,
    @SerializedName("prepared_date")           val preparedDate: String,
    @SerializedName("data_summary")            val dataSummary: String,
    @SerializedName("cycle_context")           val cycleContext: String,
    @SerializedName("cycle_history_items")     val cycleHistoryItems: List<ReportKeyValue>,
    @SerializedName("symptom_lifestyle_items") val symptomLifestyleItems: List<ReportKeyValue>,
    @SerializedName("risk_patterns")           val riskPatterns: List<RiskPatternItem>,
    @SerializedName("progress_items")          val progressItems: List<ReportKeyValue>,
    @SerializedName("progress_recommendation") val progressRecommendation: String,
    @SerializedName("cycle_lengths")           val cycleLengths: List<Int>,
    @SerializedName("symptom_frequencies")     val symptomFrequencies: Map<String, Int>
)

data class HealthReportResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String,
    @SerializedName("data")    val data: HealthReportData?
)

