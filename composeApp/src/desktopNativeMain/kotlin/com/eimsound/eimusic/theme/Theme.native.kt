package com.eimsound.eimusic.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidedValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.foundation.isSystemInDarkTheme as foundationIsSystemInDarkTheme

private val localTheme = staticCompositionLocalOf { false }

actual object Theme {
    actual val current: Boolean
        @Composable get() = localTheme.current

    actual val isSystemInDarkTheme: Boolean
        @Composable get() = foundationIsSystemInDarkTheme()

    @Composable
    actual infix fun provides(value: Boolean?): ProvidedValue<*> =
        localTheme.provides(value ?: false)
}
