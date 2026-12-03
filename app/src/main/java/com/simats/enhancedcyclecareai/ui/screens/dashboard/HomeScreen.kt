package com.simats.enhancedcyclecareai.ui.screens.dashboard
import com.simats.enhancedcyclecareai.ui.theme.PrivacyCardBorder
import com.simats.enhancedcyclecareai.ui.theme.CardSurface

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
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.simats.enhancedcyclecareai.R
import com.simats.enhancedcyclecareai.ui.components.AppBottomNavigationBar
import com.simats.enhancedcyclecareai.ui.theme.BadgeBackground
import com.simats.enhancedcyclecareai.ui.theme.FieldBorder
import com.simats.enhancedcyclecareai.ui.theme.MintCardBg
import com.simats.enhancedcyclecareai.ui.theme.PrimaryPurple
import com.simats.enhancedcyclecareai.ui.theme.PrimaryPurpleDark
import com.simats.enhancedcyclecareai.ui.theme.PrivacyCardBg
import com.simats.enhancedcyclecareai.ui.theme.SoftGreenBg
import com.simats.enhancedcyclecareai.ui.theme.SoftPinkBg
import com.simats.enhancedcyclecareai.ui.theme.SoftPurpleBg
import com.simats.enhancedcyclecareai.ui.theme.SplashBackground
import com.simats.enhancedcyclecareai.ui.theme.SubtitleMuted
import com.simats.enhancedcyclecareai.ui.theme.TealAccent
import com.simats.enhancedcyclecareai.ui.theme.TitleDark

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel(),
    onNavigateBack: () -> Unit = {},
    onOpenDrawer: () -> Unit = {},
    onNavigateTab: (String) -> Unit = {},
    onNavigateToScreenDirectory: () -> Unit = {},
    onNavigateToCycleTracking: () -> Unit = {},
    onNavigateToSymptomTracking: () -> Unit = {},
    onNavigateToLifestyleTracking: () -> Unit = {},
    onNavigateToNutrition: () -> Unit = {},
    onNavigateToExerciseGuidance: () -> Unit = {},
    onNavigateToGuidance: () -> Unit = {},
    onNavigateToHealthProfile: () -> Unit = {},
    onNavigateToInsights: () -> Unit = {},
    onNavigateToTimeline: () -> Unit = {},
    onNavigateToAiAssistant: () -> Unit = {},
    onNavigateToReminders: () -> Unit = {},
    onNavigateToProgress: () -> Unit = {},
    onNavigateToMealDetails: () -> Unit = {},
    onNavigateToPersonalizedMeal: () -> Unit = {}
) {
    val userName by viewModel.userName.collectAsState()
    val currentDateText by viewModel.currentDateText.collectAsState()
    val cycleDay by viewModel.cycleDay.collectAsState()
    val lastPeriodText by viewModel.lastPeriodText.collectAsState()
    val nextPeriodText by viewModel.nextPeriodText.collectAsState()
    val selectedTab by viewModel.selectedTab.collectAsState()
    val recentRecords by viewModel.recentRecords.collectAsState()
    val experienceType by viewModel.userExperienceType.collectAsState()

    val context = LocalContext.current
    val scrollState = rememberScrollState()

    LaunchedEffect(Unit) {
        viewModel.loadUserData(context)
        viewModel.uiEvent.collect { event ->
            when (event) {
                is HomeUiEvent.NavigateBack -> onNavigateBack()
                is HomeUiEvent.NavigateToTab -> {
                    when (event.tabName) {
                        "Track" -> onNavigateToCycleTracking()
                        "Insights" -> onNavigateToInsights()
                        "Nutrition" -> onNavigateToNutrition()
                        "Progress" -> onNavigateToProgress()
                    }
                }
                is HomeUiEvent.NavigateToFeature -> {
                    when (event.featureName) {
                        "Track Cycle" -> onNavigateToCycleTracking()
                        "Symptoms" -> onNavigateToSymptomTracking()
                        "Lifestyle" -> onNavigateToLifestyleTracking()
                        "Nutrition", "PCOS Nutrition" -> onNavigateToNutrition()
                        "Exercise", "Exercise Care", "PCOS Exercise" -> onNavigateToExerciseGuidance()
                        "Guidance", "Wellness Guide", "PCOS Guidance", "Supportive Care" -> onNavigateToGuidance()
                        "AI Insights" -> onNavigateToInsights()
                        "Health Profile" -> onNavigateToHealthProfile()
                        "Timeline" -> onNavigateToTimeline()
                        "AI Assistant" -> onNavigateToAiAssistant()
                        "Meal Planner" -> onNavigateToPersonalizedMeal()
                        "Meal Details" -> onNavigateToMealDetails()
                        "View All" -> onNavigateToInsights()
                    }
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

                // 1. Top Bar Header
                HomeHeader(
                    userName = userName,
                    currentDateText = currentDateText,
                    onNotificationsClick = onNavigateToReminders,
                    onMenuClick = onOpenDrawer
                )

                Spacer(modifier = Modifier.height(4.dp))

                // 2. Greeting Subtitle
                Text(
                    text = "A moment to check in with yourself.",
                    fontSize = 14.sp,
                    color = SubtitleMuted
                )

                Spacer(modifier = Modifier.height(10.dp))

                // 2b. Active Experience Card (General Menstrual Health vs PCOS Supportive Care)
                val isPcosExperience = experienceType == com.simats.enhancedcyclecareai.data.session.SessionManager.UserExperienceType.PCOS_SUPPORTIVE_CARE
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (isPcosExperience) SoftPurpleBg else Color(0xFFEAF3ED))
                        .border(
                            1.dp,
                            if (isPcosExperience) PrimaryPurple.copy(alpha = 0.45f) else Color(0xFFA5D6A7),
                            RoundedCornerShape(16.dp)
                        )
                        .clickable { viewModel.onFeatureClicked("Health Profile") }
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    painter = painterResource(id = if (isPcosExperience) R.drawable.ic_sparkles else R.drawable.ic_lifestyle),
                                    contentDescription = null,
                                    tint = if (isPcosExperience) PrimaryPurple else Color(0xFF2E7D32),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isPcosExperience) "PCOS Supportive Care" else "General Menstrual Health",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isPcosExperience) PrimaryPurpleDark else Color(0xFF1B5E20)
                                )
                            }
                            Text(
                                text = "Profile →",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isPcosExperience) PrimaryPurple else Color(0xFF2E7D32)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (isPcosExperience) {
                                "Active mode from your Health Profile: PCOS-supportive nutrition, exercise, yoga & stress guidance."
                            } else {
                                "Active mode: cycle, symptom & lifestyle tracking with general nutrition & wellness guidance."
                            },
                            fontSize = 11.sp,
                            color = TitleDark.copy(alpha = 0.8f),
                            lineHeight = 15.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 3. Cycle Overview Card
                CycleOverviewCard(
                    cycleDay = cycleDay,
                    lastPeriodText = lastPeriodText,
                    nextPeriodText = nextPeriodText,
                    onClick = onNavigateToCycleTracking
                )

                Spacer(modifier = Modifier.height(20.dp))

                // 4. Your Daily Check-in Grid
                DailyCheckInSection(
                    experienceType = experienceType,
                    onFeatureClick = viewModel::onFeatureClicked
                )

                Spacer(modifier = Modifier.height(20.dp))

                // 5. Recently Recorded Section
                RecentlyRecordedSection(
                    records = recentRecords,
                    onRecordClick = { record ->
                        if (record.isPinkIcon || record.title.contains("fatigue", ignoreCase = true)) {
                            viewModel.onFeatureClicked("Symptoms")
                        } else {
                            viewModel.onFeatureClicked("Lifestyle")
                        }
                    }
                )

                Spacer(modifier = Modifier.height(20.dp))

                // 6. Experience Guidance Card
                AiPatternCard(
                    experienceType = experienceType,
                    onExploreClick = { viewModel.onFeatureClicked("Guidance") },
                    onExerciseClick = { viewModel.onFeatureClicked("Exercise Care") },
                    onAiAssistantClick = { viewModel.onFeatureClicked("AI Assistant") }
                )

                Spacer(modifier = Modifier.height(20.dp))

                // 7. A Nourishing Idea Section
                val suggestedMealTitle = if (isPcosExperience) "besan_chilla_pcos" else "Lentil & spinach bowl"
                NourishingIdeaSection(
                    experienceType = experienceType,
                    onMealPlannerClick = { viewModel.onFeatureClicked("Meal Planner") },
                    onRecipeClick = {
                        try {
                            com.simats.enhancedcyclecareai.data.session.SessionManager.getInstance(context).saveSelectedMealTitle(suggestedMealTitle)
                        } catch (_: Exception) {}
                        viewModel.onFeatureClicked("Meal Details")
                    }
                )

                Spacer(modifier = Modifier.height(20.dp))

                // 8. Bottom Disclaimer Card
                HomeDisclaimerCard()

                Spacer(modifier = Modifier.height(24.dp))
            }
        }

        // 9. Bottom Navigation Bar
        AppBottomNavigationBar(
            selectedTab = "Home",
            onTabSelected = { tab ->
                if (tab.equals("Home", ignoreCase = true)) {
                    viewModel.onTabSelected("Home")
                } else {
                    onNavigateTab(tab)
                }
            },
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
private fun HomeHeader(
    userName: String,
    currentDateText: String,
    onMenuClick: () -> Unit,
    onNotificationsClick: () -> Unit = {}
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
                .clickable { onMenuClick() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_menu),
                contentDescription = "Menu",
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
                text = currentDateText,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryPurple,
                letterSpacing = 1.sp
            )
            Text(
                text = "Hello, $userName",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = TitleDark
            )
        }

        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, FieldBorder, RoundedCornerShape(12.dp))
                .clickable { onNotificationsClick() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_bell),
                contentDescription = "Notifications",
                tint = SubtitleMuted,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun CycleOverviewCard(
    cycleDay: Int,
    lastPeriodText: String,
    nextPeriodText: String,
    onClick: () -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(PrivacyCardBg)
            .clickable { onClick() }
            .padding(18.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Ring Progress Gauge
                Box(
                    modifier = Modifier.size(85.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawArc(
                            color = PrivacyCardBorder,
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = PrimaryPurple,
                            startAngle = -90f,
                            sweepAngle = 220f,
                            useCenter = false,
                            style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "$cycleDay",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryPurple
                        )
                        Text(
                            text = "CYCLE DAY",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryPurple
                        )
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(
                        text = "Between periods",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = PrimaryPurple
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Your rhythm, at a glance",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TitleDark
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Last period: $lastPeriodText",
                        fontSize = 12.sp,
                        color = SubtitleMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Estimated next period",
                    fontSize = 12.sp,
                    color = SubtitleMuted
                )
                Text(
                    text = nextPeriodText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryPurple
                )
            }
        }
    }
}

