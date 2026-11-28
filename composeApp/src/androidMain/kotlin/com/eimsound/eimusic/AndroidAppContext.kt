package com.eimsound.eimusic

import android.app.Application

/**
 * Android app 入口注入的进程级 Context，供共享 feature actual 与宿主服务使用。
 *
 * Application 本体位于 androidApp；共享 feature 与宿主平台 actual 只依赖这里，
 * 避免库模块反向依赖应用模块。
 */
object AndroidAppContext {
    lateinit var application: Application

    const val FOREGROUND_SERVICE_CHANNEL_ID = "eimusic_foreground"
    const val NEW_MESSAGE_CHANNEL_ID = "eimusic_new_message"
}
