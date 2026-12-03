package com.simats.enhancedcyclecareai.ui.screens.nutrition
import com.simats.enhancedcyclecareai.ui.theme.PrivacyCardBg
import com.simats.enhancedcyclecareai.ui.theme.CardSurface

import android.app.DatePickerDialog
import android.widget.Toast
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.simats.enhancedcyclecareai.R
import com.simats.enhancedcyclecareai.ui.components.AppBottomNavigationBar
import com.simats.enhancedcyclecareai.ui.components.TopBarOverflowMenu
import com.simats.enhancedcyclecareai.ui.theme.FieldBorder
import com.simats.enhancedcyclecareai.ui.theme.PrimaryPurple
import com.simats.enhancedcyclecareai.ui.theme.SubtitleMuted
import com.simats.enhancedcyclecareai.ui.theme.CardSurface
import com.simats.enhancedcyclecareai.ui.theme.ElevatedCardSurface
import com.simats.enhancedcyclecareai.ui.theme.FieldBorder
import com.simats.enhancedcyclecareai.ui.theme.PrimaryPurple
import com.simats.enhancedcyclecareai.ui.theme.PrimaryPurpleDark
import com.simats.enhancedcyclecareai.ui.theme.PrivacyCardBorder
import com.simats.enhancedcyclecareai.ui.theme.SoftGreenBg
import com.simats.enhancedcyclecareai.ui.theme.SoftPinkBg
import com.simats.enhancedcyclecareai.ui.theme.SoftPurpleBg
import com.simats.enhancedcyclecareai.ui.theme.SplashBackground
import com.simats.enhancedcyclecareai.ui.theme.SubtitleMuted
import com.simats.enhancedcyclecareai.ui.theme.TaglineMuted
import com.simats.enhancedcyclecareai.ui.theme.TitleDark
import java.util.Calendar

// Theme-adaptive Baby Pink & Dark Mode palette aliases
private val ScreenBg: Color get() = SplashBackground
private val CardWhite: Color get() = CardSurface
private val LightBorder: Color get() = FieldBorder

private val FieldTextColor: Color get() = TitleDark
private val FieldPlaceholderColor: Color get() = SubtitleMuted
private val FieldContainerColor: Color get() = CardSurface
private val FieldBorderFocused: Color get() = PrimaryPurple
private val FieldBorderUnfocused: Color get() = FieldBorder
private val DialogLabelColor: Color get() = TitleDark
private val ChipUnselectedBg: Color get() = ElevatedCardSurface
private val ChipUnselectedBorder: Color get() = PrivacyCardBorder
private val ChipUnselectedText: Color get() = TitleDark
private val ButtonDisabledBg: Color get() = SoftPurpleBg
private val ButtonDisabledText: Color get() = TaglineMuted

// Meal Category Colors
private val BreakfastContainer: Color get() = ElevatedCardSurface
private val BreakfastBorder = Color(0xFFF4B89B)
private val BreakfastBadge: Color get() = SoftPinkBg
private val BreakfastText = Color(0xFFD96432)

private val LunchContainer: Color get() = SoftGreenBg
private val LunchBorder = Color(0xFF9AD9AE)
private val LunchBadge: Color get() = SoftGreenBg
private val LunchText = Color(0xFF2E7D32)

private val SnacksContainer: Color get() = SoftPurpleBg
private val SnacksBorder: Color get() = PrivacyCardBorder
private val SnacksBadge: Color get() = SoftPurpleBg
private val SnacksText: Color get() = PrimaryPurple

