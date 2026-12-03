package com.simats.enhancedcyclecareai.ui.screens.settings

import android.widget.Toast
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simats.enhancedcyclecareai.BuildConfig
import com.simats.enhancedcyclecareai.R
import com.simats.enhancedcyclecareai.ui.components.AppBottomNavigationBar
import com.simats.enhancedcyclecareai.data.session.SessionManager
import com.simats.enhancedcyclecareai.ui.theme.AppThemeState
import com.simats.enhancedcyclecareai.ui.theme.BabyPinkPrimary
import com.simats.enhancedcyclecareai.ui.theme.CardSurface
import com.simats.enhancedcyclecareai.ui.theme.FieldBorder
import com.simats.enhancedcyclecareai.ui.theme.PrimaryPurple
import com.simats.enhancedcyclecareai.ui.theme.PrivacyCardBg
import com.simats.enhancedcyclecareai.ui.theme.PrivacyCardBorder
import com.simats.enhancedcyclecareai.ui.theme.SoftPurpleBg
import com.simats.enhancedcyclecareai.ui.theme.SplashBackground
import com.simats.enhancedcyclecareai.ui.theme.SubtitleMuted
import com.simats.enhancedcyclecareai.ui.theme.TitleDark

@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit = {},
    onNavigateToPrivacy: () -> Unit = {},
    onNavigateToAbout: () -> Unit = {},
    onNavigateToScreenDirectory: () -> Unit = {},
    onNavigateTab: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val session = remember { SessionManager.getInstance(context) }

    val isDarkMode = AppThemeState.isDarkMode
    var notificationsEnabled by remember { mutableStateOf(session.isNotificationsEnabled()) }
    var periodReminders by remember { mutableStateOf(session.isPeriodRemindersEnabled()) }
    var ovulationReminders by remember { mutableStateOf(session.isOvulationRemindersEnabled()) }
    var showChangePasswordDialog by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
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

        // Top App Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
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

            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Text(
                    text = "App Settings",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TitleDark
                )
                Text(
                    text = "Customize your CycleCare AI experience",
                    fontSize = 12.sp,
                    color = SubtitleMuted
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Section 1: Appearance & Theme
        SettingsSectionHeader(title = "Appearance & Theme")

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(FieldBorder))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Choose Theme",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TitleDark
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Select Light Baby Pink or comfortable Dark Mode with pink accents.",
                    fontSize = 12.sp,
                    color = SubtitleMuted
                )
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ThemeOptionCard(
                        title = "Light Mode",
                        subtitle = "Soft Baby Pink",
                        previewBg = Color(0xFFFFF5F9),
                        previewAccent = BabyPinkPrimary,
                        isSelected = !isDarkMode,
                        onClick = {
                            AppThemeState.setDarkMode(context, false)
                            Toast.makeText(context, "Light Baby Pink mode active", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.weight(1f)
                    )
                    ThemeOptionCard(
                        title = "Dark Mode",
                        subtitle = "Night Rose Pink",
                        previewBg = Color(0xFF150E13),
                        previewAccent = BabyPinkPrimary,
                        isSelected = isDarkMode,
                        onClick = {
                            AppThemeState.setDarkMode(context, true)
                            Toast.makeText(context, "Dark mode with pink accents active", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.weight(1f)
                    )
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = FieldBorder)

                SettingSwitchRow(
                    title = "Dark Mode Switch",
                    subtitle = if (isDarkMode) "Dark Rose theme enabled" else "Light Baby Pink theme enabled",
                    checked = isDarkMode,
                    onCheckedChange = { enabled ->
                        AppThemeState.setDarkMode(context, enabled)
                        Toast.makeText(
                            context,
                            if (enabled) "Dark mode saved" else "Light Baby Pink mode saved",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Section 2: Notifications & Reminders
        SettingsSectionHeader(title = "Notifications & Reminders")

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(FieldBorder))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                SettingSwitchRow(
                    title = "Push Notifications",
                    subtitle = "Master switch for health alerts and tracking reminders",
                    checked = notificationsEnabled,
                    onCheckedChange = {
                        notificationsEnabled = it
                        session.setNotificationsEnabled(it)
                        Toast.makeText(context, "Notification preference saved locally", Toast.LENGTH_SHORT).show()
                    }
                )

                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = FieldBorder)

                SettingSwitchRow(
                    title = "Period Prediction Reminders",
                    subtitle = "Receive notifications 2 days prior to anticipated cycle start",
                    checked = periodReminders,
                    enabled = notificationsEnabled,
                    onCheckedChange = {
                        periodReminders = it
                        session.setPeriodRemindersEnabled(it)
                        Toast.makeText(context, "Period reminder saved locally", Toast.LENGTH_SHORT).show()
                    }
                )

                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = FieldBorder)

                SettingSwitchRow(
                    title = "Ovulation & Fertility Window",
                    subtitle = "Estimated fertile window reminders based on cycle logs",
                    checked = ovulationReminders,
                    enabled = notificationsEnabled,
                    onCheckedChange = {
                        ovulationReminders = it
                        session.setOvulationRemindersEnabled(it)
                        Toast.makeText(context, "Fertility reminder saved locally", Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Section 3: Information & Privacy
        SettingsSectionHeader(title = "Account & Security")

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(FieldBorder))
        ) {
            Column(modifier = Modifier.padding(vertical = 8.dp)) {
                SettingActionRow(
                    title = "Update Password",
                    subtitle = "Change your account password securely",
                    onClick = { showChangePasswordDialog = true }
                )

                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = FieldBorder)

                SettingActionRow(
                    title = "Privacy & Security Policy",
                    subtitle = "Learn how your health data is encrypted and protected",
                    onClick = onNavigateToPrivacy
                )

                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = FieldBorder)

                SettingActionRow(
                    title = "About CycleCare AI",
                    subtitle = "Version, developer information and architecture",
                    onClick = onNavigateToAbout
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Local Storage Notice Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = PrivacyCardBg),
            border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(PrivacyCardBorder))
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_lock),
                    contentDescription = null,
                    tint = PrimaryPurple,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Preferences configured here are stored privately on your local device and remain active across sessions.",
                    fontSize = 12.sp,
                    color = SubtitleMuted,
                    lineHeight = 16.sp
                )
            }
        }

        if (BuildConfig.DEBUG) {
            Spacer(modifier = Modifier.height(20.dp))
            SettingsSectionHeader(title = "Developer Tools (Debug Only)")
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(FieldBorder))
            ) {
                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    SettingActionRow(
                        title = "Screen Directory",
                        subtitle = "Browse and preview all 21 app screens",
                        onClick = onNavigateToScreenDirectory
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))
        }

        AppBottomNavigationBar(
            selectedTab = "Home",
            onTabSelected = onNavigateTab,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }

    if (showChangePasswordDialog) {
        ChangePasswordDialog(
            onDismiss = { showChangePasswordDialog = false }
        )
    }
}

