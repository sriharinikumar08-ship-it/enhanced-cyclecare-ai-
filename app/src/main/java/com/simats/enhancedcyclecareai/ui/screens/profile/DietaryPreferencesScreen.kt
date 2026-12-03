package com.simats.enhancedcyclecareai.ui.screens.profile
import com.simats.enhancedcyclecareai.ui.theme.CardSurface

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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.simats.enhancedcyclecareai.R
import com.simats.enhancedcyclecareai.ui.components.TopBarOverflowMenu
import com.simats.enhancedcyclecareai.ui.theme.BadgeBackground
import com.simats.enhancedcyclecareai.ui.theme.FieldBorder
import com.simats.enhancedcyclecareai.ui.theme.PrimaryPurple
import com.simats.enhancedcyclecareai.ui.theme.PrivacyCardBg
import com.simats.enhancedcyclecareai.ui.theme.PrivacyCardBorder
import com.simats.enhancedcyclecareai.ui.theme.SoftPinkBg
import com.simats.enhancedcyclecareai.ui.theme.SplashBackground
import com.simats.enhancedcyclecareai.ui.theme.SubtitleMuted
import com.simats.enhancedcyclecareai.ui.theme.TaglineMuted
import com.simats.enhancedcyclecareai.ui.theme.TitleDark

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DietaryPreferencesScreen(
    modifier: Modifier = Modifier,
    viewModel: DietaryPreferencesViewModel = viewModel(),
    onNavigateBack: () -> Unit = {},
    onNavigateHome: () -> Unit = {},
    onNavigateTab: (String) -> Unit = {}
) {
    val eatingStyle by viewModel.eatingStyle.collectAsState()
    val foodAllergies by viewModel.foodAllergies.collectAsState()
    val dislikedFoods by viewModel.dislikedFoods.collectAsState()
    val restrictions by viewModel.restrictions.collectAsState()
    val preferredCuisine by viewModel.preferredCuisine.collectAsState()
    val selectedPreferences by viewModel.selectedPreferences.collectAsState()
    val prepTime by viewModel.prepTime.collectAsState()
    val previousPcosDiagnosis by viewModel.previousPcosDiagnosis.collectAsState()
    val selectedTab by viewModel.selectedTab.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.loadPreferences(context)
        viewModel.uiEvent.collect { event ->
            when (event) {
                is DietaryPreferencesUiEvent.NavigateBack -> onNavigateBack()
                is DietaryPreferencesUiEvent.NavigateToHome -> onNavigateHome()
                is DietaryPreferencesUiEvent.ShowToast -> {
                    android.widget.Toast.makeText(context, event.message, android.widget.Toast.LENGTH_SHORT).show()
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
                DietaryHeader(
                    onBackClick = {
                        viewModel.onBackClicked()
                    },
                    onNavigateHome = onNavigateHome
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 2. Subtitle
                Text(
                    text = "Good food guidance should fit your plate, your preferences, and your day.",
                    fontSize = 14.sp,
                    color = SubtitleMuted,
                    lineHeight = 20.sp
                )

                Spacer(modifier = Modifier.height(20.dp))

                // 3. How do you prefer to eat? (Vegetarian, Non-vegetarian, Vegan)
                Text(
                    text = "How do you prefer to eat?",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = TitleDark
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val eatingOptions = listOf("Vegetarian", "Non-vegetarian", "Vegan")
                    eatingOptions.forEach { option ->
                        val isSelected = option == eatingStyle
                        DietaryChip(
                            label = option,
                            isSelected = isSelected,
                            onClick = { viewModel.onEatingStyleChange(option) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // 4. Food allergies Text Field (Free typing)
                DietaryTextField(
                    label = "Food allergies",
                    value = foodAllergies,
                    onValueChange = viewModel::onFoodAllergiesChange,
                    placeholder = "e.g. Peanuts, Gluten"
                )

                Spacer(modifier = Modifier.height(20.dp))

                // 5. Disliked foods Text Field (Free typing)
                DietaryTextField(
                    label = "Disliked foods",
                    value = dislikedFoods,
                    onValueChange = viewModel::onDislikedFoodsChange,
                    placeholder = "e.g. Mushrooms, Eggplant"
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 6. Restrictions Text Field (Free typing)
                DietaryTextField(
                    label = "Restrictions",
                    value = restrictions,
                    onValueChange = viewModel::onRestrictionsChange,
                    placeholder = "e.g. No eggs, Low sodium"
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 7. Preferred cuisine Text Field (Free typing)
                DietaryTextField(
                    label = "Preferred cuisine",
                    value = preferredCuisine,
                    onValueChange = viewModel::onPreferredCuisineChange,
                    placeholder = "e.g. Indian · Home-style"
                )

                Spacer(modifier = Modifier.height(20.dp))

                // 8. What works for you? Section (Multi-select all 5 types)
                Text(
                    text = "What works for you?",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = TitleDark
                )

                Spacer(modifier = Modifier.height(8.dp))

                val preferenceOptions = listOf("Quick meals", "Budget-friendly", "Batch cooking", "Mild spice", "High variety")
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    preferenceOptions.forEach { pref ->
                        val isSelected = selectedPreferences.contains(pref)
                        DietaryChip(
                            label = pref,
                            isSelected = isSelected,
                            onClick = { viewModel.togglePreference(pref) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // 9. Typical preparation time Dropdown
                DietaryDropdownField(
                    label = "Typical preparation time",
                    selectedOption = prepTime,
                    options = listOf("Under 15 minutes", "15–30 minutes", "30–45 minutes", "45+ minutes"),
                    onOptionSelected = viewModel::onPrepTimeChange,
                    trailingIconRes = R.drawable.ic_clock
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Menstrual Health Scenario Context Card
                val diagnosisDisplay = when {
                    previousPcosDiagnosis?.contains("Yes", ignoreCase = true) == true -> "Diagnosed PCOS Support Active"
                    previousPcosDiagnosis?.contains("unsure", ignoreCase = true) == true -> "Unsure / Under Clinical Investigation"
                    previousPcosDiagnosis?.contains("prefer not to disclose", ignoreCase = true) == true -> "Diagnosis Undisclosed (General Adaptive)"
                    previousPcosDiagnosis?.contains("No", ignoreCase = true) == true -> "No Confirmed PCOS Diagnosis"
                    else -> null
                }
                if (diagnosisDisplay != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(SoftPinkBg)
                            .border(BorderStroke(1.dp, FieldBorder), RoundedCornerShape(14.dp))
                            .padding(14.dp)
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_clipboard_info),
                                    contentDescription = null,
                                    tint = PrimaryPurple,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Menstrual Health Context",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TitleDark
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Profile Status: $diagnosisDisplay. AI nutrition recommendations also incorporate your recorded cycle variations and recurring symptoms to provide tailored support.",
                                fontSize = 12.sp,
                                color = SubtitleMuted,
                                lineHeight = 16.sp
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // 10. Notice Card
                DietaryNoticeCard()

                Spacer(modifier = Modifier.height(20.dp))

                // 11. Action Buttons
                Button(
                    onClick = {
                        viewModel.onSavePreferences(context)
                    },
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
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Save & Continue",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun DietaryHeader(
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
                text = "MAKE IT PERSONAL · STEP 2 OF 2",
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
            onNavigateHome = onNavigateHome
        )
    }
}

@Composable
private fun DietaryTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String = ""
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = TitleDark
        )

        Spacer(modifier = Modifier.height(6.dp))

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(text = placeholder, fontSize = 14.sp, color = TaglineMuted) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = CardSurface,
                unfocusedContainerColor = CardSurface,
                focusedBorderColor = PrimaryPurple,
                unfocusedBorderColor = FieldBorder,
                focusedTextColor = TitleDark,
                unfocusedTextColor = TitleDark
            ),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
        )
    }
}

@Composable
private fun DietaryDropdownField(
    label: String,
    selectedOption: String,
    options: List<String>,
    onOptionSelected: (String) -> Unit,
    trailingIconRes: Int = R.drawable.ic_chevron_down
) {
    var expanded by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = TitleDark
        )

        Spacer(modifier = Modifier.height(6.dp))

        Box(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(CardSurface)
                    .border(1.dp, FieldBorder, RoundedCornerShape(12.dp))
                    .clickable { expanded = true }
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = selectedOption,
                    fontSize = 14.sp,
                    color = TitleDark
                )
                Icon(
                    painter = painterResource(id = trailingIconRes),
                    contentDescription = null,
                    tint = SubtitleMuted,
                    modifier = Modifier.size(20.dp)
                )
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.background(CardSurface)
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(text = option, color = TitleDark) },
                        onClick = {
                            onOptionSelected(option)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun DietaryChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val bgColor = if (isSelected) BadgeBackground else CardSurface
    val borderColor = if (isSelected) PrimaryPurple else FieldBorder
    val textColor = if (isSelected) PrimaryPurple else SubtitleMuted

    Row(
        modifier = Modifier
            .clickable { onClick() }
            .clip(CircleShape)
            .background(bgColor)
            .border(1.dp, borderColor, CircleShape)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isSelected) {
            Icon(
                painter = painterResource(id = R.drawable.ic_check),
                contentDescription = null,
                tint = PrimaryPurple,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
            color = textColor
        )
    }
}

@Composable
private fun AllergiesCard(
    allergies: Set<String>,
    onToggleAllergy: (String) -> Unit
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
                text = "Food allergies",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = TitleDark
            )
            Spacer(modifier = Modifier.height(10.dp))
            val commonAllergies = listOf("Peanuts", "Dairy", "Gluten", "Soy", "Shellfish")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                commonAllergies.forEach { allergy ->
                    val isSelected = allergies.contains(allergy)
                    DietaryChip(
                        label = allergy,
                        isSelected = isSelected,
                        onClick = { onToggleAllergy(allergy) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Peanuts will be excluded from suggestions. Always check labels and cross-contact information.",
                fontSize = 12.sp,
                color = SubtitleMuted,
                lineHeight = 17.sp
            )
        }
    }
}

@Composable
private fun DietaryNoticeCard() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(PrivacyCardBg)
            .border(BorderStroke(1.dp, PrivacyCardBorder), RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_clipboard_info),
                contentDescription = "Notice",
                tint = PrimaryPurple,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "These details support personalized tracking. Skip anything you're unsure about and edit it later.",
                fontSize = 12.sp,
                color = PrimaryPurple,
                lineHeight = 17.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DietaryPreferencesScreenPreview() {
    DietaryPreferencesScreen()
}
