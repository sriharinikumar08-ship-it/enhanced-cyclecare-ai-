package com.simats.enhancedcyclecareai.ui.screens.guidance
import com.simats.enhancedcyclecareai.ui.theme.PrivacyCardBorder
import com.simats.enhancedcyclecareai.ui.theme.CardSurface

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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.simats.enhancedcyclecareai.R
import com.simats.enhancedcyclecareai.ui.components.AppBottomNavigationBar
import com.simats.enhancedcyclecareai.ui.components.TopBarOverflowMenu
import com.simats.enhancedcyclecareai.ui.theme.BadgeBackground
import com.simats.enhancedcyclecareai.ui.theme.FieldBorder
import com.simats.enhancedcyclecareai.ui.theme.PrimaryPurple
import com.simats.enhancedcyclecareai.ui.theme.PrivacyCardBg
import com.simats.enhancedcyclecareai.ui.theme.SoftPurpleBg
import com.simats.enhancedcyclecareai.ui.theme.SplashBackground
import com.simats.enhancedcyclecareai.ui.theme.SubtitleMuted
import com.simats.enhancedcyclecareai.ui.theme.TitleDark

@Composable
fun PersonalizedGuidanceScreen(
    modifier: Modifier = Modifier,
    viewModel: PersonalizedGuidanceViewModel = viewModel(),
    onNavigateBack: () -> Unit = {},
    onNavigateTab: (String) -> Unit = {},
    onNavigateToCycleTracker: () -> Unit = {},
    onNavigateToSymptomTracker: () -> Unit = {},
    onNavigateToLifestyleTracker: () -> Unit = {},
    onNavigateToNutrition: () -> Unit = {},
    onNavigateToExerciseGuidance: () -> Unit = {},
    onNavigateToYogaBreathing: (String) -> Unit = {},
    onNavigateToProgress: () -> Unit = {},
    onNavigateToAiAssistant: () -> Unit = {},
    onNavigateToMealDetails: () -> Unit = {}
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val recommendations by viewModel.recommendations.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val hasSufficientData by viewModel.hasSufficientData.collectAsState()
    val insufficientReason by viewModel.insufficientReason.collectAsState()
    val selectedTab by viewModel.selectedTab.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadRecommendations(context)
    }

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is PersonalizedGuidanceUiEvent.NavigateBack -> onNavigateBack()
                is PersonalizedGuidanceUiEvent.NavigateToCycleTracker -> onNavigateToCycleTracker()
                is PersonalizedGuidanceUiEvent.NavigateToSymptomTracker -> onNavigateToSymptomTracker()
                is PersonalizedGuidanceUiEvent.NavigateToLifestyleTracker -> onNavigateToLifestyleTracker()
                is PersonalizedGuidanceUiEvent.NavigateToNutrition -> onNavigateToNutrition()
                is PersonalizedGuidanceUiEvent.NavigateToExerciseGuidance -> onNavigateToExerciseGuidance()
                is PersonalizedGuidanceUiEvent.NavigateToYogaBreathing -> onNavigateToYogaBreathing(event.initialTab)
                is PersonalizedGuidanceUiEvent.NavigateToProgress -> onNavigateToProgress()
                is PersonalizedGuidanceUiEvent.NavigateToAiAssistant -> onNavigateToAiAssistant()
                is PersonalizedGuidanceUiEvent.NavigateToMealDetails -> onNavigateToMealDetails()
                is PersonalizedGuidanceUiEvent.ShowToast -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val scrollState = rememberScrollState()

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
                GuidanceHeader(
                    subtitle = uiState.subtitle,
                    title = uiState.title,
                    onBackClick = {
                        viewModel.onBackClicked()
                    },
                    onNavigateHome = {
                        onNavigateTab("Home")
                    }
                )

                Spacer(modifier = Modifier.height(14.dp))

                // 2. Badge Pill
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(BadgeBackground)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = uiState.badgeText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = PrimaryPurple
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // 3. Main Headings
                Text(
                    text = uiState.mainHeading,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = TitleDark
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = uiState.mainSubheading,
                    fontSize = 14.sp,
                    color = SubtitleMuted,
                    lineHeight = 20.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                if (uiState.isPcosExperience) {
                    PcosGuidanceSixCardHub(
                        onNutritionCare = { viewModel.onActionItemClicked("nutrition") },
                        onExerciseCare = { viewModel.onActionItemClicked("exercise") },
                        onYogaFlexibility = { viewModel.onActionItemClicked("yoga") },
                        onBreathingRelaxation = { viewModel.onActionItemClicked("breathing") },
                        onSleepLifestyle = { viewModel.onActionItemClicked("lifestyle") },
                        onMyProgress = { viewModel.onActionItemClicked("progress") }
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                } else {
                    // 4. AI Companion Quote Card
                    AiCompanionCard(
                        title = uiState.companionTitle,
                        quote = uiState.companionQuote
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // 5. Insufficient Data Warning Banner (if applicable)
                    if (!hasSufficientData && insufficientReason != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFFFFFBEB))
                                .border(1.dp, Color(0xFFFDE68A), RoundedCornerShape(14.dp))
                                .padding(14.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_warning),
                                    contentDescription = null,
                                    tint = Color(0xFFB45309),
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = insufficientReason ?: "",
                                    fontSize = 12.sp,
                                    color = Color(0xFF92400E),
                                    lineHeight = 18.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    // 6. Action Cards (Dynamic Recommendations)
                    if (isLoading && recommendations.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = PrimaryPurple,
                                modifier = Modifier.size(32.dp),
                                strokeWidth = 2.dp
                            )
                        }
                    } else if (recommendations.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            recommendations.forEach { rec ->
                                val iconRes = when (rec.iconName.lowercase()) {
                                    "calendar" -> R.drawable.ic_calendar
                                    "symptoms" -> R.drawable.ic_symptoms
                                    "clock" -> R.drawable.ic_clock
                                    "leaf" -> R.drawable.ic_leaf
                                    "sparkles" -> R.drawable.ic_sparkles
                                    else -> R.drawable.ic_lifestyle
                                }

                                GuidanceActionCard(
                                    iconRes = iconRes,
                                    title = rec.title,
                                    description = rec.description,
                                    footerText = "Because: ${rec.reason}",
                                    actionText = rec.actionText,
                                    onActionClick = {
                                        viewModel.onActionItemClicked(rec.actionTarget)
                                    }
                                )
                            }
                        }
                    } else {
                        // Fallback default action cards
                        GuidanceActionCard(
                            iconRes = R.drawable.ic_calendar,
                            title = "Keep your cycle story going",
                            description = "Record your next period start and end. Continuing to log helps track consistency over time.",
                            footerText = "Because tracking multiple cycles helps establish baseline rhythm",
                            actionText = "Open cycle tracker →",
                            onActionClick = { viewModel.onOpenCycleTrackerClicked() }
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        GuidanceActionCard(
                            iconRes = R.drawable.ic_symptoms,
                            title = "Give recurring symptoms context",
                            description = "Log pain timing, severity, and how it affects daily life to identify triggers.",
                            footerText = "Because daily symptom check-ins clarify patterns",
                            actionText = "Record a symptom →",
                            onActionClick = { viewModel.onRecordSymptomClicked() }
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // 7. AI Food Ideas & Preparation Card
                    AiFoodIdeasGuidanceCard(
                        meals = uiState.foodGuidanceMeals,
                        cuisineStyle = uiState.cuisineStyle,
                        onMealClick = { mealTitle ->
                            viewModel.onMealItemClicked(mealTitle)
                        },
                        onExploreNutrition = {
                            viewModel.onExploreNutritionClicked()
                        }
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    // 7b. Exercise, Yoga & Lifestyle Care Card
                    GuidanceActionCard(
                        iconRes = R.drawable.ic_lifestyle,
                        title = "Exercise & Cycle Wellness",
                        description = "Cycle-phase walking, gentle yoga stretches for cramp relief, and balanced hydration & rest routines.",
                        footerText = "Gentle movement tailored to general menstrual wellness",
                        actionText = "Open Exercise Guidance →",
                        onActionClick = { viewModel.onExploreExerciseClicked() }
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                }

                // 8. Warning Banner Card
                GuidanceWarningCard(
                    warningText = uiState.warningText
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 9. Footer Note
                Text(
                    text = uiState.footerNote,
                    fontSize = 12.sp,
                    color = SubtitleMuted,
                    lineHeight = 17.sp
                )

                Spacer(modifier = Modifier.height(28.dp))
            }
        }

        // 10. Bottom Navigation Bar
        AppBottomNavigationBar(
            selectedTab = "Insights",
            onTabSelected = onNavigateTab,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
private fun GuidanceHeader(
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
            screenName = "Personalized Guidance",
            onNavigateHome = onNavigateHome
        )
    }
}

@Composable
private fun AiCompanionCard(
    title: String,
    quote: String
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(PrivacyCardBg)
            .border(1.dp, PrivacyCardBorder, RoundedCornerShape(18.dp))
            .padding(16.dp)
    ) {
        Row(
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
                    painter = painterResource(id = R.drawable.ic_sparkles),
                    contentDescription = null,
                    tint = PrimaryPurple,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Text(
                    text = title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryPurple
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = quote,
                    fontSize = 13.sp,
                    color = TitleDark,
                    lineHeight = 19.sp
                )
            }
        }
    }
}

