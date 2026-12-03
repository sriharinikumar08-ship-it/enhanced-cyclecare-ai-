package com.simats.enhancedcyclecareai.ui.screens.nutrition

import android.widget.Toast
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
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
import com.simats.enhancedcyclecareai.ui.components.AppBottomNavigationBar
import com.simats.enhancedcyclecareai.ui.components.TopBarOverflowMenu
import com.simats.enhancedcyclecareai.ui.theme.BadgeBackground
import com.simats.enhancedcyclecareai.ui.theme.CardSurface
import com.simats.enhancedcyclecareai.ui.theme.FieldBorder
import com.simats.enhancedcyclecareai.ui.theme.PrimaryPurple
import com.simats.enhancedcyclecareai.ui.theme.PrivacyCardBorder
import com.simats.enhancedcyclecareai.ui.theme.SoftGreenBg
import com.simats.enhancedcyclecareai.ui.theme.SoftPurpleBg
import com.simats.enhancedcyclecareai.ui.theme.SplashBackground
import com.simats.enhancedcyclecareai.ui.theme.SubtitleMuted
import com.simats.enhancedcyclecareai.ui.theme.TitleDark
import com.simats.enhancedcyclecareai.ui.theme.WarmNoticeBg
import com.simats.enhancedcyclecareai.ui.theme.WarmNoticeBorder
import com.simats.enhancedcyclecareai.ui.theme.WarmNoticeText

// Theme-adaptive palette aliases
private val ScreenBg: Color get() = SplashBackground
private val CardWhite: Color get() = CardSurface
private val LightBorder: Color get() = FieldBorder
private val PurpleSoftBg: Color get() = SoftPurpleBg
private val PurpleSoftBorder: Color get() = PrivacyCardBorder

// Category pastel container colors
private val BreakfastContainer = Color(0xFFFFF7F2)
private val BreakfastBorder = Color(0xFFFED7AA)
private val BreakfastText = Color(0xFFEA580C)

private val LunchContainer = Color(0xFFF0FDF4)
private val LunchBorder = Color(0xFFBBF7D0)
private val LunchText = Color(0xFF16A34A)

private val SnacksContainer: Color get() = SoftPurpleBg
private val SnacksBorder: Color get() = PrivacyCardBorder
private val SnacksText: Color get() = PrimaryPurple

private val DinnerContainer = Color(0xFFEFF6FF)
private val DinnerBorder = Color(0xFFBFDBFE)
private val DinnerText = Color(0xFF2563EB)

