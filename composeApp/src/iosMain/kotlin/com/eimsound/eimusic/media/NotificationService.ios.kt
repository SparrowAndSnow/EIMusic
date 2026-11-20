package com.eimsound.eimusic.media

import com.eimsound.eimusic.viewmodel.NotificationState
import kotlinx.coroutines.flow.StateFlow

/** iOS currently has no app-level notification UI; keep the common service contract callable. */
class IosNotificationService(state: StateFlow<NotificationState>) : NotificationService {
    override suspend fun playSound() = Unit
    override suspend fun notify(title: String, content: String) = Unit
}