@Composable
private fun SettingsSectionHeader(title: String) {
    Text(
        text = title,
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
        color = PrimaryPurple,
        modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
    )
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (enabled) TitleDark else SubtitleMuted
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = SubtitleMuted,
                lineHeight = 16.sp
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = PrimaryPurple,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = Color(0xFFD8D2E1)
            )
        )
    }
}

@Composable
private fun SettingActionRow(
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = TitleDark
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = SubtitleMuted
            )
        }
        Icon(
            painter = painterResource(id = R.drawable.ic_arrow_right),
            contentDescription = null,
            tint = SubtitleMuted,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
private fun ThemeOptionCard(
    title: String,
    subtitle: String,
    previewBg: Color,
    previewAccent: Color,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (isSelected) SoftPurpleBg else CardSurface)
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) PrimaryPurple else FieldBorder,
                shape = RoundedCornerShape(14.dp)
            )
            .clickable { onClick() }
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(previewBg)
                        .border(1.dp, FieldBorder, RoundedCornerShape(6.dp))
                )
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(previewAccent)
                )
            }
            if (isSelected) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_check_circle),
                    contentDescription = "Selected",
                    tint = PrimaryPurple,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = title,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = TitleDark
        )
        Text(
            text = subtitle,
            fontSize = 11.sp,
            color = SubtitleMuted
        )
    }
}
