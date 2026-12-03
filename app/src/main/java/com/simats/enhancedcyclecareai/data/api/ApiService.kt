package com.simats.enhancedcyclecareai.data.api

import com.simats.enhancedcyclecareai.data.model.CycleEndRequest
import com.simats.enhancedcyclecareai.data.model.CycleEndResponse
import com.simats.enhancedcyclecareai.data.model.CycleHistoryResponse
import com.simats.enhancedcyclecareai.data.model.CycleStartRequest
import com.simats.enhancedcyclecareai.data.model.CycleStartResponse
import com.simats.enhancedcyclecareai.data.model.CycleDeleteRequest
import com.simats.enhancedcyclecareai.data.model.CycleDeleteResponse
import com.simats.enhancedcyclecareai.data.model.ChangePasswordRequest
import com.simats.enhancedcyclecareai.data.model.ChangePasswordResponse
import com.simats.enhancedcyclecareai.data.model.ForgotPasswordRequest
import com.simats.enhancedcyclecareai.data.model.ForgotPasswordResponse
import com.simats.enhancedcyclecareai.data.model.HealthCheckResponse
import com.simats.enhancedcyclecareai.data.model.HealthReportResponse
import com.simats.enhancedcyclecareai.data.model.LifestyleActionResponse
import com.simats.enhancedcyclecareai.data.model.LifestyleAddRequest
import com.simats.enhancedcyclecareai.data.model.LifestyleDeleteRequest
import com.simats.enhancedcyclecareai.data.model.LifestyleHistoryResponse
import com.simats.enhancedcyclecareai.data.model.LoginRequest
import com.simats.enhancedcyclecareai.data.model.LoginResponse
import com.simats.enhancedcyclecareai.data.model.MealDetailsResponse
import com.simats.enhancedcyclecareai.data.model.MealHistoryResponse
import com.simats.enhancedcyclecareai.data.model.MealsListResponse
import com.simats.enhancedcyclecareai.data.model.DeleteAccountRequest
import com.simats.enhancedcyclecareai.data.model.DeleteAccountResponse
import com.simats.enhancedcyclecareai.data.model.FoodAlternativesResponse
import com.simats.enhancedcyclecareai.data.model.LogMealRequest
import com.simats.enhancedcyclecareai.data.model.LogMealResponse
import com.simats.enhancedcyclecareai.data.model.PatternAnalysisResponse
import com.simats.enhancedcyclecareai.data.model.PersonalizedGuidanceResponse
import com.simats.enhancedcyclecareai.data.model.ProfileFetchResponse
import com.simats.enhancedcyclecareai.data.model.ProfileUploadResponse
import com.simats.enhancedcyclecareai.data.model.UpdateProfileDetailsRequest
import com.simats.enhancedcyclecareai.data.model.UpdateProfileDetailsResponse
import com.simats.enhancedcyclecareai.data.model.ReminderPreferencesRequest
import com.simats.enhancedcyclecareai.data.model.ReminderPreferencesResponse
import com.simats.enhancedcyclecareai.data.model.ResetPasswordRequest
import com.simats.enhancedcyclecareai.data.model.ResetPasswordResponse
import com.simats.enhancedcyclecareai.data.model.SignupRequest
import com.simats.enhancedcyclecareai.data.model.SignupResponse
import com.simats.enhancedcyclecareai.data.model.SymptomActionResponse
import com.simats.enhancedcyclecareai.data.model.SymptomAddRequest
import com.simats.enhancedcyclecareai.data.model.SymptomDeleteRequest
import com.simats.enhancedcyclecareai.data.model.SymptomHistoryResponse
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Query

/**
 * Retrofit service interface for the Enhanced CycleCare AI PHP backend.
 *
 * Endpoint paths match the PHP files exactly (case-sensitive on Linux/XAMPP).
 * All functions are suspend so they can be called from a coroutine scope.
 */
interface ApiService {

    // ─────────────────────────────────────────────────────────────
    // Authentication
    // ─────────────────────────────────────────────────────────────

    @POST("auth/login.php")
    suspend fun login(
        @Body request: LoginRequest
    ): LoginResponse

    @POST("auth/signup.php")
    suspend fun signup(
        @Body request: SignupRequest
    ): SignupResponse

    @POST("auth/forgot_password.php")
    suspend fun forgotPassword(
        @Body request: ForgotPasswordRequest
    ): ForgotPasswordResponse

