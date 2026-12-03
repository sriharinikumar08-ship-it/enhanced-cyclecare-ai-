package com.simats.enhancedcyclecareai.ui.screens.tracking.lifestyle

import android.app.DatePickerDialog
import android.widget.Toast
import kotlin.math.roundToInt
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.simats.enhancedcyclecareai.R
import com.simats.enhancedcyclecareai.data.session.SessionManager
import com.simats.enhancedcyclecareai.ui.components.AppBottomNavigationBar
import com.simats.enhancedcyclecareai.ui.components.TopBarOverflowMenu
import com.simats.enhancedcyclecareai.ui.theme.BadgeBackground
import com.simats.enhancedcyclecareai.ui.theme.CardSurface
import com.simats.enhancedcyclecareai.ui.theme.ElevatedCardSurface
import com.simats.enhancedcyclecareai.ui.theme.ErrorBannerBg
import com.simats.enhancedcyclecareai.ui.theme.ErrorBannerBorder
import com.simats.enhancedcyclecareai.ui.theme.ErrorBannerText
import com.simats.enhancedcyclecareai.ui.theme.FieldBorder
import com.simats.enhancedcyclecareai.ui.theme.MintCardBg
import com.simats.enhancedcyclecareai.ui.theme.PrimaryPurple
import com.simats.enhancedcyclecareai.ui.theme.PrivacyCardBg
import com.simats.enhancedcyclecareai.ui.theme.PrivacyCardBorder
import com.simats.enhancedcyclecareai.ui.theme.SoftPinkBg
import com.simats.enhancedcyclecareai.ui.theme.SoftPurpleBg
import com.simats.enhancedcyclecareai.ui.theme.SplashBackground
import com.simats.enhancedcyclecareai.ui.theme.SubtitleMuted
import com.simats.enhancedcyclecareai.ui.theme.TaglineMuted
import com.simats.enhancedcyclecareai.ui.theme.TealAccent
import com.simats.enhancedcyclecareai.ui.theme.TitleDark
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun LifestyleTrackingScreen(
    modifier: Modifier = Modifier,
    viewModel: LifestyleTrackingViewModel = viewModel(),
    onNavigateBack: () -> Unit = {},
    onNavigateTab: (String) -> Unit = {},
    onNavigateToLifestyleDetails: () -> Unit = {}
) {
    val context = LocalContext.current
    val dateText by viewModel.dateText.collectAsState()
    val sleepHours by viewModel.sleepHours.collectAsState()
    val stressLevel by viewModel.stressLevel.collectAsState()
    val selectedActivity by viewModel.selectedActivity.collectAsState()
    val activeMinutes by viewModel.activeMinutes.collectAsState()
    val exercise1Name by viewModel.exercise1Name.collectAsState()
    val exercise1Minutes by viewModel.exercise1Minutes.collectAsState()
    val exercise2Name by viewModel.exercise2Name.collectAsState()
    val exercise2Minutes by viewModel.exercise2Minutes.collectAsState()
    val hydrationGlasses by viewModel.hydrationGlasses.collectAsState()
    val otherObservations by viewModel.otherObservations.collectAsState()
    val historyRecords by viewModel.historyRecords.collectAsState()
    val isHistoryLoading by viewModel.isHistoryLoading.collectAsState()
    val isSaving by viewModel.isSaving.collectAsState()
    val historyError by viewModel.historyError.collectAsState()
    val saveError by viewModel.saveError.collectAsState()
    val editingRecordId by viewModel.editingRecordId.collectAsState()
    val selectedTab by viewModel.selectedTab.collectAsState()
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.loadHistory(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()
    var recordToDelete by remember { mutableStateOf<SessionManager.LifestyleRecord?>(null) }

    val openDatePicker: () -> Unit = {
        val cal = Calendar.getInstance()
        try {
            val raw = if (dateText.contains("·")) dateText.substringBefore("·").trim() else dateText.trim()
            val sdf = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH)
            val d = sdf.parse(raw)
            if (d != null) cal.time = d
        } catch (_: Exception) {}

        val picker = DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                val selectedCal = Calendar.getInstance().apply {
                    set(year, month, dayOfMonth)
                }
                val formatted = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH).format(selectedCal.time)
                val todayStr = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH).format(Date())
                val suffix = if (formatted == todayStr) " · Today" else ""
                viewModel.onDateSelected(context, "$formatted$suffix")
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        )
        val endOfToday = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
        }.timeInMillis
        picker.datePicker.maxDate = endOfToday
        picker.show()
    }

    LaunchedEffect(Unit) {
        viewModel.loadDate(context)
        viewModel.uiEvent.collect { event ->
            when (event) {
                is LifestyleTrackingUiEvent.NavigateBack -> onNavigateBack()
                is LifestyleTrackingUiEvent.ShowToast -> {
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
        if (recordToDelete != null) {
            val target = recordToDelete!!
            val cleanDate = if (target.date.contains("·")) target.date.substringBefore("·").trim() else target.date.trim()
            AlertDialog(
                onDismissRequest = { recordToDelete = null },
                title = {
                    Text(
                        text = "Delete Lifestyle Record",
                        fontWeight = FontWeight.Bold,
                        color = TitleDark
                    )
                },
                text = {
                    Text(
                        text = "Are you sure you want to delete the lifestyle record for $cleanDate? This will remove sleep, stress, activity and hydration details for this day.",
                        color = SubtitleMuted,
                        fontSize = 14.sp
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            viewModel.deleteRecord(context, target)
                            recordToDelete = null
                        }
                    ) {
                        Text("Delete", color = Color(0xFFD32F2F), fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { recordToDelete = null }) {
                        Text("Cancel", color = SubtitleMuted)
                    }
                },
                containerColor = CardSurface,
                shape = RoundedCornerShape(16.dp)
            )
        }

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
                LifestyleHeader(
                    onBackClick = {
                        viewModel.onBackClicked()
                    },
                    onNavigateHome = {
                        onNavigateTab("Home")
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 2. Date Field
                LifestyleInputField(
                    label = "Date",
                    value = dateText,
                    onValueChange = { viewModel.onDateSelected(context, it) },
                    trailingIconRes = R.drawable.ic_calendar,
                    readOnly = true,
                    onClick = openDatePicker
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Quick Calendar Options
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val todayDateStr = remember {
                        val fmt = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH)
                        "${fmt.format(Date())} · Today"
                    }
                    val yesterdayDateStr = remember {
                        val fmt = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH)
                        val c = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
                        fmt.format(c.time)
                    }

                    val isTodaySelected = dateText.contains("Today") || dateText.trim() == todayDateStr.split("·").first().trim()
                    val isYesterdaySelected = dateText.trim() == yesterdayDateStr.trim()

                    QuickDateChip(
                        label = "Today",
                        isSelected = isTodaySelected,
                        onClick = { viewModel.onDateSelected(context, todayDateStr) }
                    )

                    QuickDateChip(
                        label = "Yesterday",
                        isSelected = isYesterdaySelected,
                        onClick = { viewModel.onDateSelected(context, yesterdayDateStr) }
                    )

                    QuickDateChip(
                        label = "Calendar...",
                        iconRes = R.drawable.ic_calendar,
                        isSelected = !isTodaySelected && !isYesterdaySelected,
                        onClick = openDatePicker
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // 3. Rest & Recovery Card
                RestRecoveryCard(
                    sleepHours = sleepHours,
                    onSleepHoursChange = viewModel::onSleepHoursChange,
                    formatSleepHours = viewModel::formatSleepHours
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 4. Stress Today Card
                StressLevelCard(
                    stressLevel = stressLevel,
                    onStressChange = viewModel::onStressLevelChange,
                    formatStressLevel = viewModel::formatStressLevel
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 5. Physical Activity Card
                PhysicalActivityCard(
                    selectedActivity = selectedActivity,
                    onActivityChange = viewModel::onActivityChange,
                    activeMinutes = activeMinutes,
                    onMinutesChange = viewModel::onActiveMinutesChange,
                    exercise1Name = exercise1Name,
                    onExercise1NameChange = viewModel::onExercise1NameChange,
                    exercise1Minutes = exercise1Minutes,
                    onExercise1MinutesChange = viewModel::onExercise1MinutesChange,
                    exercise2Name = exercise2Name,
                    onExercise2NameChange = viewModel::onExercise2NameChange,
                    exercise2Minutes = exercise2Minutes,
                    onExercise2MinutesChange = viewModel::onExercise2MinutesChange
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 6. Hydration Card
                HydrationCard(
                    hydrationGlasses = hydrationGlasses,
                    onAdd = viewModel::addHydration,
                    onRemove = viewModel::removeHydration
                )

                Spacer(modifier = Modifier.height(20.dp))

                // 7. Other Observations Field
                Text(
                    text = "Other observations · optional",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = TitleDark
                )

                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = otherObservations,
                    onValueChange = viewModel::onOtherObservationsChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(90.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = CardSurface,
                        unfocusedContainerColor = CardSurface,
                        focusedBorderColor = PrimaryPurple,
                        unfocusedBorderColor = FieldBorder,
                        focusedTextColor = TitleDark,
                        unfocusedTextColor = TitleDark
                    )
                )

                Spacer(modifier = Modifier.height(20.dp))

                // 8. Disclaimer Card
                LifestyleDisclaimerCard()

                Spacer(modifier = Modifier.height(20.dp))

                // 9. Save Button
                if (saveError != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(ErrorBannerBg)
                            .border(1.dp, ErrorBannerBorder, RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Column {
                            Text(
                                text = saveError ?: "",
                                fontSize = 12.sp,
                                color = ErrorBannerText,
                                lineHeight = 16.sp
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Retry Sync →",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryPurple,
                                modifier = Modifier.clickable { viewModel.loadHistory(context) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }

                Button(
                    onClick = {
                        viewModel.onSaveAndContinue(context)
                    },
                    enabled = !isSaving,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryPurple,
                        contentColor = Color.White
                    )
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_check_circle),
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = when {
                                isSaving -> "Saving..."
                                editingRecordId != null -> "Update Lifestyle Log"
                                else -> "Save Lifestyle Log"
                            },
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                if (editingRecordId != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    TextButton(
                        onClick = { viewModel.cancelEdit() },
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text("Cancel Editing Existing Entry", color = PrimaryPurple, fontSize = 13.sp)
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // 10. Previous Lifestyle History Section (matches Previous Cycle History)
                LifestyleHistorySection(
                    records = historyRecords,
                    isLoading = isHistoryLoading,
                    errorMessage = historyError,
                    onRetryLoad = { viewModel.loadHistory(context) },
                    onViewFullHistory = onNavigateToLifestyleDetails,
                    onEditClick = { record ->
                        viewModel.editRecord(context, record)
                        coroutineScope.launch { scrollState.animateScrollTo(0) }
                    },
                    onDeleteClick = { record ->
                        recordToDelete = record
                    }
                )

                Spacer(modifier = Modifier.height(24.dp))
            }
        }

        // 10. Bottom Navigation Bar
        AppBottomNavigationBar(
            selectedTab = "Track",
            onTabSelected = onNavigateTab,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
private fun LifestyleHeader(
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
                text = "TRACK · DAILY RHYTHM",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryPurple,
                letterSpacing = 1.sp
            )
            Text(
                text = "Lifestyle tracking",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TitleDark
            )
        }

        TopBarOverflowMenu(
            screenName = "Lifestyle Tracking",
            onNavigateHome = onNavigateHome
        )
    }
}

@Composable
private fun RestRecoveryCard(
    sleepHours: Int,
    onSleepHoursChange: (Float) -> Unit,
    formatSleepHours: (Int) -> String
) {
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
                Icon(
                    painter = painterResource(id = R.drawable.ic_lifestyle),
                    contentDescription = null,
                    tint = PrimaryPurple,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Rest & recovery",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TitleDark
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Sleep Hours",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = TitleDark
                )
                Text(
                    text = formatSleepHours(sleepHours),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryPurple
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Slider(
                value = sleepHours.toFloat(),
                onValueChange = onSleepHoursChange,
                valueRange = 0f..24f,
                steps = 23,
                colors = SliderDefaults.colors(
                    thumbColor = PrimaryPurple,
                    activeTrackColor = PrimaryPurple,
                    inactiveTrackColor = PrivacyCardBorder
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "0 hours", fontSize = 11.sp, color = SubtitleMuted)
                Text(text = "24 hours", fontSize = 11.sp, color = SubtitleMuted)
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Last night's sleep. An estimate is okay.",
                fontSize = 12.sp,
                color = SubtitleMuted
            )
        }
    }
}

@Composable
private fun StressLevelCard(
    stressLevel: Int,
    onStressChange: (Float) -> Unit,
    formatStressLevel: (Int) -> String
) {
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
                Icon(
                    painter = painterResource(id = R.drawable.ic_sparkles),
                    contentDescription = null,
                    tint = PrimaryPurple,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Your stress today",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TitleDark
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Stress Level",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = TitleDark
                )
                Text(
                    text = formatStressLevel(stressLevel),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryPurple
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Slider(
                value = stressLevel.toFloat(),
                onValueChange = onStressChange,
                valueRange = 0f..5f,
                steps = 4,
                colors = SliderDefaults.colors(
                    thumbColor = PrimaryPurple,
                    activeTrackColor = PrimaryPurple,
                    inactiveTrackColor = PrivacyCardBorder
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "0 · Very Low", fontSize = 11.sp, color = SubtitleMuted)
                Text(text = "5 · Very High", fontSize = 11.sp, color = SubtitleMuted)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PhysicalActivityCard(
    selectedActivity: String,
    onActivityChange: (String) -> Unit,
    activeMinutes: String,
    onMinutesChange: (String) -> Unit,
    exercise1Name: String,
    onExercise1NameChange: (String) -> Unit,
    exercise1Minutes: String,
    onExercise1MinutesChange: (String) -> Unit,
    exercise2Name: String,
    onExercise2NameChange: (String) -> Unit,
    exercise2Minutes: String,
    onExercise2MinutesChange: (String) -> Unit
) {
    val normalizedSelected = LifestyleTrackingViewModel.normalizeActivityCategory(selectedActivity)
    var fillTargetIndex by remember { mutableStateOf(1) }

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
                text = "Physical Activity",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TitleDark
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Select your daily movement, rest day, or calming breathing activity.",
                fontSize = 12.sp,
                color = SubtitleMuted
            )

            Spacer(modifier = Modifier.height(12.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LifestyleTrackingViewModel.ACTIVITY_OPTIONS.forEach { activity ->
                    val isSelected = activity == normalizedSelected
                    ActivityChip(
                        label = activity,
                        isSelected = isSelected,
                        onClick = { onActivityChange(activity) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (normalizedSelected == "Workout / Exercise") {
                val m1 = exercise1Minutes.toIntOrNull() ?: 0
                val m2 = exercise2Minutes.toIntOrNull() ?: 0
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(ElevatedCardSurface)
                        .border(1.dp, FieldBorder, RoundedCornerShape(14.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Record 2 Exercises & Duration",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryPurple
                    )
                    Text(
                        text = "Quick-pick gentle exercises (tapping fills Exercise $fillTargetIndex):",
                        fontSize = 11.sp,
                        color = SubtitleMuted
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        LifestyleTrackingViewModel.GENTLE_EXERCISE_PRESETS.forEach { preset ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(CardSurface)
                                    .border(1.dp, FieldBorder, RoundedCornerShape(14.dp))
                                    .clickable {
                                        if (fillTargetIndex == 1) {
                                            onExercise1NameChange(preset)
                                            fillTargetIndex = 2
                                        } else {
                                            onExercise2NameChange(preset)
                                            fillTargetIndex = 1
                                        }
                                    }
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = preset,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = PrimaryPurple
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = exercise1Name,
                            onValueChange = onExercise1NameChange,
                            label = { Text("Exercise 1", fontSize = 11.sp) },
                            singleLine = true,
                            modifier = Modifier.weight(1.7f),
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = CardSurface,
                                unfocusedContainerColor = CardSurface,
                                focusedBorderColor = PrimaryPurple,
                                unfocusedBorderColor = FieldBorder,
                                focusedTextColor = TitleDark,
                                unfocusedTextColor = TitleDark
                            )
                        )
                        OutlinedTextField(
                            value = exercise1Minutes,
                            onValueChange = onExercise1MinutesChange,
                            label = { Text("Min", fontSize = 11.sp) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(0.8f),
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = CardSurface,
                                unfocusedContainerColor = CardSurface,
                                focusedBorderColor = PrimaryPurple,
                                unfocusedBorderColor = FieldBorder,
                                focusedTextColor = TitleDark,
                                unfocusedTextColor = TitleDark
                            )
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = exercise2Name,
                            onValueChange = onExercise2NameChange,
                            label = { Text("Exercise 2", fontSize = 11.sp) },
                            singleLine = true,
                            modifier = Modifier.weight(1.7f),
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = CardSurface,
                                unfocusedContainerColor = CardSurface,
                                focusedBorderColor = PrimaryPurple,
                                unfocusedBorderColor = FieldBorder,
                                focusedTextColor = TitleDark,
                                unfocusedTextColor = TitleDark
                            )
                        )
                        OutlinedTextField(
                            value = exercise2Minutes,
                            onValueChange = onExercise2MinutesChange,
                            label = { Text("Min", fontSize = 11.sp) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(0.8f),
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = CardSurface,
                                unfocusedContainerColor = CardSurface,
                                focusedBorderColor = PrimaryPurple,
                                unfocusedBorderColor = FieldBorder,
                                focusedTextColor = TitleDark,
                                unfocusedTextColor = TitleDark
                            )
                        )
                    }

                    Text(
                        text = "Total Duration: ${m1 + m2} minutes (${m1}m + ${m2}m)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PrimaryPurple
                    )
                }
            } else {
                Text(
                    text = if (normalizedSelected == "Breathing Exercises") {
                        "Breathing session duration (e.g. Nadi Shodhana, 4-7-8 calm breath)"
                    } else if (normalizedSelected == "Rest Day") {
                        "Rest / gentle recovery duration"
                    } else {
                        "Duration (minutes)"
                    },
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = TitleDark
                )

                Spacer(modifier = Modifier.height(6.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val quickDurations = when (normalizedSelected) {
                        "Breathing Exercises" -> listOf("5 minutes", "10 minutes", "15 minutes", "20 minutes")
                        "Rest Day" -> listOf("0 minutes", "10 minutes", "15 minutes")
                        else -> listOf("15 minutes", "20 minutes", "25 minutes", "30 minutes", "45 minutes")
                    }
                    quickDurations.forEach { dur ->
                        val active = activeMinutes.trim() == dur
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (active) SoftPurpleBg else ElevatedCardSurface)
                                .border(1.dp, if (active) PrimaryPurple else FieldBorder, RoundedCornerShape(14.dp))
                                .clickable { onMinutesChange(dur) }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = dur,
                                fontSize = 11.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                color = if (active) PrimaryPurple else SubtitleMuted
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = activeMinutes,
                    onValueChange = onMinutesChange,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = CardSurface,
                        unfocusedContainerColor = CardSurface,
                        focusedBorderColor = PrimaryPurple,
                        unfocusedBorderColor = FieldBorder,
                        focusedTextColor = TitleDark,
                        unfocusedTextColor = TitleDark
                    )
                )
            }
        }
    }
}

@Composable
private fun ActivityChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val bgColor = if (isSelected) BadgeBackground else CardSurface
    val borderColor = if (isSelected) PrimaryPurple else FieldBorder
    val textColor = if (isSelected) PrimaryPurple else SubtitleMuted

    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(bgColor)
            .border(1.dp, borderColor, CircleShape)
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isSelected) {
            Icon(
                painter = painterResource(id = R.drawable.ic_check),
                contentDescription = null,
                tint = PrimaryPurple,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
        }
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
            color = textColor
        )
    }
}

@Composable
private fun HydrationCard(
    hydrationGlasses: Int,
    onAdd: () -> Unit,
    onRemove: () -> Unit
) {
    val liters = hydrationGlasses * 0.25f

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(MintCardBg)
            .padding(16.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_droplet),
                        contentDescription = null,
                        tint = TealAccent,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Hydration",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TitleDark
                    )
                }

                Text(
                    text = "$liters / 2 L",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TealAccent
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            LinearProgressIndicator(
                progress = { (hydrationGlasses / 8f).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape),
                color = TealAccent,
                trackColor = Color(0xFFC8E6C9)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "$hydrationGlasses of 8 glasses · your personal reminder goal",
                fontSize = 12.sp,
                color = SubtitleMuted
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                // Remove 250ml
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(CardSurface)
                        .border(1.dp, FieldBorder, CircleShape)
                        .clickable { onRemove() }
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(text = "- 250 ml", fontSize = 12.sp, color = TitleDark)
                }

                // Add 250ml
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(BadgeBackground)
                        .border(1.dp, PrimaryPurple, CircleShape)
                        .clickable { onAdd() }
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_check),
                            contentDescription = null,
                            tint = PrimaryPurple,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "+ 250 ml", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PrimaryPurple)
                    }
                }
            }
        }
    }
}