private val DinnerContainer: Color get() = ElevatedCardSurface
private val DinnerBorder: Color get() = PrivacyCardBorder
private val DinnerBadge: Color get() = SoftPurpleBg
private val DinnerText: Color get() = PrimaryPurpleDark

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MealAndNutritionLogScreen(
    modifier: Modifier = Modifier,
    viewModel: MealAndNutritionLogViewModel = viewModel(),
    onNavigateBack: () -> Unit = {},
    onNavigateTab: (String) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val selectedTab by viewModel.selectedTab.collectAsState()
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    var mealToDelete by remember { mutableStateOf<LoggedMealItem?>(null) }

    LaunchedEffect(Unit) {
        viewModel.loadUserMealLogs(context)
    }

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is MealAndNutritionLogUiEvent.NavigateBack -> onNavigateBack()
                is MealAndNutritionLogUiEvent.ShowToast -> Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    // DatePicker dialog for main calendar view
    val calendar = remember { Calendar.getInstance() }
    val datePickerDialog = remember {
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                val monthStr = String.format("%02d", month + 1)
                val dayStr = String.format("%02d", dayOfMonth)
                val picked = "$year-$monthStr-$dayStr"
                viewModel.onDateSelectedFromCalendar(picked)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ScreenBg)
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
                LogHeader(
                    subtitle = uiState.subtitle,
                    title = uiState.title,
                    onBackClick = { viewModel.onBackClicked() }
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 2. Date Range Header & Calendar Navigation
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(CardWhite)
                                .border(1.dp, LightBorder, CircleShape)
                                .clickable { viewModel.previousWeek() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_arrow_back),
                                contentDescription = "Previous week",
                                tint = TitleDark,
                                modifier = Modifier.size(14.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Text(
                            text = uiState.dateRangeHeader,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TitleDark
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(CardWhite)
                                .border(1.dp, LightBorder, CircleShape)
                                .clickable { viewModel.nextWeek() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_arrow_right),
                                contentDescription = "Next week",
                                tint = TitleDark,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    Text(
                        text = "Calendar view",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PrimaryPurple,
                        modifier = Modifier.clickable {
                            datePickerDialog.show()
                        }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // 3. Week Day Selector Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    uiState.days.forEach { day ->
                        DaySelectorItem(
                            day = day,
                            onClick = { viewModel.onDaySelected(day.dateString) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 4. Summary Cards Row (2 bright cards)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Card 1: Logged slots
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(LunchContainer)
                            .border(1.dp, LunchBorder, RoundedCornerShape(16.dp))
                            .padding(14.dp)
                    ) {
                        Column {
                            Text(
                                text = uiState.loggedSlotsValue,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = LunchText
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = uiState.loggedSlotsLabel,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = TitleDark
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = uiState.loggedSlotsSub,
                                fontSize = 11.sp,
                                color = SubtitleMuted
                            )
                        }
                    }

                    // Card 2: Followed / Adherence
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(SnacksContainer)
                            .border(1.dp, SnacksBorder, RoundedCornerShape(16.dp))
                            .padding(14.dp)
                    ) {
                        Column {
                            Text(
                                text = uiState.followedValue,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryPurple
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = uiState.followedLabel,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = TitleDark
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = uiState.followedSub,
                                fontSize = 11.sp,
                                color = SubtitleMuted
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 5. Today's AI Recommended Meal Recording Section
                TodayAiRecordingHeader(
                    todayFormatted = uiState.todayDateFormatted,
                    isTodaySelected = uiState.isTodaySelected,
                    selectedDate = uiState.selectedDateString
                )

                Spacer(modifier = Modifier.height(14.dp))

                if (uiState.isTodaySelected) {
                    // Display all 4 AI Recommended Meal Recording Cards directly on screen
                    uiState.todayMealSlots.forEach { slot ->
                        TodayMealSlotCard(
                            slot = slot,
                            isSaving = uiState.isSavingMeal,
                            onSaveSlot = { status, actualFood ->
                                viewModel.onSaveDailyMealSlot(context, slot.category, status, actualFood)
                            }
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                    }
                } else {
                    // Category Filter Chips Row (When browsing a past date)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        uiState.categories.forEach { cat ->
                            val isSelected = cat == uiState.selectedCategory
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(if (isSelected) PrimaryPurple else CardWhite)
                                    .border(
                                        1.dp,
                                        if (isSelected) PrimaryPurple else LightBorder,
                                        RoundedCornerShape(20.dp)
                                    )
                                    .clickable { viewModel.onCategorySelected(cat) }
                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (isSelected && cat == "All") {
                                        Icon(
                                            painter = painterResource(id = R.drawable.ic_check),
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                    }
                                    Text(
                                        text = cat,
                                        fontSize = 13.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) Color.White else TitleDark
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Categorized Meal Sections for selected past date
                    uiState.categorySections.forEach { section ->
                        MealCategorySectionCard(
                            section = section,
                            onAddMeal = { viewModel.onOpenAddMealDialog(category = section.categoryName, mode = MealEntryMode.DAILY, date = uiState.selectedDateString) },
                            onEditMeal = { viewModel.onOpenEditMealDialog(it) },
                            onDeleteMeal = { mealToDelete = it }
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                    }
                }

                // 6. Historical Entry Mode Action Card
                HistoricalEntryCard(
                    onOpenHistoricalEntry = {
                        viewModel.onOpenAddMealDialog(mode = MealEntryMode.HISTORICAL)
                    }
                )

                Spacer(modifier = Modifier.height(14.dp))

                Spacer(modifier = Modifier.height(10.dp))

                // 8. Previous Meal History Section (Directly on screen, identical in design and depth to Cycle Tracking)
                PreviousMealHistorySection(
                    mealHistories = uiState.mealHistories,
                    onSelectDate = { dateStr ->
                        viewModel.onSelectDateFromHistory(dateStr)
                    },
                    onOpenHistoricalEntry = {
                        viewModel.onOpenAddMealDialog(mode = MealEntryMode.HISTORICAL)
                    },
                    onEditMeal = { meal ->
                        viewModel.onOpenEditMealDialog(meal)
                    },
                    onDeleteMeal = { meal ->
                        mealToDelete = meal
                    }
                )

                Spacer(modifier = Modifier.height(20.dp))

                // 9. Nutrition Activity Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(CardWhite)
                        .border(1.dp, LightBorder, RoundedCornerShape(18.dp))
                        .padding(16.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(LunchContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_leaf),
                                    contentDescription = null,
                                    tint = LunchText,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = uiState.nutritionActivityTitle,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = TitleDark
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = uiState.nutritionActivityText,
                            fontSize = 13.sp,
                            color = SubtitleMuted,
                            lineHeight = 18.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 10. Footer Disclaimer
                Text(
                    text = uiState.footerDisclaimer,
                    fontSize = 11.sp,
                    color = SubtitleMuted,
                    lineHeight = 15.sp,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(24.dp))
            }
        }

        // 11. Bottom Navigation Bar
        AppBottomNavigationBar(
            selectedTab = "Nutrition",
            onTabSelected = onNavigateTab,
            modifier = Modifier.align(Alignment.BottomCenter)
        )

        // 12. Add Meal Dialog (Supports both Daily Tracking and Historical Entry)
        if (uiState.isAddMealDialogVisible) {
            AddMealDialog(
                initialMode = uiState.entryMode,
                prefilledCategory = uiState.prefilledCategory,
                prefilledDate = uiState.prefilledDate.ifBlank { uiState.selectedDateString },
                isSaving = uiState.isSavingMeal,
                onDismiss = { viewModel.onCloseAddMealDialog() },
                onSave = { title, cat, status, notes, date, isHistorical, portion ->
                    viewModel.onSaveMeal(
                        context = context,
                        mealTitle = title,
                        mealCategory = cat,
                        status = status,
                        notes = notes,
                        date = date,
                        isHistorical = isHistorical,
                        portion = portion
                    )
                }
            )
        }

        // 13. Edit Meal Dialog
        if (uiState.isEditMealDialogVisible && uiState.editingMeal != null) {
            EditMealDialog(
                meal = uiState.editingMeal!!,
                onDismiss = { viewModel.onCloseEditMealDialog() },
                onUpdate = { mealId, title, cat, status, notes, date, isHistorical, portion ->
                    viewModel.onUpdateMeal(
                        context = context,
                        mealId = mealId,
                        newTitle = title,
                        newCategory = cat,
                        newStatus = status,
                        newNotes = notes,
                        newDate = date,
                        isHistorical = isHistorical,
                        newPortion = portion
                    )
                }
            )
        }

        // 14. Delete Confirmation Dialog
        if (mealToDelete != null) {
            val meal = mealToDelete!!
            AlertDialog(
                onDismissRequest = { mealToDelete = null },
                title = {
                    Text(
                        text = "Delete Meal Record",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TitleDark
                    )
                },
                text = {
                    Text(
                        text = "Are you sure you want to delete '${meal.title}' (${meal.category}) recorded on ${meal.date}? This record will be permanently removed from your meal history.",
                        fontSize = 14.sp,
                        color = TitleDark,
                        lineHeight = 20.sp
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val id = meal.id
                            mealToDelete = null
                            viewModel.onDeleteMeal(context, id)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFDC2626),
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Delete", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { mealToDelete = null }) {
                        Text("Cancel", color = SubtitleMuted, fontWeight = FontWeight.SemiBold)
                    }
                },
                shape = RoundedCornerShape(16.dp),
                containerColor = CardWhite
            )
        }
    }
}

@Composable
private fun LogHeader(
    subtitle: String,
    title: String,
    onBackClick: () -> Unit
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
                .background(CardWhite)
                .border(1.dp, LightBorder, RoundedCornerShape(12.dp))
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
            screenName = "Meal & Nutrition Log",
            onNavigateHome = onBackClick
        )
    }
}

@Composable
private fun DaySelectorItem(
    day: DayItem,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (day.isSelected) PrimaryPurple else CardWhite)
            .border(
                1.dp,
                if (day.isSelected) PrimaryPurple else LightBorder,
                RoundedCornerShape(14.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 10.dp)
    ) {
        Text(
            text = day.dayLetter,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = if (day.isSelected) Color.White.copy(alpha = 0.85f) else SubtitleMuted
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "${day.dayNumber}",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = if (day.isSelected) Color.White else TitleDark
        )
    }
}

@Composable
private fun TodayAiRecordingHeader(
    todayFormatted: String,
    isTodaySelected: Boolean,
    selectedDate: String
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFFFBF8FD))
            .border(1.dp, PrivacyCardBorder, RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(SoftPurpleBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_sparkles),
                    contentDescription = null,
                    tint = PrimaryPurple,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = if (isTodaySelected) "Today's AI Recommended Meals" else "Meal History for $selectedDate",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TitleDark
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (isTodaySelected) {
                        if (todayFormatted.isNotBlank()) todayFormatted else "Record Followed, Not Followed, Skipped or Replaced"
                    } else {
                        "Viewing past records. Tap Today on the calendar to record today's meals."
                    },
                    fontSize = 12.sp,
                    color = SubtitleMuted
                )
            }
        }
    }
}

