package com.simats.enhancedcyclecareai.data.model

import com.google.gson.annotations.SerializedName

// ─────────────────────────────────────────────────────────────
// Personalized Guidance & Recommendations Models
// ─────────────────────────────────────────────────────────────

data class RecommendationItem(
    @SerializedName("title")           val title: String,
    @SerializedName("description")     val description: String,
    @SerializedName("reason")          val reason: String,
    @SerializedName("related_pattern") val relatedPattern: String? = null,
    @SerializedName("category")        val category: String, // "Cycle", "Symptoms", "Lifestyle", "Nutrition", "Health Care", "Support"
    @SerializedName("priority_level")  val priorityLevel: String, // "High", "Medium", "General"
    @SerializedName("action_text")     val actionText: String,
    @SerializedName("action_target")   val actionTarget: String, // "cycle", "symptom", "lifestyle", "nutrition", "ai_assistant"
    @SerializedName("icon_name")       val iconName: String
)

data class PersonalizedGuidanceData(
    @SerializedName("user_id")                  val userId: Int,
    @SerializedName("user_name")                val userName: String,
    @SerializedName("greeting")                 val greeting: String,
    @SerializedName("companion_title")          val companionTitle: String,
    @SerializedName("companion_quote")          val companionQuote: String,
    @SerializedName("has_sufficient_data")      val hasSufficientData: Boolean,
    @SerializedName("insufficient_data_reason") val insufficientDataReason: String?,
    @SerializedName("recommendations")          val recommendations: List<RecommendationItem>
)

data class PersonalizedGuidanceResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String,
    @SerializedName("data")    val data: PersonalizedGuidanceData?
)

