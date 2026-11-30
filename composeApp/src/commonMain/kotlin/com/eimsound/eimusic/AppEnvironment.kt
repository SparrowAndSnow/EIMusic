package com.eimsound.eimusic

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.eimsound.eimusic.lang.Locale
import com.eimsound.eimusic.theme.LocalDynamicColor
import com.eimsound.eimusic.theme.Theme
import com.eimsound.eimusic.util.ProxyUtils
import com.eimsound.eimusic.viewmodel.SettingViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AppEnvironment(content: @Composable () -> Unit) {
    val settingViewModel = koinViewModel<SettingViewModel>()
    val settings by settingViewModel.settings.collectAsState()
    val themePreview by settingViewModel.themePreview.collectAsState()
    val appearance = themePreview ?: settings.appearance
    val network = settings.network
    val isSystemInDarkTheme = Theme.isSystemInDarkTheme
    val isDarkTheme = if (appearance.themeFollowSystem) {
        isSystemInDarkTheme
    } else {
        appearance.darkMode
    }

    ProxyUtils.configureSystemProxy(network.proxyEnabled, network.proxyHost ?: "127.0.0.1", network.proxyPort)

    CompositionLocalProvider(
        Locale provides settings.appearance.language,
        Theme provides isDarkTheme,
        LocalDynamicColor provides appearance.dynamicColor,
    ) {
        content()
    }
}