@Composable
private fun DailyCheckInSection(
    experienceType: com.simats.enhancedcyclecareai.data.session.SessionManager.UserExperienceType = com.simats.enhancedcyclecareai.data.session.SessionManager.UserExperienceType.GENERAL_MENSTRUAL_HEALTH,
    onFeatureClick: (String) -> Unit
) {
    val isPcos = experienceType == com.simats.enhancedcyclecareai.data.session.SessionManager.UserExperienceType.PCOS_SUPPORTIVE_CARE
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Your daily check-in",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TitleDark
            )
            Text(
                text = "View all",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryPurple,
                modifier = Modifier.clickable { onFeatureClick("View All") }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 2x3 Grid
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CheckInCard(
                    iconRes = R.drawable.ic_calendar,
                    title = "Track Cycle",
                    modifier = Modifier.weight(1f),
                    onClick = { onFeatureClick("Track Cycle") }
                )
                CheckInCard(
                    iconRes = R.drawable.ic_symptoms,
                    title = "Symptoms",
                    modifier = Modifier.weight(1f),
                    onClick = { onFeatureClick("Symptoms") }
                )
                CheckInCard(
                    iconRes = R.drawable.ic_lifestyle,
                    title = "Lifestyle",
                    modifier = Modifier.weight(1f),
                    onClick = { onFeatureClick("Lifestyle") }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CheckInCard(
                    iconRes = R.drawable.ic_leaf,
                    title = if (isPcos) "PCOS Nutrition" else "Nutrition",
                    modifier = Modifier.weight(1f),
                    onClick = { onFeatureClick(if (isPcos) "PCOS Nutrition" else "Nutrition") }
                )
                CheckInCard(
                    iconRes = R.drawable.ic_lifestyle,
                    title = if (isPcos) "PCOS Activity" else "Activity",
                    modifier = Modifier.weight(1f),
                    onClick = { onFeatureClick(if (isPcos) "PCOS Exercise" else "Exercise") }
                )
                CheckInCard(
                    iconRes = R.drawable.ic_sparkles,
                    title = if (isPcos) "PCOS Guidance" else "Wellness Guide",
                    modifier = Modifier.weight(1f),
                    onClick = { onFeatureClick(if (isPcos) "PCOS Guidance" else "Wellness Guide") }
                )
            }
        }
    }
}