@Composable
fun PersonalizedNutritionScreen(
    modifier: Modifier = Modifier,
    viewModel: PersonalizedNutritionViewModel = viewModel(),
    onNavigateBack: () -> Unit = {},
    onNavigateTab: (String) -> Unit = {},
    onNavigateToMeals: () -> Unit = {},
    onNavigateToMealDetails: () -> Unit = {},
    onNavigateToAlternatives: () -> Unit = {},
    onNavigateToMealLog: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.loadPreferences(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(Unit) {
        viewModel.loadPreferences(context)
        viewModel.uiEvent.collect { event ->
            when (event) {
                is PersonalizedNutritionUiEvent.NavigateBack -> onNavigateBack()
                is PersonalizedNutritionUiEvent.ShowToast -> Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                is PersonalizedNutritionUiEvent.SeeRecommendedMeals -> onNavigateToMeals()
                is PersonalizedNutritionUiEvent.ViewRecipe -> onNavigateToMealDetails()
                is PersonalizedNutritionUiEvent.ReplaceMeal -> onNavigateToAlternatives()
                is PersonalizedNutritionUiEvent.OpenMealLog -> onNavigateToMealLog()
            }
        }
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

                // Header Bar
                NutritionHeader(
                    subtitle = uiState.subtitle,
                    title = uiState.title,
                    onBackClick = {
                        viewModel.onBackClicked()
                    },
                    onNavigateHome = {
                        onNavigateTab("Home")
                    }
                )

                Spacer(modifier = Modifier.height(6.dp))

                if (uiState.isPcosExperience) {
                    if (uiState.scenarioBadge.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(PurpleSoftBg)
                                .border(1.dp, PurpleSoftBorder, RoundedCornerShape(16.dp))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(PrimaryPurple)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = uiState.scenarioBadge,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = PrimaryPurple
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                    PcosNutritionHubContent(
                        uiState = uiState,
                        onLanguageSelected = { lang -> viewModel.setLanguage(context, lang) },
                        onSectionSelected = { sec -> viewModel.selectPcosSection(sec) },
                        onDaySelected = { day -> viewModel.selectPcosDay(day) },
                        onMealTypeFilterSelected = { filter -> viewModel.selectMealTypeFilter(filter) },
                        onViewRecipe = { title -> viewModel.onViewRecipeClicked(title) },
                        onLogMeal = { recipe, dayNum -> viewModel.quickLogPcosMeal(context, recipe, dayNum) },
                        onGetSlotAlternatives = { cat, title -> viewModel.getAlternativesForPcosSlot(cat, title) },
                        onApplySlotReplacement = { day, cat, alt -> viewModel.applyInPlaceSlotReplacement(context, day, cat, alt) },
                        onOpenFullReplaceScreen = { cat, title, dayNum -> viewModel.onReplaceMealClicked(cat, title, dayNum) },
                        onOpenMealLog = { viewModel.onOpenMealLogClicked() }
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                } else {
                    Text(
                        text = uiState.introText,
                        fontSize = 13.sp,
                        color = SubtitleMuted,
                        lineHeight = 19.sp
                    )

                    if (uiState.scenarioBadge.isNotBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(PurpleSoftBg)
                                .border(1.dp, PurpleSoftBorder, RoundedCornerShape(12.dp))
                                .padding(14.dp)
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(PrimaryPurple)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = uiState.scenarioBadge,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = PrimaryPurple
                                    )
                                }
                                if (uiState.scenarioRationale.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = uiState.scenarioRationale,
                                        fontSize = 12.sp,
                                        color = TitleDark,
                                        lineHeight = 17.sp
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))
                    // ==========================================
                    // SECTION A: DAILY NUTRITION TIP
                    // ==========================================
                    DailyNutritionTipSection(
                        uiState = uiState,
                        onSeeExampleMeal = { viewModel.onSeeExampleMealClicked() }
                    )

                    Spacer(modifier = Modifier.height(22.dp))

                    // ==========================================
                    // SECTION B: YOUR MEAL PLAN
                    // ==========================================
                    YourMealPlanSection(
                        mealItems = uiState.mealPlanItems,
                        onViewRecommendedMeals = { viewModel.onSeeRecommendedMealsClicked() },
                        onViewRecipe = { viewModel.onViewRecipeClicked(it) },
                        onReplaceMeal = { cat, title -> viewModel.onReplaceMealClicked(cat, title) }
                    )

                    Spacer(modifier = Modifier.height(22.dp))

                    // ==========================================
                    // SECTION C: WHY THESE MEALS?
                    // ==========================================
                    WhyTheseMealsSection(
                        whyItems = uiState.whyItems
                    )

                    Spacer(modifier = Modifier.height(22.dp))

                    // ==========================================
                    // SECTION D: MEAL JOURNAL
                    // ==========================================
                    MealJournalSection(
                        uiState = uiState,
                        onOpenMealLog = { viewModel.onOpenMealLogClicked() }
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                }

                // Single clean Warning / Educational Disclaimer Banner (skip duplicate when PCOS hub already renders it)
                if (!uiState.isPcosExperience) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(WarmNoticeBg)
                            .border(1.dp, WarmNoticeBorder, RoundedCornerShape(14.dp))
                            .padding(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_warning),
                                contentDescription = null,
                                tint = WarmNoticeText,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = uiState.warningText,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = WarmNoticeText,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }

        // Bottom Navigation Bar
        AppBottomNavigationBar(
            selectedTab = "Nutrition",
            onTabSelected = onNavigateTab,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

// =========================================================================
// HEADER
// =========================================================================
@Composable
private fun NutritionHeader(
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
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = TitleDark
            )
        }

        TopBarOverflowMenu(
            screenName = "Nutrition Care",
            onNavigateHome = onNavigateHome
        )
    }
}

// =========================================================================
// SECTION A: DAILY NUTRITION TIP
// =========================================================================
@Composable
private fun DailyNutritionTipSection(
    uiState: PersonalizedNutritionUiState,
    onSeeExampleMeal: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(PurpleSoftBg)
            .border(1.2.dp, PurpleSoftBorder, RoundedCornerShape(20.dp))
            .padding(18.dp)
    ) {
        Column {
            // Header badge row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(SoftPurpleBg)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_sparkles),
                            contentDescription = null,
                            tint = PrimaryPurple,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = uiState.dailyTipBadge,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryPurple,
                            letterSpacing = 0.5.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Visual food picture + Tip title & body
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                // Food Image Thumbnail
                com.simats.enhancedcyclecareai.ui.components.RealisticMediaImage(
                    photoRes = uiState.dailyTipFoodImageRes,
                    contentDescription = uiState.dailyTipTitle,
                    cornerRadius = 14.dp,
                    modifier = Modifier.size(66.dp)
                )

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = uiState.dailyTipTitle,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TitleDark
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = uiState.dailyTipBody,
                        fontSize = 13.sp,
                        color = TitleDark,
                        lineHeight = 18.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Short explanation
            Text(
                text = uiState.dailyTipExplanation,
                fontSize = 12.sp,
                color = SubtitleMuted,
                lineHeight = 17.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Action button: See an example meal
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(CardWhite)
                    .border(1.dp, LightBorder, RoundedCornerShape(10.dp))
                    .clickable { onSeeExampleMeal() }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_bowl),
                    contentDescription = null,
                    tint = PrimaryPurple,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "See an example meal: ${uiState.dailyTipExampleMeal} →",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryPurple
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = uiState.dailyTipDisclaimer,
                fontSize = 10.sp,
                color = SubtitleMuted
            )
        }
    }
}

