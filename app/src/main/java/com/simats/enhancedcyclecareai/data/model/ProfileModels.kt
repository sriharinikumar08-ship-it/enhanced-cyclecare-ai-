package com.simats.enhancedcyclecareai.data.model

import com.google.gson.annotations.SerializedName

// ─────────────────────────────────────────────────────────────
// Profile Fetch  (GET profile/profile_fetch.php?user_id=...)
// ─────────────────────────────────────────────────────────────

data class ProfileData(
    @SerializedName("id")                   val id: Int,
    @SerializedName("full_name")            val fullName: String,
    @SerializedName("email")                val email: String,
    @SerializedName("profile_image")        val profileImage: String?,
    @SerializedName("age")                  val age: String? = null,
    @SerializedName("cycle_length")         val cycleLength: String? = null,
    @SerializedName("period_length")        val periodLength: String? = null,
    @SerializedName("most_recent_period")   val mostRecentPeriod: String? = null,
    @SerializedName("dietary_preference")   val dietaryPreference: String? = null,
    @SerializedName("food_allergies")       val foodAllergies: String? = null,
    @SerializedName("food_restrictions")    val foodRestrictions: String? = null,
    @SerializedName("preferred_meal_style") val preferredMealStyle: String? = null,
    @SerializedName("eating_style")         val eatingStyle: String? = null,
    @SerializedName("disliked_foods")       val dislikedFoods: String? = null,
    @SerializedName("prep_time")            val prepTime: String? = null,
    @SerializedName("previous_pcos_diagnosis") val previousPcosDiagnosis: String? = null
)

data class ProfileFetchResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String,
    @SerializedName("profile") val profile: ProfileData?
)

// ─────────────────────────────────────────────────────────────
// Profile Add / Edit  (POST multipart — profile_add.php / profile_edit.php)
// ─────────────────────────────────────────────────────────────

data class ProfileUploadResponse(
    @SerializedName("success")       val success: Boolean,
    @SerializedName("message")       val message: String,
    @SerializedName("user_id")       val userId: Int?,
    @SerializedName("profile_image") val profileImage: String?
)

// ─────────────────────────────────────────────────────────────
// Profile Details Update (POST profile/profile_update_details.php)
// ─────────────────────────────────────────────────────────────

data class UpdateProfileDetailsRequest(
    @SerializedName("user_id")              val userId: Int,
    @SerializedName("full_name")            val fullName: String? = null,
    @SerializedName("age")                  val age: String? = null,
    @SerializedName("cycle_length")         val cycleLength: String? = null,
    @SerializedName("period_length")        val periodLength: String? = null,
    @SerializedName("most_recent_period")   val mostRecentPeriod: String? = null,
    @SerializedName("dietary_preference")   val dietaryPreference: String? = null,
    @SerializedName("food_allergies")       val foodAllergies: String? = null,
    @SerializedName("food_restrictions")    val foodRestrictions: String? = null,
    @SerializedName("preferred_meal_style") val preferredMealStyle: String? = null,
    @SerializedName("eating_style")         val eatingStyle: String? = null,
    @SerializedName("disliked_foods")       val dislikedFoods: String? = null,
    @SerializedName("prep_time")            val prepTime: String? = null,
    @SerializedName("previous_pcos_diagnosis") val previousPcosDiagnosis: String? = null
)

data class UpdateProfileDetailsResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String,
    @SerializedName("data")    val data: ProfileData? = null
)


// ─────────────────────────────────────────────────────────────
// Privacy & Data Security / Account Deletion (Batch 18)
// ─────────────────────────────────────────────────────────────

data class DeleteAccountRequest(
    @SerializedName("user_id")        val userId: Int,
    @SerializedName("password")       val password: String,
    @SerializedName("confirm_phrase") val confirmPhrase: String = "DELETE"
)

data class DeleteAccountResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String
)
