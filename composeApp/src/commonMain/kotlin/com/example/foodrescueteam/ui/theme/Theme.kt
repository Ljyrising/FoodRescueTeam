package com.example.foodrescueteam.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object AppPalette {
    val Primary = Color(0xFF2E7D53)
    val PrimaryDeep = Color(0xFF1E5B3B)
    val PrimarySoft = Color(0xFFE4F1E7)
    val PrimaryMist = Color(0xFFF0F7F1)

    val Amber = Color(0xFFD97A17)
    val AmberDark = Color(0xFF9C5710)
    val AmberSoft = Color(0xFFFDF0DC)

    val Red = Color(0xFFC8433A)
    val RedDark = Color(0xFF8E2A23)
    val RedSoft = Color(0xFFFBE7E4)

    val Blue = Color(0xFF356B93)
    val BlueSoft = Color(0xFFE8F1F8)

    val Ink = Color(0xFF1C2B23)
    val InkSoft = Color(0xFF5E6F66)
    val InkFaint = Color(0xFF8A998F)

    val Background = Color(0xFFF4F7F2)
    val Card = Color(0xFFFFFFFF)
    val Line = Color(0xFFE1EAE2)
    val SoftSurface = Color(0xFFEEF4EE)
}

private val AppColorScheme = lightColorScheme(
    primary = AppPalette.Primary,
    onPrimary = Color.White,
    primaryContainer = AppPalette.PrimarySoft,
    onPrimaryContainer = AppPalette.PrimaryDeep,
    secondary = AppPalette.Amber,
    onSecondary = Color.White,
    secondaryContainer = AppPalette.AmberSoft,
    onSecondaryContainer = AppPalette.AmberDark,
    tertiary = AppPalette.Blue,
    onTertiary = Color.White,
    tertiaryContainer = AppPalette.BlueSoft,
    onTertiaryContainer = Color(0xFF1F4562),
    background = AppPalette.Background,
    onBackground = AppPalette.Ink,
    surface = AppPalette.Card,
    onSurface = AppPalette.Ink,
    surfaceVariant = AppPalette.SoftSurface,
    onSurfaceVariant = AppPalette.InkSoft,
    outline = Color(0xFFC3D0C6),
    outlineVariant = AppPalette.Line,
    error = AppPalette.Red,
    onError = Color.White,
    errorContainer = AppPalette.RedSoft,
    onErrorContainer = AppPalette.RedDark,
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AppColorScheme,
        content = content,
    )
}
