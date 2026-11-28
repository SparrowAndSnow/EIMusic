package com.eimsound.eimusic.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme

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
    secondaryContainer = DarkPalette.surfaceRaised,
    onSecondaryContainer = DarkPalette.textPrimary,
    tertiary = DarkPalette.success,
    onTertiary = DarkPalette.success.contrastOn(DarkPalette.textPrimary, DarkPalette.surfaceBase),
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
    secondaryContainer = LightPalette.surfaceRaised,
    onSecondaryContainer = LightPalette.textPrimary,
    tertiary = LightPalette.success,
    onTertiary = LightPalette.success.contrastOn(LightPalette.textPrimary, LightPalette.surfaceBase),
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
