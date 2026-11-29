package com.eimsound.eimusic.data

import com.eimsound.eimusic.storage.IStorage
import com.eimsound.eimusic.storage.StorageKey
import platform.Foundation.NSUserDefaults

class Storage : IStorage {
    private val defaults = NSUserDefaults.standardUserDefaults

    override fun read(key: StorageKey): String? = defaults.stringForKey(key.fileName)

    override fun write(key: StorageKey, value: String) {
        defaults.setObject(value, forKey = key.fileName)
    }
}