@Composable
private fun LifestyleInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    trailingIconRes: Int,
    readOnly: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = TitleDark
        )

        Spacer(modifier = Modifier.height(6.dp))

        Box(
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                readOnly = readOnly,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = CardSurface,
                    unfocusedContainerColor = CardSurface,
                    focusedBorderColor = PrimaryPurple,
                    unfocusedBorderColor = FieldBorder,
                    focusedTextColor = TitleDark,
                    unfocusedTextColor = TitleDark
                ),
                trailingIcon = {
                    IconButton(
                        onClick = { onClick?.invoke() },
                        enabled = onClick != null
                    ) {
                        Icon(
                            painter = painterResource(id = trailingIconRes),
                            contentDescription = "Select Date",
                            tint = PrimaryPurple,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            )

            if (onClick != null) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onClick)
                )
            }
        }
    }
}

@Composable
private fun QuickDateChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    iconRes: Int? = null
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (isSelected) PrimaryPurple.copy(alpha = 0.14f) else CardSurface)
            .border(
                BorderStroke(
                    1.dp,
                    if (isSelected) PrimaryPurple else FieldBorder
                ),
                RoundedCornerShape(20.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (iconRes != null) {
                Icon(
                    painter = painterResource(id = iconRes),
                    contentDescription = null,
                    tint = if (isSelected) PrimaryPurple else SubtitleMuted,
                    modifier = Modifier.size(14.dp)
                )
            }
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                color = if (isSelected) PrimaryPurple else TitleDark
            )
        }
    }
}

