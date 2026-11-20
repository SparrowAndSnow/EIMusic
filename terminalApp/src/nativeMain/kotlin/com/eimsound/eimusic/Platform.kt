package com.eimsound.eimusic

import kotlin.experimental.ExperimentalNativeApi
import kotlin.native.OsFamily
import kotlin.native.Platform

@OptIn(ExperimentalNativeApi::class)
actual fun currentOsName(): String = when (Platform.osFamily) {
    OsFamily.LINUX -> "linux"
    OsFamily.WINDOWS -> "windows"
    OsFamily.MACOSX -> "osx"
    else -> "unknown"
}
