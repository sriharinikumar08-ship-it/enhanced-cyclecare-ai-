package com.simats.enhancedcyclecareai.ui.screens.profile
import com.simats.enhancedcyclecareai.ui.theme.CardSurface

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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simats.enhancedcyclecareai.R
import com.simats.enhancedcyclecareai.data.repository.ProfileRepository
import com.simats.enhancedcyclecareai.data.session.SessionManager
import com.simats.enhancedcyclecareai.ui.components.AppBottomNavigationBar
import com.simats.enhancedcyclecareai.ui.components.TopBarOverflowMenu
import com.simats.enhancedcyclecareai.ui.theme.FieldBorder
import com.simats.enhancedcyclecareai.ui.theme.PrimaryPurple
import com.simats.enhancedcyclecareai.ui.theme.SoftGreenBg
import com.simats.enhancedcyclecareai.ui.theme.SoftPurpleBg
import com.simats.enhancedcyclecareai.ui.theme.SplashBackground
import com.simats.enhancedcyclecareai.ui.theme.SubtitleMuted
import com.simats.enhancedcyclecareai.ui.theme.TitleDark
import kotlinx.coroutines.launch

/**
 * Dedicated detailed screen displaying the logged-in user's saved dietary preferences,
 * cultural cuisine preference (Indian home-style, etc.), food allergies, and restrictions.
 */
