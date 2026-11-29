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
                    Color(0xFF18120B),
                    Color(0xFF201B13),
                    Color(0xFF18120B),
                )
            )
        } else {
            Brush.linearGradient(
                colors = listOf(
                    Color(0xFFFFF8F4),
                    Color(0xFFFFF1E5),
                    Color(0xFFFFF8F4),
                )
            )
        }
    }
}

val DarkPalette = EIMusicPalette(
    accent = Color(0xFFF4BD6F),
    accentMuted = Color(0xFF633F00),
    surfaceBase = Color(0xFF18120B),
    surfaceRaised = Color(0xFF251F17),
    surfaceGlass = Color(0xE8251F17),
    borderSoft = Color(0xFF4F4539),
    borderStrong = Color(0xFF9C8F80),
    textPrimary = Color(0xFFEDE0D4),
    textSecondary = Color(0xFFD3C4B4),
    success = Color(0xFFB8CEA1),
    error = Color(0xFFFFB4AB),
)

val LightPalette = EIMusicPalette(
    accent = Color(0xFF805610),
    accentMuted = Color(0xFFFFDDB3),
    surfaceBase = Color(0xFFFFF8F4),
    surfaceRaised = Color(0xFFF9ECDF),
    surfaceGlass = Color(0xE8F9ECDF),
    borderSoft = Color(0xFFD3C4B4),
    borderStrong = Color(0xFF817567),
    textPrimary = Color(0xFF201B13),
    textSecondary = Color(0xFF4F4539),
    success = Color(0xFF51643F),
    error = Color(0xFFBA1A1A),
)

val LocalPalette = staticCompositionLocalOf { DarkPalette }
val LocalSpacing = staticCompositionLocalOf { EIMusicSpacing() }

/** 在给定底色上挑选可读的前景色；用于 on* 角色，避免在 Color.kt 里再写一套字面色。 */
fun Color.contrastOn(light: Color, dark: Color): Color =
    if (luminance() > 0.5f) dark else light
