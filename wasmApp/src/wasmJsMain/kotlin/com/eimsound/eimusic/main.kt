package com.eimsound.eimusic

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import com.eimsound.eimusic.di.platformModule
import kotlinx.browser.document

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    initKoin(platformModule())
    ComposeViewport(document.body!!) {
        ExpressiveApp()
    }
}
