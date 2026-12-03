package com.simats.enhancedcyclecareai.ui.screens.tracking.lifestyle

import android.app.DatePickerDialog
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.simats.enhancedcyclecareai.data.repository.LifestyleRepository
import kotlinx.coroutines.launch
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
import com.simats.enhancedcyclecareai.data.session.SessionManager
import com.simats.enhancedcyclecareai.ui.components.AppBottomNavigationBar
import com.simats.enhancedcyclecareai.ui.components.TopBarOverflowMenu
import com.simats.enhancedcyclecareai.ui.theme.CardSurface
import com.simats.enhancedcyclecareai.ui.theme.ElevatedCardSurface
import com.simats.enhancedcyclecareai.ui.theme.ErrorBannerBg
import com.simats.enhancedcyclecareai.ui.theme.ErrorBannerBorder
import com.simats.enhancedcyclecareai.ui.theme.ErrorBannerText
import com.simats.enhancedcyclecareai.ui.theme.FieldBorder
import com.simats.enhancedcyclecareai.ui.theme.PrimaryPurple
import com.simats.enhancedcyclecareai.ui.theme.SoftGreenBg
import com.simats.enhancedcyclecareai.ui.theme.SoftPurpleBg
import com.simats.enhancedcyclecareai.ui.theme.SplashBackground
import com.simats.enhancedcyclecareai.ui.theme.SubtitleMuted
import com.simats.enhancedcyclecareai.ui.theme.TitleDark
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * Enhanced Lifestyle History screen.
 * Displays all recorded daily lifestyle logs from SessionManager with:
 * - Date filtering (All, Past 7 Days, Past 30 Days, Specific Date picker)
 * - Summary statistics banner (total logs, avg sleep, avg stress, avg hydration)
 * - Interactive edit dialog for modifying historical entries
 * - Delete confirmation dialog
 * - Add historical entry dialog with date selection
 * - Friendly, supportive empty state
 */
