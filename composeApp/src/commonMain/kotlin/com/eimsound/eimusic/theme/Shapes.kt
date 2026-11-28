package com.eimsound.eimusic.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp

/** 与 M3 Expressive 默认 shapes 对齐（small 8 / medium 12 / large 16 / extraLarge 28）。 */
@Immutable
data class EIMusicRadii(
    val chip: RoundedCornerShape = RoundedCornerShape(999.dp),
    val small: RoundedCornerShape = RoundedCornerShape(8.dp),
    val medium: RoundedCornerShape = RoundedCornerShape(12.dp),
    val large: RoundedCornerShape = RoundedCornerShape(16.dp),
    val hero: RoundedCornerShape = RoundedCornerShape(28.dp),
)

val LocalRadii = staticCompositionLocalOf { EIMusicRadii() }
