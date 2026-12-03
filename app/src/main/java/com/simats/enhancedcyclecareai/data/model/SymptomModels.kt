package com.simats.enhancedcyclecareai.data.model

import com.google.gson.annotations.SerializedName

// ─────────────────────────────────────────────────────────────
// Symptom Record & Requests (symptoms/symptom_*.php)
// ─────────────────────────────────────────────────────────────

data class SymptomRecord(
    @SerializedName("id")           val id: Int,
    @SerializedName("user_id")      val userId: Int,
    @SerializedName("cycle_id")     val cycleId: Int? = null,
    @SerializedName("symptom_name") val symptomName: String,
    @SerializedName("severity")     val severity: String,
    @SerializedName("duration")     val duration: String? = null,
    @SerializedName("symptom_date") val symptomDate: String,
    @SerializedName("notes")        val notes: String?,
    @SerializedName("created_at")   val createdAt: String?
)

data class SymptomAddRequest(
    @SerializedName("user_id")      val userId: Int,
    @SerializedName("cycle_id")     val cycleId: Int? = null,
    @SerializedName("symptom_name") val symptomName: String,
    @SerializedName("severity")     val severity: String,
    @SerializedName("duration")     val duration: String? = null,
    @SerializedName("symptom_date") val symptomDate: String,
    @SerializedName("notes")        val notes: String? = null
)

data class SymptomDeleteRequest(
    @SerializedName("id")      val id: Int,
    @SerializedName("user_id") val userId: Int
)

data class SymptomHistoryResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String,
    @SerializedName("data")    val data: List<SymptomRecord>?
)

data class SymptomActionResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String,
    @SerializedName("data")    val data: SymptomRecord? = null
)

