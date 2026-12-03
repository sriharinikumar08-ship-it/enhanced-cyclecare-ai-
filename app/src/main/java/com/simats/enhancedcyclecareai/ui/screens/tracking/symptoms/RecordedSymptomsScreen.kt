package com.simats.enhancedcyclecareai.ui.screens.tracking.symptoms
import com.simats.enhancedcyclecareai.ui.theme.ElevatedCardSurface
import com.simats.enhancedcyclecareai.ui.theme.CardSurface

import android.app.DatePickerDialog
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simats.enhancedcyclecareai.R
import com.simats.enhancedcyclecareai.data.model.SymptomRecord
import com.simats.enhancedcyclecareai.data.repository.SymptomRepository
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
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * Dedicated detailed screen displaying the logged-in user's actual recorded symptoms.
 * Includes:
 * - Date filtering (All, Past 7 Days, Past 30 Days, Specific Date picker)
 * - Summary metrics banner (Total entries, Unique symptoms count, Top symptom)
 * - Add past symptom dialog with calendar date picker, severity slider, and notes
 * - Delete symptom with confirmation AlertDialog via SymptomRepository
 * - Clean empty states and full purple theme adherence
 */
@Composable
fun RecordedSymptomsScreen(
    modifier: Modifier = Modifier,
    onNavigateBack: () -> Unit = {},
    onNavigateToEdit: () -> Unit = {},
    onNavigateTab: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val symptomRepository = remember { SymptomRepository() }

    var symptoms by remember { mutableStateOf<List<SymptomRecord>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    var selectedFilter by remember { mutableStateOf("All") }
    var specificDateFilter by remember { mutableStateOf<String?>(null) }

    // Dialog states
    var symptomToDelete by remember { mutableStateOf<SymptomRecord?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    val userId = remember {
        try {
            SessionManager.getInstance(context).getUserId()
        } catch (_: Exception) {
            -1
        }
    }

    fun loadData() {
        scope.launch {
            isLoading = true
            errorMessage = null

            if (userId <= 0) {
                isLoading = false
                errorMessage = "Please log in to view your recorded symptoms."
                return@launch
            }

            val result = symptomRepository.getSymptomHistory(userId)
            isLoading = false
            result.onSuccess { list ->
                symptoms = list
            }.onFailure { err ->
                errorMessage = err.message ?: "Failed to load symptom records."
            }
        }
    }

    LaunchedEffect(Unit) {
        loadData()
    }

    // Filtered list
    val filteredSymptoms = remember(symptoms, selectedFilter, specificDateFilter) {
        val now = System.currentTimeMillis()
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH)
        val altDateFormat = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH)

        symptoms.filter { item ->
            val itemDate = try {
                dateFormat.parse(item.symptomDate) ?: altDateFormat.parse(item.symptomDate)
            } catch (_: Exception) {
                null
            }

            if (specificDateFilter != null) {
                val filterFmt = try {
                    altDateFormat.parse(specificDateFilter!!)?.let { dateFormat.format(it) }
                } catch (_: Exception) {
                    null
                }
                item.symptomDate == specificDateFilter || (filterFmt != null && item.symptomDate == filterFmt)
            } else {
                when (selectedFilter) {
                    "Past 7 Days" -> {
                        if (itemDate != null) {
                            val diffDays = TimeUnit.MILLISECONDS.toDays(now - itemDate.time)
                            diffDays in 0..7
                        } else true
                    }
                    "Past 30 Days" -> {
                        if (itemDate != null) {
                            val diffDays = TimeUnit.MILLISECONDS.toDays(now - itemDate.time)
                            diffDays in 0..30
                        } else true
                    }
                    else -> true
                }
            }
        }
    }

    // Summary calculations
    val totalCount = symptoms.size
    val uniqueCount = symptoms.map { it.symptomName }.distinct().size
    val topSymptom = if (symptoms.isNotEmpty()) {
        symptoms.groupBy { it.symptomName }.maxByOrNull { it.value.size }?.key ?: "--"
    } else "--"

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
                        text = "SYMPTOMS · DETAILED HISTORY",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryPurple,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "Recorded symptoms",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TitleDark
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(SoftPurpleBg)
                            .clickable { showAddDialog = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_plus),
                            contentDescription = "Add symptom",
                            tint = PrimaryPurple,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    TopBarOverflowMenu(
                        screenName = "Recorded Symptoms",
                        onNavigateHome = onNavigateBack,
                        onRefresh = { loadData() }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 2. Summary Overview Card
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
                            text = "Symptom Patterns",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TitleDark
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(SoftPurpleBg)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "$totalCount total record${if (totalCount == 1) "" else "s"}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryPurple
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        SymptomMetricTile(
                            label = "Total Entries",
                            value = totalCount.toString(),
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        SymptomMetricTile(
                            label = "Distinct Types",
                            value = uniqueCount.toString(),
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        SymptomMetricTile(
                            label = "Top Recurring",
                            value = topSymptom.take(10) + if (topSymptom.length > 10) "…" else "",
                            modifier = Modifier.weight(1.2f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 3. Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf("All", "Past 7 Days", "Past 30 Days").forEach { opt ->
                    val isSelected = selectedFilter == opt && specificDateFilter == null
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (isSelected) PrimaryPurple else CardSurface)
                            .border(1.dp, if (isSelected) PrimaryPurple else FieldBorder, RoundedCornerShape(20.dp))
                            .clickable {
                                selectedFilter = opt
                                specificDateFilter = null
                            }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = opt,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) Color.White else TitleDark
                        )
                    }
                }

                // Date Picker Chip
                val hasSpecificDate = specificDateFilter != null
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (hasSpecificDate) PrimaryPurple else CardSurface)
                        .border(1.dp, if (hasSpecificDate) PrimaryPurple else FieldBorder, RoundedCornerShape(20.dp))
                        .clickable {
                            val cal = Calendar.getInstance()
                            DatePickerDialog(
                                context,
                                { _, y, m, d ->
                                    val picked = Calendar.getInstance().apply { set(y, m, d) }
                                    specificDateFilter = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH).format(picked.time)
                                    selectedFilter = "Date"
                                },
                                cal.get(Calendar.YEAR),
                                cal.get(Calendar.MONTH),
                                cal.get(Calendar.DAY_OF_MONTH)
                            ).show()
                        }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_calendar),
                            contentDescription = null,
                            tint = if (hasSpecificDate) Color.White else PrimaryPurple,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = specificDateFilter ?: "Pick Date",
                            fontSize = 12.sp,
                            fontWeight = if (hasSpecificDate) FontWeight.Bold else FontWeight.Medium,
                            color = if (hasSpecificDate) Color.White else TitleDark
                        )
                        if (hasSpecificDate) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "✕",
                                fontSize = 11.sp,
                                color = Color.White,
                                modifier = Modifier.clickable {
                                    specificDateFilter = null
                                    selectedFilter = "All"
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 4. Content List
            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = PrimaryPurple,
                        modifier = Modifier.size(36.dp)
                    )
                }
            } else if (errorMessage != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(CardSurface)
                        .border(1.dp, FieldBorder, RoundedCornerShape(18.dp))
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = errorMessage ?: "Error loading records.",
                            fontSize = 14.sp,
                            color = TitleDark,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { loadData() },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)
                        ) {
                            Text("Retry")
                        }
                    }
                }
            } else if (filteredSymptoms.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(CardSurface)
                        .border(1.dp, FieldBorder, RoundedCornerShape(18.dp))
                        .padding(24.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(SoftPurpleBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_symptoms),
                                contentDescription = null,
                                tint = PrimaryPurple,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = if (symptoms.isEmpty()) "No symptoms recorded yet" else "No symptoms for this filter",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TitleDark
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (symptoms.isEmpty())
                                "Logging symptoms like cramps, headache, bloating, or mood changes helps CycleCare AI detect patterns and support your cycle phases."
                            else
                                "Try choosing 'All' or a different date to see your logged symptom records.",
                            fontSize = 13.sp,
                            color = SubtitleMuted,
                            textAlign = TextAlign.Center,
                            lineHeight = 18.sp
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Button(
                            onClick = {
                                if (symptoms.isEmpty()) showAddDialog = true
                                else {
                                    selectedFilter = "All"
                                    specificDateFilter = null
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)
                        ) {
                            Text(if (symptoms.isEmpty()) "Log Past or Today's Symptom" else "Clear Filter")
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredSymptoms) { item ->
                        SymptomDetailCard(
                            item = item,
                            onDelete = { symptomToDelete = item }
                        )
                    }
                    item {
                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
        }

        AppBottomNavigationBar(
            selectedTab = "Track",
            onTabSelected = onNavigateTab,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }

    // ── Delete Confirmation Dialog ─────────────────────────────────────
    if (symptomToDelete != null) {
        val deleting = symptomToDelete!!
        AlertDialog(
            onDismissRequest = { symptomToDelete = null },
            title = {
                Text(
                    text = "Delete Symptom Entry?",
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = TitleDark
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to delete '${deleting.symptomName}' recorded on ${deleting.symptomDate}? This action cannot be undone.",
                    fontSize = 14.sp,
                    color = SubtitleMuted
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        scope.launch {
                            val res = symptomRepository.deleteSymptom(deleting.id, userId)
                            res.onSuccess {
                                Toast.makeText(context, "Symptom deleted successfully", Toast.LENGTH_SHORT).show()
                                symptomToDelete = null
                                loadData()
                            }.onFailure { err ->
                                Toast.makeText(context, err.message ?: "Failed to delete symptom", Toast.LENGTH_SHORT).show()
                                symptomToDelete = null
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828))
                ) {
                    Text("Delete", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { symptomToDelete = null }) {
                    Text("Cancel", color = SubtitleMuted)
                }
            },
            shape = RoundedCornerShape(16.dp),
            containerColor = CardSurface
        )
    }

    // ── Add Past / Today Symptom Dialog ─────────────────────────────────
    if (showAddDialog) {
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).format(Date())
        AddSymptomDialog(
            initialDate = todayStr,
            onDismiss = { showAddDialog = false },
            onSave = { name, severity, date, notes ->
                scope.launch {
                    val res = symptomRepository.addSymptom(
                        userId = userId,
                        symptomName = name,
                        severity = severity,
                        symptomDate = date,
                        notes = notes.ifBlank { null }
                    )
                    res.onSuccess {
                        Toast.makeText(context, "Symptom recorded successfully", Toast.LENGTH_SHORT).show()
                        showAddDialog = false
                        loadData()
                    }.onFailure { err ->
                        Toast.makeText(context, err.message ?: "Failed to save symptom", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        )
    }
}

@Composable
private fun SymptomMetricTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(SplashBackground)
            .padding(vertical = 10.dp, horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = value,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryPurple,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = SubtitleMuted,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun SymptomDetailCard(
    item: SymptomRecord,
    onDelete: () -> Unit
) {
    val severityNumber = item.severity.filter { it.isDigit() }.toIntOrNull() ?: 5
    val severityBadgeColor = when {
        severityNumber <= 3 || item.severity.contains("Mild", ignoreCase = true) -> SoftGreenBg
        severityNumber <= 6 || item.severity.contains("Moderate", ignoreCase = true) -> SoftPurpleBg
        else -> Color(0xFFFFEBEE)
    }
    val severityTextColor = when {
        severityNumber <= 3 || item.severity.contains("Mild", ignoreCase = true) -> Color(0xFF2E7D32)
        severityNumber <= 6 || item.severity.contains("Moderate", ignoreCase = true) -> PrimaryPurple
        else -> Color(0xFFC62828)
    }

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
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(SoftPurpleBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_symptoms),
                            contentDescription = null,
                            tint = PrimaryPurple,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Text(
                            text = item.symptomName,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TitleDark
                        )
                        Text(
                            text = item.symptomDate,
                            fontSize = 12.sp,
                            color = SubtitleMuted
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(severityBadgeColor)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = item.severity,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = severityTextColor
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_trash),
                            contentDescription = "Delete symptom",
                            tint = Color(0xFFC62828),
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }

            if (!item.notes.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(ElevatedCardSurface)
                        .border(1.dp, FieldBorder, RoundedCornerShape(10.dp))
                        .padding(10.dp)
                ) {
                    Text(
                        text = item.notes,
                        fontSize = 12.sp,
                        color = TitleDark,
                        lineHeight = 16.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun AddSymptomDialog(
    initialDate: String,
    onDismiss: () -> Unit,
    onSave: (name: String, severity: String, date: String, notes: String) -> Unit
) {
    val context = LocalContext.current
    var selectedDate by remember { mutableStateOf(initialDate) }
    var selectedSymptom by remember { mutableStateOf("Cramps") }
    var severityScore by remember { mutableFloatStateOf(4f) }
    var notes by remember { mutableStateOf("") }

    val commonSymptoms = listOf(
        "Cramps", "Headache", "Fatigue", "Bloating", "Acne",
        "Mood Swings", "Back Pain", "Breast Tenderness", "Nausea", "Insomnia"
    )

    val severityLabel = when (severityScore.toInt()) {
        in 1..3 -> "Mild (${severityScore.toInt()}/10)"
        in 4..6 -> "Moderate (${severityScore.toInt()}/10)"
        else -> "Severe (${severityScore.toInt()}/10)"
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Record Symptom Entry",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = TitleDark
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                // Date Picker row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Date: $selectedDate",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TitleDark
                    )
                    OutlinedButton(
                        onClick = {
                            val cal = Calendar.getInstance()
                            DatePickerDialog(
                                context,
                                { _, y, m, d ->
                                    val picked = Calendar.getInstance().apply { set(y, m, d) }
                                    selectedDate = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).format(picked.time)
                                },
                                cal.get(Calendar.YEAR),
                                cal.get(Calendar.MONTH),
                                cal.get(Calendar.DAY_OF_MONTH)
                            ).show()
                        },
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Pick Date", fontSize = 11.sp, color = PrimaryPurple)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Select Symptom:",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TitleDark
                )
                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    commonSymptoms.forEach { sName ->
                        val isSel = selectedSymptom == sName
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (isSel) PrimaryPurple else Color(0xFFF3EDF7))
                                .clickable { selectedSymptom = sName }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = sName,
                                fontSize = 12.sp,
                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSel) Color.White else TitleDark
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Severity Slider
                Text(
                    text = "Severity: $severityLabel",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TitleDark
                )
                Slider(
                    value = severityScore,
                    onValueChange = { severityScore = it },
                    valueRange = 1f..10f,
                    steps = 8,
                    colors = SliderDefaults.colors(
                        thumbColor = PrimaryPurple,
                        activeTrackColor = PrimaryPurple
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Notes
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes (optional)", fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryPurple,
                        unfocusedBorderColor = FieldBorder
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(selectedSymptom, severityLabel, selectedDate, notes)
                },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)
            ) {
                Text("Save Entry", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = SubtitleMuted)
            }
        },
        shape = RoundedCornerShape(18.dp),
        containerColor = CardSurface
    )
}
