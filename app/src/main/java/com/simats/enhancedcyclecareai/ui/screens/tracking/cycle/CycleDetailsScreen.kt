package com.simats.enhancedcyclecareai.ui.screens.tracking.cycle
import com.simats.enhancedcyclecareai.ui.theme.PrivacyCardBorder
import com.simats.enhancedcyclecareai.ui.theme.CardSurface

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import com.simats.enhancedcyclecareai.R
import com.simats.enhancedcyclecareai.ui.components.TopBarOverflowMenu
import com.simats.enhancedcyclecareai.ui.theme.BadgeBackground
import com.simats.enhancedcyclecareai.ui.theme.FieldBorder
import com.simats.enhancedcyclecareai.ui.theme.PrimaryPurple
import com.simats.enhancedcyclecareai.ui.theme.PrivacyCardBg
import com.simats.enhancedcyclecareai.ui.theme.SoftPinkBg
import com.simats.enhancedcyclecareai.ui.theme.SoftPurpleBg
import com.simats.enhancedcyclecareai.ui.theme.SplashBackground
import com.simats.enhancedcyclecareai.ui.theme.SubtitleMuted
import com.simats.enhancedcyclecareai.ui.theme.TitleDark

@Composable
fun CycleDetailsScreen(
    modifier: Modifier = Modifier,
    viewModel: CycleDetailsViewModel = viewModel(),
    onNavigateBack: () -> Unit = {},
    onNavigateTab: (String) -> Unit = {},
    onNavigateToCycleTracking: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val selectedTab by viewModel.selectedTab.collectAsState()
    val selectedRecordForDetails by viewModel.selectedRecordForDetails.collectAsState()
    val selectedRecordForDelete by viewModel.selectedRecordForDelete.collectAsState()
    val isDeleting by viewModel.isDeleting.collectAsState()
    val showFullHistory by viewModel.showFullHistory.collectAsState()

    val context = LocalContext.current
    val scrollState = rememberScrollState()

    LaunchedEffect(Unit) {
        viewModel.loadCycleDetails(context)
        viewModel.uiEvent.collect { event ->
            when (event) {
                is CycleDetailsUiEvent.NavigateBack -> onNavigateBack()
                is CycleDetailsUiEvent.NavigateToCycleTracking -> onNavigateToCycleTracking()
                is CycleDetailsUiEvent.ShowToast -> Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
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
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp)
                    .verticalScroll(scrollState),
                horizontalAlignment = Alignment.Start
            ) {
                Spacer(modifier = Modifier.height(12.dp))

                // 1. Header Bar
                CycleDetailsHeader(
                    subtitle = uiState.subtitle,
                    title = uiState.title,
                    onBackClick = { viewModel.onBackClicked() },
                    onNavigateHome = { onNavigateTab("Home") }
                )

                Spacer(modifier = Modifier.height(12.dp))

                // 2. Time Range Selector Pills
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(CardSurface)
                        .border(1.dp, FieldBorder, RoundedCornerShape(16.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    uiState.timeRangeOptions.forEach { range ->
                        val isSelected = range == uiState.selectedTimeRange
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) PrimaryPurple else Color.Transparent)
                                .clickable { viewModel.onTimeRangeSelected(range) }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = range,
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.White else SubtitleMuted
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // 3. Description
                Text(
                    text = uiState.description,
                    fontSize = 13.sp,
                    color = SubtitleMuted,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 4. Summary Cards Row (2 cards)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Card 1
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .background(CardSurface)
                            .border(1.dp, FieldBorder, RoundedCornerShape(18.dp))
                            .padding(16.dp)
                    ) {
                        Column {
                            Text(
                                text = uiState.averageCycleValue,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = TitleDark
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = uiState.averageCycleLabel,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = SubtitleMuted
                            )
                        }
                    }

                    // Card 2 (Mint green background)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color(0xFFEAF3ED))
                            .border(1.dp, Color(0xFFD4E8DC), RoundedCornerShape(18.dp))
                            .padding(16.dp)
                    ) {
                        Column {
                            Text(
                                text = uiState.variationValue,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF2E7D32)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = uiState.variationLabel,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = TitleDark
                            )
                            Spacer(modifier = Modifier.height(1.dp))
                            Text(
                                text = uiState.variationSub,
                                fontSize = 11.sp,
                                color = SubtitleMuted
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 4b. Current Cycle Length & Calendar Red Indicator Card
                if (uiState.currentCycleLengthText.isNotBlank()) {
                    val pStatus = uiState.prolongedCycleStatus
                    val isProlonged = pStatus.alertLevel != com.simats.enhancedcyclecareai.domain.analysis.ProlongedCycleAlertLevel.NONE
                    val cardBg = if (isProlonged) Color(0xFFFFF1F2) else CardSurface
                    val cardBorder = if (isProlonged) Color(0xFFEF4444) else FieldBorder
                    val headingColor = if (isProlonged) Color(0xFF991B1B) else PrimaryPurple

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(cardBg)
                            .border(if (isProlonged) 1.5.dp else 1.dp, cardBorder, RoundedCornerShape(18.dp))
                            .padding(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(if (isProlonged) Color(0xFFD32F2F) else PrimaryPurple)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isProlonged) pStatus.bannerTitle else "Current Cycle Progress & Calendar Indicator",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = headingColor
                                )
                            }
                            Text(
                                text = uiState.currentCycleLengthText,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TitleDark
                            )
                            Text(
                                text = pStatus.calendarIndicatorExplanation,
                                fontSize = 12.sp,
                                color = if (isProlonged) Color(0xFF7F1D1D) else SubtitleMuted,
                                lineHeight = 17.sp
                            )
                            if (pStatus.bannerMessage.isNotBlank()) {
                                Text(
                                    text = pStatus.bannerMessage,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF7F1D1D),
                                    lineHeight = 17.sp
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                } else {
                    Spacer(modifier = Modifier.height(4.dp))
                }

                // 5. Cycle Length Card (Line Chart)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(CardSurface)
                        .border(1.dp, FieldBorder, RoundedCornerShape(18.dp))
                        .padding(16.dp)
                ) {
                    Column {
                        Text(
                            text = uiState.cycleLengthTitle,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TitleDark
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = uiState.cycleLengthSubtitle,
                            fontSize = 12.sp,
                            color = SubtitleMuted
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        // Dynamic Line Chart Box
                        if (uiState.cycleDataPoints.size >= 2) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(130.dp)
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val w = size.width
                                    val h = size.height
                                    val paddingLeft = 32.dp.toPx()
                                    val paddingRight = 32.dp.toPx()
                                    val paddingTop = 24.dp.toPx()
                                    val paddingBottom = 20.dp.toPx()

                                    val points = uiState.cycleDataPoints
                                    val minVal = points.minOf { it.cycleLength }
                                    val maxVal = points.maxOf { it.cycleLength }
                                    val range = if (maxVal == minVal) 10f else (maxVal - minVal).toFloat().coerceAtLeast(6f)
                                    val baselineMin = minVal - 2

                                    val coords = points.mapIndexed { idx, pt ->
                                        val x = paddingLeft + idx * ((w - paddingLeft - paddingRight) / (points.size - 1))
                                        val norm = (pt.cycleLength - baselineMin) / range
                                        val y = h - paddingBottom - (norm * (h - paddingTop - paddingBottom))
                                        Offset(x, y)
                                    }

                                    val path = Path().apply {
                                        moveTo(coords[0].x, coords[0].y)
                                        for (i in 1 until coords.size) {
                                            lineTo(coords[i].x, coords[i].y)
                                        }
                                    }

                                    drawPath(
                                        path = path,
                                        color = PrimaryPurple,
                                        style = Stroke(width = 3.dp.toPx())
                                    )

                                    coords.forEach { pt ->
                                        drawCircle(
                                            color = Color.White,
                                            radius = 6.dp.toPx(),
                                            center = pt
                                        )
                                        drawCircle(
                                            color = PrimaryPurple,
                                            radius = 4.dp.toPx(),
                                            center = pt
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            // Labels underneath points
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                uiState.cycleDataPoints.forEach { pt ->
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = "${pt.cycleLength}d",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = PrimaryPurple
                                        )
                                        Text(text = pt.label, fontSize = 10.sp, color = SubtitleMuted)
                                    }
                                }
                            }
                        } else {
                            // Educational empty state when fewer than 2 consecutive cycles exist
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(SoftPurpleBg.copy(alpha = 0.5f))
                                    .padding(14.dp)
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_calendar),
                                        contentDescription = null,
                                        tint = PrimaryPurple,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Establishing your cycle curve",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TitleDark
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "A cycle length curve connects consecutive period start dates. As you record at least 2 consecutive periods, your real cycle rhythm and length line will automatically appear here.",
                                        fontSize = 12.sp,
                                        color = SubtitleMuted,
                                        textAlign = TextAlign.Center,
                                        lineHeight = 16.sp
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    OutlinedButton(
                                        onClick = { viewModel.onNavigateToCycleTrackingClicked() },
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, PrimaryPurple)
                                    ) {
                                        Text("Log Period", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = PrimaryPurple)
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(BadgeBackground)
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = uiState.recordedLengthsText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = PrimaryPurple
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // 6. Period Duration Card (Dynamic Bar Chart)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(CardSurface)
                        .border(1.dp, FieldBorder, RoundedCornerShape(18.dp))
                        .padding(16.dp)
                ) {
                    Column {
                        Text(
                            text = uiState.periodDurationTitle,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TitleDark
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = uiState.periodDurationSubtitle,
                            fontSize = 12.sp,
                            color = SubtitleMuted
                        )
                        Spacer(modifier = Modifier.height(18.dp))

                        // Dynamic Bar Chart Row
                        if (uiState.durationDataPoints.isNotEmpty()) {
                            val maxDur = maxOf(7, uiState.durationDataPoints.maxOf { it.durationDays })
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(90.dp)
                                    .padding(horizontal = 8.dp),
                                horizontalArrangement = Arrangement.SpaceAround,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                uiState.durationDataPoints.takeLast(8).forEach { point ->
                                    val barHeight = ((point.durationDays.toFloat() / maxDur) * 55).coerceIn(12f, 55f)
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = "${point.durationDays}d",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (point.isLatest) PrimaryPurple else SubtitleMuted
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Box(
                                            modifier = Modifier
                                                .width(24.dp)
                                                .height(barHeight.dp)
                                                .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                                .background(if (point.isLatest) PrimaryPurple else PrimaryPurple.copy(alpha = 0.35f))
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = point.label,
                                            fontSize = 11.sp,
                                            color = if (point.isLatest) TitleDark else SubtitleMuted,
                                            fontWeight = if (point.isLatest) FontWeight.Bold else FontWeight.Normal
                                        )
                                    }
                                }
                            }
                        } else {
                            // Friendly educational empty state for period duration
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(SoftPurpleBg.copy(alpha = 0.5f))
                                    .padding(14.dp)
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Duration bars require completed periods",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TitleDark
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "When you log both the start and end dates of your period, your bleeding duration bars will show here dynamically.",
                                        fontSize = 12.sp,
                                        color = SubtitleMuted,
                                        textAlign = TextAlign.Center,
                                        lineHeight = 16.sp
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    OutlinedButton(
                                        onClick = { viewModel.onNavigateToCycleTrackingClicked() },
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, PrimaryPurple)
                                    ) {
                                        Text("Log Period Dates", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = PrimaryPurple)
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = uiState.medianDurationText,
                            fontSize = 12.sp,
                            color = TitleDark,
                            fontWeight = FontWeight.Medium
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(BadgeBackground)
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = uiState.lastRecordedTag,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = PrimaryPurple
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Educational Card: Understanding Cycle Metrics & Variation in Simple Words
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(CardSurface)
                        .border(1.dp, FieldBorder, RoundedCornerShape(18.dp))
                        .padding(16.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(SoftPurpleBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_sparkles),
                                    contentDescription = null,
                                    tint = PrimaryPurple,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "CYCLE METRICS EXPLAINED",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryPurple,
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    text = "Understanding your numbers in simple words",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TitleDark
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        CycleMetricExplanationItem(
                            title = "Cycle Length",
                            explanation = "The count of days from day 1 of one period to day 1 of your next period (typically 21–35 days)."
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        CycleMetricExplanationItem(
                            title = "Period Duration",
                            explanation = "The number of bleeding days in each completed cycle, commonly between 3 and 7 days."
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        CycleMetricExplanationItem(
                            title = "Average Cycle Length",
                            explanation = "Your baseline pace across past cycles. It helps forecast your next expected window without rigid rules."
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        CycleMetricExplanationItem(
                            title = "Cycle Variation & Irregularity",
                            explanation = "The difference between your longest and shortest cycles. A variation of 2–7 days is normal and can shift due to stress, sleep, or travel. A wider variation is a descriptive pattern of rhythm fluctuation, not a medical condition diagnosis."
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // 7. What Stands Out Card (Mint green background)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFFEAF3ED))
                        .border(1.dp, Color(0xFFD4E8DC), RoundedCornerShape(18.dp))
                        .padding(16.dp)
                ) {
                    Column {
                        Text(
                            text = uiState.standoutTitle,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TitleDark
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        StandoutBulletRow(
                            title = uiState.standoutBullet1,
                            subtitle = "Derived from your recorded cycle history intervals."
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = Color(0xFFD4E8DC), thickness = 0.5.dp)
                        Spacer(modifier = Modifier.height(10.dp))
                        StandoutBulletRow(
                            title = uiState.standoutBullet2,
                            subtitle = "Calculated from completed period duration records."
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // 8. Recorded History Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(CardSurface)
                        .border(1.dp, FieldBorder, RoundedCornerShape(18.dp))
                        .padding(16.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Recorded history",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = TitleDark
                            )
                            Text(
                                text = "View all",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = PrimaryPurple,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        viewModel.onViewAllClicked()
                                    }
                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        if (uiState.historyItems.isEmpty()) {
                            Text(
                                text = "No cycle records logged yet for this period.",
                                fontSize = 13.sp,
                                color = SubtitleMuted,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        } else {
                            uiState.historyItems.forEachIndexed { index, item ->
                                if (index > 0) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    HorizontalDivider(color = FieldBorder, thickness = 0.5.dp)
                                    Spacer(modifier = Modifier.height(10.dp))
                                }

                                HistoryItemRow(
                                    item = item,
                                    onViewDetails = { viewModel.onViewRecordDetails(item) },
                                    onDeleteClick = { viewModel.onDeleteRecordClicked(item) }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 9. Footer Disclaimer Card (Light purple background)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(PrivacyCardBg)
                        .border(1.dp, PrivacyCardBorder, RoundedCornerShape(16.dp))
                        .padding(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_clipboard_info),
                            contentDescription = null,
                            tint = PrimaryPurple,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = uiState.footerDisclaimer,
                            fontSize = 11.sp,
                            color = PrimaryPurple,
                            lineHeight = 16.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }

        // 10. Bottom Navigation Bar
        CycleDetailsBottomNavigationBar(
            selectedTab = selectedTab,
            onTabSelected = onNavigateTab,
            modifier = Modifier.align(Alignment.BottomCenter)
        )

        // 11. Delete Confirmation Dialog (Requirements 5, 6, 7, 8)
        if (selectedRecordForDelete != null) {
            val record = selectedRecordForDelete!!
            AlertDialog(
                onDismissRequest = { if (!isDeleting) viewModel.onDismissDeleteDialog() },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_trash),
                            contentDescription = null,
                            tint = Color(0xFFD32F2F),
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Delete Period Record",
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = TitleDark
                        )
                    }
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Are you sure you want to delete this recorded cycle?",
                            fontSize = 14.sp,
                            color = TitleDark
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(PrivacyCardBg)
                                .padding(12.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "Record ID: #${record.id}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryPurple
                                )
                                Text(
                                    text = "Dates: ${record.fullDateRangeWithYear}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TitleDark
                                )
                                Text(
                                    text = record.periodInfo,
                                    fontSize = 12.sp,
                                    color = SubtitleMuted
                                )
                            }
                        }
                        Text(
                            text = "Note: Associated symptoms will be preserved. This action cannot be undone.",
                            fontSize = 12.sp,
                            color = SubtitleMuted
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { viewModel.onConfirmDelete(context) },
                        enabled = !isDeleting,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        if (isDeleting) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Deleting...", color = Color.White)
                        } else {
                            Text("Delete Record", color = Color.White)
                        }
                    }
                },
                dismissButton = {
                    OutlinedButton(
                        onClick = { viewModel.onDismissDeleteDialog() },
                        enabled = !isDeleting,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Cancel", color = TitleDark)
                    }
                },
                containerColor = CardSurface,
                shape = RoundedCornerShape(20.dp)
            )
        }

        // 12. Record Details Dialog
        if (selectedRecordForDetails != null) {
            val record = selectedRecordForDetails!!
            Dialog(onDismissRequest = { viewModel.onDismissRecordDetails() }) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(CardSurface)
                        .padding(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Cycle Record #${record.id}",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = TitleDark
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(BadgeBackground)
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = record.durationTag,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryPurple
                                )
                            }
                        }

                        HorizontalDivider(color = FieldBorder, thickness = 0.5.dp)

                        DetailItemRow(label = "Date Range", value = record.fullDateRangeWithYear)
                        DetailItemRow(label = "Duration", value = record.periodInfo)
                        DetailItemRow(label = "Flow", value = record.flow ?: "Not specified")
                        DetailItemRow(label = "Pain Level", value = record.pain ?: "Not specified")
                        DetailItemRow(label = "Notes", value = if (record.notes.isNullOrBlank()) "None recorded" else record.notes)

                        if (record.symptoms.isNotEmpty()) {
                            Text(
                                text = "Associated Symptoms (${record.symptoms.size}):",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TitleDark
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                record.symptoms.take(3).forEach { sym ->
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(SoftPinkBg)
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = "${sym.symptomName} (${sym.severity}/10)",
                                            fontSize = 11.sp,
                                            color = Color(0xFFC2185B)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            Button(
                                onClick = {
                                    val toDelete = record
                                    viewModel.onDismissRecordDetails()
                                    viewModel.onDeleteRecordClicked(toDelete)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFDE8EC)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_trash),
                                    contentDescription = null,
                                    tint = Color(0xFFD32F2F),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Delete", color = Color(0xFFD32F2F))
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Button(
                                onClick = { viewModel.onDismissRecordDetails() },
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Close", color = Color.White)
                            }
                        }
                    }
                }
            }
        }

        // 13. Complete Cycle History Modal ("View all" - Requirements 4 & 5)
        if (showFullHistory) {
            Dialog(onDismissRequest = { viewModel.onDismissFullHistory() }) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(520.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(CardSurface)
                        .padding(18.dp)
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Complete Cycle History",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TitleDark
                                )
                                Text(
                                    text = "${uiState.allHistoryItems.size} total period records saved",
                                    fontSize = 12.sp,
                                    color = SubtitleMuted
                                )
                            }
                            IconButton(onClick = { viewModel.onDismissFullHistory() }) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_check),
                                    contentDescription = "Close",
                                    tint = TitleDark
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Quick navigation button to full calendar in Cycle Tracking
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(PrivacyCardBg)
                                .clickable {
                                    viewModel.onDismissFullHistory()
                                    viewModel.onNavigateToCycleTrackingClicked()
                                }
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Open Cycle Tracking Calendar & Records →",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryPurple
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .verticalScroll(rememberScrollState())
                        ) {
                            if (uiState.allHistoryItems.isEmpty()) {
                                Text(
                                    text = "No saved cycle records found.",
                                    fontSize = 13.sp,
                                    color = SubtitleMuted,
                                    modifier = Modifier.padding(vertical = 12.dp)
                                )
                            } else {
                                uiState.allHistoryItems.forEachIndexed { idx, item ->
                                    if (idx > 0) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        HorizontalDivider(color = FieldBorder, thickness = 0.5.dp)
                                        Spacer(modifier = Modifier.height(8.dp))
                                    }
                                    HistoryItemRow(
                                        item = item,
                                        onViewDetails = {
                                            viewModel.onDismissFullHistory()
                                            viewModel.onViewRecordDetails(item)
                                        },
                                        onDeleteClick = {
                                            viewModel.onDismissFullHistory()
                                            viewModel.onDeleteRecordClicked(item)
                                        }
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Button(
                            onClick = { viewModel.onDismissFullHistory() },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Done", color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryItemRow(
    item: HistoryItem,
    onViewDetails: () -> Unit,
    onDeleteClick: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable { menuExpanded = true }
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.dateRange,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = TitleDark
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = item.periodInfo,
                fontSize = 12.sp,
                color = SubtitleMuted
            )
        }

        Spacer(modifier = Modifier.width(6.dp))

        // Badge / small action button showing duration or cycle tag - clicking opens menu
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(BadgeBackground)
                .clickable { menuExpanded = true }
                .padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = item.durationTag,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryPurple
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    painter = painterResource(id = R.drawable.ic_more),
                    contentDescription = null,
                    tint = PrimaryPurple,
                    modifier = Modifier.size(12.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(2.dp))

        // Functional action button with View Details & Delete Record options
        Box {
            IconButton(
                onClick = { menuExpanded = true },
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_more),
                    contentDescription = "Actions for record #${item.id}",
                    tint = SubtitleMuted,
                    modifier = Modifier.size(18.dp)
                )
            }

            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false },
                modifier = Modifier
                    .background(CardSurface)
                    .border(1.dp, FieldBorder, RoundedCornerShape(8.dp))
            ) {
                DropdownMenuItem(
                    text = { Text("View Details", fontSize = 13.sp, color = TitleDark) },
                    leadingIcon = {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_clipboard_info),
                            contentDescription = null,
                            tint = PrimaryPurple,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    onClick = {
                        menuExpanded = false
                        onViewDetails()
                    }
                )
                DropdownMenuItem(
                    text = { Text("Delete Record", fontSize = 13.sp, color = Color(0xFFD32F2F)) },
                    leadingIcon = {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_trash),
                            contentDescription = null,
                            tint = Color(0xFFD32F2F),
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    onClick = {
                        menuExpanded = false
                        onDeleteClick()
                    }
                )
            }
        }
    }
}

