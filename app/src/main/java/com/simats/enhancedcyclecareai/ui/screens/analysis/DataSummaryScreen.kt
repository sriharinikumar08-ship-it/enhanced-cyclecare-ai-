package com.simats.enhancedcyclecareai.ui.screens.analysis
import com.simats.enhancedcyclecareai.ui.theme.CardSurface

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
import com.simats.enhancedcyclecareai.ui.components.AppBottomNavigationBar
import com.simats.enhancedcyclecareai.ui.components.TopBarOverflowMenu
import com.simats.enhancedcyclecareai.ui.theme.FieldBorder
import com.simats.enhancedcyclecareai.ui.theme.PrimaryPurple
import com.simats.enhancedcyclecareai.ui.theme.SoftGreenBg
import com.simats.enhancedcyclecareai.ui.theme.SoftPurpleBg
import com.simats.enhancedcyclecareai.ui.theme.SplashBackground
import com.simats.enhancedcyclecareai.ui.theme.SubtitleMuted
import com.simats.enhancedcyclecareai.ui.theme.TaglineMuted
import com.simats.enhancedcyclecareai.ui.theme.TealAccent
import com.simats.enhancedcyclecareai.ui.theme.TitleDark

@Composable
fun DataSummaryScreen(
    modifier: Modifier = Modifier,
    viewModel: DataSummaryViewModel = viewModel(),
    onNavigateBack: () -> Unit = {},
    onNavigateTab: (String) -> Unit = {},
    onNavigateToPreprocessing: () -> Unit = {},
    onNavigateToGuidance: () -> Unit = onNavigateToPreprocessing,
    onNavigateToSymptomNutrition: () -> Unit = {},
    onNavigateToCycleTracking: () -> Unit = {},
    onNavigateToCycleDetails: () -> Unit = {},
    onNavigateToSymptomTracking: () -> Unit = {},
    onNavigateToSymptomDetails: () -> Unit = {},
    onNavigateToLifestyleTracking: () -> Unit = {},
    onNavigateToLifestyleDetails: () -> Unit = {},
    onNavigateToDietaryPreferences: () -> Unit = {},
    onNavigateToDietaryDetails: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    LaunchedEffect(Unit) {
        viewModel.loadSummaryData(context)
        viewModel.uiEvent.collect { event ->
            when (event) {
                is DataSummaryUiEvent.NavigateBack -> onNavigateBack()
                is DataSummaryUiEvent.NavigateToGuidance -> onNavigateToGuidance()
                is DataSummaryUiEvent.NavigateToPreprocessing -> onNavigateToGuidance()
                is DataSummaryUiEvent.NavigateToSymptomNutrition -> onNavigateToSymptomNutrition()
                is DataSummaryUiEvent.NavigateToCycleTracking -> onNavigateToCycleTracking()
                is DataSummaryUiEvent.NavigateToCycleDetails -> onNavigateToCycleDetails()
                is DataSummaryUiEvent.NavigateToSymptomTracking -> onNavigateToSymptomTracking()
                is DataSummaryUiEvent.NavigateToSymptomDetails -> onNavigateToSymptomDetails()
                is DataSummaryUiEvent.NavigateToLifestyleTracking -> onNavigateToLifestyleTracking()
                is DataSummaryUiEvent.NavigateToLifestyleDetails -> onNavigateToLifestyleDetails()
                is DataSummaryUiEvent.NavigateToDietaryPreferences -> onNavigateToDietaryPreferences()
                is DataSummaryUiEvent.NavigateToDietaryDetails -> onNavigateToDietaryDetails()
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
                SummaryHeader(
                    onBackClick = { viewModel.onBackClicked() },
                    onNavigateHome = { onNavigateTab("Home") },
                    onRefresh = { viewModel.loadSummaryData(context) }
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 2. Subtitle
                Text(
                    text = "Review your recorded periods, symptoms, lifestyle, and nutrition entries in plain language.",
                    fontSize = 14.sp,
                    color = SubtitleMuted,
                    lineHeight = 20.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Timestamp Badge
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(SoftGreenBg)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = uiState.lastUpdatedText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = TealAccent
                        )
                    }

                    if (uiState.isLoading) {
                        Spacer(modifier = Modifier.width(8.dp))
                        CircularProgressIndicator(
                            color = PrimaryPurple,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // 3. Section Cards
                // Card 1: Cycle History
                SummaryCardItem(
                    iconRes = R.drawable.ic_calendar,
                    title = uiState.cycleState.title,
                    subtitle = uiState.cycleState.subtitle,
                    explanation = uiState.cycleState.explanation,
                    lines = uiState.cycleState.lines,
                    primaryButtonText = uiState.cycleState.primaryButtonText,
                    secondaryButtonText = uiState.cycleState.secondaryButtonText,
                    onPrimaryClick = { viewModel.onViewCycleDetails() },
                    onSecondaryClick = { viewModel.onEditCycleHistory() }
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Card 2: Symptoms
                SummaryCardItem(
                    iconRes = R.drawable.ic_symptoms,
                    title = uiState.symptomState.title,
                    subtitle = uiState.symptomState.subtitle,
                    explanation = uiState.symptomState.explanation,
                    lines = uiState.symptomState.lines,
                    primaryButtonText = uiState.symptomState.primaryButtonText,
                    secondaryButtonText = uiState.symptomState.secondaryButtonText,
                    onPrimaryClick = { viewModel.onViewSymptomDetails() },
                    onSecondaryClick = { viewModel.onEditSymptoms() }
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Card 3: Lifestyle
                SummaryCardItem(
                    iconRes = R.drawable.ic_lifestyle,
                    title = uiState.lifestyleState.title,
                    subtitle = uiState.lifestyleState.subtitle,
                    explanation = uiState.lifestyleState.explanation,
                    lines = uiState.lifestyleState.lines,
                    primaryButtonText = uiState.lifestyleState.primaryButtonText,
                    secondaryButtonText = uiState.lifestyleState.secondaryButtonText,
                    onPrimaryClick = { viewModel.onViewLifestyleDetails() },
                    onSecondaryClick = { viewModel.onEditLifestyle() }
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Card 4: Dietary preferences & Food Log
                SummaryCardItem(
                    iconRes = R.drawable.ic_leaf,
                    title = uiState.dietaryState.title,
                    subtitle = uiState.dietaryState.subtitle,
                    explanation = uiState.dietaryState.explanation,
                    lines = uiState.dietaryState.lines,
                    primaryButtonText = uiState.dietaryState.primaryButtonText,
                    secondaryButtonText = uiState.dietaryState.secondaryButtonText,
                    onPrimaryClick = { viewModel.onViewDietaryDetails() },
                    onSecondaryClick = { viewModel.onEditDietaryPreferences() }
                )

                Spacer(modifier = Modifier.height(20.dp))

                // 4. Data Use Notice Card
                SummaryDisclaimerCard()

                Spacer(modifier = Modifier.height(20.dp))

                // 5. Guidance Button (Route -> Personalized Guidance)
                Button(
                    onClick = { viewModel.onGuidanceClicked() },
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
                        Icon(
                            painter = painterResource(id = R.drawable.ic_sparkles_white),
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = uiState.guidanceButtonText,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // 5b. Symptom & Nutrition Analytics Button (Route -> SymptomNutritionAnalysis)
                OutlinedButton(
                    onClick = { viewModel.onSymptomNutritionClicked() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = CardSurface,
                        contentColor = PrimaryPurple
                    ),
                    border = BorderStroke(1.dp, PrimaryPurple)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_leaf),
                            contentDescription = null,
                            tint = PrimaryPurple,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Symptom & Nutrition Analytics",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }

        // Bottom Navigation Bar
        AppBottomNavigationBar(
            selectedTab = "Insights",
            onTabSelected = onNavigateTab,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
private fun SummaryHeader(
    onBackClick: () -> Unit,
    onNavigateHome: () -> Unit = onBackClick,
    onRefresh: () -> Unit = {}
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
                text = "YOUR RECORDS · PLAIN SUMMARY",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryPurple,
                letterSpacing = 1.sp
            )
            Text(
                text = "Data summary",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TitleDark
            )
        }

        TopBarOverflowMenu(
            screenName = "Data Summary",
            onNavigateHome = onNavigateHome,
            onRefresh = onRefresh
        )
    }
}

@Composable
private fun SummaryCardItem(
    iconRes: Int,
    title: String,
    subtitle: String,
    explanation: String,
    lines: List<String>,
    primaryButtonText: String,
    secondaryButtonText: String,
    onPrimaryClick: () -> Unit,
    onSecondaryClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(CardSurface)
            .border(1.dp, FieldBorder, RoundedCornerShape(20.dp))
            .padding(18.dp)
    ) {
        Column {
            // Header: Icon + Title + Subtitle
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(SoftPurpleBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = iconRes),
                        contentDescription = null,
                        tint = PrimaryPurple,
                        modifier = Modifier.size(22.dp)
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
                    Text(
                        text = subtitle,
                        fontSize = 12.sp,
                        color = SubtitleMuted
                    )
                }
            }

            // Explanation box (why these records matter)
            if (explanation.isNotBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SoftPurpleBg.copy(alpha = 0.5f))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.Top) {
                        Box(
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(PrimaryPurple)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = explanation,
                            fontSize = 12.sp,
                            color = SubtitleMuted,
                            lineHeight = 17.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Data lines with bullet indicators
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                lines.forEach { line ->
                    Row(
                        verticalAlignment = Alignment.Top,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "•",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryPurple,
                            modifier = Modifier.padding(end = 6.dp)
                        )
                        Text(
                            text = line,
                            fontSize = 13.sp,
                            color = TitleDark,
                            lineHeight = 18.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Two Action Buttons: Secondary (e.g. Log/Edit) + Primary (e.g. View History)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onSecondaryClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, PrimaryPurple.copy(alpha = 0.6f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = PrimaryPurple
                    )
                ) {
                    Text(
                        text = secondaryButtonText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }

                Button(
                    onClick = onPrimaryClick,
                    modifier = Modifier
                        .weight(1.3f)
                        .height(44.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryPurple,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = primaryButtonText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryDisclaimerCard() {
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
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFF3EDF7)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_lock),
                        contentDescription = null,
                        tint = PrimaryPurple,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Text(
                    text = "UNDERSTANDING YOUR CYCLE RECORDS",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryPurple,
                    letterSpacing = 1.sp
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "CycleCare AI helps you track menstrual patterns, symptoms, and lifestyle records for personal awareness and supportive care. The app provides educational recommendations and does not predict, detect, or diagnose PCOS or any medical condition.",
                fontSize = 12.sp,
                color = SubtitleMuted,
                lineHeight = 17.sp
            )
        }
    }
}

@Composable
private fun SummaryBottomNavigationBar(
    selectedTab: String,
    onTabSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(CardSurface)
            .border(1.dp, FieldBorder)
            .padding(vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SummaryBottomNavItem(
                iconRes = R.drawable.ic_home_tab,
                label = "Home",
                isSelected = selectedTab == "Home",
                onClick = { onTabSelected("Home") }
            )
            SummaryBottomNavItem(
                iconRes = R.drawable.ic_calendar,
                label = "Track",
                isSelected = selectedTab == "Track",
                onClick = { onTabSelected("Track") }
            )
            SummaryBottomNavItem(
                iconRes = R.drawable.ic_sparkles,
                label = "Insights",
                isSelected = selectedTab == "Insights",
                onClick = { onTabSelected("Insights") }
            )
            SummaryBottomNavItem(
                iconRes = R.drawable.ic_leaf,
                label = "Nutrition",
                isSelected = selectedTab == "Nutrition",
                onClick = { onTabSelected("Nutrition") }
            )
            SummaryBottomNavItem(
                iconRes = R.drawable.ic_progress_tab,
                label = "Progress",
                isSelected = selectedTab == "Progress",
                onClick = { onTabSelected("Progress") }
            )
        }
    }
}

@Composable
private fun SummaryBottomNavItem(
    iconRes: Int,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 4.dp)
    ) {
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = label,
            tint = if (isSelected) PrimaryPurple else TaglineMuted,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) PrimaryPurple else TaglineMuted
        )
    }
}
