package com.simats.enhancedcyclecareai.data.model

import com.google.gson.annotations.SerializedName

// ─────────────────────────────────────────────────────────────
// Lifestyle Record & Requests (lifestyle/lifestyle_*.php)
// ─────────────────────────────────────────────────────────────

data class LifestyleApiRecord(
    @SerializedName("id")                val id: Int,
    @SerializedName("user_id")           val userId: Int,
    @SerializedName("record_date")       val recordDate: String,
    @SerializedName("sleep_hours")       val sleepHours: Int,
    @SerializedName("stress_level")      val stressLevel: Int,
    @SerializedName("activity")          val activity: String,
    @SerializedName("active_minutes")    val activeMinutes: String,
    @SerializedName("hydration_glasses") val hydrationGlasses: Int,
    @SerializedName("observations")      val observations: String? = null,
    @SerializedName("created_at")        val createdAt: String? = null,
    @SerializedName("updated_at")        val updatedAt: String? = null
)

data class LifestyleAddRequest(
    @SerializedName("id")                val id: Int? = null,
    @SerializedName("user_id")           val userId: Int,
    @SerializedName("record_date")       val recordDate: String,
    @SerializedName("sleep_hours")       val sleepHours: Int,
    @SerializedName("stress_level")      val stressLevel: Int,
    @SerializedName("activity")          val activity: String,
    @SerializedName("active_minutes")    val activeMinutes: String,
    @SerializedName("hydration_glasses") val hydrationGlasses: Int,
    @SerializedName("observations")      val observations: String? = null,
    @SerializedName("client_request_id") val clientRequestId: String? = null
)

data class LifestyleDeleteRequest(
    @SerializedName("id")      val id: Int,
    @SerializedName("user_id") val userId: Int
)

data class LifestyleHistoryResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String,
    @SerializedName("data")    val data: List<LifestyleApiRecord>? = null
)

data class LifestyleActionResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String,
    @SerializedName("data")    val data: LifestyleApiRecord? = null
)
