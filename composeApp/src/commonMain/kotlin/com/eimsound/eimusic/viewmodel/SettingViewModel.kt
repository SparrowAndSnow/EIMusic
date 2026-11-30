package com.eimsound.eimusic.viewmodel

import com.eimsound.eimusic.storage.AppearanceSettings
import com.eimsound.eimusic.storage.Settings
import com.eimsound.eimusic.storage.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SettingViewModel(
    private val repository: SettingsRepository,
) : AppViewModel() {
    val settings: StateFlow<Settings> = repository.settings

    private val _themePreview = MutableStateFlow<AppearanceSettings?>(null)
    val themePreview: StateFlow<AppearanceSettings?> = _themePreview.asStateFlow()

    fun updateTheme(darkModeOverride: Boolean?) {
        previewTheme { appearance ->
            if (darkModeOverride == null) {
                appearance.copy(themeFollowSystem = true)
            } else {
                appearance.copy(darkMode = darkModeOverride, themeFollowSystem = false)
            }
        }
    }

    fun setDynamicColor(enabled: Boolean) {
        previewTheme { it.copy(dynamicColor = enabled) }
    }

    private fun previewTheme(transform: (AppearanceSettings) -> AppearanceSettings) {
        val current = _themePreview.value ?: settings.value.appearance
        val preview = transform(current)
        if (preview == current) return
        _themePreview.value = preview
        viewModelScope.launch {
            try {
                repository.updateAppearance {
                    it.copy(
                        darkMode = preview.darkMode,
                        themeFollowSystem = preview.themeFollowSystem,
                        dynamicColor = preview.dynamicColor,
                    )
                }
            } finally {
                if (_themePreview.value === preview) _themePreview.value = null
            }
        }
    }

    fun setLanguage(language: String) {
        viewModelScope.launch {
            repository.updateAppearance { it.copy(language = language) }
        }
    }

    fun updateProxy(proxyHost: String, proxyPort: Int, proxyEnabled: Boolean) {
        viewModelScope.launch {
            repository.updateNetwork {
                it.copy(proxyHost = proxyHost, proxyPort = proxyPort, proxyEnabled = proxyEnabled)
            }
        }
    }

    fun setNotificationEnabled(enabledNotification: Boolean) {
        viewModelScope.launch {
            repository.updateNotification { it.copy(enabledNotification = enabledNotification) }
        }
    }

    fun setNotificationSoundEnabled(enabledNotificationSound: Boolean) {
        viewModelScope.launch {
            repository.updateNotification { it.copy(enabledNotificationSound = enabledNotificationSound) }
        }
    }

    fun addLocalPath(path: String) {
        viewModelScope.launch {
            repository.updateLibrary { it.copy(localPath = it.localPath + path) }
        }
    }

    fun removeLocalPath(path: String) {
        viewModelScope.launch {
            repository.updateLibrary { it.copy(localPath = it.localPath - path) }
        }
    }
}
