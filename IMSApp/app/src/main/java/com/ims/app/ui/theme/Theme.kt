package com.ims.app.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColors = lightColorScheme(
    primary = BluePrimary,
    secondary = CyanAccent,
    tertiary = AmberAccent,
    background = NightBackground,
    surface = NightSurface,
    surfaceVariant = NightSurfaceAlt,
    onPrimary = TextHigh,
    onSecondary = NightBackground,
    onTertiary = NightBackground,
    onBackground = TextHigh,
    onSurface = TextHigh,
    onSurfaceVariant = TextMuted,
    error = ErrorRed
)

private val DarkColors = darkColorScheme(
    primary = BluePrimary,
    secondary = CyanAccent,
    tertiary = AmberAccent,
    background = NightBackground,
    surface = NightSurface,
    surfaceVariant = NightSurfaceAlt,
    onPrimary = TextHigh,
    onSecondary = NightBackground,
    onTertiary = NightBackground,
    onBackground = TextHigh,
    onSurface = TextHigh,
    onSurfaceVariant = TextMuted,
    error = ErrorRed
)

@Composable
fun IMSAppTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val activity = view.context as? Activity ?: return@SideEffect
            val window = activity.window
            window.statusBarColor = colorScheme.background.toArgb()
            window.navigationBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = false
                isAppearanceLightNavigationBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
