package com.eimsound.eimusic.di

import com.eimsound.eimusic.data.createEIMusicDatabase
import com.eimsound.eimusic.media.NativeMediaPlayerController
import com.eimsound.eimusic.media.NotificationService
import com.eimsound.eimusic.media.NativeNotificationService
import com.eimsound.eimusic.playback.IMediaPlayerController
import com.eimsound.eimusic.storage.IStorage
import com.eimsound.eimusic.storage.NativeStorage
import com.eimsound.eimusic.nativeConfigDir
import com.eimsound.eimusic.util.UpdateService
import com.eimsound.eimusic.util.NativeUpdateService
import com.eimsound.eimusic.storage.NotificationSettingsService
import org.koin.dsl.module

fun platformModule() = module {
    includes(databaseModule(::createEIMusicDatabase))

    single<IStorage>(createdAtStart = true) { NativeStorage(nativeConfigDir()) }
    single<IMediaPlayerController>(createdAtStart = true) { NativeMediaPlayerController() }
    single<NotificationService> {
        NativeNotificationService(get<NotificationSettingsService>().state)
    }
    single<UpdateService> { NativeUpdateService(get()) }
}
