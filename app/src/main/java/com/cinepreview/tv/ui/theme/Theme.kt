package com.cinepreview.tv.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.darkColorScheme

object CinemaColors {
    val Background = Color(0xFF080A10)
    val Surface = Color(0xFF111622)
    val SurfaceElevated = Color(0xFF192030)
    val SurfaceGlass = Color(0xCC0E131E)
    val BorderSubtle = Color(0xFF283145)
    val AccentRed = Color(0xFFE50914)
    val AccentAmber = Color(0xFFF59E0B)
    val MatchGreen = Color(0xFF22C55E)
    val TextPrimary = Color(0xFFF8FAFC)
    val TextSecondary = Color(0xFFCBD5E1)
    val TextMuted = Color(0xFF94A3B8)
    val FocusRing = Color(0xFFFFFFFF)
}

@OptIn(ExperimentalTvMaterial3Api::class)
private val CinemaDarkColorScheme = darkColorScheme(
    primary = CinemaColors.AccentRed,
    onPrimary = Color.White,
    secondary = CinemaColors.AccentAmber,
    onSecondary = Color(0xFF0B0E17),
    background = CinemaColors.Background,
    onBackground = CinemaColors.TextPrimary,
    surface = CinemaColors.Surface,
    onSurface = CinemaColors.TextPrimary,
    surfaceVariant = CinemaColors.SurfaceElevated,
    onSurfaceVariant = CinemaColors.TextSecondary,
    border = CinemaColors.BorderSubtle
)

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun CinePreviewTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CinemaDarkColorScheme,
        content = content
    )
}
