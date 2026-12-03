package com.simats.enhancedcyclecareai.ui.screens.support
import com.simats.enhancedcyclecareai.ui.theme.CardSurface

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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simats.enhancedcyclecareai.R
import com.simats.enhancedcyclecareai.data.api.ApiConfig
import com.simats.enhancedcyclecareai.ui.theme.FieldBorder
import com.simats.enhancedcyclecareai.ui.theme.PrimaryPurple
import com.simats.enhancedcyclecareai.ui.theme.SoftPurpleBg
import com.simats.enhancedcyclecareai.ui.theme.SplashBackground
import com.simats.enhancedcyclecareai.ui.theme.SubtitleMuted
import com.simats.enhancedcyclecareai.ui.theme.TitleDark

@Composable
fun AboutAppScreen(
    onNavigateBack: () -> Unit = {}
) {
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
                    text = "About CycleCare AI",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TitleDark
                )
                Text(
                    text = "System specifications & project information",
                    fontSize = 12.sp,
                    color = SubtitleMuted
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // App Logo & Title Header Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = SoftPurpleBg)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .background(PrimaryPurple, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_water_drop),
                        contentDescription = "CycleCare AI",
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Enhanced CycleCare AI",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TitleDark
                )

                Text(
                    text = "Personalized Menstrual Health & Supportive Care",
                    fontSize = 12.sp,
                    color = PrimaryPurple,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Version 1.0.0 · Build 2026.11",
                    fontSize = 11.sp,
                    color = SubtitleMuted
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // System Architecture & Specs
        Text(
            text = "Architecture & Specifications",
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
            Column(modifier = Modifier.padding(16.dp)) {
                SpecRow(label = "Platform", value = "Android (Kotlin + Jetpack Compose)")
                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = FieldBorder)

                SpecRow(label = "Backend Stack", value = "PHP + MySQL (XAMPP Server)")
                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = FieldBorder)

                SpecRow(label = "Network Layer", value = "Retrofit 2 + OkHttp (HTTPS Tunnel)")
                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = FieldBorder)

                SpecRow(label = "Backend Host", value = ApiConfig.TUNNEL_BASE)
                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = FieldBorder)

                SpecRow(label = "Institution", value = "SIMATS Engineering Research")
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Key Modules Summary
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(FieldBorder))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Key Functional Modules",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TitleDark
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "• Cycle & Symptom Tracking (Batches 1–6)\n" +
                            "• Two-Tier Experience: General Menstrual Health & PCOS Supportive Care (Batches 7–12)\n" +
                            "• Personalized Nutrition & Guidance (Batch 13)\n" +
                            "• Progress Monitoring & Health Reports (Batch 14)\n" +
                            "• Smart Reminders & Notifications (Batch 15)\n" +
                            "• Navigation Drawer & Security Settings (Batch 16)",
                    fontSize = 12.sp,
                    color = SubtitleMuted,
                    lineHeight = 18.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))
    }
}

@Composable
private fun SpecRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, fontSize = 13.sp, color = SubtitleMuted)
        Text(
            text = value,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = TitleDark,
            maxLines = 1
        )
    }
}
