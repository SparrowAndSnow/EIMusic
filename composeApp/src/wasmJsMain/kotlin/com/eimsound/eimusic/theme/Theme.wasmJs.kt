package com.eimsound.eimusic.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidedValue
import androidx.compose.runtime.staticCompositionLocalOf

private val localThemeOverride = staticCompositionLocalOf<Boolean?> { null }

actual object Theme {
    actual val current: Boolean
        @Composable get() = localThemeOverride.current ?: isSystemInDarkTheme()

    @Composable
    actual infix fun provides(value: Boolean?): ProvidedValue<*> =
        localThemeOverride.provides(value)

    actual val isSystemInDarkTheme: Boolean
        @Composable get() = isSystemInDarkTheme()
}
