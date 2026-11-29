package com.eimsound.eimusic.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable

@Composable
actual fun systemColorScheme(isDark: Boolean): ColorScheme? = null

actual val systemColorSupported: Boolean
    get() = false
