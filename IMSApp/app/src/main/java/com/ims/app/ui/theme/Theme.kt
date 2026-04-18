package com.ims.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = GreenPrimary,
    secondary = AmberSecondary,
    surface = SoftSurface,
    error = ErrorRed
)

private val DarkColors = darkColorScheme(
    primary = GreenPrimary,
    secondary = AmberSecondary,
    surface = DarkSurface,
    error = ErrorRed
)

@Composable
fun IMSAppTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography,
        content = content
    )
}
