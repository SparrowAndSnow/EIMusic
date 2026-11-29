package com.eimsound.eimusic.storage

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * 设置数据的唯一入口：内存里保留一份快照，写操作串行化并整体落盘。
 *
 * 底层持久化仍然按平台各自实现（[IStorage]），这里只负责「读写一次解码、
 * 并发写不互相覆盖、上层能观察变化」。
 */
class SettingsRepository(
    private val storage: IStorage,
) {
    private val writeLock = Mutex()
    private val _settings = MutableStateFlow(storage.get(Settings.DEFAULT))
    val settings: StateFlow<Settings> = _settings.asStateFlow()

    fun current(): Settings = _settings.value

    /** 读改写一次完成：transform 在锁内执行，结果整体落盘后再更新内存快照。 */
    suspend fun update(transform: (Settings) -> Settings) {
        writeLock.withLock {
            val next = transform(_settings.value)
            storage.save(next)
            _settings.value = next
        }
    }
}
