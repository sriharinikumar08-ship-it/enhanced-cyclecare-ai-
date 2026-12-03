package com.simats.enhancedcyclecareai.ui.screens.guidance
import com.simats.enhancedcyclecareai.ui.theme.ElevatedCardSurface
import com.simats.enhancedcyclecareai.ui.theme.CardSurface

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simats.enhancedcyclecareai.R
import com.simats.enhancedcyclecareai.data.session.SessionManager.ExerciseLogRecord
import com.simats.enhancedcyclecareai.domain.guidance.BreathingPractice
import com.simats.enhancedcyclecareai.domain.guidance.DailyExercisePlanDay
import com.simats.enhancedcyclecareai.domain.guidance.ExerciseCategoryKey
import com.simats.enhancedcyclecareai.domain.guidance.GuidedExerciseItem
import com.simats.enhancedcyclecareai.domain.guidance.PcosExerciseCatalog
import com.simats.enhancedcyclecareai.domain.guidance.PcosPhysicalActivityHelper
import com.simats.enhancedcyclecareai.domain.guidance.PhysicalActivityCategory
import com.simats.enhancedcyclecareai.ui.components.ExercisePoseVisualizer
import com.simats.enhancedcyclecareai.ui.components.RealisticMediaImage
import com.simats.enhancedcyclecareai.ui.components.VerifiedVideoDemonstrationCard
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
import kotlinx.coroutines.delay

@Composable
fun PcosExerciseLibraryContent(
    uiState: ExerciseGuidanceUiState,
    onLanguageSelected: (String) -> Unit,
    onSectionSelected: (String) -> Unit,
    onCategorySelected: (ExerciseCategoryKey) -> Unit,
    onSelectPlanDay: (Int) -> Unit,
    onToggleWeeklyExerciseDone: (Int, String, Boolean) -> Unit,
    onOpenDetails: (GuidedExerciseItem) -> Unit,
    onStartSession: (GuidedExerciseItem, Int?) -> Unit,
    onLogExerciseCompleted: (GuidedExerciseItem, Int, String, Int?) -> Unit,
    onUpdateHistoryItem: (ExerciseLogRecord) -> Unit,
    onDeleteHistoryItem: (String) -> Unit,
    onSelectPhysicalCategory: (PhysicalActivityCategory?) -> Unit = {},
    onSetDuration: (String, Int) -> Unit = { _, _ -> },
    onToggleSelectActivity: (GuidedExerciseItem) -> Unit = {},
    onClearQueue: () -> Unit = {},
    onStartSelectedQueue: () -> Unit = {},
    onRecordRestDay: (String, String) -> Unit = { _, _ -> },
    onSelectBreathingPractice: (String) -> Unit = {},
    onLogBreathingPractice: (BreathingPractice, Int) -> Unit = { _, _ -> },
    onViewHistoryItem: (ExerciseLogRecord) -> Unit = {},
    onRequestWalkingPermission: () -> Unit = {},
    onOpenWalkingSettings: () -> Unit = {},
    onSelectWalkingGoal: (Int) -> Unit = {},
    onStartWalkingSession: () -> Unit = {},
    onPauseWalkingSession: () -> Unit = {},
    onResumeWalkingSession: () -> Unit = {},
    onFinishWalkingSession: () -> Unit = {}
) {
    val lang = uiState.selectedLanguage
    val isTa = lang == "ta"
    var exerciseToLog by remember { mutableStateOf<Pair<GuidedExerciseItem, Int?>?>(null) }

    // 1. Top Language Pill + Section Tabs (Activities / 7-Day Plan / All Exercises / History)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = if (isTa) "உடல் செயல்பாடு மையம்" else "Physical Activity Hub",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = TitleDark
        )
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(CardSurface)
                .border(1.dp, FieldBorder, RoundedCornerShape(16.dp))
                .padding(3.dp)
        ) {
            listOf("en" to "EN", "ta" to "தமிழ்").forEach { (code, label) ->
                val active = lang == code
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (active) PrimaryPurple else Color.Transparent)
                        .clickable { onLanguageSelected(code) }
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = label,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (active) Color.White else PrimaryPurple
                    )
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(10.dp))

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        listOf(
            "TODAY" to if (isTa) "செயல்பாடுகள்" else "Activities",
            "WEEKLY" to if (isTa) "7-நாள் திட்டம்" else "7-Day Plan",
            "LIBRARY" to if (isTa) "அனைத்துப் பயிற்சிகள்" else "All Exercises",
            "HISTORY" to if (isTa) "வரலாறு (${uiState.exerciseHistory.size})" else "History (${uiState.exerciseHistory.size})"
        ).forEach { (key, label) ->
            val active = uiState.activeSection == key
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (active) PrimaryPurple else CardSurface)
                    .border(1.dp, if (active) PrimaryPurple else FieldBorder, RoundedCornerShape(16.dp))
                    .clickable { onSectionSelected(key) }
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(
                    text = label,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (active) Color.White else PrimaryPurple
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(14.dp))

    when (uiState.activeSection) {
        "TODAY" -> {
            PcosPhysicalActivityHubContent(
                uiState = uiState,
                isTa = isTa,
                lang = lang,
                onSelectCategory = onSelectPhysicalCategory,
                onSetDuration = onSetDuration,
                onToggleSelectActivity = onToggleSelectActivity,
                onClearQueue = onClearQueue,
                onStartSelectedQueue = onStartSelectedQueue,
                onStartSingleActivity = { item -> onStartSession(item, uiState.todayDayNumber) },
                onOpenDetails = onOpenDetails,
                onRecordRestDay = onRecordRestDay,
                onSelectBreathingPractice = onSelectBreathingPractice,
                onLogBreathingPractice = onLogBreathingPractice,
                onOpenWeeklyPlan = { onSectionSelected("WEEKLY") },
                onOpenHistory = { onSectionSelected("HISTORY") },
                onRequestWalkingPermission = onRequestWalkingPermission,
                onOpenWalkingSettings = onOpenWalkingSettings,
                onSelectWalkingGoal = onSelectWalkingGoal,
                onStartWalkingSession = onStartWalkingSession,
                onPauseWalkingSession = onPauseWalkingSession,
                onResumeWalkingSession = onResumeWalkingSession,
                onFinishWalkingSession = onFinishWalkingSession
            )
        }
        "WEEKLY" -> {
            PcosWeeklyExercisePlanView(
                uiState = uiState,
                isTa = isTa,
                lang = lang,
                onSelectDay = onSelectPlanDay,
                onToggleDone = onToggleWeeklyExerciseDone,
                onOpenDetails = onOpenDetails,
                onStartSession = onStartSession
            )
        }
        "HISTORY" -> {
            PcosExerciseHistoryView(
                records = uiState.exerciseHistory,
                isTa = isTa,
                onBrowseExercises = { onSectionSelected("TODAY") },
                onView = onViewHistoryItem,
                onUpdate = onUpdateHistoryItem,
                onDelete = onDeleteHistoryItem
            )
        }
        else -> {
            // LIBRARY
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ExerciseCategoryKey.entries.forEach { cat ->
                    val selected = uiState.selectedPcosCategory == cat
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (selected) PrimaryPurple else CardSurface)
                            .border(1.dp, if (selected) PrimaryPurple else FieldBorder, RoundedCornerShape(20.dp))
                            .clickable { onCategorySelected(cat) }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = if (isTa) cat.titleTa else cat.shortEn,
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) Color.White else TitleDark
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = if (isTa) {
                    "பரிந்துரைக்கப்பட்ட பயிற்சிகள் (${uiState.filteredGuidedExercises.size})"
                } else {
                    "All Guided Exercises (${uiState.filteredGuidedExercises.size})"
                },
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TitleDark
            )

            Spacer(modifier = Modifier.height(10.dp))

            uiState.filteredGuidedExercises.forEach { item ->
                GuidedPcosExerciseCard(
                    exercise = item,
                    lang = lang,
                    isCompletedToday = uiState.weeklyDoneByDay[uiState.todayDayNumber]?.contains(item.id) == true,
                    onOpenDetails = { onOpenDetails(item) },
                    onStartSession = { onStartSession(item, uiState.todayDayNumber) },
                    onLogCompletedClick = { exerciseToLog = item to uiState.todayDayNumber }
                )
                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }

    // Completion Logging Dialog
    val pendingLog = exerciseToLog
    if (pendingLog != null) {
        val target = pendingLog.first
        val targetDay = pendingLog.second
        var durationInput by remember(target.id) { mutableStateOf(target.durationMinutes.toString()) }
        var notesInput by remember(target.id) { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { exerciseToLog = null },
            containerColor = CardSurface,
            shape = RoundedCornerShape(18.dp),
            title = {
                Text(
                    text = if (isTa) "பயிற்சியைப் பதிவு செய்யவும்" else "Log Completed Exercise",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TitleDark
                )
            },
            text = {
                Column {
                    Text(
                        text = target.displayTitle(lang),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PrimaryPurple
                    )
                    Text(
                        text = "${if (isTa) target.category.titleTa else target.category.titleEn} · ${target.displayDuration(lang)}",
                        fontSize = 12.sp,
                        color = SubtitleMuted
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = durationInput,
                        onValueChange = { ch -> durationInput = ch.filter { it.isDigit() } },
                        label = { Text(if (isTa) "நேரம் (நிமிடங்கள்)" else "Duration (minutes)", fontSize = 12.sp) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryPurple,
                            unfocusedBorderColor = FieldBorder
                        )
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = notesInput,
                        onValueChange = { notesInput = it },
                        label = { Text(if (isTa) "குறிப்புகள் (விருப்பம்)" else "Optional notes (e.g. felt steady)", fontSize = 12.sp) },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryPurple,
                            unfocusedBorderColor = FieldBorder
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val mins = durationInput.toIntOrNull() ?: target.durationMinutes
                        onLogExerciseCompleted(target, mins, notesInput, targetDay)
                        exerciseToLog = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)
                ) {
                    Text(if (isTa) "சேமிக்கவும்" else "Save Log", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { exerciseToLog = null }) {
                    Text(if (isTa) "ரத்து" else "Cancel", color = SubtitleMuted)
                }
            }
        )
    }
}

