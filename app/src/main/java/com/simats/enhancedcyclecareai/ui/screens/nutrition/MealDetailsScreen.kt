package com.simats.enhancedcyclecareai.ui.screens.nutrition
import com.simats.enhancedcyclecareai.ui.theme.PrivacyCardBg
import com.simats.enhancedcyclecareai.ui.theme.SoftPurpleBg
import com.simats.enhancedcyclecareai.ui.theme.ElevatedCardSurface
import com.simats.enhancedcyclecareai.ui.theme.CardSurface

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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.simats.enhancedcyclecareai.R
import com.simats.enhancedcyclecareai.domain.nutrition.CuisineMealCatalog
import com.simats.enhancedcyclecareai.ui.components.AppBottomNavigationBar
import com.simats.enhancedcyclecareai.ui.components.TopBarOverflowMenu
import com.simats.enhancedcyclecareai.ui.theme.BadgeBackground
import com.simats.enhancedcyclecareai.ui.theme.FieldBorder
import com.simats.enhancedcyclecareai.ui.theme.PrimaryPurple
import com.simats.enhancedcyclecareai.ui.theme.PrimaryPurpleDark
import com.simats.enhancedcyclecareai.ui.theme.SplashBackground
import com.simats.enhancedcyclecareai.ui.theme.SubtitleMuted
import com.simats.enhancedcyclecareai.ui.theme.TitleDark

