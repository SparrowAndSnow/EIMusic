package com.eimsound.eimusic.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

@Immutable
data class EIMusicPalette(
    val accent: Color,
    val accentMuted: Color,
    val surfaceBase: Color,
    val surfaceRaised: Color,
    val surfaceGlass: Color,
    val borderSoft: Color,
    val borderStrong: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val success: Color,
    val error: Color,
)

@Immutable
data class EIMusicSpacing(
    val xs: Int = 4,
    val sm: Int = 8,
    val md: Int = 12,
    val lg: Int = 16,
    val xl: Int = 24,
    val xxl: Int = 32,
)

object EIMusicGradients {
    fun appBackground(isDark: Boolean): Brush {
        return if (isDark) {
            Brush.linearGradient(
                colors = listOf(
                    Color(0xFF0A0C0E),
                    Color(0xFF12171B),
                    Color(0xFF0C1015),
                )
            )
        } else {
            Brush.linearGradient(
                colors = listOf(
                    Color(0xFFF4F7F5),
                    Color(0xFFEAF0EC),
                    Color(0xFFF5F8F6),
                )
            )
        }
    }
}

val DarkPalette = EIMusicPalette(
    accent = Color(0xFFD0BCFF),
    accentMuted = Color(0xFFB69DF8),
    surfaceBase = Color(0xFF141218),
    surfaceRaised = Color(0xFF211D27),
    surfaceGlass = Color(0xE8211D27),
    borderSoft = Color(0xFF39333F),
    borderStrong = Color(0xFF544B5D),
    textPrimary = Color(0xFFE7E0EB),
    textSecondary = Color(0xFFCAC4D0),
    success = Color(0xFF9CD67D),
    error = Color(0xFFF2B8B5),
)

val LightPalette = EIMusicPalette(
    accent = Color(0xFF6750A4),
    accentMuted = Color(0xFF8B78C6),
    surfaceBase = Color(0xFFFFF7FF),
    surfaceRaised = Color(0xFFF4EDFA),
    surfaceGlass = Color(0xE8F4EDFA),
    borderSoft = Color(0xFFD8CEE8),
    borderStrong = Color(0xFFAA99C5),
    textPrimary = Color(0xFF1D1925),
    textSecondary = Color(0xFF625B71),
    success = Color(0xFF386A20),
    error = Color(0xFFB3261E),
)

val LocalPalette = staticCompositionLocalOf { DarkPalette }
val LocalSpacing = staticCompositionLocalOf { EIMusicSpacing() }

/** 在给定底色上挑选可读的前景色；用于 on* 角色，避免在 Color.kt 里再写一套字面色。 */
fun Color.contrastOn(light: Color, dark: Color): Color =
    if (luminance() > 0.5f) dark else light
