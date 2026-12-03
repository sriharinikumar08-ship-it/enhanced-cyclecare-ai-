package com.simats.enhancedcyclecareai.ui.screens.nutrition

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simats.enhancedcyclecareai.R
import com.simats.enhancedcyclecareai.domain.nutrition.PcosDayPlan
import com.simats.enhancedcyclecareai.domain.nutrition.PcosEducationCard
import com.simats.enhancedcyclecareai.domain.nutrition.PcosMealRecipe
import com.simats.enhancedcyclecareai.ui.components.RealisticMediaImage
import com.simats.enhancedcyclecareai.ui.theme.AppThemeState
import com.simats.enhancedcyclecareai.ui.theme.CardSurface
import com.simats.enhancedcyclecareai.ui.theme.FieldBorder
import com.simats.enhancedcyclecareai.ui.theme.PrimaryPurple
import com.simats.enhancedcyclecareai.ui.theme.PrivacyCardBorder
import com.simats.enhancedcyclecareai.ui.theme.SoftGreenBg
import com.simats.enhancedcyclecareai.ui.theme.SoftPurpleBg
import com.simats.enhancedcyclecareai.ui.theme.SubtitleMuted
import com.simats.enhancedcyclecareai.ui.theme.TitleDark
import com.simats.enhancedcyclecareai.ui.theme.WarmNoticeBg
import com.simats.enhancedcyclecareai.ui.theme.WarmNoticeBorder
import com.simats.enhancedcyclecareai.ui.theme.WarmNoticeText

