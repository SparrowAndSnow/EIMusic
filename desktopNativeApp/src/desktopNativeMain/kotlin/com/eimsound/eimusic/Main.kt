package com.eimsound.eimusic

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.rememberWindowState
import com.compose.sdl.Window
import com.compose.sdl.nativeComposeApp
import com.eimsound.eimusic.di.platformModule
import com.eimsound.eimusic.storage.SettingsRepository
import io.github.vinceglb.filekit.FileKit
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.reinterpret
import kotlinx.coroutines.delay
import sdl3.SDL_GetWindowDisplayScale

@OptIn(ExperimentalForeignApi::class)
fun main() {
    FileKit.init(appId = "EIMusic")
    nativeComposeApp {
        val koinApp = remember {
            initKoin(platformModule())
        }
        DisposableEffect(koinApp) {
            onDispose { koinApp.close() }
        }
        BindNativeResourceLocale(koinApp.koin.get<SettingsRepository>())
        Window(
            onCloseRequest = ::exitApplication,
            title = desktopNativeApplicationTitle(),
            state = rememberWindowState(
                position = WindowPosition(Alignment.Center),
                size = DpSize(1280.dp, 800.dp),
            ),
        ) {
            val defaultDensity = LocalDensity.current
            val nativeWindow = window
            var displayScale by remember(nativeWindow) { mutableFloatStateOf(0f) }
            LaunchedEffect(nativeWindow) {
                // Bitsycore captures backing pixel density when creating the window.
                // SDL may receive the compositor's content scale after that first frame.
                while (true) {
                    displayScale = nativeWindow.rawSdlHandles().window
                        ?.let { SDL_GetWindowDisplayScale(it.reinterpret()) }
                        ?: 0f
                    delay(500)
                }
            }
            val density = displayScale.takeIf { it.isFinite() && it > 0f } ?: defaultDensity.density
            CompositionLocalProvider(LocalDensity provides Density(density, defaultDensity.fontScale)) {
                ExpressiveApp()
            }
        }
    }
}