@Composable
private fun TodayMealSlotCard(
    slot: TodayMealSlotItem,
    isSaving: Boolean,
    onSaveSlot: (status: String, actualFood: String) -> Unit
) {
    var selectedStatus by remember(slot.currentStatus) { mutableStateOf(slot.currentStatus) }
    var actualFoodText by remember(slot.actualFoodEaten) { mutableStateOf(slot.actualFoodEaten) }

    val (badgeBg, badgeBorder, badgeText) = when {
        slot.category.contains("Break", ignoreCase = true) ->
            Tuple3(BreakfastContainer, BreakfastBorder, BreakfastText)
        slot.category.contains("Lunch", ignoreCase = true) ->
            Tuple3(LunchContainer, LunchBorder, LunchText)
        slot.category.contains("Snack", ignoreCase = true) ->
            Tuple3(SnacksContainer, SnacksBorder, SnacksText)
        else ->
            Tuple3(DinnerContainer, DinnerBorder, DinnerText)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(CardWhite)
            .border(1.dp, LightBorder, RoundedCornerShape(18.dp))
            .padding(16.dp)
    ) {
        Column {
            // Header Row: Category Badge + AI label + Saved status pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(badgeBg)
                            .border(0.5.dp, badgeBorder, RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = slot.category.uppercase(),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = badgeText
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(SoftPurpleBg)
                            .padding(horizontal = 7.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "TODAY'S AI RECOMMENDATION",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryPurple,
                            letterSpacing = 0.5.sp
                        )
                    }
                }

                if (slot.isSaved && !slot.currentStatus.isNullOrBlank()) {
                    val (savedBg, savedColor) = when (slot.currentStatus) {
                        "Followed" -> Pair(Color(0xFFDCFCE7), Color(0xFF15803D))
                        "Not Followed" -> Pair(Color(0xFFFEF3C7), Color(0xFFB45309))
                        "Skipped" -> Pair(Color(0xFFF1F5F9), Color(0xFF475569))
                        "Replaced" -> Pair(SoftPurpleBg, Color(0xFF7C3AED))
                        else -> Pair(SoftPurpleBg, PrimaryPurple)
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(savedBg)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "${slot.currentStatus} ✓",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = savedColor
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // AI Recommended Meal Row: Picture + Dish Name
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                com.simats.enhancedcyclecareai.ui.components.RealisticMediaImage(
                    photoRes = com.simats.enhancedcyclecareai.domain.media.MediaCatalog.forMeal(slot.recommendedMealTitle).photoRes,
                    contentDescription = slot.recommendedMealTitle,
                    cornerRadius = 12.dp,
                    modifier = Modifier.size(56.dp)
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = slot.recommendedMealTitle,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TitleDark,
                        lineHeight = 20.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "AI-recommended meal for you today",
                        fontSize = 12.sp,
                        color = SubtitleMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Status Selector Label
            Text(
                text = "Did you follow this recommendation?",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = DialogLabelColor
            )

            Spacer(modifier = Modifier.height(8.dp))

            // 4 Status Buttons in 2x2 grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // 1. Followed
                StatusButton(
                    modifier = Modifier.weight(1f),
                    label = "Followed",
                    symbol = "✓",
                    isSelected = selectedStatus == "Followed",
                    activeColor = Color(0xFF15803D),
                    activeContainer = Color(0xFFDCFCE7),
                    onClick = {
                        selectedStatus = "Followed"
                        actualFoodText = slot.recommendedMealTitle
                    }
                )

                // 2. Not Followed
                StatusButton(
                    modifier = Modifier.weight(1f),
                    label = "Not Followed",
                    symbol = "✕",
                    isSelected = selectedStatus == "Not Followed",
                    activeColor = Color(0xFFB45309),
                    activeContainer = Color(0xFFFEF3C7),
                    onClick = {
                        selectedStatus = "Not Followed"
                        if (actualFoodText == slot.recommendedMealTitle) actualFoodText = ""
                    }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // 3. Skipped
                StatusButton(
                    modifier = Modifier.weight(1f),
                    label = "Skipped",
                    symbol = "⊘",
                    isSelected = selectedStatus == "Skipped",
                    activeColor = Color(0xFF475569),
                    activeContainer = Color(0xFFE2E8F0),
                    onClick = {
                        selectedStatus = "Skipped"
                        actualFoodText = ""
                    }
                )

                // 4. Replaced
                StatusButton(
                    modifier = Modifier.weight(1f),
                    label = "Replaced",
                    symbol = "↻",
                    isSelected = selectedStatus == "Replaced",
                    activeColor = Color(0xFF7C3AED),
                    activeContainer = SoftPurpleBg,
                    onClick = {
                        selectedStatus = "Replaced"
                        if (actualFoodText == slot.recommendedMealTitle) actualFoodText = ""
                    }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Dynamic Context / Food Input
            when (selectedStatus) {
                "Followed" -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFF0FDF4))
                            .border(1.dp, Color(0xFFBBF7D0), RoundedCornerShape(12.dp))
                            .padding(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_check_circle),
                                contentDescription = null,
                                tint = Color(0xFF16A34A),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Actual meal eaten: ${slot.recommendedMealTitle}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF15803D)
                            )
                        }
                    }
                }

                "Not Followed" -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFFFFBEB))
                            .border(1.dp, Color(0xFFFDE68A), RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "What food did you actually eat?",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFB45309)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = actualFoodText,
                            onValueChange = { actualFoodText = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = {
                                Text("e.g. 2 Idlis with Sambar", fontSize = 13.sp, color = FieldPlaceholderColor)
                            },
                            textStyle = TextStyle(
                                color = FieldTextColor,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = CardSurface,
                                unfocusedContainerColor = CardSurface,
                                focusedBorderColor = FieldBorderFocused,
                                unfocusedBorderColor = FieldBorderUnfocused,
                                cursorColor = PrimaryPurple
                            )
                        )
                    }
                }

                "Replaced" -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(SoftPurpleBg)
                            .border(1.dp, PrivacyCardBorder, RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "Replacement food eaten instead:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF7C3AED)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = actualFoodText,
                            onValueChange = { actualFoodText = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = {
                                Text("e.g. Vegetable Dosa", fontSize = 13.sp, color = FieldPlaceholderColor)
                            },
                            textStyle = TextStyle(
                                color = FieldTextColor,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = CardSurface,
                                unfocusedContainerColor = CardSurface,
                                focusedBorderColor = FieldBorderFocused,
                                unfocusedBorderColor = FieldBorderUnfocused,
                                cursorColor = PrimaryPurple
                            )
                        )
                    }
                }

                "Skipped" -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFF8FAFC))
                            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = "⊘ Recorded as skipped. No food consumed for this meal slot.",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF475569)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Save / Update Record Button
            val isButtonEnabled = selectedStatus != null &&
                    !(selectedStatus in listOf("Not Followed", "Replaced") && actualFoodText.isBlank())

            val buttonText = when {
                selectedStatus == null -> "Select a status above to record"
                slot.isSaved -> "Update ${slot.category} Record"
                else -> "Save ${slot.category} Record"
            }

            Button(
                onClick = {
                    if (selectedStatus != null) {
                        onSaveSlot(selectedStatus!!, actualFoodText)
                    }
                },
                enabled = isButtonEnabled && !isSaving,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryPurple,
                    contentColor = Color.White,
                    disabledContainerColor = ButtonDisabledBg,
                    disabledContentColor = ButtonDisabledText
                )
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = buttonText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusButton(
    modifier: Modifier = Modifier,
    label: String,
    symbol: String,
    isSelected: Boolean,
    activeColor: Color,
    activeContainer: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(40.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) activeContainer else CardWhite)
            .border(
                width = if (isSelected) 1.5.dp else 1.dp,
                color = if (isSelected) activeColor else FieldBorderUnfocused,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = symbol,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) activeColor else FieldPlaceholderColor
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                color = if (isSelected) activeColor else ChipUnselectedText
            )
        }
    }
}