private val CardWhite: Color get() = CardSurface
private val LightBorder: Color get() = FieldBorder
private val PurpleSoftBg: Color get() = SoftPurpleBg
private val PurpleSoftBorder: Color get() = PrivacyCardBorder

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PcosNutritionHubContent(
    uiState: PersonalizedNutritionUiState,
    onLanguageSelected: (String) -> Unit,
    onSectionSelected: (String) -> Unit,
    onDaySelected: (Int) -> Unit,
    onMealTypeFilterSelected: (String) -> Unit,
    onViewRecipe: (String) -> Unit,
    onLogMeal: (PcosMealRecipe, Int) -> Unit,
    onGetSlotAlternatives: (String, String) -> List<PcosMealRecipe>,
    onApplySlotReplacement: (Int, String, PcosMealRecipe) -> Unit,
    onOpenFullReplaceScreen: (String, String, Int) -> Unit,
    onOpenMealLog: () -> Unit
) {
    val lang = uiState.selectedLanguage
    val isTa = lang == "ta"

    var replaceDialogContext by remember { mutableStateOf<Triple<Int, String, PcosMealRecipe>?>(null) }

    // 1. Clean Top Summary Card: Language Switcher + Dietary Note + Quick Meal Log Link
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CardWhite)
            .border(1.dp, PurpleSoftBorder, RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(PurpleSoftBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_leaf),
                            contentDescription = null,
                            tint = PrimaryPurple,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (isTa) "தினசரி PCOS உணவு" else "Daily PCOS Meals",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TitleDark
                        )
                        if (uiState.dietaryComplianceSummary.isNotBlank()) {
                            Text(
                                text = uiState.dietaryComplianceSummary,
                                fontSize = 11.sp,
                                color = SubtitleMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // English / தமிழ் / Both Switcher
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(PurpleSoftBg)
                        .border(1.dp, PurpleSoftBorder, RoundedCornerShape(20.dp))
                        .padding(3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf("both" to "EN+தமிழ்", "en" to "EN", "ta" to "தமிழ்").forEach { (code, label) ->
                        val active = lang == code
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (active) PrimaryPurple else Color.Transparent)
                                .clickable { onLanguageSelected(code) }
                                .padding(horizontal = 8.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = label,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (active) Color.White else PrimaryPurple
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Quick link to Meal History
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(PurpleSoftBg)
                    .clickable { onOpenMealLog() }
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_calendar),
                        contentDescription = null,
                        tint = PrimaryPurple,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isTa) {
                            "உணவுப் பதிவு & வரலாறு (${uiState.todayLoggedCount} இன்று)"
                        } else {
                            "Meal History & Daily Log (${uiState.todayLoggedCount} today)"
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TitleDark
                    )
                }
                Text(
                    text = if (isTa) "திறக்க →" else "Open →",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryPurple
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(14.dp))

    // 2. Section Tabs: Today's Plan | 7-Day Planner | Meal Types | Education
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        val sections = listOf(
            "TODAY" to if (isTa) "இன்றைய உணவு" else "Today's Plan",
            "WEEKLY" to if (isTa) "7-நாள் திட்டம்" else "7-Day Planner",
            "CATEGORIES" to if (isTa) "உணவு வகைகள்" else "By Meal Type",
            "EDUCATION" to if (isTa) "ஊட்டச்சத்து கல்வி" else "Education"
        )
        sections.forEach { (key, label) ->
            val isSelected = uiState.selectedPcosSection == key
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(if (isSelected) PrimaryPurple else CardWhite)
                    .border(1.dp, if (isSelected) PrimaryPurple else LightBorder, RoundedCornerShape(20.dp))
                    .clickable { onSectionSelected(key) }
                    .padding(horizontal = 14.dp, vertical = 9.dp)
            ) {
                Text(
                    text = label,
                    fontSize = 12.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSelected) Color.White else TitleDark
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(16.dp))

    // 3. Active Section Body
    when (uiState.selectedPcosSection) {
        "TODAY" -> {
            val todayPlan = uiState.weeklyPlan.firstOrNull { it.dayNumber == uiState.selectedDayNumber }
                ?: uiState.weeklyPlan.firstOrNull()
            if (todayPlan != null) {
                DayHeaderBanner(dayPlan = todayPlan, isTa = isTa, showSwitchHint = true, onOpenWeekly = { onSectionSelected("WEEKLY") })
                Spacer(modifier = Modifier.height(12.dp))
                DayMealsColumn(
                    dayPlan = todayPlan,
                    lang = lang,
                    onViewRecipe = onViewRecipe,
                    onLogMeal = { recipe -> onLogMeal(recipe, todayPlan.dayNumber) },
                    onReplaceClick = { category, recipe ->
                        replaceDialogContext = Triple(todayPlan.dayNumber, category, recipe)
                    }
                )
            }
        }

        "WEEKLY" -> {
            // Interactive Day 1..7 Selector
            Text(
                text = if (isTa) "நாளைத் தேர்ந்தெடுக்கவும் (நாள் 1 – நாள் 7)" else "Select Day (Day 1 – Day 7)",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = TitleDark
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                uiState.weeklyPlan.forEach { day ->
                    val active = day.dayNumber == uiState.selectedDayNumber
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (active) PrimaryPurple else CardWhite)
                            .border(1.dp, if (active) PrimaryPurple else LightBorder, RoundedCornerShape(14.dp))
                            .clickable { onDaySelected(day.dayNumber) }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (isTa) day.dayLabelTa else day.dayLabelEn,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (active) Color.White else TitleDark
                        )
                        Text(
                            text = if (isTa) "4 உணவு" else "4 meals",
                            fontSize = 10.sp,
                            color = if (active) Color.White.copy(alpha = 0.85f) else SubtitleMuted
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            val activePlan = uiState.weeklyPlan.firstOrNull { it.dayNumber == uiState.selectedDayNumber }
                ?: uiState.weeklyPlan.firstOrNull()
            if (activePlan != null) {
                DayHeaderBanner(dayPlan = activePlan, isTa = isTa, showSwitchHint = false, onOpenWeekly = {})
                Spacer(modifier = Modifier.height(12.dp))
                DayMealsColumn(
                    dayPlan = activePlan,
                    lang = lang,
                    onViewRecipe = onViewRecipe,
                    onLogMeal = { recipe -> onLogMeal(recipe, activePlan.dayNumber) },
                    onReplaceClick = { category, recipe ->
                        replaceDialogContext = Triple(activePlan.dayNumber, category, recipe)
                    }
                )
            }
        }

        "CATEGORIES" -> {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                val cats = listOf(
                    "ALL" to if (isTa) "அனைத்தும்" else "All Meals",
                    "BREAKFAST" to if (isTa) "காலை உணவு" else "Breakfast",
                    "LUNCH" to if (isTa) "மதிய உணவு" else "Lunch",
                    "SNACK" to if (isTa) "மாலை சிற்றுண்டி" else "Evening Snacks",
                    "DINNER" to if (isTa) "இரவு உணவு" else "Dinner"
                )
                cats.forEach { (key, label) ->
                    val selected = uiState.selectedMealTypeFilter == key
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (selected) PrimaryPurple else CardWhite)
                            .border(1.dp, if (selected) PrimaryPurple else LightBorder, RoundedCornerShape(16.dp))
                            .clickable { onMealTypeFilterSelected(key) }
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = label,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (selected) Color.White else TitleDark
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            uiState.categoryMeals.forEach { recipe ->
                PcosMealCard(
                    recipe = recipe,
                    lang = lang,
                    onViewRecipe = { onViewRecipe(recipe.titleEn) },
                    onReplaceClick = {
                        replaceDialogContext = Triple(uiState.selectedDayNumber, recipe.category, recipe)
                    },
                    onLogClick = { onLogMeal(recipe, uiState.selectedDayNumber) }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }

        "EDUCATION" -> {
            Text(
                text = if (isTa) "PCOS ஊட்டச்சத்து வழிகாட்டி" else "PCOS Supportive Nutrition Basics",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TitleDark
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (isTa) {
                    "அன்றாட சமச்சீர் உணவுப் பழக்கங்களைப் புரிந்துகொள்ள எளிய குறிப்புகள்."
                } else {
                    "Clear, practical food guidance built around steady meals, fiber, protein, and hydration."
                },
                fontSize = 12.sp,
                color = SubtitleMuted,
                lineHeight = 17.sp
            )
            Spacer(modifier = Modifier.height(12.dp))

            uiState.educationCards.forEach { card ->
                PcosEducationExpandableCard(card = card, isTa = isTa)
                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }

    Spacer(modifier = Modifier.height(14.dp))

    // Concise safety note
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(WarmNoticeBg)
            .border(1.dp, WarmNoticeBorder, RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Text(
            text = if (isTa) {
                "பாதுகாப்புக் குறிப்பு: உணவுப் பரிந்துரைகள் ஆரோக்கியத்திற்கு உதவ மட்டுமே; மருத்துவ சிகிச்சைக்கு மாற்று அல்ல. ஒவ்வாமை பொருட்களைச் சரிபார்க்கவும்."
            } else {
                "Wellness Note: Meal plans support energy and blood-sugar steadiness, not medical treatment. Always check personal food allergies."
            },
            fontSize = 11.sp,
            color = WarmNoticeText,
            lineHeight = 16.sp
        )
    }

    // Quick Per-Slot Replace Meal Dialog (only modifies selected Day + Slot!)
    if (replaceDialogContext != null) {
        val (dayNum, cat, currentRecipe) = replaceDialogContext!!
        val alternatives = remember(dayNum, cat, currentRecipe.mealKey) {
            onGetSlotAlternatives(cat, currentRecipe.titleEn)
        }
        AlertDialog(
            onDismissRequest = { replaceDialogContext = null },
            containerColor = CardWhite,
            shape = RoundedCornerShape(20.dp),
            title = {
                Column {
                    Text(
                        text = if (isTa) "உணவை மாற்றவும் (${categoryLabelTa(cat)} · நாள் $dayNum)" else "Replace ${categoryLabelEn(cat)} · Day $dayNum",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TitleDark
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isTa) {
                            "இந்த ஒரு நேர உணவு மட்டுமே மாற்றப்படும்; பழைய உணவுப் பதிவுகள் பாதுகாப்பாக இருக்கும்."
                        } else {
                            "Only this Day $dayNum ${categoryLabelEn(cat)} slot changes. Other meals and past meal history stay untouched."
                        },
                        fontSize = 12.sp,
                        color = SubtitleMuted,
                        lineHeight = 16.sp
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (alternatives.isEmpty()) {
                        Text(
                            text = if (isTa) "தற்போதைய உணவு முறைக்கு வேறு மாற்று இல்லை." else "No other alternatives match your current allergy filters.",
                            fontSize = 13.sp,
                            color = SubtitleMuted
                        )
                    } else {
                        alternatives.take(4).forEach { alt ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(PurpleSoftBg)
                                    .border(1.dp, PurpleSoftBorder, RoundedCornerShape(12.dp))
                                    .clickable {
                                        onApplySlotReplacement(dayNum, cat, alt)
                                        replaceDialogContext = null
                                    }
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RealisticMediaImage(
                                    photoRes = alt.resolvedPhotoRes(),
                                    contentDescription = alt.displayTitle(lang),
                                    cornerRadius = 10.dp,
                                    modifier = Modifier.size(52.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = alt.displayTitle(lang),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TitleDark
                                    )
                                    Text(
                                        text = "${alt.calories} kcal · ${alt.proteinGrams}g protein · ${alt.prepTimeMinutes}m",
                                        fontSize = 11.sp,
                                        color = PrimaryPurple
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        replaceDialogContext = null
                        onOpenFullReplaceScreen(cat, currentRecipe.titleEn, dayNum)
                    }
                ) {
                    Text(
                        text = if (isTa) "மேலும் பார்க்க" else "See All Swaps",
                        color = PrimaryPurple,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { replaceDialogContext = null }) {
                    Text(if (isTa) "மூடு" else "Cancel", color = SubtitleMuted)
                }
            }
        )
    }
}

@Composable
private fun DayHeaderBanner(
    dayPlan: PcosDayPlan,
    isTa: Boolean,
    showSwitchHint: Boolean,
    onOpenWeekly: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(CardWhite)
            .border(1.dp, LightBorder, RoundedCornerShape(14.dp))
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (isTa) "${dayPlan.dayLabelTa} · ${dayPlan.themeTa}" else "${dayPlan.dayLabelEn} · ${dayPlan.themeEn}",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = TitleDark
            )
            Text(
                text = if (isTa) "காலை · மதியம் · மாலை · இரவு" else "Breakfast · Lunch · Evening Snack · Dinner",
                fontSize = 11.sp,
                color = SubtitleMuted
            )
        }
        if (showSwitchHint) {
            Text(
                text = if (isTa) "7 நாட்களும் பார்க்க →" else "7-Day View →",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryPurple,
                modifier = Modifier.clickable { onOpenWeekly() }
            )
        }
    }
}

@Composable
private fun DayMealsColumn(
    dayPlan: PcosDayPlan,
    lang: String,
    onViewRecipe: (String) -> Unit,
    onLogMeal: (PcosMealRecipe) -> Unit,
    onReplaceClick: (String, PcosMealRecipe) -> Unit
) {
    val slots = listOf(
        "BREAKFAST" to dayPlan.breakfast,
        "LUNCH" to dayPlan.lunch,
        "SNACK" to dayPlan.snack,
        "DINNER" to dayPlan.dinner
    )
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        slots.forEach { (slotCat, recipe) ->
            PcosMealCard(
                recipe = recipe,
                lang = lang,
                onViewRecipe = { onViewRecipe(recipe.titleEn) },
                onReplaceClick = { onReplaceClick(slotCat, recipe) },
                onLogClick = { onLogMeal(recipe) }
            )
        }
    }
}

@Composable
private fun PcosMealCard(
    recipe: PcosMealRecipe,
    lang: String,
    onViewRecipe: () -> Unit,
    onReplaceClick: () -> Unit,
    onLogClick: () -> Unit
) {
    val isTa = lang == "ta"
    val isDark = AppThemeState.isDarkMode
    val slotColors = when (recipe.category) {
        "BREAKFAST" -> if (isDark) {
            Triple(Color(0xFF332016), Color(0xFF6B3E26), Color(0xFFFDBA74))
        } else {
            Triple(Color(0xFFFFF7F2), Color(0xFFFED7AA), Color(0xFFEA580C))
        }
        "LUNCH" -> if (isDark) {
            Triple(Color(0xFF192C21), Color(0xFF2D5E41), Color(0xFF86EFAC))
        } else {
            Triple(Color(0xFFF0FDF4), Color(0xFFBBF7D0), Color(0xFF16A34A))
        }
        "SNACK" -> Triple(SoftPurpleBg, PrivacyCardBorder, PrimaryPurple)
        else -> if (isDark) {
            Triple(Color(0xFF1A2840), Color(0xFF2F4B7A), Color(0xFF93C5FD))
        } else {
            Triple(Color(0xFFEFF6FF), Color(0xFFBFDBFE), Color(0xFF2563EB))
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(CardWhite)
            .border(1.dp, LightBorder, RoundedCornerShape(18.dp))
            .padding(14.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(slotColors.first)
                        .border(1.dp, slotColors.second, RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = if (isTa) categoryLabelTa(recipe.category) else categoryLabelEn(recipe.category),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = slotColors.third
                    )
                }

                Text(
                    text = "${recipe.prepTimeMinutes} min · ${recipe.calories} kcal · ${recipe.proteinGrams}g protein",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = PrimaryPurple
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                RealisticMediaImage(
                    photoRes = recipe.resolvedPhotoRes(),
                    contentDescription = recipe.displayTitle(lang),
                    cornerRadius = 14.dp,
                    modifier = Modifier.size(80.dp)
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = recipe.displayTitle(lang),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TitleDark,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (lang == "both") {
                        Text(
                            text = recipe.secondaryTitle(lang),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = PrimaryPurple,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = recipe.displaySummary(lang),
                        fontSize = 12.sp,
                        color = SubtitleMuted,
                        lineHeight = 16.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = LightBorder, thickness = 0.6.dp)
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onViewRecipe,
                    modifier = Modifier
                        .weight(1.1f)
                        .height(38.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple, contentColor = Color.White),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp)
                ) {
                    Text(
                        text = if (isTa) "செய்முறை" else "Recipe",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                OutlinedButton(
                    onClick = onReplaceClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, PurpleSoftBorder),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp)
                ) {
                    Text(
                        text = if (isTa) "மாற்று" else "Replace",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PrimaryPurple
                    )
                }

                OutlinedButton(
                    onClick = onLogClick,
                    modifier = Modifier
                        .weight(0.9f)
                        .height(38.dp),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, Color(0xFF81C784).copy(alpha = 0.55f)),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = SoftGreenBg),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp)
                ) {
                    Text(
                        text = if (isTa) "பதிவு" else "Log",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) Color(0xFF86EFAC) else Color(0xFF2E7D32)
                    )
                }
            }
        }
    }
}

@Composable
private fun PcosEducationExpandableCard(
    card: PcosEducationCard,
    isTa: Boolean
) {
    var expanded by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CardWhite)
            .border(1.dp, LightBorder, RoundedCornerShape(16.dp))
            .clickable { expanded = !expanded }
            .padding(14.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(PurpleSoftBg)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = if (isTa) card.badgeTa else card.badgeEn,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryPurple
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (isTa) card.titleTa else card.titleEn,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TitleDark
                    )
                }
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(PurpleSoftBg),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (expanded) "−" else "+",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryPurple
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = if (isTa) card.summaryTa else card.summaryEn,
                fontSize = 12.sp,
                color = SubtitleMuted,
                lineHeight = 18.sp
            )

            AnimatedVisibility(visible = expanded) {
                Column {
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(SoftGreenBg)
                            .border(1.dp, Color(0xFF81C784).copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = if (isTa) "செயல் குறிப்பு: ${card.actionTipTa}" else "Practical Tip: ${card.actionTipEn}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = TitleDark,
                            lineHeight = 17.sp
                        )
                    }
                }
            }
        }
    }
}

private fun safeFoodDrawable(resId: Int): Int = if (resId != 0) resId else R.drawable.ic_food_generic_meal

private fun categoryLabelEn(category: String): String = when (category.uppercase()) {
    "BREAKFAST" -> "Breakfast"
    "LUNCH" -> "Lunch"
    "SNACK" -> "Evening Snack"
    else -> "Dinner"
}

private fun categoryLabelTa(category: String): String = when (category.uppercase()) {
    "BREAKFAST" -> "காலை உணவு"
    "LUNCH" -> "மதிய உணவு"
    "SNACK" -> "மாலை சிற்றுண்டி"
    else -> "இரவு உணவு"
}
