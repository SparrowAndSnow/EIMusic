package com.eimsound.eimusic.lang

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.ProvidedValue
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.staticCompositionLocalOf
import com.compose.sdl.res.preferredLocaleProvider
import com.compose.sdl.res.preferredLocaleTagsProvider

private val localLocale = staticCompositionLocalOf { "en" }
private val selectedLocaleTag = mutableStateOf<String?>(null)

private var previousLocaleProvider: (() -> Pair<String, String>)? = null
private var installedLocaleProvider: (() -> Pair<String, String>)? = null
private var previousLocaleTagsProvider: (() -> List<String>)? = null
private var installedLocaleTagsProvider: (() -> List<String>)? = null

private fun installLocaleProviders() {
    if (installedLocaleTagsProvider != null && preferredLocaleTagsProvider === installedLocaleTagsProvider) return

    previousLocaleTagsProvider = preferredLocaleTagsProvider
    val tagsProvider: () -> List<String> = {
        selectedLocaleTag.value?.let(::listOf) ?: previousLocaleTagsProvider?.invoke().orEmpty()
    }
    installedLocaleTagsProvider = tagsProvider
    preferredLocaleTagsProvider = tagsProvider

    previousLocaleProvider = preferredLocaleProvider
    val localeProvider: () -> Pair<String, String> = {
        selectedLocaleTag.value?.let { tag ->
            val parts = tag.replace('_', '-').split('-')
            val language = parts.firstOrNull().orEmpty()
            val region = parts.drop(1).lastOrNull { it.length == 2 || it.length == 3 }.orEmpty()
            language to region
        } ?: previousLocaleProvider?.invoke() ?: ("" to "")
    }
    installedLocaleProvider = localeProvider
    preferredLocaleProvider = localeProvider
}

private fun restoreLocaleProviders() {
    if (preferredLocaleTagsProvider === installedLocaleTagsProvider) {
        preferredLocaleTagsProvider = previousLocaleTagsProvider
    }
    if (preferredLocaleProvider === installedLocaleProvider) {
        preferredLocaleProvider = previousLocaleProvider
    }
    installedLocaleTagsProvider = null
    installedLocaleProvider = null
    previousLocaleTagsProvider = null
    previousLocaleProvider = null
    selectedLocaleTag.value = null
}

actual object Locale {
    actual val current: String
        @Composable get() = localLocale.current

    @Composable
    actual infix fun provides(value: String?): ProvidedValue<*> {
        DisposableEffect(Unit) {
            installLocaleProviders()
            onDispose(::restoreLocaleProviders)
        }
        SideEffect { selectedLocaleTag.value = value }
        return localLocale.provides(value ?: "en")
    }
}