@Composable
private fun GuidanceActionCard(
    iconRes: Int,
    title: String,
    description: String,
    footerText: String,
    actionText: String,
    onActionClick: () -> Unit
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
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(SoftPurpleBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = iconRes),
                        contentDescription = null,
                        tint = PrimaryPurple,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    text = title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TitleDark
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = description,
                fontSize = 13.sp,
                color = TitleDark,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = footerText,
                fontSize = 12.sp,
                color = SubtitleMuted
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.clickable { onActionClick() },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = actionText,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryPurple
                )
            }
        }
    }
}

@Composable
private fun AiFoodIdeasGuidanceCard(
    meals: List<com.simats.enhancedcyclecareai.data.model.NutritionMealItem>,
    cuisineStyle: String,
    onMealClick: (String) -> Unit,
    onExploreNutrition: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFFF4F1FA))
            .border(1.dp, PrivacyCardBorder, RoundedCornerShape(18.dp))
            .padding(16.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(CardSurface),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_sparkles),
                        contentDescription = null,
                        tint = PrimaryPurple,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = "AI Food Ideas & Preparation",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TitleDark
                    )
                    Text(
                        text = "$cuisineStyle · Everyday Balanced Nutrition",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = PrimaryPurple
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Practical, home-style recipes with realistic quantities, step-by-step cooking instructions, and healthy substitutions tailored to your dietary profile.",
                fontSize = 13.sp,
                color = TitleDark,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            meals.forEach { meal ->
                AiMealIdeaItemCard(
                    meal = meal,
                    onMealClick = { onMealClick(meal.title) }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = onExploreNutrition,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CardSurface,
                    contentColor = PrimaryPurple
                ),
                border = BorderStroke(1.dp, FieldBorder)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_leaf),
                        contentDescription = null,
                        tint = PrimaryPurple,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Explore Nutrition for Your Everyday",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun AiMealIdeaItemCard(
    meal: com.simats.enhancedcyclecareai.data.model.NutritionMealItem,
    onMealClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(CardSurface)
            .border(1.dp, FieldBorder, RoundedCornerShape(14.dp))
            .clickable { onMealClick() }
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
                        .background(Color(0xFFF3E8FF))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = meal.category.uppercase(),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryPurple
                    )
                }

                Text(
                    text = meal.tags.firstOrNull { it.contains("min", ignoreCase = true) } ?: "20 min",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = SubtitleMuted
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = meal.title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = TitleDark
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Ingredients & Quantities:",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = PrimaryPurple
            )
            Spacer(modifier = Modifier.height(2.dp))
            meal.ingredients.take(3).forEach { ing ->
                Text(
                    text = "• $ing",
                    fontSize = 12.sp,
                    color = TitleDark,
                    lineHeight = 16.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Preparation Steps:",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = PrimaryPurple
            )
            Spacer(modifier = Modifier.height(2.dp))
            meal.instructions.take(2).forEach { step ->
                Text(
                    text = "${step.stepNumber}. ${step.title} — ${step.description}",
                    fontSize = 12.sp,
                    color = SubtitleMuted,
                    lineHeight = 16.sp
                )
            }

            if (meal.substitutionsText.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Substitutions: ${meal.substitutionsText}",
                    fontSize = 11.sp,
                    color = Color(0xFF047857),
                    lineHeight = 15.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "View complete meal details →",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PrimaryPurple
                )
            }
        }
    }
}

