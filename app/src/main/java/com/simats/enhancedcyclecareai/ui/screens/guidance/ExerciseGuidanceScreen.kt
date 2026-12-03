package com.simats.enhancedcyclecareai.ui.screens.guidance
import com.simats.enhancedcyclecareai.ui.theme.ElevatedCardSurface
import com.simats.enhancedcyclecareai.ui.theme.CardSurface

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.runtime.DisposableEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.simats.enhancedcyclecareai.R
import com.simats.enhancedcyclecareai.data.session.SessionManager.UserExperienceType
import com.simats.enhancedcyclecareai.ui.components.AppBottomNavigationBar
import com.simats.enhancedcyclecareai.ui.components.TopBarOverflowMenu
import com.simats.enhancedcyclecareai.ui.theme.BadgeBackground
import com.simats.enhancedcyclecareai.ui.theme.FieldBorder
import com.simats.enhancedcyclecareai.ui.theme.PrimaryPurple
import com.simats.enhancedcyclecareai.ui.theme.PrimaryPurpleDark
import com.simats.enhancedcyclecareai.ui.theme.SoftPurpleBg
import com.simats.enhancedcyclecareai.ui.theme.SplashBackground
import com.simats.enhancedcyclecareai.ui.theme.SubtitleMuted
import com.simats.enhancedcyclecareai.ui.theme.TealAccent
import com.simats.enhancedcyclecareai.ui.theme.TitleDark

