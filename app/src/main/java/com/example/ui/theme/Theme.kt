package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = ArkAmber,
    onPrimary = JournalLeatherDark,
    primaryContainer = JournalLeatherCard,
    onPrimaryContainer = ArkAmberLight,
    secondary = TekCyan,
    onSecondary = JournalLeatherDark,
    secondaryContainer = JournalLeatherSurface,
    onSecondaryContainer = TekCyan,
    tertiary = TorporColor,
    background = JournalLeatherDark,
    onBackground = ParchmentLight,
    surface = JournalLeatherSurface,
    onSurface = ParchmentLight,
    surfaceVariant = JournalLeatherCard,
    onSurfaceVariant = ParchmentTan,
    outline = JournalLeatherBorder
)

private val LightColorScheme = lightColorScheme(
    primary = ArkAmber,
    onPrimary = JournalLeatherDark,
    primaryContainer = ParchmentTan,
    onPrimaryContainer = InkBrown,
    secondary = TekCyanDark,
    onSecondary = ParchmentLight,
    secondaryContainer = ParchmentDark,
    onSecondaryContainer = InkBlack,
    tertiary = TorporColor,
    background = ParchmentLight,
    onBackground = InkBlack,
    surface = ParchmentTan,
    onSurface = InkBlack,
    surfaceVariant = ParchmentDark,
    onSurfaceVariant = InkBrown,
    outline = InkFaded
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Default to Ark survivor dark leather theme
    dynamicColor: Boolean = false, // Keep immersive Ark aesthetics
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                window.statusBarColor = colorScheme.background.toArgb()
                window.navigationBarColor = colorScheme.background.toArgb()
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
