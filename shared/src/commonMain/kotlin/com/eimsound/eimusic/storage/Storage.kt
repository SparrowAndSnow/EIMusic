package com.eimsound.eimusic.storage

/** 需要落盘的键；文件名的唯一来源，改名不会悄悄换文件。 */
enum class StorageKey(val fileName: String) {
    Settings("settings.json"),
    Auth("auth.json"),
    AppConfig("eimusic.json"),
}

/**
 * 平台持久化接缝：只负责「键 → 文本」的读写，JSON 编解码在各 Repository 里。
 * Android 用 SharedPreferences，桌面 / Native 用配置文件，浏览器落在页面内存。
 */
interface IStorage {
    fun read(key: StorageKey): String?
    fun write(key: StorageKey, value: String)
}
