package com.simats.enhancedcyclecareai.ui.screens.tracking.cycle
import com.simats.enhancedcyclecareai.ui.theme.PrivacyCardBorder
import com.simats.enhancedcyclecareai.ui.theme.CardSurface

import android.app.DatePickerDialog
import android.content.Context
import android.widget.Toast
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import com.simats.enhancedcyclecareai.R
import com.simats.enhancedcyclecareai.data.model.CycleRecord
import com.simats.enhancedcyclecareai.ui.components.AppBottomNavigationBar
import com.simats.enhancedcyclecareai.ui.components.TopBarOverflowMenu
import com.simats.enhancedcyclecareai.ui.theme.BadgeBackground
import com.simats.enhancedcyclecareai.ui.theme.FieldBorder
import com.simats.enhancedcyclecareai.ui.theme.MintCardBg
import com.simats.enhancedcyclecareai.ui.theme.PrimaryPurple
import com.simats.enhancedcyclecareai.ui.theme.PrivacyCardBg
import com.simats.enhancedcyclecareai.ui.theme.SoftPinkBg
import com.simats.enhancedcyclecareai.ui.theme.SplashBackground
import com.simats.enhancedcyclecareai.ui.theme.SubtitleMuted
import com.simats.enhancedcyclecareai.ui.theme.TealAccent
import com.simats.enhancedcyclecareai.ui.theme.TitleDark
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