@Composable
private fun LifestyleDisclaimerCard() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(PrivacyCardBg)
            .border(BorderStroke(1.dp, PrivacyCardBorder), RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_sliders),
                contentDescription = null,
                tint = PrimaryPurple,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "Lifestyle entries may be inputs to personalized pattern analysis. They can reveal observations, not prove causes.",
                fontSize = 11.sp,
                color = PrimaryPurple,
                lineHeight = 16.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun LifestyleBottomNavigationBar(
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
            LifestyleNavItem(
                label = "Home",
                iconRes = R.drawable.ic_home_tab,
                isSelected = selectedTab == "Home",
                onClick = { onTabSelected("Home") }
            )
            LifestyleNavItem(
                label = "Track",
                iconRes = R.drawable.ic_calendar,
                isSelected = selectedTab == "Track",
                onClick = { onTabSelected("Track") }
            )
            LifestyleNavItem(
                label = "Insights",
                iconRes = R.drawable.ic_sparkles,
                isSelected = selectedTab == "Insights",
                onClick = { onTabSelected("Insights") }
            )
            LifestyleNavItem(
                label = "Nutrition",
                iconRes = R.drawable.ic_leaf,
                isSelected = selectedTab == "Nutrition",
                onClick = { onTabSelected("Nutrition") }
            )
            LifestyleNavItem(
                label = "Progress",
                iconRes = R.drawable.ic_progress_tab,
                isSelected = selectedTab == "Progress",
                onClick = { onTabSelected("Progress") }
            )
        }
    }
}

