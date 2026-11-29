package com.eimsound.eimusic.storage

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class NotificationState(
    val enabledNotification: Boolean,
    val enabledNotificationSound: Boolean,
)

class NotificationSettingsService(private val settings: SettingsRepository) {
    private val currentState = MutableStateFlow(
        NotificationState(
            enabledNotification = settings.current().notification.enabledNotification,
            enabledNotificationSound = settings.current().notification.enabledNotificationSound,
        )
    )
    val state = currentState.asStateFlow()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    fun setEnabled(enabled: Boolean) {
        currentState.update { it.copy(enabledNotification = enabled) }
        scope.launch { settings.updateNotification { it.copy(enabledNotification = enabled) } }
    }

    fun setSoundEnabled(enabled: Boolean) {
        currentState.update { it.copy(enabledNotificationSound = enabled) }
        scope.launch { settings.updateNotification { it.copy(enabledNotificationSound = enabled) } }
    }

}