@Composable
fun CycleTrackingScreen(
    modifier: Modifier = Modifier,
    viewModel: CycleTrackingViewModel = viewModel(),
    onNavigateBack: () -> Unit = {},
    onNavigateTab: (String) -> Unit = {},
    onNavigateToCycleDetails: () -> Unit = {},
    onNavigateToSymptomTracking: () -> Unit = {},
    onNavigateToScreenDirectory: () -> Unit = {}
) {
    val context = LocalContext.current
    val monthYearText by viewModel.monthYearText.collectAsState()
    val daysInMonth by viewModel.daysInMonth.collectAsState()
    val firstDayOffset by viewModel.firstDayOffset.collectAsState()
    val currentCycleDay by viewModel.currentCycleDay.collectAsState()
    val typicalCycleLength by viewModel.typicalCycleLength.collectAsState()
    val periodStartText by viewModel.periodStartText.collectAsState()
    val nextPeriodText by viewModel.nextPeriodText.collectAsState()
    val todayDay by viewModel.todayDay.collectAsState()
    val selectedDay by viewModel.selectedDay.collectAsState()
    val selectedDateInfo by viewModel.selectedDateInfo.collectAsState()
    val periodDays by viewModel.periodDays.collectAsState()
    val periodStartDays by viewModel.periodStartDays.collectAsState()
    val prolongedDays by viewModel.prolongedDays.collectAsState()
    val prolongedCycleStatus by viewModel.prolongedCycleStatus.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val cycleRecords by viewModel.cycleRecords.collectAsState()
    val previousCycleRangeText by viewModel.previousCycleRangeText.collectAsState()
    val previousCycleLengthTag by viewModel.previousCycleLengthTag.collectAsState()
    val previousPeriodDaysTag by viewModel.previousPeriodDaysTag.collectAsState()
    val measuredCycleLengthText by viewModel.measuredCycleLengthText.collectAsState()
    val isHistorySufficient by viewModel.isHistorySufficient.collectAsState()
    val historicalCycles by viewModel.historicalCycles.collectAsState()
    val addHistoricalState by viewModel.addHistoricalState.collectAsState()
    val selectedRecordForDelete by viewModel.selectedRecordForDelete.collectAsState()
    val isDeletingRecord by viewModel.isDeletingRecord.collectAsState()

    val scrollState = rememberScrollState()

    LaunchedEffect(Unit) {
        viewModel.loadCycleData(context)
        viewModel.uiEvent.collect { event ->
            when (event) {
                is CycleTrackingUiEvent.NavigateBack -> onNavigateBack()
                is CycleTrackingUiEvent.NavigateToSymptomTracking -> onNavigateToSymptomTracking()
                is CycleTrackingUiEvent.ShowToast -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }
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
                    .verticalScroll(scrollState)
            ) {
                Spacer(modifier = Modifier.height(12.dp))

                // 1. Top Header Bar
                CycleTrackingHeader(
                    onBackClick = {
                        viewModel.onBackClicked()
                    },
                    onNavigateToScreenDirectory = onNavigateToScreenDirectory
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 2. Calendar View Card
                CalendarCard(
                    monthYearText = monthYearText,
                    todayDay = todayDay,
                    selectedDay = selectedDay,
                    selectedDateInfo = selectedDateInfo,
                    periodDays = periodDays,
                    periodStartDays = periodStartDays,
                    prolongedDays = prolongedDays,
                    prolongedCycleStatus = prolongedCycleStatus,
                    daysInMonth = daysInMonth,
                    firstDayOffset = firstDayOffset,
                    onDateClick = viewModel::onDateSelected,
                    onTodayClick = viewModel::onNavigateToToday,
                    onPrevMonth = viewModel::onPreviousMonth,
                    onNextMonth = viewModel::onNextMonth
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 3. Cycle Stats Cards (2 Cards)
                CycleStatsRow(
                    cycleDay = currentCycleDay,
                    periodStartText = periodStartText,
                    typicalLength = typicalCycleLength,
                    measuredCycleLengthText = measuredCycleLengthText,
                    isHistorySufficient = isHistorySufficient,
                    prolongedCycleStatus = prolongedCycleStatus
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 4. Next Period Estimate Banner
                NextPeriodBanner(nextPeriodText = nextPeriodText)

                Spacer(modifier = Modifier.height(16.dp))

                // 5. Start/End Period Action Buttons
                PeriodActionButtons(
                    isLoading = isLoading,
                    onStartPeriod = { viewModel.onStartPeriod(context) },
                    onEndPeriod = { viewModel.onEndPeriod(context) }
                )

                Spacer(modifier = Modifier.height(12.dp))

                // 6. Add Record Button
                AddRecordButton(onAddRecord = viewModel::onOpenAddRecordDialog)

                Spacer(modifier = Modifier.height(20.dp))

                // 7. Previous Cycle Summary Cards
                PreviousCyclesSection(
                    records = historicalCycles,
                    summaryRangeText = previousCycleRangeText,
                    summaryCycleLengthTag = previousCycleLengthTag,
                    summaryPeriodDaysTag = previousPeriodDaysTag,
                    onViewDetails = onNavigateToCycleDetails,
                    onDeleteClick = { viewModel.onDeleteRecordClicked(it) }
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 8. Disclaimer Note Card
                CycleDisclaimerCard()

                Spacer(modifier = Modifier.height(24.dp))
            }
        }

        // 9. Bottom Navigation Bar (Track Tab Selected)
        AppBottomNavigationBar(
            selectedTab = "Track",
            onTabSelected = onNavigateTab,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }

    // Historical Cycle Entry Dialog
    if (addHistoricalState.isOpen) {
        AddHistoricalCycleDialog(
            state = addHistoricalState,
            onDismiss = viewModel::onCloseAddRecordDialog,
            onStartDateChange = viewModel::onUpdateHistoricalStartDate,
            onEndDateChange = viewModel::onUpdateHistoricalEndDate,
            onToggleEndDateUnknown = viewModel::onToggleEndDateUnknown,
            onFlowChange = viewModel::onUpdateHistoricalFlow,
            onPainChange = viewModel::onUpdateHistoricalPain,
            onNotesChange = viewModel::onUpdateHistoricalNotes,
            onAddSymptom = viewModel::onAddHistoricalSymptom,
            onRemoveSymptom = viewModel::onRemoveHistoricalSymptom,
            onUpdateSymptom = viewModel::onUpdateHistoricalSymptom,
            onSave = { viewModel.onSaveHistoricalRecord(context) }
        )
    }

    // Delete Confirmation Dialog for Historical Cycle Records
    if (selectedRecordForDelete != null) {
        val record = selectedRecordForDelete!!
        val sdfApi = remember { SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH) }
        val sdfFull = remember { SimpleDateFormat("d MMM yyyy", Locale.ENGLISH) }
        val startWithYear = remember(record.periodStartDate) {
            try {
                val d = sdfApi.parse(record.periodStartDate)
                if (d != null) sdfFull.format(d) else record.periodStartDate
            } catch (_: Exception) { record.periodStartDate }
        }
        val endWithYear = remember(record.periodEndDate) {
            if (!record.periodEndDate.isNullOrBlank()) {
                try {
                    val d = sdfApi.parse(record.periodEndDate)
                    if (d != null) sdfFull.format(d) else record.periodEndDate
                } catch (_: Exception) { record.periodEndDate }
            } else "In progress / ongoing"
        }

        AlertDialog(
            onDismissRequest = { if (!isDeletingRecord) viewModel.onDismissDeleteDialog() },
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
                                text = "Dates: $startWithYear – $endWithYear",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TitleDark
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
                    onClick = { viewModel.onConfirmDeleteRecord(context) },
                    enabled = !isDeletingRecord,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    if (isDeletingRecord) {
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
                    enabled = !isDeletingRecord,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Cancel", color = TitleDark)
                }
            },
            containerColor = CardSurface,
            shape = RoundedCornerShape(20.dp)
        )
    }
}

@Composable
private fun CycleTrackingHeader(
    onBackClick: () -> Unit,
    onNavigateToScreenDirectory: () -> Unit = {}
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
                text = "TRACK · YOUR CYCLE",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryPurple,
                letterSpacing = 1.sp
            )
            Text(
                text = "Menstrual cycle tracking",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TitleDark
            )
        }

        TopBarOverflowMenu(
            screenName = "Cycle Tracking",
            onNavigateHome = onBackClick,
            onNavigateToScreenDirectory = onNavigateToScreenDirectory
        )
    }
}

