package com.simats.enhancedcyclecareai.ui.screens.onboarding



import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simats.enhancedcyclecareai.R
import com.simats.enhancedcyclecareai.ui.theme.AppThemeState
import com.simats.enhancedcyclecareai.ui.theme.BabyPinkDeep
import com.simats.enhancedcyclecareai.ui.theme.BabyPinkPrimary
import com.simats.enhancedcyclecareai.ui.theme.PrimaryPurpleDark
import com.simats.enhancedcyclecareai.ui.theme.SubtitleMuted
import com.simats.enhancedcyclecareai.ui.theme.TitleDark

/**
 * Branded Light Baby Pink (and Dark Rose) Splash Screen for CycleCare AI.
 */
@Composable
fun SplashScreen(
    modifier: Modifier = Modifier
) {
    val isDark = AppThemeState.isDarkMode
    val splashGradient = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFF150E13),
                Color(0xFF261520),
                Color(0xFF3A1E2F),
                Color(0xFF4F273F)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFFFFF5F9),
                Color(0xFFFDE6F0),
                Color(0xFFFAD3E5),
                BabyPinkPrimary
            )
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(splashGradient)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Main Center Content
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Clean white circular container framing the rose-pink Bloom + Cycle icon
            Box(
                modifier = Modifier
                    .size(136.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(
                        3.dp,
                        if (isDark) BabyPinkPrimary.copy(alpha = 0.55f) else BabyPinkDeep.copy(alpha = 0.25f),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_splash_logo),
                    contentDescription = "CycleCare AI Logo",
                    modifier = Modifier.size(98.dp)
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // App Title
            Text(
                text = "CycleCare AI",
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                color = TitleDark,
                letterSpacing = 0.5.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Subtitle
            Text(
                text = "Smart Menstrual Health & Nutrition\nGuidance",
                fontSize = 15.sp,
                fontWeight = FontWeight.Normal,
                color = SubtitleMuted,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp
            )

            Spacer(modifier = Modifier.height(36.dp))

            // Animated Onboarding Dots
            AnimatedDotsIndicator(isDark = isDark)
        }

        // Bottom Tagline Badge
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 36.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(if (isDark) Color.White.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.72f))
                .border(
                    1.dp,
                    if (isDark) BabyPinkPrimary.copy(alpha = 0.35f) else BabyPinkDeep.copy(alpha = 0.32f),
                    RoundedCornerShape(20.dp)
                )
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text(
                text = "A LITTLE MORE IN TUNE WITH YOU",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isDark) Color.White else PrimaryPurpleDark,
                letterSpacing = 1.8.sp
            )
        }
    }
}

@Composable
private fun AnimatedDotsIndicator(isDark: Boolean) {
    val infiniteTransition = rememberInfiniteTransition(label = "dotsTransition")

    val alpha1 by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot1Alpha"
    )

    val alpha2 by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 600, delayMillis = 200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot2Alpha"
    )

    val alpha3 by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 600, delayMillis = 400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot3Alpha"
    )

    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .alpha(alpha1)
                .clip(CircleShape)
                .background(if (isDark) BabyPinkPrimary else BabyPinkDeep)
        )
        Box(
            modifier = Modifier
                .size(8.dp)
                .alpha(alpha2)
                .clip(CircleShape)
                .background(if (isDark) Color(0xFFE8A4C4) else Color(0xFFDF82AE))
        )
        Box(
            modifier = Modifier
                .size(8.dp)
                .alpha(alpha3)
                .clip(CircleShape)
                .background(if (isDark) Color(0xFF9F5A7B) else Color(0xFFF3B5D1))
        )
    }
}

@Preview(showBackground = true)
@Composable
fun SplashScreenPreview() {
    SplashScreen()
}
