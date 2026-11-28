package com.eimsound.eimusic.util

import kotlinx.coroutines.CoroutineDispatcher

/** UI dispatcher. On Native Desktop, the SDL host installs it before app composition. */
expect val appMainDispatcher: CoroutineDispatcher
