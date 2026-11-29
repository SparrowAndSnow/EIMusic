package com.eimsound.eimusic.data

import com.eimsound.eimusic.storage.IStorage
import com.eimsound.eimusic.storage.StorageKey

/** 浏览器会话内的内存存储：刷新页面即清空。 */
class Storage : IStorage {
    private val values = mutableMapOf<StorageKey, String>()

    override fun read(key: StorageKey): String? = values[key]

    override fun write(key: StorageKey, value: String) {
        values[key] = value
    }
}
