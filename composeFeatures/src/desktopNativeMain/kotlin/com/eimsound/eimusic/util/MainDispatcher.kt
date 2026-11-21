package com.eimsound.eimusic.util

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

/** Dispatcher supplied by the Native GUI entry point before app services are created. */
private var configuredAppMainDispatcher: CoroutineDispatcher = Dispatchers.Default

actual val appMainDispatcher: CoroutineDispatcher
    get() = configuredAppMainDispatcher

/** Install the SDL UI dispatcher from desktopNativeApp before initializing Koin. */
fun installAppMainDispatcher(dispatcher: CoroutineDispatcher) {
    configuredAppMainDispatcher = dispatcher
}
