package com.eimsound.eimusic.storage

import com.eimsound.eimusic.music.PlayMode
import com.eimsound.eimusic.music.name
import kotlinx.serialization.Serializable

/**
 * 落盘的设置按用途分组：界面外观、播放、通知、网络、本地曲库。
 * 每组各自默认值，读写走 [SettingsRepository]（一次读改写、整体落盘）。
 */
@Serializable
data class Settings(
    val appearance: AppearanceSettings = AppearanceSettings(),
    val playback: PlaybackSettings = PlaybackSettings(),
    val notification: NotificationSettings = NotificationSettings(),
    val network: NetworkSettings = NetworkSettings(),
    val library: LibrarySettings = LibrarySettings(),
)

@Serializable
data class AppearanceSettings(
    val darkMode: Boolean = false,
    val themeFollowSystem: Boolean = true,
    val dynamicColor: Boolean = true,
    val language: String = "zh",
)

@Serializable
data class PlaybackSettings(
    val playMode: String = PlayMode.Loop.name,
    val volume: Float = 1f,
    val isMuted: Boolean = false,
)

@Serializable
data class NotificationSettings(
    val enabledNotification: Boolean = true,
    val enabledNotificationSound: Boolean = true,
)

@Serializable
data class NetworkSettings(
    val proxyHost: String? = null,
    val proxyPort: Int = 8080,
    val proxyEnabled: Boolean = false,
)

@Serializable
data class LibrarySettings(
    val localPath: Set<String> = emptySet(),
)
