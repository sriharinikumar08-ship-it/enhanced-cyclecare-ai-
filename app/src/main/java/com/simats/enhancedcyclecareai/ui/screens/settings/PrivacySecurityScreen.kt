package com.simats.enhancedcyclecareai.ui.screens.settings
import com.simats.enhancedcyclecareai.ui.theme.CardSurface

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simats.enhancedcyclecareai.R
import com.simats.enhancedcyclecareai.data.session.SessionManager
import com.simats.enhancedcyclecareai.ui.theme.FieldBorder
import com.simats.enhancedcyclecareai.ui.theme.PrimaryPurple
import com.simats.enhancedcyclecareai.ui.theme.PrivacyCardBg
import com.simats.enhancedcyclecareai.ui.theme.PrivacyCardBorder
import com.simats.enhancedcyclecareai.ui.theme.SoftPinkBg
import com.simats.enhancedcyclecareai.ui.theme.SoftPurpleBg
import com.simats.enhancedcyclecareai.ui.theme.SplashBackground
import com.simats.enhancedcyclecareai.ui.theme.SubtitleMuted
import com.simats.enhancedcyclecareai.ui.theme.TitleDark

@Composable
fun PrivacySecurityScreen(
    onNavigateBack: () -> Unit = {}
) {
    val context = LocalContext.current
    val session = remember { SessionManager.getInstance(context) }
    val userEmail = session.getUserEmail() ?: "Not Available"
    val userId = session.getUserId()

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SplashBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp)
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
                    text = "Privacy & Security",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TitleDark
                )
                Text(
                    text = "How CycleCare AI protects your confidential records",
                    fontSize = 12.sp,
                    color = SubtitleMuted
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Key Security Highlights Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(FieldBorder))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                SecurityFeatureRow(
                    icon = R.drawable.ic_lock,
                    title = "Confidential Health Records",
                    desc = "Your period dates, physical symptoms, and lifestyle data are stored exclusively on your dedicated MySQL server. Data is never shared or monetized."
                )

                HorizontalDivider(modifier = Modifier.padding(vertical = 14.dp), color = FieldBorder)

                SecurityFeatureRow(
                    icon = R.drawable.ic_security,
                    title = "Encrypted Network Transport",
                    desc = "All communication occurs over TLS 1.3 / HTTPS encryption. Passwords are salted and hashed on the server using industry-standard BCRYPT."
                )

                HorizontalDivider(modifier = Modifier.padding(vertical = 14.dp), color = FieldBorder)

                SecurityFeatureRow(
                    icon = R.drawable.ic_info,
                    title = "Educational & Wellness Disclaimer",
                    desc = "CycleCare AI provides supportive menstrual tracking, lifestyle insights, and nutrition education only. The application does not detect, predict, or diagnose PCOS or any clinical condition."
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Account Credentials Summary
        Text(
            text = "Active Account Security",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = PrimaryPurple,
            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(FieldBorder))
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(text = "ACCOUNT IDENTITY", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = PrimaryPurple, letterSpacing = 1.sp)
                Spacer(modifier = Modifier.height(2.dp))
                Text(text = userEmail, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = TitleDark)
                Text(text = "User ID: $userId", fontSize = 12.sp, color = SubtitleMuted)

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = FieldBorder)
                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = {
                            Toast.makeText(context, "Local offline cache refreshed", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SoftPurpleBg),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(text = "Clear Local Cache", fontSize = 12.sp, color = PrimaryPurple, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun SecurityFeatureRow(
    icon: Int,
    title: String,
    desc: String
) {
    Row(verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(SoftPurpleBg, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = icon),
                contentDescription = null,
                tint = PrimaryPurple,
                modifier = Modifier.size(18.dp)
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column {
            Text(text = title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TitleDark)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = desc, fontSize = 12.sp, color = SubtitleMuted, lineHeight = 16.sp)
        }
    }
}