@Composable
private fun HistoricalEntryCard(
    onOpenHistoricalEntry: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CardWhite)
            .border(1.dp, LightBorder, RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Record past meals from memory?",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = TitleDark
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Select any past cycle date without adherence tracking.",
                    fontSize = 11.sp,
                    color = SubtitleMuted
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = onOpenHistoricalEntry,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SoftPurpleBg,
                    contentColor = Color(0xFF6D28D9)
                ),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "+ Past Meal",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun MealCategorySectionCard(
    section: MealCategorySection,
    onAddMeal: () -> Unit,
    onEditMeal: (LoggedMealItem) -> Unit = {},
    onDeleteMeal: (LoggedMealItem) -> Unit = {}
) {
    // Pastel styling based on category
    val (headerBg, headerBorder, badgeBg, badgeText) = when {
        section.categoryName.contains("Break", ignoreCase = true) ->
            Tuple4(BreakfastContainer, BreakfastBorder, BreakfastBadge, BreakfastText)
        section.categoryName.contains("Lunch", ignoreCase = true) ->
            Tuple4(LunchContainer, LunchBorder, LunchBadge, LunchText)
        section.categoryName.contains("Snack", ignoreCase = true) ->
            Tuple4(SnacksContainer, SnacksBorder, SnacksBadge, SnacksText)
        else ->
            Tuple4(DinnerContainer, DinnerBorder, DinnerBadge, DinnerText)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(CardWhite)
            .border(1.dp, LightBorder, RoundedCornerShape(18.dp))
            .padding(16.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(badgeBg)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = section.categoryName.uppercase(),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = badgeText
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "(${section.meals.size})",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = SubtitleMuted
                    )
                }

                Text(
                    text = "+ Add ${section.categoryName.lowercase()}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryPurple,
                    modifier = Modifier.clickable { onAddMeal() }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (section.meals.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(headerBg)
                        .border(0.5.dp, headerBorder, RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = section.emptyMessage,
                        fontSize = 13.sp,
                        color = SubtitleMuted
                    )
                }
            } else {
                section.meals.forEachIndexed { index, meal ->
                    if (index > 0) {
                        Spacer(modifier = Modifier.height(8.dp))
                        HorizontalDivider(color = LightBorder, thickness = 0.5.dp)
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val displayTitle = if (meal.statusTag.equals("Skipped", ignoreCase = true) && (meal.title.isBlank() || meal.title.equals("skipped", ignoreCase = true))) "Meal Skipped" else meal.title
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = displayTitle,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = TitleDark
                            )
                            if (!meal.subtitle.isNullOrEmpty()) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = meal.subtitle,
                                    fontSize = 12.sp,
                                    color = SubtitleMuted
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        // Status pill or Historical badge
                        if (meal.isHistorical) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(SoftPurpleBg)
                                    .border(0.5.dp, Color(0xFFDDD6FE), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "Historical Entry",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF7C3AED)
                                )
                            }
                        } else {
                            val tagBg = when (meal.statusTag) {
                                "Followed" -> Color(0xFFDCFCE7)
                                "Skipped" -> Color(0xFFFEF3C7)
                                "Replaced" -> Color(0xFFFEE2E2)
                                else -> SoftPurpleBg
                            }
                            val tagColor = when (meal.statusTag) {
                                "Followed" -> Color(0xFF16A34A)
                                "Skipped" -> Color(0xFFD97706)
                                "Replaced" -> Color(0xFFDC2626)
                                else -> PrimaryPurple
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(tagBg)
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = meal.statusTag,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = tagColor
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(4.dp))

                        IconButton(
                            onClick = { onEditMeal(meal) },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_edit),
                                contentDescription = "Edit ${meal.title}",
                                tint = PrimaryPurple,
                                modifier = Modifier.size(15.dp)
                            )
                        }

                        IconButton(
                            onClick = { onDeleteMeal(meal) },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_trash),
                                contentDescription = "Delete ${meal.title}",
                                tint = Color(0xFFDC2626),
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class Tuple4<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddMealDialog(
    initialMode: MealEntryMode,
    prefilledCategory: String,
    prefilledDate: String,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (title: String, category: String, status: String, notes: String, date: String, isHistorical: Boolean, portion: String) -> Unit
) {
    val context = LocalContext.current
    var currentMode by remember { mutableStateOf(initialMode) }
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(prefilledCategory) }
    var status by remember { mutableStateOf("Followed") }
    var portion by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var selectedDate by remember { mutableStateOf(prefilledDate) }

    val categories = listOf("Breakfast", "Lunch", "Snacks", "Dinner")
    val statuses = listOf("Followed", "Not Followed", "Skipped", "Replaced")

    // Calendar Picker for historical past dates
    val pastDatePickerDialog = remember {
        val cal = Calendar.getInstance()
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                val monthStr = String.format("%02d", month + 1)
                val dayStr = String.format("%02d", dayOfMonth)
                selectedDate = "$year-$monthStr-$dayStr"
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    val isHistoricalMode = currentMode == MealEntryMode.HISTORICAL
    val isSkippedDaily = !isHistoricalMode && status.equals("Skipped", ignoreCase = true)

    AlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        title = {
            Column {
                Text(
                    text = if (isHistoricalMode) "Manual Historical Meal Entry" else "Log Daily Meal",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = DialogLabelColor
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (isHistoricalMode)
                        "Record foods you independently remember eating on past dates. No AI recommendation or adherence tracking required."
                    else
                        "Track what you ate today and compare with nutrition guidelines.",
                    fontSize = 12.sp,
                    color = SubtitleMuted,
                    lineHeight = 16.sp
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Mode Switcher Toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(PrivacyCardBg)
                        .padding(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (!isHistoricalMode) PrimaryPurple else Color.Transparent)
                            .clickable { currentMode = MealEntryMode.DAILY }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Daily Meal",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (!isHistoricalMode) Color.White else DialogLabelColor
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isHistoricalMode) Color(0xFF7C3AED) else Color.Transparent)
                            .clickable { currentMode = MealEntryMode.HISTORICAL }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Manual Past Entry",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isHistoricalMode) Color.White else DialogLabelColor
                        )
                    }
                }

                // Date Selection Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (isHistoricalMode) "Meal Date (Past Date)" else "Logged Date",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = DialogLabelColor
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = selectedDate,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryPurple
                        )
                    }

                    OutlinedButton(
                        onClick = { pastDatePickerDialog.show() },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = SoftPurpleBg,
                            contentColor = Color(0xFF5B21B6)
                        ),
                        border = androidx.compose.foundation.BorderStroke(1.2.dp, Color(0xFFC4B5FD)),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_calendar),
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = Color(0xFF5B21B6)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Pick Date", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF5B21B6))
                        }
                    }
                }

                // Category Selector
                Text(text = "Category", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DialogLabelColor)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categories.forEach { cat ->
                        val isSelected = cat.equals(category, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (isSelected) PrimaryPurple else ChipUnselectedBg)
                                .border(
                                    1.dp,
                                    if (isSelected) PrimaryPurple else ChipUnselectedBorder,
                                    RoundedCornerShape(16.dp)
                                )
                                .clickable { category = cat }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = cat,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                color = if (isSelected) Color.White else ChipUnselectedText
                            )
                        }
                    }
                }

                // Meal Title
                Text(
                    text = if (isHistoricalMode) "Actual Food / Meal Eaten *" else if (isSkippedDaily) "Food / Meal Name (optional for skipped meal)" else "Food / Meal Name *",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = DialogLabelColor
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    textStyle = TextStyle(
                        color = FieldTextColor,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    placeholder = {
                        Text(
                            text = when {
                                isSkippedDaily -> "Meal was skipped (no food eaten)"
                                isHistoricalMode -> "e.g. Idli with Sambar, Lemon Rice, Vegetable Dosa"
                                else -> "e.g. Idli with Sambar, Dal Khichdi"
                            },
                            fontSize = 13.sp,
                            color = FieldPlaceholderColor
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = FieldTextColor,
                        unfocusedTextColor = FieldTextColor,
                        focusedContainerColor = FieldContainerColor,
                        unfocusedContainerColor = FieldContainerColor,
                        focusedBorderColor = FieldBorderFocused,
                        unfocusedBorderColor = FieldBorderUnfocused,
                        cursorColor = FieldTextColor,
                        focusedPlaceholderColor = FieldPlaceholderColor,
                        unfocusedPlaceholderColor = FieldPlaceholderColor
                    ),
                    singleLine = true
                )

                // Status Selector - ONLY in Daily Mode. Completely hidden in Historical Mode!
                if (!isHistoricalMode) {
                    Text(text = "Status", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DialogLabelColor)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        statuses.forEach { s ->
                            val isSelected = s.equals(status, ignoreCase = true)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (isSelected) PrimaryPurple else ChipUnselectedBg)
                                    .border(
                                        1.dp,
                                        if (isSelected) PrimaryPurple else ChipUnselectedBorder,
                                        RoundedCornerShape(16.dp)
                                    )
                                    .clickable { status = s }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = s,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                    color = if (isSelected) Color.White else ChipUnselectedText
                                )
                            }
                        }
                    }
                } else {
                    // Informative note for Historical mode
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFFF5EEFD))
                            .border(1.dp, Color(0xFFDDD6FE), RoundedCornerShape(10.dp))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = "Independent manual entries record your genuine memory. No AI recommendation or adherence tracking applies.",
                            fontSize = 11.sp,
                            color = Color(0xFF5B21B6),
                            lineHeight = 15.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                // Portion / Quantity
                Text(text = "Portion / Quantity (optional)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DialogLabelColor)
                OutlinedTextField(
                    value = portion,
                    onValueChange = { portion = it },
                    textStyle = TextStyle(
                        color = FieldTextColor,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    placeholder = {
                        Text(
                            text = "e.g. 2 pieces, 1 bowl, 2 chapatis",
                            fontSize = 13.sp,
                            color = FieldPlaceholderColor
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = FieldTextColor,
                        unfocusedTextColor = FieldTextColor,
                        focusedContainerColor = FieldContainerColor,
                        unfocusedContainerColor = FieldContainerColor,
                        focusedBorderColor = FieldBorderFocused,
                        unfocusedBorderColor = FieldBorderUnfocused,
                        cursorColor = FieldTextColor,
                        focusedPlaceholderColor = FieldPlaceholderColor,
                        unfocusedPlaceholderColor = FieldPlaceholderColor
                    ),
                    singleLine = true
                )

                // Notes / Preparation Details
                Text(text = "Notes / Preparation details (optional)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DialogLabelColor)
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    textStyle = TextStyle(
                        color = FieldTextColor,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    placeholder = {
                        Text(
                            text = "e.g. Homemade, eaten at home, mild spices",
                            fontSize = 13.sp,
                            color = FieldPlaceholderColor
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = FieldTextColor,
                        unfocusedTextColor = FieldTextColor,
                        focusedContainerColor = FieldContainerColor,
                        unfocusedContainerColor = FieldContainerColor,
                        focusedBorderColor = FieldBorderFocused,
                        unfocusedBorderColor = FieldBorderUnfocused,
                        cursorColor = FieldTextColor,
                        focusedPlaceholderColor = FieldPlaceholderColor,
                        unfocusedPlaceholderColor = FieldPlaceholderColor
                    ),
                    maxLines = 3
                )
            }
        },
        confirmButton = {
            val isEnabled = !isSaving && (title.isNotBlank() || isSkippedDaily)
            val activeColor = if (isHistoricalMode) Color(0xFF7C3AED) else PrimaryPurple
            Button(
                onClick = {
                    onSave(
                        title,
                        category,
                        if (isHistoricalMode) "Manual Entry" else status,
                        notes,
                        selectedDate,
                        isHistoricalMode,
                        portion
                    )
                },
                enabled = isEnabled,
                colors = ButtonDefaults.buttonColors(
                    containerColor = activeColor,
                    contentColor = Color.White,
                    disabledContainerColor = ButtonDisabledBg,
                    disabledContentColor = ButtonDisabledText
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (isSaving) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                } else {
                    Text(
                        text = if (isHistoricalMode) "Save Manual Meal Entry" else "Save Daily Meal",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isSaving
            ) {
                Text("Cancel", color = SubtitleMuted, fontWeight = FontWeight.SemiBold)
            }
        },
        shape = RoundedCornerShape(18.dp),
        containerColor = CardWhite
    )
}

@Composable
private fun PreviousMealHistorySection(
    mealHistories: List<DailyMealHistory>,
    onSelectDate: (String) -> Unit,
    onOpenHistoricalEntry: () -> Unit,
    onEditMeal: (LoggedMealItem) -> Unit,
    onDeleteMeal: (LoggedMealItem) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Previous Meal History Header Card (modeled after Cycle Tracking Previous Cycle History)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(CardWhite)
                .border(1.dp, LightBorder, RoundedCornerShape(18.dp))
                .padding(16.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Previous Meal History",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = TitleDark
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Saved daily meal records grouped by date",
                            fontSize = 12.sp,
                            color = SubtitleMuted
                        )
                    }

                    // Button to quickly log past meal
                    OutlinedButton(
                        onClick = onOpenHistoricalEntry,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = SoftPurpleBg,
                            contentColor = Color(0xFF6D28D9)
                        ),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFD8B4FE)),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Text("+ Past Meal", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                if (mealHistories.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    val totalMeals = mealHistories.sumOf { it.totalMeals }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(LunchContainer)
                                .border(0.5.dp, LunchBorder, RoundedCornerShape(12.dp))
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = "${mealHistories.size} days tracked",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = LunchText
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(SnacksContainer)
                                .border(0.5.dp, SnacksBorder, RoundedCornerShape(12.dp))
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = "$totalMeals meals total",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = PrimaryPurple
                            )
                        }
                    }
                }
            }
        }

        // 2. Individual Historical Day Cards
        if (mealHistories.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(CardWhite)
                    .border(1.dp, LightBorder, RoundedCornerShape(16.dp))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "No Previous Meal Records",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TitleDark
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Meals you save with 'Log Daily Meal' or 'Log Past Meal' will appear here grouped by day.",
                        fontSize = 12.sp,
                        color = SubtitleMuted,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        lineHeight = 17.sp
                    )
                }
            }
        } else {
            mealHistories.forEach { dayHistory ->
                HistoricalMealDayCard(
                    history = dayHistory,
                    onSelectDate = { onSelectDate(dayHistory.dateString) },
                    onEditMeal = onEditMeal,
                    onDeleteMeal = onDeleteMeal
                )
            }
        }
    }
}

