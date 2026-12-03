package com.simats.enhancedcyclecareai.ui.screens.reminders

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simats.enhancedcyclecareai.R
import com.simats.enhancedcyclecareai.data.model.ActivityFocusScheduleConfig
import com.simats.enhancedcyclecareai.data.model.ActivityReminderFocus
import com.simats.enhancedcyclecareai.data.model.EstimatedPeriodPrediction
import com.simats.enhancedcyclecareai.data.model.MealReminderSlot
import com.simats.enhancedcyclecareai.data.model.MealSlotScheduleConfig
import com.simats.enhancedcyclecareai.data.model.ReminderFrequency
import com.simats.enhancedcyclecareai.data.model.ReminderItemConfig
import com.simats.enhancedcyclecareai.data.model.ReminderType
import com.simats.enhancedcyclecareai.notifications.ReminderScheduler
import com.simats.enhancedcyclecareai.ui.theme.AppThemeState
import com.simats.enhancedcyclecareai.ui.theme.CardSurface
import com.simats.enhancedcyclecareai.ui.theme.FieldBorder
import com.simats.enhancedcyclecareai.ui.theme.PrimaryPurple
import com.simats.enhancedcyclecareai.ui.theme.SubtitleMuted
import com.simats.enhancedcyclecareai.ui.theme.TitleDark
import java.util.Calendar

internal fun formatTime12h(hour24: Int, minute: Int): String {
    val h = hour24.coerceIn(0, 23)
    val m = minute.coerceIn(0, 59)
    val period = if (h >= 12) "PM" else "AM"
    val displayHour = when {
        h == 0 -> 12
        h > 12 -> h - 12
        else -> h
    }
    return "$displayHour:${m.toString().padStart(2, '0')} $period"
}

private val weekdayShortLabels = listOf(
    Calendar.MONDAY to "Mon",
    Calendar.TUESDAY to "Tue",
    Calendar.WEDNESDAY to "Wed",
    Calendar.THURSDAY to "Thu",
    Calendar.FRIDAY to "Fri",
    Calendar.SATURDAY to "Sat",
    Calendar.SUNDAY to "Sun"
)

internal fun formatFrequencySummary(item: ReminderItemConfig): String {
    return when (item.frequency) {
        ReminderFrequency.DAILY -> "Daily"
        ReminderFrequency.ONE_TIME -> "One-time"
        ReminderFrequency.WEEKLY -> {
            val dayName = weekdayShortLabels.firstOrNull { it.first == item.weeklyDayOfWeek }?.second ?: "Sun"
            "Weekly · $dayName"
        }
        ReminderFrequency.SELECTED_DAYS -> {
            val days = item.selectedDaysOfWeek
            if (days.size >= 7) {
                "Daily"
            } else {
                val labels = weekdayShortLabels
                    .filter { it.first in days }
                    .joinToString(", ") { it.second }
                labels.ifBlank { "Selected days" }
            }
        }
    }
}

internal fun iconForReminder(type: ReminderType): Int = when (type) {
    ReminderType.PERIOD_TRACKING -> R.drawable.ic_calendar
    ReminderType.UPCOMING_PERIOD -> R.drawable.ic_clock_alert
    ReminderType.SYMPTOM_LOGGING -> R.drawable.ic_symptoms
    ReminderType.DAILY_WELLNESS -> R.drawable.ic_lifestyle
    ReminderType.HYDRATION -> R.drawable.ic_water_drop
    ReminderType.SLEEP_SCHEDULE -> R.drawable.ic_clock
    ReminderType.PCOS_PHYSICAL_ACTIVITY -> R.drawable.ic_sparkles
    ReminderType.NUTRITION_MEAL -> R.drawable.ic_bowl
    ReminderType.STRESS_RELIEF -> R.drawable.ic_heart_privacy
    ReminderType.WEEKLY_PROGRESS -> R.drawable.ic_progress_tab
}

@Composable
internal fun reminderSoftGreySurface(): Color {
    return if (AppThemeState.isDarkMode) CardSurface else Color(0xFFF5F4F7)
}

