package com.eimsound.eimusic.media

import com.eimsound.eimusic.viewmodel.NotificationState
import kotlinx.coroutines.flow.StateFlow

actual class NotificationService actual constructor(
    @Suppress("UNUSED_PARAMETER") private val state: StateFlow<NotificationState>,
) {
    actual suspend fun playSound() {
        // Native notification audio is not wired yet.
    }

    actual suspend fun notify(title: String, content: String) {
        // Native notification audio is not wired yet.
    }
}
