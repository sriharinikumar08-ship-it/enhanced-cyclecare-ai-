package com.simats.enhancedcyclecareai.ui.screens.guidance
import com.simats.enhancedcyclecareai.ui.theme.CardSurface

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.simats.enhancedcyclecareai.R
import com.simats.enhancedcyclecareai.domain.guidance.BreathingPractice
import com.simats.enhancedcyclecareai.domain.guidance.GuidedExerciseItem
import com.simats.enhancedcyclecareai.domain.guidance.PersonalizedMovementProfile
import com.simats.enhancedcyclecareai.domain.media.MediaCatalog
import com.simats.enhancedcyclecareai.ui.components.AppBottomNavigationBar
import com.simats.enhancedcyclecareai.ui.components.RealisticMediaImage
import com.simats.enhancedcyclecareai.ui.components.TopBarOverflowMenu
import com.simats.enhancedcyclecareai.ui.components.VerifiedVideoDemonstrationCard
import com.simats.enhancedcyclecareai.ui.theme.ElevatedCardSurface
import com.simats.enhancedcyclecareai.ui.theme.FieldBorder
import com.simats.enhancedcyclecareai.ui.theme.PrimaryPurple
import com.simats.enhancedcyclecareai.ui.theme.PrimaryPurpleDark
import com.simats.enhancedcyclecareai.ui.theme.SoftPurpleBg
import com.simats.enhancedcyclecareai.ui.theme.SplashBackground
import com.simats.enhancedcyclecareai.ui.theme.SubtitleMuted
import com.simats.enhancedcyclecareai.ui.theme.TealAccent
import com.simats.enhancedcyclecareai.ui.theme.TitleDark
import com.simats.enhancedcyclecareai.ui.theme.WarmNoticeBg
import com.simats.enhancedcyclecareai.ui.theme.WarmNoticeBorder
import com.simats.enhancedcyclecareai.ui.theme.WarmNoticeText
import kotlinx.coroutines.delay

