package com.simats.enhancedcyclecareai.data.repository

import com.simats.enhancedcyclecareai.data.api.ApiClient
import com.simats.enhancedcyclecareai.data.api.ApiService
import com.simats.enhancedcyclecareai.data.model.FoodAlternativeRemoteItem
import com.simats.enhancedcyclecareai.data.model.LogMealRequest
import com.simats.enhancedcyclecareai.data.model.MealLogItem
import com.simats.enhancedcyclecareai.data.model.NutritionMealItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class NutritionRepository(
    private val apiService: ApiService = ApiClient.createService()
) {

    suspend fun getMeals(category: String? = null, search: String? = null): Result<List<NutritionMealItem>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getMeals(category = category, search = search)
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.success(emptyList())
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getMealDetails(mealId: Int? = null, title: String? = null): Result<NutritionMealItem?> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getMealDetails(mealId = mealId, title = title)
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.success(null)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getFoodAlternatives(category: String? = null): Result<List<FoodAlternativeRemoteItem>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getFoodAlternatives(category = category)
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.success(emptyList())
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun logMeal(
        userId: Int,
        title: String,
        category: String,
        date: String,
        notes: String? = null
    ): Result<MealLogItem?> = withContext(Dispatchers.IO) {
        try {
            val req = LogMealRequest(
                userId = userId,
                mealTitle = title,
                mealCategory = category,
                loggedDate = date,
                notes = notes
            )
            val response = apiService.logMeal(req)
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getMealLogs(userId: Int): Result<List<MealLogItem>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getMealLogs(userId)
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.success(emptyList())
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

