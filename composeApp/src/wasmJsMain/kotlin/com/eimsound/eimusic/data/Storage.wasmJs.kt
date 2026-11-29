package com.eimsound.eimusic.data

import com.eimsound.eimusic.storage.IStorage
import com.eimsound.eimusic.storage.Persisted
import com.eimsound.eimusic.storage.storeKey
import kotlin.reflect.KClass

class Storage : IStorage {
    private val data = mutableMapOf<String, ByteArray>()

    override fun <T : Persisted> read(clazz: KClass<T>): ByteArray? = data[storeKey(clazz)]

    override fun <T : Persisted> write(clazz: KClass<T>, data: ByteArray) {
        this.data[storeKey(clazz)] = data
    }
}
