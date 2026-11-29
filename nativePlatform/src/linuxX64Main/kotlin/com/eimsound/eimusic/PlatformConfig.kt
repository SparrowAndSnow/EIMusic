package com.eimsound.eimusic

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.toKString
import platform.posix.getenv

@OptIn(ExperimentalForeignApi::class)
private fun configDir(): String = getenv("HOME")?.toKString()?.let { "$it/.config/eimusic" } ?: "/tmp/.config/eimusic"

actual fun defaultConfigDir(): String = configDir()
