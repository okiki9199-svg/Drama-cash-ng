package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DramaCashColorScheme = darkColorScheme(
    primary = GoldPrimary,
    onPrimary = BlackBackground,
    primaryContainer = GoldSecondary,
    onPrimaryContainer = TextWhite,
    secondary = GoldLight,
    onSecondary = BlackBackground,
    background = BlackBackground,
    onBackground = TextWhite,
    surface = SurfaceDark,
    onSurface = TextWhite,
    surfaceVariant = SurfaceCard,
    onSurfaceVariant = TextGray,
    error = ErrorRed,
    onError = TextWhite
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DramaCashColorScheme,
        typography = Typography,
        content = content
    )
}
