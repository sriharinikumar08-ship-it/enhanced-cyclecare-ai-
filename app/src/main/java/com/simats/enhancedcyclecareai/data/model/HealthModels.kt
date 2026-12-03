package com.simats.enhancedcyclecareai.data.model

import com.google.gson.annotations.SerializedName

data class HealthCheckResponse(
    @SerializedName("status") val status: String = "unhealthy",
    @SerializedName("apache") val apache: String = "unknown",
    @SerializedName("database") val database: String = "unknown",
    @SerializedName("timestamp") val timestamp: Long? = null
)
