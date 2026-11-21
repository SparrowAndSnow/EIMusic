package com.eimsound.eimusic.util

actual object ProxyUtils {
    actual fun configureSystemProxy(enabled: Boolean, host: String, port: Int) {
        // Kotlin/Native has no process-wide JVM proxy properties. Ktor engines
        // can be configured explicitly later if needed.
    }
}
