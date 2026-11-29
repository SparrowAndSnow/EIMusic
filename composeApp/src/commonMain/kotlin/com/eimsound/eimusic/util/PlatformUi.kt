package com.eimsound.eimusic.util

import com.eimsound.eimusic.PlatformType
import com.eimsound.eimusic.getPlatform

/**
 * 平台 UI 差异集中在这里，以数据形式表达：共享 composable 只读这些值，
 * 不再为每个平台复制一份 expect/actual。
 */
private val platformType: PlatformType
    get() = getPlatform().type

/** 全屏播放器的音量控制只在桌面端/浏览器提供；移动端交给系统音量键。 */
val platformSupportsVolumeControl: Boolean
    get() = platformType != PlatformType.ANDROID && platformType != PlatformType.IOS

/** Android 设置页只暴露主题项：语言、代理、本地目录由系统或其它入口管理。 */
val platformShowsAdvancedSettings: Boolean
    get() = platformType != PlatformType.ANDROID

