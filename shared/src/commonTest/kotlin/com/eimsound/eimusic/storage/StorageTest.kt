package com.eimsound.eimusic.storage

import com.eimsound.eimusic.config.AppConfig
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class InMemoryStorage : IStorage {
    val map = mutableMapOf<StorageKey, String>()
    override fun read(key: StorageKey): String? = map[key]
    override fun write(key: StorageKey, value: String) {
        map[key] = value
    }
}

class StorageTest {
    @Test
    fun settingsRoundTripThroughRepository() {
        val storage = InMemoryStorage()
        val repository = SettingsRepository(storage)
        assertEquals(Settings(), repository.current())

        kotlinx.coroutines.runBlocking {
            repository.updatePlayback { it.copy(volume = 0.5f) }
        }

        assertEquals(0.5f, SettingsRepository(storage).current().playback.volume)
    }

    @Test
    fun corruptJsonFallsBackToDefaults() {
        val storage = InMemoryStorage()
        storage.map[StorageKey.Settings] = "not json"
        assertEquals(Settings(), SettingsRepository(storage).current())
    }

    @Test
    fun configRepositoryUsesEimusicJsonKey() {
        val storage = InMemoryStorage()
        ConfigRepository(storage).save(AppConfig())
        assertTrue(storage.map.containsKey(StorageKey.AppConfig))
        assertEquals("eimusic.json", StorageKey.AppConfig.fileName)
    }
}
