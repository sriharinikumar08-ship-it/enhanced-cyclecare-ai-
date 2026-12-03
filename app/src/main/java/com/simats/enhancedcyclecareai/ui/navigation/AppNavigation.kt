package com.simats.enhancedcyclecareai.ui.navigation
import com.simats.enhancedcyclecareai.ui.theme.CardSurface

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.simats.enhancedcyclecareai.ui.screens.analysis.AiHealthAnalysisScreen
import com.simats.enhancedcyclecareai.ui.screens.tracking.cycle.CycleTrackingScreen
import com.simats.enhancedcyclecareai.ui.screens.tracking.cycle.CycleDetailsScreen
import com.simats.enhancedcyclecareai.ui.screens.profile.DietaryPreferencesScreen
import com.simats.enhancedcyclecareai.ui.screens.dashboard.HomeScreen
import com.simats.enhancedcyclecareai.ui.screens.tracking.lifestyle.LifestyleTrackingScreen
import com.simats.enhancedcyclecareai.ui.screens.auth.LoginScreen
import com.simats.enhancedcyclecareai.ui.screens.analysis.GeneralMenstrualPatternScreen
import com.simats.enhancedcyclecareai.ui.screens.analysis.PatternDetectionScreen
import com.simats.enhancedcyclecareai.ui.screens.guidance.PersonalizedGuidanceScreen
import com.simats.enhancedcyclecareai.ui.screens.guidance.ExerciseGuidanceScreen
import com.simats.enhancedcyclecareai.ui.screens.nutrition.PersonalizedMealScreen
import com.simats.enhancedcyclecareai.ui.screens.nutrition.PersonalizedNutritionScreen
import com.simats.enhancedcyclecareai.ui.screens.analysis.PcosRelatedPatternScreen
import com.simats.enhancedcyclecareai.ui.screens.analysis.DataPreprocessingScreen
import com.simats.enhancedcyclecareai.ui.screens.profile.HealthProfileScreen
import com.simats.enhancedcyclecareai.ui.screens.auth.RegisterScreen
import com.simats.enhancedcyclecareai.ui.screens.onboarding.SplashScreen
import com.simats.enhancedcyclecareai.ui.screens.onboarding.SplashUiState
import com.simats.enhancedcyclecareai.ui.screens.onboarding.SplashViewModel
import com.simats.enhancedcyclecareai.ui.screens.analysis.DataSummaryScreen
import com.simats.enhancedcyclecareai.ui.screens.tracking.symptoms.SymptomTrackingScreen
import com.simats.enhancedcyclecareai.ui.screens.tracking.symptoms.RecordedSymptomsScreen
import com.simats.enhancedcyclecareai.ui.screens.tracking.lifestyle.RecordedLifestyleScreen
import com.simats.enhancedcyclecareai.ui.screens.profile.RecordedDietaryScreen
import com.simats.enhancedcyclecareai.ui.screens.onboarding.WelcomeScreen
import com.simats.enhancedcyclecareai.ui.screens.nutrition.FoodAlternativesScreen
import com.simats.enhancedcyclecareai.ui.screendir.ScreenDirectoryScreen
import com.simats.enhancedcyclecareai.ui.screens.nutrition.MealDetailsScreen
import com.simats.enhancedcyclecareai.ui.screens.nutrition.MealFeedbackScreen
import com.simats.enhancedcyclecareai.ui.screens.nutrition.MealAndNutritionLogScreen
import com.simats.enhancedcyclecareai.ui.screens.timeline.HealthTimelineScreen
import com.simats.enhancedcyclecareai.ui.screens.analysis.SymptomNutritionAnalysisScreen
import com.simats.enhancedcyclecareai.ui.screens.progress.ProgressDashboardScreen
import com.simats.enhancedcyclecareai.ui.screens.reports.HealthReportScreen
import com.simats.enhancedcyclecareai.ui.screens.guidance.AiAssistantScreen
import com.simats.enhancedcyclecareai.ui.screens.reminders.SmartRemindersScreen
import com.simats.enhancedcyclecareai.ui.screens.settings.SettingsScreen
import com.simats.enhancedcyclecareai.ui.screens.sync.BackupSyncScreen
import com.simats.enhancedcyclecareai.ui.screens.settings.PrivacySecurityScreen
import com.simats.enhancedcyclecareai.ui.screens.health.EmergencyHealthScreen
import com.simats.enhancedcyclecareai.ui.screens.support.HelpSupportScreen
import com.simats.enhancedcyclecareai.ui.screens.support.MedicalDisclaimerScreen
import com.simats.enhancedcyclecareai.ui.screens.support.AboutAppScreen
import com.simats.enhancedcyclecareai.data.session.SessionManager
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.width
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.launch

