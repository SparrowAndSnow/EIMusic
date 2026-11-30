package com.eimsound.eimusic

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.eimsound.eimusic.lang.Locale
import com.eimsound.eimusic.storage.SettingsRepository
import com.eimsound.eimusic.theme.LocalDynamicColor
import com.eimsound.eimusic.theme.Theme
import com.eimsound.eimusic.util.ProxyUtils
import com.eimsound.eimusic.viewmodel.SettingViewModel
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AppEnvironment(content: @Composable () -> Unit) {
    val settingsRepository = koinInject<SettingsRepository>()
    val settings by settingsRepository.settings.collectAsState()
    val language = settings.appearance.language
    val settingViewModel = koinViewModel<SettingViewModel>()
    val themeState by settingViewModel.themeState.collectAsState()
    val proxyState by settingViewModel.proxyState.collectAsState()
    val isSystemInDarkTheme = Theme.isSystemInDarkTheme
    val isDarkTheme = if (themeState.themeFollowSystem) {
        isSystemInDarkTheme
    } else {
        themeState.darkMode
    }

    ProxyUtils.configureSystemProxy(proxyState.proxyEnabled, proxyState.proxyHost, proxyState.proxyPort)

    CompositionLocalProvider(
        Locale provides language,
        Theme provides isDarkTheme,
        LocalDynamicColor provides themeState.dynamicColor,
    ) {
        content()
    }
}
