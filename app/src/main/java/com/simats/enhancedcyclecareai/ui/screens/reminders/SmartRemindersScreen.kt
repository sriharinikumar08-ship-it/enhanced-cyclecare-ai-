package com.simats.enhancedcyclecareai.ui.screens.reminders

import android.Manifest
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.viewmodel.compose.viewModel
import com.simats.enhancedcyclecareai.R
import com.simats.enhancedcyclecareai.data.model.ActivityReminderFocus
import com.simats.enhancedcyclecareai.data.model.EstimatedPeriodPrediction
import com.simats.enhancedcyclecareai.data.model.MealReminderSlot
import com.simats.enhancedcyclecareai.data.model.ReminderCategory
import com.simats.enhancedcyclecareai.data.model.ReminderItemConfig
import com.simats.enhancedcyclecareai.data.model.ReminderType
import com.simats.enhancedcyclecareai.notifications.NotificationHelper
import com.simats.enhancedcyclecareai.ui.components.AppBottomNavigationBar
import com.simats.enhancedcyclecareai.ui.theme.AppThemeState
import com.simats.enhancedcyclecareai.ui.theme.CardSurface
import com.simats.enhancedcyclecareai.ui.theme.FieldBorder
import com.simats.enhancedcyclecareai.ui.theme.PrimaryPurple
import com.simats.enhancedcyclecareai.ui.theme.SplashBackground
import com.simats.enhancedcyclecareai.ui.theme.TitleDark

private sealed interface ReminderPickerTarget {
    data class Item(val config: ReminderItemConfig) : ReminderPickerTarget
    data class MealSlot(val slot: MealReminderSlot, val hour: Int, val minute: Int) : ReminderPickerTarget
    data class ActivitySlot(val focus: ActivityReminderFocus, val hour: Int, val minute: Int) : ReminderPickerTarget
}