@Composable
fun ExerciseGuidanceScreen(
    initialFocus: String? = null,
    modifier: Modifier = Modifier,
    viewModel: ExerciseGuidanceViewModel = viewModel(),
    onNavigateBack: () -> Unit = {},
    onNavigateTab: (String) -> Unit = {},
    onNavigateToLogMovement: () -> Unit = {},
    onNavigateToAiAssistant: () -> Unit = {}
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()
    val lifecycleOwner = LocalLifecycleOwner.current
    val activityRecognitionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.initWalkingTracker(context)
            Toast.makeText(context, "Step counter permission enabled!", Toast.LENGTH_SHORT).show()
        } else {
            viewModel.initWalkingTracker(context)
            Toast.makeText(
                context,
                "Permission denied. Enable Physical Activity permission in App Settings to count steps.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    viewModel.loadExerciseGuidance(context)
                    viewModel.initWalkingTracker(context)
                }
                Lifecycle.Event.ON_PAUSE -> {
                    viewModel.stopWalkingTracker()
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            viewModel.stopWalkingTracker()
        }
    }

    LaunchedEffect(initialFocus) {
        viewModel.loadExerciseGuidance(context, initialFocus)
    }

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is ExerciseGuidanceUiEvent.NavigateBack -> onNavigateBack()
                is ExerciseGuidanceUiEvent.NavigateToLogMovement -> onNavigateToLogMovement()
                is ExerciseGuidanceUiEvent.NavigateToAiAssistant -> onNavigateToAiAssistant()
                is ExerciseGuidanceUiEvent.ShowToast -> Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SplashBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 68.dp)
                .padding(horizontal = 20.dp)
                .verticalScroll(scrollState)
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            // --- Top App Bar ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, FieldBorder, RoundedCornerShape(12.dp))
                        .clickable { viewModel.onNavigateBack() },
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
                        text = if (uiState.experienceType == UserExperienceType.PCOS_SUPPORTIVE_CARE) {
                            "PCOS SUPPORTIVE CARE • PHYSICAL ACTIVITY"
                        } else {
                            "GENERAL MENSTRUAL HEALTH • WELLNESS"
                        },
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryPurple,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = uiState.pageTitle,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TitleDark
                    )
                }

                TopBarOverflowMenu(
                    screenName = uiState.pageTitle,
                    onNavigateHome = { onNavigateTab("Home") }
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // --- Experience Badge ---
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(if (uiState.experienceType == UserExperienceType.PCOS_SUPPORTIVE_CARE) SoftPurpleBg else Color(0xFFE8F5E9))
                    .border(
                        1.dp,
                        if (uiState.experienceType == UserExperienceType.PCOS_SUPPORTIVE_CARE) PrimaryPurple.copy(alpha = 0.4f) else Color(0xFF81C784),
                        RoundedCornerShape(20.dp)
                    )
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(id = if (uiState.experienceType == UserExperienceType.PCOS_SUPPORTIVE_CARE) R.drawable.ic_sparkles else R.drawable.ic_lifestyle),
                    contentDescription = null,
                    tint = if (uiState.experienceType == UserExperienceType.PCOS_SUPPORTIVE_CARE) PrimaryPurple else Color(0xFF2E7D32),
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = uiState.experienceBadge,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (uiState.experienceType == UserExperienceType.PCOS_SUPPORTIVE_CARE) PrimaryPurpleDark else Color(0xFF1B5E20)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (uiState.experienceType == UserExperienceType.PCOS_SUPPORTIVE_CARE) {
                PcosExerciseLibraryContent(
                    uiState = uiState,
                    onLanguageSelected = { lang -> viewModel.setLanguage(context, lang) },
                    onSectionSelected = { sec -> viewModel.selectSection(sec) },
                    onCategorySelected = { cat -> viewModel.selectPcosCategory(cat) },
                    onSelectPlanDay = { day -> viewModel.selectPlanDay(day) },
                    onToggleWeeklyExerciseDone = { day, id, done ->
                        viewModel.toggleWeeklyExerciseDone(context, day, id, done)
                    },
                    onOpenDetails = { item -> viewModel.openExerciseDetails(item) },
                    onStartSession = { item, day -> viewModel.startGuidedSession(item, day) },
                    onLogExerciseCompleted = { item, mins, notes, day ->
                        viewModel.logCompletedExercise(context, item, mins, notes, day)
                    },
                    onUpdateHistoryItem = { updated -> viewModel.updateExerciseHistoryItem(context, updated) },
                    onDeleteHistoryItem = { id -> viewModel.deleteExerciseHistoryItem(context, id) },
                    onSelectPhysicalCategory = { cat -> viewModel.selectPhysicalCategory(cat) },
                    onSetDuration = { id, mins -> viewModel.setExerciseDuration(id, mins) },
                    onToggleSelectActivity = { item -> viewModel.toggleActivitySelection(item) },
                    onClearQueue = { viewModel.clearSelectedQueue() },
                    onStartSelectedQueue = { viewModel.startSelectedQueueSession() },
                    onRecordRestDay = { dateIso, note -> viewModel.recordRestDay(context, dateIso, note) },
                    onSelectBreathingPractice = { id -> viewModel.selectBreathingPractice(id) },
                    onLogBreathingPractice = { practice, mins -> viewModel.logBreathingPractice(context, practice, mins) },
                    onViewHistoryItem = { record -> viewModel.openHistoryDetail(record) },
                    onRequestWalkingPermission = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                            activityRecognitionLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION)
                        }
                    },
                    onOpenWalkingSettings = {
                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = Uri.fromParts("package", context.packageName, null)
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK
                        }
                        runCatching { context.startActivity(intent) }
                    },
                    onSelectWalkingGoal = { goal -> viewModel.setWalkingGoal(context, goal) },
                    onStartWalkingSession = { viewModel.startWalkingSession(context) },
                    onPauseWalkingSession = { viewModel.pauseWalkingSession(context) },
                    onResumeWalkingSession = { viewModel.resumeWalkingSession(context) },
                    onFinishWalkingSession = { viewModel.finishWalkingSession(context) }
                )
                Spacer(modifier = Modifier.height(14.dp))
            }

            // --- Medical & Educational Disclaimer Card ---
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                border = BorderStroke(1.dp, FieldBorder)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFFF3E0)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_clipboard_info),
                            contentDescription = null,
                            tint = Color(0xFFE65100),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "SUPPORTIVE GUIDANCE ONLY",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFE65100),
                            letterSpacing = 0.5.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = uiState.disclaimer,
                            fontSize = 12.sp,
                            color = TitleDark.copy(alpha = 0.85f),
                            lineHeight = 17.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (uiState.experienceType != UserExperienceType.PCOS_SUPPORTIVE_CARE) {
                // --- Category Filter Chips ---
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    uiState.categories.forEach { category ->
                        val isSelected = uiState.selectedFilter.equals(category, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(if (isSelected) PrimaryPurple else CardSurface)
                                .border(
                                    1.dp,
                                    if (isSelected) PrimaryPurple else FieldBorder,
                                    RoundedCornerShape(20.dp)
                                )
                                .clickable { viewModel.onFilterSelected(category) }
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = category,
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.White else TitleDark
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // --- Exercise Routines List ---
                Text(
                    text = "Recommended Routines (${uiState.filteredRoutines.size})",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TitleDark
                )

                Spacer(modifier = Modifier.height(12.dp))

                uiState.filteredRoutines.forEach { routine ->
                    ExerciseRoutineCard(routine = routine)
                    Spacer(modifier = Modifier.height(14.dp))
                }

                Spacer(modifier = Modifier.height(12.dp))
            }

            // --- Action Buttons ---
            // 1. Log Today's Movement -> Lifestyle Tracker
            OutlinedButton(
                onClick = { viewModel.onLogMovement() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, PrimaryPurple),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = CardSurface,
                    contentColor = PrimaryPurple
                )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_lifestyle),
                        contentDescription = null,
                        tint = PrimaryPurple,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Log Today's Movement & Activity",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 2. Ask AI Assistant for Custom Routines
            Button(
                onClick = { viewModel.onAskAiAssistant() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryPurple,
                    contentColor = Color.White
                )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_sparkles_white),
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Ask AI Assistant About Exercise",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))
        }

        AppBottomNavigationBar(
            selectedTab = "Insights",
            onTabSelected = onNavigateTab,
            modifier = Modifier.align(Alignment.BottomCenter)
        )

        val detailExercise = uiState.selectedDetailExercise
        val activeTimer = uiState.timerState
        val viewingHistory = uiState.viewingHistoryRecord

        BackHandler(enabled = activeTimer != null || detailExercise != null || viewingHistory != null) {
            when {
                activeTimer != null -> viewModel.closeGuidedSession()
                detailExercise != null -> viewModel.closeExerciseDetails()
                viewingHistory != null -> viewModel.openHistoryDetail(null)
            }
        }

        if (detailExercise != null) {
            ExerciseDetailFullScreenView(
                exercise = detailExercise,
                language = uiState.selectedLanguage,
                onBack = { viewModel.closeExerciseDetails() },
                onStartGuidedSession = { viewModel.startGuidedSession(detailExercise, uiState.selectedPlanDayNumber) },
                onMarkCompleted = { mins, notes ->
                    viewModel.logCompletedExercise(context, detailExercise, mins, notes, uiState.selectedPlanDayNumber)
                    viewModel.closeExerciseDetails()
                }
            )
        }

        if (activeTimer != null && !activeTimer.isFinished) {
            MultiActivityTimerSessionOverlay(
                timerState = activeTimer,
                language = uiState.selectedLanguage,
                onPause = { viewModel.pauseTimer() },
                onResume = { viewModel.resumeTimer() },
                onFinishCurrent = { notes -> viewModel.finishCurrentTimerActivityAndSave(context, notes) },
                onClose = { viewModel.closeGuidedSession() }
            )
        }

        if (viewingHistory != null) {
            ActivityHistoryDetailDialog(
                record = viewingHistory,
                isTa = uiState.selectedLanguage == "ta",
                onDismiss = { viewModel.openHistoryDetail(null) },
                onEditClick = { viewModel.openHistoryDetail(null) }
            )
        }
    }
}

