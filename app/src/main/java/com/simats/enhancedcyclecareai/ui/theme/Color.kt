package com.simats.enhancedcyclecareai.ui.theme

import androidx.compose.ui.graphics.Color

val BabyPinkPrimary = Color(0xFFEFA6C8)
val BabyPinkDeep = Color(0xFFD15F95)
val BabyPinkDeepDarkMode = Color(0xFFE676AB)

val Purple80 = Color(0xFFEFA6C8)
val PurpleGrey80 = Color(0xFFD8B4C6)
val Pink80 = Color(0xFFF6C6DD)

val Purple40 = Color(0xFFD15F95)
val PurpleGrey40 = Color(0xFF8C6376)
val Pink40 = Color(0xFFEFA6C8)

// Reactive Full-App Light Baby Pink & Dark Rose-Plum Palette
val SplashBackground: Color
    get() = if (AppThemeState.isDarkMode) Color(0xFF150E13) else Color(0xFFFFF5F9)

val CardSurface: Color
    get() = if (AppThemeState.isDarkMode) Color(0xFF21161D) else Color(0xFFFFFFFF)

val ElevatedCardSurface: Color
    get() = if (AppThemeState.isDarkMode) Color(0xFF2A1B24) else Color(0xFFFFEEF5)

val PrimaryPurple: Color
    get() = if (AppThemeState.isDarkMode) Color(0xFFE676AB) else Color(0xFFD15F95)

val PrimaryPurpleDark: Color
    get() = if (AppThemeState.isDarkMode) Color(0xFFF8C4DC) else Color(0xFF9E3568)

val TitleDark: Color
    get() = if (AppThemeState.isDarkMode) Color(0xFFFBEFF4) else Color(0xFF3A1D2B)

val SubtitleMuted: Color
    get() = if (AppThemeState.isDarkMode) Color(0xFFCFAABB) else Color(0xFF7B5668)

val TaglineMuted: Color
    get() = if (AppThemeState.isDarkMode) Color(0xFF9F7D8E) else Color(0xFFA37D90)

val BadgeBackground: Color
    get() = if (AppThemeState.isDarkMode) Color(0xFF38212F) else Color(0xFFFCE2EE)

val BadgeText: Color
    get() = if (AppThemeState.isDarkMode) Color(0xFFF7C1DA) else Color(0xFF9E3568)

val IllustrationCardBg: Color
    get() = if (AppThemeState.isDarkMode) Color(0xFF331E2A) else Color(0xFFFCE2EE)

val FeatureCardBg: Color
    get() = if (AppThemeState.isDarkMode) Color(0xFF281A23) else Color(0xFFFFEEF5)

val TealAccent: Color
    get() = if (AppThemeState.isDarkMode) Color(0xFF6AD0CA) else Color(0xFF298A86)

val PrivacyCardBg: Color
    get() = if (AppThemeState.isDarkMode) Color(0xFF2C1B26) else Color(0xFFFFEAF3)

val PrivacyCardBorder: Color
    get() = if (AppThemeState.isDarkMode) Color(0xFF5A354A) else Color(0xFFF4C4DA)

val FieldBorder: Color
    get() = if (AppThemeState.isDarkMode) Color(0xFF492C3D) else Color(0xFFF2D2E2)

val MintCardBg: Color
    get() = if (AppThemeState.isDarkMode) Color(0xFF192B2A) else Color(0xFFEBF7F5)

val SoftPinkBg: Color
    get() = if (AppThemeState.isDarkMode) Color(0xFF3D202E) else Color(0xFFFDE4EF)

val SoftPurpleBg: Color
    get() = if (AppThemeState.isDarkMode) Color(0xFF351F2D) else Color(0xFFFCE0EE)

val SoftGreenBg: Color
    get() = if (AppThemeState.isDarkMode) Color(0xFF192C21) else Color(0xFFECF7F0)

val WarmNoticeBg: Color
    get() = if (AppThemeState.isDarkMode) Color(0xFF2E2216) else Color(0xFFFFF6EA)

val WarmNoticeBorder: Color
    get() = if (AppThemeState.isDarkMode) Color(0xFF5D4323) else Color(0xFFF7DCB4)

val WarmNoticeText: Color
    get() = if (AppThemeState.isDarkMode) Color(0xFFF7CF92) else Color(0xFF7D520A)

val ErrorBannerBg: Color
    get() = if (AppThemeState.isDarkMode) Color(0xFF3A1A21) else Color(0xFFFFF0F2)

val ErrorBannerBorder: Color
    get() = if (AppThemeState.isDarkMode) Color(0xFF6F2E3D) else Color(0xFFF8C6CE)

val ErrorBannerText: Color
    get() = if (AppThemeState.isDarkMode) Color(0xFFFFB4C0) else Color(0xFFB91C1C)

val DotPurplePrimary: Color
    get() = Color(0xFFEFA6C8)

val DotPurpleSecondary: Color
    get() = if (AppThemeState.isDarkMode) Color(0xFF7D4963) else Color(0xFFF4C3DA)

val DotPurpleLight: Color
    get() = if (AppThemeState.isDarkMode) Color(0xFF4A2A3B) else Color(0xFFFCE6F1)
