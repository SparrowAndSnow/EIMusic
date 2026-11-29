package com.eimsound.eimusic.di

import com.eimsound.eimusic.EIMusicMediaController
import com.eimsound.eimusic.data.Storage
import com.eimsound.eimusic.data.createEIMusicDatabase
import com.eimsound.eimusic.media.AndroidMediaPlayerController
import com.eimsound.eimusic.media.NotificationService
import com.eimsound.eimusic.media.AndroidNotificationService
import com.eimsound.eimusic.playback.IMediaPlayerController
import com.eimsound.eimusic.storage.IStorage
import com.eimsound.eimusic.util.UpdateService
import com.eimsound.eimusic.util.AndroidUpdateService
import com.eimsound.eimusic.storage.NotificationSettingsService
import org.koin.dsl.module

fun platformModule() = module {
    includes(databaseModule(::createEIMusicDatabase))

    single<IStorage>(createdAtStart = true) { Storage() }
    single<EIMusicMediaController> {
        EIMusicMediaController().apply { connect() }
    }
    single<IMediaPlayerController>(createdAtStart = true) { AndroidMediaPlayerController(get()) }
    single<NotificationService> {
        AndroidNotificationService(get<NotificationSettingsService>().state)
    }
    single<UpdateService> { AndroidUpdateService(get()) }
}
