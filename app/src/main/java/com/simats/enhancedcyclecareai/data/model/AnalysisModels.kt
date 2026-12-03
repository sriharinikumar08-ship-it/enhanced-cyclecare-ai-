package com.simats.enhancedcyclecareai.data.model

import com.google.gson.annotations.SerializedName

// ─────────────────────────────────────────────────────────────
// Pattern Analysis Models (analysis/pattern_analysis.php)
// ─────────────────────────────────────────────────────────────

data class AnalysisCard(
    @SerializedName("title")          val title: String,
    @SerializedName("badge_text")     val badgeText: String,
    @SerializedName("badge_category") val badgeCategory: String, // "Normal", "Moderate", "Warning"
    @SerializedName("description")    val description: String,
    @SerializedName("footer_text")    val footerText: String,
    @SerializedName("icon_name")      val iconName: String
)

data class PatternAnalysisData(
    @SerializedName("user_id")                  val userId: Int,
    @SerializedName("has_sufficient_data")      val hasSufficientData: Boolean,
    @SerializedName("insufficient_data_reason") val insufficientDataReason: String?,
    @SerializedName("period_analyzed")          val periodAnalyzed: String,
    @SerializedName("cycle_count")              val cycleCount: Int,
    @SerializedName("symptom_count")            val symptomCount: Int,
    @SerializedName("severity_trend")           val severityTrend: String,
    @SerializedName("recurring_symptoms")       val recurringSymptoms: List<String>,
    @SerializedName("premenstrual_symptoms")    val premenstrualSymptoms: List<String>,
    @SerializedName("menstrual_symptoms")       val menstrualSymptoms: List<String>,
    @SerializedName("repeated_combinations")    val repeatedCombinations: List<String>,
    @SerializedName("cards")                    val cards: List<AnalysisCard>
)

data class PatternAnalysisResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String,
    @SerializedName("data")    val data: PatternAnalysisData?
)

