package com.eimsound.eimusic.data

import com.eimsound.eimusic.storage.IStorage
import com.eimsound.eimusic.storage.StorageKey
import java.io.File

class Storage : IStorage {
    private val baseDir = File("${System.getProperty("user.home")}/.config/eimusic").also { it.mkdirs() }

    override fun read(key: StorageKey): String? {
        val file = File(baseDir, key.fileName)
        return if (file.exists()) file.readText() else null
    }

    override fun write(key: StorageKey, value: String) {
        val file = File(baseDir, key.fileName)
        // 先写临时文件再原子替换，避免崩溃留下半截 JSON
        val temp = File(baseDir, "${key.fileName}.tmp")
        temp.writeText(value)
        if (!temp.renameTo(file)) {
            file.writeText(value)
            temp.delete()
        }
    }
}