@Composable
private fun HistoricalMealDayCard(
    history: DailyMealHistory,
    onSelectDate: () -> Unit,
    onEditMeal: (LoggedMealItem) -> Unit,
    onDeleteMeal: (LoggedMealItem) -> Unit
) {
    var isExpanded by remember { mutableStateOf(true) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CardWhite)
            .border(1.dp, LightBorder, RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            // Day Header Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isExpanded = !isExpanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = history.displayDate,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TitleDark
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(SnacksContainer)
                            .border(0.5.dp, SnacksBorder, RoundedCornerShape(10.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "${history.totalMeals} ${if (history.totalMeals == 1) "meal" else "meals"}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryPurple
                        )
                    }

                    if (history.hasHistoricalEntries) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(SoftPurpleBg)
                                .border(0.5.dp, Color(0xFFDDD6FE), RoundedCornerShape(10.dp))
                                .padding(horizontal = 6.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "Historical",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF7C3AED)
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "View in tracker →",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PrimaryPurple,
                        modifier = Modifier.clickable { onSelectDate() }
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        painter = painterResource(id = if (isExpanded) R.drawable.ic_keyboard_arrow_up else R.drawable.ic_keyboard_arrow_down),
                        contentDescription = if (isExpanded) "Collapse" else "Expand",
                        tint = SubtitleMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            if (isExpanded) {
                HorizontalDivider(color = LightBorder, thickness = 0.5.dp)

                // List categories: Breakfast, Lunch, Snacks, Dinner
                val categories = listOf(
                    "Breakfast" to history.breakfastMeals,
                    "Lunch" to history.lunchMeals,
                    "Snacks" to history.snacksMeals,
                    "Dinner" to history.dinnerMeals
                )

                categories.forEach { (catName, meals) ->
                    if (meals.isNotEmpty()) {
                        val catColor = when {
                            catName.contains("Break", ignoreCase = true) -> BreakfastText
                            catName.contains("Lunch", ignoreCase = true) -> LunchText
                            catName.contains("Snack", ignoreCase = true) -> SnacksText
                            else -> DinnerText
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = catName.uppercase(),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = catColor,
                                letterSpacing = 1.sp
                            )
                            meals.forEach { meal ->
                                HistoricalMealRow(
                                    meal = meal,
                                    onEditMeal = { onEditMeal(meal) },
                                    onDeleteMeal = { onDeleteMeal(meal) }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoricalMealRow(
    meal: LoggedMealItem,
    onEditMeal: () -> Unit,
    onDeleteMeal: () -> Unit
) {
    val isManual = meal.isHistorical || meal.isManualEntry || meal.statusTag.equals("Manual Entry", ignoreCase = true)
    val isSkipped = !isManual && meal.statusTag.equals("Skipped", ignoreCase = true)
    val displayTitle = if (isSkipped) "Meal Skipped" else (meal.actualFoodEaten ?: meal.title)

    val (tagText, tagBg, tagColor, tagBorder) = if (isManual) {
        Tuple4("Manual Entry", SoftPurpleBg, Color(0xFF7C3AED), Color(0xFFDDD6FE))
    } else {
        when (meal.statusTag) {
            "Followed" -> Tuple4("Followed", Color(0xFFDCFCE7), Color(0xFF15803D), Color(0xFFBBF7D0))
            "Not Followed" -> Tuple4("Not Followed", Color(0xFFFEF3C7), Color(0xFFB45309), Color(0xFFFDE68A))
            "Skipped" -> Tuple4("Skipped", Color(0xFFF1F5F9), Color(0xFF475569), Color(0xFFCBD5E1))
            "Replaced" -> Tuple4("Replaced", SoftPurpleBg, Color(0xFF7C3AED), Color(0xFFDDD6FE))
            else -> Tuple4(meal.statusTag, SoftPurpleBg, PrimaryPurple, PrivacyCardBorder)
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(ScreenBg)
            .border(0.5.dp, LightBorder, RoundedCornerShape(12.dp))
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = displayTitle,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = TitleDark
            )
            // AI Recommended food name is displayed ONLY for AI-associated records that actually had an AI recommendation!
            if (!isManual && !meal.aiRecommendedMeal.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "AI Recommended: ${meal.aiRecommendedMeal}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = PrimaryPurple
                )
            }
            if (!meal.portion.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Portion: ${meal.portion}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF5B21B6)
                )
            }
            if (!meal.subtitle.isNullOrBlank() && meal.subtitle != "Recommended: ${meal.aiRecommendedMeal}") {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = meal.subtitle,
                    fontSize = 11.sp,
                    color = SubtitleMuted
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(tagBg)
                .border(0.5.dp, tagBorder, RoundedCornerShape(6.dp))
                .padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
            Text(
                text = tagText,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = tagColor
            )
        }

        Spacer(modifier = Modifier.width(6.dp))

        IconButton(
            onClick = onEditMeal,
            modifier = Modifier.size(28.dp)
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_edit),
                contentDescription = "Edit ${meal.title}",
                tint = PrimaryPurple,
                modifier = Modifier.size(15.dp)
            )
        }

        IconButton(
            onClick = onDeleteMeal,
            modifier = Modifier.size(28.dp)
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_trash),
                contentDescription = "Delete ${meal.title}",
                tint = Color(0xFFDC2626),
                modifier = Modifier.size(15.dp)
            )
        }
    }
}

