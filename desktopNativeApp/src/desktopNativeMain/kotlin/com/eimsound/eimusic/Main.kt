package com.eimsound.eimusic

import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.rememberWindowState
import com.compose.sdl.Window
import com.compose.sdl.nativeComposeApp
import com.eimsound.eimusic.di.desktopNativePlatformModule
import io.github.vinceglb.filekit.FileKit

fun main() {
    FileKit.init(appId = "EIMusic")
    nativeComposeApp {
        val koinApp = remember {
            initKoin(desktopNativePlatformModule())
        }
        DisposableEffect(koinApp) {
            onDispose { koinApp.close() }
        }
        Window(
            onCloseRequest = ::exitApplication,
            title = desktopNativeApplicationTitle(),
            state = rememberWindowState(
                position = WindowPosition(Alignment.Center),
                size = DpSize(1280.dp, 800.dp),
            ),
        ) {
            ExpressiveApp()
        }
    }
}