private val TextDarkPurple: Color get() = PrimaryPurpleDark

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MealDetailsScreen(
    modifier: Modifier = Modifier,
    viewModel: MealDetailsViewModel = viewModel(),
    onNavigateBack: () -> Unit = {},
    onNavigateReplaceMeal: () -> Unit = {},
    onNavigateToMealFeedback: () -> Unit = {},
    onNavigateToAiAssistant: () -> Unit = {},
    onNavigateTab: (String) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    LaunchedEffect(Unit) {
        viewModel.loadMealDetails(context)
        viewModel.uiEvent.collect { event ->
            when (event) {
                is MealDetailsUiEvent.NavigateBack -> onNavigateBack()
                is MealDetailsUiEvent.AddToMealLog -> onNavigateBack()
                is MealDetailsUiEvent.ReplaceMeal -> onNavigateReplaceMeal()
                is MealDetailsUiEvent.NavigateToAiAssistant -> onNavigateToAiAssistant()
                is MealDetailsUiEvent.ShowToast -> Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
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
                RecipeHeader(
                    subtitle = uiState.subtitle,
                    title = uiState.title,
                    onBackClick = { viewModel.onBackClicked() }
                )

                if (uiState.isBilingualAvailable) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(18.dp))
                                .background(CardSurface)
                                .border(1.dp, FieldBorder, RoundedCornerShape(18.dp))
                                .padding(3.dp)
                        ) {
                            listOf("both" to "EN + தமிழ்", "en" to "English", "ta" to "தமிழ்").forEach { (code, label) ->
                                val selected = uiState.selectedLanguage == code
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (selected) PrimaryPurple else Color.Transparent)
                                        .clickable { viewModel.setLanguage(code) }
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = label,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) Color.White else PrimaryPurple
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 2. Hero Meal Card with Real Dish Photograph, Recipe Guide & Save Toggle
                HeroMealCard(
                    title = uiState.mealTitle,
                    canonicalTitle = uiState.canonicalTitle,
                    secondaryTitle = uiState.secondaryTitle,
                    description = uiState.description,
                    secondaryDescription = uiState.secondaryDescription,
                    foodImageRes = uiState.foodImageRes,
                    tags = uiState.tags,
                    prepTime = uiState.prepTime,
                    cookTime = uiState.cookTime,
                    totalTime = uiState.totalTime,
                    servings = uiState.servings,
                    isFavorite = uiState.isFavorite,
                    isTamil = uiState.selectedLanguage == "ta",
                    onToggleFavorite = { viewModel.toggleFavoriteRecipe() }
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 3. One Satisfying Serving Nutrition Metrics Card
                NutritionMetricsCard(
                    kcal = uiState.kcal,
                    protein = uiState.protein,
                    fiber = uiState.fiber,
                    servingNote = uiState.servingNote
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 4. Ingredients Section with Small Visual Icons
                IngredientsSectionCard(
                    subtitle = uiState.ingredientsSubtitle,
                    ingredients = uiState.structuredIngredients,
                    bilingualIngredients = uiState.bilingualIngredients,
                    selectedLanguage = uiState.selectedLanguage
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 5. Step-by-Step Preparation Section (Together on Same Screen)
                StepByStepPreparationCard(
                    steps = uiState.preparationSteps,
                    selectedLanguage = uiState.selectedLanguage,
                    isBilingual = uiState.isBilingualAvailable
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 6. Personalized Substitutions & Food Safety Card
                SubstitutionsSafetyCard(
                    title = uiState.substitutionTitle,
                    substitutionText = uiState.substitutionText,
                    safetyFooter = uiState.substitutionFooter
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 7. Ask AI Recipe Assistant Section
                AskAiRecipeAssistantCard(
                    mealTitle = uiState.mealTitle,
                    quickQuestions = uiState.quickAiQuestions,
                    currentAnswer = uiState.currentAiAnswer,
                    customInput = uiState.customAiInput,
                    isThinking = uiState.isAiThinking,
                    onQuestionClick = { q -> viewModel.onAskAiQuestion(q) },
                    onCustomInputChange = { text -> viewModel.onCustomInputChanged(text) },
                    onSendCustomQuestion = {
                        if (uiState.customAiInput.isNotBlank()) {
                            viewModel.onAskAiQuestion(uiState.customAiInput)
                        }
                    },
                    onOpenFullChat = { viewModel.onOpenFullAiChatClicked() }
                )

                Spacer(modifier = Modifier.height(20.dp))

                // 8. Action Buttons
                Button(
                    onClick = { viewModel.onAddToMealLogClicked() },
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
                            painter = painterResource(id = R.drawable.ic_plus),
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Add to Meal Log",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = { viewModel.onReplaceMealClicked() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = CardSurface,
                        contentColor = TextDarkPurple
                    ),
                    border = androidx.compose.foundation.BorderStroke(1.dp, FieldBorder)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_refresh),
                            contentDescription = null,
                            tint = PrimaryPurple,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "View Suitable Alternatives",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextDarkPurple
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = { viewModel.onBackClicked() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = ElevatedCardSurface,
                        contentColor = PrimaryPurple
                    ),
                    border = androidx.compose.foundation.BorderStroke(1.dp, FieldBorder)
                ) {
                    Text(
                        text = if (uiState.selectedLanguage == "ta") "உணவுத் திட்டத்திற்குத் திரும்பு" else "Return to Meal Plan",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PrimaryPurple
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 9. Footer Disclaimer
                Text(
                    text = uiState.footerDisclaimer,
                    fontSize = 11.sp,
                    color = SubtitleMuted,
                    lineHeight = 16.sp,
                    modifier = Modifier.fillMaxWidth()
                )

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

@Composable
private fun RecipeHeader(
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
            screenName = "Recipe & Preparation",
            onNavigateHome = onBackClick
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HeroMealCard(
    title: String,
    canonicalTitle: String = title,
    secondaryTitle: String = "",
    description: String,
    secondaryDescription: String = "",
    foodImageRes: Int,
    tags: List<String>,
    prepTime: String,
    cookTime: String,
    totalTime: String,
    servings: String,
    isFavorite: Boolean = false,
    isTamil: Boolean = false,
    onToggleFavorite: () -> Unit = {}
) {
    val asset = com.simats.enhancedcyclecareai.domain.media.MediaCatalog.forMeal(canonicalTitle)
        .let { if (foodImageRes != 0) it.copy(photoRes = foodImageRes) else it }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(CardSurface)
            .border(1.dp, FieldBorder, RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        Column {
            // Large Realistic Dish Photo + Recipe Video Guide Link + Attribution
            com.simats.enhancedcyclecareai.ui.components.VerifiedVideoDemonstrationCard(
                asset = asset,
                title = title,
                isTamil = isTamil,
                autoPlay = false
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDarkPurple,
                        lineHeight = 24.sp
                    )
                    if (secondaryTitle.isNotBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = secondaryTitle,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = PrimaryPurple
                        )
                    } else {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Everyday Nourishment",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = PrimaryPurple
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isFavorite) PrimaryPurple else SoftPurpleBg)
                        .border(1.dp, PrimaryPurple.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                        .clickable { onToggleFavorite() }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (isFavorite) {
                            if (isTamil) "★ சேமித்தது" else "★ Saved"
                        } else {
                            if (isTamil) "☆ சேமி" else "☆ Save Recipe"
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isFavorite) Color.White else PrimaryPurple
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = description,
                fontSize = 13.sp,
                color = TitleDark,
                lineHeight = 19.sp
            )
            if (secondaryDescription.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = secondaryDescription,
                    fontSize = 12.sp,
                    color = PrimaryPurple,
                    lineHeight = 18.sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Tags
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                tags.forEach { tag ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(BadgeBackground)
                            .padding(horizontal = 9.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = tag,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = PrimaryPurple
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = FieldBorder, thickness = 0.5.dp)
            Spacer(modifier = Modifier.height(12.dp))

            // Timing & Serving Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TimeBadgeItem(label = "Prep Time", value = prepTime)
                TimeBadgeItem(label = "Cook Time", value = cookTime)
                TimeBadgeItem(label = "Total Time", value = totalTime)
                TimeBadgeItem(label = "Portion", value = servings)
            }
        }
    }
}

@Composable
private fun TimeBadgeItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            fontSize = 10.sp,
            color = SubtitleMuted,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = TextDarkPurple
        )
    }
}

@Composable
private fun NutritionMetricsCard(
    kcal: String,
    protein: String,
    fiber: String,
    servingNote: String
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
                text = "One Satisfying Serving",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = TextDarkPurple
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MetricColumn(value = kcal, label = "kcal energy")
                MetricColumn(value = protein, label = "plant protein")
                MetricColumn(value = fiber, label = "dietary fiber")
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = servingNote,
                fontSize = 11.sp,
                color = SubtitleMuted,
                lineHeight = 15.sp
            )
        }
    }
}

@Composable
private fun MetricColumn(value: String, label: String) {
    Column(horizontalAlignment = Alignment.Start) {
        Text(
            text = value,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = TextDarkPurple
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            color = SubtitleMuted
        )
    }
}

@Composable
private fun IngredientsSectionCard(
    subtitle: String,
    ingredients: List<CuisineMealCatalog.StructuredIngredient>,
    bilingualIngredients: List<BilingualIngredient> = emptyList(),
    selectedLanguage: String = "en"
) {
    val showBoth = selectedLanguage == "both" && bilingualIngredients.isNotEmpty()
    val isTaOnly = selectedLanguage == "ta"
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
                Text(
                    text = when {
                        isTaOnly -> "தேவையான பொருட்கள்"
                        showBoth -> "Ingredients · தேவையான பொருட்கள்"
                        else -> "Ingredients"
                    },
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDarkPurple
                )
                Text(
                    text = "${if (showBoth) bilingualIngredients.size else ingredients.size} items",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PrimaryPurple
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = SubtitleMuted
            )
            Spacer(modifier = Modifier.height(14.dp))

            if (showBoth) {
                bilingualIngredients.forEachIndexed { index, ing ->
                    if (index > 0) {
                        Spacer(modifier = Modifier.height(8.dp))
                        HorizontalDivider(color = PrivacyCardBg, thickness = 0.5.dp)
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFFF5EEFD)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = ing.iconRes),
                                contentDescription = ing.nameEn,
                                modifier = Modifier.size(22.dp),
                                tint = Color.Unspecified
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${ing.nameEn}${if (ing.quantityEn.isNotBlank()) " · ${ing.quantityEn}" else ""}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextDarkPurple,
                                lineHeight = 18.sp
                            )
                            Text(
                                text = "${ing.nameTa}${if (ing.quantityTa.isNotBlank()) " · ${ing.quantityTa}" else ""}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = PrimaryPurple,
                                lineHeight = 17.sp
                            )
                        }
                    }
                }
            } else {
                ingredients.forEachIndexed { index, ing ->
                    if (index > 0) {
                        Spacer(modifier = Modifier.height(8.dp))
                        HorizontalDivider(color = PrivacyCardBg, thickness = 0.5.dp)
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFFF5EEFD)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = ing.iconRes),
                                contentDescription = ing.name,
                                modifier = Modifier.size(22.dp),
                                tint = Color.Unspecified
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = ing.name,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextDarkPurple,
                                lineHeight = 18.sp
                            )
                            if (ing.quantity.isNotBlank()) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = ing.quantity,
                                    fontSize = 11.sp,
                                    color = SubtitleMuted
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StepByStepPreparationCard(
    steps: List<PreparationStep>,
    selectedLanguage: String = "en",
    isBilingual: Boolean = false
) {
    val isTaOnly = selectedLanguage == "ta"
    val showBoth = isBilingual && selectedLanguage == "both"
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
                text = when {
                    isTaOnly -> "செய்முறை (படிப்படியாக)"
                    showBoth -> "Preparation Method · செய்முறை"
                    else -> "Step-by-Step Preparation"
                },
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TextDarkPurple
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = when {
                    isTaOnly -> "வீட்டில் எளிமையாகச் சமைக்கும் முறை"
                    showBoth -> "Step-by-step home cooking method in English & தமிழ்"
                    else -> "Simple sequence tailored for beginners"
                },
                fontSize = 11.sp,
                color = SubtitleMuted
            )
            Spacer(modifier = Modifier.height(14.dp))

            steps.forEachIndexed { index, step ->
                if (index > 0) {
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = PrivacyCardBg, thickness = 0.5.dp)
                    Spacer(modifier = Modifier.height(12.dp))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(PrimaryPurple),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${step.stepNumber}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = step.title,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextDarkPurple
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = step.description,
                            fontSize = 12.sp,
                            color = TitleDark,
                            lineHeight = 18.sp
                        )
                            if (step.titleTa.isNotBlank() || step.descriptionTa.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFFF9F6FE))
                                    .padding(8.dp)
                            ) {
                                Column {
                                    if (step.titleTa.isNotBlank()) {
                                        Text(
                                            text = step.titleTa,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = PrimaryPurple
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                    }
                                    if (step.descriptionTa.isNotBlank()) {
                                        Text(
                                            text = step.descriptionTa,
                                            fontSize = 12.sp,
                                            color = TitleDark,
                                            lineHeight = 18.sp
                                        )
                                    }
                                }
                            }
                        }

                        if (step.stepPhotoRes != 0) {
                            Spacer(modifier = Modifier.height(8.dp))
                            com.simats.enhancedcyclecareai.ui.components.RealisticMediaImage(
                                photoRes = step.stepPhotoRes,
                                contentDescription = step.title,
                                cornerRadius = 10.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(120.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SubstitutionsSafetyCard(
    title: String,
    substitutionText: String,
    safetyFooter: String
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFFF5F3FF))
            .border(1.dp, Color(0xFFE4DDF7), RoundedCornerShape(18.dp))
            .padding(16.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_check_circle),
                    contentDescription = null,
                    tint = PrimaryPurple,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDarkPurple
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = substitutionText,
                fontSize = 12.sp,
                color = TitleDark,
                lineHeight = 18.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = safetyFooter,
                fontSize = 11.sp,
                color = SubtitleMuted,
                lineHeight = 15.sp
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AskAiRecipeAssistantCard(
    mealTitle: String,
    quickQuestions: List<String>,
    currentAnswer: RecipeAiAnswer?,
    customInput: String,
    isThinking: Boolean,
    onQuestionClick: (String) -> Unit,
    onCustomInputChange: (String) -> Unit,
    onSendCustomQuestion: () -> Unit,
    onOpenFullChat: () -> Unit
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
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(SoftPurpleBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_sparkles),
                            contentDescription = null,
                            tint = PrimaryPurple,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Ask AI Recipe Assistant",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextDarkPurple
                        )
                        Text(
                            text = "Contextual help for $mealTitle",
                            fontSize = 11.sp,
                            color = SubtitleMuted
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Quick Questions FlowRow
            Text(
                text = "Quick questions:",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = SubtitleMuted
            )
            Spacer(modifier = Modifier.height(6.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                quickQuestions.forEach { q ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(PrivacyCardBg)
                            .border(1.dp, Color(0xFFE2D9F3), RoundedCornerShape(16.dp))
                            .clickable { onQuestionClick(q) }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = q,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextDarkPurple
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Custom Question Input Field
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = customInput,
                    onValueChange = onCustomInputChange,
                    placeholder = {
                        Text("Ask about this recipe...", fontSize = 12.sp, color = SubtitleMuted)
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextDarkPurple,
                        unfocusedTextColor = TextDarkPurple,
                        focusedContainerColor = Color(0xFFFAFAFD),
                        unfocusedContainerColor = Color(0xFFFAFAFD),
                        focusedBorderColor = PrimaryPurple,
                        unfocusedBorderColor = FieldBorder
                    ),
                    textStyle = TextStyle(fontSize = 12.sp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.width(8.dp))

                Button(
                    onClick = onSendCustomQuestion,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryPurple,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("Ask", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            // AI Answer Response Bubble
            if (isThinking) {
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SoftPurpleBg)
                        .padding(12.dp)
                ) {
                    Text(
                        text = "CycleCare AI is reviewing recipe details...",
                        fontSize = 12.sp,
                        color = PrimaryPurple,
                        fontWeight = FontWeight.Medium
                    )
                }
            } else if (currentAnswer != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFFF7F3FC))
                        .border(1.dp, SoftPurpleBg, RoundedCornerShape(14.dp))
                        .padding(12.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_sparkles),
                                contentDescription = null,
                                tint = PrimaryPurple,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = currentAnswer.question,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextDarkPurple
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = currentAnswer.answer,
                            fontSize = 12.sp,
                            color = TitleDark,
                            lineHeight = 18.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = onOpenFullChat,
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, PrimaryPurple),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color(0xFFF9F6FE),
                    contentColor = PrimaryPurple
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_sparkles),
                    contentDescription = null,
                    tint = PrimaryPurple,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Ask CycleCare AI about this recipe",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryPurple
                )
            }
        }
    }
}
