package com.eimsound.eimusic

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.toKString
import kotlinx.cinterop.ByteVar
import kotlinx.cinterop.allocArray
import kotlinx.cinterop.memScoped
import platform.windows.GetEnvironmentVariableA

@OptIn(ExperimentalForeignApi::class)
private fun configDir(): String {
    val appdata = getEnvVar("APPDATA") ?: "C:\\Users\\Default\\AppData\\Roaming"
    return "$appdata\\eimusic"
}
@OptIn(ExperimentalForeignApi::class)
private fun getEnvVar(name: String): String? = memScoped {
    val size = GetEnvironmentVariableA(name, null, 0u)
    if (size == 0u) return@memScoped null
    val buf = allocArray<ByteVar>(size.toInt())
    val resultSize = GetEnvironmentVariableA(name, buf, size)
    if (resultSize == 0u || resultSize > size) return@memScoped null
    buf.toKString()
}

actual fun defaultConfigDir(): String = configDir()
