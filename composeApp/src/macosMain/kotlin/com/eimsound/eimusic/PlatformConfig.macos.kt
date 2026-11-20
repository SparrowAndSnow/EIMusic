package com.eimsound.eimusic

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.toKString
import platform.posix.getenv

@OptIn(ExperimentalForeignApi::class)
actual fun desktopNativeConfigDir(): String {
    val home = getenv("HOME")?.toKString() ?: "/tmp"
    return "$home/Library/Application Support/eimusic"
}
