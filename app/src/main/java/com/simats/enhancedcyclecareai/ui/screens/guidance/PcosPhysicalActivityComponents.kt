package com.simats.enhancedcyclecareai.ui.screens.guidance

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simats.enhancedcyclecareai.R
import com.simats.enhancedcyclecareai.data.session.SessionManager.ExerciseLogRecord
import com.simats.enhancedcyclecareai.domain.guidance.ActivityHistoryMerger
import com.simats.enhancedcyclecareai.domain.guidance.BreathingPractice
import com.simats.enhancedcyclecareai.domain.guidance.GuidedExerciseItem
import com.simats.enhancedcyclecareai.domain.guidance.MultiActivityTimerState
import com.simats.enhancedcyclecareai.domain.guidance.PcosPhysicalActivityHelper
import com.simats.enhancedcyclecareai.domain.guidance.PhysicalActivityCategory
import com.simats.enhancedcyclecareai.ui.components.RealisticMediaImage
import com.simats.enhancedcyclecareai.ui.components.VerifiedVideoDemonstrationCard
import com.simats.enhancedcyclecareai.ui.theme.CardSurface
import com.simats.enhancedcyclecareai.ui.theme.ElevatedCardSurface
import com.simats.enhancedcyclecareai.ui.theme.FieldBorder
import com.simats.enhancedcyclecareai.ui.theme.PrimaryPurple
import com.simats.enhancedcyclecareai.ui.theme.PrimaryPurpleDark
import com.simats.enhancedcyclecareai.ui.theme.SoftGreenBg
import com.simats.enhancedcyclecareai.ui.theme.SoftPurpleBg
import com.simats.enhancedcyclecareai.ui.theme.SplashBackground
import com.simats.enhancedcyclecareai.ui.theme.SubtitleMuted
import com.simats.enhancedcyclecareai.ui.theme.TealAccent
import com.simats.enhancedcyclecareai.ui.theme.TitleDark
import com.simats.enhancedcyclecareai.ui.theme.WarmNoticeBg
import com.simats.enhancedcyclecareai.ui.theme.WarmNoticeBorder
import com.simats.enhancedcyclecareai.ui.theme.WarmNoticeText
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun PcosPhysicalActivityHubContent(
    uiState: ExerciseGuidanceUiState,
    isTa: Boolean,
    lang: String,
    onSelectCategory: (PhysicalActivityCategory?) -> Unit,
    onSetDuration: (String, Int) -> Unit,
    onToggleSelectActivity: (GuidedExerciseItem) -> Unit,
    onClearQueue: () -> Unit,
    onStartSelectedQueue: () -> Unit,
    onStartSingleActivity: (GuidedExerciseItem) -> Unit,
    onOpenDetails: (GuidedExerciseItem) -> Unit,
    onRecordRestDay: (String, String) -> Unit,
    onSelectBreathingPractice: (String) -> Unit,
    onLogBreathingPractice: (BreathingPractice, Int) -> Unit,
    onOpenWeeklyPlan: () -> Unit,
    onOpenHistory: () -> Unit,
    onRequestWalkingPermission: () -> Unit = {},
    onOpenWalkingSettings: () -> Unit = {},
    onSelectWalkingGoal: (Int) -> Unit = {},
    onStartWalkingSession: () -> Unit = {},
    onPauseWalkingSession: () -> Unit = {},
    onResumeWalkingSession: () -> Unit = {},
    onFinishWalkingSession: () -> Unit = {}
) {
    // 1. Selected Session Planner & Suggested Daily Goal (25-30 min supportive target)
    DailySessionPlannerCard(
        uiState = uiState,
        isTa = isTa,
        onClearQueue = onClearQueue,
        onStartSelectedQueue = onStartSelectedQueue,
        onRemoveFromQueue = onToggleSelectActivity,
        onOpenHistory = onOpenHistory
    )

    Spacer(modifier = Modifier.height(14.dp))

    val activeCategory = uiState.selectedCategory
    if (activeCategory == null) {
        // 2. Five Physical Activity Categories Overview
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isTa) "செயல்பாடு வகைகள் (5)" else "Choose an Activity Category",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = TitleDark
            )
            Text(
                text = if (isTa) "வரலாறு: ${uiState.exerciseHistory.size}" else "${uiState.exerciseHistory.size} saved",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = PrimaryPurple,
                modifier = Modifier.clickable { onOpenHistory() }
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            PhysicalActivityCategory.entries.forEach { category ->
                val count = PcosPhysicalActivityHelper.exercisesForCategory(category).size
                PhysicalActivityCategoryCard(
                    category = category,
                    activityCount = count,
                    isTa = isTa,
                    onClick = { onSelectCategory(category) }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 3. Personalized Suggestions From Cycle, Symptoms & Lifestyle Records
        PersonalizedSuggestionsSummarySection(
            uiState = uiState,
            isTa = isTa,
            lang = lang,
            onOpenCategory = onSelectCategory,
            onOpenWeeklyPlan = onOpenWeeklyPlan,
            onStartSingleActivity = onStartSingleActivity,
            onOpenDetails = onOpenDetails
        )
    } else {
        // Selected Category Drill-Down View
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(CardSurface)
                .border(1.dp, FieldBorder, RoundedCornerShape(12.dp))
                .clickable { onSelectCategory(null) }
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_arrow_back),
                contentDescription = "All Categories",
                tint = PrimaryPurple,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isTa) "← அனைத்து வகைகளுக்கும் திரும்பு" else "← Back to All Categories",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PrimaryPurple
                )
                Text(
                    text = if (isTa) activeCategory.titleTa else activeCategory.titleEn,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TitleDark
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        when (activeCategory) {
            PhysicalActivityCategory.REST_DAY -> {
                RestDayRecorderCard(
                    isTa = isTa,
                    onRecordRestDay = onRecordRestDay,
                    onViewHistory = onOpenHistory
                )
            }

            PhysicalActivityCategory.WALKING -> {
                WalkingStepCounterPanel(
                    walkingState = uiState.walkingState,
                    sensorAvailability = uiState.walkingSensorAvailability,
                    permissionStatus = uiState.walkingPermissionStatus,
                    sessionDisplaySeconds = uiState.walkingSessionDisplaySeconds,
                    dayHistory = uiState.walkingDayHistory,
                    sessions = uiState.walkingSessions,
                    isTa = isTa,
                    onRequestPermission = onRequestWalkingPermission,
                    onOpenPermissionSettings = onOpenWalkingSettings,
                    onSelectGoal = onSelectWalkingGoal,
                    onStartWalking = onStartWalkingSession,
                    onPauseWalking = onPauseWalkingSession,
                    onResumeWalking = onResumeWalkingSession,
                    onFinishWalking = onFinishWalkingSession
                )
                Spacer(modifier = Modifier.height(12.dp))
                val items = PcosPhysicalActivityHelper.exercisesForCategory(activeCategory)
                items.forEach { item ->
                    val currentMins = uiState.selectedDurationById[item.id]
                        ?: PcosPhysicalActivityHelper.suggestedDurationForCategory(activeCategory, item)
                    val isSelected = uiState.selectedQueue.any { it.exercise.id == item.id }
                    CategoryActivitySelectionCard(
                        exercise = item,
                        category = activeCategory,
                        selectedMinutes = currentMins,
                        isSelectedForQueue = isSelected,
                        isTa = isTa,
                        lang = lang,
                        personalizedReason = uiState.personalization.reasonForExercise(item.id, lang),
                        onDurationChanged = { onSetDuration(item.id, it) },
                        onToggleSelect = { onToggleSelectActivity(item) },
                        onStartNow = { onStartSingleActivity(item) },
                        onOpenDetails = { onOpenDetails(item) }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }

            PhysicalActivityCategory.BREATHING_RELAXATION -> {
                BreathingCategoryPanel(
                    uiState = uiState,
                    isTa = isTa,
                    onSelectBreathing = onSelectBreathingPractice,
                    onLogBreathing = onLogBreathingPractice
                )
                Spacer(modifier = Modifier.height(12.dp))
                val items = PcosPhysicalActivityHelper.exercisesForCategory(activeCategory)
                items.forEach { item ->
                    val currentMins = uiState.selectedDurationById[item.id]
                        ?: PcosPhysicalActivityHelper.suggestedDurationForCategory(activeCategory, item)
                    val isSelected = uiState.selectedQueue.any { it.exercise.id == item.id }
                    CategoryActivitySelectionCard(
                        exercise = item,
                        category = activeCategory,
                        selectedMinutes = currentMins,
                        isSelectedForQueue = isSelected,
                        isTa = isTa,
                        lang = lang,
                        personalizedReason = uiState.personalization.reasonForExercise(item.id, lang),
                        onDurationChanged = { onSetDuration(item.id, it) },
                        onToggleSelect = { onToggleSelectActivity(item) },
                        onStartNow = { onStartSingleActivity(item) },
                        onOpenDetails = { onOpenDetails(item) }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }

            else -> {
                val items = PcosPhysicalActivityHelper.exercisesForCategory(activeCategory)
                items.forEach { item ->
                    val currentMins = uiState.selectedDurationById[item.id]
                        ?: PcosPhysicalActivityHelper.suggestedDurationForCategory(activeCategory, item)
                    val isSelected = uiState.selectedQueue.any { it.exercise.id == item.id }
                    CategoryActivitySelectionCard(
                        exercise = item,
                        category = activeCategory,
                        selectedMinutes = currentMins,
                        isSelectedForQueue = isSelected,
                        isTa = isTa,
                        lang = lang,
                        personalizedReason = uiState.personalization.reasonForExercise(item.id, lang),
                        onDurationChanged = { onSetDuration(item.id, it) },
                        onToggleSelect = { onToggleSelectActivity(item) },
                        onStartNow = { onStartSingleActivity(item) },
                        onOpenDetails = { onOpenDetails(item) }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DailySessionPlannerCard(
    uiState: ExerciseGuidanceUiState,
    isTa: Boolean,
    onClearQueue: () -> Unit,
    onStartSelectedQueue: () -> Unit,
    onRemoveFromQueue: (GuidedExerciseItem) -> Unit,
    onOpenHistory: () -> Unit
) {
    val todayIso = remember { SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).format(Date()) }
    val todayCompletedMinutes = uiState.exerciseHistory
        .filter { ActivityHistoryMerger.dateSortKey(it.date) == todayIso && !it.completionStatus.equals("Rest Day", ignoreCase = true) }
        .sumOf { it.durationMinutes }
    val goalMinutes = 30
    val progress = (todayCompletedMinutes.toFloat() / goalMinutes.toFloat()).coerceIn(0f, 1f)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        border = BorderStroke(1.dp, PrimaryPurple.copy(alpha = 0.25f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(SoftPurpleBg)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (isTa) "தினசரி இலக்கு: ~25–30 நிமிடம்" else "SUGGESTED TARGET · ~25–30 MIN/DAY",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryPurple
                    )
                }
                Text(
                    text = if (isTa) "இன்று: $todayCompletedMinutes நிமிடம்" else "Done today: $todayCompletedMinutes min",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PrimaryPurpleDark,
                    modifier = Modifier.clickable { onOpenHistory() }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(6.dp)),
                color = PrimaryPurple,
                trackColor = SoftPurpleBg
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = if (isTa) {
                    "உங்கள் நேரத்திற்கேற்ப ஒன்று அல்லது பல பயிற்சிகளைத் தேர்ந்தெடுக்கவும் (உதா: நடை 20m + யோகா 20m = 40m)."
                } else {
                    "Pick any one or combine multiple activities to match your time (e.g., Walking 20m + Yoga 20m = 40m). Gentle supportive target—never mandatory."
                },
                fontSize = 11.sp,
                color = SubtitleMuted,
                lineHeight = 16.sp
            )

            if (uiState.selectedQueue.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = FieldBorder)
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isTa) {
                            "தேர்வு (${uiState.selectedQueue.size}) · மொத்தம் ${uiState.totalPlannedMinutes} நிமிடம்"
                        } else {
                            "Selected (${uiState.selectedQueue.size}) · Total ${uiState.totalPlannedMinutes} min"
                        },
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TitleDark
                    )
                    Text(
                        text = if (isTa) "நீக்கு" else "Clear",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PrimaryPurple,
                        modifier = Modifier.clickable { onClearQueue() }
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    uiState.selectedQueue.forEach { item ->
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(SoftPurpleBg)
                                .border(1.dp, PrimaryPurple.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                                .clickable { onRemoveFromQueue(item.exercise) }
                                .padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${item.exercise.displayTitle(uiState.selectedLanguage).take(22)} · ${item.plannedMinutes}m ×",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = PrimaryPurpleDark
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = onStartSelectedQueue,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)
                ) {
                    Text(
                        text = if (isTa) {
                            "தேர்ந்தெடுத்த ${uiState.selectedQueue.size} பயிற்சிகளைத் தொடங்கு (${uiState.totalPlannedMinutes} நிமி)"
                        } else {
                            "Start Selected Session (${uiState.totalPlannedMinutes} min)"
                        },
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun PhysicalActivityCategoryCard(
    category: PhysicalActivityCategory,
    activityCount: Int,
    isTa: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        border = BorderStroke(1.dp, FieldBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RealisticMediaImage(
                photoRes = category.coverPhotoRes,
                contentDescription = if (isTa) category.titleTa else category.titleEn,
                cornerRadius = 12.dp,
                modifier = Modifier.size(64.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isTa) category.titleTa else category.titleEn,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TitleDark,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(SoftPurpleBg)
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = category.suggestedMinutesRange,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryPurple,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = if (isTa) category.subtitleTa else category.subtitleEn,
                    fontSize = 12.sp,
                    color = SubtitleMuted,
                    lineHeight = 16.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (category == PhysicalActivityCategory.REST_DAY) {
                        if (isTa) "ஓய்வு நாளைப் பதிவு செய் →" else "Log a balanced Rest Day →"
                    } else {
                        if (isTa) "$activityCount பயிற்சிகள் · திறக்க →" else "$activityCount guided activities · Explore →"
                    },
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryPurple
                )
            }
        }
    }
}

@Composable
private fun PersonalizedSuggestionsSummarySection(
    uiState: ExerciseGuidanceUiState,
    isTa: Boolean,
    lang: String,
    onOpenCategory: (PhysicalActivityCategory) -> Unit,
    onOpenWeeklyPlan: () -> Unit,
    onStartSingleActivity: (GuidedExerciseItem) -> Unit,
    onOpenDetails: (GuidedExerciseItem) -> Unit
) {
    val profile = uiState.personalization
    val todayDay = uiState.weeklyPlan.firstOrNull { it.dayNumber == uiState.todayDayNumber }
    val recommendedItems = todayDay?.exerciseIds
        ?.mapNotNull { com.simats.enhancedcyclecareai.domain.guidance.PcosExerciseCatalog.findById(it) }
        .orEmpty()

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = ElevatedCardSurface),
        border = BorderStroke(1.dp, FieldBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isTa) "உங்கள் பதிவுகளுக்கான பரிந்துரை" else "Personalized Wellness Suggestions",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TitleDark
                )
                Text(
                    text = if (isTa) "7-நாள் திட்டம் →" else "7-Day Plan →",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryPurple,
                    modifier = Modifier.clickable { onOpenWeeklyPlan() }
                )
            }

            Text(
                text = "• ${if (isTa) "சுழற்சி" else "Cycle"}: ${profile.displayCycleSummary(lang)}",
                fontSize = 11.sp,
                color = SubtitleMuted,
                lineHeight = 15.sp
            )
            Text(
                text = "• ${if (isTa) "அறிகுறிகள்" else "Symptoms"}: ${profile.displaySymptomSummary(lang)}",
                fontSize = 11.sp,
                color = SubtitleMuted,
                lineHeight = 15.sp
            )
            Text(
                text = "• ${if (isTa) "வாழ்க்கை முறை" else "Lifestyle"}: ${profile.displayLifestyleSummary(lang)}",
                fontSize = 11.sp,
                color = SubtitleMuted,
                lineHeight = 15.sp
            )

            profile.displayLimitedDataNotice(lang)?.let { notice ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(WarmNoticeBg)
                        .border(1.dp, WarmNoticeBorder, RoundedCornerShape(10.dp))
                        .padding(8.dp)
                ) {
                    Text(text = notice, fontSize = 11.sp, color = WarmNoticeText, lineHeight = 15.sp)
                }
            }

            if (recommendedItems.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (isTa) "உங்களுக்கான இன்றைய விருப்பப் பரிந்துரைகள்:" else "Optional Gentle Picks For Today:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TitleDark
                )
                recommendedItems.forEach { ex ->
                    val cat = PcosPhysicalActivityHelper.categoryForExercise(ex)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(CardSurface)
                            .border(1.dp, FieldBorder, RoundedCornerShape(12.dp))
                            .clickable { onOpenDetails(ex) }
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RealisticMediaImage(
                            photoRes = ex.resolvedMediaAsset().photoRes,
                            contentDescription = ex.displayTitle(lang),
                            cornerRadius = 8.dp,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = ex.displayTitle(lang),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = TitleDark
                            )
                            Text(
                                text = "${if (isTa) cat.titleTa else cat.titleEn} · ${ex.durationMinutes} min",
                                fontSize = 11.sp,
                                color = SubtitleMuted
                            )
                        }
                        Button(
                            onClick = { onStartSingleActivity(ex) },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Text(if (isTa) "தொடங்கு" else "Start", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CategoryActivitySelectionCard(
    exercise: GuidedExerciseItem,
    category: PhysicalActivityCategory,
    selectedMinutes: Int,
    isSelectedForQueue: Boolean,
    isTa: Boolean,
    lang: String,
    personalizedReason: String?,
    onDurationChanged: (Int) -> Unit,
    onToggleSelect: () -> Unit,
    onStartNow: () -> Unit,
    onOpenDetails: () -> Unit
) {
    val asset = exercise.resolvedMediaAsset()
    var showVideo by remember(exercise.id) { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        border = BorderStroke(if (isSelectedForQueue) 1.5.dp else 1.dp, if (isSelectedForQueue) PrimaryPurple else FieldBorder)
    ) {
        Column {
            if (showVideo && asset.hasEmbeddedVideo) {
                VerifiedVideoDemonstrationCard(
                    asset = asset,
                    title = exercise.displayTitle(lang),
                    isTamil = isTa,
                    autoPlay = true
                )
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = { showVideo = false }) {
                        Text(if (isTa) "படம் காட்டு" else "Show Photo", fontSize = 11.sp, color = PrimaryPurple)
                    }
                }
            } else {
                RealisticMediaImage(
                    photoRes = asset.photoRes,
                    contentDescription = exercise.displayTitle(lang),
                    cornerRadius = 16.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f),
                    overlayContent = {
                        if (asset.hasEmbeddedVideo) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(10.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(PrimaryPurple)
                                    .clickable { showVideo = true }
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = if (isTa) "▶ வீடியோ" else "▶ Video Demo",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(10.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.Black.copy(alpha = 0.65f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = exercise.displayIntensity(lang),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                )
            }

            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = exercise.displayTitle(lang),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TitleDark
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = exercise.displaySummary(lang),
                    fontSize = 12.sp,
                    color = SubtitleMuted,
                    lineHeight = 17.sp
                )

                if (!personalizedReason.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(SoftPurpleBg)
                            .padding(horizontal = 9.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = if (isTa) "பொருத்தம்: $personalizedReason" else "Fits your logs: $personalizedReason",
                            fontSize = 11.sp,
                            color = PrimaryPurpleDark
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = if (isTa) "பயிற்சி நேரம் தேர்வு ($selectedMinutes நிமிடம்):" else "Select Duration ($selectedMinutes min):",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = TitleDark
                )
                Spacer(modifier = Modifier.height(6.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    category.durationOptionsMinutes.forEach { mins ->
                        val active = mins == selectedMinutes
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (active) PrimaryPurple else ElevatedCardSurface)
                                .border(1.dp, if (active) PrimaryPurple else FieldBorder, RoundedCornerShape(10.dp))
                                .clickable { onDurationChanged(mins) }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "$mins min",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (active) Color.White else TitleDark
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onToggleSelect,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, PrimaryPurple),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (isSelectedForQueue) SoftPurpleBg else CardSurface
                        ),
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) {
                        Text(
                            text = if (isSelectedForQueue) {
                                if (isTa) "✓ தேர்வு செய்யப்பட்டது" else "✓ Selected"
                            } else {
                                if (isTa) "+ திட்டத்தில் சேர்" else "+ Select"
                            },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryPurple
                        )
                    }

                    Button(
                        onClick = onStartNow,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple),
                        modifier = Modifier.weight(1.1f),
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) {
                        Text(
                            text = if (isTa) "தொடங்கு ($selectedMinutes m)" else "Start Activity",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }

                TextButton(
                    onClick = onOpenDetails,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text(
                        text = if (isTa) "முழு படிகள் & பாதுகாப்பு →" else "How to Perform & Steps →",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PrimaryPurple
                    )
                }
            }
        }
    }
}

@Composable
private fun RestDayRecorderCard(
    isTa: Boolean,
    onRecordRestDay: (String, String) -> Unit,
    onViewHistory: () -> Unit
) {
    val todayIso = remember { SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).format(Date()) }
    val yesterdayIso = remember {
        val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, -1) }
        SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).format(cal.time)
    }
    var dateInput by remember { mutableStateOf(todayIso) }
    var noteInput by remember { mutableStateOf("") }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        border = BorderStroke(1.dp, FieldBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = if (isTa) "சமநிலையான ஓய்வு நாள்" else "Take a Mindful Rest Day",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TitleDark
            )
            Text(
                text = if (isTa) {
                    "உடல் சோர்வாகவோ மாதவிடாய் நாட்களாகவோ இருக்கும்போது ஓய்வு எடுப்பதும் சமநிலையான நலத்தின் ஒரு முக்கிய பகுதியாகும். எந்தக் கட்டாயமும் இல்லை."
                } else {
                    "Rest days are a healthy, normal part of a balanced routine. Recording a rest day logs your recovery without forcing any workout."
                },
                fontSize = 12.sp,
                color = SubtitleMuted,
                lineHeight = 17.sp
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(todayIso to if (isTa) "இன்று" else "Today", yesterdayIso to if (isTa) "நேற்று" else "Yesterday").forEach { (iso, lbl) ->
                    val active = dateInput == iso
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (active) PrimaryPurple else ElevatedCardSurface)
                            .border(1.dp, if (active) PrimaryPurple else FieldBorder, RoundedCornerShape(10.dp))
                            .clickable { dateInput = iso }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(lbl, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (active) Color.White else TitleDark)
                    }
                }
            }

            OutlinedTextField(
                value = dateInput,
                onValueChange = { dateInput = it },
                label = { Text(if (isTa) "தேதி (YYYY-MM-DD)" else "Date (YYYY-MM-DD)", fontSize = 12.sp) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryPurple, unfocusedBorderColor = FieldBorder)
            )

            OutlinedTextField(
                value = noteInput,
                onValueChange = { noteInput = it },
                label = { Text(if (isTa) "குறிப்பு (விருப்பம்)" else "Optional note (e.g., Prioritizing sleep & hydration)", fontSize = 12.sp) },
                minLines = 2,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryPurple, unfocusedBorderColor = FieldBorder)
            )

            Button(
                onClick = { onRecordRestDay(dateInput, noteInput) },
                modifier = Modifier.fillMaxWidth().height(46.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)
            ) {
                Text(
                    text = if (isTa) "ஓய்வு நாளைப் பதிவு செய்" else "Record Rest Day",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            TextButton(onClick = onViewHistory, modifier = Modifier.align(Alignment.End)) {
                Text(if (isTa) "செயல்பாடு வரலாற்றைப் பார் →" else "View Activity History →", color = PrimaryPurple, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun BreathingCategoryPanel(
    uiState: ExerciseGuidanceUiState,
    isTa: Boolean,
    onSelectBreathing: (String) -> Unit,
    onLogBreathing: (BreathingPractice, Int) -> Unit
) {
    val active = uiState.breathingPractices.firstOrNull { it.id == uiState.selectedBreathingId }
        ?: uiState.breathingPractices.first()
    var selectedMins by remember(active.id) { mutableStateOf(10) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = ElevatedCardSurface),
        border = BorderStroke(1.dp, FieldBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = if (isTa) "விரைவான சுவாசப் பயிற்சி (5–10 நிமி)" else "Guided Breathing Cycles (5–10 min)",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = TitleDark
            )
            Text(
                text = uiState.personalization.displayBreathingReason(uiState.selectedLanguage),
                fontSize = 11.sp,
                color = PrimaryPurpleDark,
                lineHeight = 16.sp
            )
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                uiState.breathingPractices.forEach { p ->
                    val sel = p.id == active.id
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (sel) PrimaryPurple else CardSurface)
                            .border(1.dp, if (sel) PrimaryPurple else FieldBorder, RoundedCornerShape(12.dp))
                            .clickable { onSelectBreathing(p.id) }
                            .padding(horizontal = 10.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = if (isTa) p.titleTa else p.titleEn,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (sel) Color.White else TitleDark
                        )
                    }
                }
            }
            Text(
                text = if (isTa) active.guidanceTa else active.guidanceEn,
                fontSize = 12.sp,
                color = TitleDark,
                lineHeight = 17.sp
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                listOf(5, 8, 10).forEach { m ->
                    val sel = m == selectedMins
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (sel) PrimaryPurple else CardSurface)
                            .border(1.dp, if (sel) PrimaryPurple else FieldBorder, RoundedCornerShape(8.dp))
                            .clickable { selectedMins = m }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text("$m min", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (sel) Color.White else TitleDark)
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
                Button(
                    onClick = { onLogBreathing(active, selectedMins) },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(if (isTa) "சேமி ($selectedMins m)" else "Save ($selectedMins m)", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun MultiActivityTimerSessionOverlay(
    timerState: MultiActivityTimerState,
    language: String,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onFinishCurrent: (String) -> Unit,
    onClose: () -> Unit
) {
    val active = timerState.currentItem ?: return
    val exercise = active.exercise
    val isTa = language == "ta"
    val asset = exercise.resolvedMediaAsset()
    val steps = exercise.displaySteps(language)
    var notesInput by remember(exercise.id, timerState.currentIndex) { mutableStateOf("") }
    var showEarlyFinishDialog by remember(exercise.id, timerState.currentIndex) { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SplashBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onClose,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, FieldBorder)
                ) {
                    Text(if (isTa) "வெளியேறு" else "Exit", fontSize = 12.sp, color = TitleDark)
                }
                Text(
                    text = if (isTa) {
                        "செயல்பாடு ${timerState.currentIndex + 1} / ${timerState.queue.size}"
                    } else {
                        "Activity ${timerState.currentIndex + 1} of ${timerState.queue.size}"
                    },
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryPurple
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = exercise.displayTitle(language),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TitleDark
            )
            Text(
                text = if (isTa) {
                    "திட்டமிட்ட நேரம்: ${active.plannedMinutes} நிமிடம் · ${exercise.displayIntensity(language)}"
                } else {
                    "Planned: ${active.plannedMinutes} min · ${exercise.displayIntensity(language)}"
                },
                fontSize = 12.sp,
                color = SubtitleMuted
            )

            Spacer(modifier = Modifier.height(12.dp))

            VerifiedVideoDemonstrationCard(
                asset = asset,
                title = exercise.displayTitle(language),
                isTamil = isTa,
                autoPlay = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Elapsed + Remaining Timer Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                border = BorderStroke(1.dp, PrimaryPurple.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (timerState.isRunning) SoftGreenBg else WarmNoticeBg)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (timerState.isRunning) {
                                if (isTa) "நடைபெறுகிறது" else "TIMER RUNNING"
                            } else {
                                if (isTa) "இடைநிறுத்தப்பட்டது" else "PAUSED · PROGRESS KEPT"
                            },
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (timerState.isRunning) TealAccent else WarmNoticeText
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = if (isTa) "கடந்த நேரம்" else "ELAPSED",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryPurple
                            )
                            Text(
                                text = PcosPhysicalActivityHelper.formatTimerMmSs(timerState.currentElapsedSeconds),
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Bold,
                                color = TitleDark
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = if (isTa) "மீதமுள்ள நேரம்" else "REMAINING",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = SubtitleMuted
                            )
                            Text(
                                text = PcosPhysicalActivityHelper.formatTimerMmSs(timerState.currentRemainingSeconds),
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryPurpleDark
                            )
                        }
                    }

                    if (timerState.queue.size > 1) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (isTa) {
                                "மொத்த முடிந்த நேரம்: ${PcosPhysicalActivityHelper.formatTimerMmSs(timerState.totalCompletedSeconds)} / ${PcosPhysicalActivityHelper.formatTimerMmSs(timerState.totalPlannedSeconds)}"
                            } else {
                                "Combined Session Elapsed: ${PcosPhysicalActivityHelper.formatTimerMmSs(timerState.totalCompletedSeconds)} / ${PcosPhysicalActivityHelper.formatTimerMmSs(timerState.totalPlannedSeconds)}"
                            },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = PrimaryPurple
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { if (timerState.isRunning) onPause() else onResume() },
                            modifier = Modifier.weight(1f).height(46.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)
                        ) {
                            Text(
                                text = if (timerState.isRunning) {
                                    if (isTa) "இடைநிறுத்து" else "Pause"
                                } else {
                                    if (isTa) "தொடர்" else "Resume"
                                },
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                if (timerState.isRunning) onPause()
                                showEarlyFinishDialog = true
                            },
                            modifier = Modifier.weight(1.2f).height(46.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, PrimaryPurple)
                        ) {
                            Text(
                                text = if (timerState.currentIndex < timerState.queue.lastIndex) {
                                    if (isTa) "முடித்து அடுத்தது" else "Finish & Next"
                                } else {
                                    if (isTa) "முடித்து சேமி" else "Finish & Save"
                                },
                                fontWeight = FontWeight.Bold,
                                color = PrimaryPurple
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Movement Instructions
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                border = BorderStroke(1.dp, FieldBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = if (isTa) "செய்யும் முறை & சுவாசம்" else "Guided Steps & Breathing",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryPurple
                    )
                    steps.forEachIndexed { idx, step ->
                        Text("${idx + 1}. $step", fontSize = 12.sp, color = TitleDark, lineHeight = 17.sp)
                    }
                    Text(
                        text = "${if (isTa) "சுவாசம்: " else "Breath cue: "}${exercise.displayBreathingCue(language)}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TealAccent
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }

    if (showEarlyFinishDialog) {
        val elapsedStr = PcosPhysicalActivityHelper.formatTimerMmSs(timerState.currentElapsedSeconds)
        AlertDialog(
            onDismissRequest = { showEarlyFinishDialog = false },
            containerColor = CardSurface,
            title = {
                Text(
                    text = if (isTa) "பயிற்சி நேரத்தைச் சேமிக்கவும்" else "Save Completed Activity",
                    fontWeight = FontWeight.Bold,
                    color = TitleDark
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isTa) {
                            "திட்டமிட்டது: ${active.plannedMinutes} நிமி · உண்மையில் செய்தது: $elapsedStr"
                        } else {
                            "Planned: ${active.plannedMinutes} min · Actual elapsed: $elapsedStr"
                        },
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PrimaryPurple
                    )
                    OutlinedTextField(
                        value = notesInput,
                        onValueChange = { notesInput = it },
                        label = { Text(if (isTa) "குறிப்புகள் (விருப்பம்)" else "How did it feel? (optional)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showEarlyFinishDialog = false
                        onFinishCurrent(notesInput)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)
                ) {
                    Text(if (isTa) "சேமிக்கவும்" else "Save Actual Time", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showEarlyFinishDialog = false
                    onResume()
                }) {
                    Text(if (isTa) "தொடரவும்" else "Keep Going", color = SubtitleMuted)
                }
            }
        )
    }
}

@Composable
fun ActivityHistoryDetailDialog(
    record: ExerciseLogRecord,
    isTa: Boolean,
    onDismiss: () -> Unit,
    onEditClick: () -> Unit
) {
    val isRest = record.completionStatus.equals("Rest Day", ignoreCase = true)
    val planned = if (record.plannedDurationMinutes > 0) record.plannedDurationMinutes else record.durationMinutes
    val actualText = PcosPhysicalActivityHelper.formatDurationReadable(record.durationMinutes, record.actualDurationSeconds, isRest)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardSurface,
        title = {
            Text(
                text = if (isTa && record.tamilName.isNotBlank()) record.tamilName else record.exerciseName,
                fontWeight = FontWeight.Bold,
                color = TitleDark
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Category: ${record.activityType}", fontSize = 13.sp, color = PrimaryPurpleDark, fontWeight = FontWeight.SemiBold)
                Text("Date: ${record.date}", fontSize = 13.sp, color = TitleDark)
                Text("Status: ${record.completionStatus}", fontSize = 13.sp, color = TitleDark)
                if (!isRest) {
                    Text("Planned Duration: $planned min", fontSize = 13.sp, color = SubtitleMuted)
                    Text("Actual Completed: $actualText", fontSize = 13.sp, color = TitleDark, fontWeight = FontWeight.SemiBold)
                }
                if (record.sourceType == "LIFESTYLE_RECOVERED") {
                    Text(
                        text = "Recovered from Lifestyle Tracking history",
                        fontSize = 11.sp,
                        color = TealAccent,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                if (record.setsReps.isNotBlank()) {
                    Text("Details: ${record.setsReps}", fontSize = 12.sp, color = SubtitleMuted)
                }
                if (record.notes.isNotBlank()) {
                    Text("Notes: ${record.notes}", fontSize = 12.sp, color = SubtitleMuted)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onEditClick,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)
            ) {
                Text(if (isTa) "திருத்து" else "Edit", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isTa) "மூடு" else "Close", color = SubtitleMuted)
            }
        }
    )
}