@Composable
private fun GuidanceWarningCard(
    warningText: String
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFFEF3C7))
            .border(1.dp, Color(0xFFFDE68A), RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_warning),
                contentDescription = null,
                tint = Color(0xFFB45309),
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = warningText,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF92400E),
                lineHeight = 16.sp
            )
        }
    }
}

@Composable
private fun GuidanceBottomNavigationBar(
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
            GuidanceNavItem(
                label = "Home",
                iconRes = R.drawable.ic_home_tab,
                isSelected = selectedTab == "Home",
                onClick = { onTabSelected("Home") }
            )
            GuidanceNavItem(
                label = "Track",
                iconRes = R.drawable.ic_calendar,
                isSelected = selectedTab == "Track",
                onClick = { onTabSelected("Track") }
            )
            GuidanceNavItem(
                label = "Insights",
                iconRes = R.drawable.ic_sparkles,
                isSelected = selectedTab == "Insights",
                onClick = { onTabSelected("Insights") }
            )
            GuidanceNavItem(
                label = "Nutrition",
                iconRes = R.drawable.ic_leaf,
                isSelected = selectedTab == "Nutrition",
                onClick = { onTabSelected("Nutrition") }
            )
            GuidanceNavItem(
                label = "Progress",
                iconRes = R.drawable.ic_progress_tab,
                isSelected = selectedTab == "Progress",
                onClick = { onTabSelected("Progress") }
            )
        }
    }
}

