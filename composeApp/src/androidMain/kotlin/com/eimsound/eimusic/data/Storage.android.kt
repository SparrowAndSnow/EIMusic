package com.eimsound.eimusic.data

import android.content.Context
import androidx.core.content.edit
import com.eimsound.eimusic.AndroidAppContext
import com.eimsound.eimusic.storage.IStorage
import com.eimsound.eimusic.storage.StorageKey

class Storage : IStorage {
    private val prefs by lazy {
        AndroidAppContext.application.applicationContext
            .getSharedPreferences("eimusic_prefs", Context.MODE_PRIVATE)
    }

    override fun read(key: StorageKey): String? = prefs.getString(key.fileName, null)

    override fun write(key: StorageKey, value: String) {
        prefs.edit { putString(key.fileName, value) }
    }
}
