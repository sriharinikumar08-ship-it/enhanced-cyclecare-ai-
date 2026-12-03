package com.simats.enhancedcyclecareai.ui.screens.tracking.symptoms
import com.simats.enhancedcyclecareai.ui.theme.ElevatedCardSurface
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.simats.enhancedcyclecareai.R
import com.simats.enhancedcyclecareai.data.model.SymptomRecord
import com.simats.enhancedcyclecareai.ui.components.AppBottomNavigationBar
import com.simats.enhancedcyclecareai.ui.theme.BadgeBackground
import com.simats.enhancedcyclecareai.ui.theme.FieldBorder
import com.simats.enhancedcyclecareai.ui.theme.PrimaryPurple
import com.simats.enhancedcyclecareai.ui.theme.PrivacyCardBg
import com.simats.enhancedcyclecareai.ui.theme.PrivacyCardBorder
import com.simats.enhancedcyclecareai.ui.theme.SplashBackground
import com.simats.enhancedcyclecareai.ui.theme.SubtitleMuted
import com.simats.enhancedcyclecareai.ui.theme.TitleDark
import kotlinx.coroutines.launch

data class SymptomOption(
    val name: String,
    val iconRes: Int
)

@Composable
fun SymptomTrackingScreen(
    modifier: Modifier = Modifier,
    viewModel: SymptomTrackingViewModel = viewModel(),
    onNavigateBack: () -> Unit = {},
    onNavigateTab: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val dateText by viewModel.dateText.collectAsState()
    val selectedSymptoms by viewModel.selectedSymptoms.collectAsState()
    val symptomEntries by viewModel.symptomEntries.collectAsState()
    val selectedTab by viewModel.selectedTab.collectAsState()

    val symptomHistory by viewModel.symptomHistory.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val isSaving by viewModel.isSaving.collectAsState()
    val deletingSymptomId by viewModel.deletingSymptomId.collectAsState()

    // Dialog states
    var symptomToDelete by remember { mutableStateOf<SymptomRecord?>(null) }
    var showEditDialog by remember { mutableStateOf(false) }
    var showDeleteAllDialog by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()

    LaunchedEffect(Unit) {
        viewModel.loadSymptomHistory(context)
    }

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is SymptomTrackingUiEvent.NavigateBack -> onNavigateBack()
                is SymptomTrackingUiEvent.ShowToast -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }
                is SymptomTrackingUiEvent.ScrollToTop -> {
                    coroutineScope.launch {
                        scrollState.animateScrollTo(0)
                    }
                }
                is SymptomTrackingUiEvent.ScrollToHistory -> {
                    coroutineScope.launch {
                        scrollState.animateScrollTo(scrollState.maxValue)
                    }
                }
            }
        }
    }

    val symptomList = listOf(
        SymptomOption("Cramps", R.drawable.ic_cramps),
        SymptomOption("Headache", R.drawable.ic_headache),
        SymptomOption("Fatigue", R.drawable.ic_fatigue),
        SymptomOption("Mood Changes", R.drawable.ic_mood),
        SymptomOption("Bloating", R.drawable.ic_symptoms),
        SymptomOption("Breast Tenderness", R.drawable.ic_symptoms),
        SymptomOption("Nausea", R.drawable.ic_mood),
        SymptomOption("Other Symptoms", R.drawable.ic_plus)
    )

    fun getIconForSymptom(name: String): Int {
        return symptomList.firstOrNull { it.name.equals(name, ignoreCase = true) }?.iconRes ?: R.drawable.ic_plus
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

                // 1. Top Header Bar with functional three-dot overflow menu
                SymptomHeader(
                    onBackClick = {
                        viewModel.onBackClicked()
                    },
                    onMenuHistoryClick = {
                        viewModel.loadSymptomHistory(context)
                        coroutineScope.launch {
                            scrollState.animateScrollTo(scrollState.maxValue)
                        }
                    },
                    onMenuEditClick = {
                        if (symptomHistory.isEmpty()) {
                            Toast.makeText(context, "No saved records found to edit. Log a symptom first.", Toast.LENGTH_SHORT).show()
                        } else {
                            showEditDialog = true
                        }
                    },
                    onMenuDeleteClick = {
                        if (symptomHistory.isEmpty()) {
                            Toast.makeText(context, "No saved records to delete.", Toast.LENGTH_SHORT).show()
                        } else {
                            showDeleteAllDialog = true
                        }
                    },
                    onMenuHelpClick = {
                        showHelpDialog = true
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 2. Subtitle
                Text(
                    text = "How did you feel? Select what you noticed, even if it seems small.",
                    fontSize = 14.sp,
                    color = SubtitleMuted,
                    lineHeight = 20.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 3. Date Selector Field
                SymptomInputField(
                    label = "Date",
                    value = dateText,
                    onValueChange = viewModel::onDateChange,
                    trailingIconRes = R.drawable.ic_calendar
                )

                Spacer(modifier = Modifier.height(20.dp))

                // 4. Symptoms Grid (2 columns)
                Text(
                    text = "Common Symptoms",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = TitleDark
                )

                Spacer(modifier = Modifier.height(8.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (i in symptomList.indices step 2) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val item1 = symptomList[i]
                            val isSelected1 = selectedSymptoms.contains(item1.name)

                            SymptomCardItem(
                                name = item1.name,
                                iconRes = item1.iconRes,
                                isSelected = isSelected1,
                                modifier = Modifier.weight(1f),
                                onClick = { viewModel.toggleSymptom(item1.name) }
                            )

                            if (i + 1 < symptomList.size) {
                                val item2 = symptomList[i + 1]
                                val isSelected2 = selectedSymptoms.contains(item2.name)

                                SymptomCardItem(
                                    name = item2.name,
                                    iconRes = item2.iconRes,
                                    isSelected = isSelected2,
                                    modifier = Modifier.weight(1f),
                                    onClick = { viewModel.toggleSymptom(item2.name) }
                                )
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // 5. Individual Symptom Detail Cards (One distinct section for EACH selected symptom)
                if (selectedSymptoms.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(CardSurface)
                            .border(1.dp, FieldBorder, RoundedCornerShape(16.dp))
                            .padding(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No symptoms selected yet. Tap one or more symptoms above to log individual details.",
                            fontSize = 13.sp,
                            color = SubtitleMuted,
                            textAlign = TextAlign.Center,
                            lineHeight = 18.sp
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Individual Symptom Details (${selectedSymptoms.size})",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TitleDark
                        )
                        Text(
                            text = "Independent severity & notes",
                            fontSize = 11.sp,
                            color = SubtitleMuted
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    for (symptom in selectedSymptoms) {
                        val entry = symptomEntries[symptom] ?: IndividualSymptomState(symptom)
                        IndividualSymptomCard(
                            symptomName = symptom,
                            iconRes = getIconForSymptom(symptom),
                            severityLevel = entry.severityLevel,
                            categoryLabel = viewModel.getSeverityCategory(entry.severityLevel),
                            durationText = entry.durationText,
                            notesText = entry.notesText,
                            onSeverityChange = { newSev -> viewModel.onSymptomSeverityChange(symptom, newSev) },
                            onDurationChange = { newDur -> viewModel.onSymptomDurationChange(symptom, newDur) },
                            onNotesChange = { newNotes -> viewModel.onSymptomNotesChange(symptom, newNotes) },
                            onRemove = { viewModel.toggleSymptom(symptom) }
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 6. Medical Disclaimer Card
                SymptomDisclaimerCard()

                Spacer(modifier = Modifier.height(20.dp))

                // 7. Save Symptoms Button
                Button(
                    onClick = {
                        viewModel.onSaveSymptoms(context)
                    },
                    enabled = !isSaving && selectedSymptoms.isNotEmpty(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryPurple,
                        contentColor = Color.White,
                        disabledContainerColor = PrimaryPurple.copy(alpha = 0.5f)
                    )
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_check),
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            val buttonText = when (selectedSymptoms.size) {
                                0 -> "Select Symptoms to Save"
                                1 -> "Save 1 Symptom Record"
                                else -> "Save ${selectedSymptoms.size} Symptom Records"
                            }
                            Text(
                                text = buttonText,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // 8. Symptom History Section
                SymptomHistorySection(
                    history = symptomHistory,
                    isLoading = isLoading,
                    deletingId = deletingSymptomId,
                    onRefresh = { viewModel.loadSymptomHistory(context) },
                    onEditClick = { record ->
                        viewModel.loadSavedRecordForEditing(record)
                    },
                    onDeleteClick = { record ->
                        symptomToDelete = record
                    }
                )

                Spacer(modifier = Modifier.height(24.dp))
            }
        }

        // 9. Bottom Navigation Bar
        AppBottomNavigationBar(
            selectedTab = "Track",
            onTabSelected = onNavigateTab,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }

    // Dialog: Delete Single Symptom Confirmation
    if (symptomToDelete != null) {
        AlertDialog(
            onDismissRequest = { symptomToDelete = null },
            title = {
                Text(
                    text = "Delete Symptom Entry",
                    fontWeight = FontWeight.Bold,
                    color = TitleDark
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to remove the record for \"${symptomToDelete?.symptomName}\" logged on ${symptomToDelete?.symptomDate}?",
                    color = SubtitleMuted,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val toDelete = symptomToDelete
                        symptomToDelete = null
                        if (toDelete != null) {
                            viewModel.deleteSymptom(context, toDelete.id)
                        }
                    }
                ) {
                    Text("Delete", color = Color(0xFFD32F2F), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { symptomToDelete = null }) {
                    Text("Cancel", color = SubtitleMuted)
                }
            },
            containerColor = CardSurface,
            shape = RoundedCornerShape(16.dp)
        )
    }

    // Dialog: Delete All Symptoms Confirmation
    if (showDeleteAllDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteAllDialog = false },
            title = {
                Text(
                    text = "Delete All Saved Symptoms?",
                    fontWeight = FontWeight.Bold,
                    color = TitleDark
                )
            },
            text = {
                Text(
                    text = "This will permanently remove all ${symptomHistory.size} saved symptom entries from your account. This action cannot be undone.",
                    color = SubtitleMuted,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteAllDialog = false
                        viewModel.deleteAllSymptoms(context)
                    }
                ) {
                    Text("Delete All", color = Color(0xFFD32F2F), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAllDialog = false }) {
                    Text("Cancel", color = SubtitleMuted)
                }
            },
            containerColor = CardSurface,
            shape = RoundedCornerShape(16.dp)
        )
    }

    // Dialog: Edit Saved Records Selector
    if (showEditDialog) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_edit),
                        contentDescription = null,
                        tint = PrimaryPurple,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Edit Saved Records",
                        fontWeight = FontWeight.Bold,
                        color = TitleDark,
                        fontSize = 18.sp
                    )
                }
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Tap any recorded symptom to load its details into the editor:",
                        color = SubtitleMuted,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    LazyColumn(modifier = Modifier.height(280.dp)) {
                        items(symptomHistory) { item ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(ElevatedCardSurface)
                                    .border(1.dp, FieldBorder, RoundedCornerShape(10.dp))
                                    .clickable {
                                        showEditDialog = false
                                        viewModel.loadSavedRecordForEditing(item)
                                    }
                                    .padding(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.symptomName,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = TitleDark
                                        )
                                        Text(
                                            text = "${item.symptomDate} · ${item.severity}",
                                            fontSize = 12.sp,
                                            color = PrimaryPurple
                                        )
                                        if (!item.notes.isNullOrBlank()) {
                                            Text(
                                                text = item.notes,
                                                fontSize = 11.sp,
                                                color = SubtitleMuted,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_edit),
                                        contentDescription = "Edit",
                                        tint = PrimaryPurple,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text("Close", color = PrimaryPurple, fontWeight = FontWeight.SemiBold)
                }
            },
            containerColor = CardSurface,
            shape = RoundedCornerShape(16.dp)
        )
    }

    // Dialog: Help / How to Track Guide
    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_info),
                        contentDescription = null,
                        tint = PrimaryPurple,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Symptom Tracking Guide",
                        fontWeight = FontWeight.Bold,
                        color = TitleDark,
                        fontSize = 18.sp
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                ) {
                    HelpSectionItem(
                        title = "1. Multiple Independent Symptoms",
                        body = "You can log multiple symptoms on the same date (e.g. Fatigue, Cramps, Headache). Each selected symptom gets its own severity slider, duration, and clinical notes."
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    HelpSectionItem(
                        title = "2. Severity Scale (1–10)",
                        body = "• 1–3 Mild: Noticeable but does not disrupt daily tasks.\n• 4–6 Moderate: Discomfort that affects productivity.\n• 7–10 Severe: Pain or fatigue requiring rest or relief."
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    HelpSectionItem(
                        title = "3. Duration & Trigger Notes",
                        body = "Specify hours (e.g. 'About 2 hours') and contextual notes (e.g. 'After lunch', 'Worse during morning'). This helps CycleCare AI provide more relevant symptom insights."
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    HelpSectionItem(
                        title = "4. Clinical Notice",
                        body = "CycleCare AI is an educational tracking companion. If you experience severe, persistent, or worsening pain, please consult your healthcare provider."
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showHelpDialog = false }) {
                    Text("Got it", color = PrimaryPurple, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = CardSurface,
            shape = RoundedCornerShape(16.dp)
        )
    }
}

@Composable
private fun HelpSectionItem(title: String, body: String) {
    Column {
        Text(text = title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = PrimaryPurple)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = body, fontSize = 12.sp, color = TitleDark, lineHeight = 16.sp)
    }
}

@Composable
private fun SymptomHeader(
    onBackClick: () -> Unit,
    onMenuHistoryClick: () -> Unit,
    onMenuEditClick: () -> Unit,
    onMenuDeleteClick: () -> Unit,
    onMenuHelpClick: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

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
                text = "TRACK · CHECK IN",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryPurple,
                letterSpacing = 1.sp
            )
            Text(
                text = "Symptom tracking",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TitleDark
            )
        }

        // Functional Three-Dot Overflow Menu
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, FieldBorder, RoundedCornerShape(12.dp))
                .clickable { menuExpanded = true },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_more),
                contentDescription = "Options",
                tint = TitleDark,
                modifier = Modifier.size(20.dp)
            )

            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false },
                modifier = Modifier.background(CardSurface)
            ) {
                DropdownMenuItem(
                    text = { Text("Symptom History", fontSize = 14.sp, color = TitleDark) },
                    leadingIcon = {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_calendar),
                            contentDescription = null,
                            tint = PrimaryPurple,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    onClick = {
                        menuExpanded = false
                        onMenuHistoryClick()
                    }
                )
                DropdownMenuItem(
                    text = { Text("Edit Saved Records", fontSize = 14.sp, color = TitleDark) },
                    leadingIcon = {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_edit),
                            contentDescription = null,
                            tint = PrimaryPurple,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    onClick = {
                        menuExpanded = false
                        onMenuEditClick()
                    }
                )
                DropdownMenuItem(
                    text = { Text("Delete Saved Records", fontSize = 14.sp, color = Color(0xFFD32F2F)) },
                    leadingIcon = {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_trash),
                            contentDescription = null,
                            tint = Color(0xFFD32F2F),
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    onClick = {
                        menuExpanded = false
                        onMenuDeleteClick()
                    }
                )
                DropdownMenuItem(
                    text = { Text("Help & Guidance", fontSize = 14.sp, color = TitleDark) },
                    leadingIcon = {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_info),
                            contentDescription = null,
                            tint = PrimaryPurple,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    onClick = {
                        menuExpanded = false
                        onMenuHelpClick()
                    }
                )
            }
        }
    }
}

