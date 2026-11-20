package com.eimsound.eimusic.data

import com.eimsound.eimusic.config.AppConfig
import com.eimsound.eimusic.desktopNativeConfigDir
import com.eimsound.eimusic.storage.IStorage
import com.eimsound.eimusic.storage.Store
import com.eimsound.eimusic.storage.storageJson
import com.eimsound.eimusic.storage.storeKey
import kotlinx.io.buffered
import kotlinx.io.readByteArray
import kotlinx.io.files.Path
import kotlinx.io.files.SystemFileSystem
import kotlin.reflect.KClass

actual class Storage : IStorage {
    private val baseDir = desktopNativeConfigDir()

    init {
        SystemFileSystem.createDirectories(Path(baseDir))
        ensureConfigFile()
    }

    private fun ensureConfigFile() {
        val path = Path(baseDir, storeKey(AppConfig::class))
        if (!SystemFileSystem.exists(path)) {
            write(
                AppConfig::class,
                storageJson.encodeToString(AppConfig.serializer(), AppConfig()).encodeToByteArray()
            )
        }
    }

    actual override fun <T : Store> read(clazz: KClass<T>): ByteArray? {
        val path = Path(baseDir, storeKey(clazz))
        if (!SystemFileSystem.exists(path)) return null
        return runCatching {
            SystemFileSystem.source(path).buffered().use { source ->
                source.readByteArray()
            }
        }.getOrNull()
    }

    actual override fun <T : Store> write(clazz: KClass<T>, data: ByteArray) {
        runCatching {
            SystemFileSystem.sink(Path(baseDir, storeKey(clazz))).buffered().use { sink ->
                sink.write(data)
                sink.flush()
            }
        }
    }
}
