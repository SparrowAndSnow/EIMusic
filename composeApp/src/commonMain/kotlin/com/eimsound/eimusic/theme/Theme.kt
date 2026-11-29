package com.eimsound.eimusic.theme

import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.ProvidedValue
import androidx.compose.ui.Modifier

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun EIMusicTheme(content: @Composable () -> Unit) {
    val isDark = Theme.current
    // 系统配色可用且未被关掉时用它（Android 12+ 的 Material You），否则用内置暖沙色板
    val dynamicColor = LocalDynamicColor.current
    val color = (if (dynamicColor) systemColorScheme(isDark) else null)
        ?: if (isDark) DarkColorScheme else LightColorScheme
    CompositionLocalProvider(
        LocalMotion provides EIMusicMotion(),
        LocalRadii provides EIMusicRadii(),
    ) {
        MaterialExpressiveTheme(
            colorScheme = color,
            typography = typography,
            shapes = shapes,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(appBackgroundGradient())
            ) {
                content()
            }
        }
    }
}

expect object Theme {
    val current: Boolean @Composable get

    val isSystemInDarkTheme: Boolean @Composable get

    @Composable
    infix fun provides(value: Boolean?): ProvidedValue<*>
}

/** 背景用两层 surface 容器做轻微渐变，颜色全部来自 ColorScheme。 */
@Composable
private fun appBackgroundGradient(): Brush {
    val scheme = MaterialTheme.colorScheme
    return Brush.linearGradient(
        colors = listOf(scheme.surface, scheme.surfaceContainerLow, scheme.surface),
    )
}

/** 是否跟随系统配色；由 AppEnvironment 按设置项注入。 */
val LocalDynamicColor = staticCompositionLocalOf { true }
