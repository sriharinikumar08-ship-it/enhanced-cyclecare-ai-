package com.simats.enhancedcyclecareai.ui.screens.profile
import com.simats.enhancedcyclecareai.ui.theme.CardSurface

import android.app.DatePickerDialog
import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import java.util.Calendar
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.simats.enhancedcyclecareai.BuildConfig
import com.simats.enhancedcyclecareai.R
import com.simats.enhancedcyclecareai.ui.components.TopBarOverflowMenu
import com.simats.enhancedcyclecareai.ui.theme.BadgeBackground
import com.simats.enhancedcyclecareai.ui.theme.FieldBorder
import com.simats.enhancedcyclecareai.ui.theme.PrimaryPurple
import com.simats.enhancedcyclecareai.ui.theme.PrivacyCardBg
import com.simats.enhancedcyclecareai.ui.theme.PrivacyCardBorder
import com.simats.enhancedcyclecareai.ui.theme.SplashBackground
import com.simats.enhancedcyclecareai.ui.theme.SubtitleMuted
import com.simats.enhancedcyclecareai.ui.theme.TaglineMuted
import com.simats.enhancedcyclecareai.ui.theme.TitleDark

@Composable
fun HealthProfileScreen(
    modifier: Modifier = Modifier,
    viewModel: HealthProfileViewModel = viewModel(),
    onNavigateBack: () -> Unit = {},
    onNavigateNext: () -> Unit = {},
    onNavigateToScreenDirectory: () -> Unit = {}
) {
    val context = LocalContext.current
    val age by viewModel.age.collectAsState()
    val cycleLength by viewModel.cycleLength.collectAsState()
    val periodLength by viewModel.periodLength.collectAsState()
    val mostRecentPeriod by viewModel.mostRecentPeriod.collectAsState()
    val dietaryPreference by viewModel.dietaryPreference.collectAsState()
    val foodAllergies by viewModel.foodAllergies.collectAsState()
    val foodRestrictions by viewModel.foodRestrictions.collectAsState()
    val preferredMealStyle by viewModel.preferredMealStyle.collectAsState()
    val previousPcosDiagnosis by viewModel.previousPcosDiagnosis.collectAsState()
    val userFullName by viewModel.userFullName.collectAsState()
    val profileImageUrl by viewModel.profileImageUrl.collectAsState()
    val selectedImageFile by viewModel.selectedImageFile.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val successMessage by viewModel.successMessage.collectAsState()

    val scrollState = rememberScrollState()

    val calendar = Calendar.getInstance()
    val datePickerDialog = DatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
            val formattedDate = String.format("%02d %s %d", dayOfMonth, getMonthShortName(month), year)
            viewModel.onMostRecentPeriodChange(formattedDate)
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val file = copyUriToTempFile(context, it)
            if (file != null) {
                viewModel.onImageSelected(file)
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.loadUserProfile(context)
        viewModel.uiEvent.collect { event ->
            when (event) {
                is HealthProfileUiEvent.NavigateToNextStep -> onNavigateNext()
                is HealthProfileUiEvent.NavigateBack -> onNavigateBack()
                is HealthProfileUiEvent.ShowMessage -> {}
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
                .padding(bottom = 20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp)
                    .verticalScroll(scrollState),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(12.dp))

                // 1. Header Bar
                HealthProfileHeader(
                    onBackClick = { viewModel.onBackClicked() },
                    onNavigateToScreenDirectory = onNavigateToScreenDirectory
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 2. Progress Bar
                LinearProgressIndicator(
                    progress = { 0.5f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = PrimaryPurple,
                    trackColor = BadgeBackground
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 3. Subtitle Description
                Text(
                    text = "Just enough context to make tracking and meal ideas more relevant to you.",
                    fontSize = 14.sp,
                    color = SubtitleMuted,
                    lineHeight = 20.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Profile Photo / Avatar Section
                ProfilePhotoSection(
                    userFullName = userFullName,
                    hasImage = profileImageUrl != null || selectedImageFile != null,
                    profileImageUrl = profileImageUrl,
                    selectedImageFile = selectedImageFile,
                    selectedFileName = selectedImageFile?.name,
                    onPickPhotoClick = {
                        if (!isLoading) {
                            imagePickerLauncher.launch("image/*")
                        }
                    }
                )

                Spacer(modifier = Modifier.height(20.dp))

                // 4. Age Text Field (Free typing under 55)
                ProfileTextField(
                    label = "Age",
                    value = age,
                    onValueChange = viewModel::onAgeChange,
                    placeholder = "e.g. 24 years",
                    keyboardType = KeyboardType.Text
                )

                Spacer(modifier = Modifier.height(20.dp))

                // 5. Your Typical Cycle Section
                Text(
                    text = "Your typical cycle",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TitleDark
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        ProfileTextField(
                            label = "Cycle length",
                            value = cycleLength,
                            onValueChange = viewModel::onCycleLengthChange,
                            placeholder = "e.g. 32 days"
                        )
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        ProfileTextField(
                            label = "Period length",
                            value = periodLength,
                            onValueChange = viewModel::onPeriodLengthChange,
                            placeholder = "e.g. 5 days"
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Most recent period started (with working DatePickerDialog)
                ProfileTextField(
                    label = "Most recent period started",
                    value = mostRecentPeriod,
                    onValueChange = viewModel::onMostRecentPeriodChange,
                    placeholder = "e.g. 05 Oct 2026",
                    trailingIconRes = R.drawable.ic_calendar,
                    onTrailingIconClick = { datePickerDialog.show() },
                    readOnly = true,
                    onClick = { datePickerDialog.show() }
                )

                Spacer(modifier = Modifier.height(20.dp))

                // 6. Dietary Preference Section (Vegetarian, Non-vegetarian, Vegan all working)
                Text(
                    text = "Dietary preference",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = TitleDark
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val dietaryOptions = listOf("Vegetarian", "Non-vegetarian", "Vegan")
                    dietaryOptions.forEach { option ->
                        val isSelected = option == dietaryPreference
                        DietaryChip(
                            label = option,
                            isSelected = isSelected,
                            onClick = { viewModel.onDietaryPreferenceChange(option) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // 7. Food Allergies (Free typing)
                ProfileTextField(
                    label = "Food allergies",
                    value = foodAllergies,
                    onValueChange = viewModel::onFoodAllergiesChange,
                    placeholder = "e.g. Peanuts, Gluten",
                    helperText = "We'll flag this when suggesting meals."
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 8. Food Restrictions (Free typing)
                ProfileTextField(
                    label = "Food restrictions",
                    value = foodRestrictions,
                    onValueChange = viewModel::onFoodRestrictionsChange,
                    placeholder = "e.g. No eggs, Low sodium"
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 9. Preferred Meal Style / Cuisine (Free typing)
                ProfileTextField(
                    label = "Preferred meal style / cuisine",
                    value = preferredMealStyle,
                    onValueChange = viewModel::onPreferredMealStyleChange,
                    placeholder = "e.g. Indian · Home-style · Quick meals"
                )

                Spacer(modifier = Modifier.height(20.dp))

                // 10. Previous PCOS Diagnosis (Optional)
                PreviousPcosDiagnosisSection(
                    selectedOption = previousPcosDiagnosis,
                    onOptionSelected = viewModel::onPreviousPcosDiagnosisChange
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Feedback Messages
                if (!errorMessage.isNullOrBlank()) {
                    Text(
                        text = errorMessage!!,
                        fontSize = 13.sp,
                        color = Color(0xFFD32F2F),
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                    )
                }
                if (!successMessage.isNullOrBlank()) {
                    Text(
                        text = successMessage!!,
                        fontSize = 13.sp,
                        color = Color(0xFF2E7D32),
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                    )
                }

                // 10. Notice Card
                ProfileNoticeCard()

                Spacer(modifier = Modifier.height(20.dp))

                // 11. Save & Continue Button
                Button(
                    onClick = { viewModel.onSaveAndContinueClicked(context) },
                    enabled = !isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryPurple,
                        contentColor = Color.White
                    )
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Saving...",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "Save & Continue",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                painter = painterResource(id = R.drawable.ic_arrow_right),
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

private fun getMonthShortName(month: Int): String {
    val months = arrayOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
    return if (month in 0..11) months[month] else "Oct"
}

private fun copyUriToTempFile(context: Context, uri: Uri): File? {
    return try {
        val inputStream = context.contentResolver.openInputStream(uri)
        val tempFile = File.createTempFile("profile_", ".jpg", context.cacheDir)
        inputStream?.use { input ->
            tempFile.outputStream().use { output ->
                input.copyTo(output)
            }
        }
        tempFile
    } catch (_: Exception) {
        null
    }
}

@Composable
private fun ProfileTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String = "",
    trailingIconRes: Int? = null,
    onTrailingIconClick: (() -> Unit)? = null,
    helperText: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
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
            modifier = Modifier
                .fillMaxWidth()
                .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
        ) {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.fillMaxWidth(),
                enabled = !readOnly,
                placeholder = { Text(text = placeholder, fontSize = 14.sp, color = TaglineMuted) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = CardSurface,
                    unfocusedContainerColor = CardSurface,
                    focusedBorderColor = PrimaryPurple,
                    unfocusedBorderColor = FieldBorder,
                    focusedTextColor = TitleDark,
                    unfocusedTextColor = TitleDark,
                    disabledTextColor = TitleDark,
                    disabledBorderColor = FieldBorder,
                    disabledContainerColor = CardSurface
                ),
                trailingIcon = if (trailingIconRes != null) {
                    {
                        IconButton(onClick = { onTrailingIconClick?.invoke() }) {
                            Icon(
                                painter = painterResource(id = trailingIconRes),
                                contentDescription = null,
                                tint = SubtitleMuted,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                } else null,
                keyboardOptions = KeyboardOptions(keyboardType = keyboardType)
            )
        }

        if (helperText != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = helperText,
                fontSize = 12.sp,
                color = SubtitleMuted
            )
        }
    }
}

@Composable
private fun ProfilePhotoSection(
    userFullName: String,
    hasImage: Boolean,
    profileImageUrl: String?,
    selectedImageFile: File?,
    selectedFileName: String?,
    onPickPhotoClick: () -> Unit
) {
    val imageBitmap = remember(selectedImageFile, profileImageUrl) {
        val fileToLoad = selectedImageFile ?: profileImageUrl?.let { File(it) }
        if (fileToLoad != null && fileToLoad.exists()) {
            try {
                BitmapFactory.decodeFile(fileToLoad.absolutePath)?.asImageBitmap()
            } catch (_: Exception) {
                null
            }
        } else null
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CardSurface)
            .border(1.dp, FieldBorder, RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Start
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(BadgeBackground)
                        .border(1.dp, PrimaryPurple.copy(alpha = 0.3f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (imageBitmap != null) {
                        Image(
                            bitmap = imageBitmap,
                            contentDescription = "Profile Photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_person),
                            contentDescription = "Profile Photo",
                            tint = PrimaryPurple,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = if (userFullName.isNotBlank()) userFullName else "Profile Photo",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TitleDark
                    )
                    Text(
                        text = when {
                            selectedFileName != null -> "Selected: $selectedFileName"
                            hasImage -> "Photo uploaded"
                            else -> "Add a photo (JPG, PNG, WebP)"
                        },
                        fontSize = 12.sp,
                        color = if (selectedFileName != null) PrimaryPurple else SubtitleMuted
                    )
                }
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(BadgeBackground)
                    .border(1.dp, PrimaryPurple.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                    .clickable { onPickPhotoClick() }
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text(
                    text = if (hasImage) "Change" else "Upload",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PrimaryPurple
                )
            }
        }
    }
}

@Composable
private fun HealthProfileHeader(
    onBackClick: () -> Unit,
    onNavigateToScreenDirectory: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Back Button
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

        // Tag & Title
        Column(
            horizontalAlignment = Alignment.Start,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp)
        ) {
            Text(
                text = "MAKE IT PERSONAL · STEP 1 OF 2",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryPurple,
                letterSpacing = 1.sp
            )
            Text(
                text = "Health & dietary profile",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TitleDark
            )
        }

        // Right Options Button
        TopBarOverflowMenu(
            screenName = "Health Profile",
            onNavigateHome = onBackClick,
            onNavigateToScreenDirectory = onNavigateToScreenDirectory
        )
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
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isSelected) {
            Icon(
                painter = painterResource(id = R.drawable.ic_check),
                contentDescription = null,
                tint = PrimaryPurple,
                modifier = Modifier.size(16.dp)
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
private fun PreviousPcosDiagnosisSection(
    selectedOption: String?,
    onOptionSelected: (String) -> Unit
) {
    val options = listOf(
        "Yes, diagnosed by a healthcare professional.",
        "No, I have not been diagnosed.",
        "I'm unsure.",
        "Prefer not to disclose."
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Previous PCOS Diagnosis (Optional)",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = TitleDark
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Have you ever been diagnosed with PCOS by a healthcare professional?",
            fontSize = 14.sp,
            color = TitleDark,
            lineHeight = 20.sp
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Explanation & Medical Guardrail Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(BadgeBackground)
                .border(1.dp, FieldBorder, RoundedCornerShape(10.dp))
                .padding(12.dp)
        ) {
            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_clipboard_info),
                    contentDescription = null,
                    tint = PrimaryPurple,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "This voluntary field refers strictly to a clinical diagnosis made by a licensed healthcare professional. It is completely optional and never auto-assigned by AI. Selecting 'No' does not prevent you from logging symptoms, tracking cycle patterns, or receiving cycle-supportive nutrition.",
                    fontSize = 12.sp,
                    color = TitleDark,
                    lineHeight = 17.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            options.forEach { option ->
                // Support legacy option matching so previously stored values reflect accurately
                val isSelected = option == selectedOption ||
                        (option.startsWith("No") && selectedOption?.startsWith("No") == true) ||
                        (option.startsWith("Yes") && selectedOption?.startsWith("Yes") == true)
                val bgColor = if (isSelected) BadgeBackground else CardSurface
                val borderColor = if (isSelected) PrimaryPurple else FieldBorder
                val textColor = if (isSelected) TitleDark else SubtitleMuted

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(bgColor)
                        .border(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = borderColor,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable { onOptionSelected(option) }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .border(
                                width = 1.5.dp,
                                color = if (isSelected) PrimaryPurple else SubtitleMuted.copy(alpha = 0.5f),
                                shape = CircleShape
                            )
                            .background(CardSurface),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(PrimaryPurple)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        text = option,
                        fontSize = 13.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        color = textColor,
                        lineHeight = 18.sp,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "This information is optional and is not used as a clinical diagnosis. CycleCare AI analyzes recorded cycle and symptom patterns separately.",
            fontSize = 12.sp,
            color = SubtitleMuted,
            lineHeight = 16.sp
        )
    }
}

@Composable
private fun ProfileNoticeCard() {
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
            Spacer(modifier = Modifier.width(12.dp))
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
fun HealthProfileScreenPreview() {
    HealthProfileScreen()
}
