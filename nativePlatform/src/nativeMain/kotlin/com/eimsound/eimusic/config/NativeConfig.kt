package com.eimsound.eimusic

expect fun defaultConfigDir(): String

/** Shared config directory exposed to platform clients. */
fun nativeConfigDir(): String = defaultConfigDir()
