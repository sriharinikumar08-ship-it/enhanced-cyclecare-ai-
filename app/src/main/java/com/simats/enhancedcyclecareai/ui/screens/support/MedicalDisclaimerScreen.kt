package com.simats.enhancedcyclecareai.ui.screens.support
import com.simats.enhancedcyclecareai.ui.theme.CardSurface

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simats.enhancedcyclecareai.R
import com.simats.enhancedcyclecareai.ui.theme.FieldBorder
import com.simats.enhancedcyclecareai.ui.theme.PrimaryPurple
import com.simats.enhancedcyclecareai.ui.theme.PrivacyCardBg
import com.simats.enhancedcyclecareai.ui.theme.PrivacyCardBorder
import com.simats.enhancedcyclecareai.ui.theme.SplashBackground
import com.simats.enhancedcyclecareai.ui.theme.SubtitleMuted
import com.simats.enhancedcyclecareai.ui.theme.TitleDark

@Composable
fun MedicalDisclaimerScreen(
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
                    text = "Medical Disclaimer",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TitleDark
                )
                Text(
                    text = "Important regulatory & health guidance",
                    fontSize = 12.sp,
                    color = SubtitleMuted
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Prominent Notice Banner
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = PrivacyCardBg),
            border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(PrivacyCardBorder))
        ) {
            Row(
                modifier = Modifier.padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(PrimaryPurple, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_info),
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(
                        text = "Assistive Health Tool Only",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TitleDark
                    )
                    Text(
                        text = "CycleCare AI is not a medical diagnostic device.",
                        fontSize = 12.sp,
                        color = SubtitleMuted
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Comprehensive Points Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(FieldBorder))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                DisclaimerParagraph(
                    number = "1",
                    title = "No Doctor-Patient Relationship",
                    body = "The use of Enhanced CycleCare AI does not establish a doctor-patient relationship. All content, recommendations, meal suggestions, and pattern analyses are provided solely for educational, tracking, and personal wellness purposes."
                )

                HorizontalDivider(modifier = Modifier.padding(vertical = 14.dp), color = FieldBorder)

                DisclaimerParagraph(
                    number = "2",
                    title = "Guidance Is Educational & Supportive",
                    body = "CycleCare AI provides supportive wellness, nutrition, and movement guidance based on self-reported logs. It does not predict, detect, or diagnose PCOS or any clinical condition, and does not replace medical advice."
                )

                HorizontalDivider(modifier = Modifier.padding(vertical = 14.dp), color = FieldBorder)

                DisclaimerParagraph(
                    number = "3",
                    title = "Consult Certified Physicians",
                    body = "Always consult a licensed gynecologist, obstetrician, endocrinologist, or qualified medical practitioner regarding any symptoms, pain, bleeding irregularities, or medication decisions."
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onNavigateBack,
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)
        ) {
            Text("I Understand & Acknowledge", fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun DisclaimerParagraph(
    number: String,
    title: String,
    body: String
) {
    Row(verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .background(PrimaryPurple, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(text = number, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column {
            Text(text = title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TitleDark)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = body, fontSize = 12.sp, color = SubtitleMuted, lineHeight = 16.sp)
        }
    }
}