@Composable
private fun CalendarCard(
    monthYearText: String,
    todayDay: Int?,
    selectedDay: Int?,
    selectedDateInfo: String?,
    periodDays: Set<Int>,
    periodStartDays: Set<Int>,
    prolongedDays: Set<Int>,
    prolongedCycleStatus: com.simats.enhancedcyclecareai.domain.analysis.ProlongedCycleStatus,
    daysInMonth: Int,
    firstDayOffset: Int,
    onDateClick: (Int) -> Unit,
    onTodayClick: () -> Unit,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(CardSurface)
            .border(1.dp, FieldBorder, RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            // Month Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_chevron_left),
                    contentDescription = "Previous Month",
                    tint = SubtitleMuted,
                    modifier = Modifier
                        .size(24.dp)
                        .clickable { onPrevMonth() }
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = monthYearText,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TitleDark
                    )
                    OutlinedButton(
                        onClick = onTodayClick,
                        modifier = Modifier.height(28.dp),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, PrimaryPurple)
                    ) {
                        Text(text = "Today", fontSize = 10.sp, color = PrimaryPurple, fontWeight = FontWeight.Bold)
                    }
                }
                Icon(
                    painter = painterResource(id = R.drawable.ic_chevron_right),
                    contentDescription = "Next Month",
                    tint = SubtitleMuted,
                    modifier = Modifier
                        .size(24.dp)
                        .clickable { onNextMonth() }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Weekdays Row
            val weekDays = listOf("M", "T", "W", "T", "F", "S", "S")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                weekDays.forEach { day ->
                    Text(
                        text = day,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = SubtitleMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.width(32.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            val totalDays = daysInMonth
            val startOffset = firstDayOffset
            var dayCounter = 1
            val rowsCount = ((totalDays + startOffset + 6) / 7)

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                for (row in 0 until rowsCount) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        for (col in 0 until 7) {
                            val cellIndex = row * 7 + col
                            if (cellIndex < startOffset || dayCounter > totalDays) {
                                Spacer(modifier = Modifier.width(32.dp))
                            } else {
                                val currentDay = dayCounter
                                val isToday = todayDay != null && currentDay == todayDay
                                val isPeriodStart = periodStartDays.contains(currentDay)
                                val isPeriod = periodDays.contains(currentDay)
                                val isProlongedAlert = prolongedDays.contains(currentDay)
                                val isSelected = selectedDay != null && currentDay == selectedDay

                                CalendarDayCell(
                                    day = currentDay,
                                    isToday = isToday,
                                    isPeriodStart = isPeriodStart,
                                    isPeriod = isPeriod,
                                    isProlongedAlert = isProlongedAlert,
                                    isSelected = isSelected,
                                    onClick = { onDateClick(currentDay) }
                                )
                                dayCounter++
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Legend Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(SoftPinkBg)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Recorded period", fontSize = 11.sp, color = SubtitleMuted)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(PrimaryPurple)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Today", fontSize = 11.sp, color = SubtitleMuted)
                }

                if (prolongedCycleStatus.alertLevel != com.simats.enhancedcyclecareai.domain.analysis.ProlongedCycleAlertLevel.NONE) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFD32F2F))
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "60+ day cycle", fontSize = 11.sp, color = Color(0xFFB71C1C), fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // Red Prolonged Cycle Alert Banner on Calendar (60 days supportive / 90 days stronger)
            if (prolongedCycleStatus.alertLevel != com.simats.enhancedcyclecareai.domain.analysis.ProlongedCycleAlertLevel.NONE) {
                val is90 = prolongedCycleStatus.alertLevel == com.simats.enhancedcyclecareai.domain.analysis.ProlongedCycleAlertLevel.STRONG_90
                val alertBg = if (is90) Color(0xFFFEE2E2) else Color(0xFFFFF1F2)
                val alertBorder = if (is90) Color(0xFFDC2626) else Color(0xFFEF4444)
                val alertText = if (is90) Color(0xFF7F1D1D) else Color(0xFF991B1B)

                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(alertBg)
                        .border(1.5.dp, alertBorder, RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFD32F2F))
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = prolongedCycleStatus.bannerTitle,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = alertText
                            )
                        }
                        Text(
                            text = prolongedCycleStatus.bannerMessage,
                            fontSize = 11.sp,
                            color = alertText,
                            lineHeight = 16.sp
                        )
                    }
                }
            }

            // Selected Date Info Banner (when user taps a calendar date)
            if (!selectedDateInfo.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(PrivacyCardBg)
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = selectedDateInfo,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = PrimaryPurple
                    )
                }
            }
        }
    }
}