// =========================================================================
// SECTION B: YOUR MEAL PLAN
// =========================================================================
@Composable
private fun YourMealPlanSection(
    mealItems: List<MealPlanPreviewItem>,
    onViewRecommendedMeals: () -> Unit,
    onViewRecipe: (String) -> Unit,
    onReplaceMeal: (String, String) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Your Meal Plan",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TitleDark
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "4 everyday recommendations based on your preferences",
                    fontSize = 12.sp,
                    color = SubtitleMuted
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Button: View Complete Meal Plan & Details
        Button(
            onClick = { onViewRecommendedMeals() },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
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
                    painter = painterResource(id = R.drawable.ic_bowl),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "View Complete Meal Plan & Details",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 4 Category Cards (Breakfast, Lunch, Snacks, Dinner)
        mealItems.forEach { item ->
            MealPlanCard(
                item = item,
                onViewRecipe = { onViewRecipe(item.title) },
                onReplaceMeal = { onReplaceMeal(item.category, item.title) }
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun MealPlanCard(
    item: MealPlanPreviewItem,
    onViewRecipe: () -> Unit,
    onReplaceMeal: () -> Unit
) {
    val (badgeBg, borderClr, textClr) = when {
        item.category.contains("Break", ignoreCase = true) ->
            Triple(BreakfastContainer, BreakfastBorder, BreakfastText)
        item.category.contains("Lunch", ignoreCase = true) ->
            Triple(LunchContainer, LunchBorder, LunchText)
        item.category.contains("Snack", ignoreCase = true) ->
            Triple(SnacksContainer, SnacksBorder, SnacksText)
        else ->
            Triple(DinnerContainer, DinnerBorder, DinnerText)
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
            // Category Badge Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(badgeBg)
                        .border(1.dp, borderClr, RoundedCornerShape(8.dp))
                        .padding(horizontal = 9.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = item.category.uppercase(),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = textClr,
                        letterSpacing = 0.5.sp
                    )
                }

                if (item.nutritionHighlight.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(BadgeBackground)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = item.nutritionHighlight,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = PrimaryPurple
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Body Row: Food Image + Title + Description
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                com.simats.enhancedcyclecareai.ui.components.RealisticMediaImage(
                    photoRes = item.foodImageRes,
                    contentDescription = item.title,
                    cornerRadius = 14.dp,
                    modifier = Modifier.size(64.dp)
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TitleDark
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = item.description,
                        fontSize = 12.sp,
                        color = SubtitleMuted,
                        lineHeight = 17.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Action Buttons Row: View Recipe + Replace Meal
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // View Recipe Button
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(BadgeBackground)
                        .clickable { onViewRecipe() }
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_bowl),
                        contentDescription = null,
                        tint = PrimaryPurple,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "View Recipe",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryPurple
                    )
                }

                // Replace Meal Action
                Text(
                    text = "Replace ↻",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PrimaryPurple,
                    modifier = Modifier
                        .clickable { onReplaceMeal() }
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                )
            }
        }
    }
}