@Composable
internal fun reminderBabyPinkHighlight(): Color {
    return if (AppThemeState.isDarkMode) Color(0xFF33212D) else Color(0xFFFFF0F6)
}

@Composable
internal fun reminderReadableBodyGrey(): Color {
    return if (AppThemeState.isDarkMode) SubtitleMuted else Color(0xFF53484E)
}

@Composable
fun ReminderGroupHeader(
    title: String,
    subtitle: String
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(width = 4.dp, height = 20.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(PrimaryPurple)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TitleDark
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = subtitle,
            fontSize = 12.sp,
            color = reminderReadableBodyGrey(),
            modifier = Modifier.padding(start = 12.dp)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SmartReminderCard(
    item: ReminderItemConfig,
    iconRes: Int,
    onToggle: (Boolean) -> Unit,
    onEditSchedule: () -> Unit,
    onTestNotification: () -> Unit,
    badgeLabel: String? = null,
    secondaryActionLabel: String? = null,
    onSecondaryAction: (() -> Unit)? = null,
    timeLabelOverride: String? = null,
    canToggle: Boolean = true,
    extraContent: (@Composable () -> Unit)? = null
) {
    val babyPinkBg = reminderBabyPinkHighlight()
    val secondarySurface = reminderSoftGreySurface()
    val bodyColor = reminderReadableBodyGrey()
    val cardBg = if (item.enabled && canToggle) CardSurface else secondarySurface

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(cardBg)
            .border(
                width = 1.dp,
                color = if (item.enabled && canToggle) Color(0xFFF3C6DB) else FieldBorder,
                shape = RoundedCornerShape(18.dp)
            )
            .padding(14.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (item.enabled && canToggle) babyPinkBg else FieldBorder.copy(alpha = 0.45f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = iconRes),
                        contentDescription = item.type.screenTitle,
                        tint = if (item.enabled && canToggle) PrimaryPurple else bodyColor,
                        modifier = Modifier.size(21.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = item.type.screenTitle,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TitleDark,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (!badgeLabel.isNullOrBlank()) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(babyPinkBg)
                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = badgeLabel,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = PrimaryPurple,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = item.type.shortDescription,
                        fontSize = 12.sp,
                        color = bodyColor,
                        lineHeight = 17.sp
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Switch(
                    checked = item.enabled && canToggle,
                    enabled = canToggle,
                    onCheckedChange = onToggle,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = PrimaryPurple,
                        uncheckedThumbColor = Color.White,
                        uncheckedTrackColor = Color(0xFFD0C9CE),
                        disabledCheckedTrackColor = PrimaryPurple.copy(alpha = 0.4f),
                        disabledUncheckedTrackColor = Color(0xFFDCD6DA)
                    )
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Time & Frequency customization strip
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                // Time Pill
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(babyPinkBg)
                        .border(1.dp, Color(0xFFF2C2D8), RoundedCornerShape(10.dp))
                        .clickable { onEditSchedule() }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_clock),
                        contentDescription = "Set time",
                        tint = PrimaryPurple,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = timeLabelOverride ?: formatTime12h(item.hour, item.minute),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PrimaryPurple
                    )
                }

                // Frequency Pill
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(secondarySurface)
                        .border(1.dp, FieldBorder, RoundedCornerShape(10.dp))
                        .clickable { onEditSchedule() }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = formatFrequencySummary(item),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = bodyColor
                    )
                }

                // Test Notification Pill (available when enabled)
                if (item.enabled && canToggle) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.Transparent)
                            .border(1.dp, PrimaryPurple.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                            .clickable { onTestNotification() }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Test Alert",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = PrimaryPurple
                        )
                    }
                }
            }

            if (extraContent != null) {
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = FieldBorder.copy(alpha = 0.7f))
                Spacer(modifier = Modifier.height(10.dp))
                extraContent()
            }

            if (!secondaryActionLabel.isNullOrBlank() && onSecondaryAction != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(babyPinkBg)
                            .clickable { onSecondaryAction() }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = secondaryActionLabel,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = PrimaryPurple
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun UpcomingPredictionDetails(prediction: EstimatedPeriodPrediction) {
    val bodyColor = reminderReadableBodyGrey()
    val babyPinkBg = reminderBabyPinkHighlight()
    when (prediction) {
        is EstimatedPeriodPrediction.PredictionAvailable -> {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(babyPinkBg)
                    .padding(10.dp)
            ) {
                Text(
                    text = "Next Estimated Window: ${prediction.estimatedNextStartDate} (in ~${prediction.daysUntilEstimatedPeriod} days)",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryPurple
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = prediction.disclaimer,
                    fontSize = 11.sp,
                    color = bodyColor,
                    lineHeight = 15.sp
                )
            }
        }
        is EstimatedPeriodPrediction.InsufficientData -> {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(reminderSoftGreySurface())
                    .padding(10.dp)
            ) {
                Text(
                    text = "${prediction.reason} (${prediction.recordedCyclesCount}/2 recorded cycles).",
                    fontSize = 11.sp,
                    color = bodyColor,
                    lineHeight = 15.sp
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PcosActivityReminderExtras(
    activitySchedules: List<ActivityFocusScheduleConfig>,
    useSeparateTimes: Boolean,
    onToggleFocus: (ActivityReminderFocus, Boolean) -> Unit,
    onToggleSeparateTimes: (Boolean) -> Unit,
    onEditFocusTime: (ActivityReminderFocus, Int, Int) -> Unit
) {
    val babyPinkBg = reminderBabyPinkHighlight()
    val secondarySurface = reminderSoftGreySurface()
    val bodyColor = reminderReadableBodyGrey()

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Included Activities:",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = TitleDark
        )
        Spacer(modifier = Modifier.height(6.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            activitySchedules.forEach { cfg ->
                val selected = cfg.enabled
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) PrimaryPurple else secondarySurface)
                        .border(
                            1.dp,
                            if (selected) PrimaryPurple else FieldBorder,
                            RoundedCornerShape(10.dp)
                        )
                        .clickable { onToggleFocus(cfg.focus, !selected) }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (selected) "✓ ${cfg.focus.label}" else cfg.focus.label,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (selected) Color.White else bodyColor
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(secondarySurface)
                .clickable { onToggleSeparateTimes(!useSeparateTimes) }
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Set separate reminder time per activity",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = bodyColor,
                modifier = Modifier.weight(1f)
            )
            Switch(
                checked = useSeparateTimes,
                onCheckedChange = onToggleSeparateTimes,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = PrimaryPurple,
                    uncheckedThumbColor = Color.White,
                    uncheckedTrackColor = Color(0xFFD0C9CE)
                )
            )
        }

        if (useSeparateTimes) {
            Spacer(modifier = Modifier.height(8.dp))
            activitySchedules.filter { it.enabled }.forEach { cfg ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(babyPinkBg.copy(alpha = 0.65f))
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = cfg.focus.label,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TitleDark
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White.copy(alpha = if (AppThemeState.isDarkMode) 0.12f else 1f))
                            .border(1.dp, Color(0xFFF2C2D8), RoundedCornerShape(8.dp))
                            .clickable { onEditFocusTime(cfg.focus, cfg.hour, cfg.minute) }
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = formatTime12h(cfg.hour, cfg.minute),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryPurple
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MealReminderExtras(
    mealSchedules: List<MealSlotScheduleConfig>,
    parentEnabled: Boolean,
    onToggleMeal: (MealReminderSlot, Boolean) -> Unit,
    onEditMealTime: (MealReminderSlot, Int, Int) -> Unit,
    onOpenNutritionCare: () -> Unit,
    onOpenMealPlanner: () -> Unit
) {
    val babyPinkBg = reminderBabyPinkHighlight()
    val secondarySurface = reminderSoftGreySurface()
    val bodyColor = reminderReadableBodyGrey()

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Customize Meal Notification Times:",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = TitleDark
        )
        Spacer(modifier = Modifier.height(6.dp))

        mealSchedules.forEach { meal ->
            val rowActive = parentEnabled && meal.enabled
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (rowActive) babyPinkBg else secondarySurface)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(if (meal.enabled) PrimaryPurple else Color(0xFFD0C9CE))
                        .clickable { onToggleMeal(meal.slot, !meal.enabled) },
                    contentAlignment = Alignment.Center
                ) {
                    if (meal.enabled) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_check),
                            contentDescription = "Enabled",
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = meal.slot.label,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (meal.enabled) TitleDark else bodyColor,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (meal.enabled) CardSurface else secondarySurface)
                        .border(
                            1.dp,
                            if (meal.enabled) Color(0xFFF2C2D8) else FieldBorder,
                            RoundedCornerShape(8.dp)
                        )
                        .clickable { onEditMealTime(meal.slot, meal.hour, meal.minute) }
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = formatTime12h(meal.hour, meal.minute),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (meal.enabled) PrimaryPurple else bodyColor
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(babyPinkBg)
                    .clickable { onOpenNutritionCare() }
                    .padding(horizontal = 11.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "Open Nutrition Care →",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PrimaryPurple
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(babyPinkBg)
                    .clickable { onOpenMealPlanner() }
                    .padding(horizontal = 11.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "Open Meal Planner →",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PrimaryPurple
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WeeklyProgressExtras(
    onOpenAiInsights: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenProgressDashboard: () -> Unit
) {
    val babyPinkBg = reminderBabyPinkHighlight()
    val bodyColor = reminderReadableBodyGrey()

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Weekly review checklist: Cycles · Symptoms · Lifestyle · Nutrition · Physical Activity (supportive self-reflection only).",
            fontSize = 11.sp,
            color = bodyColor,
            lineHeight = 16.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                "AI Insights →" to onOpenAiInsights,
                "Health History →" to onOpenHistory,
                "Progress Dashboard →" to onOpenProgressDashboard
            ).forEach { (label, action) ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(babyPinkBg)
                        .clickable { action() }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = label,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PrimaryPurple
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ScheduleCustomizationDialog(
    title: String,
    reminderType: ReminderType,
    initialHour: Int,
    initialMinute: Int,
    initialFrequency: ReminderFrequency,
    initialSelectedDays: List<Int>,
    initialWeeklyDay: Int,
    showFrequencyControls: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (
        hour: Int,
        minute: Int,
        frequency: ReminderFrequency,
        selectedDays: List<Int>,
        weeklyDay: Int
    ) -> Unit
) {
    var selectedHour24 by remember { mutableIntStateOf(initialHour.coerceIn(0, 23)) }
    var selectedMinute by remember { mutableIntStateOf(initialMinute.coerceIn(0, 59)) }
    var isPm by remember { mutableStateOf(initialHour >= 12) }
    var frequency by remember { mutableStateOf(initialFrequency) }
    var selectedDays by remember { mutableStateOf(initialSelectedDays.toSet()) }
    var weeklyDay by remember { mutableIntStateOf(initialWeeklyDay) }

    val displayHour12 = when {
        selectedHour24 == 0 -> 12
        selectedHour24 > 12 -> selectedHour24 - 12
        else -> selectedHour24
    }

    val isAppropriate = ReminderScheduler.isAppropriateReminderHour(reminderType, selectedHour24)
    val babyPinkBg = reminderBabyPinkHighlight()
    val secondaryBg = reminderSoftGreySurface()
    val bodyColor = reminderReadableBodyGrey()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = if (AppThemeState.isDarkMode) CardSurface else Color.White,
        title = {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = TitleDark
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val presets = if (reminderType == ReminderType.SLEEP_SCHEDULE) {
                    listOf(21 to 30, 22 to 0, 22 to 30, 23 to 0)
                } else {
                    listOf(8 to 0, 12 to 30, 17 to 30, 20 to 0)
                }

                Text(
                    text = "Quick Times",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryPurple
                )
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    presets.forEach { (h, m) ->
                        val active = selectedHour24 == h && selectedMinute == m
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (active) PrimaryPurple else babyPinkBg)
                                .border(
                                    1.dp,
                                    if (active) PrimaryPurple else Color(0xFFF2C2D8),
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable {
                                    selectedHour24 = h
                                    selectedMinute = m
                                    isPm = h >= 12
                                }
                                .padding(horizontal = 9.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = formatTime12h(h, m),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (active) Color.White else PrimaryPurple
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Hour : Minute : AM/PM steppers
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Hour", fontSize = 11.sp, color = bodyColor)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TextButton(onClick = {
                                val next12 = if (displayHour12 == 1) 12 else displayHour12 - 1
                                selectedHour24 = if (isPm) {
                                    if (next12 == 12) 12 else next12 + 12
                                } else {
                                    if (next12 == 12) 0 else next12
                                }
                            }) { Text("-", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = PrimaryPurple) }
                            Text(
                                text = displayHour12.toString().padStart(2, '0'),
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = TitleDark
                            )
                            TextButton(onClick = {
                                val next12 = if (displayHour12 == 12) 1 else displayHour12 + 1
                                selectedHour24 = if (isPm) {
                                    if (next12 == 12) 12 else next12 + 12
                                } else {
                                    if (next12 == 12) 0 else next12
                                }
                            }) { Text("+", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = PrimaryPurple) }
                        }
                    }

                    Text(":", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TitleDark)

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Min", fontSize = 11.sp, color = bodyColor)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TextButton(onClick = {
                                selectedMinute = if (selectedMinute == 0) 55 else selectedMinute - 5
                            }) { Text("-", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = PrimaryPurple) }
                            Text(
                                text = selectedMinute.toString().padStart(2, '0'),
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = TitleDark
                            )
                            TextButton(onClick = {
                                selectedMinute = (selectedMinute + 5) % 60
                            }) { Text("+", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = PrimaryPurple) }
                        }
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("AM/PM", fontSize = 11.sp, color = bodyColor)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf(false to "AM", true to "PM").forEach { (pmFlag, label) ->
                                val active = isPm == pmFlag
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (active) PrimaryPurple else secondaryBg)
                                        .clickable {
                                            isPm = pmFlag
                                            if (pmFlag && selectedHour24 < 12) selectedHour24 += 12
                                            if (!pmFlag && selectedHour24 >= 12) selectedHour24 -= 12
                                        }
                                        .padding(horizontal = 8.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = label,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (active) Color.White else TitleDark
                                    )
                                }
                            }
                        }
                    }
                }

                if (!isAppropriate) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (reminderType == ReminderType.SLEEP_SCHEDULE) {
                            "Note: Bedtime is normally set between 7:00 PM and 1:00 AM."
                        } else {
                            "Note: Daytime hours (6:00 AM – 10:59 PM) avoid disturbing rest."
                        },
                        fontSize = 11.sp,
                        color = PrimaryPurple
                    )
                }

                if (showFrequencyControls) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Frequency",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TitleDark,
                        modifier = Modifier.align(Alignment.Start)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        ReminderFrequency.entries.forEach { freq ->
                            val active = frequency == freq
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (active) PrimaryPurple else secondaryBg)
                                    .border(
                                        1.dp,
                                        if (active) PrimaryPurple else FieldBorder,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable { frequency = freq }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = freq.label,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (active) Color.White else TitleDark
                                )
                            }
                        }
                    }

                    if (frequency == ReminderFrequency.SELECTED_DAYS) {
                        Spacer(modifier = Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            weekdayShortLabels.forEach { (dow, shortLabel) ->
                                val active = dow in selectedDays
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (active) PrimaryPurple else babyPinkBg)
                                        .clickable {
                                            selectedDays = if (active && selectedDays.size > 1) {
                                                selectedDays - dow
                                            } else {
                                                selectedDays + dow
                                            }
                                        }
                                        .padding(horizontal = 9.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = shortLabel,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (active) Color.White else PrimaryPurple
                                    )
                                }
                            }
                        }
                    } else if (frequency == ReminderFrequency.WEEKLY) {
                        Spacer(modifier = Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            weekdayShortLabels.forEach { (dow, shortLabel) ->
                                val active = weeklyDay == dow
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (active) PrimaryPurple else secondaryBg)
                                        .clickable { weeklyDay = dow }
                                        .padding(horizontal = 9.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = shortLabel,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (active) Color.White else TitleDark
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(
                        selectedHour24,
                        selectedMinute,
                        frequency,
                        selectedDays.toList(),
                        weeklyDay
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Apply", color = Color.White, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = bodyColor)
            }
        }
    )
}
