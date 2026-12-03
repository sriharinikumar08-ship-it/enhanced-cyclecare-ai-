# Enhanced CycleCare AI
## An Android Application for Menstrual Health Monitoring and Disease Risk Pattern Detection

---

## 1. Project Overview
**Enhanced CycleCare AI** is an advanced, privacy-first mobile health companion developed with **Kotlin, Jetpack Compose, Material 3, and a PHP/MySQL backend**. The application empowers users to systematically monitor menstrual cycle regularity, log multidimensional symptoms (flow, cramps, fatigue, mood, headache), track lifestyle habits (sleep, hydration, exercise), receive explainable rule-based pattern insights, access tailored nutrition suggestions, and export clinical summary reports.

---

## 2. Problem Statement
Many individuals experience irregular menstrual rhythms, debilitating cycle-associated symptoms, or early indicators of hormonal imbalances such as PCOS or endometriosis. Traditional calendar trackers provide generic countdowns without explaining underlying patterns or offering actionable, safe guidance. Furthermore, many commercial applications monetize or inappropriately share personal reproductive health data.

---

## 3. Project Objectives
1. Provide a deterministic, calendar-accurate cycle tracking and history management interface.
2. Enable daily logging of physical and emotional symptoms with customizable severity scales.
3. Deliver transparent, explainable rule-based pattern analysis without making unsupported medical diagnoses.
4. Offer personalized wellness recommendations and dietitian-aligned food suggestions tailored to user allergies and preferences.
5. Provide on-device PDF generation of comprehensive health summaries for clinical consultations.
6. Enforce rigorous data privacy: bcrypt password hashing, scoped database operations, no third-party trackers, and full account/data purge capabilities.

---

## 4. System Architecture

```mermaid
graph TD
    User["User Interface (Jetpack Compose)"] --> VM["Android ViewModels"]
    VM --> Repos["Repository Layer"]
    Repos --> Local["Local Storage (SessionManager / SharedPreferences)"]
    Repos --> Retrofit["Retrofit HTTP Client (OkHttp Headers Only)"]
    Retrofit --> Backend["PHP REST APIs (XAMPP / Apache)"]
    Backend --> DB[("MySQL Database (utf8mb4 / InnoDB)")]

    subgraph "Core AI & Domain Engines"
        Engine1["SymptomPatternAnalyzer (Rule-based)"]
        Engine2["RecommendationEngine"]
        Engine3["HealthReportGenerator (PdfDocument)"]
        Engine4["ReminderScheduler (AlarmManager)"]
    end

    VM --> Engine1
    VM --> Engine2
    VM --> Engine3
    VM --> Engine4
```

---

## 5. Android Architecture & Module Structure

The Android codebase is structured according to Modern Android Architecture (MVVM + Repositories):
- **`ui/screens/`**:
  - `onboarding/`: `SplashScreen`, `WelcomeScreen`
  - `auth/`: `LoginScreen`, `RegisterScreen`
  - `profile/`: `HealthProfileScreen`, `DietaryPreferencesScreen`
  - `dashboard/`: `HomeScreen`
  - `tracking/`: `CycleTrackingScreen`, `CycleDetailsScreen`, `SymptomTrackingScreen`, `LifestyleTrackingScreen`
  - `analysis/`: `DataSummaryScreen`, `DataPreprocessingScreen`, `AiHealthAnalysisScreen`, `PatternDetectionScreen`, `PcosRelatedPatternScreen`, `GeneralMenstrualPatternScreen`, `SymptomNutritionAnalysisScreen`
  - `guidance/`: `PersonalizedGuidanceScreen`, `AiAssistantScreen`
  - `nutrition/`: `PersonalizedNutritionScreen`, `PersonalizedMealScreen`, `FoodAlternativesScreen`, `MealDetailsScreen`, `MealFeedbackScreen`, `MealAndNutritionLogScreen`
  - `progress/`: `ProgressDashboardScreen`
  - `reports/`: `HealthReportScreen`
  - `reminders/`: `SmartRemindersScreen`
  - `timeline/`: `HealthTimelineScreen`
  - `screendir/`: `ScreenDirectoryScreen`
