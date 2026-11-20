package com.eimsound.eimusic

import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.eimsound.eimusic.di.desktopNativePlatformModule
import com.eimsound.eimusic.util.DesktopNativeUiDispatcher
import com.eimsound.eimusic.util.installAppMainDispatcher
import io.github.vinceglb.filekit.FileKit

fun main() {
    installAppMainDispatcher(DesktopNativeUiDispatcher)
    FileKit.init(appId = "EIMusic")
    initKoin(desktopNativePlatformModule())

    application {
        val state = rememberWindowState(
            position = androidx.compose.ui.window.WindowPosition(Alignment.Center),
            size = DpSize(1280.dp, 720.dp),
        )
        Window(
            onCloseRequest = ::exitApplication,
            title = desktopNativeApplicationTitle(),
            state = state,
        ) {
            LaunchedEffect(Unit) {
                DesktopNativeUiDispatcher.install(window)
            }
            App()
        }
    }
}
