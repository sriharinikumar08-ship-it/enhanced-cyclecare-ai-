package com.simats.enhancedcyclecareai.ui.components
import com.simats.enhancedcyclecareai.ui.theme.CardSurface

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simats.enhancedcyclecareai.BuildConfig
import com.simats.enhancedcyclecareai.R
import com.simats.enhancedcyclecareai.ui.theme.FieldBorder
import com.simats.enhancedcyclecareai.ui.theme.PrimaryPurple
import com.simats.enhancedcyclecareai.ui.theme.SubtitleMuted
import com.simats.enhancedcyclecareai.ui.theme.TitleDark

/**
 * Universal functional three-dot overflow menu for screen headers.
 */
@Composable
fun TopBarOverflowMenu(
    modifier: Modifier = Modifier,
    screenName: String = "This Screen",
    onNavigateHome: (() -> Unit)? = null,
    onNavigateSettings: (() -> Unit)? = null,
    onNavigateToScreenDirectory: (() -> Unit)? = null,
    onRefresh: (() -> Unit)? = null,
    onHelp: (() -> Unit)? = null
) {
    var expanded by remember { mutableStateOf(false) }
    val context = LocalContext.current

    Box(
        modifier = modifier
            .size(40.dp)
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, FieldBorder, RoundedCornerShape(12.dp))
            .clickable { expanded = true },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(id = R.drawable.ic_more),
            contentDescription = "Options Menu",
            tint = TitleDark,
            modifier = Modifier.size(20.dp)
        )

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(CardSurface)
        ) {
            DropdownMenuItem(
                text = { Text("Home Dashboard", fontSize = 14.sp, color = TitleDark) },
                leadingIcon = {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_home_tab),
                        contentDescription = null,
                        tint = PrimaryPurple,
                        modifier = Modifier.size(18.dp)
                    )
                },
                onClick = {
                    expanded = false
                    if (onNavigateHome != null) {
                        onNavigateHome()
                    } else {
                        Toast.makeText(context, "Navigating to Home Dashboard...", Toast.LENGTH_SHORT).show()
                    }
                }
            )

            DropdownMenuItem(
                text = { Text("Refresh Data", fontSize = 14.sp, color = TitleDark) },
                leadingIcon = {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_refresh),
                        contentDescription = null,
                        tint = PrimaryPurple,
                        modifier = Modifier.size(18.dp)
                    )
                },
                onClick = {
                    expanded = false
                    if (onRefresh != null) {
                        onRefresh()
                    } else {
                        Toast.makeText(context, "Refreshing data for $screenName...", Toast.LENGTH_SHORT).show()
                    }
                }
            )

            if (onNavigateSettings != null) {
                DropdownMenuItem(
                    text = { Text("Settings", fontSize = 14.sp, color = TitleDark) },
                    leadingIcon = {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_sliders),
                            contentDescription = null,
                            tint = PrimaryPurple,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    onClick = {
                        expanded = false
                        onNavigateSettings()
                    }
                )
            }

            DropdownMenuItem(
                text = { Text("Help & Information", fontSize = 14.sp, color = TitleDark) },
                leadingIcon = {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_info),
                        contentDescription = null,
                        tint = PrimaryPurple,
                        modifier = Modifier.size(18.dp)
                    )
                },
                onClick = {
                    expanded = false
                    if (onHelp != null) {
                        onHelp()
                    } else {
                        Toast.makeText(context, "$screenName: CycleCare AI provides continuous, evidence-informed guidance.", Toast.LENGTH_LONG).show()
                    }
                }
            )

            if (BuildConfig.DEBUG && onNavigateToScreenDirectory != null) {
                DropdownMenuItem(
                    text = { Text("Screen Directory (Debug)", fontSize = 14.sp, color = TitleDark) },
                    leadingIcon = {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_eye),
                            contentDescription = null,
                            tint = PrimaryPurple,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    onClick = {
                        expanded = false
                        onNavigateToScreenDirectory()
                    }
                )
            }
        }
    }
}
