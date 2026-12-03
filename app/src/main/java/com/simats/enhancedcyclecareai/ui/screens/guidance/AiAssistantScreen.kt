package com.simats.enhancedcyclecareai.ui.screens.guidance
import com.simats.enhancedcyclecareai.ui.theme.PrivacyCardBorder
import com.simats.enhancedcyclecareai.ui.theme.SoftPurpleBg
import com.simats.enhancedcyclecareai.ui.theme.ElevatedCardSurface
import com.simats.enhancedcyclecareai.ui.theme.CardSurface

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.layout.ContentScale
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.simats.enhancedcyclecareai.domain.guidance.AttachmentKind
import com.simats.enhancedcyclecareai.domain.guidance.ChatAttachmentProcessor
import com.simats.enhancedcyclecareai.domain.guidance.ValidatedAttachment
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.simats.enhancedcyclecareai.R
import com.simats.enhancedcyclecareai.domain.guidance.AppLanguage
import com.simats.enhancedcyclecareai.domain.guidance.LanguageCatalog
import com.simats.enhancedcyclecareai.ui.components.AppBottomNavigationBar
import com.simats.enhancedcyclecareai.ui.components.TopBarOverflowMenu
import com.simats.enhancedcyclecareai.ui.theme.BadgeBackground
import com.simats.enhancedcyclecareai.ui.theme.FieldBorder
import com.simats.enhancedcyclecareai.ui.theme.PrimaryPurple
import com.simats.enhancedcyclecareai.ui.theme.SplashBackground
import com.simats.enhancedcyclecareai.ui.theme.SubtitleMuted
import com.simats.enhancedcyclecareai.ui.theme.TitleDark

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiAssistantScreen(
    modifier: Modifier = Modifier,
    viewModel: AiAssistantViewModel = viewModel(),
    onNavigateBack: () -> Unit = {},
    onNavigateTab: (String) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val listState = rememberLazyListState()
    var showAttachmentPicker by remember { mutableStateOf(false) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    // Photo gallery picker
    val photoGalleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) viewModel.attachUri(context, uri)
    }

    // Document / file picker (allows unsupported formats too so error handling validates cleanly)
    val documentPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) viewModel.attachUri(context, uri)
    }

    // Short video picker
    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) viewModel.attachUri(context, uri)
    }

    // Camera capture launcher
    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val captured = pendingCameraUri
        if (success && captured != null) {
            viewModel.attachUri(context, captured)
        }
        pendingCameraUri = null
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            try {
                val uri = ChatAttachmentProcessor.createCameraCaptureUri(context)
                pendingCameraUri = uri
                takePictureLauncher.launch(uri)
            } catch (_: Exception) {
                Toast.makeText(context, "Unable to open camera on this device.", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(context, "Camera permission is required to capture food photos.", Toast.LENGTH_SHORT).show()
        }
    }

    // Audio recording permission launcher
    val recordAudioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            viewModel.startVoiceInput(context)
        } else {
            Toast.makeText(
                context,
                "Microphone permission is required for voice input.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    // Stop audio & voice input cleanly when leaving screen
    DisposableEffect(Unit) {
        onDispose {
            viewModel.stopSpeaking()
            viewModel.cancelVoiceInput()
        }
    }

    // Detect software keyboard
    val density = LocalDensity.current
    val imeInsets = WindowInsets.ime
    val isKeyboardOpen = imeInsets.getBottom(density) > 0

    LaunchedEffect(Unit) {
        viewModel.loadConversation(context)
        viewModel.uiEvent.collect { event ->
            when (event) {
                is AiAssistantUiEvent.NavigateBack -> onNavigateBack()
                is AiAssistantUiEvent.ShowToast -> Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Auto-scroll when messages update
    LaunchedEffect(uiState.messages.size, uiState.isLoading) {
        val totalItems = uiState.messages.size + (if (uiState.isLoading) 1 else 0)
        if (totalItems > 0) {
            listState.animateScrollToItem(totalItems - 1)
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
                .padding(bottom = if (isKeyboardOpen) 0.dp else 68.dp)
                .imePadding()
        ) {
            // Header Bar
            Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)) {
                AssistantHeader(
                    subtitle = uiState.subtitle,
                    title = uiState.title,
                    selectedLanguage = uiState.selectedLanguage,
                    onBackClick = { viewModel.onBackClicked() },
                    onLanguageClick = { viewModel.onToggleLanguageSelector(true) }
                )
            }

            // Active Recipe Context Strip
            val activeRecipe = uiState.activeDishContext
            if (!activeRecipe.isNullOrBlank()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 4.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFF3ECFC))
                        .border(1.dp, Color(0xFFD9C7F5), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "RECIPE CONTEXT ACTIVE",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryPurple
                        )
                        Text(
                            text = activeRecipe,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TitleDark
                        )
                    }
                    Text(
                        text = "Clear",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryPurple,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { viewModel.clearRecipeContext(context) }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // Chat Messages LazyColumn
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = uiState.introText,
                        fontSize = 13.sp,
                        color = SubtitleMuted,
                        lineHeight = 18.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                }

                // Quick Prompt Suggestion Chips (contextual if recipe is active, or practical starter topics)
                if (uiState.messages.size <= 3) {
                    item {
                        val suggestions = if (!uiState.activeDishContext.isNullOrBlank()) {
                            listOf(
                                "Can I add more spices?",
                                "Can I skip the green chilli?",
                                "Can I replace carrots?",
                                "How do I make the mint chutney?",
                                "Can I prepare the batter earlier?"
                            )
                        } else {
                            listOf(
                                "Can I add masalas to vegetables in besan chilla?",
                                "How do I prepare besan chilla with mint chutney?",
                                "Can I replace coriander with mint?",
                                "What can I eat when I feel bloated during my period?"
                            )
                        }
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            suggestions.forEach { prompt ->
                                SuggestionChip(prompt) {
                                    viewModel.onInputChanged(prompt)
                                    viewModel.onSendMessage()
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                }

                items(uiState.messages, key = { it.id }) { msg ->
                    ChatBubble(
                        message = msg,
                        isSpeaking = uiState.speakingMessageId == msg.id,
                        onToggleSpeak = { viewModel.onToggleSpeakMessage(msg) },
                        onImageClick = { uri -> viewModel.openImagePreview(uri) }
                    )
                }

                // Typing indicator bubble when AI is processing
                if (uiState.isLoading) {
                    item {
                        TypingIndicatorBubble()
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            // Live Voice Recording Banner
            AnimatedVisibility(
                visible = uiState.isListening || uiState.isProcessingSpeech,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                VoiceListeningIndicator(
                    isListening = uiState.isListening,
                    isProcessing = uiState.isProcessingSpeech,
                    languageName = uiState.selectedLanguage.displayName,
                    partialText = uiState.partialVoiceInput,
                    onStop = { viewModel.stopVoiceInput() },
                    onRetry = { viewModel.retryVoiceInput(context) },
                    onCancel = { viewModel.cancelVoiceInput() }
                )
            }

            // Attachment or Voice Error Banner
            val errorBanner = uiState.attachmentError ?: uiState.speechErrorMessage
            if (!errorBanner.isNullOrBlank()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFFEE2E2))
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = errorBanner,
                        fontSize = 11.sp,
                        color = Color(0xFF991B1B),
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Dismiss",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF991B1B),
                        modifier = Modifier.clickable {
                            viewModel.clearAttachmentError()
                            viewModel.dismissSpeechError()
                        }
                    )
                }
            }

            // Pending Attachment Preview Strip before sending
            val pendingAttachment = uiState.pendingAttachment
            if (pendingAttachment != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF7F2FD))
                        .border(1.dp, Color(0xFFE2D9F3))
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (pendingAttachment.context.kind == AttachmentKind.PHOTO) {
                        SubcomposeAsyncImage(
                            model = ImageRequest.Builder(context)
                                .data(pendingAttachment.uri)
                                .crossfade(true)
                                .build(),
                            contentDescription = pendingAttachment.context.displayName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(PrimaryPurple.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = when (pendingAttachment.context.kind) {
                                    AttachmentKind.PDF -> "PDF"
                                    AttachmentKind.TEXT_DOCUMENT -> "TXT"
                                    AttachmentKind.VIDEO -> "VID"
                                    else -> "FILE"
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryPurple
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = pendingAttachment.context.displayName,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = TitleDark
                        )
                        val kb = (pendingAttachment.context.sizeBytes / 1024L).coerceAtLeast(1L)
                        val meta = buildString {
                            append("$kb KB")
                            pendingAttachment.context.pageCount?.let { append(" · $it page${if (it == 1) "" else "s"}") }
                            pendingAttachment.context.mediaDurationMs?.let { append(" · ${(it / 1000L).coerceAtLeast(1L)}s") }
                        }
                        Text(text = meta, fontSize = 10.sp, color = SubtitleMuted)
                    }
                    Text(
                        text = "Remove",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFB91C1C),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { viewModel.clearPendingAttachment() }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // Bottom Message Input Bar with Attachment, Microphone and Send Buttons
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CardSurface)
                    .border(1.dp, FieldBorder)
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Attachment Button (Photo / Camera / PDF / TXT / Short Video)
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(SoftPurpleBg)
                            .border(1.dp, Color(0xFFE2D9F3), CircleShape)
                            .clickable { showAttachmentPicker = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_plus),
                            contentDescription = "Attach photo or document",
                            tint = PrimaryPurple,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    // Microphone Voice Input Button
                    VoiceInputButton(
                        isListening = uiState.isListening,
                        isProcessing = uiState.isProcessingSpeech,
                        onClick = {
                            if (uiState.isListening) {
                                viewModel.stopVoiceInput()
                            } else if (!uiState.isProcessingSpeech) {
                                val hasPermission = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.RECORD_AUDIO
                                ) == PackageManager.PERMISSION_GRANTED
                                if (hasPermission) {
                                    viewModel.startVoiceInput(context)
                                } else {
                                    recordAudioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            }
                        }
                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    OutlinedTextField(
                        value = uiState.currentInput,
                        onValueChange = { viewModel.onInputChanged(it) },
                        modifier = Modifier.weight(1f),
                        placeholder = {
                            Text(
                                text = "Ask in ${uiState.selectedLanguage.displayName} (type, attach, or 🎙)...",
                                fontSize = 12.sp,
                                color = SubtitleMuted
                            )
                        },
                        textStyle = TextStyle(
                            color = TitleDark,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Normal,
                            lineHeight = 20.sp
                        ),
                        shape = RoundedCornerShape(24.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TitleDark,
                            unfocusedTextColor = TitleDark,
                            cursorColor = PrimaryPurple,
                            focusedBorderColor = PrimaryPurple,
                            unfocusedBorderColor = FieldBorder,
                            focusedContainerColor = ElevatedCardSurface,
                            unfocusedContainerColor = ElevatedCardSurface,
                            focusedPlaceholderColor = SubtitleMuted,
                            unfocusedPlaceholderColor = SubtitleMuted
                        ),
                        singleLine = false,
                        minLines = 1,
                        maxLines = 4
                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    val canSend = (uiState.currentInput.trim().isNotEmpty() || uiState.pendingAttachment != null) && !uiState.isLoading
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(if (canSend) PrimaryPurple else Color(0xFFE2D9F3))
                            .clickable(enabled = canSend) { viewModel.onSendMessage() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_arrow_right),
                            contentDescription = "Send",
                            tint = if (canSend) Color.White else Color(0xFF9F92B8),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // Only display bottom navigation bar when keyboard is closed
        if (!isKeyboardOpen) {
            AppBottomNavigationBar(
                selectedTab = "Home",
                onTabSelected = onNavigateTab,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }

        // Language Selection Dialog
        if (uiState.isLanguageSelectorOpen) {
            LanguageSelectionDialog(
                currentLanguage = uiState.selectedLanguage,
                languages = LanguageCatalog.supportedLanguages,
                onSelectLanguage = { viewModel.onSelectLanguage(it) },
                onDismiss = { viewModel.onToggleLanguageSelector(false) }
            )
        }

        // Attachment Picker Dialog (Camera / Gallery / Document / Short Video)
        if (showAttachmentPicker) {
            AlertDialog(
                onDismissRequest = { showAttachmentPicker = false },
                containerColor = CardSurface,
                shape = RoundedCornerShape(18.dp),
                title = {
                    Text(
                        text = "Attach Food Photo or Document",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TitleDark
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Attach a meal or ingredient photo, PDF/TXT recipe, or short clip. Plain text documents are read locally; photo/PDF visual inspection requires a cloud API.",
                            fontSize = 12.sp,
                            color = SubtitleMuted,
                            lineHeight = 16.sp
                        )
                        AttachmentOptionRow("📷 Take Photo with Camera") {
                            showAttachmentPicker = false
                            val hasCam = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.CAMERA
                            ) == PackageManager.PERMISSION_GRANTED
                            if (hasCam) {
                                try {
                                    val uri = ChatAttachmentProcessor.createCameraCaptureUri(context)
                                    pendingCameraUri = uri
                                    takePictureLauncher.launch(uri)
                                } catch (_: Exception) {
                                    Toast.makeText(context, "Camera unavailable.", Toast.LENGTH_SHORT).show()
                                }
                            } else {
                                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                            }
                        }
                        AttachmentOptionRow("🖼 Choose Photo from Gallery") {
                            showAttachmentPicker = false
                            photoGalleryLauncher.launch("image/*")
                        }
                        AttachmentOptionRow("📄 Select Document (PDF, TXT, CSV)") {
                            showAttachmentPicker = false
                            documentPickerLauncher.launch(arrayOf("*/*"))
                        }
                        AttachmentOptionRow("🎬 Attach Short Video (MP4 / WebM)") {
                            showAttachmentPicker = false
                            videoPickerLauncher.launch(arrayOf("video/mp4", "video/webm"))
                        }
                    }
                },
                confirmButton = {},
                dismissButton = {
                    TextButton(onClick = { showAttachmentPicker = false }) {
                        Text("Cancel", color = SubtitleMuted)
                    }
                }
            )
        }

        // Full-Screen Image Preview Dialog when tapping attached photo in chat
        val previewUri = uiState.previewImageUri
        if (previewUri != null) {
            AlertDialog(
                onDismissRequest = { viewModel.closeImagePreview() },
                containerColor = CardSurface,
                title = { Text("Attached Photo Preview", fontSize = 15.sp, fontWeight = FontWeight.Bold) },
                text = {
                    SubcomposeAsyncImage(
                        model = ImageRequest.Builder(context).data(previewUri).build(),
                        contentDescription = "Attached photo preview",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 360.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                },
                confirmButton = {
                    TextButton(onClick = { viewModel.closeImagePreview() }) {
                        Text("Close", color = PrimaryPurple, fontWeight = FontWeight.Bold)
                    }
                }
            )
        }
    }
}

@Composable
private fun VoiceInputButton(
    isListening: Boolean,
    isProcessing: Boolean,
    onClick: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "mic_pulse")
    val pulseScale by if (isListening) {
        infiniteTransition.animateFloat(
            initialValue = 1f,
            targetValue = 1.18f,
            animationSpec = infiniteRepeatable(
                animation = tween(600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulse"
        )
    } else {
        remember { mutableStateOf(1f) }
    }

    val buttonBg = when {
        isListening -> Color(0xFFDC2626)
        isProcessing -> PrimaryPurple
        else -> BadgeBackground
    }

    Box(
        modifier = Modifier
            .size(44.dp)
            .scale(pulseScale)
            .clip(CircleShape)
            .background(buttonBg)
            .border(
                1.dp,
                if (isListening) Color(0xFFEF4444) else PrimaryPurple.copy(alpha = 0.3f),
                CircleShape
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(
                id = when {
                    isListening -> R.drawable.ic_stop
                    isProcessing -> R.drawable.ic_sparkles
                    else -> R.drawable.ic_mic
                }
            ),
            contentDescription = when {
                isListening -> "Stop Listening"
                isProcessing -> "Transcribing..."
                else -> "Voice Input"
            },
            tint = if (isListening || isProcessing) Color.White else PrimaryPurple,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun VoiceListeningIndicator(
    isListening: Boolean,
    isProcessing: Boolean,
    languageName: String,
    partialText: String?,
    onStop: () -> Unit,
    onRetry: () -> Unit,
    onCancel: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (isProcessing) Color(0xFFF5EEFD) else Color(0xFFFDF2F2))
            .border(1.dp, if (isProcessing) Color(0xFFD8B4FE) else Color(0xFFFCA5A5))
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(if (isProcessing) PrimaryPurple else Color(0xFFDC2626))
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isProcessing) "Transcribing $languageName speech..." else "Listening in $languageName (Speak now)...",
                        fontSize = 12.sp,
                        color = if (isProcessing) PrimaryPurple else Color(0xFF991B1B),
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isListening) {
                        Text(
                            text = "Done",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryPurple,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(BadgeBackground)
                                .clickable { onStop() }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Retry",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = SubtitleMuted,
                            modifier = Modifier
                                .clickable { onRetry() }
                                .padding(horizontal = 4.dp, vertical = 4.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    Text(
                        text = "Cancel",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFDC2626),
                        modifier = Modifier
                            .clickable { onCancel() }
                            .padding(4.dp)
                    )
                }
            }

            // Real-time live partial transcription feedback
            if (!partialText.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "“$partialText”",
                    fontSize = 13.sp,
                    fontStyle = FontStyle.Italic,
                    color = TitleDark,
                    fontWeight = FontWeight.Medium,
                    lineHeight = 18.sp
                )
            } else if (isListening) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Pauses up to 3 seconds supported. Tap 'Done' when finished.",
                    fontSize = 11.sp,
                    color = SubtitleMuted
                )
            }
        }
    }
}

