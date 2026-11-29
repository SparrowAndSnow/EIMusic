package com.eimsound.eimusic.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp

/** 语义半径（8 / 16 / 24 / 32），chip 保持胶囊。 */
@Immutable
data class EIMusicRadii(
    val chip: RoundedCornerShape = RoundedCornerShape(999.dp),
    val small: RoundedCornerShape = RoundedCornerShape(8.dp),
    val medium: RoundedCornerShape = RoundedCornerShape(16.dp),
    val large: RoundedCornerShape = RoundedCornerShape(24.dp),
    val hero: RoundedCornerShape = RoundedCornerShape(32.dp),
)

val LocalRadii = staticCompositionLocalOf { EIMusicRadii() }

/** Material 形状档位。 */
val shapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)
