package com.eimsound.eimusic

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import com.eimsound.eimusic.di.wasmPlatformModule
import kotlinx.browser.document

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    initKoin(wasmPlatformModule())
    ComposeViewport(document.body!!) {
        ExpressiveApp()
    }
}
