package com.simats.enhancedcyclecareai.data.model

import com.google.gson.annotations.SerializedName

// ─────────────────────────────────────────────────────────────
// Nutrition Models (Batch 16)
// ─────────────────────────────────────────────────────────────

data class NutritionMealItem(
    @SerializedName("id")                  val id: Int,
    @SerializedName("meal_key")            val mealKey: String,
    @SerializedName("category")            val category: String, // BREAKFAST, LUNCH, SNACK, DINNER
    @SerializedName("title")               val title: String,
    @SerializedName("description")         val description: String,
    @SerializedName("ingredients_summary") val ingredientsSummary: String,
    @SerializedName("nutrition_highlight") val nutritionHighlight: String,
    @SerializedName("kcal")                val kcal: String,
    @SerializedName("protein")             val protein: String,
    @SerializedName("fiber")               val fiber: String,
    @SerializedName("tags")                val tags: List<String> = emptyList(),
    @SerializedName("ingredients")         val ingredients: List<String> = emptyList(),
    @SerializedName("instructions")        val instructions: List<NutritionStep> = emptyList(),
    @SerializedName("substitutions_text")  val substitutionsText: String = ""
)

data class NutritionStep(
    @SerializedName("step_number") val stepNumber: Int,
    @SerializedName("title")       val title: String,
    @SerializedName("description") val description: String
)

data class MealsListResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String,
    @SerializedName("total")   val total: Int = 0,
    @SerializedName("data")    val data: List<NutritionMealItem>? = null
)

data class MealDetailsResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String,
    @SerializedName("data")    val data: NutritionMealItem? = null
)

data class FoodAlternativeRemoteItem(
    @SerializedName("id")          val id: String,
    @SerializedName("category")    val category: String,
    @SerializedName("instead_of")  val insteadOf: String,
    @SerializedName("title")       val title: String,
    @SerializedName("subtitle")    val subtitle: String,
    @SerializedName("description") val description: String,
    @SerializedName("tags")        val tags: List<String> = emptyList()
)

data class FoodAlternativesResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String,
    @SerializedName("total")   val total: Int = 0,
    @SerializedName("data")    val data: List<FoodAlternativeRemoteItem>? = null
)

data class LogMealRequest(
    @SerializedName("user_id")       val userId: Int,
    @SerializedName("meal_title")    val mealTitle: String,
    @SerializedName("meal_category") val mealCategory: String,
    @SerializedName("logged_date")   val loggedDate: String,
    @SerializedName("notes")         val notes: String? = null
)

data class MealLogItem(
    @SerializedName("id")            val id: Int,
    @SerializedName("meal_title")    val mealTitle: String,
    @SerializedName("meal_category") val mealCategory: String,
    @SerializedName("logged_date")   val loggedDate: String,
    @SerializedName("notes")         val notes: String? = null,
    @SerializedName("created_at")    val createdAt: String? = null
)

data class LogMealResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String,
    @SerializedName("data")    val data: MealLogItem? = null
)

data class MealHistoryResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String,
    @SerializedName("total")   val total: Int = 0,
    @SerializedName("data")    val data: List<MealLogItem>? = null
)