@Composable
private fun CalendarDayCell(
    day: Int,
    isToday: Boolean,
    isPeriodStart: Boolean,
    isPeriod: Boolean,
    isProlongedAlert: Boolean = false,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val redAlertColor = Color(0xFFD32F2F)
    val redAlertBg = Color(0xFFFEE2E2)

    val bgColor = when {
        isToday && isProlongedAlert -> redAlertColor // Today at 60+ days highlighted unmistakably in red
        isToday -> PrimaryPurple // Today in Purple (#6B319E)
        isPeriod -> SoftPinkBg   // All period days in Soft Pink (#FDE8EC) - continuous!
        isProlongedAlert -> redAlertBg
        else -> Color.Transparent
    }

    val textColor = when {
        isToday -> Color.White
        isPeriod -> Color(0xFFC85A70)
        isProlongedAlert -> Color(0xFFB71C1C)
        isSelected -> PrimaryPurple
        else -> TitleDark
    }

    val borderModifier = when {
        isSelected && !isToday -> Modifier.border(2.dp, if (isProlongedAlert) redAlertColor else PrimaryPurple, CircleShape)
        isSelected && isToday -> Modifier.border(2.dp, if (isProlongedAlert) Color(0xFF7F1D1D) else Color(0xFF9C4DD6), CircleShape)
        isProlongedAlert && !isToday -> Modifier.border(1.5.dp, redAlertColor, CircleShape)
        else -> Modifier
    }

    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(bgColor)
            .then(borderModifier)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "$day",
            fontSize = 12.sp,
            fontWeight = if (isToday || isPeriod || isSelected || isProlongedAlert) FontWeight.Bold else FontWeight.Normal,
            color = textColor
        )
        if (isProlongedAlert && !isToday) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(3.dp)
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(redAlertColor)
            )
        }
    }
}

@Composable
private fun CycleStatsRow(
    cycleDay: Int,
    periodStartText: String,
    typicalLength: Int,
    measuredCycleLengthText: String = "",
    isHistorySufficient: Boolean = false,
    prolongedCycleStatus: com.simats.enhancedcyclecareai.domain.analysis.ProlongedCycleStatus =
        com.simats.enhancedcyclecareai.domain.analysis.ProlongedCycleStatus()
) {
    val isProlonged = prolongedCycleStatus.alertLevel != com.simats.enhancedcyclecareai.domain.analysis.ProlongedCycleAlertLevel.NONE
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Card 1: Current Cycle
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(18.dp))
                    .background(if (isProlonged) Color(0xFFFEE2E2) else PrivacyCardBg)
                    .then(if (isProlonged) Modifier.border(1.dp, Color(0xFFEF4444), RoundedCornerShape(18.dp)) else Modifier)
                    .padding(14.dp)
            ) {
                Column {
                    Text(
                        text = "Day $cycleDay",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isProlonged) Color(0xFFB71C1C) else PrimaryPurple
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (isProlonged) "Prolonged cycle" else "Current cycle",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TitleDark
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (prolongedCycleStatus.isOngoingCycle) {
                            "${prolongedCycleStatus.daysSinceLastStart}d since $periodStartText"
                        } else {
                            "Started $periodStartText"
                        },
                        fontSize = 11.sp,
                        color = if (isProlonged) Color(0xFF991B1B) else SubtitleMuted
                    )
                }
            }

            // Card 2: Typical Length (Profile Baseline)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(18.dp))
                    .background(MintCardBg)
                    .padding(14.dp)
            ) {
                Column {
                    Text(
                        text = "$typicalLength days",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = TealAccent
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Typical length",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TitleDark
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Your profile baseline",
                        fontSize = 11.sp,
                        color = SubtitleMuted
                    )
                }
            }
        }

        // Measured history helper banner
        if (measuredCycleLengthText.isNotBlank()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isHistorySufficient) BadgeBackground else SplashBackground)
                    .border(1.dp, if (isHistorySufficient) PrimaryPurple.copy(alpha = 0.3f) else FieldBorder, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (isHistorySufficient) "✓ Measured cycle:" else "ℹ History status:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isHistorySufficient) PrimaryPurple else SubtitleMuted
                    )
                    Text(
                        text = measuredCycleLengthText,
                        fontSize = 11.sp,
                        color = if (isHistorySufficient) TitleDark else SubtitleMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun NextPeriodBanner(
    nextPeriodText: String
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(PrivacyCardBg)
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(BadgeBackground),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_clock_alert),
                    contentDescription = null,
                    tint = PrimaryPurple,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Text(
                    text = "Next period - $nextPeriodText",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TitleDark
                )
                Text(
                    text = "Estimated period start date · may vary",
                    fontSize = 12.sp,
                    color = SubtitleMuted
                )
            }
        }
    }
}