@Composable
private fun CheckInCard(
    iconRes: Int,
    title: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(82.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(CardSurface)
            .border(1.dp, FieldBorder, RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = title,
                tint = PrimaryPurple,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = TitleDark
            )
        }
    }
}

@Composable
private fun RecentlyRecordedSection(
    records: List<RecentRecord>,
    onRecordClick: (RecentRecord) -> Unit = {}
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
            Text(
                text = "Recently recorded",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TitleDark
            )
            Text(
                text = "Your latest entries, not live measurements",
                fontSize = 12.sp,
                color = SubtitleMuted
            )

            Spacer(modifier = Modifier.height(14.dp))

            records.forEachIndexed { index, record ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onRecordClick(record) }
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(if (record.isPinkIcon) SoftPinkBg else SoftPurpleBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(
                                    id = if (record.isPinkIcon) R.drawable.ic_symptoms else R.drawable.ic_lifestyle
                                ),
                                contentDescription = null,
                                tint = PrimaryPurple,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = record.title,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = TitleDark
                            )
                            Text(
                                text = record.subtitle,
                                fontSize = 12.sp,
                                color = SubtitleMuted
                            )
                        }
                    }

                    Text(
                        text = record.actionText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryPurple,
                        modifier = Modifier.clickable { onRecordClick(record) }
                    )
                }

                if (index < (records.size - 1)) {
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
        }
    }
}

