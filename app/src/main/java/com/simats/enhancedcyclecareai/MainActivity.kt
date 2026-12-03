package com.simats.enhancedcyclecareai

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.simats.enhancedcyclecareai.data.session.SessionManager
import com.simats.enhancedcyclecareai.notifications.NotificationDeepLinkRouter
import com.simats.enhancedcyclecareai.ui.navigation.AppNavigation
import com.simats.enhancedcyclecareai.ui.theme.AppThemeState
import com.simats.enhancedcyclecareai.ui.theme.EnhancedCyclecareAiTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        SessionManager.init(applicationContext)
        AppThemeState.syncFromSession(applicationContext)
        NotificationDeepLinkRouter.emitFromIntent(intent)
        enableEdgeToEdge()
        setContent {
            EnhancedCyclecareAiTheme(
                darkTheme = AppThemeState.isDarkMode,
                dynamicColor = false
            ) {
                AppNavigation()
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        NotificationDeepLinkRouter.emitFromIntent(intent)
    }
}