sealed interface NavDestination {
    data object Splash : NavDestination
    data object Welcome : NavDestination
    data object Register : NavDestination
    data object Login : NavDestination
    data object HealthProfile : NavDestination
    data object DietaryPreferences : NavDestination
    data object Home : NavDestination
    data object CycleTracking : NavDestination
    data object CycleDetails : NavDestination
    data object SymptomTracking : NavDestination
    data object SymptomDetails : NavDestination
    data object LifestyleTracking : NavDestination
    data object LifestyleDetails : NavDestination
    data object DietaryDetails : NavDestination
    data object DataSummary : NavDestination
    data object DataPreprocessing : NavDestination
    data object AiHealthAnalysis : NavDestination
    data object PatternDetection : NavDestination
    data object PcosRelatedPattern : NavDestination
    data object GeneralMenstrualPattern : NavDestination
    data object PersonalizedGuidance : NavDestination
    data object ExerciseGuidance : NavDestination
    data object YogaAndBreathing : NavDestination
    data object PersonalizedNutrition : NavDestination
    data object PersonalizedMeal : NavDestination
    data object FoodAlternatives : NavDestination
    data object MealDetails : NavDestination
    data object MealFeedback : NavDestination
    data object MealAndNutritionLog : NavDestination
    data object HealthTimeline : NavDestination
    data object SymptomNutritionAnalysis : NavDestination
    data object ProgressDashboard : NavDestination
    data object HealthReport : NavDestination
    data object SmartReminders : NavDestination
    data object AiAssistant : NavDestination
    data object Settings : NavDestination
    data object BackupSync : NavDestination
    data object PrivacySecurity : NavDestination
    data object EmergencyHealth : NavDestination
    data object HelpSupport : NavDestination
    data object MedicalDisclaimer : NavDestination
    data object AboutApp : NavDestination
    data object ScreenDirectory : NavDestination
}

private fun NavDestination.toSaveKey(): String = this::class.simpleName ?: "Home"

private fun destinationFromKey(key: String): NavDestination = when (key) {
    "Splash" -> NavDestination.Splash
    "Welcome" -> NavDestination.Welcome
    "Register" -> NavDestination.Register
    "Login" -> NavDestination.Login
    "HealthProfile" -> NavDestination.HealthProfile
    "DietaryPreferences" -> NavDestination.DietaryPreferences
    "Home" -> NavDestination.Home
    "CycleTracking" -> NavDestination.CycleTracking
    "CycleDetails" -> NavDestination.CycleDetails
    "SymptomTracking" -> NavDestination.SymptomTracking
    "SymptomDetails" -> NavDestination.SymptomDetails
    "LifestyleTracking" -> NavDestination.LifestyleTracking
    "LifestyleDetails" -> NavDestination.LifestyleDetails
    "DietaryDetails" -> NavDestination.DietaryDetails
    "DataSummary" -> NavDestination.DataSummary
    "DataPreprocessing" -> NavDestination.DataPreprocessing
    "AiHealthAnalysis" -> NavDestination.AiHealthAnalysis
    "PatternDetection" -> NavDestination.PatternDetection
    "PcosRelatedPattern" -> NavDestination.PcosRelatedPattern
    "GeneralMenstrualPattern" -> NavDestination.GeneralMenstrualPattern
    "PersonalizedGuidance" -> NavDestination.PersonalizedGuidance
    "ExerciseGuidance" -> NavDestination.ExerciseGuidance
    "YogaAndBreathing" -> NavDestination.YogaAndBreathing
    "PersonalizedNutrition" -> NavDestination.PersonalizedNutrition
    "PersonalizedMeal" -> NavDestination.PersonalizedMeal
    "FoodAlternatives" -> NavDestination.FoodAlternatives
    "MealDetails" -> NavDestination.MealDetails
    "MealFeedback" -> NavDestination.MealFeedback
    "MealAndNutritionLog" -> NavDestination.MealAndNutritionLog
    "HealthTimeline" -> NavDestination.HealthTimeline
    "SymptomNutritionAnalysis" -> NavDestination.SymptomNutritionAnalysis
    "ProgressDashboard" -> NavDestination.ProgressDashboard
    "HealthReport" -> NavDestination.HealthReport
    "SmartReminders" -> NavDestination.SmartReminders
    "AiAssistant" -> NavDestination.AiAssistant
    "Settings" -> NavDestination.Settings
    "BackupSync" -> NavDestination.BackupSync
    "PrivacySecurity" -> NavDestination.PrivacySecurity
    "EmergencyHealth" -> NavDestination.EmergencyHealth
    "HelpSupport" -> NavDestination.HelpSupport
    "MedicalDisclaimer" -> NavDestination.MedicalDisclaimer
    "AboutApp" -> NavDestination.AboutApp
    "ScreenDirectory" -> NavDestination.ScreenDirectory
    else -> NavDestination.Home
}

