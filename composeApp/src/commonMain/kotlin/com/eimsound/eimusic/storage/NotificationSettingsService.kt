package com.eimsound.eimusic.storage

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class NotificationState(
    val enabledNotification: Boolean,
    val enabledNotificationSound: Boolean,
)

class NotificationSettingsService(private val storage: IStorage) {
    private val currentState = MutableStateFlow(
        NotificationState(
            enabledNotification = storage.get(Settings::enabledNotification, Settings.DEFAULT.enabledNotification),
            enabledNotificationSound = storage.get(Settings::enabledNotificationSound, Settings.DEFAULT.enabledNotificationSound),
        )
    )
    val state = currentState.asStateFlow()

    fun setEnabled(enabled: Boolean) {
        storage.save(Settings::enabledNotification, enabled)
        currentState.update { it.copy(enabledNotification = enabled) }
    }

    fun setSoundEnabled(enabled: Boolean) {
        storage.save(Settings::enabledNotificationSound, enabled)
        currentState.update { it.copy(enabledNotificationSound = enabled) }
    }
}
