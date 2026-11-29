package com.eimsound.eimusic.storage

import com.eimsound.eimusic.config.AppConfig

/** 服务端地址与数据源配置的读写；数据量小，读写整对象即可。 */
class ConfigRepository(
    private val storage: IStorage,
) {
    fun current(): AppConfig {
        val raw = storage.read(StorageKey.AppConfig) ?: return AppConfig()
        return runCatching { storageJson.decodeFromString(AppConfig.serializer(), raw) }
            .getOrDefault(AppConfig())
    }

    fun save(config: AppConfig) {
        storage.write(StorageKey.AppConfig, storageJson.encodeToString(AppConfig.serializer(), config))
    }
}
