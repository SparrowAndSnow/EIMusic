package com.eimsound.eimusic.viewmodel

import com.eimsound.eimusic.storage.IStorage
import com.eimsound.eimusic.storage.NotificationSettingsService
import com.eimsound.eimusic.storage.Settings
import com.eimsound.eimusic.storage.get
import com.eimsound.eimusic.storage.save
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
    private val storage: IStorage,
    private val notificationSettings: NotificationSettingsService,
) : AppViewModel() {
    private val _themeState = MutableStateFlow(
        ThemeState(
            darkMode = storage.get(Settings::darkMode, Settings.DEFAULT.darkMode),
            themeFollowSystem = storage.get(Settings::themeFollowSystem, Settings.DEFAULT.themeFollowSystem),
            dynamicColor = storage.get(Settings::dynamicColor, Settings.DEFAULT.dynamicColor),
        )
    )
    val themeState: StateFlow<ThemeState> = _themeState.asStateFlow()

    private val _languageState = MutableStateFlow(
        LanguageState(
            language = storage.get(Settings::language, "zh")
        )
    )
    val languageState: StateFlow<LanguageState> = _languageState.asStateFlow()

    // 添加本地路径状态
    private val _localPathsState = MutableStateFlow(
        LocalPathsState(
            paths = storage.get(Settings::localPath, emptySet())
        )
    )
    val localPathsState: StateFlow<LocalPathsState> = _localPathsState.asStateFlow()

    // 添加代理设置状态
    private val _proxyState = MutableStateFlow(
        ProxyState(
            proxyHost = storage.get(Settings::proxyHost, "127.0.0.1"),
            proxyPort = storage.get(Settings::proxyPort, 8080),
            proxyEnabled = storage.get(Settings::proxyEnabled, false)
        )
    )
    val proxyState: StateFlow<ProxyState> = _proxyState.asStateFlow()

    val notificationState = notificationSettings.state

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
            // Read the current state when this main-dispatcher task runs so rapid
            // selections cannot leave an older choice as the final persisted state.
            val latestTheme = _themeState.value
            val settings = storage.get(Settings.DEFAULT).copy(
                darkMode = latestTheme.darkMode,
                themeFollowSystem = latestTheme.themeFollowSystem,
                dynamicColor = latestTheme.dynamicColor,
            )
            storage.save(settings)
        }
    }

    fun setDynamicColor(enabled: Boolean) {
        _themeState.value = _themeState.value.copy(dynamicColor = enabled)
        viewModelScope.launch {
            val latestTheme = _themeState.value
            val settings = storage.get(Settings.DEFAULT).copy(
                darkMode = latestTheme.darkMode,
                themeFollowSystem = latestTheme.themeFollowSystem,
                dynamicColor = latestTheme.dynamicColor,
            )
            storage.save(settings)
        }
    }

    fun updateLanguage(language: String) {
        viewModelScope.launch {
            storage.save(Settings::language, language)
            _languageState.value = LanguageState(language)
        }
    }

    fun updateLocalPaths(paths: Set<String>) {
        viewModelScope.launch {
            storage.save(Settings::localPath, paths)
            _localPathsState.value = LocalPathsState(paths)
        }
    }

    fun updateProxy(proxyHost: String, proxyPort: Int, proxyEnabled: Boolean) {
        viewModelScope.launch {
            storage.save(Settings::proxyHost, proxyHost)
            storage.save(Settings::proxyPort, proxyPort)
            storage.save(Settings::proxyEnabled, proxyEnabled)
            _proxyState.value = ProxyState(proxyHost, proxyPort, proxyEnabled)
        }
    }

    fun setNotificationEnabled(enabledNotification: Boolean) {
        viewModelScope.launch { notificationSettings.setEnabled(enabledNotification) }
    }

    fun setNotificationSoundEnabled(enabledNotificationSound: Boolean) {
        viewModelScope.launch { notificationSettings.setSoundEnabled(enabledNotificationSound) }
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