@Composable
private fun PcosTodayExerciseDashboard(
    uiState: ExerciseGuidanceUiState,
    isTa: Boolean,
    lang: String,
    onOpenWeeklyPlan: () -> Unit,
    onOpenDetails: (GuidedExerciseItem) -> Unit,
    onStartSession: (GuidedExerciseItem) -> Unit,
    onLogCompletedClick: (GuidedExerciseItem) -> Unit
) {
    val todayDay = uiState.weeklyPlan.firstOrNull { it.dayNumber == uiState.todayDayNumber }
    val tomorrowNumber = (uiState.todayDayNumber % 7) + 1
    val tomorrowDay = uiState.weeklyPlan.firstOrNull { it.dayNumber == tomorrowNumber }

    val todayExercises = todayDay?.exerciseIds?.mapNotNull { PcosExerciseCatalog.findById(it) }.orEmpty()
    val completedSet = uiState.weeklyDoneByDay[uiState.todayDayNumber].orEmpty()
    val completedCount = todayExercises.count { completedSet.contains(it.id) }
    val totalCount = todayExercises.size.coerceAtLeast(1)
    val totalMinutes = todayExercises.sumOf { it.durationMinutes }

    // Daily Hero Progress Card
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        border = BorderStroke(1.dp, PrimaryPurple.copy(alpha = 0.25f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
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
                        text = if (isTa) "இன்றைய 2 பயிற்சிகள்" else "TODAY'S 2-EXERCISE ROUTINE",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryPurple
                    )
                }
                Text(
                    text = uiState.todayDateLabel.ifBlank { todayDay?.displayDayLabel(lang).orEmpty() },
                    fontSize = 11.sp,
                    color = SubtitleMuted,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = todayDay?.displayFocusTitle(lang) ?: if (isTa) "இன்றைய இயக்கப் பயிற்சி" else "Daily Balanced Movement",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = TitleDark
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = if (isTa) "$completedCount / ${todayExercises.size} முடிந்தது" else "$completedCount of ${todayExercises.size} completed",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PrimaryPurple
                )
                Text(
                    text = if (isTa) "மொத்தம் ~$totalMinutes நிமிடம்" else "~$totalMinutes mins total",
                    fontSize = 12.sp,
                    color = SubtitleMuted
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            LinearProgressIndicator(
                progress = { completedCount.toFloat() / totalCount.toFloat() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(6.dp)),
                color = PrimaryPurple,
                trackColor = SoftPurpleBg
            )

            if (todayDay?.isRestDay == true) {
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(SoftGreenBg)
                        .padding(10.dp)
                ) {
                    Text(
                        text = todayDay.displayRestNote(lang),
                        fontSize = 12.sp,
                        color = TitleDark,
                        lineHeight = 17.sp
                    )
                }
            } else {
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(SoftPurpleBg)
                        .padding(10.dp)
                ) {
                    Text(
                        text = uiState.personalization.displayPlanRationale(lang),
                        fontSize = 11.sp,
                        color = PrimaryPurpleDark,
                        lineHeight = 16.sp
                    )
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(12.dp))

    // Personalized Observations Card (Cycle, Symptoms, Lifestyle + Honest Limited-Data Notice)
    val profile = uiState.personalization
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
                    text = if (isTa) "உங்கள் பதிவுகளின் பகுப்பாய்வு" else "Personalized From Your Records",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = TitleDark
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (profile.isLimitedData) WarmNoticeBg else SoftPurpleBg)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = if (profile.isLimitedData) {
                            if (isTa) "குறைவான தரவு" else "Limited Data"
                        } else {
                            if (isTa) "முழுப் பகுப்பாய்வு" else "3 Sources Active"
                        },
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (profile.isLimitedData) WarmNoticeText else PrimaryPurple
                    )
                }
            }

            Text(
                text = "• ${if (isTa) "சுழற்சி" else "Cycle"}: ${profile.displayCycleSummary(lang)}",
                fontSize = 11.sp,
                color = SubtitleMuted,
                lineHeight = 16.sp
            )
            Text(
                text = "• ${if (isTa) "அறிகுறிகள்" else "Symptoms"}: ${profile.displaySymptomSummary(lang)}",
                fontSize = 11.sp,
                color = SubtitleMuted,
                lineHeight = 16.sp
            )
            Text(
                text = "• ${if (isTa) "வாழ்க்கை முறை" else "Lifestyle"}: ${profile.displayLifestyleSummary(lang)}",
                fontSize = 11.sp,
                color = SubtitleMuted,
                lineHeight = 16.sp
            )

            profile.displayLimitedDataNotice(lang)?.let { notice ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(WarmNoticeBg)
                        .border(1.dp, WarmNoticeBorder, RoundedCornerShape(10.dp))
                        .padding(9.dp)
                ) {
                    Text(
                        text = notice,
                        fontSize = 11.sp,
                        color = WarmNoticeText,
                        lineHeight = 15.sp
                    )
                }
            }

            profile.displayCautionNote(lang)?.let { caution ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(WarmNoticeBg)
                        .border(1.dp, WarmNoticeBorder, RoundedCornerShape(10.dp))
                        .padding(9.dp)
                ) {
                    Text(
                        text = caution,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = WarmNoticeText,
                        lineHeight = 15.sp
                    )
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(14.dp))

    todayExercises.forEachIndexed { idx, item ->
        Text(
            text = if (isTa) "தினசரி பயிற்சி ${idx + 1} / ${todayExercises.size}" else "Daily Activity ${idx + 1} of ${todayExercises.size} (~${item.durationMinutes} min)",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = PrimaryPurple,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        GuidedPcosExerciseCard(
            exercise = item,
            lang = lang,
            isCompletedToday = completedSet.contains(item.id),
            personalizedReason = profile.reasonForExercise(item.id, lang),
            onOpenDetails = { onOpenDetails(item) },
            onStartSession = { onStartSession(item) },
            onLogCompletedClick = { onLogCompletedClick(item) }
        )
        Spacer(modifier = Modifier.height(14.dp))
    }

    if (tomorrowDay != null) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onOpenWeeklyPlan() },
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = ElevatedCardSurface),
            border = BorderStroke(1.dp, FieldBorder)
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isTa) "நாளைய திட்டம் · ${tomorrowDay.dayLabelTa}" else "TOMORROW · ${tomorrowDay.dayLabelEn}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryPurple
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = tomorrowDay.displayFocusTitle(lang),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TitleDark
                    )
                }
                Text(
                    text = if (isTa) "7-நாள் அட்டவணை →" else "Full Plan →",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryPurple
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun PcosWeeklyExercisePlanView(
    uiState: ExerciseGuidanceUiState,
    isTa: Boolean,
    lang: String,
    onSelectDay: (Int) -> Unit,
    onToggleDone: (Int, String, Boolean) -> Unit,
    onOpenDetails: (GuidedExerciseItem) -> Unit,
    onStartSession: (GuidedExerciseItem, Int?) -> Unit
) {
    val activeDaysCount = uiState.weeklyPlan.count { day ->
        val doneIds = uiState.weeklyDoneByDay[day.dayNumber].orEmpty()
        doneIds.isNotEmpty()
    }

    // Weekly Overview Header
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        border = BorderStroke(1.dp, FieldBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isTa) "7-நாள் மாறுபட்ட உடற்பயிற்சித் திட்டம்" else "7-Day Varied PCOS Exercise Plan",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TitleDark
                )
                Text(
                    text = "$activeDaysCount/7",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryPurple
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (isTa) {
                    "நடைபயிற்சி, வலிமை, யோகா, நெகிழ்வு மற்றும் ஓய்வு நாட்களின் சமநிலை."
                } else {
                    "Balances walking, strength, aerobic stepping, mobility, yoga, and scheduled rest days."
                },
                fontSize = 12.sp,
                color = SubtitleMuted
            )
        }
    }

    Spacer(modifier = Modifier.height(12.dp))

    // Day 1..7 Selector Strip
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        uiState.weeklyPlan.forEach { day ->
            val selected = day.dayNumber == uiState.selectedPlanDayNumber
            val isToday = day.dayNumber == uiState.todayDayNumber
            val doneIds = uiState.weeklyDoneByDay[day.dayNumber].orEmpty()
            val allDone = day.exerciseIds.isNotEmpty() && day.exerciseIds.all { doneIds.contains(it) }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (selected) PrimaryPurple else CardSurface)
                    .border(
                        1.dp,
                        if (selected) PrimaryPurple else if (isToday) PrimaryPurple.copy(alpha = 0.5f) else FieldBorder,
                        RoundedCornerShape(14.dp)
                    )
                    .clickable { onSelectDay(day.dayNumber) }
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (isToday) {
                            if (isTa) "இன்று" else "Today"
                        } else {
                            "D${day.dayNumber}"
                        },
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (selected) Color.White else PrimaryPurple
                    )
                    Text(
                        text = day.displayDayLabel(lang).substringBefore(" ·"),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (selected) Color.White else TitleDark
                    )
                    if (allDone) {
                        Text("✓", fontSize = 11.sp, color = if (selected) Color.White else Color(0xFF15803D))
                    } else if (day.isRestDay) {
                        Text(if (isTa) "ஓய்வு" else "Rest", fontSize = 9.sp, color = if (selected) Color.White.copy(alpha = 0.9f) else Color(0xFF2E7D32))
                    }
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(12.dp))

    val selectedDay: DailyExercisePlanDay? =
        uiState.weeklyPlan.firstOrNull { it.dayNumber == uiState.selectedPlanDayNumber }

    if (selectedDay != null) {
        val doneIds = uiState.weeklyDoneByDay[selectedDay.dayNumber].orEmpty()
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            border = BorderStroke(1.dp, FieldBorder)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "${selectedDay.displayDayLabel(lang)} — ${selectedDay.displayFocusTitle(lang)}",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TitleDark
                )
                if (selectedDay.isRestDay) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(SoftGreenBg)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = selectedDay.displayRestNote(lang),
                            fontSize = 12.sp,
                            color = TitleDark,
                            lineHeight = 17.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                selectedDay.exerciseIds.mapNotNull { PcosExerciseCatalog.findById(it) }.forEachIndexed { idx, ex ->
                    val checked = doneIds.contains(ex.id)
                    val asset = ex.resolvedMediaAsset()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(ElevatedCardSurface)
                            .border(1.dp, FieldBorder, RoundedCornerShape(12.dp))
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = checked,
                            onCheckedChange = { isChecked ->
                                onToggleDone(selectedDay.dayNumber, ex.id, isChecked)
                            },
                            colors = CheckboxDefaults.colors(checkedColor = PrimaryPurple)
                        )
                        RealisticMediaImage(
                            photoRes = asset.photoRes,
                            contentDescription = ex.displayTitle(lang),
                            cornerRadius = 10.dp,
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isTa) "பயிற்சி ${idx + 1} / ${selectedDay.exerciseIds.size}" else "Activity ${idx + 1} of ${selectedDay.exerciseIds.size}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryPurple
                            )
                            Text(
                                text = ex.displayTitle(lang),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = TitleDark
                            )
                            Text(
                                text = "${ex.durationMinutes} min · ${ex.displayIntensity(lang)}",
                                fontSize = 11.sp,
                                color = SubtitleMuted
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = if (isTa) "▶ வீடியோ & தொடங்கு" else "▶ Start & Video",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryPurple,
                                    modifier = Modifier.clickable { onStartSession(ex, selectedDay.dayNumber) }
                                )
                                Text(
                                    text = if (isTa) "விவரங்கள்" else "Details",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TealAccent,
                                    modifier = Modifier.clickable { onOpenDetails(ex) }
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Full 7-Day Varied Overview Card (2 activities per day at a glance)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            border = BorderStroke(1.dp, FieldBorder)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = if (isTa) "முழு வார அட்டவணை (நாள் ஒன்றுக்கு 2 பயிற்சிகள்)" else "Full Week At-a-Glance (2 Activities / Day)",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TitleDark
                )
                Spacer(modifier = Modifier.height(8.dp))
                uiState.weeklyPlan.forEach { day ->
                    val items = day.exerciseIds.mapNotNull { PcosExerciseCatalog.findById(it) }
                    val isSelected = day.dayNumber == uiState.selectedPlanDayNumber
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) SoftPurpleBg else SplashBackground)
                            .clickable { onSelectDay(day.dayNumber) }
                            .padding(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${day.displayDayLabel(lang)} · ${day.displayFocusTitle(lang)}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) PrimaryPurple else TitleDark,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = if (day.isRestDay) {
                                    if (isTa) "ஓய்வு (2)" else "Rest (2)"
                                } else {
                                    "2/day"
                                },
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (day.isRestDay) Color(0xFF2E7D32) else PrimaryPurple
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = items.joinToString("  •  ") { it.displayTitle(lang) },
                            fontSize = 11.sp,
                            color = SubtitleMuted,
                            lineHeight = 15.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GuidedPcosExerciseCard(
    exercise: GuidedExerciseItem,
    lang: String,
    isCompletedToday: Boolean = false,
    personalizedReason: String? = null,
    onOpenDetails: () -> Unit,
    onStartSession: () -> Unit,
    onLogCompletedClick: () -> Unit
) {
    val isTa = lang == "ta"
    val asset = exercise.resolvedMediaAsset()
    var quickExpanded by remember { mutableStateOf(false) }
    var showInlineVideo by remember { mutableStateOf(false) }
    var showStickFigureSecondary by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpenDetails() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        border = BorderStroke(
            1.dp,
            if (isCompletedToday) Color(0xFF4CAF50) else FieldBorder
        )
    ) {
        Column {
            if (showInlineVideo && asset.hasEmbeddedVideo) {
                Box(modifier = Modifier.padding(10.dp)) {
                    VerifiedVideoDemonstrationCard(
                        asset = asset,
                        title = exercise.displayTitle(lang),
                        isTamil = isTa,
                        autoPlay = true
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = { showInlineVideo = false }) {
                        Text(
                            text = if (isTa) "புகைப்படத்திற்கு திரும்பு" else "Switch to Photo View",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = PrimaryPurple
                        )
                    }
                }
            } else {
                // 1. REAL VERIFIED EXERCISE PHOTOGRAPH WITH PLAY VIDEO ACTION
                RealisticMediaImage(
                    photoRes = asset.photoRes,
                    contentDescription = exercise.displayTitle(lang),
                    cornerRadius = 16.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f),
                    overlayContent = {
                        // Category pill bottom-left
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(10.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.Black.copy(alpha = 0.65f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (isTa) exercise.category.titleTa else exercise.category.shortEn,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }

                        // Video Play button or Completed badge top-right
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (asset.hasEmbeddedVideo) {
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(PrimaryPurple)
                                        .clickable { showInlineVideo = true }
                                        .padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_sparkles_white),
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (isTa) "▶ வீடியோ பார்" else "▶ Play Video",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                            if (isCompletedToday) {
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFF2E7D32))
                                        .padding(horizontal = 8.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_check_circle),
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (isTa) "முடிந்தது" else "Done",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                )
            }

            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${exercise.durationMinutes} ${if (isTa) "நிமிடம்" else "min"} · ${exercise.displayIntensity(lang)}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PrimaryPurple
                    )
                    Text(
                        text = "${exercise.setsCount} ${if (isTa) "சுற்று" else "sets"} · ${exercise.restSeconds}s ${if (isTa) "ஓய்வு" else "rest"}",
                        fontSize = 11.sp,
                        color = SubtitleMuted
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = exercise.displayTitle(lang),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TitleDark
                )
                Text(
                    text = exercise.secondaryTitle(lang),
                    fontSize = 11.sp,
                    color = SubtitleMuted
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = exercise.displaySummary(lang),
                    fontSize = 12.sp,
                    color = TitleDark.copy(alpha = 0.85f),
                    lineHeight = 18.sp
                )

                if (!personalizedReason.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(SoftPurpleBg)
                            .padding(horizontal = 10.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = if (isTa) "உங்களுக்காகத் தேர்ந்தெடுக்கப்பட்டது: $personalizedReason" else "Why it fits your records: $personalizedReason",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = PrimaryPurpleDark,
                            lineHeight = 15.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Primary Actions Row: Start Exercise + View Details
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onStartSession,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_arrow_right),
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isTa) "தொடங்கு" else "Start Exercise",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    OutlinedButton(
                        onClick = onOpenDetails,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, PrimaryPurple),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = if (isTa) "முழு விவரங்கள்" else "View Details",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = PrimaryPurple
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(onClick = { quickExpanded = !quickExpanded }) {
                        Text(
                            text = if (quickExpanded) {
                                if (isTa) "படிகளை மறைக்க" else "Hide Quick Steps"
                            } else {
                                if (isTa) "விரைவுப் படிகள்" else "Quick Steps"
                            },
                            fontSize = 11.sp,
                            color = SubtitleMuted
                        )
                    }
                    TextButton(onClick = onLogCompletedClick) {
                        Text(
                            text = if (isTa) "✓ முடித்ததைப் பதிவு செய்" else "✓ Mark Completed",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryPurple
                        )
                    }
                }

                AnimatedVisibility(visible = quickExpanded) {
                    Column(modifier = Modifier.padding(top = 4.dp)) {
                        HorizontalDivider(color = FieldBorder)
                        Spacer(modifier = Modifier.height(8.dp))
                        exercise.displaySteps(lang).forEachIndexed { idx, step ->
                            Row(
                                modifier = Modifier.padding(vertical = 3.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .background(SoftPurpleBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("${idx + 1}", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = PrimaryPurple)
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(step, fontSize = 12.sp, color = TitleDark, lineHeight = 17.sp, modifier = Modifier.weight(1f))
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        TextButton(onClick = { showStickFigureSecondary = !showStickFigureSecondary }) {
                            Text(
                                text = if (showStickFigureSecondary) {
                                    if (isTa) "வரைபடத்தை மறைக்க" else "Hide Angle Diagram"
                                } else {
                                    if (isTa) "உடல் கோண வரைபடம் (கூடுதல்)" else "Show Secondary Angle Diagram"
                                },
                                fontSize = 11.sp,
                                color = TealAccent
                            )
                        }
                        if (showStickFigureSecondary) {
                            ExercisePoseVisualizer(
                                poseType = exercise.poseType,
                                isPlaying = true,
                                stepLabel = exercise.displaySteps(lang).firstOrNull() ?: exercise.displayTitle(lang)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ExerciseDetailFullScreenView(
    exercise: GuidedExerciseItem,
    language: String,
    onBack: () -> Unit,
    onStartGuidedSession: () -> Unit,
    onMarkCompleted: (Int, String) -> Unit
) {
    val isTa = language == "ta"
    val asset = exercise.resolvedMediaAsset()
    var showLogDialog by remember { mutableStateOf(false) }
    var showSecondaryDiagram by remember { mutableStateOf(false) }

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
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(CardSurface)
                        .border(1.dp, FieldBorder, RoundedCornerShape(12.dp))
                        .clickable { onBack() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_arrow_back),
                        contentDescription = "Back",
                        tint = TitleDark,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isTa) "பயிற்சி முழு வழிகாட்டி" else "EXERCISE DETAILS",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryPurple
                    )
                    Text(
                        text = exercise.displayTitle(language),
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = TitleDark
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 1. Real Photo or Embedded Media3 Video Demo
            VerifiedVideoDemonstrationCard(
                asset = asset,
                title = exercise.displayTitle(language),
                isTamil = isTa,
                autoPlay = false
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 2. Metrics strip: Category, Duration, Sets/Reps, Rest, Intensity
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricPillBox(
                    label = if (isTa) "நேரம்" else "Duration",
                    value = "${exercise.durationMinutes} min",
                    modifier = Modifier.weight(1f)
                )
                MetricPillBox(
                    label = if (isTa) "சுற்றுகள்" else "Sets",
                    value = "${exercise.setsCount} sets",
                    modifier = Modifier.weight(1f)
                )
                MetricPillBox(
                    label = if (isTa) "ஓய்வு" else "Rest",
                    value = "${exercise.restSeconds}s",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            DetailInfoBlock(
                heading = if (isTa) "தொடக்க நிலை (Starting Position)" else "Starting Position",
                body = exercise.displayStartingPosition(language)
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Numbered Step-by-Step Instructions
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                border = BorderStroke(1.dp, FieldBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = if (isTa) "படிப்படியான செய்முறை" else "Step-by-Step Instructions",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryPurple
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    exercise.displaySteps(language).forEachIndexed { idx, step ->
                        Row(
                            modifier = Modifier.padding(vertical = 4.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(PrimaryPurple),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("${idx + 1}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(step, fontSize = 13.sp, color = TitleDark, lineHeight = 19.sp, modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            DetailInfoBlock(
                heading = if (isTa) "சுவாச வழிகாட்டி (Breathing)" else "Breathing Instructions",
                body = exercise.displayBreathingCue(language),
                accentBg = Color(0xFFF0FDF4),
                accentColor = Color(0xFF15803D)
            )

            Spacer(modifier = Modifier.height(10.dp))

            DetailInfoBlock(
                heading = if (isTa) "தவிர்க்க வேண்டிய தவறுகள்" else "Common Mistakes to Avoid",
                body = exercise.displayCommonMistakes(language),
                accentBg = Color(0xFFFFF8E1),
                accentColor = Color(0xFF8D6E00)
            )

            Spacer(modifier = Modifier.height(10.dp))

            DetailInfoBlock(
                heading = if (isTa) "எளிய மாற்று முறை (Easier Modification)" else "Easier Modification",
                body = exercise.displayEasierMod(language)
            )

            Spacer(modifier = Modifier.height(10.dp))

            DetailInfoBlock(
                heading = if (isTa) "விருப்ப மேம்பட்ட நிலை (Optional Harder)" else "Optional Harder Variation",
                body = exercise.displayHarderVar(language)
            )

            Spacer(modifier = Modifier.height(10.dp))

            DetailInfoBlock(
                heading = if (isTa) "பாதுகாப்புக் குறிப்பு" else "Safety Note",
                body = exercise.displaySafety(language),
                accentBg = Color(0xFFFDF2F2),
                accentColor = Color(0xFFB71C1C)
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(
                onClick = { showSecondaryDiagram = !showSecondaryDiagram },
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, FieldBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (showSecondaryDiagram) {
                        if (isTa) "உடல் கோண வரைபடத்தை மறைக்க" else "Hide Secondary Posture Angle Diagram"
                    } else {
                        if (isTa) "கூடுதல் உடல் கோண வரைபடம் பார்க்க" else "View Secondary Posture Angle Diagram"
                    },
                    fontSize = 12.sp,
                    color = TitleDark
                )
            }

            if (showSecondaryDiagram) {
                Spacer(modifier = Modifier.height(8.dp))
                ExercisePoseVisualizer(
                    poseType = exercise.poseType,
                    isPlaying = true,
                    stepLabel = exercise.displaySteps(language).firstOrNull() ?: exercise.displayTitle(language)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onStartGuidedSession,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_arrow_right),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isTa) "வழிகாட்டப்பட்ட பயிற்சியைத் தொடங்கு" else "Start Guided Session",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(
                onClick = { showLogDialog = true },
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, PrimaryPurple),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(
                    text = if (isTa) "முடித்ததாகப் பதிவு செய்" else "Mark Exercise Completed",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PrimaryPurple
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showLogDialog) {
        var minsText by remember { mutableStateOf(exercise.durationMinutes.toString()) }
        var noteText by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showLogDialog = false },
            containerColor = CardSurface,
            title = { Text(if (isTa) "பயிற்சியைப் பதிவு செய்" else "Confirm Exercise Completion", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    OutlinedTextField(
                        value = minsText,
                        onValueChange = { ch -> minsText = ch.filter { it.isDigit() } },
                        label = { Text(if (isTa) "நிமிடங்கள்" else "Duration (minutes)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it },
                        label = { Text(if (isTa) "குறிப்புகள்" else "Notes (optional)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onMarkCompleted(minsText.toIntOrNull() ?: exercise.durationMinutes, noteText)
                        showLogDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)
                ) {
                    Text(if (isTa) "சேமிக்கவும்" else "Save", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogDialog = false }) {
                    Text(if (isTa) "ரத்து" else "Cancel", color = SubtitleMuted)
                }
            }
        )
    }
}

@Composable
fun GuidedExerciseSessionFullScreenView(
    exercise: GuidedExerciseItem,
    language: String,
    onClose: () -> Unit,
    onConfirmCompletion: (Int, String, String) -> Unit
) {
    val isTa = language == "ta"
    val asset = exercise.resolvedMediaAsset()
    val steps = exercise.displaySteps(language)

    var isRunning by remember(exercise.id) { mutableStateOf(true) }
    var elapsedSeconds by remember(exercise.id) { mutableIntStateOf(0) }
    var remainingSeconds by remember(exercise.id) { mutableIntStateOf(exercise.durationMinutes * 60) }
    var restCountdown by remember(exercise.id) { mutableIntStateOf(0) }
    var currentSet by remember(exercise.id) { mutableIntStateOf(1) }
    var currentStepIdx by remember(exercise.id) { mutableIntStateOf(0) }
    var showConfirmSheet by remember(exercise.id) { mutableStateOf(false) }
    var notesInput by remember(exercise.id) { mutableStateOf("") }

    LaunchedEffect(isRunning, restCountdown, exercise.id) {
        while (isRunning) {
            delay(1000L)
            if (restCountdown > 0) {
                restCountdown--
            } else {
                elapsedSeconds++
                if (remainingSeconds > 0) remainingSeconds--
            }
        }
    }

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
            // Top bar with Close/Stop gently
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
                    Text(if (isTa) "நிறுத்து / வெளியேறு" else "Stop / Exit", fontSize = 12.sp, color = TitleDark)
                }
                Text(
                    text = if (isTa) "சுற்று $currentSet / ${exercise.setsCount}" else "Set $currentSet of ${exercise.setsCount}",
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
                text = exercise.displayDuration(language),
                fontSize = 12.sp,
                color = SubtitleMuted
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Plays real video demo if verified .webm exists, otherwise clean verified photo + attribution
            VerifiedVideoDemonstrationCard(
                asset = asset,
                title = exercise.displayTitle(language),
                isTamil = isTa,
                autoPlay = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Timer & Rest Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                border = BorderStroke(1.dp, PrimaryPurple.copy(alpha = 0.25f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (restCountdown > 0) {
                        Text(
                            text = if (isTa) "ஓய்வு நேரம்" else "REST TIMER",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = TealAccent
                        )
                        Text(
                            text = String.format("%02d:%02d", restCountdown / 60, restCountdown % 60),
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Bold,
                            color = TealAccent
                        )
                        TextButton(onClick = { restCountdown = 0 }) {
                            Text(if (isTa) "ஓய்வைத் தாண்டித் தொடர" else "Skip Rest Now", fontSize = 12.sp, color = PrimaryPurple)
                        }
                    } else {
                        Text(
                            text = if (isTa) "மீதமுள்ள பயிற்சி நேரம்" else "ACTIVE SESSION TIMER",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryPurple
                        )
                        Text(
                            text = String.format("%02d:%02d", remainingSeconds / 60, remainingSeconds % 60),
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Bold,
                            color = TitleDark
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { isRunning = !isRunning },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = if (isRunning) {
                                    if (isTa) "இடைநிறுத்து" else "Pause"
                                } else {
                                    if (isTa) "தொடர்" else "Resume"
                                },
                                color = Color.White,
                                fontSize = 12.sp
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                if (currentSet < exercise.setsCount) currentSet++
                                restCountdown = exercise.restSeconds
                                isRunning = true
                            },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, TealAccent),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = if (isTa) "${exercise.restSeconds}s ஓய்வு" else "Rest ${exercise.restSeconds}s",
                                color = TealAccent,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Active Step Focus Box
            if (steps.isNotEmpty()) {
                val safeStep = steps[currentStepIdx.coerceIn(0, steps.lastIndex)]
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSurface),
                    border = BorderStroke(1.dp, FieldBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isTa) "படி ${currentStepIdx + 1} / ${steps.size}" else "Step ${currentStepIdx + 1} of ${steps.size}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryPurple
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                if (currentStepIdx > 0) {
                                    Text(
                                        text = if (isTa) "← முந்தைய" else "← Prev",
                                        fontSize = 12.sp,
                                        color = PrimaryPurple,
                                        modifier = Modifier.clickable { currentStepIdx-- }
                                    )
                                }
                                if (currentStepIdx < steps.lastIndex) {
                                    Text(
                                        text = if (isTa) "அடுத்தது →" else "Next →",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = PrimaryPurple,
                                        modifier = Modifier.clickable { currentStepIdx++ }
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(safeStep, fontSize = 14.sp, color = TitleDark, lineHeight = 20.sp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${if (isTa) "சுவாசம்: " else "Breath: "}${exercise.displayBreathingCue(language)}",
                            fontSize = 11.sp,
                            color = Color(0xFF15803D)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = if (isTa) {
                    "உடல் அசௌகரியம் இருந்தால் எப்போது வேண்டுமானாலும் நிறுத்தலாம்; கட்டாயமில்லை."
                } else {
                    "Listen to your body — pause, skip, or stop early anytime if you feel discomfort."
                },
                fontSize = 11.sp,
                color = SubtitleMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(14.dp))

            Button(
                onClick = {
                    isRunning = false
                    showConfirmSheet = true
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(
                    text = if (isTa) "பயிற்சியை முடித்து சேமி" else "Finish & Confirm Completion",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }

    if (showConfirmSheet) {
        val suggestedMins = ((elapsedSeconds + 59) / 60).coerceAtLeast(1)
        var confirmMinsText by remember { mutableStateOf(suggestedMins.toString()) }
        var confirmSetsText by remember { mutableStateOf("$currentSet / ${exercise.setsCount} sets") }

        AlertDialog(
            onDismissRequest = { showConfirmSheet = false },
            containerColor = CardSurface,
            title = {
                Text(
                    text = if (isTa) "முடித்ததை உறுதிப்படுத்துக" else "Confirm Exercise Completion",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column {
                    Text(
                        text = if (isTa) {
                            "நீங்கள் உண்மையில் செய்த நேரத்தையும் குறிப்புகளையும் சேமிக்கவும்."
                        } else {
                            "Review and confirm your completed duration before saving to history."
                        },
                        fontSize = 12.sp,
                        color = SubtitleMuted
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = confirmMinsText,
                        onValueChange = { ch -> confirmMinsText = ch.filter { it.isDigit() } },
                        label = { Text(if (isTa) "நேரம் (நிமிடங்கள்)" else "Completed Duration (minutes)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = confirmSetsText,
                        onValueChange = { confirmSetsText = it },
                        label = { Text(if (isTa) "சுற்றுகள் / அளவு" else "Sets / Reps Summary") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = notesInput,
                        onValueChange = { notesInput = it },
                        label = { Text(if (isTa) "உணர்வு / குறிப்பு" else "How did it feel? (optional)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val finalMins = confirmMinsText.toIntOrNull() ?: suggestedMins
                        onConfirmCompletion(finalMins, notesInput, confirmSetsText)
                        showConfirmSheet = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)
                ) {
                    Text(if (isTa) "உறுதி செய்து சேமி" else "Confirm & Save", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmSheet = false }) {
                    Text(if (isTa) "பயிற்சிக்குத் திரும்பு" else "Resume Instead", color = SubtitleMuted)
                }
            }
        )
    }
}

@Composable
private fun MetricPillBox(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(CardSurface)
            .border(1.dp, FieldBorder, RoundedCornerShape(12.dp))
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = label, fontSize = 10.sp, color = SubtitleMuted, fontWeight = FontWeight.Medium)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = value, fontSize = 13.sp, color = PrimaryPurple, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun DetailInfoBlock(
    heading: String,
    body: String,
    accentBg: Color = Color.White,
    accentColor: Color = PrimaryPurple
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(accentBg)
            .border(1.dp, FieldBorder, RoundedCornerShape(14.dp))
            .padding(14.dp)
    ) {
        Text(text = heading, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = accentColor)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = body, fontSize = 13.sp, color = TitleDark, lineHeight = 19.sp)
    }
}

@Composable
private fun PcosExerciseHistoryView(
    records: List<ExerciseLogRecord>,
    isTa: Boolean,
    onBrowseExercises: () -> Unit,
    onView: (ExerciseLogRecord) -> Unit,
    onUpdate: (ExerciseLogRecord) -> Unit,
    onDelete: (String) -> Unit
) {
    var editingRecord by remember { mutableStateOf<ExerciseLogRecord?>(null) }
    var deletingRecord by remember { mutableStateOf<ExerciseLogRecord?>(null) }
    var activeFilter by remember { mutableStateOf("ALL") }

    val filteredRecords = remember(records, activeFilter) {
        when (activeFilter) {
            "COMPLETED" -> records.filter { !it.completionStatus.equals("Rest Day", ignoreCase = true) }
            "REST" -> records.filter { it.completionStatus.equals("Rest Day", ignoreCase = true) }
            "LIFESTYLE" -> records.filter { it.sourceType == "LIFESTYLE_RECOVERED" }
            else -> records
        }
    }

    if (records.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(CardSurface)
                .border(1.dp, FieldBorder, RoundedCornerShape(18.dp))
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_lifestyle),
                    contentDescription = null,
                    tint = PrimaryPurple,
                    modifier = Modifier.size(34.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = if (isTa) "இதுவரை செயல்பாடுப் பதிவுகள் இல்லை" else "No physical activity records yet",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TitleDark,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (isTa) {
                        "நடை, யோகா, மூச்சு, PCOS பயிற்சி அல்லது ஓய்வு நாளைப் பதிவு செய்து உங்கள் வரலாற்றை உருவாக்குங்கள்."
                    } else {
                        "Start any activity timer or record a Rest Day to see planned vs actual durations in your persistent history."
                    },
                    fontSize = 12.sp,
                    color = SubtitleMuted,
                    textAlign = TextAlign.Center,
                    lineHeight = 17.sp
                )
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = onBrowseExercises,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)
                ) {
                    Text(if (isTa) "செயல்பாடுகளுக்குச் செல்" else "Explore Activities", color = Color.White)
                }
            }
        }
    } else {
        val totalMinutes = records.filter { !it.completionStatus.equals("Rest Day", ignoreCase = true) }.sumOf { it.durationMinutes }
        val restDaysCount = records.count { it.completionStatus.equals("Rest Day", ignoreCase = true) }
        val activeDates = records.map { it.date }.distinct().size

        // Summary Header
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SoftPurpleBg),
            border = BorderStroke(1.dp, PrimaryPurple.copy(alpha = 0.25f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${records.size}", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = PrimaryPurple)
                    Text(if (isTa) "பதிவுகள்" else "Total Logs", fontSize = 10.sp, color = SubtitleMuted)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${totalMinutes}m", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = PrimaryPurple)
                    Text(if (isTa) "மொத்த நேரம்" else "Completed", fontSize = 10.sp, color = SubtitleMuted)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("$activeDates", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = PrimaryPurple)
                    Text(if (isTa) "நாட்கள்" else "Days", fontSize = 10.sp, color = SubtitleMuted)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("$restDaysCount", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = PrimaryPurpleDark)
                    Text(if (isTa) "ஓய்வு" else "Rest Days", fontSize = 10.sp, color = SubtitleMuted)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                "ALL" to if (isTa) "அனைத்தும் (${records.size})" else "All (${records.size})",
                "COMPLETED" to if (isTa) "செய்தவை" else "Activities",
                "REST" to if (isTa) "ஓய்வு நாட்கள்" else "Rest Days ($restDaysCount)",
                "LIFESTYLE" to if (isTa) "பழைய பதிவுகள்" else "Lifestyle History"
            ).forEach { (key, lbl) ->
                val active = activeFilter == key
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (active) PrimaryPurple else CardSurface)
                        .border(1.dp, if (active) PrimaryPurple else FieldBorder, RoundedCornerShape(14.dp))
                        .clickable { activeFilter = key }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(lbl, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (active) Color.White else TitleDark)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            filteredRecords.forEach { log ->
                val isRest = log.completionStatus.equals("Rest Day", ignoreCase = true)
                val planned = if (log.plannedDurationMinutes > 0) log.plannedDurationMinutes else log.durationMinutes
                val actualReadable = PcosPhysicalActivityHelper.formatDurationReadable(
                    durationMinutes = log.durationMinutes,
                    actualSeconds = log.actualDurationSeconds,
                    isRestDay = isRest
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(CardSurface)
                        .border(1.dp, FieldBorder, RoundedCornerShape(16.dp))
                        .padding(14.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isRest) WarmNoticeBg else SoftGreenBg)
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = "${log.completionStatus} · ${log.activityType}",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isRest) WarmNoticeText else TealAccent
                                    )
                                }
                                if (log.sourceType == "LIFESTYLE_RECOVERED") {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(SoftPurpleBg)
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text("Lifestyle", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = PrimaryPurple)
                                    }
                                }
                            }
                            Text(
                                text = log.date,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = SubtitleMuted
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (isTa && log.tamilName.isNotBlank()) log.tamilName else log.exerciseName,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TitleDark
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (isRest) {
                                if (isTa) "ஓய்வு நாள் · கட்டாயப் பயிற்சி இல்லை" else "Status: Rest Day · Balanced recovery"
                            } else {
                                if (isTa) {
                                    "திட்டமிட்டது: ${planned}m · செய்தது: $actualReadable"
                                } else {
                                    "Planned: ${planned} min · Actual: $actualReadable"
                                }
                            },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = PrimaryPurpleDark
                        )
                        if (log.notes.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = log.notes, fontSize = 11.sp, color = SubtitleMuted, lineHeight = 15.sp)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            TextButton(onClick = { onView(log) }) {
                                Text(if (isTa) "பார்" else "View", color = TealAccent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                            TextButton(onClick = { editingRecord = log }) {
                                Text(if (isTa) "திருத்து" else "Edit", color = PrimaryPurple, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                            TextButton(onClick = { deletingRecord = log }) {
                                Text(if (isTa) "நீக்கு" else "Delete", color = Color(0xFFC62828), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }

    val targetEdit = editingRecord
    if (targetEdit != null) {
        val isRestEdit = targetEdit.completionStatus.equals("Rest Day", ignoreCase = true)
        var minsText by remember(targetEdit.id) { mutableStateOf(targetEdit.durationMinutes.toString()) }
        var dateText by remember(targetEdit.id) { mutableStateOf(targetEdit.date) }
        var notesText by remember(targetEdit.id) { mutableStateOf(targetEdit.notes) }

        AlertDialog(
            onDismissRequest = { editingRecord = null },
            containerColor = CardSurface,
            title = { Text(if (isTa) "பதிவைத் திருத்துக" else "Edit Activity Record", fontWeight = FontWeight.Bold, color = TitleDark) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(targetEdit.exerciseName, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = PrimaryPurple)
                    OutlinedTextField(
                        value = dateText,
                        onValueChange = { dateText = it },
                        label = { Text(if (isTa) "தேதி" else "Date") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (!isRestEdit) {
                        OutlinedTextField(
                            value = minsText,
                            onValueChange = { ch -> minsText = ch.filter { it.isDigit() } },
                            label = { Text(if (isTa) "முடித்த நேரம் (நிமிடங்கள்)" else "Completed Duration (minutes)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    OutlinedTextField(
                        value = notesText,
                        onValueChange = { notesText = it },
                        label = { Text(if (isTa) "குறிப்புகள்" else "Notes") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val finalMins = if (isRestEdit) 0 else (minsText.toIntOrNull() ?: targetEdit.durationMinutes).coerceIn(1, 240)
                        onUpdate(
                            targetEdit.copy(
                                date = dateText.trim().ifBlank { targetEdit.date },
                                durationMinutes = finalMins,
                                actualDurationSeconds = finalMins * 60,
                                notes = notesText.trim()
                            )
                        )
                        editingRecord = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)
                ) {
                    Text(if (isTa) "சேமிக்கவும்" else "Update", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingRecord = null }) {
                    Text(if (isTa) "ரத்து" else "Cancel", color = SubtitleMuted)
                }
            }
        )
    }

    val targetDelete = deletingRecord
    if (targetDelete != null) {
        AlertDialog(
            onDismissRequest = { deletingRecord = null },
            containerColor = CardSurface,
            title = { Text(if (isTa) "பதிவை நீக்கவா?" else "Delete Activity Record?", fontWeight = FontWeight.Bold, color = TitleDark) },
            text = {
                Text(
                    text = "${targetDelete.exerciseName} (${targetDelete.date}) will be permanently removed.",
                    fontSize = 13.sp,
                    color = SubtitleMuted
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDelete(targetDelete.id)
                        deletingRecord = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828))
                ) {
                    Text(if (isTa) "நீக்கு" else "Delete", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingRecord = null }) {
                    Text(if (isTa) "ரத்து" else "Cancel", color = SubtitleMuted)
                }
            }
        )
    }
}