@Composable
private fun LifestyleNavItem(
    label: String,
    iconRes: Int,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val tint = if (isSelected) PrimaryPurple else SubtitleMuted
    val bg = if (isSelected) BadgeBackground else Color.Transparent

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = tint
        )
    }
}

@Composable
private fun LifestyleHistorySection(
    records: List<SessionManager.LifestyleRecord>,
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onRetryLoad: () -> Unit = {},
    onViewFullHistory: () -> Unit = {},
    onEditClick: (SessionManager.LifestyleRecord) -> Unit,
    onDeleteClick: (SessionManager.LifestyleRecord) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Previous lifestyle history",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TitleDark
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (records.isNotEmpty()) "${records.size} saved" else "No logs",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = SubtitleMuted
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "View All →",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryPurple,
                    modifier = Modifier.clickable { onViewFullHistory() }
                )
            }
        }

        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(CardSurface)
                    .border(1.dp, FieldBorder, RoundedCornerShape(16.dp))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(
                        color = PrimaryPurple,
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Loading saved lifestyle history...",
                        fontSize = 13.sp,
                        color = SubtitleMuted
                    )
                }
            }
        } else if (errorMessage != null && records.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(ErrorBannerBg)
                    .border(1.dp, ErrorBannerBorder, RoundedCornerShape(16.dp))
                    .padding(18.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Unable to load lifestyle history",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = ErrorBannerText
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = errorMessage,
                        fontSize = 12.sp,
                        color = SubtitleMuted,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    TextButton(onClick = onRetryLoad) {
                        Text("Retry", color = PrimaryPurple, fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else if (records.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(CardSurface)
                    .border(1.dp, FieldBorder, RoundedCornerShape(16.dp))
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_lifestyle),
                        contentDescription = null,
                        tint = PrimaryPurple,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "No saved lifestyle entries in MySQL or device storage.",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TitleDark,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Entries from earlier app versions were local-only and are absent from the database. Any entry you save now (including past dates) syncs permanently to your MySQL account.",
                        fontSize = 12.sp,
                        color = SubtitleMuted,
                        textAlign = TextAlign.Center,
                        lineHeight = 17.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        TextButton(onClick = onRetryLoad) {
                            Text("Sync & Refresh", color = PrimaryPurple, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        TextButton(onClick = onViewFullHistory) {
                            Text("+ Add Past Entry", color = TealAccent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        } else {
            // Summary Card (Cycle Tracking style)
            val avgSleep = remember(records) {
                val avg = records.map { it.sleepHours }.average()
                if (avg.isNaN()) 0.0 else avg
            }
            val avgStress = remember(records) {
                val avg = records.map { it.stressLevel }.average()
                if (avg.isNaN()) 0.0 else avg
            }
            val avgWater = remember(records) {
                val avg = records.map { it.hydration }.average()
                if (avg.isNaN()) 0 else avg.roundToInt()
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
                    Text(
                        text = "Lifestyle Insights & Trends",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TitleDark
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(PrivacyCardBg)
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = "Avg ${String.format(Locale.ENGLISH, "%.1f", avgSleep)}h sleep",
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
                                text = "Avg ${String.format(Locale.ENGLISH, "%.1f", avgStress)}/5 stress",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFFC85A70)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(MintCardBg)
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = "Avg ${avgWater} glasses water",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = TealAccent
                            )
                        }
                    }

                    Text(
                        text = "Tap 'Edit' on any log below to reload and modify its details →",
                        fontSize = 11.sp,
                        color = SubtitleMuted,
                        lineHeight = 15.sp
                    )
                }
            }

            // List of individual records
            records.forEach { record ->
                HistoricalLifestyleCard(
                    record = record,
                    onEditClick = { onEditClick(record) },
                    onDeleteClick = { onDeleteClick(record) }
                )
            }
        }
    }
}

@Composable
private fun HistoricalLifestyleCard(
    record: SessionManager.LifestyleRecord,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val cleanDate = remember(record.date) {
        if (record.date.contains("·")) record.date.substringBefore("·").trim() else record.date.trim()
    }
    val stressDesc = when (record.stressLevel) {
        0 -> "Very Low"
        1 -> "Low"
        2 -> "Mild"
        3 -> "Moderate"
        4 -> "High"
        5 -> "Very High"
        else -> "Moderate"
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
            // Header Row: Date & Actions (Edit / Delete)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_calendar),
                        contentDescription = null,
                        tint = PrimaryPurple,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = cleanDate,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TitleDark
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Edit action button
                    IconButton(
                        onClick = onEditClick,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_edit),
                            contentDescription = "Edit record for $cleanDate",
                            tint = PrimaryPurple,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    // Delete action button
                    IconButton(
                        onClick = onDeleteClick,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_trash),
                            contentDescription = "Delete record for $cleanDate",
                            tint = Color(0xFFD32F2F),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Metric Tag Chips Row (Sleep, Stress, Activity, Hydration)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Sleep chip
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(SoftPurpleBg)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${record.sleepHours}h sleep",
                        fontSize = 10.sp,
                        color = PrimaryPurple,
                        fontWeight = FontWeight.Medium
                    )
                }

                // Stress chip
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(SoftPinkBg)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${record.stressLevel}/5 $stressDesc",
                        fontSize = 10.sp,
                        color = Color(0xFFC85A70),
                        fontWeight = FontWeight.Medium
                    )
                }

                // Activity chip
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(BadgeBackground)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    val actMin = record.activeMinutes.replace(" minutes", "m").replace(" minute", "m")
                    Text(
                        text = "${record.activity} · $actMin",
                        fontSize = 10.sp,
                        color = PrimaryPurple,
                        fontWeight = FontWeight.Medium
                    )
                }

                // Hydration chip
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(MintCardBg)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${record.hydration} glasses",
                        fontSize = 10.sp,
                        color = TealAccent,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Observations / Notes if present
            if (record.observations.isNotBlank()) {
                Text(
                    text = "Observations: ${record.observations}",
                    fontSize = 11.sp,
                    color = SubtitleMuted,
                    lineHeight = 15.sp,
                    fontStyle = FontStyle.Italic
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LifestyleTrackingScreenPreview() {
    LifestyleTrackingScreen()
}
