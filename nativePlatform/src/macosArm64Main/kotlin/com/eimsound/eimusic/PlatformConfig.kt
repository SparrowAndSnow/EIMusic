package com.eimsound.eimusic

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.toKString
import platform.posix.getenv

@OptIn(ExperimentalForeignApi::class)
private fun configDir(): String = getenv("HOME")?.toKString()?.let { "$it/Library/Application Support/eimusic" } ?: "/tmp/Library/Application Support/eimusic"

actual fun defaultConfigDir(): String = configDir()
