package com.eimsound.eimusic.lang

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidedValue
import androidx.compose.runtime.staticCompositionLocalOf

private val localLocale = staticCompositionLocalOf { "en" }

actual object Locale {
    actual val current: String
        @Composable get() = localLocale.current

    @Composable
    actual infix fun provides(value: String?): ProvidedValue<*> =
        localLocale.provides(value ?: "en")
}