@Composable
private fun ExerciseRoutineCard(
    routine: ExerciseRoutineItem,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        border = BorderStroke(1.dp, FieldBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Row: Category Badge + Intensity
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
                        text = routine.category,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PrimaryPurple
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(SoftPurpleBg)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = routine.intensity,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = PrimaryPurpleDark
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Routine Title
            Text(
                text = routine.title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TitleDark
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Duration & Reps Row
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_clock),
                    contentDescription = null,
                    tint = SubtitleMuted,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = routine.durationOrReps,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = SubtitleMuted
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Description
            Text(
                text = routine.description,
                fontSize = 13.sp,
                color = TitleDark.copy(alpha = 0.85f),
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Step-by-Step Instructions
            Text(
                text = "HOW TO PERFORM:",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = SubtitleMuted,
                letterSpacing = 0.5.sp
            )
            Spacer(modifier = Modifier.height(6.dp))

            routine.steps.forEachIndexed { index, step ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(SoftPurpleBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${index + 1}",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryPurple
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = step,
                        fontSize = 12.sp,
                        color = TitleDark,
                        lineHeight = 17.sp,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // "Why it helps" block
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(ElevatedCardSurface)
                    .border(1.dp, PrimaryPurple.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                    .padding(12.dp)
            ) {
                Row(verticalAlignment = Alignment.Top) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_check_circle),
                        contentDescription = null,
                        tint = PrimaryPurple,
                        modifier = Modifier
                            .size(16.dp)
                            .padding(top = 2.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "WHY IT HELPS:",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryPurple,
                            letterSpacing = 0.5.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = routine.whyItHelps,
                            fontSize = 12.sp,
                            color = TitleDark,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }
    }
}
