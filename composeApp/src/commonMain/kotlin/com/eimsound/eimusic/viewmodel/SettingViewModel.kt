package com.eimsound.eimusic.viewmodel

import com.eimsound.eimusic.storage.SettingsRepository
import com.eimsound.eimusic.storage.NotificationSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ThemeState(
    val darkMode: Boolean = false,
    val themeFollowSystem: Boolean = false,
    val dynamicColor: Boolean = true,
)

data class LanguageState(
    val language: String = "zh"
)

// 添加本地路径状态数据类
data class LocalPathsState(
    val paths: Set<String> = emptySet()
)

// 添加代理设置状态数据类
data class ProxyState(
    val proxyHost: String = "127.0.0.1",
    val proxyPort: Int = 8080,
    val proxyEnabled: Boolean = false
)

class SettingViewModel(
    private val settings: SettingsRepository,
) : AppViewModel() {
    private val initial = settings.current()
    private val _themeState = MutableStateFlow(
        ThemeState(
            darkMode = initial.appearance.darkMode,
            themeFollowSystem = initial.appearance.themeFollowSystem,
            dynamicColor = initial.appearance.dynamicColor,
        )
    )
    val themeState: StateFlow<ThemeState> = _themeState.asStateFlow()

    private val _languageState = MutableStateFlow(
        LanguageState(
            language = initial.appearance.language
        )
    )
    val languageState: StateFlow<LanguageState> = _languageState.asStateFlow()

    // 添加本地路径状态
    private val _localPathsState = MutableStateFlow(
        LocalPathsState(
            paths = initial.library.localPath
        )
    )
    val localPathsState: StateFlow<LocalPathsState> = _localPathsState.asStateFlow()

    // 添加代理设置状态
    private val _proxyState = MutableStateFlow(
        ProxyState(
            proxyHost = initial.network.proxyHost ?: "127.0.0.1",
            proxyPort = initial.network.proxyPort,
            proxyEnabled = initial.network.proxyEnabled
        )
    )
    val proxyState: StateFlow<ProxyState> = _proxyState.asStateFlow()

    private val _notificationState = MutableStateFlow(initial.notification)
    val notificationState: StateFlow<NotificationSettings> = _notificationState.asStateFlow()

    fun updateTheme(darkModeOverride: Boolean?) {
        val currentTheme = _themeState.value
        val theme = if (darkModeOverride == null) {
            currentTheme.copy(themeFollowSystem = true)
        } else {
            ThemeState(darkMode = darkModeOverride, themeFollowSystem = false)
        }
        // Publish immediately so the app theme responds to the selection without
        // waiting for disk I/O or a coroutine dispatch.
        _themeState.value = theme
        viewModelScope.launch {
            // 读取最新的界面状态后再落盘，快速连点不会把旧的选择写回
            val latestTheme = _themeState.value
            settings.updateAppearance {
                it.copy(
                    darkMode = latestTheme.darkMode,
                    themeFollowSystem = latestTheme.themeFollowSystem,
                    dynamicColor = latestTheme.dynamicColor,
                )
            }
        }
    }

    fun setDynamicColor(enabled: Boolean) {
        _themeState.value = _themeState.value.copy(dynamicColor = enabled)
        viewModelScope.launch {
            val latestTheme = _themeState.value
            settings.updateAppearance {
                it.copy(
                    darkMode = latestTheme.darkMode,
                    themeFollowSystem = latestTheme.themeFollowSystem,
                    dynamicColor = latestTheme.dynamicColor,
                )
            }
        }
    }

    fun updateLanguage(language: String) {
        viewModelScope.launch {
            settings.updateAppearance { it.copy(language = language) }
            _languageState.value = LanguageState(language)
        }
    }

    fun updateLocalPaths(paths: Set<String>) {
        viewModelScope.launch {
            settings.updateLibrary { it.copy(localPath = paths) }
            _localPathsState.value = LocalPathsState(paths)
        }
    }

    fun updateProxy(proxyHost: String, proxyPort: Int, proxyEnabled: Boolean) {
        viewModelScope.launch {
            settings.updateNetwork {
                it.copy(proxyHost = proxyHost, proxyPort = proxyPort, proxyEnabled = proxyEnabled)
            }
            _proxyState.value = ProxyState(proxyHost, proxyPort, proxyEnabled)
        }
    }

    fun setNotificationEnabled(enabledNotification: Boolean) {
        _notificationState.value = _notificationState.value.copy(enabledNotification = enabledNotification)
        viewModelScope.launch {
            settings.updateNotification { it.copy(enabledNotification = enabledNotification) }
        }
    }

    fun setNotificationSoundEnabled(enabledNotificationSound: Boolean) {
        _notificationState.value =
            _notificationState.value.copy(enabledNotificationSound = enabledNotificationSound)
        viewModelScope.launch {
            settings.updateNotification { it.copy(enabledNotificationSound = enabledNotificationSound) }
        }
    }

    fun setLanguage(language: String) {
        updateLanguage(language)
    }

    fun addLocalPath(path: String) {
        val currentPaths = _localPathsState.value.paths.toMutableSet()
        if (!currentPaths.contains(path)) {
            currentPaths.add(path)
            updateLocalPaths(currentPaths)
        }
    }

    fun removeLocalPath(path: String) {
        val currentPaths = _localPathsState.value.paths.toMutableSet()
        currentPaths.remove(path)
        updateLocalPaths(currentPaths)
    }

}