@Composable
private fun SymptomCardItem(
    name: String,
    iconRes: Int,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val bgColor = if (isSelected) BadgeBackground else CardSurface
    val borderColor = if (isSelected) PrimaryPurple else FieldBorder
    val textColor = if (isSelected) PrimaryPurple else TitleDark

    Box(
        modifier = modifier
            .height(56.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(id = iconRes),
                    contentDescription = name,
                    tint = if (isSelected) PrimaryPurple else SubtitleMuted,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = name,
                    fontSize = 13.sp,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                    color = textColor
                )
            }

            if (isSelected) {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(PrimaryPurple),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_check),
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }
    }
}

/**
 * Individual input card dedicated to a single selected symptom.
 * Contains independent severity slider, duration field, and clinical notes.
 */
@Composable
private fun IndividualSymptomCard(
    symptomName: String,
    iconRes: Int,
    severityLevel: Float,
    categoryLabel: String,
    durationText: String,
    notesText: String,
    onSeverityChange: (Float) -> Unit,
    onDurationChange: (String) -> Unit,
    onNotesChange: (String) -> Unit,
    onRemove: () -> Unit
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
            // Header Row: Symptom icon, name, severity badge, and removal button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(BadgeBackground),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = iconRes),
                            contentDescription = symptomName,
                            tint = PrimaryPurple,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = symptomName,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TitleDark
                        )
                        Text(
                            text = "${severityLevel.toInt()} / 10 · $categoryLabel",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = PrimaryPurple
                        )
                    }
                }

                IconButton(
                    onClick = onRemove,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_trash),
                        contentDescription = "Remove $symptomName",
                        tint = SubtitleMuted,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Severity Slider Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Severity",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = TitleDark
                )
                Text(
                    text = "${severityLevel.toInt()} / 10 · $categoryLabel",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryPurple
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Slider(
                value = severityLevel,
                onValueChange = onSeverityChange,
                valueRange = 1f..10f,
                colors = SliderDefaults.colors(
                    thumbColor = PrimaryPurple,
                    activeTrackColor = PrimaryPurple,
                    inactiveTrackColor = PrivacyCardBorder
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "1 · Mild", fontSize = 11.sp, color = SubtitleMuted)
                Text(text = "5 · Moderate", fontSize = 11.sp, color = SubtitleMuted)
                Text(text = "10 · Severe", fontSize = 11.sp, color = SubtitleMuted)
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Individual Duration Input
            Text(
                text = "Duration",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = TitleDark
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = durationText,
                onValueChange = onDurationChange,
                placeholder = { Text("e.g., About 2 hours, intermittent", fontSize = 13.sp, color = SubtitleMuted) },
                modifier = Modifier.fillMaxWidth(),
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
                trailingIcon = {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_clock),
                        contentDescription = null,
                        tint = SubtitleMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Individual Notes Input
            Text(
                text = "Notes for $symptomName · optional",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = TitleDark
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = notesText,
                onValueChange = onNotesChange,
                placeholder = { Text("Specific details, triggers or relief for $symptomName...", fontSize = 13.sp, color = SubtitleMuted) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(82.dp),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = CardSurface,
                    unfocusedContainerColor = CardSurface,
                    focusedBorderColor = PrimaryPurple,
                    unfocusedBorderColor = FieldBorder,
                    focusedTextColor = TitleDark,
                    unfocusedTextColor = TitleDark
                )
            )
        }
    }
}