@Composable
fun RecordedLifestyleScreen(
    modifier: Modifier = Modifier,
    onNavigateBack: () -> Unit = {},
    onNavigateToEdit: () -> Unit = {},
    onNavigateTab: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()
    val lifestyleRepository = remember { LifestyleRepository() }

    var records by remember { mutableStateOf<List<SessionManager.LifestyleRecord>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var isMutating by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var selectedFilter by remember { mutableStateOf("All") }
    var specificDateFilter by remember { mutableStateOf<String?>(null) }
    val lifecycleOwner = LocalLifecycleOwner.current

    // Dialog states
    var recordToEdit by remember { mutableStateOf<SessionManager.LifestyleRecord?>(null) }
    var recordToDelete by remember { mutableStateOf<SessionManager.LifestyleRecord?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    fun loadData() {
        coroutineScope.launch {
            isLoading = true
            errorMessage = null
            try {
                val session = SessionManager.getInstance(context)
                val userId = session.getUserId()
                if (userId <= 0) {
                    records = emptyList()
                    errorMessage = "Please log in to view your synced lifestyle history."
                    isLoading = false
                    return@launch
                }

                // Migrate any unsynced pre-existing local entries safely first
                val pending = session.getUnsyncedLocalLifestyleRecords(userId)
                for (localRec in pending) {
                    val dk = SessionManager.normalizeLifestyleDateKey(localRec.date)
                    val cid = "mig_${userId}_${dk}_${localRec.sleepHours}_${localRec.stressLevel}_${localRec.hydration}_${localRec.id.take(12)}"
                    val migRes = lifestyleRepository.saveLifestyleRecord(
                        userId = userId,
                        recordDate = dk,
                        sleepHours = localRec.sleepHours,
                        stressLevel = localRec.stressLevel,
                        activity = localRec.activity,
                        activeMinutes = localRec.activeMinutes,
                        hydrationGlasses = localRec.hydration,
                        observations = localRec.observations,
                        clientRequestId = cid
                    )
                    val savedApi = migRes.getOrNull()?.data
                    if (migRes.isSuccess && savedApi != null) {
                        session.markLocalLifestyleRecordSynced(
                            userId = userId,
                            localId = localRec.id,
                            syncedRecord = LifestyleRepository.toSessionRecord(savedApi)
                        )
                    }
                }

                val res = lifestyleRepository.getLifestyleHistory(userId)
                res.onSuccess { apiList ->
                    val mapped = apiList.map { LifestyleRepository.toSessionRecord(it) }
                    session.cacheSyncedLifestyleRecords(userId, mapped)
                    records = session.getAllLifestyleRecords()
                    errorMessage = null
                }.onFailure { err ->
                    records = session.getAllLifestyleRecords()
                    errorMessage = err.message ?: "Unable to retrieve lifestyle records from server."
                }
            } catch (e: Exception) {
                errorMessage = e.localizedMessage ?: "Failed to load lifestyle history."
            } finally {
                isLoading = false
            }
        }
    }

    LaunchedEffect(Unit) {
        loadData()
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                loadData()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Filter records
    val filteredRecords = remember(records, selectedFilter, specificDateFilter) {
        val now = System.currentTimeMillis()
        val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH)
        val altDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH)

        records.filter { rec ->
            val cleanRecDate = if (rec.date.contains("·")) rec.date.substringBefore("·").trim() else rec.date.trim()
            val recDate = try {
                dateFormat.parse(cleanRecDate) ?: altDateFormat.parse(cleanRecDate)
            } catch (_: Exception) {
                null
            }

            if (specificDateFilter != null) {
                val filterKey = SessionManager.normalizeLifestyleDateKey(specificDateFilter!!)
                val recKey = SessionManager.normalizeLifestyleDateKey(rec.date)
                recKey == filterKey
            } else {
                when (selectedFilter) {
                    "Past 7 Days" -> {
                        if (recDate != null) {
                            val diffDays = TimeUnit.MILLISECONDS.toDays(now - recDate.time)
                            diffDays in 0..7
                        } else true
                    }
                    "Past 30 Days" -> {
                        if (recDate != null) {
                            val diffDays = TimeUnit.MILLISECONDS.toDays(now - recDate.time)
                            diffDays in 0..30
                        } else true
                    }
                    else -> true
                }
            }
        }
    }

    // Summary metrics
    val totalCount = records.size
    val avgSleep = if (records.isNotEmpty()) records.map { it.sleepHours }.average() else 0.0
    val avgStress = if (records.isNotEmpty()) records.map { it.stressLevel }.average() else 0.0
    val avgHydration = if (records.isNotEmpty()) records.map { it.hydration }.average() else 0.0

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
                        text = "LIFESTYLE · DAILY RHYTHM",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryPurple,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "Lifestyle history",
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
                            contentDescription = "Add past entry",
                            tint = PrimaryPurple,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    TopBarOverflowMenu(
                        screenName = "Lifestyle History",
                        onNavigateHome = { onNavigateTab("Home") },
                        onRefresh = { loadData() }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 2. Summary Statistics Banner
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
                            text = "Lifestyle Overview",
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
                        LifestyleMetricTile(
                            label = "Avg Sleep",
                            value = if (totalCount > 0) String.format(Locale.ENGLISH, "%.1fh", avgSleep) else "--",
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        LifestyleMetricTile(
                            label = "Avg Stress",
                            value = if (totalCount > 0) String.format(Locale.ENGLISH, "%.1f/5", avgStress) else "--",
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        LifestyleMetricTile(
                            label = "Avg Water",
                            value = if (totalCount > 0) String.format(Locale.ENGLISH, "%.0fg", avgHydration) else "--",
                            modifier = Modifier.weight(1f)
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
                val filterOptions = listOf("All", "Past 7 Days", "Past 30 Days")
                filterOptions.forEach { opt ->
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

            Spacer(modifier = Modifier.height(16.dp))

            // 4. Records List
            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(CardSurface)
                        .border(1.dp, FieldBorder, RoundedCornerShape(18.dp))
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(
                            color = PrimaryPurple,
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Loading lifestyle records...",
                            fontSize = 14.sp,
                            color = SubtitleMuted
                        )
                    }
                }
            } else if (errorMessage != null && records.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(ErrorBannerBg)
                        .border(1.dp, ErrorBannerBorder, RoundedCornerShape(18.dp))
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Could not load lifestyle records",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = ErrorBannerText
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = errorMessage ?: "",
                            fontSize = 13.sp,
                            color = SubtitleMuted,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = { loadData() },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Retry", color = Color.White)
                        }
                    }
                }
            } else if (filteredRecords.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(CardSurface)
                        .border(1.dp, FieldBorder, RoundedCornerShape(18.dp))
                        .padding(24.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(SoftPurpleBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_lifestyle),
                                contentDescription = null,
                                tint = PrimaryPurple,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = if (records.isEmpty()) "No lifestyle records yet" else "No records match this filter",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TitleDark
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (records.isEmpty())
                                "No saved lifestyle entries were found on this device or in your account database yet. Save today's entry or add a past date below—every record now syncs permanently to your MySQL history."
                            else
                                "Try selecting 'All' or picking a different date to view your logged records.",
                            fontSize = 13.sp,
                            color = SubtitleMuted,
                            textAlign = TextAlign.Center,
                            lineHeight = 18.sp
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Button(
                            onClick = {
                                if (records.isEmpty()) showAddDialog = true
                                else {
                                    selectedFilter = "All"
                                    specificDateFilter = null
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)
                        ) {
                            Text(if (records.isEmpty()) "+ Add Lifestyle Entry" else "Clear Filter")
                        }
                        if (records.isEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            TextButton(onClick = onNavigateToEdit) {
                                Text("Go to Daily Lifestyle Tracking", color = PrimaryPurple, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            } else {
                filteredRecords.forEach { record ->
                    HistoricalLifestyleCard(
                        record = record,
                        onEdit = { recordToEdit = record },
                        onDelete = { recordToDelete = record }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }

        AppBottomNavigationBar(
            selectedTab = "Track",
            onTabSelected = onNavigateTab,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }

    // ── Edit Record Dialog ─────────────────────────────────────────────
    if (recordToEdit != null) {
        val editing = recordToEdit!!
        LifestyleEntryDialog(
            title = "Edit Lifestyle Entry",
            dateStr = editing.date,
            initialSleep = editing.sleepHours,
            initialStress = editing.stressLevel,
            initialActivity = editing.activity,
            initialMinutes = editing.activeMinutes,
            initialHydration = editing.hydration,
            initialObservations = editing.observations,
            isDateEditable = false,
            onDismiss = { recordToEdit = null },
            onSave = { date, sleep, stress, act, mins, water, obs ->
                if (isMutating) return@LifestyleEntryDialog
                val session = SessionManager.getInstance(context)
                val userId = session.getUserId()
                if (userId <= 0) {
                    Toast.makeText(context, "Please log in first", Toast.LENGTH_SHORT).show()
                    return@LifestyleEntryDialog
                }
                isMutating = true
                coroutineScope.launch {
                    val res = lifestyleRepository.saveLifestyleRecord(
                        userId = userId,
                        recordDate = date,
                        sleepHours = sleep,
                        stressLevel = stress,
                        activity = act,
                        activeMinutes = mins,
                        hydrationGlasses = water,
                        observations = obs,
                        existingBackendId = editing.backendId.takeIf { it > 0 },
                        clientRequestId = if (editing.backendId <= 0) "edit_${userId}_${System.currentTimeMillis()}" else null
                    )
                    isMutating = false
                    res.onSuccess { actionRes ->
                        actionRes.data?.let { savedApi ->
                            session.markLocalLifestyleRecordSynced(
                                userId = userId,
                                localId = editing.id,
                                syncedRecord = LifestyleRepository.toSessionRecord(savedApi)
                            )
                        }
                        Toast.makeText(context, "Lifestyle entry for $date updated", Toast.LENGTH_SHORT).show()
                        recordToEdit = null
                        loadData()
                    }.onFailure { err ->
                        Toast.makeText(context, "Update failed: ${err.message ?: "Server error"}", Toast.LENGTH_LONG).show()
                    }
                }
            }
        )
    }

    // ── Add Historical Entry Dialog ────────────────────────────────────
    if (showAddDialog) {
        val todayStr = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH).format(Date())
        LifestyleEntryDialog(
            title = "Add Lifestyle Record",
            dateStr = todayStr,
            initialSleep = 7,
            initialStress = 2,
            initialActivity = "Walking",
            initialMinutes = "30 minutes",
            initialHydration = 6,
            initialObservations = "",
            isDateEditable = true,
            onDismiss = { showAddDialog = false },
            onSave = { date, sleep, stress, act, mins, water, obs ->
                if (isMutating) return@LifestyleEntryDialog
                val session = SessionManager.getInstance(context)
                val userId = session.getUserId()
                if (userId <= 0) {
                    Toast.makeText(context, "Please log in first", Toast.LENGTH_SHORT).show()
                    return@LifestyleEntryDialog
                }
                isMutating = true
                coroutineScope.launch {
                    val reqId = "hist_${userId}_${java.util.UUID.randomUUID().toString().take(16)}"
                    val res = lifestyleRepository.saveLifestyleRecord(
                        userId = userId,
                        recordDate = date,
                        sleepHours = sleep,
                        stressLevel = stress,
                        activity = act,
                        activeMinutes = mins,
                        hydrationGlasses = water,
                        observations = obs,
                        clientRequestId = reqId
                    )
                    isMutating = false
                    res.onSuccess {
                        Toast.makeText(context, "Lifestyle entry saved to database for $date", Toast.LENGTH_SHORT).show()
                        showAddDialog = false
                        loadData()
                    }.onFailure { err ->
                        Toast.makeText(context, "Save failed: ${err.message ?: "Server error"}", Toast.LENGTH_LONG).show()
                    }
                }
            }
        )
    }

    // ── Delete Confirmation Dialog ────────────────────────────────────
    if (recordToDelete != null) {
        val deleting = recordToDelete!!
        AlertDialog(
            onDismissRequest = { recordToDelete = null },
            title = {
                Text(
                    text = "Delete Lifestyle Record?",
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = TitleDark
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to delete the lifestyle record for ${deleting.date}? This action cannot be undone.",
                    fontSize = 14.sp,
                    color = SubtitleMuted
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (isMutating) return@Button
                        val session = SessionManager.getInstance(context)
                        val userId = session.getUserId()
                        if (deleting.backendId > 0 && userId > 0) {
                            isMutating = true
                            coroutineScope.launch {
                                val res = lifestyleRepository.deleteLifestyleRecord(deleting.backendId, userId)
                                isMutating = false
                                res.onSuccess {
                                    session.deleteLifestyleRecordById(deleting.id, deleting.date)
                                    Toast.makeText(context, "Record for ${deleting.date} deleted", Toast.LENGTH_SHORT).show()
                                    recordToDelete = null
                                    loadData()
                                }.onFailure { err ->
                                    Toast.makeText(context, "Delete failed: ${err.message ?: "Server error"}", Toast.LENGTH_LONG).show()
                                    recordToDelete = null
                                }
                            }
                        } else {
                            session.deleteLifestyleRecordById(deleting.id, deleting.date)
                            Toast.makeText(context, "Record for ${deleting.date} deleted", Toast.LENGTH_SHORT).show()
                            recordToDelete = null
                            loadData()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828))
                ) {
                    Text("Delete", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { recordToDelete = null }) {
                    Text("Cancel", color = SubtitleMuted)
                }
            },
            shape = RoundedCornerShape(16.dp),
            containerColor = CardSurface
        )
    }
}

@Composable
private fun LifestyleMetricTile(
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
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryPurple
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = SubtitleMuted
            )
        }
    }
}

@Composable
private fun HistoricalLifestyleCard(
    record: SessionManager.LifestyleRecord,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val stressDesc = when (record.stressLevel) {
        0 -> "Very Low (Relaxed)"
        1 -> "Low"
        2 -> "Mild"
        3 -> "Moderate"
        4 -> "High"
        5 -> "Very High (Needs Rest)"
        else -> "Moderate"
    }

    val stressBadgeBg = when {
        record.stressLevel <= 2 -> SoftGreenBg
        record.stressLevel <= 3 -> SoftPurpleBg
        else -> Color(0xFFFFEBEE)
    }

    val stressBadgeColor = when {
        record.stressLevel <= 2 -> Color(0xFF2E7D32)
        record.stressLevel <= 3 -> PrimaryPurple
        else -> Color(0xFFC62828)
    }

    val sleepDesc = if (record.sleepHours in 7..9) "Optimal Rest" else "${record.sleepHours}h recorded"

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(CardSurface)
            .border(1.dp, FieldBorder, RoundedCornerShape(18.dp))
            .padding(16.dp)
    ) {
        Column {
            // Card Top Row: Date badge + Edit/Delete actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(SoftPurpleBg)
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = record.date.ifBlank { "Recorded Entry" },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryPurple
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onEdit, modifier = Modifier.size(30.dp)) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_edit),
                            contentDescription = "Edit record",
                            tint = PrimaryPurple,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    IconButton(onClick = onDelete, modifier = Modifier.size(30.dp)) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_trash),
                            contentDescription = "Delete record",
                            tint = Color(0xFFC62828),
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Metrics row: Sleep & Stress
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Sleep
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(SplashBackground)
                        .padding(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_clock),
                            contentDescription = null,
                            tint = PrimaryPurple,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Sleep",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = SubtitleMuted
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${record.sleepHours} hrs",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TitleDark
                    )
                    Text(
                        text = sleepDesc,
                        fontSize = 10.sp,
                        color = if (record.sleepHours in 7..9) Color(0xFF2E7D32) else SubtitleMuted
                    )
                }

                // Stress
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(SplashBackground)
                        .padding(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_mood),
                            contentDescription = null,
                            tint = stressBadgeColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Stress",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = SubtitleMuted
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${record.stressLevel}/5 rating",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TitleDark
                    )
                    Text(
                        text = stressDesc,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = stressBadgeColor,
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Activity & Hydration summary lines
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_lifestyle),
                    contentDescription = null,
                    tint = PrimaryPurple,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${record.activity} · ${record.activeMinutes}",
                    fontSize = 13.sp,
                    color = TitleDark
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_water_drop),
                    contentDescription = null,
                    tint = Color(0xFF1E88E5),
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                val waterLiters = String.format(Locale.ENGLISH, "%.1f", record.hydration * 0.25f)
                Text(
                    text = "${record.hydration} glasses water (~$waterLiters L)",
                    fontSize = 13.sp,
                    color = TitleDark
                )
            }

            // Observations note
            if (record.observations.isNotBlank()) {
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
                        text = "“${record.observations}”",
                        fontSize = 12.sp,
                        color = SubtitleMuted,
                        lineHeight = 16.sp
                    )
                }
            }
        }
    }
}

