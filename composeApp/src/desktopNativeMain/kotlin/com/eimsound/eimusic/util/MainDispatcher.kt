package com.eimsound.eimusic.util

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

actual val appMainDispatcher: CoroutineDispatcher
    get() = Dispatchers.Main.immediate