@Composable
fun RecordedDietaryScreen(
    modifier: Modifier = Modifier,
    onNavigateBack: () -> Unit = {},
    onNavigateToEdit: () -> Unit = {},
    onNavigateTab: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    val profileRepository = remember { ProfileRepository() }

    var eatingStyle by remember { mutableStateOf("Vegetarian") }
    var preferredCuisine by remember { mutableStateOf("Indian · Home-style") }
    var foodAllergies by remember { mutableStateOf("Peanuts") }
    var foodRestrictions by remember { mutableStateOf("No eggs") }
    var dislikedFoods by remember { mutableStateOf("Mushrooms") }
    var prepTime by remember { mutableStateOf("15–30 minutes") }
    var isLoading by remember { mutableStateOf(false) }

    fun loadData() {
        try {
            val session = SessionManager.getInstance(context)
            eatingStyle = session.getEatingStyle()
            preferredCuisine = session.getPreferredMealStyle()
            foodAllergies = session.getFoodAllergies()
            foodRestrictions = session.getFoodRestrictions()
            dislikedFoods = session.getDislikedFoods()
            prepTime = session.getPrepTime()
        } catch (_: Exception) {}

        val userId = try {
            SessionManager.getInstance(context).getUserId()
        } catch (_: Exception) {
            -1
        }

        if (userId > 0) {
            scope.launch {
                isLoading = true
                val result = profileRepository.fetchProfile(userId)
                isLoading = false
                result.onSuccess { response ->
                    response.profile?.let { p ->
                        p.eatingStyle?.let { if (it.isNotBlank()) eatingStyle = it }
                        p.preferredMealStyle?.let { if (it.isNotBlank()) preferredCuisine = it }
                        p.foodAllergies?.let { if (it.isNotBlank()) foodAllergies = it }
                        p.foodRestrictions?.let { if (it.isNotBlank()) foodRestrictions = it }
                        p.dislikedFoods?.let { if (it.isNotBlank()) dislikedFoods = it }
                        p.prepTime?.let { if (it.isNotBlank()) prepTime = it }
                    }
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        loadData()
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
                .padding(horizontal = 20.dp)
                .padding(bottom = 68.dp)
                .verticalScroll(scrollState)
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            // 1. Top Header Bar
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
                        .clickable { onNavigateBack() },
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
                        text = "NUTRITION · HEALTH PROFILE",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryPurple,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "Dietary preferences",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TitleDark
                    )
                }

                TopBarOverflowMenu(
                    screenName = "Dietary Preferences",
                    onNavigateHome = onNavigateBack,
                    onRefresh = { loadData() }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 2. Info / Action Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(SoftPurpleBg)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Personalized Cuisine Profile",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PrimaryPurple
                    )
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onNavigateToEdit() }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_edit),
                        contentDescription = null,
                        tint = PrimaryPurple,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Edit Preferences",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryPurple
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = PrimaryPurple,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            // Card 1: Eating Style
            DietaryDetailCard(
                iconRes = R.drawable.ic_leaf,
                category = "DIET PATTERN",
                title = "Eating Style",
                value = eatingStyle,
                badge = "Primary Diet",
                badgeBg = SoftGreenBg,
                badgeText = Color(0xFF2E7D32),
                description = "Defines your core nutritional framework. Meal suggestions will consistently adhere to this choice."
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Card 2: Preferred Cuisine
            DietaryDetailCard(
                iconRes = R.drawable.ic_bowl,
                category = "CULTURAL MEAL STYLE",
                title = "Preferred Cuisine",
                value = preferredCuisine,
                badge = if (preferredCuisine.contains("Indian", ignoreCase = true)) "Indian Cuisine Active" else "Active",
                badgeBg = SoftPurpleBg,
                badgeText = PrimaryPurple,
                description = "AI recommendations provide practical, familiar dishes tailored to this culinary preference."
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Card 3: Food Allergies & Excluded Foods
            DietaryDetailCard(
                iconRes = R.drawable.ic_clipboard_info,
                category = "SAFETY & ALLERGENS",
                title = "Allergies & Exclusions",
                value = "Allergies: ${if (foodAllergies.isNotBlank()) foodAllergies else "None reported"}\nRestrictions: ${if (foodRestrictions.isNotBlank()) foodRestrictions else "None"}",
                badge = if (foodAllergies.isNotBlank() && !foodAllergies.equals("None", ignoreCase = true)) "Filter Active" else "No Allergens",
                badgeBg = if (foodAllergies.isNotBlank() && !foodAllergies.equals("None", ignoreCase = true)) Color(0xFFFFEBEE) else SoftGreenBg,
                badgeText = if (foodAllergies.isNotBlank() && !foodAllergies.equals("None", ignoreCase = true)) Color(0xFFC62828) else Color(0xFF2E7D32),
                description = "Ingredients flagged here are strictly excluded from meal suggestions and food alternatives."
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Card 4: Disliked Ingredients
            DietaryDetailCard(
                iconRes = R.drawable.ic_leaf,
                category = "TASTE PREFERENCES",
                title = "Disliked Ingredients",
                value = if (dislikedFoods.isNotBlank()) dislikedFoods else "None reported",
                badge = "Avoidance Filter",
                badgeBg = SoftPurpleBg,
                badgeText = PrimaryPurple,
                description = "Meals with these ingredients are deprioritized or replaced with suitable alternatives."
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Card 5: Preparation Time
            DietaryDetailCard(
                iconRes = R.drawable.ic_clock,
                category = "COOKING ROUTINE",
                title = "Meal Preparation Time",
                value = prepTime,
                badge = "Cook Time",
                badgeBg = SoftPurpleBg,
                badgeText = PrimaryPurple,
                description = "Meal recommendations prioritize recipes fitting within your available preparation window."
            )

            Spacer(modifier = Modifier.height(24.dp))
        }

        AppBottomNavigationBar(
            selectedTab = "Nutrition",
            onTabSelected = onNavigateTab,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
private fun DietaryDetailCard(
    iconRes: Int,
    category: String,
    title: String,
    value: String,
    badge: String,
    badgeBg: Color,
    badgeText: Color,
    description: String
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
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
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

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Text(
                            text = category,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryPurple,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = title,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TitleDark
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(badgeBg)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = badge,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = badgeText
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = value,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = TitleDark,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = description,
                fontSize = 12.sp,
                color = SubtitleMuted,
                lineHeight = 16.sp
            )
        }
    }
}
