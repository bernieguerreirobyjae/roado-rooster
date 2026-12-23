package com.cemkude2.wowrir.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val TrailColorScheme = lightColorScheme(
    primary = Terracotta,
    onPrimary = Parchment,
    primaryContainer = ClaySurface,
    onPrimaryContainer = Ink,
    secondary = Sage,
    onSecondary = Parchment,
    secondaryContainer = ParchmentAlt,
    onSecondaryContainer = Ink,
    tertiary = Wheat,
    onTertiary = Ink,
    background = Parchment,
    onBackground = Ink,
    surface = ParchmentAlt,
    onSurface = Ink,
    surfaceVariant = ClaySurface,
    onSurfaceVariant = InkSoft,
    outline = ClayBorder,
    outlineVariant = ClayBorder,
    error = TerracottaPressed,
    onError = Parchment
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = TrailColorScheme,
        typography = AppTypography,
        content = content
    )
}