@Composable
private fun PeriodActionButtons(
    isLoading: Boolean,
    onStartPeriod: () -> Unit,
    onEndPeriod: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Start Period Button
        Button(
            onClick = onStartPeriod,
            enabled = !isLoading,
            modifier = Modifier
                .weight(1f)
                .height(48.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = PrimaryPurple,
                contentColor = Color.White,
                disabledContainerColor = PrimaryPurple.copy(alpha = 0.6f),
                disabledContentColor = Color.White.copy(alpha = 0.8f)
            )
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Saving...",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_plus),
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Start Period",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // End Period Button
        OutlinedButton(
            onClick = onEndPeriod,
            enabled = !isLoading,
            modifier = Modifier
                .weight(1f)
                .height(48.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = CardSurface,
                contentColor = PrimaryPurple,
                disabledContainerColor = CardSurface.copy(alpha = 0.7f),
                disabledContentColor = PrimaryPurple.copy(alpha = 0.5f)
            ),
            border = BorderStroke(1.dp, Color(0xFFE5DEEF))
        ) {
            Text(
                text = "End Period",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (!isLoading) PrimaryPurple else PrimaryPurple.copy(alpha = 0.5f)
            )
        }
    }
}

@Composable
private fun AddRecordButton(
    onAddRecord: () -> Unit
) {
    OutlinedButton(
        onClick = onAddRecord,
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = CardSurface,
            contentColor = PrimaryPurple
        ),
        border = BorderStroke(1.dp, Color(0xFFE5DEEF))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_edit),
                contentDescription = null,
                tint = PrimaryPurple,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Add Record",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = PrimaryPurple
            )
        }
    }
}

@Composable
private fun PreviousCyclesSection(
    records: List<CycleRecord>,
    summaryRangeText: String,
    summaryCycleLengthTag: String,
    summaryPeriodDaysTag: String,
    onViewDetails: () -> Unit = {},
    onDeleteClick: (CycleRecord) -> Unit = {}
) {
    val displayRecords = records.take(4)

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Summary Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(CardSurface)
                .border(1.dp, FieldBorder, RoundedCornerShape(18.dp))
                .clickable { onViewDetails() }
                .padding(16.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Previous cycle history",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TitleDark
                    )
                    Text(
                        text = "View all →",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryPurple
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = summaryRangeText,
                    fontSize = 12.sp,
                    color = SubtitleMuted
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(PrivacyCardBg)
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = summaryCycleLengthTag,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = PrimaryPurple
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(SoftPinkBg)
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = summaryPeriodDaysTag,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFFC85A70)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Tap to review full cycle details and historical analytics →",
                    fontSize = 12.sp,
                    color = SubtitleMuted,
                    lineHeight = 17.sp
                )
            }
        }

        // Individual Past Cycle History Cards (supporting multiple completed historical cycles)
        if (displayRecords.isNotEmpty()) {
            displayRecords.forEachIndexed { index, record ->
                HistoricalCycleCard(
                    record = record,
                    nextOlderRecord = if (index + 1 < records.size) records[index + 1] else null,
                    onDeleteClick = onDeleteClick
                )
            }
        }
    }
}