private data class Tuple3<A, B, C>(val a: A, val b: B, val c: C)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EditMealDialog(
    meal: LoggedMealItem,
    onDismiss: () -> Unit,
    onUpdate: (mealId: Int, title: String, category: String, status: String, notes: String, date: String, isHistorical: Boolean, portion: String) -> Unit
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf(meal.title) }
    var category by remember { mutableStateOf(meal.category) }
    var status by remember { mutableStateOf(meal.statusTag) }
    var portion by remember { mutableStateOf(meal.portion ?: "") }
    var notes by remember { mutableStateOf(meal.subtitle ?: "") }
    var date by remember { mutableStateOf(meal.date) }
    val isManual = meal.isHistorical || meal.isManualEntry || meal.statusTag.equals("Manual Entry", ignoreCase = true)
    val isSkippedDaily = !isManual && status.equals("Skipped", ignoreCase = true)

    val categories = listOf("Breakfast", "Lunch", "Snacks", "Dinner")
    val statuses = listOf("Followed", "Not Followed", "Skipped", "Replaced")

    // Calendar Picker for date editing
    val editDatePickerDialog = remember {
        val cal = Calendar.getInstance()
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                val monthStr = String.format("%02d", month + 1)
                val dayStr = String.format("%02d", dayOfMonth)
                date = "$year-$monthStr-$dayStr"
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(
                    text = if (isManual) "Edit Manual Historical Entry" else "Edit Meal Log",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TitleDark
                )
                if (isManual) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Update your independently recorded past meal. No AI recommendations or adherence tracking apply.",
                        fontSize = 11.sp,
                        color = Color(0xFF7C3AED),
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Category Selector
                Text(text = "Category", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DialogLabelColor)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categories.forEach { cat ->
                        val isSelected = cat.equals(category, ignoreCase = true)
                        val chipActiveColor = if (isManual) Color(0xFF7C3AED) else PrimaryPurple
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (isSelected) chipActiveColor else ChipUnselectedBg)
                                .border(
                                    1.dp,
                                    if (isSelected) chipActiveColor else ChipUnselectedBorder,
                                    RoundedCornerShape(16.dp)
                                )
                                .clickable { category = cat }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = cat,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                color = if (isSelected) Color.White else ChipUnselectedText
                            )
                        }
                    }
                }

                // Meal Title
                Text(
                    text = if (isManual) "Actual Food / Meal Eaten *" else if (isSkippedDaily) "Food / Meal Name (optional for skipped meal)" else "Food / Meal Name *",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = DialogLabelColor
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    textStyle = TextStyle(
                        color = FieldTextColor,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    placeholder = {
                        Text(
                            text = when {
                                isSkippedDaily -> "Meal was skipped (no food eaten)"
                                isManual -> "e.g. Idli with Sambar, Lemon Rice, Vegetable Dosa"
                                else -> "e.g. Idli with Sambar"
                            },
                            fontSize = 13.sp,
                            color = FieldPlaceholderColor
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = FieldTextColor,
                        unfocusedTextColor = FieldTextColor,
                        focusedContainerColor = FieldContainerColor,
                        unfocusedContainerColor = FieldContainerColor,
                        focusedBorderColor = FieldBorderFocused,
                        unfocusedBorderColor = FieldBorderUnfocused,
                        cursorColor = FieldTextColor,
                        focusedPlaceholderColor = FieldPlaceholderColor,
                        unfocusedPlaceholderColor = FieldPlaceholderColor
                    ),
                    singleLine = true
                )

                // Date
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = "Logged Date", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DialogLabelColor)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(text = date, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PrimaryPurple)
                    }

                    OutlinedButton(
                        onClick = { editDatePickerDialog.show() },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = SoftPurpleBg,
                            contentColor = Color(0xFF5B21B6)
                        ),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFC4B5FD)),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Text("Change Date", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // Status Selector - ONLY in Daily Mode. Completely hidden in Historical Mode!
                if (!isManual) {
                    Text(text = "Status", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DialogLabelColor)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        statuses.forEach { s ->
                            val isSelected = s.equals(status, ignoreCase = true)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (isSelected) PrimaryPurple else ChipUnselectedBg)
                                    .border(
                                        1.dp,
                                        if (isSelected) PrimaryPurple else ChipUnselectedBorder,
                                        RoundedCornerShape(16.dp)
                                    )
                                    .clickable { status = s }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = s,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                    color = if (isSelected) Color.White else ChipUnselectedText
                                )
                            }
                        }
                    }
                }

                // Portion / Quantity
                Text(text = "Portion / Quantity (optional)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DialogLabelColor)
                OutlinedTextField(
                    value = portion,
                    onValueChange = { portion = it },
                    textStyle = TextStyle(
                        color = FieldTextColor,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    placeholder = {
                        Text(
                            text = "e.g. 2 pieces, 1 bowl, 2 chapatis",
                            fontSize = 13.sp,
                            color = FieldPlaceholderColor
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = FieldTextColor,
                        unfocusedTextColor = FieldTextColor,
                        focusedContainerColor = FieldContainerColor,
                        unfocusedContainerColor = FieldContainerColor,
                        focusedBorderColor = FieldBorderFocused,
                        unfocusedBorderColor = FieldBorderUnfocused,
                        cursorColor = FieldTextColor,
                        focusedPlaceholderColor = FieldPlaceholderColor,
                        unfocusedPlaceholderColor = FieldPlaceholderColor
                    ),
                    singleLine = true
                )

                // Notes
                Text(text = "Notes / Preparation details (optional)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DialogLabelColor)
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    textStyle = TextStyle(
                        color = FieldTextColor,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    placeholder = {
                        Text(
                            text = "e.g. Homemade, eaten at home, mild spices",
                            fontSize = 13.sp,
                            color = FieldPlaceholderColor
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = FieldTextColor,
                        unfocusedTextColor = FieldTextColor,
                        focusedContainerColor = FieldContainerColor,
                        unfocusedContainerColor = FieldContainerColor,
                        focusedBorderColor = FieldBorderFocused,
                        unfocusedBorderColor = FieldBorderUnfocused,
                        cursorColor = FieldTextColor,
                        focusedPlaceholderColor = FieldPlaceholderColor,
                        unfocusedPlaceholderColor = FieldPlaceholderColor
                    ),
                    maxLines = 3
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onUpdate(
                        meal.id,
                        title,
                        category,
                        if (isManual) "Manual Entry" else status,
                        notes,
                        date,
                        isManual,
                        portion
                    )
                },
                enabled = title.isNotBlank() || isSkippedDaily,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isManual) Color(0xFF7C3AED) else PrimaryPurple,
                    contentColor = Color.White,
                    disabledContainerColor = ButtonDisabledBg,
                    disabledContentColor = ButtonDisabledText
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Update Meal", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = SubtitleMuted, fontWeight = FontWeight.SemiBold)
            }
        },
        shape = RoundedCornerShape(18.dp),
        containerColor = CardWhite
    )
}
