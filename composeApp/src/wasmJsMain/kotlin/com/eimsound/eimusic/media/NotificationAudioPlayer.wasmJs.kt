package com.eimsound.eimusic.media

import com.eimsound.eimusic.viewmodel.NotificationState
import kotlinx.browser.document
import kotlinx.coroutines.flow.StateFlow
import org.w3c.dom.HTMLAudioElement

class WasmNotificationService(state: StateFlow<NotificationState>) : NotificationService {
    override suspend fun playSound() {
        val audio = document.createElement("audio") as HTMLAudioElement
        audio.src = "pop.wav"
        audio.play()
    }

    override suspend fun notify(title: String, content: String) {
        // Browser notifications require an explicit permission prompt. Keep the web UI
        // usable without prompting and let the in-app notification state remain visible.
    }
}
