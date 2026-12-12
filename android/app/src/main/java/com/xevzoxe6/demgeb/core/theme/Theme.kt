package com.xevzoxe6.demgeb.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val VaultColorScheme = darkColorScheme(
    primary = VaultPalette.Violet,
    onPrimary = VaultPalette.TextPrimary,
    primaryContainer = VaultPalette.SurfaceRaised,
    onPrimaryContainer = VaultPalette.TextPrimary,
    secondary = VaultPalette.Cyan,
    onSecondary = VaultPalette.Base,
    secondaryContainer = VaultPalette.SurfaceCool,
    onSecondaryContainer = VaultPalette.Cyan,
    tertiary = VaultPalette.Gold,
    onTertiary = VaultPalette.Base,
    tertiaryContainer = VaultPalette.SurfaceRaised,
    onTertiaryContainer = VaultPalette.Gold,
    background = VaultPalette.Base,
    onBackground = VaultPalette.TextPrimary,
    surface = VaultPalette.Surface,
    onSurface = VaultPalette.TextPrimary,
    surfaceVariant = VaultPalette.SurfaceRaised,
    onSurfaceVariant = VaultPalette.TextSecondary,
    error = VaultPalette.Alert,
    onError = VaultPalette.TextPrimary,
    outline = VaultPalette.TextMuted
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = VaultColorScheme,
        typography = VaultTypography,
        content = content
    )
}