@Composable
private fun LanguageSelectionDialog(
    currentLanguage: AppLanguage,
    languages: List<AppLanguage>,
    onSelectLanguage: (AppLanguage) -> Unit,
    onDismiss: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val filteredLanguages = remember(searchQuery) {
        if (searchQuery.isBlank()) languages
        else languages.filter {
            it.displayName.contains(searchQuery, ignoreCase = true) ||
                    it.nativeName.contains(searchQuery, ignoreCase = true) ||
                    it.code.contains(searchQuery, ignoreCase = true)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_language),
                    contentDescription = null,
                    tint = PrimaryPurple,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Select Chat Language",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = TitleDark
                )
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "CycleCare AI will speak and reply in your selected language.",
                    fontSize = 12.sp,
                    color = SubtitleMuted
                )
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search language...", fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryPurple,
                        unfocusedBorderColor = FieldBorder
                    ),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 280.dp)
                ) {
                    items(filteredLanguages, key = { it.code }) { lang ->
                        val isSelected = lang.code == currentLanguage.code
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) BadgeBackground else Color.Transparent)
                                .clickable { onSelectLanguage(lang) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = lang.fullLabel,
                                    fontSize = 14.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) PrimaryPurple else TitleDark
                                )
                                Text(
                                    text = "Code: ${lang.code} • Voice: ${lang.bcp47Tag}",
                                    fontSize = 10.sp,
                                    color = SubtitleMuted
                                )
                            }
                            if (isSelected) {
                                Text(
                                    text = "✓",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryPurple
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = PrimaryPurple, fontWeight = FontWeight.Bold)
            }
        },
        shape = RoundedCornerShape(16.dp),
        containerColor = CardSurface
    )
}

