package com.simats.enhancedcyclecareai.ui.navigation
import com.simats.enhancedcyclecareai.ui.theme.CardSurface

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Divider
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simats.enhancedcyclecareai.R
import com.simats.enhancedcyclecareai.data.session.SessionManager
import com.simats.enhancedcyclecareai.ui.theme.BadgeBackground
import com.simats.enhancedcyclecareai.ui.theme.FieldBorder
import com.simats.enhancedcyclecareai.ui.theme.PrimaryPurple
import com.simats.enhancedcyclecareai.ui.theme.PrimaryPurpleDark
import com.simats.enhancedcyclecareai.ui.theme.SoftPurpleBg
import com.simats.enhancedcyclecareai.ui.theme.SplashBackground
import com.simats.enhancedcyclecareai.ui.theme.SubtitleMuted
import com.simats.enhancedcyclecareai.ui.theme.TealAccent
import com.simats.enhancedcyclecareai.ui.theme.TitleDark

data class DrawerMenuItem(
    val id: String,
    val title: String,
    val iconResId: Int,
    val destination: NavDestination?,
    val badge: String? = null,
    val badgeColor: Color = PrimaryPurple,
    val isDestructive: Boolean = false
)

@Composable
fun AppDrawerContent(
    currentDestination: NavDestination,
    onNavigate: (NavDestination) -> Unit,
    onLogoutClick: () -> Unit,
    onUpdatePasswordClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val sessionManager = remember { SessionManager.getInstance(context) }
    val fullName = sessionManager.getUserFullName()?.ifBlank { null } ?: "CycleCare User"
    val email = sessionManager.getUserEmail()?.ifBlank { null } ?: "user@cyclecare.ai"
    val userId = sessionManager.getUserId()
    val isPcos = sessionManager.hasConfirmedPcosDiagnosis()

    val menuItems = listOf(
        DrawerMenuItem("profile", "My Profile", R.drawable.ic_person, NavDestination.HealthProfile),
        DrawerMenuItem("exercise", if (isPcos) "PCOS Physical Activity" else "Physical Activity & Wellness", R.drawable.ic_lifestyle, NavDestination.ExerciseGuidance),
        DrawerMenuItem("settings", "Settings", R.drawable.ic_sliders, NavDestination.Settings, badge = "New"),
        DrawerMenuItem("update_password", "Update Password", R.drawable.ic_lock, null),
        DrawerMenuItem("reminders", "Notifications & Reminders", R.drawable.ic_bell, NavDestination.SmartReminders),
        DrawerMenuItem("preferences", "Health Preferences", R.drawable.ic_sparkles, NavDestination.DietaryPreferences),
        DrawerMenuItem("sync", "Cycle Data Backup & Sync", R.drawable.ic_refresh, NavDestination.BackupSync, badge = "Cloud"),
        DrawerMenuItem("reports", "Health Reports", R.drawable.ic_progress_tab, NavDestination.HealthReport),
        DrawerMenuItem("privacy", "Privacy & Security", R.drawable.ic_privacy_eye, NavDestination.PrivacySecurity),
        DrawerMenuItem("emergency", "Emergency Health Information", R.drawable.ic_clock_alert, NavDestination.EmergencyHealth, badge = "SOS", badgeColor = Color(0xFFD32F2F)),
        DrawerMenuItem("help", "Help & Support", R.drawable.ic_doctor, NavDestination.HelpSupport),
        DrawerMenuItem("disclaimer", "Medical Disclaimer", R.drawable.ic_clipboard_info, NavDestination.MedicalDisclaimer),
        DrawerMenuItem("about", "About CycleCare AI", R.drawable.ic_splash_logo, NavDestination.AboutApp, badge = "v1.0"),
        DrawerMenuItem("logout", "Logout", R.drawable.ic_logout, null, isDestructive = true)
    )

    Column(
        modifier = modifier
            .fillMaxHeight()
            .width(320.dp)
            .background(CardSurface)
    ) {
        // --- Drawer Header ---
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(SoftPurpleBg)
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(CardSurface)
                        .padding(6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_splash_logo),
                        contentDescription = "Logo",
                        tint = Color.Unspecified,
                        modifier = Modifier.size(32.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "CycleCare AI",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryPurpleDark
                    )
                    Text(
                        text = "Menstrual Health & AI Insights",
                        fontSize = 11.sp,
                        color = SubtitleMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // User Profile Card in Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(CardSurface)
                    .clickable {
                        onNavigate(NavDestination.HealthProfile)
                    }
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(BadgeBackground),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = fullName.take(1).uppercase(),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryPurple
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = fullName,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TitleDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = email,
                        fontSize = 11.sp,
                        color = SubtitleMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (userId != -1) {
                        Text(
                            text = "User #$userId",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TealAccent
                        )
                    }
                }
                Icon(
                    painter = painterResource(id = R.drawable.ic_chevron_right),
                    contentDescription = "View Profile",
                    tint = SubtitleMuted,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        HorizontalDivider(color = FieldBorder, thickness = 1.dp)

        // --- Drawer Menu Items List ---
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(vertical = 8.dp, horizontal = 12.dp)
        ) {
            menuItems.forEach { item ->
                val isSelected = item.destination != null && item.destination == currentDestination
                val itemBg = if (isSelected) SoftPurpleBg else Color.Transparent
                val itemTextColor = if (item.isDestructive) Color(0xFFD32F2F) else if (isSelected) PrimaryPurple else TitleDark
                val itemIconTint = if (item.isDestructive) Color(0xFFD32F2F) else if (isSelected) PrimaryPurple else SubtitleMuted

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(itemBg)
                        .clickable {
                            if (item.isDestructive) {
                                onLogoutClick()
                            } else if (item.id == "update_password") {
                                onUpdatePasswordClick()
                            } else if (item.destination != null) {
                                onNavigate(item.destination)
                            }
                        }
                        .padding(horizontal = 14.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(id = item.iconResId),
                        contentDescription = item.title,
                        tint = itemIconTint,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Text(
                        text = item.title,
                        fontSize = 14.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = itemTextColor,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (item.badge != null) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(item.badgeColor.copy(alpha = 0.12f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = item.badge,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = item.badgeColor
                            )
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = FieldBorder, thickness = 1.dp)

        // --- Drawer Footer ---
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(SplashBackground)
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            Text(
                text = "Enhanced CycleCare AI v1.0.0",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = SubtitleMuted
            )
            Text(
                text = "Autonomous Menstrual Health Engine",
                fontSize = 10.sp,
                color = SubtitleMuted.copy(alpha = 0.8f)
            )
        }
    }
}