@Composable
fun SmartRemindersScreen(
    modifier: Modifier = Modifier,
    viewModel: SmartRemindersViewModel = viewModel(),
    onNavigateBack: () -> Unit = {},
    onNavigateTab: (String) -> Unit = {},
    onNavigateRoute: (route: String, focus: String?) -> Unit = { _, _ -> }
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val uiState by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()

    var pickerTarget by remember { mutableStateOf<ReminderPickerTarget?>(null) }
    var hasPermission by remember {
        mutableStateOf(NotificationHelper.hasNotificationPermission(context))
    }

    // Refresh permission state when returning from system notification settings
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasPermission = NotificationHelper.hasNotificationPermission(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasPermission = NotificationHelper.hasNotificationPermission(context) || isGranted
        val msg = if (isGranted) {
            "Notification permission granted!"
        } else {
            "Permission not granted. You can enable notifications in App Settings."
        }
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is SmartRemindersEvent.ShowToast -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }
                is SmartRemindersEvent.RequestNotificationPermission -> {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        NotificationHelper.openNotificationSettings(context)
                    }
                }
                is SmartRemindersEvent.NavigateBack -> onNavigateBack()
            }
        }
    }

    val screenBg = if (AppThemeState.isDarkMode) SplashBackground else Color.White
    val babyPinkBg = reminderBabyPinkHighlight()
    val secondarySurface = reminderSoftGreySurface()
    val bodyColor = reminderReadableBodyGrey()
    val config = uiState.config

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(screenBg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 68.dp)
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, FieldBorder, RoundedCornerShape(12.dp))
                        .background(CardSurface)
                        .clickable { viewModel.onBackClicked() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_arrow_back),
                        contentDescription = "Back",
                        tint = TitleDark,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "SMART CARE • NOTIFICATIONS",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PrimaryPurple,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "Your Smart Reminders",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = TitleDark
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Personalized reminders to help you maintain your menstrual health and daily wellness routine.",
                fontSize = 13.sp,
                color = bodyColor,
                lineHeight = 19.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Baby-pink status summary banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(babyPinkBg)
                    .border(1.dp, Color(0xFFF3C6DB), RoundedCornerShape(16.dp))
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${uiState.activeReminderCount} of ${uiState.totalReminderCount} reminders active",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TitleDark
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        val accountLabel = if (uiState.userName.isNotBlank()) {
                            "Saved to ${uiState.userName}'s account · Local time"
                        } else {
                            "Saved to your account · Local time"
                        }
                        Text(
                            text = accountLabel,
                            fontSize = 11.sp,
                            color = bodyColor
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(PrimaryPurple)
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "Auto-saved",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Notification Permission Banner if disabled
            if (!hasPermission) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFFFF4E5))
                        .border(1.dp, Color(0xFFFFD8A8), RoundedCornerShape(16.dp))
                        .padding(14.dp)
                ) {
                    Column {
                        Text(
                            text = "Notification Permission Needed",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color(0xFF7A4100)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Notifications are currently disabled on this device. Enable them so scheduled cycle, meal, activity, and hydration alerts can reach you.",
                            fontSize = 12.sp,
                            color = Color(0xFF7A4100),
                            lineHeight = 17.sp
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        NotificationHelper.openNotificationSettings(context)
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Enable Notifications", fontSize = 12.sp, color = Color.White)
                            }
                            OutlinedButton(
                                onClick = { NotificationHelper.openNotificationSettings(context) },
                                border = BorderStroke(1.dp, PrimaryPurple),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("App Settings", fontSize = 12.sp, color = PrimaryPurple)
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(18.dp))
            }

            // ── Group 1: Menstrual Health ─────────────────────────────
            ReminderGroupHeader(
                title = ReminderCategory.MENSTRUAL_HEALTH.title,
                subtitle = ReminderCategory.MENSTRUAL_HEALTH.subtitle
            )
            Spacer(modifier = Modifier.height(10.dp))

            val periodItem = config.itemFor(ReminderType.PERIOD_TRACKING)
            SmartReminderCard(
                item = periodItem,
                iconRes = iconForReminder(ReminderType.PERIOD_TRACKING),
                onToggle = { viewModel.toggleReminder(ReminderType.PERIOD_TRACKING, it) },
                onEditSchedule = { pickerTarget = ReminderPickerTarget.Item(periodItem) },
                onTestNotification = { viewModel.sendTestNotification(ReminderType.PERIOD_TRACKING) },
                secondaryActionLabel = "Open Cycle Tracking →",
                onSecondaryAction = { onNavigateRoute("CycleTracking", null) }
            )

            Spacer(modifier = Modifier.height(12.dp))

            val upcomingItem = config.itemFor(ReminderType.UPCOMING_PERIOD)
            val canToggleUpcoming = uiState.periodPrediction is EstimatedPeriodPrediction.PredictionAvailable
            SmartReminderCard(
                item = upcomingItem,
                iconRes = iconForReminder(ReminderType.UPCOMING_PERIOD),
                badgeLabel = "Estimate",
                canToggle = canToggleUpcoming,
                onToggle = { viewModel.toggleReminder(ReminderType.UPCOMING_PERIOD, it) },
                onEditSchedule = { pickerTarget = ReminderPickerTarget.Item(upcomingItem) },
                onTestNotification = {
                    val pred = uiState.periodPrediction as? EstimatedPeriodPrediction.PredictionAvailable
                    val msg = if (pred != null) {
                        "Your next cycle is estimated around ${pred.estimatedNextStartDate} (estimate only based on your cycle history)."
                    } else {
                        NotificationHelper.defaultMessageFor(ReminderType.UPCOMING_PERIOD)
                    }
                    viewModel.sendTestNotification(
                        type = ReminderType.UPCOMING_PERIOD,
                        customTitle = "Upcoming Period Notice (Estimate)",
                        customMessage = msg
                    )
                },
                secondaryActionLabel = "Open Cycle Calendar →",
                onSecondaryAction = { onNavigateRoute("CycleTracking", null) },
                extraContent = { UpcomingPredictionDetails(uiState.periodPrediction) }
            )

            Spacer(modifier = Modifier.height(12.dp))

            val symptomItem = config.itemFor(ReminderType.SYMPTOM_LOGGING)
            SmartReminderCard(
                item = symptomItem,
                iconRes = iconForReminder(ReminderType.SYMPTOM_LOGGING),
                onToggle = { viewModel.toggleReminder(ReminderType.SYMPTOM_LOGGING, it) },
                onEditSchedule = { pickerTarget = ReminderPickerTarget.Item(symptomItem) },
                onTestNotification = { viewModel.sendTestNotification(ReminderType.SYMPTOM_LOGGING) },
                secondaryActionLabel = "Open Symptom Check-in →",
                onSecondaryAction = { onNavigateRoute("SymptomTracking", null) }
            )

            Spacer(modifier = Modifier.height(22.dp))

            // ── Group 2: Daily Wellness ───────────────────────────────
            ReminderGroupHeader(
                title = ReminderCategory.DAILY_WELLNESS.title,
                subtitle = ReminderCategory.DAILY_WELLNESS.subtitle
            )
            Spacer(modifier = Modifier.height(10.dp))

            val wellnessItem = config.itemFor(ReminderType.DAILY_WELLNESS)
            SmartReminderCard(
                item = wellnessItem,
                iconRes = iconForReminder(ReminderType.DAILY_WELLNESS),
                onToggle = { viewModel.toggleReminder(ReminderType.DAILY_WELLNESS, it) },
                onEditSchedule = { pickerTarget = ReminderPickerTarget.Item(wellnessItem) },
                onTestNotification = { viewModel.sendTestNotification(ReminderType.DAILY_WELLNESS) },
                secondaryActionLabel = "Open Lifestyle Tracking →",
                onSecondaryAction = { onNavigateRoute("LifestyleTracking", null) }
            )

            Spacer(modifier = Modifier.height(12.dp))

            val hydrationItem = config.itemFor(ReminderType.HYDRATION)
            SmartReminderCard(
                item = hydrationItem,
                iconRes = iconForReminder(ReminderType.HYDRATION),
                onToggle = { viewModel.toggleReminder(ReminderType.HYDRATION, it) },
                onEditSchedule = { pickerTarget = ReminderPickerTarget.Item(hydrationItem) },
                onTestNotification = { viewModel.sendTestNotification(ReminderType.HYDRATION) },
                secondaryActionLabel = "Log Hydration →",
                onSecondaryAction = { onNavigateRoute("LifestyleTracking", null) }
            )

            Spacer(modifier = Modifier.height(12.dp))

            val sleepItem = config.itemFor(ReminderType.SLEEP_SCHEDULE)
            SmartReminderCard(
                item = sleepItem,
                iconRes = iconForReminder(ReminderType.SLEEP_SCHEDULE),
                badgeLabel = "Optional",
                timeLabelOverride = "Bedtime · ${formatTime12h(sleepItem.hour, sleepItem.minute)}",
                onToggle = { viewModel.toggleReminder(ReminderType.SLEEP_SCHEDULE, it) },
                onEditSchedule = { pickerTarget = ReminderPickerTarget.Item(sleepItem) },
                onTestNotification = { viewModel.sendTestNotification(ReminderType.SLEEP_SCHEDULE) },
                secondaryActionLabel = "Log Sleep Routine →",
                onSecondaryAction = { onNavigateRoute("LifestyleTracking", null) }
            )

            Spacer(modifier = Modifier.height(22.dp))

            // ── Group 3: PCOS Care ────────────────────────────────────
            ReminderGroupHeader(
                title = ReminderCategory.PCOS_CARE.title,
                subtitle = ReminderCategory.PCOS_CARE.subtitle
            )
            Spacer(modifier = Modifier.height(10.dp))

            val activityItem = config.itemFor(ReminderType.PCOS_PHYSICAL_ACTIVITY)
            SmartReminderCard(
                item = activityItem,
                iconRes = iconForReminder(ReminderType.PCOS_PHYSICAL_ACTIVITY),
                timeLabelOverride = if (config.useSeparateActivityTimes) {
                    "Per-activity times"
                } else {
                    formatTime12h(activityItem.hour, activityItem.minute)
                },
                onToggle = { viewModel.toggleReminder(ReminderType.PCOS_PHYSICAL_ACTIVITY, it) },
                onEditSchedule = { pickerTarget = ReminderPickerTarget.Item(activityItem) },
                onTestNotification = {
                    val selectedSummary = config.activityFocusSchedules
                        .filter { it.enabled }
                        .joinToString(", ") { it.focus.label }
                        .ifBlank { "Walking, PCOS exercises, yoga & breathing" }
                    viewModel.sendTestNotification(
                        type = ReminderType.PCOS_PHYSICAL_ACTIVITY,
                        customMessage = "Time for your gentle movement routine ($selectedSummary)."
                    )
                },
                secondaryActionLabel = "Open PCOS Physical Activity →",
                onSecondaryAction = { onNavigateRoute("ExerciseGuidance", "TODAY") },
                extraContent = {
                    PcosActivityReminderExtras(
                        activitySchedules = config.activityFocusSchedules,
                        useSeparateTimes = config.useSeparateActivityTimes,
                        onToggleFocus = { focus, enabled -> viewModel.toggleActivityFocus(focus, enabled) },
                        onToggleSeparateTimes = { viewModel.toggleUseSeparateActivityTimes(it) },
                        onEditFocusTime = { focus, h, m ->
                            pickerTarget = ReminderPickerTarget.ActivitySlot(focus, h, m)
                        }
                    )
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            val mealItem = config.itemFor(ReminderType.NUTRITION_MEAL)
            val enabledMealsCount = config.mealSchedules.count { it.enabled }
            SmartReminderCard(
                item = mealItem,
                iconRes = iconForReminder(ReminderType.NUTRITION_MEAL),
                timeLabelOverride = "$enabledMealsCount meal times set",
                onToggle = { viewModel.toggleReminder(ReminderType.NUTRITION_MEAL, it) },
                onEditSchedule = { pickerTarget = ReminderPickerTarget.Item(mealItem) },
                onTestNotification = {
                    val firstEnabledMeal = config.mealSchedules.firstOrNull { it.enabled }
                    val slot = firstEnabledMeal?.slot ?: MealReminderSlot.BREAKFAST
                    viewModel.sendTestNotification(
                        type = ReminderType.NUTRITION_MEAL,
                        customTitle = "${slot.label} Nutrition Reminder",
                        customMessage = "Tap to open your Meal Planner for ${slot.label.lowercase()} ideas.",
                        targetRoute = slot.targetRoute,
                        notificationId = slot.requestCode
                    )
                },
                extraContent = {
                    MealReminderExtras(
                        mealSchedules = config.mealSchedules,
                        parentEnabled = mealItem.enabled,
                        onToggleMeal = { slot, enabled -> viewModel.toggleMealSlot(slot, enabled) },
                        onEditMealTime = { slot, h, m ->
                            pickerTarget = ReminderPickerTarget.MealSlot(slot, h, m)
                        },
                        onOpenNutritionCare = { onNavigateRoute("PersonalizedNutrition", null) },
                        onOpenMealPlanner = { onNavigateRoute("PersonalizedMeal", null) }
                    )
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            val stressItem = config.itemFor(ReminderType.STRESS_RELIEF)
            SmartReminderCard(
                item = stressItem,
                iconRes = iconForReminder(ReminderType.STRESS_RELIEF),
                onToggle = { viewModel.toggleReminder(ReminderType.STRESS_RELIEF, it) },
                onEditSchedule = { pickerTarget = ReminderPickerTarget.Item(stressItem) },
                onTestNotification = { viewModel.sendTestNotification(ReminderType.STRESS_RELIEF) },
                secondaryActionLabel = "Open Breathing & Relaxation →",
                onSecondaryAction = { onNavigateRoute("ExerciseGuidance", "BREATHING") }
            )

            Spacer(modifier = Modifier.height(22.dp))

            // ── Group 4: Health Progress ──────────────────────────────
            ReminderGroupHeader(
                title = ReminderCategory.HEALTH_PROGRESS.title,
                subtitle = ReminderCategory.HEALTH_PROGRESS.subtitle
            )
            Spacer(modifier = Modifier.height(10.dp))

            val weeklyItem = config.itemFor(ReminderType.WEEKLY_PROGRESS)
            SmartReminderCard(
                item = weeklyItem,
                iconRes = iconForReminder(ReminderType.WEEKLY_PROGRESS),
                onToggle = { viewModel.toggleReminder(ReminderType.WEEKLY_PROGRESS, it) },
                onEditSchedule = { pickerTarget = ReminderPickerTarget.Item(weeklyItem) },
                onTestNotification = { viewModel.sendTestNotification(ReminderType.WEEKLY_PROGRESS) },
                extraContent = {
                    WeeklyProgressExtras(
                        onOpenAiInsights = { onNavigateRoute("DataSummary", null) },
                        onOpenHistory = { onNavigateRoute("HealthTimeline", null) },
                        onOpenProgressDashboard = { onNavigateRoute("ProgressDashboard", null) }
                    )
                }
            )

            uiState.statusMessage?.let { status ->
                Spacer(modifier = Modifier.height(14.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(secondarySurface)
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = status,
                        fontSize = 12.sp,
                        color = bodyColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Save & Sync Button
            Button(
                onClick = { viewModel.savePreferences() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                enabled = !uiState.isLoading,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple),
                shape = RoundedCornerShape(14.dp)
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = "Save & Sync Reminder Settings",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))
        }

        AppBottomNavigationBar(
            selectedTab = "Home",
            onTabSelected = onNavigateTab,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }

    when (val target = pickerTarget) {
        is ReminderPickerTarget.Item -> {
            ScheduleCustomizationDialog(
                title = target.config.type.screenTitle,
                reminderType = target.config.type,
                initialHour = target.config.hour,
                initialMinute = target.config.minute,
                initialFrequency = target.config.frequency,
                initialSelectedDays = target.config.selectedDaysOfWeek,
                initialWeeklyDay = target.config.weeklyDayOfWeek,
                showFrequencyControls = true,
                onDismiss = { pickerTarget = null },
                onConfirm = { hour, minute, frequency, selectedDays, weeklyDay ->
                    viewModel.updateReminderSchedule(
                        type = target.config.type,
                        hour = hour,
                        minute = minute,
                        frequency = frequency,
                        selectedDaysOfWeek = selectedDays,
                        weeklyDayOfWeek = weeklyDay
                    )
                    pickerTarget = null
                }
            )
        }
        is ReminderPickerTarget.MealSlot -> {
            val parentFreq = config.itemFor(ReminderType.NUTRITION_MEAL)
            ScheduleCustomizationDialog(
                title = "${target.slot.label} Reminder Time",
                reminderType = ReminderType.NUTRITION_MEAL,
                initialHour = target.hour,
                initialMinute = target.minute,
                initialFrequency = parentFreq.frequency,
                initialSelectedDays = parentFreq.selectedDaysOfWeek,
                initialWeeklyDay = parentFreq.weeklyDayOfWeek,
                showFrequencyControls = false,
                onDismiss = { pickerTarget = null },
                onConfirm = { hour, minute, _, _, _ ->
                    viewModel.updateMealSlotTime(target.slot, hour, minute)
                    pickerTarget = null
                }
            )
        }
        is ReminderPickerTarget.ActivitySlot -> {
            val parentFreq = config.itemFor(ReminderType.PCOS_PHYSICAL_ACTIVITY)
            ScheduleCustomizationDialog(
                title = "${target.focus.label} Reminder Time",
                reminderType = ReminderType.PCOS_PHYSICAL_ACTIVITY,
                initialHour = target.hour,
                initialMinute = target.minute,
                initialFrequency = parentFreq.frequency,
                initialSelectedDays = parentFreq.selectedDaysOfWeek,
                initialWeeklyDay = parentFreq.weeklyDayOfWeek,
                showFrequencyControls = false,
                onDismiss = { pickerTarget = null },
                onConfirm = { hour, minute, _, _, _ ->
                    viewModel.updateActivityFocusTime(target.focus, hour, minute)
                    pickerTarget = null
                }
            )
        }
        null -> Unit
    }
}
