package com.eimsound.eimusic.storage

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * 设置数据的唯一入口：内存快照 + 串行化写入，底层是各平台自己的 [IStorage]。
 * 分组更新走 [updateAppearance] 等方法，避免调用方自己 copy 整个 Settings。
 */
class SettingsRepository(
    private val storage: IStorage,
) {
    private val writeLock = Mutex()
    private val _settings = MutableStateFlow(readSettings())
    val settings: StateFlow<Settings> = _settings.asStateFlow()

    fun current(): Settings = _settings.value

    suspend fun update(transform: (Settings) -> Settings) {
        writeLock.withLock {
            val next = transform(_settings.value)
            storage.write(StorageKey.Settings, storageJson.encodeToString(Settings.serializer(), next))
            _settings.value = next
        }
    }

    suspend fun updateAppearance(transform: (AppearanceSettings) -> AppearanceSettings) =
        update { it.copy(appearance = transform(it.appearance)) }

    suspend fun updatePlayback(transform: (PlaybackSettings) -> PlaybackSettings) =
        update { it.copy(playback = transform(it.playback)) }

    suspend fun updateNotification(transform: (NotificationSettings) -> NotificationSettings) =
        update { it.copy(notification = transform(it.notification)) }

    suspend fun updateNetwork(transform: (NetworkSettings) -> NetworkSettings) =
        update { it.copy(network = transform(it.network)) }

    suspend fun updateLibrary(transform: (LibrarySettings) -> LibrarySettings) =
        update { it.copy(library = transform(it.library)) }

    private fun readSettings(): Settings {
        val raw = storage.read(StorageKey.Settings) ?: return Settings()
        return runCatching { storageJson.decodeFromString(Settings.serializer(), raw) }
            .getOrDefault(Settings())
    }
}