@Composable
private fun HistoricalCycleCard(
    record: CycleRecord,
    nextOlderRecord: CycleRecord?,
    onDeleteClick: (CycleRecord) -> Unit = {}
) {
    val sdfApi = remember { SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH) }
    val sdfDisplay = remember { SimpleDateFormat("d MMM yyyy", Locale.ENGLISH) }

    val startFormatted = remember(record.periodStartDate) {
        try {
            val d = sdfApi.parse(record.periodStartDate)
            if (d != null) sdfDisplay.format(d) else record.periodStartDate
        } catch (_: Exception) { record.periodStartDate }
    }

    val endFormatted = remember(record.periodEndDate) {
        if (!record.periodEndDate.isNullOrBlank()) {
            try {
                val d = sdfApi.parse(record.periodEndDate)
                if (d != null) sdfDisplay.format(d) else record.periodEndDate
            } catch (_: Exception) { record.periodEndDate }
        } else null
    }

    val durationText = remember(record.periodStartDate, record.periodEndDate) {
        if (!record.periodEndDate.isNullOrBlank()) {
            try {
                val s = sdfApi.parse(record.periodStartDate)
                val e = sdfApi.parse(record.periodEndDate)
                if (s != null && e != null && !e.before(s)) {
                    val days = TimeUnit.MILLISECONDS.toDays(e.time - s.time).toInt() + 1
                    "$days days duration"
                } else null
            } catch (_: Exception) { null }
        } else "Duration not recorded"
    }

    val cycleLengthText = remember(record.periodStartDate, nextOlderRecord?.periodStartDate) {
        if (nextOlderRecord != null) {
            try {
                val currentStart = sdfApi.parse(record.periodStartDate)
                val olderStart = sdfApi.parse(nextOlderRecord.periodStartDate)
                if (currentStart != null && olderStart != null) {
                    val diff = TimeUnit.MILLISECONDS.toDays(currentStart.time - olderStart.time).toInt()
                    if (diff in 15..180) "$diff-day cycle" else null
                } else null
            } catch (_: Exception) { null }
        } else null
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CardSurface)
            .border(1.dp, FieldBorder, RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (endFormatted != null) "$startFormatted - $endFormatted" else "$startFormatted (End date unknown)",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = TitleDark
                )

                IconButton(
                    onClick = { onDeleteClick(record) },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_trash),
                        contentDescription = "Delete record #${record.id}",
                        tint = Color(0xFFD32F2F),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // Chips row: Duration, Cycle length, Flow, Pain
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (durationText != null) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(SoftPinkBg)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(text = durationText, fontSize = 10.sp, color = Color(0xFFC85A70), fontWeight = FontWeight.Medium)
                    }
                }

                if (cycleLengthText != null) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(PrivacyCardBg)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(text = cycleLengthText, fontSize = 10.sp, color = PrimaryPurple, fontWeight = FontWeight.Medium)
                    }
                }

                if (!record.periodFlow.isNullOrBlank()) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(BadgeBackground)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(text = "${record.periodFlow} flow", fontSize = 10.sp, color = PrimaryPurple, fontWeight = FontWeight.Medium)
                    }
                }

                if (!record.painLevel.isNullOrBlank()) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(MintCardBg)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(text = "${record.painLevel} pain", fontSize = 10.sp, color = TealAccent, fontWeight = FontWeight.Medium)
                    }
                }
            }

            // Symptoms list if present
            if (!record.symptoms.isNullOrEmpty()) {
                val symSummary = record.symptoms.joinToString(", ") { "${it.symptomName} (${it.severity}/10)" }
                Text(
                    text = "Symptoms: $symSummary",
                    fontSize = 11.sp,
                    color = SubtitleMuted
                )
            }

            // Notes if present
            if (!record.notes.isNullOrBlank()) {
                Text(
                    text = "Notes: ${record.notes}",
                    fontSize = 11.sp,
                    color = SubtitleMuted
                )
            }
        }
    }
}

@Composable
private fun CycleDisclaimerCard() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(PrivacyCardBg)
            .border(1.dp, PrivacyCardBorder, RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_heart_privacy),
                contentDescription = null,
                tint = PrimaryPurple,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "Record actual bleeding days. Calendar estimates are for awareness, not contraception.",
                fontSize = 11.sp,
                color = PrimaryPurple,
                lineHeight = 16.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────
// Complete Historical Cycle Entry Form Dialog
// ─────────────────────────────────────────────────────────────

