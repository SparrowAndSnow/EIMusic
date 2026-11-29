package com.eimsound.eimusic.storage

import kotlin.reflect.KClass

interface IStorage {
    fun <T : Persisted> read(clazz: KClass<T>): ByteArray?
    fun <T : Persisted> write(clazz: KClass<T>, data: ByteArray)
}

interface Persisted
