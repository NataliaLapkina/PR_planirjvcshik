package com.planner.daily.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.planner.daily.data.AppThemeMode

private val LightColors = lightColorScheme(
    primary = Color(0xFF4F46E5), onPrimary = Color.White,
    background = Color(0xFFF8FAFC), surface = Color.White,
    onBackground = Color(0xFF0F172A), onSurface = Color(0xFF1E293B)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF818CF8), onPrimary = Color(0xFF1E1B4B),
    background = Color(0xFF0F172A), surface = Color(0xFF1E293B),
    onBackground = Color(0xFFF1F5F9), onSurface = Color(0xFFE2E8F0)
)

@Composable
fun PlannerTheme(themeMode: AppThemeMode, content: @Composable () -> Unit) {
    val dark = themeMode == AppThemeMode.DARK
    val colors = if (dark) DarkColors else LightColors
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colors.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !dark
        }
    }
    MaterialTheme(colorScheme = colors, content = content)
}