@Composable
private fun AiPatternCard(
    experienceType: com.simats.enhancedcyclecareai.data.session.SessionManager.UserExperienceType = com.simats.enhancedcyclecareai.data.session.SessionManager.UserExperienceType.GENERAL_MENSTRUAL_HEALTH,
    onExploreClick: () -> Unit,
    onExerciseClick: () -> Unit = {},
    onAiAssistantClick: () -> Unit = {}
) {
    val isPcos = experienceType == com.simats.enhancedcyclecareai.data.session.SessionManager.UserExperienceType.PCOS_SUPPORTIVE_CARE
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(MintCardBg)
            .clickable { onExploreClick() }
            .padding(16.dp)
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { onExploreClick() }
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_sparkles),
                    contentDescription = null,
                    tint = TealAccent,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isPcos) "PCOS Supportive Care" else "General Menstrual Health",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TitleDark
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = if (isPcos) {
                    "Personalized nutrition, low-impact exercise, yoga & stress guidance tailored to your profile. Supportive lifestyle care does not cure PCOS."
                } else {
                    "Clear cycle tracking, everyday balanced nutrition, and phase-aware exercise for menstrual comfort. Educational guidance only, not a diagnosis."
                },
                fontSize = 13.sp,
                color = TitleDark,
                lineHeight = 18.sp,
                modifier = Modifier.clickable { onExploreClick() }
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = if (isPcos) "Explore PCOS Guidance →" else "Explore Wellness Guidance →",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = TealAccent,
                modifier = Modifier.clickable { onExploreClick() }
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = if (isPcos) "Open PCOS Physical Activity →" else "Open Physical Activity →",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryPurpleDark,
                modifier = Modifier.clickable { onExerciseClick() }
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Ask AI Assistant →",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryPurple,
                modifier = Modifier.clickable { onAiAssistantClick() }
            )
        }
    }
}

