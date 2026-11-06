package com.example.spotwise.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val SpotWiseColorScheme = lightColorScheme(

    primary = GreenPrimary,
    onPrimary = SurfaceWhite,

    secondary = GreenSecondary,
    onSecondary = TextPrimary,

    tertiary = AccentBlue,
    onTertiary = SurfaceWhite,

    background = BackgroundLight,
    onBackground = TextPrimary,

    surface = SurfaceWhite,
    onSurface = TextPrimary,

    error = ErrorRed,
    onError = SurfaceWhite
)

@Composable
fun SpotwiseTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SpotWiseColorScheme,
        typography = Typography,
        content = content
    )
}