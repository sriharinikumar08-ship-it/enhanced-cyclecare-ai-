package com.simats.enhancedcyclecareai.ui.screens.guidance

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simats.enhancedcyclecareai.R
import com.simats.enhancedcyclecareai.domain.guidance.ActivityPermissionStatus
import com.simats.enhancedcyclecareai.domain.guidance.PcosPhysicalActivityHelper
import com.simats.enhancedcyclecareai.domain.guidance.StepSensorAvailability
import com.simats.enhancedcyclecareai.domain.guidance.WalkingCompletionStatus
import com.simats.enhancedcyclecareai.domain.guidance.WalkingDailyState
import com.simats.enhancedcyclecareai.domain.guidance.WalkingDayRecord
import com.simats.enhancedcyclecareai.domain.guidance.WalkingSessionRecord
import com.simats.enhancedcyclecareai.domain.guidance.WalkingStepCounterReducer
import com.simats.enhancedcyclecareai.ui.components.RealisticMediaImage
import com.simats.enhancedcyclecareai.ui.theme.CardSurface
import com.simats.enhancedcyclecareai.ui.theme.FieldBorder
import com.simats.enhancedcyclecareai.ui.theme.PrimaryPurple
import com.simats.enhancedcyclecareai.ui.theme.PrimaryPurpleDark
import com.simats.enhancedcyclecareai.ui.theme.SoftGreenBg
import com.simats.enhancedcyclecareai.ui.theme.SoftPurpleBg
import com.simats.enhancedcyclecareai.ui.theme.SubtitleMuted
import com.simats.enhancedcyclecareai.ui.theme.TealAccent
import com.simats.enhancedcyclecareai.ui.theme.TitleDark
import com.simats.enhancedcyclecareai.ui.theme.WarmNoticeBg
import com.simats.enhancedcyclecareai.ui.theme.WarmNoticeBorder
import com.simats.enhancedcyclecareai.ui.theme.WarmNoticeText

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WalkingStepCounterPanel(
    walkingState: WalkingDailyState,
    sensorAvailability: StepSensorAvailability,
    permissionStatus: ActivityPermissionStatus,
    sessionDisplaySeconds: Int,
    dayHistory: List<WalkingDayRecord>,
    sessions: List<WalkingSessionRecord>,
    isTa: Boolean,
    onRequestPermission: () -> Unit,
    onOpenPermissionSettings: () -> Unit,
    onSelectGoal: (Int) -> Unit,
    onStartWalking: () -> Unit,
    onPauseWalking: () -> Unit,
    onResumeWalking: () -> Unit,
    onFinishWalking: () -> Unit
) {
    var showCustomGoalDialog by remember { mutableStateOf(false) }

    val sensorReady = permissionStatus != ActivityPermissionStatus.DENIED &&
        sensorAvailability != StepSensorAvailability.UNAVAILABLE
    val activeSession = walkingState.activeSession

    // Preserve the exact existing Walking photo card styling and CycleCare AI pink theme
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        border = BorderStroke(1.dp, FieldBorder)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Existing Walking photo banner (zero video attachment)
            RealisticMediaImage(
                photoRes = R.drawable.photo_ex_walking,
                contentDescription = if (isTa) "நடைபயிற்சி" else "Walking",
                cornerRadius = 16.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f),
                overlayContent = {
                    val statusBadge = when (walkingState.completionStatus) {
                        WalkingCompletionStatus.EXCEEDED -> if (isTa) "இலக்கு தாண்டியது" else "Goal Exceeded"
                        WalkingCompletionStatus.REACHED -> if (isTa) "இலக்கு முடிந்தது" else "Goal Reached"
                        WalkingCompletionStatus.IN_PROGRESS -> if (activeSession != null && !activeSession.isPaused) {
                            if (isTa) "நடை நடைபெறுகிறது" else "Walking Active"
                        } else if (activeSession != null && activeSession.isPaused) {
                            if (isTa) "இடைநிறுத்தம்" else "Session Paused"
                        } else {
                            if (isTa) "தானியங்கி அடி எண்ணிக்கை" else "Automatic Step Counter"
                        }
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(10.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.Black.copy(alpha = 0.65f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = statusBadge,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            )

            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Permission handling notice
                if (permissionStatus == ActivityPermissionStatus.DENIED) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(WarmNoticeBg)
                            .border(1.dp, WarmNoticeBorder, RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = if (isTa) "உடல் செயல்பாட்டு அனுமதி தேவை" else "Activity Recognition Permission Required",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = WarmNoticeText
                            )
                            Text(
                                text = if (isTa) {
                                    "உங்கள் தொலைபேசியின் உண்மையான அடிகளைத் தானாக எண்ண, உடல் செயல்பாடு (Activity Recognition) அனுமதி தேவை."
                                } else {
                                    "Enhanced CycleCare AI needs Android Activity Recognition permission to read your phone's hardware step sensor and count actual walking steps automatically."
                                },
                                fontSize = 11.sp,
                                color = WarmNoticeText,
                                lineHeight = 16.sp
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = onRequestPermission,
                                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = if (isTa) "அனுமதி வழங்கு" else "Allow Permission",
                                        fontSize = 11.sp,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                OutlinedButton(
                                    onClick = onOpenPermissionSettings,
                                    border = BorderStroke(1.dp, PrimaryPurple),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = if (isTa) "அமைப்புகள்" else "App Settings",
                                        fontSize = 11.sp,
                                        color = PrimaryPurple,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }

                // Hardware availability notice (no fake/estimated steps)
                if (sensorAvailability == StepSensorAvailability.UNAVAILABLE) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(SoftPurpleBg)
                            .border(1.dp, FieldBorder, RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = if (isTa) "படி சென்சார் கிடைக்கவில்லை" else "Automatic Step Counting Not Supported on This Device",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = TitleDark
                            )
                            Text(
                                text = if (isTa) {
                                    "இந்தச் சாதனத்தில் வன்பொருள் படி சென்சார் (Step Counter) இல்லை. போலி அல்லது மதிப்பீட்டு அடிகள் கணக்கிடப்படாது."
                                } else {
                                    "Your device does not include a hardware step counter sensor (TYPE_STEP_COUNTER / TYPE_STEP_DETECTOR), so automatic step counting cannot run here and no estimated steps are generated."
                                },
                                fontSize = 11.sp,
                                color = SubtitleMuted,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }

                // Live Step Metrics Display: Circular Progress + Stats
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(96.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            progress = { walkingState.progressFraction },
                            modifier = Modifier.size(96.dp),
                            color = PrimaryPurple,
                            trackColor = SoftPurpleBg,
                            strokeWidth = 9.dp,
                            strokeCap = StrokeCap.Round
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${walkingState.progressPercent}%",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryPurple
                            )
                            Text(
                                text = if (isTa) "இலக்கு" else "Progress",
                                fontSize = 10.sp,
                                color = SubtitleMuted
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (isTa) {
                                "இன்றைய அடிகள்: ${WalkingStepCounterReducer.formatStepCount(walkingState.todayTotalSteps)}"
                            } else {
                                "Today's Steps: ${WalkingStepCounterReducer.formatStepCount(walkingState.todayTotalSteps)}"
                            },
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = TitleDark
                        )
                        Text(
                            text = if (isTa) {
                                "தினசரி இலக்கு: ${WalkingStepCounterReducer.formatStepCount(walkingState.dailyGoalSteps)}"
                            } else {
                                "Daily Goal: ${WalkingStepCounterReducer.formatStepCount(walkingState.dailyGoalSteps)}"
                            },
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = PrimaryPurpleDark
                        )
                        Text(
                            text = if (isTa) {
                                "மீதம்: ${WalkingStepCounterReducer.formatStepCount(walkingState.remainingSteps)} அடிகள்"
                            } else {
                                "Remaining: ${WalkingStepCounterReducer.formatStepCount(walkingState.remainingSteps)} steps"
                            },
                            fontSize = 12.sp,
                            color = SubtitleMuted
                        )
                        val statusText = when (walkingState.completionStatus) {
                            WalkingCompletionStatus.EXCEEDED -> if (isTa) "நிலை: இலக்கைத் தாண்டி விட்டீர்கள்" else "Status: Goal Exceeded"
                            WalkingCompletionStatus.REACHED -> if (isTa) "நிலை: இலக்கு நிறைவடைந்தது" else "Status: Goal Completed"
                            WalkingCompletionStatus.IN_PROGRESS -> if (isTa) "நிலை: செயல்பாட்டில் உள்ளது" else "Status: In Progress"
                        }
                        Text(
                            text = statusText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (walkingState.completionStatus == WalkingCompletionStatus.IN_PROGRESS) PrimaryPurple else TealAccent
                        )
                    }
                }

                // Linear Pink Progress Bar
                LinearProgressIndicator(
                    progress = { walkingState.progressFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    color = PrimaryPurple,
                    trackColor = SoftPurpleBg
                )

                // Goal Completion / Exceeded Banner
                when (walkingState.completionStatus) {
                    WalkingCompletionStatus.REACHED -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(SoftGreenBg)
                                .border(1.dp, TealAccent.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                                .padding(12.dp)
                        ) {
                            Text(
                                text = "Congratulations! You reached your walking goal! Completed ${WalkingStepCounterReducer.formatStepCount(walkingState.todayTotalSteps)} steps (100%).",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TealAccent,
                                lineHeight = 17.sp
                            )
                        }
                    }
                    WalkingCompletionStatus.EXCEEDED -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(SoftGreenBg)
                                .border(1.dp, TealAccent.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                                .padding(12.dp)
                        ) {
                            Text(
                                text = "Great job! You have exceeded your daily walking goal! Total completed: ${WalkingStepCounterReducer.formatStepCount(walkingState.todayTotalSteps)} steps (100%).",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TealAccent,
                                lineHeight = 17.sp
                            )
                        }
                    }
                    WalkingCompletionStatus.IN_PROGRESS -> Unit
                }

                // Customizable Daily Step Goal Selector
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = if (isTa) "தினசரி நடை இலக்கைத் தேர்ந்தெடுக்கவும்:" else "Choose Daily Step Goal:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TitleDark
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        WalkingStepCounterReducer.SUGGESTED_GOALS.forEach { preset ->
                            val selected = walkingState.dailyGoalSteps == preset
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (selected) PrimaryPurple else SoftPurpleBg)
                                    .border(1.dp, if (selected) PrimaryPurple else FieldBorder, RoundedCornerShape(10.dp))
                                    .clickable { onSelectGoal(preset) }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = WalkingStepCounterReducer.formatStepCount(preset),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) Color.White else TitleDark
                                )
                            }
                        }
                        val isCustom = walkingState.dailyGoalSteps !in WalkingStepCounterReducer.SUGGESTED_GOALS
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isCustom) PrimaryPurple else CardSurface)
                                .border(1.dp, PrimaryPurple, RoundedCornerShape(10.dp))
                                .clickable { showCustomGoalDialog = true }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = if (isCustom) "Custom (${WalkingStepCounterReducer.formatStepCount(walkingState.dailyGoalSteps)})" else "Custom",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isCustom) Color.White else PrimaryPurple
                            )
                        }
                    }
                }

                HorizontalDivider(color = FieldBorder)

                // Start / Pause / Resume / Finish Walking Session Controls
                if (activeSession == null) {
                    Button(
                        onClick = onStartWalking,
                        enabled = sensorReady,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrimaryPurple,
                            disabledContainerColor = FieldBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text(
                            text = if (isTa) "நடைபயிற்சியைத் தொடங்கு" else "Start Walking",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(SoftPurpleBg)
                            .border(1.dp, PrimaryPurple.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                            .padding(12.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (activeSession.isPaused) "Walking Session Paused" else "Active Walking Session",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryPurpleDark
                                )
                                Text(
                                    text = "Started ${WalkingStepCounterReducer.formatTimeOfDay(activeSession.startTimeMillis)}",
                                    fontSize = 11.sp,
                                    color = SubtitleMuted
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("SESSION STEPS", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = PrimaryPurple)
                                    Text(
                                        text = WalkingStepCounterReducer.formatStepCount(walkingState.currentSessionSteps()),
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TitleDark
                                    )
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("ACTIVE TIME", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SubtitleMuted)
                                    Text(
                                        text = PcosPhysicalActivityHelper.formatTimerMmSs(sessionDisplaySeconds),
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TitleDark
                                    )
                                }
                            }

                            if (activeSession.isPaused) {
                                Text(
                                    text = "Paused: unrelated steps are excluded until you resume.",
                                    fontSize = 11.sp,
                                    color = SubtitleMuted
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (activeSession.isPaused) {
                                    Button(
                                        onClick = onResumeWalking,
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Resume Walking", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                    }
                                } else {
                                    OutlinedButton(
                                        onClick = onPauseWalking,
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, PrimaryPurple),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Pause Walking", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PrimaryPurple)
                                    }
                                }

                                Button(
                                    onClick = onFinishWalking,
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = TealAccent),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Finish Walking", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Daily Walking & Session History Card
    if (dayHistory.isNotEmpty() || sessions.isNotEmpty()) {
        Spacer(modifier = Modifier.height(12.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            border = BorderStroke(1.dp, FieldBorder)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (isTa) "தினசரி நடை வரலாறு" else "Daily Walking History",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TitleDark
                )

                dayHistory.take(7).forEach { day ->
                    val statusTag = when {
                        day.goalExceeded -> "Exceeded"
                        day.goalReached -> "Completed"
                        else -> "In Progress"
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(SoftPurpleBg.copy(alpha = 0.55f))
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(day.dateKey, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TitleDark)
                            Text(
                                text = "Goal: ${WalkingStepCounterReducer.formatStepCount(day.goalSteps)} · ${day.sessionCount} sessions",
                                fontSize = 11.sp,
                                color = SubtitleMuted
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "${WalkingStepCounterReducer.formatStepCount(day.totalSteps)} steps",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryPurple
                            )
                            Text(
                                text = statusTag,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (day.goalReached) TealAccent else SubtitleMuted
                            )
                        }
                    }
                }

                if (sessions.isNotEmpty()) {
                    HorizontalDivider(color = FieldBorder)
                    Text(
                        text = if (isTa) "சமீபத்திய நடை அமர்வுகள்" else "Recorded Walking Sessions",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TitleDark
                    )
                    sessions.take(5).forEach { s ->
                        val startStr = WalkingStepCounterReducer.formatTimeOfDay(s.startTimeMillis)
                        val endStr = WalkingStepCounterReducer.formatTimeOfDay(s.endTimeMillis)
                        val durStr = PcosPhysicalActivityHelper.formatTimerMmSs(s.durationSeconds)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${s.dateDisplay} · $startStr – $endStr",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TitleDark
                                )
                                Text(
                                    text = "Duration: $durStr · Goal ${WalkingStepCounterReducer.formatStepCount(s.goalStepsAtTime)}",
                                    fontSize = 10.sp,
                                    color = SubtitleMuted
                                )
                            }
                            Text(
                                text = "${WalkingStepCounterReducer.formatStepCount(s.sessionSteps)} steps",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryPurple
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCustomGoalDialog) {
        var goalInput by remember { mutableStateOf(walkingState.dailyGoalSteps.toString()) }
        var errorText by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showCustomGoalDialog = false },
            containerColor = CardSurface,
            title = {
                Text("Set Custom Step Goal", fontWeight = FontWeight.Bold, color = TitleDark)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Enter a daily target between 100 and 100,000 steps:",
                        fontSize = 12.sp,
                        color = SubtitleMuted
                    )
                    OutlinedTextField(
                        value = goalInput,
                        onValueChange = {
                            goalInput = it.filter { ch -> ch.isDigit() }
                            errorText = null
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        label = { Text("Daily step goal") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryPurple,
                            unfocusedBorderColor = FieldBorder
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    errorText?.let {
                        Text(it, fontSize = 11.sp, color = Color(0xFFC62828))
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val parsed = goalInput.toIntOrNull()
                        if (parsed == null || parsed < WalkingStepCounterReducer.MIN_CUSTOM_GOAL || parsed > WalkingStepCounterReducer.MAX_CUSTOM_GOAL) {
                            errorText = "Please enter a valid target (100 – 100,000 steps)."
                        } else {
                            onSelectGoal(parsed)
                            showCustomGoalDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Save Goal", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCustomGoalDialog = false }) {
                    Text("Cancel", color = SubtitleMuted)
                }
            }
        )
    }
}