@Composable
fun AppNavigation(
    splashViewModel: SplashViewModel = viewModel()
) {
    val splashState by splashViewModel.uiState.collectAsState()
    var currentDestination by rememberSaveable(
        stateSaver = Saver<NavDestination, String>(
            save = { it.toSaveKey() },
            restore = { destinationFromKey(it) }
        )
    ) { mutableStateOf(NavDestination.Splash) }
    val navHistory = rememberSaveable(
        saver = listSaver(
            save = { list -> list.map { it.toSaveKey() } },
            restore = { saved ->
                androidx.compose.runtime.mutableStateListOf<NavDestination>().apply {
                    addAll(saved.map(::destinationFromKey))
                }
            }
        )
    ) { mutableStateListOf<NavDestination>() }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showChangePasswordDialog by remember { mutableStateOf(false) }
    var yogaInitialFocusTab by rememberSaveable { mutableStateOf("YOGA") }
    var pendingExerciseFocus by rememberSaveable { mutableStateOf<String?>(null) }
    val pendingNotificationLink by com.simats.enhancedcyclecareai.notifications.NotificationDeepLinkRouter.pendingLink.collectAsState()

    val isUserAuthenticated = currentDestination !in setOf(
        NavDestination.Splash,
        NavDestination.Welcome,
        NavDestination.Register,
        NavDestination.Login
    )

    fun navigateTo(destination: NavDestination) {
        pendingExerciseFocus = null
        if (currentDestination != destination) {
            navHistory.add(currentDestination)
            currentDestination = destination
        }
    }

    fun navigateToRoute(routeKey: String, focus: String? = null) {
        val target = destinationFromKey(routeKey)
        if (target == NavDestination.ExerciseGuidance) {
            pendingExerciseFocus = focus
        } else {
            pendingExerciseFocus = null
        }
        if (drawerState.isOpen) {
            scope.launch { drawerState.close() }
        }
        if (currentDestination != target) {
            if (navHistory.isEmpty() && currentDestination != NavDestination.Home) {
                navHistory.add(NavDestination.Home)
            }
            navHistory.add(currentDestination)
            currentDestination = target
        }
    }

    fun navigateBack() {
        if (navHistory.isNotEmpty()) {
            currentDestination = navHistory.removeAt(navHistory.lastIndex)
        } else if (isUserAuthenticated && currentDestination != NavDestination.Home) {
            currentDestination = NavDestination.Home
        } else if (!isUserAuthenticated && currentDestination != NavDestination.Welcome) {
            currentDestination = NavDestination.Welcome
        } else {
            (context as? android.app.Activity)?.finish()
        }
    }

    BackHandler(enabled = true) {
        if (drawerState.isOpen) {
            scope.launch { drawerState.close() }
        } else if (isUserAuthenticated) {
            if (currentDestination == NavDestination.Home) {
                (context as? android.app.Activity)?.finish()
            } else if (navHistory.isNotEmpty()) {
                currentDestination = navHistory.removeAt(navHistory.lastIndex)
            } else {
                currentDestination = NavDestination.Home
            }
        } else {
            if (navHistory.isNotEmpty()) {
                currentDestination = navHistory.removeAt(navHistory.lastIndex)
            } else if (currentDestination != NavDestination.Welcome && currentDestination != NavDestination.Splash) {
                currentDestination = NavDestination.Welcome
            } else if (currentDestination == NavDestination.Welcome) {
                (context as? android.app.Activity)?.finish()
            }
        }
    }

    if (splashState is SplashUiState.Completed && currentDestination == NavDestination.Splash) {
        currentDestination = if (SessionManager.getInstance(context).isLoggedIn()) {
            NavDestination.Home
        } else {
            NavDestination.Welcome
        }
    }

    LaunchedEffect(currentDestination, pendingNotificationLink) {
        val deepLink = pendingNotificationLink ?: return@LaunchedEffect
        if (currentDestination != NavDestination.Splash && SessionManager.getInstance(context).isLoggedIn()) {
            com.simats.enhancedcyclecareai.notifications.NotificationDeepLinkRouter.consume()
            navigateToRoute(deepLink.route, deepLink.focus)
        }
    }

    val handleTab: (String) -> Unit = { tab ->
        if (drawerState.isOpen) {
            scope.launch { drawerState.close() }
        }
        val target = when (tab) {
            "Home" -> NavDestination.Home
            "Track" -> NavDestination.CycleTracking
            "Insights" -> NavDestination.DataSummary
            "Nutrition" -> NavDestination.PersonalizedNutrition
            "Progress" -> NavDestination.ProgressDashboard
            else -> currentDestination
        }
        if (target != currentDestination) {
            if (target == NavDestination.Home) {
                navHistory.clear()
                currentDestination = NavDestination.Home
            } else {
                val rootDestinations = setOf(
                    NavDestination.Home,
                    NavDestination.CycleTracking,
                    NavDestination.DataSummary,
                    NavDestination.PersonalizedNutrition,
                    NavDestination.ProgressDashboard
                )
                navHistory.removeAll { it in rootDestinations }
                navHistory.add(NavDestination.Home)
                currentDestination = target
            }
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = isUserAuthenticated,
        drawerContent = {
            if (isUserAuthenticated) {
                ModalDrawerSheet(
                    drawerContainerColor = CardSurface,
                    drawerTonalElevation = 0.dp,
                    modifier = Modifier.width(320.dp)
                ) {
                    AppDrawerContent(
                        currentDestination = currentDestination,
                        onNavigate = { destination ->
                            scope.launch { drawerState.close() }
                            if (destination == NavDestination.Home) {
                                navHistory.clear()
                                currentDestination = NavDestination.Home
                            } else {
                                navigateTo(destination)
                            }
                        },
                        onLogoutClick = {
                            showLogoutDialog = true
                        },
                        onUpdatePasswordClick = {
                            scope.launch { drawerState.close() }
                            showChangePasswordDialog = true
                        }
                    )
                }
            }
        }
    ) {
        if (showLogoutDialog) {
            LogoutConfirmationDialog(
                onConfirmLogout = {
                    showLogoutDialog = false
                    scope.launch { drawerState.close() }
                    SessionManager.getInstance(context).logout()
                    navHistory.clear()
                    currentDestination = NavDestination.Login
                },
                onDismiss = {
                    showLogoutDialog = false
                }
            )
        }

        if (showChangePasswordDialog) {
            com.simats.enhancedcyclecareai.ui.screens.settings.ChangePasswordDialog(
                onDismiss = {
                    showChangePasswordDialog = false
                }
            )
        }

        Crossfade(
            targetState = currentDestination,
            animationSpec = tween(durationMillis = 150),
            label = "ScreenTransition"
        ) { destination ->
        when (destination) {
            NavDestination.Splash -> {
                SplashScreen()
            }
            NavDestination.Welcome -> {
                WelcomeScreen(
                    onGetStartedClick = {
                        navigateTo(NavDestination.Register)
                    },
                    onLoginClick = {
                        navigateTo(NavDestination.Login)
                    }
                )
            }
            NavDestination.Register -> {
                RegisterScreen(
                    onNavigateBack = {
                        navigateBack()
                    },
                    onNavigateToHome = {
                        navHistory.clear()
                        currentDestination = NavDestination.HealthProfile
                    },
                    onNavigateToLogin = {
                        navigateTo(NavDestination.Login)
                    }
                )
            }
            NavDestination.Login -> {
                LoginScreen(
                    onNavigateBack = {
                        navigateBack()
                    },
                    onNavigateToHome = {
                        navHistory.clear()
                        currentDestination = NavDestination.Home
                    },
                    onNavigateToHealthProfile = {
                        navHistory.clear()
                        currentDestination = NavDestination.HealthProfile
                    },
                    onNavigateToRegister = {
                        navigateTo(NavDestination.Register)
                    }
                )
            }
            NavDestination.HealthProfile -> {
                HealthProfileScreen(
                    onNavigateBack = {
                        navigateBack()
                    },
                    onNavigateNext = {
                        navigateTo(NavDestination.DietaryPreferences)
                    },
                    onNavigateToScreenDirectory = {
                        if (com.simats.enhancedcyclecareai.BuildConfig.DEBUG) {
                            navigateTo(NavDestination.ScreenDirectory)
                        }
                    }
                )
            }
            NavDestination.DietaryPreferences -> {
                DietaryPreferencesScreen(
                    onNavigateBack = {
                        navigateBack()
                    },
                    onNavigateHome = {
                        navHistory.clear()
                        currentDestination = NavDestination.Home
                    },
                    onNavigateTab = handleTab
                )
            }
            NavDestination.Home -> {
                HomeScreen(
                    onNavigateBack = {
                        (context as? android.app.Activity)?.finish()
                    },
                    onOpenDrawer = {
                        scope.launch { drawerState.open() }
                    },
                    onNavigateToScreenDirectory = {
                        if (com.simats.enhancedcyclecareai.BuildConfig.DEBUG) {
                            navigateTo(NavDestination.ScreenDirectory)
                        }
                    },
                    onNavigateToCycleTracking = {
                        navigateTo(NavDestination.CycleTracking)
                    },
                    onNavigateToSymptomTracking = {
                        navigateTo(NavDestination.SymptomTracking)
                    },
                    onNavigateToLifestyleTracking = {
                        navigateTo(NavDestination.LifestyleTracking)
                    },
                    onNavigateToNutrition = {
                        navigateTo(NavDestination.PersonalizedNutrition)
                    },
                    onNavigateToExerciseGuidance = {
                        navigateTo(NavDestination.ExerciseGuidance)
                    },
                    onNavigateToGuidance = {
                        navigateTo(NavDestination.PersonalizedGuidance)
                    },
                    onNavigateToHealthProfile = {
                        navigateTo(NavDestination.HealthProfile)
                    },
                    onNavigateToInsights = {
                        navigateTo(NavDestination.DataSummary)
                    },
                    onNavigateToTimeline = {
                        navigateTo(NavDestination.HealthTimeline)
                    },
                    onNavigateToAiAssistant = {
                        navigateTo(NavDestination.AiAssistant)
                    },
                    onNavigateToReminders = {
                        navigateTo(NavDestination.SmartReminders)
                    },
                    onNavigateToProgress = {
                        navigateTo(NavDestination.ProgressDashboard)
                    },
                    onNavigateToMealDetails = {
                        navigateTo(NavDestination.MealDetails)
                    },
                    onNavigateToPersonalizedMeal = {
                        navigateTo(NavDestination.PersonalizedMeal)
                    },
                    onNavigateTab = handleTab
                )
            }
            NavDestination.CycleTracking -> {
                CycleTrackingScreen(
                    onNavigateBack = {
                        navigateBack()
                    },
                    onNavigateTab = handleTab,
                    onNavigateToCycleDetails = {
                        navigateTo(NavDestination.CycleDetails)
                    },
                    onNavigateToScreenDirectory = {
                        if (com.simats.enhancedcyclecareai.BuildConfig.DEBUG) {
                            navigateTo(NavDestination.ScreenDirectory)
                        }
                    }
                )
            }
            NavDestination.CycleDetails -> {
                CycleDetailsScreen(
                    onNavigateBack = {
                        navigateBack()
                    },
                    onNavigateTab = handleTab,
                    onNavigateToCycleTracking = {
                        navigateTo(NavDestination.CycleTracking)
                    }
                )
            }
            NavDestination.SymptomTracking -> {
                SymptomTrackingScreen(
                    onNavigateBack = {
                        navigateBack()
                    },
                    onNavigateTab = handleTab
                )
            }
            NavDestination.LifestyleTracking -> {
                LifestyleTrackingScreen(
                    onNavigateBack = {
                        navigateBack()
                    },
                    onNavigateTab = handleTab,
                    onNavigateToLifestyleDetails = {
                        navigateTo(NavDestination.LifestyleDetails)
                    }
                )
            }
            NavDestination.DataSummary -> {
                DataSummaryScreen(
                    onNavigateBack = {
                        navigateBack()
                    },
                    onNavigateTab = handleTab,
                    onNavigateToPreprocessing = {
                        navigateTo(NavDestination.PersonalizedGuidance)
                    },
                    onNavigateToGuidance = {
                        navigateTo(NavDestination.PersonalizedGuidance)
                    },
                    onNavigateToSymptomNutrition = {
                        navigateTo(NavDestination.SymptomNutritionAnalysis)
                    },
                    onNavigateToCycleTracking = {
                        navigateTo(NavDestination.CycleTracking)
                    },
                    onNavigateToCycleDetails = {
                        navigateTo(NavDestination.CycleDetails)
                    },
                    onNavigateToSymptomTracking = {
                        navigateTo(NavDestination.SymptomTracking)
                    },
                    onNavigateToSymptomDetails = {
                        navigateTo(NavDestination.SymptomDetails)
                    },
                    onNavigateToLifestyleTracking = {
                        navigateTo(NavDestination.LifestyleTracking)
                    },
                    onNavigateToLifestyleDetails = {
                        navigateTo(NavDestination.LifestyleDetails)
                    },
                    onNavigateToDietaryPreferences = {
                        navigateTo(NavDestination.DietaryPreferences)
                    },
                    onNavigateToDietaryDetails = {
                        navigateTo(NavDestination.DietaryDetails)
                    }
                )
            }
            NavDestination.SymptomDetails -> {
                RecordedSymptomsScreen(
                    onNavigateBack = {
                        navigateBack()
                    },
                    onNavigateToEdit = {
                        navigateTo(NavDestination.SymptomTracking)
                    },
                    onNavigateTab = handleTab
                )
            }
            NavDestination.LifestyleDetails -> {
                RecordedLifestyleScreen(
                    onNavigateBack = {
                        navigateBack()
                    },
                    onNavigateToEdit = {
                        navigateTo(NavDestination.LifestyleTracking)
                    },
                    onNavigateTab = handleTab
                )
            }
            NavDestination.DietaryDetails -> {
                RecordedDietaryScreen(
                    onNavigateBack = {
                        navigateBack()
                    },
                    onNavigateToEdit = {
                        navigateTo(NavDestination.DietaryPreferences)
                    },
                    onNavigateTab = handleTab
                )
            }
            NavDestination.DataPreprocessing -> {
                DataPreprocessingScreen(
                    onNavigateBack = {
                        navigateBack()
                    },
                    onNavigateTab = handleTab,
                    onNavigateToAiHealthAnalysis = {
                        navigateTo(NavDestination.AiHealthAnalysis)
                    }
                )
            }
            NavDestination.AiHealthAnalysis -> {
                AiHealthAnalysisScreen(
                    onNavigateBack = {
                        navigateBack()
                    },
                    onNavigateTab = handleTab,
                    onNavigateToPatternDetection = {
                        navigateTo(NavDestination.PatternDetection)
                    }
                )
            }
            NavDestination.PatternDetection -> {
                PatternDetectionScreen(
                    onNavigateBack = {
                        navigateBack()
                    },
                    onNavigateTab = handleTab,
                    onNavigateToPcos = {
                        navigateTo(NavDestination.PcosRelatedPattern)
                    },
                    onNavigateToGeneralMenstrualPattern = {
                        navigateTo(NavDestination.GeneralMenstrualPattern)
                    },
                    onNavigateToGuidance = {
                        navigateTo(NavDestination.PersonalizedGuidance)
                    }
                )
            }
            NavDestination.PcosRelatedPattern -> {
                PcosRelatedPatternScreen(
                    onNavigateBack = {
                        navigateBack()
                    },
                    onNavigateTab = handleTab
                )
            }
            NavDestination.GeneralMenstrualPattern -> {
                GeneralMenstrualPatternScreen(
                    onNavigateBack = {
                        navigateBack()
                    },
                    onNavigateToGuidance = {
                        navigateTo(NavDestination.PersonalizedGuidance)
                    },
                    onNavigateTab = handleTab
                )
            }
            NavDestination.PersonalizedGuidance -> {
                PersonalizedGuidanceScreen(
                    onNavigateBack = {
                        navigateBack()
                    },
                    onNavigateToCycleTracker = {
                        navigateTo(NavDestination.CycleTracking)
                    },
                    onNavigateToSymptomTracker = {
                        navigateTo(NavDestination.SymptomTracking)
                    },
                    onNavigateToLifestyleTracker = {
                        navigateTo(NavDestination.LifestyleTracking)
                    },
                    onNavigateToNutrition = {
                        navigateTo(NavDestination.PersonalizedNutrition)
                    },
                    onNavigateToExerciseGuidance = {
                        navigateTo(NavDestination.ExerciseGuidance)
                    },
                    onNavigateToYogaBreathing = { initialTab ->
                        yogaInitialFocusTab = initialTab
                        navigateTo(NavDestination.YogaAndBreathing)
                    },
                    onNavigateToProgress = {
                        navigateTo(NavDestination.ProgressDashboard)
                    },
                    onNavigateToMealDetails = {
                        navigateTo(NavDestination.MealDetails)
                    },
                    onNavigateToAiAssistant = {
                        navigateTo(NavDestination.AiAssistant)
                    },
                    onNavigateTab = handleTab
                )
            }
            NavDestination.ExerciseGuidance -> {
                ExerciseGuidanceScreen(
                    initialFocus = pendingExerciseFocus,
                    onNavigateBack = {
                        navigateBack()
                    },
                    onNavigateTab = handleTab,
                    onNavigateToLogMovement = {
                        navigateTo(NavDestination.LifestyleTracking)
                    },
                    onNavigateToAiAssistant = {
                        navigateTo(NavDestination.AiAssistant)
                    }
                )
            }
            NavDestination.YogaAndBreathing -> {
                ExerciseGuidanceScreen(
                    initialFocus = yogaInitialFocusTab,
                    onNavigateBack = {
                        navigateBack()
                    },
                    onNavigateTab = handleTab,
                    onNavigateToLogMovement = {
                        navigateTo(NavDestination.LifestyleTracking)
                    },
                    onNavigateToAiAssistant = {
                        navigateTo(NavDestination.AiAssistant)
                    }
                )
            }
            NavDestination.PersonalizedNutrition -> {
                PersonalizedNutritionScreen(
                    onNavigateBack = {
                        navigateBack()
                    },
                    onNavigateTab = handleTab,
                    onNavigateToMeals = {
                        navigateTo(NavDestination.PersonalizedMeal)
                    },
                    onNavigateToMealDetails = {
                        navigateTo(NavDestination.MealDetails)
                    },
                    onNavigateToAlternatives = {
                        navigateTo(NavDestination.FoodAlternatives)
                    },
                    onNavigateToMealLog = {
                        navigateTo(NavDestination.MealAndNutritionLog)
                    }
                )
            }
            NavDestination.PersonalizedMeal -> {
                PersonalizedMealScreen(
                    onNavigateBack = {
                        navigateBack()
                    },
                    onNavigateTab = handleTab,
                    onNavigateToMealDetails = {
                        navigateTo(NavDestination.MealDetails)
                    },
                    onNavigateToAlternatives = {
                        navigateTo(NavDestination.FoodAlternatives)
                    },
                    onNavigateOpenLog = {
                        navigateTo(NavDestination.MealAndNutritionLog)
                    }
                )
            }
            NavDestination.FoodAlternatives -> {
                FoodAlternativesScreen(
                    onNavigateBack = {
                        navigateBack()
                    },
                    onNavigateTab = handleTab,
                    onNavigateToMealDetails = {
                        navigateTo(NavDestination.MealDetails)
                    }
                )
            }
            NavDestination.MealDetails -> {
                MealDetailsScreen(
                    onNavigateBack = {
                        navigateBack()
                    },
                    onNavigateReplaceMeal = {
                        navigateTo(NavDestination.FoodAlternatives)
                    },
                    onNavigateToMealFeedback = {
                        navigateTo(NavDestination.MealFeedback)
                    },
                    onNavigateToAiAssistant = {
                        navigateTo(NavDestination.AiAssistant)
                    },
                    onNavigateTab = handleTab
                )
            }
            NavDestination.MealFeedback -> {
                MealFeedbackScreen(
                    onNavigateBack = {
                        navigateBack()
                    },
                    onNavigateTab = handleTab
                )
            }
            NavDestination.MealAndNutritionLog -> {
                MealAndNutritionLogScreen(
                    onNavigateBack = {
                        navigateBack()
                    },
                    onNavigateTab = handleTab
                )
            }
            NavDestination.HealthTimeline -> {
                HealthTimelineScreen(
                    onNavigateBack = {
                        navigateBack()
                    },
                    onNavigateTab = handleTab
                )
            }
            NavDestination.SymptomNutritionAnalysis -> {
                SymptomNutritionAnalysisScreen(
                    onNavigateBack = {
                        navigateBack()
                    },
                    onNavigateTab = handleTab
                )
            }
            NavDestination.ProgressDashboard -> {
                ProgressDashboardScreen(
                    onNavigateBack = {
                        navigateBack()
                    },
                    onNavigateTab = handleTab,
                    onNavigateToHealthReport = {
                        navigateTo(NavDestination.HealthReport)
                    },
                    onNavigateToCycleDetails = {
                        navigateTo(NavDestination.CycleDetails)
                    }
                )
            }
            NavDestination.HealthReport -> {
                HealthReportScreen(
                    onNavigateBack = {
                        navigateBack()
                    },
                    onNavigateTab = handleTab
                )
            }
            NavDestination.AiAssistant -> {
                AiAssistantScreen(
                    onNavigateBack = {
                        navigateBack()
                    },
                    onNavigateTab = handleTab
                )
            }
            NavDestination.SmartReminders -> {
                SmartRemindersScreen(
                    onNavigateBack = {
                        navigateBack()
                    },
                    onNavigateTab = handleTab,
                    onNavigateRoute = { route, focus ->
                        navigateToRoute(route, focus)
                    }
                )
            }
            NavDestination.Settings -> {
                SettingsScreen(
                    onNavigateBack = {
                        navigateBack()
                    },
                    onNavigateTab = handleTab,
                    onNavigateToPrivacy = {
                        navigateTo(NavDestination.PrivacySecurity)
                    },
                    onNavigateToAbout = {
                        navigateTo(NavDestination.AboutApp)
                    },
                    onNavigateToScreenDirectory = {
                        if (com.simats.enhancedcyclecareai.BuildConfig.DEBUG) {
                            navigateTo(NavDestination.ScreenDirectory)
                        }
                    }
                )
            }
            NavDestination.BackupSync -> {
                BackupSyncScreen(
                    onNavigateBack = {
                        navigateBack()
                    }
                )
            }
            NavDestination.PrivacySecurity -> {
                PrivacySecurityScreen(
                    onNavigateBack = {
                        navigateBack()
                    }
                )
            }
            NavDestination.EmergencyHealth -> {
                EmergencyHealthScreen(
                    onNavigateBack = {
                        navigateBack()
                    }
                )
            }
            NavDestination.HelpSupport -> {
                HelpSupportScreen(
                    onNavigateBack = {
                        navigateBack()
                    }
                )
            }
            NavDestination.MedicalDisclaimer -> {
                MedicalDisclaimerScreen(
                    onNavigateBack = {
                        navigateBack()
                    }
                )
            }
            NavDestination.AboutApp -> {
                AboutAppScreen(
                    onNavigateBack = {
                        navigateBack()
                    }
                )
            }
            NavDestination.ScreenDirectory -> {
                if (com.simats.enhancedcyclecareai.BuildConfig.DEBUG) {
                    ScreenDirectoryScreen(
                        onNavigateBack = {
                            navigateBack()
                        },
                        onNavigateToScreen = { key ->
                            val target = when (key) {
                                "Splash" -> NavDestination.Splash
                                "Welcome" -> NavDestination.Welcome
                                "Register" -> NavDestination.Register
                                "Login" -> NavDestination.Login
                                "HealthProfile" -> NavDestination.HealthProfile
                                "DietaryPreferences" -> NavDestination.DietaryPreferences
                                "Home" -> NavDestination.Home
                                "CycleTracking" -> NavDestination.CycleTracking
                                "CycleDetails" -> NavDestination.CycleDetails
                                "SymptomTracking" -> NavDestination.SymptomTracking
                                "SymptomDetails" -> NavDestination.SymptomDetails
                                "LifestyleTracking" -> NavDestination.LifestyleTracking
                                "LifestyleDetails" -> NavDestination.LifestyleDetails
                                "DietaryDetails" -> NavDestination.DietaryDetails
                                "DataSummary" -> NavDestination.DataSummary
                                "DataPreprocessing" -> NavDestination.DataPreprocessing
                                "AiHealthAnalysis" -> NavDestination.AiHealthAnalysis
                                "PatternDetection" -> NavDestination.PatternDetection
                                "PcosRelatedPattern" -> NavDestination.PcosRelatedPattern
                                "GeneralMenstrualPattern" -> NavDestination.GeneralMenstrualPattern
                                "PersonalizedGuidance" -> NavDestination.PersonalizedGuidance
                                "ExerciseGuidance" -> NavDestination.ExerciseGuidance
                                "YogaAndBreathing" -> NavDestination.YogaAndBreathing
                                "PersonalizedMeal" -> NavDestination.PersonalizedMeal
                                "FoodAlternatives" -> NavDestination.FoodAlternatives
                                "MealDetails" -> NavDestination.MealDetails
                                "MealFeedback" -> NavDestination.MealFeedback
                                "MealAndNutritionLog" -> NavDestination.MealAndNutritionLog
                                "HealthTimeline" -> NavDestination.HealthTimeline
                                "SymptomNutritionAnalysis" -> NavDestination.SymptomNutritionAnalysis
                                "ProgressDashboard" -> NavDestination.ProgressDashboard
                                "HealthReport" -> NavDestination.HealthReport
                                "SmartReminders" -> NavDestination.SmartReminders
                                "AiAssistant" -> NavDestination.AiAssistant
                                "Settings" -> NavDestination.Settings
                                "BackupSync" -> NavDestination.BackupSync
                                "PrivacySecurity" -> NavDestination.PrivacySecurity
                                "EmergencyHealth" -> NavDestination.EmergencyHealth
                                "HelpSupport" -> NavDestination.HelpSupport
                                "MedicalDisclaimer" -> NavDestination.MedicalDisclaimer
                                "AboutApp" -> NavDestination.AboutApp
                                else -> NavDestination.Home
                            }
                            navigateTo(target)
                        },
                        onNavigateTab = handleTab
                    )
                } else {
                    androidx.compose.runtime.LaunchedEffect(Unit) {
                        currentDestination = NavDestination.Home
                    }
                }
            }
        }
    }
}
}