@Composable
private fun SymptomInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    trailingIconRes: Int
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
            trailingIcon = {
                Icon(
                    painter = painterResource(id = trailingIconRes),
                    contentDescription = null,
                    tint = SubtitleMuted,
                    modifier = Modifier.size(20.dp)
                )
            }
        )
    }
}

@Composable
private fun SymptomDisclaimerCard() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(PrivacyCardBg)
            .border(BorderStroke(1.dp, PrivacyCardBorder), RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_clipboard_info),
                contentDescription = null,
                tint = PrimaryPurple,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "Tracking multiple symptoms daily helps detect patterns. This information is confidential and used only for your personal health analysis.",
                fontSize = 12.sp,
                color = SubtitleMuted,
                lineHeight = 17.sp
            )
        }
    }
}

@Composable
private fun SymptomHistorySection(
    history: List<SymptomRecord>,
    isLoading: Boolean,
    deletingId: Int?,
    onRefresh: () -> Unit,
    onEditClick: (SymptomRecord) -> Unit,
    onDeleteClick: (SymptomRecord) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Recorded Symptoms (${history.size})",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TitleDark
            )

            IconButton(onClick = onRefresh, modifier = Modifier.size(32.dp)) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_refresh),
                    contentDescription = "Refresh history",
                    tint = PrimaryPurple,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (isLoading && history.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = PrimaryPurple,
                    modifier = Modifier.size(28.dp),
                    strokeWidth = 2.dp
                )
            }
        } else if (history.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(CardSurface)
                    .border(1.dp, FieldBorder, RoundedCornerShape(14.dp))
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No symptoms recorded yet. Select symptoms above to start tracking.",
                    fontSize = 13.sp,
                    color = SubtitleMuted,
                    lineHeight = 18.sp
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                for (item in history) {
                    SymptomHistoryCard(
                        record = item,
                        isDeleting = deletingId == item.id,
                        onEditClick = { onEditClick(item) },
                        onDeleteClick = { onDeleteClick(item) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SymptomHistoryCard(
    record: SymptomRecord,
    isDeleting: Boolean,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(CardSurface)
            .border(1.dp, FieldBorder, RoundedCornerShape(14.dp))
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = record.symptomName,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TitleDark
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(BadgeBackground)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = record.severity,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = PrimaryPurple
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Logged: ${record.symptomDate}",
                    fontSize = 12.sp,
                    color = SubtitleMuted
                )

                if (!record.notes.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = record.notes,
                        fontSize = 12.sp,
                        color = TitleDark,
                        lineHeight = 16.sp
                    )
                }
            }

            if (isDeleting) {
                CircularProgressIndicator(
                    color = PrimaryPurple,
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onEditClick,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_edit),
                            contentDescription = "Edit record",
                            tint = PrimaryPurple,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onDeleteClick,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_trash),
                            contentDescription = "Delete record",
                            tint = SubtitleMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SymptomBottomNavigationBar(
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
            SymptomNavItem(
                label = "Home",
                iconRes = R.drawable.ic_home_tab,
                isSelected = selectedTab == "Home",
                onClick = { onTabSelected("Home") }
            )
            SymptomNavItem(
                label = "Track",
                iconRes = R.drawable.ic_calendar,
                isSelected = selectedTab == "Track",
                onClick = { onTabSelected("Track") }
            )
            SymptomNavItem(
                label = "Insights",
                iconRes = R.drawable.ic_sparkles,
                isSelected = selectedTab == "Insights",
                onClick = { onTabSelected("Insights") }
            )
            SymptomNavItem(
                label = "Progress",
                iconRes = R.drawable.ic_progress_tab,
                isSelected = selectedTab == "Progress",
                onClick = { onTabSelected("Progress") }
            )
        }
    }
}

@Composable
private fun SymptomNavItem(
    label: String,
    iconRes: Int,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = label,
            tint = if (isSelected) PrimaryPurple else SubtitleMuted,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (isSelected) PrimaryPurple else SubtitleMuted
        )
    }
}