@Composable
private fun DetailItemRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, fontSize = 13.sp, color = SubtitleMuted)
        Text(text = value, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TitleDark)
    }
}

@Composable
private fun CycleDetailsHeader(
    subtitle: String,
    title: String,
    onBackClick: () -> Unit,
    onNavigateHome: () -> Unit = onBackClick
) {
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
                .clickable { onBackClick() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_arrow_back),
                contentDescription = "Back",
                tint = TitleDark,
                modifier = Modifier.size(20.dp)
            )
        }

        Column(
            horizontalAlignment = Alignment.Start,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp)
        ) {
            Text(
                text = subtitle,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryPurple,
                letterSpacing = 1.sp
            )
            Text(
                text = title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TitleDark
            )
        }

        TopBarOverflowMenu(
            screenName = "Cycle Details",
            onNavigateHome = onNavigateHome
        )
    }
}

@Composable
private fun StandoutBulletRow(
    title: String,
    subtitle: String
) {
    Row(verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(Color(0xFF2E7D32))
                .padding(top = 5.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = TitleDark
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = SubtitleMuted
            )
        }
    }
}

@Composable
private fun CycleDetailsBottomNavigationBar(
    selectedTab: String,
    onTabSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp)
            .background(CardSurface)
            .border(1.dp, FieldBorder, RectangleShape)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            DetailsNavItem(
                label = "Home",
                iconRes = R.drawable.ic_home_tab,
                isSelected = selectedTab == "Home",
                onClick = { onTabSelected("Home") }
            )
            DetailsNavItem(
                label = "Track",
                iconRes = R.drawable.ic_calendar,
                isSelected = selectedTab == "Track",
                onClick = { onTabSelected("Track") }
            )
            DetailsNavItem(
                label = "Insights",
                iconRes = R.drawable.ic_sparkles,
                isSelected = selectedTab == "Insights",
                onClick = { onTabSelected("Insights") }
            )
            DetailsNavItem(
                label = "Nutrition",
                iconRes = R.drawable.ic_leaf,
                isSelected = selectedTab == "Nutrition",
                onClick = { onTabSelected("Nutrition") }
            )
            DetailsNavItem(
                label = "Progress",
                iconRes = R.drawable.ic_progress_tab,
                isSelected = selectedTab == "Progress",
                onClick = { onTabSelected("Progress") }
            )
        }
    }
}

@Composable
private fun DetailsNavItem(
    label: String,
    iconRes: Int,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = label,
            tint = if (isSelected) PrimaryPurple else SubtitleMuted,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = if (isSelected) PrimaryPurple else SubtitleMuted
        )
    }
}

@Composable
private fun CycleMetricExplanationItem(
    title: String,
    explanation: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(SplashBackground)
            .padding(10.dp)
    ) {
        Text(
            text = title,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = TitleDark
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = explanation,
            fontSize = 12.sp,
            color = SubtitleMuted,
            lineHeight = 16.sp
        )
    }
}

@Preview(showBackground = true)
@Composable
fun CycleDetailsScreenPreview() {
    CycleDetailsScreen()
}
