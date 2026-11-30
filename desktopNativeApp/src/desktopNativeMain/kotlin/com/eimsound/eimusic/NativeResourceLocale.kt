package com.eimsound.eimusic

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.text.intl.Locale
import com.compose.sdl.res.preferredLocaleProvider
import com.compose.sdl.res.preferredLocaleTagsProvider
import com.eimsound.eimusic.storage.SettingsRepository
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

@Composable
internal fun BindNativeResourceLocale(settings: SettingsRepository) {
    val languages = remember(settings) {
        settings.settings.map { it.appearance.language }.distinctUntilChanged()
    }
    val language by languages.collectAsState(settings.current().appearance.language)

    DisposableEffect(settings) {
        val systemTags = preferredLocaleTagsProvider
        val systemLocale = preferredLocaleProvider
        val appTags: () -> List<String> = {
            language.takeIf { it.isNotBlank() }?.let { listOf(it.replace('_', '-')) }
                ?: systemTags?.invoke().orEmpty()
        }
        val appLocale: () -> Pair<String, String> = {
            language.takeIf { it.isNotBlank() }?.let {
                val locale = Locale(it.replace('_', '-'))
                locale.language to locale.region
            } ?: systemLocale?.invoke() ?: ("" to "")
        }
        // Compose Resources reads the tags during composition, observing the collected state.
        preferredLocaleTagsProvider = appTags
        preferredLocaleProvider = appLocale
        onDispose {
            if (preferredLocaleTagsProvider === appTags) preferredLocaleTagsProvider = systemTags
            if (preferredLocaleProvider === appLocale) preferredLocaleProvider = systemLocale
        }
    }
}