// =========================================================================
// SECTION C: WHY THESE MEALS?
// =========================================================================
@Composable
private fun WhyTheseMealsSection(
    whyItems: List<WhyExplanationItem>
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(CardWhite)
            .border(1.dp, LightBorder, RoundedCornerShape(20.dp))
            .padding(18.dp)
    ) {
        Column {
            Text(
                text = "Why These Meals?",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = TitleDark
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = "Honest, realistic considerations based on your recorded lifestyle.",
                fontSize = 12.sp,
                color = SubtitleMuted
            )

            Spacer(modifier = Modifier.height(14.dp))

            whyItems.forEachIndexed { index, item ->
                WhyItemRow(item = item)
                if (index < whyItems.size - 1) {
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = LightBorder, thickness = 0.5.dp)
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun WhyItemRow(item: WhyExplanationItem) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(SoftPurpleBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = item.iconRes),
                contentDescription = null,
                tint = PrimaryPurple,
                modifier = Modifier.size(18.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = TitleDark
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = item.description,
                fontSize = 12.sp,
                color = SubtitleMuted,
                lineHeight = 17.sp
            )
        }
    }
}

// =========================================================================
// SECTION D: MEAL JOURNAL
// =========================================================================
@Composable
private fun MealJournalSection(
    uiState: PersonalizedNutritionUiState,
    onOpenMealLog: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(CardWhite)
            .border(1.dp, LightBorder, RoundedCornerShape(20.dp))
            .padding(18.dp)
    ) {
        Column {
            Text(
                text = "Meal Journal",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = TitleDark
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = "Track your everyday nutrition habits and review your eating history.",
                fontSize = 12.sp,
                color = SubtitleMuted
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Two Separated Action Cards
            // 1. Log Today's Meals
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFFFDFBFE))
                    .border(1.dp, PrivacyCardBorder, RoundedCornerShape(16.dp))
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
                                .clip(RoundedCornerShape(6.dp))
                                .background(SoftPurpleBg)
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "DAILY TRACKING",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryPurple,
                                letterSpacing = 0.5.sp
                            )
                        }

                        if (uiState.todayLoggedCount > 0) {
                            Text(
                                text = "${uiState.todayLoggedCount} logged today",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = LunchText
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = uiState.todayLogTitle,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TitleDark
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = uiState.todayLogDesc,
                        fontSize = 12.sp,
                        color = SubtitleMuted,
                        lineHeight = 16.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = { onOpenMealLog() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrimaryPurple,
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            text = "Log Today's Meals",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 2. Log Past Meals
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFFFDFBFE))
                    .border(1.dp, Color(0xFFDDD6FE), RoundedCornerShape(16.dp))
                    .padding(14.dp)
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFFEDE9FE))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "HISTORICAL ENTRY",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF6D28D9),
                            letterSpacing = 0.5.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = uiState.pastLogTitle,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TitleDark
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = uiState.pastLogDesc,
                        fontSize = 12.sp,
                        color = SubtitleMuted,
                        lineHeight = 16.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedButton(
                        onClick = { onOpenMealLog() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = CardSurface,
                            contentColor = Color(0xFF6D28D9)
                        ),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFD8B4FE))
                    ) {
                        Text(
                            text = "Log Past Meals",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Shortcut to Previous Meal History
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(PurpleSoftBg)
                    .border(1.dp, PurpleSoftBorder, RoundedCornerShape(12.dp))
                    .clickable { onOpenMealLog() }
                    .padding(horizontal = 14.dp, vertical = 10.dp),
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
                        text = "View Previous Meal History",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryPurple
                    )
                }
                Icon(
                    painter = painterResource(id = R.drawable.ic_arrow_right),
                    contentDescription = null,
                    tint = PrimaryPurple,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