@Composable
fun YogaAndBreathingScreen(
    initialFocusTab: String = "YOGA",
    modifier: Modifier = Modifier,
    viewModel: YogaAndBreathingViewModel = viewModel(),
    onNavigateBack: () -> Unit = {},
    onNavigateTab: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()
    val isTa = uiState.selectedLanguage == "ta"

    LaunchedEffect(initialFocusTab) {
        viewModel.load(context, initialFocusTab)
    }

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is YogaAndBreathingUiEvent.ShowToast -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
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
                .padding(horizontal = 20.dp)
                .verticalScroll(scrollState)
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            // Header Bar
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

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isTa) "PCOS அமைதிப் பராமரிப்பு" else "PCOS SUPPORTIVE CARE • CALM & MOBILITY",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryPurple,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = if (isTa) "யோகா & மூச்சுப்பயிற்சி" else "Yoga & Breathing Care",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TitleDark
                    )
                }

                TopBarOverflowMenu(
                    screenName = "Yoga & Breathing Care",
                    onNavigateHome = { onNavigateTab("Home") }
                )
            }

            // Language Toggle + Optional Wellness Framing Banner
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isTa) "விருப்ப ஆரோக்கியப் பயிற்சிகள்" else "Optional gentle wellness practices",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = SubtitleMuted,
                    modifier = Modifier.weight(1f)
                )

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(CardSurface)
                        .border(1.dp, FieldBorder, RoundedCornerShape(16.dp))
                        .padding(3.dp)
                ) {
                    listOf("en" to "EN", "ta" to "தமிழ்").forEach { (code, label) ->
                        val active = uiState.selectedLanguage == code
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (active) PrimaryPurple else Color.Transparent)
                                .clickable { viewModel.setLanguage(context, code) }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = label,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (active) Color.White else PrimaryPurple
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            YogaPersonalizationSummaryCard(
                profile = uiState.personalization,
                isTa = isTa,
                lang = uiState.selectedLanguage
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 3 Section Tabs: Gentle Yoga & Flexibility | Guided Breathing | Relaxation & Mobility
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val tabs = listOf(
                    "YOGA" to if (isTa) "யோகா & நெகிழ்வு" else "Yoga & Flexibility",
                    "BREATHING" to if (isTa) "மூச்சுப்பயிற்சி" else "Guided Breathing",
                    "RELAXATION" to if (isTa) "தளர்வு & அமைதி" else "Relaxation"
                )
                tabs.forEach { (key, label) ->
                    val selected = uiState.activeTab == key
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (selected) PrimaryPurple else CardSurface)
                            .border(1.dp, if (selected) PrimaryPurple else FieldBorder, RoundedCornerShape(20.dp))
                            .clickable { viewModel.selectTab(key) }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = label,
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) Color.White else TitleDark
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            when (uiState.activeTab) {
                "BREATHING" -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(SoftPurpleBg)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = uiState.personalization.displayBreathingReason(uiState.selectedLanguage),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = PrimaryPurpleDark,
                            lineHeight = 17.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    val breathingAsset = MediaCatalog.forExercise("pcos_breath_478")
                    VerifiedVideoDemonstrationCard(
                        asset = breathingAsset,
                        title = if (isTa) "நாடி சுத்தி & அமைதி மூச்சுப்பயிற்சி" else "Guided Calming Breath & Stress Relief Demo",
                        isTamil = isTa,
                        autoPlay = false
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    InteractiveBreathingPacerCard(
                        practices = uiState.breathingPractices,
                        selectedId = uiState.selectedBreathingId,
                        isTa = isTa,
                        onSelectPractice = { viewModel.selectBreathingPractice(it) },
                        onLogCompleted = { p ->
                            viewModel.logYogaOrBreathingSession(
                                context = context,
                                id = p.id,
                                titleEn = p.titleEn,
                                titleTa = p.titleTa,
                                activityType = "Breathing",
                                durationMinutes = 10
                            )
                        }
                    )
                }

                "RELAXATION" -> {
                    uiState.relaxationItems.forEachIndexed { index, item ->
                        YogaPosePracticeCard(
                            item = item,
                            lang = uiState.selectedLanguage,
                            isTopMatch = index == 0,
                            personalizedReason = uiState.personalization.reasonForExercise(item.id, uiState.selectedLanguage),
                            onLogPractice = {
                                viewModel.logYogaOrBreathingSession(
                                    context = context,
                                    id = item.id,
                                    titleEn = item.titleEn,
                                    titleTa = item.titleTa,
                                    activityType = item.category.shortEn,
                                    durationMinutes = item.durationMinutes
                                )
                            }
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }

                else -> {
                    uiState.yogaAndMobilityItems.forEachIndexed { index, item ->
                        YogaPosePracticeCard(
                            item = item,
                            lang = uiState.selectedLanguage,
                            isTopMatch = index < 2,
                            personalizedReason = uiState.personalization.reasonForExercise(item.id, uiState.selectedLanguage),
                            onLogPractice = {
                                viewModel.logYogaOrBreathingSession(
                                    context = context,
                                    id = item.id,
                                    titleEn = item.titleEn,
                                    titleTa = item.titleTa,
                                    activityType = item.category.shortEn,
                                    durationMinutes = item.durationMinutes
                                )
                            }
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Wellness Clarification (no cure / no hormone regulation guarantee)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(WarmNoticeBg)
                    .border(1.dp, WarmNoticeBorder, RoundedCornerShape(14.dp))
                    .padding(12.dp)
            ) {
                Text(
                    text = if (isTa) {
                        "குறிப்பு: யோகா, நெகிழ்வு மற்றும் மூச்சுப்பயிற்சி ஆகியவை மன அமைதி, உடல் வசதி மற்றும் தூக்கத்திற்கு உதவும் விருப்பப் பயிற்சிகள் மட்டுமே. இவை PCOS-ஐ குணப்படுத்தாது அல்லது ஹார்மோன் / மாதவிடாய் மாற்றத்திற்கு உத்தரவாதம் அளிக்காது."
                    } else {
                        "Optional Supportive Wellness: Yoga, stretching, and gentle breathing support comfort, flexibility, and stress relief. They do not cure PCOS or guarantee changes to periods or hormones."
                    },
                    fontSize = 11.sp,
                    color = WarmNoticeText,
                    lineHeight = 16.sp
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }

        AppBottomNavigationBar(
            selectedTab = "Insights",
            onTabSelected = onNavigateTab,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
private fun InteractiveBreathingPacerCard(
    practices: List<BreathingPractice>,
    selectedId: String,
    isTa: Boolean,
    onSelectPractice: (String) -> Unit,
    onLogCompleted: (BreathingPractice) -> Unit
) {
    val activePractice = practices.firstOrNull { it.id == selectedId } ?: practices.first()
    var isRunning by remember { mutableStateOf(false) }
    var currentPhase by remember(selectedId) { mutableStateOf("READY") } // READY, INHALE, HOLD, EXHALE
    var countdown by remember(selectedId) { mutableIntStateOf(activePractice.inhaleSec) }
    var completedRounds by remember(selectedId) { mutableIntStateOf(0) }

    LaunchedEffect(isRunning, activePractice.id) {
        if (!isRunning) return@LaunchedEffect
        while (isRunning && completedRounds < activePractice.recommendedRounds) {
            currentPhase = "INHALE"
            for (s in activePractice.inhaleSec downTo 1) {
                if (!isRunning) return@LaunchedEffect
                countdown = s
                delay(1000L)
            }
            if (activePractice.holdSec > 0) {
                currentPhase = "HOLD"
                for (s in activePractice.holdSec downTo 1) {
                    if (!isRunning) return@LaunchedEffect
                    countdown = s
                    delay(1000L)
                }
            }
            currentPhase = "EXHALE"
            for (s in activePractice.exhaleSec downTo 1) {
                if (!isRunning) return@LaunchedEffect
                countdown = s
                delay(1000L)
            }
            completedRounds += 1
        }
        isRunning = false
        currentPhase = "READY"
    }

    val targetScale = when (currentPhase) {
        "INHALE" -> 1.0f
        "HOLD" -> 1.0f
        "EXHALE" -> 0.55f
        else -> 0.7f
    }
    val animDuration = when (currentPhase) {
        "INHALE" -> activePractice.inhaleSec * 1000
        "EXHALE" -> activePractice.exhaleSec * 1000
        else -> 400
    }
    val animatedRadiusScale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = tween(durationMillis = animDuration),
        label = "breathCircle"
    )

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Technique Selector Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            practices.forEach { p ->
                val sel = p.id == activePractice.id
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (sel) PrimaryPurple else CardSurface)
                        .border(1.dp, if (sel) PrimaryPurple else FieldBorder, RoundedCornerShape(14.dp))
                        .clickable {
                            isRunning = false
                            onSelectPractice(p.id)
                        }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = if (isTa) p.titleTa else p.titleEn,
                        fontSize = 12.sp,
                        fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium,
                        color = if (sel) Color.White else TitleDark
                    )
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            border = BorderStroke(1.dp, FieldBorder)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (isTa) activePractice.titleTa else activePractice.titleEn,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TitleDark,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (isTa) activePractice.subtitleTa else activePractice.subtitleEn,
                    fontSize = 12.sp,
                    color = PrimaryPurple,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Interactive Animated Breathing Ring
                Box(
                    modifier = Modifier.size(160.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(160.dp)) {
                        val maxR = size.minDimension / 2f
                        drawCircle(
                            color = SoftPurpleBg,
                            radius = maxR
                        )
                        drawCircle(
                            color = PrimaryPurple.copy(alpha = 0.25f),
                            radius = maxR * animatedRadiusScale
                        )
                        drawCircle(
                            color = TealAccent.copy(alpha = 0.78f),
                            radius = maxR * 0.56f * animatedRadiusScale
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        val cue = when (currentPhase) {
                            "INHALE" -> if (isTa) "உள்ளிழுக்கவும்" else "Inhale"
                            "HOLD" -> if (isTa) "நிறுத்தவும்" else "Hold"
                            "EXHALE" -> if (isTa) "வெளியிடவும்" else "Exhale"
                            else -> if (isTa) "தயார்" else "Ready"
                        }
                        Text(
                            text = cue,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        if (isRunning) {
                            Text(
                                text = "${countdown}s",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = if (isTa) {
                        "சுற்று: $completedRounds / ${activePractice.recommendedRounds}"
                    } else {
                        "Rounds completed: $completedRounds / ${activePractice.recommendedRounds}"
                    },
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = SubtitleMuted
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = if (isTa) activePractice.guidanceTa else activePractice.guidanceEn,
                    fontSize = 13.sp,
                    color = TitleDark,
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            if (isRunning) {
                                isRunning = false
                                currentPhase = "READY"
                            } else {
                                if (completedRounds >= activePractice.recommendedRounds) {
                                    completedRounds = 0
                                }
                                isRunning = true
                            }
                        },
                        modifier = Modifier.weight(1f).height(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)
                    ) {
                        Text(
                            text = if (isRunning) {
                                if (isTa) "நிறுத்து" else "Pause"
                            } else {
                                if (isTa) "தொடங்கு" else "Start Pacer"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }

                    OutlinedButton(
                        onClick = { onLogCompleted(activePractice) },
                        modifier = Modifier.weight(1f).height(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, PrimaryPurple)
                    ) {
                        Text(
                            text = if (isTa) "பதிவு செய்" else "Log Session",
                            color = PrimaryPurple,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun YogaPersonalizationSummaryCard(
    profile: PersonalizedMovementProfile,
    isTa: Boolean,
    lang: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = ElevatedCardSurface),
        border = BorderStroke(1.dp, FieldBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isTa) "உங்கள் பதிவுகளின் அடிப்படையில் யோகா & சுவாசம்" else "Tailored to Your Cycle, Symptoms & Lifestyle",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = TitleDark,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (profile.isLimitedData) WarmNoticeBg else SoftPurpleBg)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = if (profile.isLimitedData) {
                            if (isTa) "குறைவான தரவு" else "Limited Data"
                        } else {
                            if (isTa) "தனிப்பயனாக்கப்பட்டது" else "Personalized"
                        },
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (profile.isLimitedData) WarmNoticeText else PrimaryPurple
                    )
                }
            }
            Text(
                text = "• ${if (isTa) "சுழற்சி" else "Cycle"}: ${profile.displayCycleSummary(lang)}",
                fontSize = 11.sp,
                color = SubtitleMuted,
                lineHeight = 15.sp
            )
            Text(
                text = "• ${if (isTa) "அறிகுறிகள்" else "Symptoms"}: ${profile.displaySymptomSummary(lang)}",
                fontSize = 11.sp,
                color = SubtitleMuted,
                lineHeight = 15.sp
            )
            Text(
                text = "• ${if (isTa) "வாழ்க்கை முறை" else "Lifestyle"}: ${profile.displayLifestyleSummary(lang)}",
                fontSize = 11.sp,
                color = SubtitleMuted,
                lineHeight = 15.sp
            )
            profile.displayLimitedDataNotice(lang)?.let { notice ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(WarmNoticeBg)
                        .border(1.dp, WarmNoticeBorder, RoundedCornerShape(10.dp))
                        .padding(8.dp)
                ) {
                    Text(
                        text = notice,
                        fontSize = 11.sp,
                        color = WarmNoticeText,
                        lineHeight = 15.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun YogaPosePracticeCard(
    item: GuidedExerciseItem,
    lang: String,
    isTopMatch: Boolean = false,
    personalizedReason: String? = null,
    onLogPractice: () -> Unit
) {
    val isTa = lang == "ta"
    var expanded by remember { mutableStateOf(false) }
    var showVideoPlayer by remember { mutableStateOf(false) }
    val steps = item.displaySteps(lang)
    val asset = item.resolvedMediaAsset()

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        border = BorderStroke(1.dp, FieldBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(SoftPurpleBg)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (isTa) item.category.titleTa else item.category.shortEn,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryPurple
                        )
                    }
                    if (isTopMatch) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(PrimaryPurple)
                                .padding(horizontal = 7.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = if (isTa) "உங்களுக்கான முதல் தேர்வு" else "Top Match",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
                Text(
                    text = "${item.durationMinutes} min · ${item.setsCount} sets · ${item.restSeconds}s rest",
                    fontSize = 11.sp,
                    color = TealAccent,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = item.displayTitle(lang),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TitleDark
            )
            Text(
                text = item.secondaryTitle(lang),
                fontSize = 11.sp,
                color = PrimaryPurple
            )

            Spacer(modifier = Modifier.height(10.dp))

            if (showVideoPlayer && asset.hasEmbeddedVideo) {
                VerifiedVideoDemonstrationCard(
                    asset = asset,
                    title = item.displayTitle(lang),
                    isTamil = isTa,
                    autoPlay = true
                )
            } else {
                RealisticMediaImage(
                    photoRes = asset.photoRes,
                    contentDescription = item.displayTitle(lang),
                    cornerRadius = 14.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f),
                    overlayContent = {
                        if (asset.hasEmbeddedVideo) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(10.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(PrimaryPurple)
                                    .clickable { showVideoPlayer = true }
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = if (isTa) "▶ வீடியோ பார்" else "▶ Play Video Demo",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { showVideoPlayer = !showVideoPlayer },
                    modifier = Modifier.weight(1f).height(40.dp),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, PrimaryPurple),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp)
                ) {
                    Text(
                        text = if (showVideoPlayer) {
                            if (isTa) "புகைப்படம் பார்" else "Show Photo"
                        } else {
                            if (isTa) "▶ வீடியோ பார்" else "▶ Play Video"
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryPurple
                    )
                }

                Button(
                    onClick = onLogPractice,
                    modifier = Modifier.weight(1f).height(40.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp)
                ) {
                    Text(
                        text = if (isTa) "முடித்ததைப் பதிவு" else "Log Practice",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = item.displaySummary(lang),
                fontSize = 12.sp,
                color = SubtitleMuted,
                lineHeight = 17.sp
            )

            if (!personalizedReason.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(SoftPurpleBg)
                        .padding(horizontal = 9.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (isTa) "ஏன் பொருந்தும்: $personalizedReason" else "Why it fits: $personalizedReason",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = PrimaryPurpleDark,
                        lineHeight = 15.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = if (expanded) {
                    if (isTa) "சுருக்கு ▲" else "Hide Steps & Safety ▲"
                } else {
                    if (isTa) "படிநிலைகள் & பாதுகாப்பு ▼" else "View Steps & Safety ▼"
                },
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryPurple,
                modifier = Modifier.clickable { expanded = !expanded }
            )

            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.padding(top = 8.dp)) {
                    HorizontalDivider(color = FieldBorder, thickness = 0.6.dp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (isTa) "கால அளவு: ${item.displayDuration(lang)}" else "Target: ${item.displayDuration(lang)}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TealAccent,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    steps.forEachIndexed { idx, s ->
                        Text(
                            text = "${idx + 1}. $s",
                            fontSize = 12.sp,
                            color = TitleDark,
                            lineHeight = 17.sp,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                    }
                    Text(
                        text = item.displaySafety(lang),
                        fontSize = 11.sp,
                        color = Color(0xFF7A5600),
                        lineHeight = 16.sp
                    )
                }
            }
        }
    }
}
