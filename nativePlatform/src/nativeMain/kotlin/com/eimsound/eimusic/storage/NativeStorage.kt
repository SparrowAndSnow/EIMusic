package com.eimsound.eimusic.storage

import com.eimsound.eimusic.defaultConfigDir
import kotlinx.io.buffered
import kotlinx.io.files.Path
import kotlinx.io.files.SystemFileSystem
import kotlinx.io.readString
import kotlinx.io.writeString

/** 桌面原生端：每个键一个 JSON 文件，写在平台配置目录下。 */
class NativeStorage(
    private val basePath: String = defaultConfigDir(),
) : IStorage {
    init {
        SystemFileSystem.createDirectories(Path(basePath))
    }

    override fun read(key: StorageKey): String? {
        val path = Path("$basePath/${key.fileName}")
        if (!SystemFileSystem.exists(path)) return null
        return runCatching {
            SystemFileSystem.source(path).buffered().use { it.readString() }
        }.getOrNull()
    }

    override fun write(key: StorageKey, value: String) {
        runCatching {
            SystemFileSystem.sink(Path("$basePath/${key.fileName}")).buffered().use { it.writeString(value) }
        }
    }
}