@Composable
private fun GuidanceNavItem(
    label: String,
    iconRes: Int,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val tint = if (isSelected) PrimaryPurple else SubtitleMuted
    val bg = if (isSelected) BadgeBackground else Color.Transparent

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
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
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = tint
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PersonalizedGuidanceScreenPreview() {
    PersonalizedGuidanceScreen()
}

@Composable
private fun PcosGuidanceSixCardHub(
    onNutritionCare: () -> Unit,
    onExerciseCare: () -> Unit,
    onYogaFlexibility: () -> Unit,
    onBreathingRelaxation: () -> Unit,
    onSleepLifestyle: () -> Unit,
    onMyProgress: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PcosHubSectionCard(
            badge = "1 · NUTRITION CARE",
            iconRes = R.drawable.ic_leaf,
            title = "PCOS 7-Day Nutrition Care",
            shortDescription = "Explore Day 1–7 varied Indian/Tamil meal plans, bilingual recipes (EN + தமிழ்), swaps, and meal logging.",
            expandedDetail = "Focuses on balanced plates pairing millets or hand-pounded grains with dal, greens, and protein—never extreme crash dieting.",
            actionLabel = "Open 7-Day Meal Plan →",
            onActionClick = onNutritionCare
        )
        PcosHubSectionCard(
            badge = "2 · EXERCISE CARE",
            iconRes = R.drawable.ic_lifestyle,
            title = "Guided PCOS Exercise Library",
            shortDescription = "Structured walking, strength, flexibility, yoga, breathing, and relaxation routines with pose guides.",
            expandedDetail = "Includes sets, reps, rest intervals, safety modifications, and workout completion tracking.",
            actionLabel = "Open Exercise Library →",
            onActionClick = onExerciseCare
        )
        PcosHubSectionCard(
            badge = "3 · YOGA & FLEXIBILITY",
            iconRes = R.drawable.ic_sparkles,
            title = "Gentle Yoga & Mobility",
            shortDescription = "Supportive restorative poses and pelvic-hip stretches to ease stiffness and discomfort.",
            expandedDetail = "Optional gentle wellness postures such as Viparita Karani and Supta Baddha Konasana with bilingual step cues.",
            actionLabel = "Open Yoga & Flexibility →",
            onActionClick = onYogaFlexibility
        )
        PcosHubSectionCard(
            badge = "4 · BREATHING & RELAXATION",
            iconRes = R.drawable.ic_clock,
            title = "Guided Breathing & Calm",
            shortDescription = "Interactive paced breathing timer (4-6, Box, 4-5-7) and evening progressive muscle relaxation.",
            expandedDetail = "Slow exhalation practices help daily stress recovery and evening wind-down.",
            actionLabel = "Open Breathing Pacer →",
            onActionClick = onBreathingRelaxation
        )
        PcosHubSectionCard(
            badge = "5 · SLEEP & LIFESTYLE SUPPORT",
            iconRes = R.drawable.ic_droplet,
            title = "Sleep, Stress & Hydration Support",
            shortDescription = "Track daily sleep hours, stress levels, movement, and hydration to spot helpful routine patterns.",
            expandedDetail = "Consistent 7–8h sleep and steady water intake support daily comfort alongside balanced meals.",
            actionLabel = "Open Lifestyle Tracker →",
            onActionClick = onSleepLifestyle
        )
        PcosHubSectionCard(
            badge = "6 · MY PROGRESS",
            iconRes = R.drawable.ic_progress_tab,
            title = "My Health & Care Progress",
            shortDescription = "Review cycle entries, symptom history, meal logs, and workout activity in one view.",
            expandedDetail = "Tracks personal habits over time without diagnostic scores or predictions.",
            actionLabel = "View My Progress →",
            onActionClick = onMyProgress
        )
    }
}

@Composable
private fun PcosHubSectionCard(
    badge: String,
    iconRes: Int,
    title: String,
    shortDescription: String,
    expandedDetail: String,
    actionLabel: String,
    onActionClick: () -> Unit
) {
    val expandedState = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    val expanded = expandedState.value

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(CardSurface)
            .border(1.dp, FieldBorder, RoundedCornerShape(18.dp))
            .clickable { expandedState.value = !expanded }
            .padding(16.dp)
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
                        .background(BadgeBackground)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = badge,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryPurple
                    )
                }
                Text(
                    text = if (expanded) "Less ▲" else "Info ▼",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = SubtitleMuted
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(SoftPurpleBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = iconRes),
                        contentDescription = null,
                        tint = PrimaryPurple,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TitleDark
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = shortDescription,
                        fontSize = 12.sp,
                        color = SubtitleMuted,
                        lineHeight = 17.sp
                    )
                }
            }

            androidx.compose.animation.AnimatedVisibility(visible = expanded) {
                Column {
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(SoftPurpleBg)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = expandedDetail,
                            fontSize = 12.sp,
                            color = TitleDark,
                            lineHeight = 17.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onActionClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple, contentColor = Color.White)
            ) {
                Text(
                    text = actionLabel,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