/**
 * Reusable dialog for adding or editing a lifestyle entry.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LifestyleEntryDialog(
    title: String,
    dateStr: String,
    initialSleep: Int,
    initialStress: Int,
    initialActivity: String,
    initialMinutes: String,
    initialHydration: Int,
    initialObservations: String,
    isDateEditable: Boolean,
    onDismiss: () -> Unit,
    onSave: (date: String, sleep: Int, stress: Int, activity: String, minutes: String, hydration: Int, observations: String) -> Unit
) {
    val context = LocalContext.current
    val parsedInitial = remember(initialActivity, initialMinutes) {
        LifestyleTrackingViewModel.parseActivityDetails(initialActivity, initialMinutes)
    }
    var selectedDate by remember { mutableStateOf(dateStr) }
    var sleepHours by remember { mutableFloatStateOf(initialSleep.toFloat()) }
    var stressLevel by remember { mutableFloatStateOf(initialStress.toFloat()) }
    var activity by remember { mutableStateOf(parsedInitial.category) }
    var activeMinutes by remember { mutableStateOf(parsedInitial.formattedMinutes) }
    var ex1Name by remember { mutableStateOf(parsedInitial.exercise1Name) }
    var ex1Min by remember { mutableStateOf(parsedInitial.exercise1Minutes) }
    var ex2Name by remember { mutableStateOf(parsedInitial.exercise2Name) }
    var ex2Min by remember { mutableStateOf(parsedInitial.exercise2Minutes) }
    var hydration by remember { mutableIntStateOf(initialHydration) }
    var observations by remember { mutableStateOf(initialObservations) }

    val stressLabels = listOf("Very Low", "Low", "Mild", "Moderate", "High", "Very High")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = title,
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
                // Date picker row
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
                    if (isDateEditable) {
                        OutlinedButton(
                            onClick = {
                                val cal = Calendar.getInstance()
                                DatePickerDialog(
                                    context,
                                    { _, y, m, d ->
                                        val picked = Calendar.getInstance().apply { set(y, m, d) }
                                        selectedDate = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH).format(picked.time)
                                    },
                                    cal.get(Calendar.YEAR),
                                    cal.get(Calendar.MONTH),
                                    cal.get(Calendar.DAY_OF_MONTH)
                                ).show()
                            },
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Change Date", fontSize = 11.sp, color = PrimaryPurple)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Sleep hours slider
                Text(
                    text = "Sleep: ${sleepHours.toInt()} hours",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TitleDark
                )
                Slider(
                    value = sleepHours,
                    onValueChange = { sleepHours = it },
                    valueRange = 0f..16f,
                    steps = 15,
                    colors = SliderDefaults.colors(
                        thumbColor = PrimaryPurple,
                        activeTrackColor = PrimaryPurple
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Stress level slider
                val currentStressInt = stressLevel.toInt().coerceIn(0, 5)
                Text(
                    text = "Stress Level: $currentStressInt / 5 (${stressLabels[currentStressInt]})",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TitleDark
                )
                Slider(
                    value = stressLevel,
                    onValueChange = { stressLevel = it },
                    valueRange = 0f..5f,
                    steps = 4,
                    colors = SliderDefaults.colors(
                        thumbColor = PrimaryPurple,
                        activeTrackColor = PrimaryPurple
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Activity chips
                Text(
                    text = "Physical Activity",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TitleDark
                )
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    LifestyleTrackingViewModel.ACTIVITY_OPTIONS.forEach { opt ->
                        val selected = activity == opt
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (selected) PrimaryPurple else ElevatedCardSurface)
                                .border(1.dp, if (selected) PrimaryPurple else FieldBorder, RoundedCornerShape(14.dp))
                                .clickable { activity = opt }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = opt,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (selected) Color.White else TitleDark
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                if (activity == "Workout / Exercise") {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = ex1Name,
                            onValueChange = { ex1Name = it },
                            label = { Text("Exercise 1", fontSize = 11.sp) },
                            singleLine = true,
                            modifier = Modifier.weight(1.6f),
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryPurple, unfocusedBorderColor = FieldBorder, focusedTextColor = TitleDark, unfocusedTextColor = TitleDark)
                        )
                        OutlinedTextField(
                            value = ex1Min,
                            onValueChange = { ex1Min = it.filter { ch -> ch.isDigit() }.take(3) },
                            label = { Text("Min", fontSize = 11.sp) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(0.8f),
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryPurple, unfocusedBorderColor = FieldBorder, focusedTextColor = TitleDark, unfocusedTextColor = TitleDark)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = ex2Name,
                            onValueChange = { ex2Name = it },
                            label = { Text("Exercise 2", fontSize = 11.sp) },
                            singleLine = true,
                            modifier = Modifier.weight(1.6f),
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryPurple, unfocusedBorderColor = FieldBorder, focusedTextColor = TitleDark, unfocusedTextColor = TitleDark)
                        )
                        OutlinedTextField(
                            value = ex2Min,
                            onValueChange = { ex2Min = it.filter { ch -> ch.isDigit() }.take(3) },
                            label = { Text("Min", fontSize = 11.sp) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(0.8f),
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryPurple, unfocusedBorderColor = FieldBorder, focusedTextColor = TitleDark, unfocusedTextColor = TitleDark)
                        )
                    }
                } else {
                    OutlinedTextField(
                        value = activeMinutes,
                        onValueChange = { activeMinutes = it },
                        label = { Text("Duration (e.g. 25 minutes)", fontSize = 12.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryPurple,
                            unfocusedBorderColor = FieldBorder,
                            focusedTextColor = TitleDark,
                            unfocusedTextColor = TitleDark
                        )
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Hydration
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Hydration: $hydration glasses",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TitleDark
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedButton(
                            onClick = { if (hydration > 0) hydration-- },
                            shape = CircleShape,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Text("-", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = PrimaryPurple)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        OutlinedButton(
                            onClick = { if (hydration < 20) hydration++ },
                            shape = CircleShape,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Text("+", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = PrimaryPurple)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Observations
                OutlinedTextField(
                    value = observations,
                    onValueChange = { observations = it },
                    label = { Text("Daily Observations & Notes", fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryPurple,
                        unfocusedBorderColor = FieldBorder,
                        focusedTextColor = TitleDark,
                        unfocusedTextColor = TitleDark
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val (persistedActivity, persistedMins) = LifestyleTrackingViewModel.buildPersistedActivityAndMinutes(
                        selectedActivity = activity,
                        rawMinutes = activeMinutes,
                        ex1Name = ex1Name,
                        ex1Min = ex1Min,
                        ex2Name = ex2Name,
                        ex2Min = ex2Min
                    )
                    onSave(
                        selectedDate,
                        sleepHours.toInt(),
                        stressLevel.toInt(),
                        persistedActivity,
                        persistedMins,
                        hydration,
                        observations
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)
            ) {
                Text("Save Record", color = Color.White)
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
