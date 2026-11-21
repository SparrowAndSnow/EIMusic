package com.eimsound.eimusic.util

import kotlinx.coroutines.CoroutineDispatcher

/**
 * Platform main dispatcher.
 *
 * Kotlin/Native (non-Apple) does not provide `Dispatchers.Main`, so desktop-native
 * falls back to a background dispatcher until a UI-loop dispatcher is wired.
 */
expect val appMainDispatcher: CoroutineDispatcher