    @POST("auth/reset_password.php")
    suspend fun resetPassword(
        @Body request: ResetPasswordRequest
    ): ResetPasswordResponse

    @POST("auth/change_password.php")
    suspend fun changePassword(
        @Body request: ChangePasswordRequest
    ): ChangePasswordResponse

    // ─────────────────────────────────────────────────────────────
    // Profile
    // ─────────────────────────────────────────────────────────────

    @GET("profile/profile_fetch.php")
    suspend fun fetchProfile(
        @Query("user_id") userId: Int
    ): ProfileFetchResponse

    @Multipart
    @POST("profile/profile_add.php")
    suspend fun addProfile(
        @Part("user_id") userId: RequestBody,
        @Part profileImage: MultipartBody.Part
    ): ProfileUploadResponse

    @Multipart
    @POST("profile/profile_edit.php")
    suspend fun editProfile(
        @Part("user_id") userId: RequestBody,
        @Part profileImage: MultipartBody.Part
    ): ProfileUploadResponse

    @POST("profile/profile_update_details.php")
    suspend fun updateProfileDetails(
        @Body request: UpdateProfileDetailsRequest
    ): UpdateProfileDetailsResponse

    @POST("profile/account_delete.php")
    suspend fun deleteAccount(
        @Body request: DeleteAccountRequest
    ): DeleteAccountResponse

    // ─────────────────────────────────────────────────────────────
    // Cycle Tracking
    // ─────────────────────────────────────────────────────────────

    /**
     * POST cycle/cycle_start.php
     * Request body: { "user_id": 1, "period_start_date": "YYYY-MM-DD" }
     */
    @POST("cycle/cycle_start.php")
    suspend fun startCycle(
        @Body request: CycleStartRequest
    ): CycleStartResponse

    /**
     * POST cycle/cycle_end.php
     * Request body: { "user_id": 1, "cycle_id": 1, "period_end_date": "YYYY-MM-DD" }
     */
    @POST("cycle/cycle_end.php")
    suspend fun endCycle(
        @Body request: CycleEndRequest
    ): CycleEndResponse

    /**
     * GET cycle/cycle_history.php?user_id={userId}
     * Returns cycle records ordered newest first.
     */
    @GET("cycle/cycle_history.php")
    suspend fun getCycleHistory(
        @Query("user_id") userId: Int
    ): CycleHistoryResponse

    /**
     * POST cycle/cycle_add_historical.php
     * Adds completed historical period along with associated symptoms.
     */
    @POST("cycle/cycle_add_historical.php")
    suspend fun addHistoricalCycle(
        @Body request: com.simats.enhancedcyclecareai.data.model.CycleAddHistoricalRequest
    ): com.simats.enhancedcyclecareai.data.model.CycleAddHistoricalResponse

    /**
     * POST cycle/cycle_delete.php
     * Safely deletes an individual cycle record for the user.
     */
    @POST("cycle/cycle_delete.php")
    suspend fun deleteCycle(
        @Body request: CycleDeleteRequest
    ): CycleDeleteResponse

    // ─────────────────────────────────────────────────────────────
    // Symptom Tracking
    // ─────────────────────────────────────────────────────────────

    /**
     * POST symptoms/symptom_add.php
     * Request body: { "user_id": 1, "symptom_name": "...", "severity": "...", "symptom_date": "YYYY-MM-DD", "notes": "..." }
     */
    @POST("symptoms/symptom_add.php")
    suspend fun addSymptom(
        @Body request: SymptomAddRequest
    ): SymptomActionResponse

    /**
     * GET symptoms/symptom_history.php?user_id={userId}
     * Returns symptom records ordered newest first.
     */
    @GET("symptoms/symptom_history.php")
    suspend fun getSymptomHistory(
        @Query("user_id") userId: Int
    ): SymptomHistoryResponse

    /**
     * POST symptoms/symptom_delete.php
     * Request body: { "id": 1, "user_id": 1 }
     */
    @POST("symptoms/symptom_delete.php")
    suspend fun deleteSymptom(
        @Body request: SymptomDeleteRequest
    ): SymptomActionResponse

    // ─────────────────────────────────────────────────────────────
    // Lifestyle Tracking
    // ─────────────────────────────────────────────────────────────

