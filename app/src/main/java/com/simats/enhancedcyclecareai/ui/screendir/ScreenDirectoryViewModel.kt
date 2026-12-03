package com.simats.enhancedcyclecareai.ui.screendir

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.enhancedcyclecareai.R
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface ScreenDirectoryUiEvent {
    data class NavigateToScreen(val destinationKey: String) : ScreenDirectoryUiEvent
    data object NavigateBack : ScreenDirectoryUiEvent
    data class ShowToast(val message: String) : ScreenDirectoryUiEvent
}

data class ScreenItem(
    val id: String,
    val title: String,
    val description: String,
    val category: String,
    val iconRes: Int,
    val destinationKey: String
)

data class ScreenDirectoryUiState(
    val subtitle: String = "APP DIRECTORY",
    val title: String = "App Screens",
    val introText: String = "Explore screens built across onboarding, tracking, supportive care, and settings.",
    val screens: List<ScreenItem> = listOf(
        // Onboarding & Auth
        ScreenItem("splash", "Splash Screen", "Initial app loading animation", "Onboarding & Auth", R.drawable.ic_sparkles, "Splash"),
        ScreenItem("welcome", "Welcome Screen", "Introduction & get started actions", "Onboarding & Auth", R.drawable.ic_person, "Welcome"),
        ScreenItem("register", "Register Screen", "User account creation", "Onboarding & Auth", R.drawable.ic_mail, "Register"),
        ScreenItem("login", "Login Screen", "User sign in flow", "Onboarding & Auth", R.drawable.ic_eye, "Login"),
        ScreenItem("health_profile", "Health Profile", "User health background setup", "Onboarding & Auth", R.drawable.ic_doctor, "HealthProfile"),
        ScreenItem("dietary_prefs", "Dietary Preferences", "Food and diet choices", "Onboarding & Auth", R.drawable.ic_leaf, "DietaryPreferences"),

        // Core Dashboard & Tracking
        ScreenItem("home", "Home Dashboard", "Main overview, cycle day, and quick actions", "Core Tracking", R.drawable.ic_home_tab, "Home"),
        ScreenItem("cycle_tracking", "Cycle Tracking", "Calendar and period logging", "Core Tracking", R.drawable.ic_calendar, "CycleTracking"),
        ScreenItem("cycle_details", "Cycle Details", "Detailed cycle summary and analytics", "Core Tracking", R.drawable.ic_droplet, "CycleDetails"),
        ScreenItem("symptom_tracking", "Symptom Tracking", "Log cramps, mood, fatigue, headache", "Core Tracking", R.drawable.ic_symptoms, "SymptomTracking"),
        ScreenItem("symptom_details", "Recorded Symptoms", "Detailed history of recorded symptoms", "Core Tracking", R.drawable.ic_symptoms, "SymptomDetails"),
        ScreenItem("lifestyle_tracking", "Lifestyle Tracking", "Sleep, water, exercise tracking", "Core Tracking", R.drawable.ic_lifestyle, "LifestyleTracking"),
        ScreenItem("lifestyle_details", "Recorded Lifestyle", "Detailed view of daily lifestyle rhythm", "Core Tracking", R.drawable.ic_lifestyle, "LifestyleDetails"),
        ScreenItem("dietary_details", "Recorded Dietary Profile", "Detailed dietary and cuisine preferences", "Core Tracking", R.drawable.ic_leaf, "DietaryDetails"),
        ScreenItem("health_timeline", "Health Timeline", "Unified cycle, symptom, lifestyle, and meal history", "Core Tracking", R.drawable.ic_timeline, "HealthTimeline"),
        ScreenItem("progress_dashboard", "Progress Dashboard", "Weekly check-ins, meal adherence, and checklist", "Core Tracking", R.drawable.ic_progress_tab, "ProgressDashboard"),

        // Insights & Supportive Care
        ScreenItem("data_summary", "Data Summary", "Plain-language summary of recorded entries", "Insights & AI", R.drawable.ic_database, "DataSummary"),
        ScreenItem("symptom_nutrition_analysis", "Symptom & Nutrition Analytics", "Observations across symptoms and meals", "Insights & AI", R.drawable.ic_symptoms, "SymptomNutritionAnalysis"),
        ScreenItem("ai_assistant", "AI Assistant", "Interactive health chat and Q&A", "Insights & AI", R.drawable.ic_sparkles, "AiAssistant"),

        // Personalized Guidance & Nutrition
        ScreenItem("personalized_guidance", "Personalized Guidance", "Tailored supportive care recommendations", "Personalized Care", R.drawable.ic_doctor, "PersonalizedGuidance"),
        ScreenItem("exercise_guidance", "PCOS Physical Activity", "Walking, exercises, yoga, breathing, timer & rest days", "Personalized Care", R.drawable.ic_lifestyle, "ExerciseGuidance"),
        ScreenItem("yoga_breathing", "Yoga & Breathing (Physical Activity)", "Opens Yoga & Breathing inside PCOS Physical Activity", "Personalized Care", R.drawable.ic_sparkles, "YogaAndBreathing"),
        ScreenItem("personalized_nutrition", "Personalized Nutrition", "Dietary guidance and food groups", "Personalized Care", R.drawable.ic_leaf, "PersonalizedNutrition"),
        ScreenItem("personalized_meal", "Personalized Meal", "Picked meals for your day", "Personalized Care", R.drawable.ic_bowl, "PersonalizedMeal"),
        ScreenItem("food_alternatives", "Food Alternatives", "Ingredient swaps and allergy safety", "Personalized Care", R.drawable.ic_check, "FoodAlternatives"),
        ScreenItem("meal_details", "Meal Details", "Recipe ingredients, preparation, and substitutions", "Personalized Care", R.drawable.ic_bowl, "MealDetails"),
        ScreenItem("meal_feedback", "Meal Feedback", "Review and log your meal choices", "Personalized Care", R.drawable.ic_clock, "MealFeedback"),
        ScreenItem("meal_and_nutrition_log", "Meal & Nutrition Log", "History, logs, and nutrition activity", "Personalized Care", R.drawable.ic_database, "MealAndNutritionLog"),
        ScreenItem("health_report", "Health Report", "Comprehensive patient health export and summary", "Personalized Care", R.drawable.ic_clipboard_info, "HealthReport"),
        ScreenItem("smart_reminders", "Smart Reminders", "Cycle alerts, symptom tracking, and wellness check-in", "Personalized Care", R.drawable.ic_bell, "SmartReminders"),
        ScreenItem("settings_screen", "Settings", "Appearance, notification toggles, and data preferences", "Settings & Drawer", R.drawable.ic_sliders, "Settings"),
        ScreenItem("backup_sync", "Cycle Data Backup & Sync", "Cloud sync and remote database status", "Settings & Drawer", R.drawable.ic_refresh, "BackupSync"),
        ScreenItem("privacy_security", "Privacy & Security", "Data encryption, HIPAA compliance, and clear cache", "Settings & Drawer", R.drawable.ic_privacy_eye, "PrivacySecurity"),
        ScreenItem("emergency_health", "Emergency Health Information", "Acute menorrhagia protocol and emergency contacts", "Settings & Drawer", R.drawable.ic_clock_alert, "EmergencyHealth"),
        ScreenItem("help_support", "Help & Support", "FAQs, troubleshooting, and medical team contact", "Settings & Drawer", R.drawable.ic_doctor, "HelpSupport"),
        ScreenItem("medical_disclaimer", "Medical Disclaimer", "Clinical advisory and non-diagnostic disclaimer", "Settings & Drawer", R.drawable.ic_clipboard_info, "MedicalDisclaimer"),
        ScreenItem("about_app", "About CycleCare AI", "App version, research team, and specifications", "Settings & Drawer", R.drawable.ic_splash_logo, "AboutApp")
    ),
    val selectedCategory: String = "All"
)

class ScreenDirectoryViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(ScreenDirectoryUiState())
    val uiState: StateFlow<ScreenDirectoryUiState> = _uiState.asStateFlow()

    private val _selectedTab = MutableStateFlow("Home")
    val selectedTab: StateFlow<String> = _selectedTab.asStateFlow()

    private val _uiEvent = MutableSharedFlow<ScreenDirectoryUiEvent>()
    val uiEvent: SharedFlow<ScreenDirectoryUiEvent> = _uiEvent.asSharedFlow()

    fun onBackClicked() {
        viewModelScope.launch {
            _uiEvent.emit(ScreenDirectoryUiEvent.NavigateBack)
        }
    }

    fun onCategorySelected(category: String) {
        _uiState.value = _uiState.value.copy(selectedCategory = category)
    }

    fun onScreenSelected(destinationKey: String, screenTitle: String) {
        viewModelScope.launch {
            _uiEvent.emit(ScreenDirectoryUiEvent.ShowToast("Opening $screenTitle..."))
            _uiEvent.emit(ScreenDirectoryUiEvent.NavigateToScreen(destinationKey))
        }
    }

    fun onTabSelected(tab: String) {
        _selectedTab.value = tab
    }
}