@Composable
private fun AddHistoricalCycleDialog(
    state: AddHistoricalCycleState,
    onDismiss: () -> Unit,
    onStartDateChange: (String) -> Unit,
    onEndDateChange: (String) -> Unit,
    onToggleEndDateUnknown: (Boolean) -> Unit,
    onFlowChange: (String) -> Unit,
    onPainChange: (String) -> Unit,
    onNotesChange: (String) -> Unit,
    onAddSymptom: (name: String, date: String?, severity: String, duration: String, notes: String) -> Unit,
    onRemoveSymptom: (Int) -> Unit,
    onUpdateSymptom: (Int, HistoricalSymptomDraft) -> Unit,
    onSave: () -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    val durationDays = remember(state.startDate, state.endDate, state.endDateUnknown) {
        if (!state.endDateUnknown && state.startDate.isNotBlank() && state.endDate.isNotBlank()) {
            try {
                val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH)
                val s = sdf.parse(state.startDate)
                val e = sdf.parse(state.endDate)
                if (s != null && e != null && !e.before(s)) {
                    TimeUnit.MILLISECONDS.toDays(e.time - s.time).toInt() + 1
                } else {
                    null
                }
            } catch (_: Exception) {
                null
            }
        } else {
            null
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .heightIn(max = 680.dp)
                .clip(RoundedCornerShape(24.dp)),
            color = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                // Modal Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "RECORD HISTORICAL CYCLE",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryPurple,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "Add past period record",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = TitleDark
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(SplashBackground)
                            .clickable { onDismiss() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "✕", fontSize = 14.sp, color = SubtitleMuted, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Scrollable Form Body
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(scrollState),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Date pickers row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Start Date
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Period start date",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TitleDark
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            DateSelectionButton(
                                dateText = state.startDate.ifBlank { "Select date" },
                                onClick = {
                                    showDatePickerDialog(context, state.startDate) { selected ->
                                        onStartDateChange(selected)
                                    }
                                }
                            )
                        }

                        // End Date
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Period end date",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TitleDark
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            DateSelectionButton(
                                dateText = if (state.endDateUnknown) "Not remembered" else state.endDate.ifBlank { "Select date" },
                                onClick = {
                                    if (!state.endDateUnknown) {
                                        showDatePickerDialog(context, state.endDate) { selected ->
                                            onEndDateChange(selected)
                                        }
                                    }
                                }
                            )
                        }
                    }

                    // Checkbox for Unknown / Incomplete End Date
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onToggleEndDateUnknown(!state.endDateUnknown) }
                            .padding(vertical = 2.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(if (state.endDateUnknown) PrimaryPurple else CardSurface)
                                .border(1.5.dp, if (state.endDateUnknown) PrimaryPurple else FieldBorder, RoundedCornerShape(5.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (state.endDateUnknown) {
                                Text(text = "✓", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "I don't remember the exact end date (save start date only)",
                            fontSize = 11.sp,
                            color = if (state.endDateUnknown) PrimaryPurple else SubtitleMuted,
                            fontWeight = if (state.endDateUnknown) FontWeight.SemiBold else FontWeight.Normal
                        )
                    }

                    // Duration display
                    if (durationDays != null && !state.endDateUnknown) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(BadgeBackground)
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "$durationDays-day period duration",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryPurple
                                )
                            }
                        }
                    }

                    // Flow Level Selection
                    Column {
                        Text(
                            text = "Period flow",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TitleDark
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("Light", "Medium", "Heavy").forEach { flowOption ->
                                val isSelected = state.periodFlow.equals(flowOption, ignoreCase = true)
                                SelectableChip(
                                    label = flowOption,
                                    isSelected = isSelected,
                                    modifier = Modifier.weight(1f),
                                    onClick = { onFlowChange(flowOption) }
                                )
                            }
                        }
                    }

                    // Pain Level Selection
                    Column {
                        Text(
                            text = "Pain level",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TitleDark
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("None", "Mild", "Moderate", "Severe").forEach { painOption ->
                                val isSelected = state.painLevel.equals(painOption, ignoreCase = true)
                                SelectableChip(
                                    label = painOption,
                                    isSelected = isSelected,
                                    modifier = Modifier.weight(1f),
                                    onClick = { onPainChange(painOption) }
                                )
                            }
                        }
                    }

                    // Symptoms Section
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Symptoms experienced",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TitleDark
                            )
                            Text(
                                text = "${state.symptoms.size} added",
                                fontSize = 11.sp,
                                color = SubtitleMuted
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        // Quick symptom chips to add
                        val quickSymptoms = listOf(
                            "Cramps", "Headache", "Fatigue", "Bloating",
                            "Back pain", "Mood swings", "Nausea", "Acne"
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(quickSymptoms) { symptomName ->
                                val alreadyAdded = state.symptoms.any { it.name.equals(symptomName, ignoreCase = true) }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (alreadyAdded) BadgeBackground else SplashBackground)
                                        .border(
                                            1.dp,
                                            if (alreadyAdded) PrimaryPurple else FieldBorder,
                                            RoundedCornerShape(12.dp)
                                        )
                                        .clickable {
                                            if (!alreadyAdded) {
                                                onAddSymptom(
                                                    symptomName,
                                                    state.startDate.ifBlank { null },
                                                    "5",
                                                    "All day",
                                                    ""
                                                )
                                            }
                                        }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = if (alreadyAdded) "✓ $symptomName" else "+ $symptomName",
                                        fontSize = 11.sp,
                                        fontWeight = if (alreadyAdded) FontWeight.Bold else FontWeight.Medium,
                                        color = if (alreadyAdded) PrimaryPurple else TitleDark
                                    )
                                }
                            }
                        }

                        // Added symptom cards
                        if (state.symptoms.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                state.symptoms.forEachIndexed { index, symptom ->
                                    SymptomDraftCard(
                                        symptom = symptom,
                                        onRemove = { onRemoveSymptom(index) },
                                        onUpdate = { updated -> onUpdateSymptom(index, updated) },
                                        context = context
                                    )
                                }
                            }
                        }
                    }

                    // Cycle Notes
                    Column {
                        Text(
                            text = "Notes & observations",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TitleDark
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = state.notes,
                            onValueChange = onNotesChange,
                            placeholder = { Text(text = "Add any notes about this cycle (optional)", fontSize = 12.sp, color = SubtitleMuted) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(72.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PrimaryPurple,
                                unfocusedBorderColor = FieldBorder,
                                focusedContainerColor = CardSurface,
                                unfocusedContainerColor = CardSurface
                            ),
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
                        )
                    }

                    // Validation Error Banner
                    if (!state.validationError.isNullOrBlank()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFFFFEEEE))
                                .border(1.dp, Color(0xFFFFCCCC), RoundedCornerShape(10.dp))
                                .padding(10.dp)
                        ) {
                            Text(
                                text = state.validationError,
                                fontSize = 11.sp,
                                color = Color(0xFFD32F2F),
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Bottom Action Buttons: Visible SAVE RECORD Button
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onSave,
                        enabled = !state.isSaving,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrimaryPurple,
                            contentColor = Color.White,
                            disabledContainerColor = PrimaryPurple.copy(alpha = 0.6f),
                            disabledContentColor = Color.White.copy(alpha = 0.8f)
                        )
                    ) {
                        if (state.isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Saving Record...",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_check),
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "SAVE RECORD",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp
                                )
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = onDismiss,
                        enabled = !state.isSaving,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color.Transparent,
                            contentColor = SubtitleMuted
                        ),
                        border = BorderStroke(1.dp, FieldBorder)
                    ) {
                        Text(text = "Cancel", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }
}

