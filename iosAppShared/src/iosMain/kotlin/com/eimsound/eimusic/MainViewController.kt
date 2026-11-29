package com.eimsound.eimusic

import androidx.compose.ui.window.ComposeUIViewController
import com.eimsound.eimusic.di.platformModule

fun MainViewController() = ComposeUIViewController {
    initKoin(platformModule())
    ExpressiveApp()
}

