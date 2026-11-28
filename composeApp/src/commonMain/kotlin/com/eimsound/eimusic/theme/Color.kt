package com.eimsound.eimusic.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/**
 * Material 角色全部由 [EIMusicPalette] 推导；颜色字面量只出现在 Tokens.kt。
 */
private fun darkScheme() = darkColorScheme(
    primary = DarkPalette.accent,
    onPrimary = DarkPalette.accent.contrastOn(DarkPalette.textPrimary, DarkPalette.surfaceBase),
    primaryContainer = DarkPalette.accentMuted,
    onPrimaryContainer = DarkPalette.accentMuted.contrastOn(DarkPalette.textPrimary, DarkPalette.surfaceBase),
    secondary = DarkPalette.textSecondary,
    onSecondary = DarkPalette.textSecondary.contrastOn(DarkPalette.textPrimary, DarkPalette.surfaceBase),
    secondaryContainer = Color(0xFF4A4458),
    onSecondaryContainer = Color(0xFFE8DEF8),
    tertiary = DarkPalette.success,
    onTertiary = DarkPalette.success.contrastOn(DarkPalette.textPrimary, DarkPalette.surfaceBase),
    tertiaryContainer = Color(0xFF633B48),
    onTertiaryContainer = Color(0xFFFFD8E4),
    background = DarkPalette.surfaceBase,
    onBackground = DarkPalette.textPrimary,
    surface = DarkPalette.surfaceBase,
    onSurface = DarkPalette.textPrimary,
    surfaceVariant = DarkPalette.surfaceRaised,
    onSurfaceVariant = DarkPalette.textSecondary,
    outline = DarkPalette.borderSoft,
    outlineVariant = DarkPalette.borderStrong,
    error = DarkPalette.error,
    onError = DarkPalette.error.contrastOn(DarkPalette.textPrimary, DarkPalette.surfaceBase),
)

private fun lightScheme() = lightColorScheme(
    primary = LightPalette.accent,
    onPrimary = LightPalette.accent.contrastOn(LightPalette.textPrimary, LightPalette.surfaceBase),
    primaryContainer = LightPalette.accentMuted,
    onPrimaryContainer = LightPalette.accentMuted.contrastOn(LightPalette.textPrimary, LightPalette.surfaceBase),
    secondary = LightPalette.textSecondary,
    onSecondary = LightPalette.textSecondary.contrastOn(LightPalette.textPrimary, LightPalette.surfaceBase),
    secondaryContainer = Color(0xFFE8DEF8),
    onSecondaryContainer = Color(0xFF1D192B),
    tertiary = LightPalette.success,
    onTertiary = LightPalette.success.contrastOn(LightPalette.textPrimary, LightPalette.surfaceBase),
    tertiaryContainer = Color(0xFFFFD8E4),
    onTertiaryContainer = Color(0xFF31111D),
    background = LightPalette.surfaceBase,
    onBackground = LightPalette.textPrimary,
    surface = LightPalette.surfaceBase,
    onSurface = LightPalette.textPrimary,
    surfaceVariant = LightPalette.surfaceRaised,
    onSurfaceVariant = LightPalette.textSecondary,
    outline = LightPalette.borderSoft,
    outlineVariant = LightPalette.borderStrong,
    error = LightPalette.error,
    onError = LightPalette.error.contrastOn(LightPalette.textPrimary, LightPalette.surfaceBase),
)

val DarkColorScheme = darkScheme()

val LightColorScheme = lightScheme()