    /**
     * POST lifestyle/lifestyle_add.php
     * Creates a new lifestyle record or updates an existing record when id is provided.
     */
    @POST("lifestyle/lifestyle_add.php")
    suspend fun saveLifestyleRecord(
        @Body request: LifestyleAddRequest
    ): LifestyleActionResponse

    /**
     * GET lifestyle/lifestyle_history.php?user_id={userId}
     * Returns lifestyle records ordered newest first.
     */
    @GET("lifestyle/lifestyle_history.php")
    suspend fun getLifestyleHistory(
        @Query("user_id") userId: Int
    ): LifestyleHistoryResponse

    /**
     * POST lifestyle/lifestyle_delete.php
     * Deletes a specific lifestyle record owned by user_id.
     */
    @POST("lifestyle/lifestyle_delete.php")
    suspend fun deleteLifestyleRecord(
        @Body request: LifestyleDeleteRequest
    ): LifestyleActionResponse

    // ─────────────────────────────────────────────────────────────
    // Pattern Analysis (AI / Explainable Rules)
    // ─────────────────────────────────────────────────────────────

    /**
     * GET analysis/pattern_analysis.php?user_id={userId}
     * Returns computed pattern metrics and insight cards.
     */
    @GET("analysis/pattern_analysis.php")
    suspend fun getPatternAnalysis(
        @Query("user_id") userId: Int
    ): PatternAnalysisResponse

    // ─────────────────────────────────────────────────────────────
    // Personalized Guidance & Action Recommendations
    // ─────────────────────────────────────────────────────────────

    /**
     * GET guidance/personalized_recommendations.php?user_id={userId}
     * Returns actionable wellness recommendations tailored to user records.
     */
    @GET("guidance/personalized_recommendations.php")
    suspend fun getPersonalizedRecommendations(
        @Query("user_id") userId: Int
    ): PersonalizedGuidanceResponse

    // ─────────────────────────────────────────────────────────────
    // Progress Monitoring & Health Reports
    // ─────────────────────────────────────────────────────────────

    /**
     * GET reports/health_report.php?user_id={userId}
     * Returns consolidated progress metrics, cycle summary, and observations.
     */
    @GET("reports/health_report.php")
    suspend fun getHealthReport(
        @Query("user_id") userId: Int
    ): HealthReportResponse

    // ─────────────────────────────────────────────────────────────
    // Smart Reminders & Preferences (Batch 15)
    // ─────────────────────────────────────────────────────────────

    /**
     * GET reminders/reminder_preferences.php?user_id={userId}
     * Returns user reminder preferences.
     */
    @GET("reminders/reminder_preferences.php")
    suspend fun getReminderPreferences(
        @Query("user_id") userId: Int
    ): ReminderPreferencesResponse

    /**
     * POST reminders/reminder_preferences.php
     * Upserts user reminder preferences.
     */
    @POST("reminders/reminder_preferences.php")
    suspend fun saveReminderPreferences(
        @Body request: ReminderPreferencesRequest
    ): ReminderPreferencesResponse

    // ─────────────────────────────────────────────────────────────
    // Nutrition & Meal Recommendations (Batch 16)
    // ─────────────────────────────────────────────────────────────

    /**
     * GET nutrition/meals.php?category={category}&search={search}
     */
    @GET("nutrition/meals.php")
    suspend fun getMeals(
        @Query("category") category: String? = null,
        @Query("search") search: String? = null
    ): MealsListResponse

    /**
     * GET nutrition/meal_details.php?meal_id={mealId}&title={title}
     */
    @GET("nutrition/meal_details.php")
    suspend fun getMealDetails(
        @Query("meal_id") mealId: Int? = null,
        @Query("title") title: String? = null
    ): MealDetailsResponse

    /**
     * GET nutrition/alternatives.php?category={category}
     */
    @GET("nutrition/alternatives.php")
    suspend fun getFoodAlternatives(
        @Query("category") category: String? = null
    ): FoodAlternativesResponse

    /**
     * POST nutrition/log_meal.php
     */
    @POST("nutrition/log_meal.php")
    suspend fun logMeal(
        @Body request: LogMealRequest
    ): LogMealResponse

    /**
     * GET nutrition/log_meal.php?user_id={userId}
     */
    @GET("nutrition/log_meal.php")
    suspend fun getMealLogs(
        @Query("user_id") userId: Int
    ): MealHistoryResponse

    /**
     * GET health.php - System & Database Health Check
     */
    @GET("health.php")
    suspend fun checkHealth(): HealthCheckResponse
}
