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
            enabledNotification = settings.current().enabledNotification,
            enabledNotificationSound = settings.current().enabledNotificationSound,
        )
    )
    val state = currentState.asStateFlow()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    fun setEnabled(enabled: Boolean) {
        currentState.update { it.copy(enabledNotification = enabled) }
        write { it.copy(enabledNotification = enabled) }
    }

    fun setSoundEnabled(enabled: Boolean) {
        currentState.update { it.copy(enabledNotificationSound = enabled) }
        write { it.copy(enabledNotificationSound = enabled) }
    }

    private fun write(transform: (Settings) -> Settings) {
        scope.launch { settings.update(transform) }
    }
}
