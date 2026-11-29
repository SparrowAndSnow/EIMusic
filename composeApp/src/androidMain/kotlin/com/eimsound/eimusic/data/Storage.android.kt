package com.eimsound.eimusic.data

import android.content.Context
import androidx.core.content.edit
import com.eimsound.eimusic.AndroidAppContext
import com.eimsound.eimusic.storage.IStorage
import com.eimsound.eimusic.storage.Persisted
import com.eimsound.eimusic.storage.storeKey
import kotlin.reflect.KClass

class Storage : IStorage {
    private val prefs by lazy {
        AndroidAppContext.application.applicationContext
            .getSharedPreferences("eimusic_prefs", Context.MODE_PRIVATE)
    }

    override fun <T : Persisted> read(clazz: KClass<T>): ByteArray? {
        return prefs.getString(storeKey(clazz), null)?.encodeToByteArray()
    }

    override fun <T : Persisted> write(clazz: KClass<T>, data: ByteArray) {
        prefs.edit { putString(storeKey(clazz), data.decodeToString()) }
    }
}
