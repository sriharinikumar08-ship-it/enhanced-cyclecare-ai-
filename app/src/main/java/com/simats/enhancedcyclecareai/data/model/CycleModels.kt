package com.simats.enhancedcyclecareai.data.model

import com.google.gson.annotations.SerializedName

// ─────────────────────────────────────────────────────────────
// Cycle Start  (POST cycle/cycle_start.php)
// ─────────────────────────────────────────────────────────────

data class CycleStartRequest(
    @SerializedName("user_id")           val userId: Int,
    @SerializedName("period_start_date") val periodStartDate: String
)

data class CycleStartData(
    @SerializedName("id")                val id: Int,
    @SerializedName("user_id")           val userId: Int,
    @SerializedName("period_start_date") val periodStartDate: String,
    @SerializedName("period_end_date")   val periodEndDate: String?
)

data class CycleStartResponse(
    @SerializedName("success")         val success: Boolean,
    @SerializedName("message")         val message: String,
    @SerializedName("data")            val data: CycleStartData?,
    @SerializedName("active_cycle_id") val activeCycleId: Int?
)

// ─────────────────────────────────────────────────────────────
// Cycle End  (POST cycle/cycle_end.php)
// ─────────────────────────────────────────────────────────────

data class CycleEndRequest(
    @SerializedName("user_id")         val userId: Int,
    @SerializedName("cycle_id")        val cycleId: Int,
    @SerializedName("period_end_date") val periodEndDate: String
)

data class CycleEndData(
    @SerializedName("id")                val id: Int,
    @SerializedName("user_id")           val userId: Int,
    @SerializedName("period_start_date") val periodStartDate: String,
    @SerializedName("period_end_date")   val periodEndDate: String?
)

data class CycleEndResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String,
    @SerializedName("data")    val data: CycleEndData?
)

// ─────────────────────────────────────────────────────────────
// Cycle History  (GET cycle/cycle_history.php?user_id=...)
// ─────────────────────────────────────────────────────────────

data class CycleRecord(
    @SerializedName("id")                val id: Int,
    @SerializedName("user_id")           val userId: Int,
    @SerializedName("period_start_date") val periodStartDate: String,
    @SerializedName("period_end_date")   val periodEndDate: String?,
    @SerializedName("period_flow")       val periodFlow: String? = null,
    @SerializedName("pain_level")        val painLevel: String? = null,
    @SerializedName("notes")             val notes: String? = null,
    @SerializedName("symptoms")          val symptoms: List<SymptomRecord>? = null,
    @SerializedName("created_at")        val createdAt: String? = null,
    @SerializedName("updated_at")        val updatedAt: String? = null
)

data class CycleHistoryResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String,
    @SerializedName("data")    val data: List<CycleRecord>?
)

// ─────────────────────────────────────────────────────────────
// Historical Cycle Add  (POST cycle/cycle_add_historical.php)
// ─────────────────────────────────────────────────────────────

data class HistoricalSymptomItem(
    @SerializedName("symptom_name") val symptomName: String,
    @SerializedName("symptom_date") val symptomDate: String,
    @SerializedName("severity")     val severity: String,
    @SerializedName("duration")     val duration: String? = null,
    @SerializedName("notes")        val notes: String? = null
)

data class CycleAddHistoricalRequest(
    @SerializedName("user_id")           val userId: Int,
    @SerializedName("period_start_date") val periodStartDate: String,
    @SerializedName("period_end_date")   val periodEndDate: String? = null,
    @SerializedName("period_flow")       val periodFlow: String? = null,
    @SerializedName("pain_level")        val painLevel: String? = null,
    @SerializedName("notes")             val notes: String? = null,
    @SerializedName("symptoms")          val symptoms: List<HistoricalSymptomItem>? = null
)

data class CycleAddHistoricalResponse(
    @SerializedName("success")  val success: Boolean,
    @SerializedName("message")  val message: String,
    @SerializedName("cycle_id") val cycleId: Int? = null,
    @SerializedName("data")     val data: CycleRecord? = null
)

// ─────────────────────────────────────────────────────────────
// Cycle Delete  (POST cycle/cycle_delete.php)
// ─────────────────────────────────────────────────────────────

data class CycleDeleteRequest(
    @SerializedName("user_id") val userId: Int,
    @SerializedName("id")      val id: Int
)

data class CycleDeleteResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String
)