- **`data/api/`**: `ApiClient.kt`, `ApiConfig.kt`, `ApiService.kt`
- **`data/model/`**: Strongly typed data models for Authentication, Cycle tracking, Symptoms, Analysis, Guidance, Reports, Reminders, and Nutrition.
- **`data/repository/`**: `AuthRepository`, `CycleRepository`, `SymptomRepository`, `PatternAnalysisRepository`, `GuidanceRepository`, `ReportRepository`, `ReminderRepository`, `NutritionRepository`, `ProfileRepository`.
- **`notifications/`**: `NotificationHelper`, `ReminderScheduler`, `ReminderBroadcastReceiver`, `BootReceiver`.

---

## 6. PHP Backend Architecture & Database

The backend is developed in modular PHP connecting to MySQL using prepared statements (`mysqli`):

| Module | Endpoints | Purpose |
|---|---|---|
| **Auth** | `auth/login.php`, `auth/signup.php`, `auth/forgot_password.php`, `auth/reset_password.php` | Secure user registration, authentication with `password_hash` / `password_verify` |
| **Profile** | `profile/profile_fetch.php`, `profile/profile_add.php`, `profile/profile_edit.php`, `profile/profile_update_details.php`, `profile/account_delete.php` | Profile photo upload, health attributes, and complete account deletion |
| **Cycle** | `cycle/cycle_start.php`, `cycle/cycle_end.php`, `cycle/cycle_history.php` | Start cycle, end cycle, retrieve chronological intervals |
| **Symptoms** | `symptoms/symptom_add.php`, `symptoms/symptom_history.php`, `symptoms/symptom_delete.php` | Log symptoms with severity, fetch history, delete entries |
| **Analysis** | `analysis/pattern_analysis.php` | Compute cycle regularity, interval averages, symptom co-occurrence |
| **Guidance** | `guidance/personalized_recommendations.php` | Return personalized action cards based on user records |
| **Reports** | `reports/health_report.php` | Aggregated report payload for clinical reviews |
| **Reminders** | `reminders/reminder_preferences.php` | User notification preferences sync (GET & POST) |
| **Nutrition** | `nutrition/meals.php`, `nutrition/meal_details.php`, `nutrition/alternatives.php`, `nutrition/log_meal.php` | Meal catalog, recipes, allergen-safe swaps, and user meal logging |

---

## 7. AI & Pattern Analysis: Safety & Ethics Guardrails

### Transparent Rule-Based Analysis vs Machine Learning
1. **Explainable Deterministic Logic**: The application uses verified clinical thresholds (e.g. cycle intervals in 21–35 days, symptom recurrence $\ge 2$ cycles) rather than a "black-box" ML model.
2. **Explicit Medical Disclaimer**: The application explicitly states that it **does NOT diagnose PCOS, endometriosis, or any clinical disorder**.
3. **No Unsubstantiated Percentages**: The app avoids arbitrary probability numbers (such as "85% PCOS risk") and instead presents factual observations (e.g. "Cycle length variability: 9 days across 3 recorded cycles").
4. **Insufficient Data Protection**: When $< 2$ completed cycles exist, the app gracefully explains that more logs are required before calculating rhythm metrics.

---

## 8. Privacy, Data Security & Compliance

- **Password Storage**: Passwords are never stored in plaintext; salted and hashed using bcrypt via `PASSWORD_DEFAULT`.
- **SQL Injection Prevention**: 100% of SQL queries across all 24 backend files use prepared statements with parameter binding.
- **Data Minimization**: `SessionManager` stores only essential identity fields (`id`, `full_name`, `email`, `profile_image`). No tokens, passwords, or health records are kept in plain preferences.
- **Logcat Redaction**: `ApiClient.kt` sets `HttpLoggingInterceptor.Level.HEADERS`. Request and response bodies containing health data or passwords are never logged in Logcat.
- **Right to Erasure (GDPR)**: Users can permanently purge their account and all associated health records through `account_delete.php` using atomic transactions and password re-verification.

---

## 9. Testing & Build Verification Summary

- **Unit Testing**: 24 unit tests across all domain analyzers, scheduling algorithms, and security policies passed cleanly with 0 failures (`testDebugUnitTest`).
- **Kotlin Compilation**: Compiles with 0 errors on Android compileSdk 37 (`compileDebugKotlin`).
- **Packaging**: Debug APK generated successfully at `app/build/outputs/apk/debug/app-debug.apk` (`assembleDebug`).
- **Backend Linting**: 24 out of 24 PHP backend files verified with 0 syntax errors (`php -l`).

---

## 10. Conclusion & Academic Summary
The **Enhanced CycleCare AI** project demonstrates a comprehensive, robust, full-stack mobile health application adhering to strict software engineering standards, medical ethics, accessibility, and modern Android development best practices.