@Composable
private fun NourishingIdeaSection(
    experienceType: com.simats.enhancedcyclecareai.data.session.SessionManager.UserExperienceType = com.simats.enhancedcyclecareai.data.session.SessionManager.UserExperienceType.GENERAL_MENSTRUAL_HEALTH,
    onMealPlannerClick: () -> Unit = {},
    onRecipeClick: () -> Unit = {}
) {
    val isPcos = experienceType == com.simats.enhancedcyclecareai.data.session.SessionManager.UserExperienceType.PCOS_SUPPORTIVE_CARE
    val mealTitle = if (isPcos) "Vegetable Besan Chilla with Fresh Mint Chutney" else "Lentil & spinach bowl"
    val mealTitleTa = if (isPcos) "காய்கறி கடலை மாவு தோசை & புதினா சட்னி" else ""
    val mealSubtitle = if (isPcos) "PCOS Supportive · 15g Protein · 8g Fiber · 15 mins" else "General Wellness · Iron + Fiber"
    val prepPreviewEn = if (isPcos) "Prep: Whisk besan, ajwain & turmeric with water, fold grated veggies & roast golden." else ""
    val prepPreviewTa = if (isPcos) "செய்முறை: கடலை மாவில் ஓமம், மஞ்சள் & துருவிய காய்கறி கலந்து தோசையாக சுடவும்." else ""
    val mealIcon = if (isPcos) R.drawable.ic_food_besan_chilla else R.drawable.ic_food_lentil_spinach

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isPcos) "PCOS supportive meal idea" else "A nourishing idea",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TitleDark
                )
                if (isPcos) {
                    Text(
                        text = "PCOS ஆதரவு உணவு & செய்முறை",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = PrimaryPurple
                    )
                }
            }
            Text(
                text = if (isPcos) "7-Day Plan" else "Meal planner",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryPurple,
                modifier = Modifier.clickable { onMealPlannerClick() }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(CardSurface)
                .border(1.dp, FieldBorder, RoundedCornerShape(18.dp))
                .clickable { onRecipeClick() }
                .padding(16.dp)
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    com.simats.enhancedcyclecareai.ui.components.RealisticMediaImage(
                        photoRes = com.simats.enhancedcyclecareai.domain.media.MediaCatalog.forMeal(mealTitle).photoRes,
                        contentDescription = mealTitle,
                        cornerRadius = 14.dp,
                        modifier = Modifier.size(64.dp)
                    )

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = mealTitle,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TitleDark
                        )
                        if (mealTitleTa.isNotBlank()) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = mealTitleTa,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = PrimaryPurple
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = mealSubtitle,
                            fontSize = 12.sp,
                            color = SubtitleMuted
                        )
                    }
                }

                if (isPcos && prepPreviewEn.isNotBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFF9F6FE))
                            .padding(10.dp)
                    ) {
                        Column {
                            Text(
                                text = prepPreviewEn,
                                fontSize = 12.sp,
                                color = TitleDark,
                                lineHeight = 17.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = prepPreviewTa,
                                fontSize = 12.sp,
                                color = PrimaryPurple,
                                lineHeight = 17.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = if (isPcos) "View full preparation steps (EN + தமிழ்) →" else "See today's nutrition →",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryPurple,
                    modifier = Modifier.clickable { onRecipeClick() }
                )
            }
        }
    }
}

@Composable
private fun HomeDisclaimerCard() {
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
                text = "Period estimates may change as you add records. Listen to your body, not just the calendar.",
                fontSize = 11.sp,
                color = PrimaryPurple,
                lineHeight = 16.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    HomeScreen()
}
