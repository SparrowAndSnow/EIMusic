package com.eimsound.eimusic

import androidx.compose.ui.window.ComposeUIViewController
import com.eimsound.eimusic.di.iosPlatformModule

fun MainViewController() = ComposeUIViewController {
    initKoin(iosPlatformModule())
    ExpressiveApp()
}