@Composable
private fun SuggestionChip(
    text: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(CardSurface)
            .border(1.dp, FieldBorder, RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 7.dp)
    ) {
        Text(
            text = text,
            fontSize = 12.sp,
            color = PrimaryPurple,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun AssistantHeader(
    subtitle: String,
    title: String,
    selectedLanguage: AppLanguage,
    onBackClick: () -> Unit,
    onLanguageClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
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
                .padding(horizontal = 10.dp)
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

        // Language Switcher Pill
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(14.dp))
                .background(BadgeBackground)
                .border(1.dp, PrimaryPurple.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
                .clickable { onLanguageClick() }
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_language),
                    contentDescription = "Language",
                    tint = PrimaryPurple,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = selectedLanguage.code.uppercase(),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryPurple
                )
            }
        }

        Spacer(modifier = Modifier.width(6.dp))

        TopBarOverflowMenu(
            screenName = "AI Assistant",
            onNavigateHome = onBackClick
        )
    }
}

@Composable
private fun AttachmentOptionRow(label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFF6F2FC))
            .border(1.dp, PrivacyCardBorder, RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TitleDark)
    }
}

@Composable
private fun ChatBubble(
    message: ChatMessage,
    isSpeaking: Boolean,
    onToggleSpeak: () -> Unit,
    onImageClick: (Uri) -> Unit = {}
) {
    val context = LocalContext.current
    val isAi = message.sender == "ai"
    val bubbleBg = if (isAi) Color.White else PrimaryPurple
    val defaultTextColor = if (isAi) TitleDark else CardSurface
    val borderColor = if (isAi) FieldBorder else PrimaryPurple

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isAi) Arrangement.Start else Arrangement.End
    ) {
        if (isAi) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(BadgeBackground),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_sparkles),
                    contentDescription = null,
                    tint = PrimaryPurple,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
        }

        Box(
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .clip(RoundedCornerShape(16.dp))
                .background(bubbleBg)
                .border(1.dp, borderColor, RoundedCornerShape(16.dp))
                .padding(14.dp)
        ) {
            Column {
                val attach = message.attachment
                if (attach != null) {
                    if (attach.context.kind == AttachmentKind.PHOTO) {
                        SubcomposeAsyncImage(
                            model = ImageRequest.Builder(context)
                                .data(attach.uri)
                                .crossfade(true)
                                .build(),
                            contentDescription = attach.context.displayName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onImageClick(attach.uri) }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    } else {
                        val badgeLabel = when (attach.context.kind) {
                            AttachmentKind.PDF -> "PDF · ${attach.context.pageCount ?: 1}p"
                            AttachmentKind.TEXT_DOCUMENT -> "TEXT DOC"
                            AttachmentKind.VIDEO -> "VIDEO"
                            else -> "FILE"
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White.copy(alpha = 0.16f))
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "📎 $badgeLabel: ${attach.context.displayName}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = defaultTextColor
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                }
                if (isAi) {
                    Text(
                        text = renderMarkdownText(message.text, defaultTextColor),
                        fontSize = 14.sp,
                        lineHeight = 21.sp
                    )
                } else {
                    Text(
                        text = message.text,
                        fontSize = 14.sp,
                        color = defaultTextColor,
                        lineHeight = 20.sp
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Audio Read-Aloud Speaker Button for AI messages
                    if (isAi) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSpeaking) SoftPurpleBg else Color(0xFFF5F3F8))
                                .clickable { onToggleSpeak() }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                painter = painterResource(
                                    id = if (isSpeaking) R.drawable.ic_stop else R.drawable.ic_volume_up
                                ),
                                contentDescription = if (isSpeaking) "Stop Speech" else "Read Aloud",
                                tint = if (isSpeaking) PrimaryPurple else PrimaryPurple,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isSpeaking) "Speaking..." else "Listen",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (isSpeaking) PrimaryPurple else PrimaryPurple
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }

                    Text(
                        text = message.timestamp,
                        fontSize = 10.sp,
                        color = if (isAi) SubtitleMuted else CardSurface.copy(alpha = 0.75f)
                    )
                }
            }
        }
    }
}

@Composable
private fun TypingIndicatorBubble() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(BadgeBackground),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_sparkles),
                contentDescription = null,
                tint = PrimaryPurple,
                modifier = Modifier.size(16.dp)
            )
        }
        Spacer(modifier = Modifier.width(8.dp))

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(CardSurface)
                .border(1.dp, FieldBorder, RoundedCornerShape(16.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Text(
                text = "CycleCare AI is writing a response...",
                fontSize = 13.sp,
                fontStyle = FontStyle.Italic,
                color = SubtitleMuted
            )
        }
    }
}

private fun renderMarkdownText(text: String, defaultColor: Color) = buildAnnotatedString {
    val parts = text.split("**")
    var isBold = false
    for (part in parts) {
        if (isBold) {
            pushStyle(SpanStyle(fontWeight = FontWeight.Bold, color = TitleDark))
            append(part)
            pop()
        } else {
            pushStyle(SpanStyle(color = defaultColor))
            append(part)
            pop()
        }
        isBold = !isBold
    }
}
