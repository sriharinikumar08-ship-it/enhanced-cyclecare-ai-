package com.simats.enhancedcyclecareai.ui.theme

import android.app.Activity
import android.content.Context
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.simats.enhancedcyclecareai.data.session.SessionManager

object AppThemeState {
    var isDarkMode by mutableStateOf(false)
        private set

    fun syncFromSession(context: Context) {
        isDarkMode = try {
            SessionManager.getInstance(context).isDarkMode()
        } catch (_: Exception) {
            false
        }
    }

    fun setDarkMode(context: Context, enabled: Boolean) {
        isDarkMode = enabled
        try {
            SessionManager.getInstance(context).setDarkMode(enabled)
        } catch (_: Exception) {}
    }

    fun setDarkModeForTest(enabled: Boolean) {
        isDarkMode = enabled
    }
}

private val DarkColorScheme = darkColorScheme(
    primary = BabyPinkDeepDarkMode,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF38212F),
    onPrimaryContainer = Color(0xFFF8C4DC),
    secondary = BabyPinkPrimary,
    onSecondary = Color(0xFF2E1220),
    secondaryContainer = Color(0xFF2C1B26),
    onSecondaryContainer = Color(0xFFFBEFF4),
    tertiary = Color(0xFF6AD0CA),
    background = Color(0xFF150E13),
    onBackground = Color(0xFFFBEFF4),
    surface = Color(0xFF21161D),
    onSurface = Color(0xFFFBEFF4),
    surfaceVariant = Color(0xFF2A1B24),
    onSurfaceVariant = Color(0xFFCFAABB),
    outline = Color(0xFF492C3D)
)

private val LightColorScheme = lightColorScheme(
    primary = BabyPinkDeep,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFCE2EE),
    onPrimaryContainer = Color(0xFF9E3568),
    secondary = BabyPinkPrimary,
    onSecondary = Color(0xFF3A1D2B),
    secondaryContainer = Color(0xFFFFEAF3),
    onSecondaryContainer = Color(0xFF3A1D2B),
    tertiary = Color(0xFF298A86),
    background = Color(0xFFFFF5F9),
    onBackground = Color(0xFF3A1D2B),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF3A1D2B),
    surfaceVariant = Color(0xFFFFEEF5),
    onSurfaceVariant = Color(0xFF7B5668),
    outline = Color(0xFFF2D2E2)
)

@Composable
fun EnhancedCyclecareAiTheme(
    darkTheme: Boolean = AppThemeState.isDarkMode,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !darkTheme
                controller.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}