@Composable
private fun DateSelectionButton(
    dateText: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(46.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(CardSurface)
            .border(1.dp, FieldBorder, RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = dateText,
                fontSize = 13.sp,
                color = if (dateText == "Select date") SubtitleMuted else TitleDark,
                fontWeight = if (dateText == "Select date") FontWeight.Normal else FontWeight.Medium
            )
            Icon(
                painter = painterResource(id = R.drawable.ic_calendar),
                contentDescription = null,
                tint = PrimaryPurple,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun SelectableChip(
    label: String,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(38.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (isSelected) PrimaryPurple else CardSurface)
            .border(1.dp, if (isSelected) PrimaryPurple else FieldBorder, RoundedCornerShape(10.dp))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) Color.White else TitleDark
        )
    }
}

@Composable
private fun SymptomDraftCard(
    symptom: HistoricalSymptomDraft,
    onRemove: () -> Unit,
    onUpdate: (HistoricalSymptomDraft) -> Unit,
    context: Context
) {
    var severityVal by remember(symptom.severity) {
        mutableStateOf(symptom.severity.toFloatOrNull() ?: 5f)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(PrivacyCardBg)
            .border(1.dp, PrivacyCardBorder, RoundedCornerShape(12.dp))
            .padding(10.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            // Symptom Name & Delete Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = symptom.name,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryPurple
                )

                IconButton(
                    onClick = onRemove,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_trash),
                        contentDescription = "Remove symptom",
                        tint = Color(0xFFC85A70),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // Symptom Date Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Date: ${symptom.date}",
                    fontSize = 11.sp,
                    color = SubtitleMuted
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(CardSurface)
                        .border(1.dp, FieldBorder, RoundedCornerShape(6.dp))
                        .clickable {
                            showDatePickerDialog(context, symptom.date) { newDate ->
                                onUpdate(symptom.copy(date = newDate))
                            }
                        }
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(text = "Change date", fontSize = 10.sp, color = PrimaryPurple, fontWeight = FontWeight.Medium)
                }
            }

            // Severity Slider
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Severity", fontSize = 11.sp, color = SubtitleMuted)
                Text(
                    text = "${severityVal.toInt()}/10",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryPurple
                )
            }
            Slider(
                value = severityVal,
                onValueChange = {
                    severityVal = it
                    onUpdate(symptom.copy(severity = it.toInt().toString()))
                },
                valueRange = 1f..10f,
                steps = 8,
                colors = SliderDefaults.colors(
                    thumbColor = PrimaryPurple,
                    activeTrackColor = PrimaryPurple,
                    inactiveTrackColor = FieldBorder
                ),
                modifier = Modifier.height(24.dp)
            )

            // Duration selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf("1-2 hrs", "Half day", "All day").forEach { durOption ->
                    val isSel = symptom.duration.equals(durOption, ignoreCase = true)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (isSel) PrimaryPurple else CardSurface)
                            .border(1.dp, if (isSel) PrimaryPurple else FieldBorder, RoundedCornerShape(6.dp))
                            .clickable { onUpdate(symptom.copy(duration = durOption)) }
                            .padding(vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = durOption,
                            fontSize = 10.sp,
                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSel) Color.White else TitleDark
                        )
                    }
                }
            }
        }
    }
}

private fun showDatePickerDialog(context: Context, initialDateStr: String, onDateSelected: (String) -> Unit) {
    val cal = Calendar.getInstance()
    try {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH)
        val d = sdf.parse(initialDateStr)
        if (d != null) cal.time = d
    } catch (_: Exception) {}

    DatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
            val selected = String.format(Locale.ENGLISH, "%04d-%02d-%02d", year, month + 1, dayOfMonth)
            onDateSelected(selected)
        },
        cal.get(Calendar.YEAR),
        cal.get(Calendar.MONTH),
        cal.get(Calendar.DAY_OF_MONTH)
    ).show()
}
