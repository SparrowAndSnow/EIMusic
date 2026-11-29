package com.eimsound.eimusic.di

import com.eimsound.eimusic.data.Storage
import com.eimsound.eimusic.data.createEIMusicDatabase
import com.eimsound.eimusic.media.IosMediaPlayerController
import com.eimsound.eimusic.media.NotificationService
import com.eimsound.eimusic.media.IosNotificationService
import com.eimsound.eimusic.playback.IMediaPlayerController
import com.eimsound.eimusic.storage.IStorage
import com.eimsound.eimusic.util.UpdateService
import com.eimsound.eimusic.util.IosUpdateService
import com.eimsound.eimusic.storage.NotificationSettingsService
import org.koin.dsl.module

fun platformModule() = module {
    includes(databaseModule(::createEIMusicDatabase))

    single<IStorage>(createdAtStart = true) { Storage() }
    single<IMediaPlayerController>(createdAtStart = true) { IosMediaPlayerController(get()) }
    single<NotificationService> {
        IosNotificationService(get<NotificationSettingsService>().state)
    }
    single<UpdateService> { IosUpdateService(get()) }
}
