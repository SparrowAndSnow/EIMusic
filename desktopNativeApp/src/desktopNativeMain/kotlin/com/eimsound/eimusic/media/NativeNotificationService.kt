package com.eimsound.eimusic.media

import com.eimsound.eimusic.storage.Settings
import kotlinx.coroutines.flow.StateFlow

class NativeNotificationService(
    @Suppress("UNUSED_PARAMETER") private val state: StateFlow<Settings>,
) : NotificationService {
    override suspend fun playSound() {
        // Native notification audio is not wired yet.
    }

    override suspend fun notify(title: String, content: String) {
        // Native notification audio is not wired yet.
    }
}
