package com.eimsound.eimusic.di

import com.eimsound.eimusic.EIMusicMediaController
import com.eimsound.eimusic.data.Storage
import com.eimsound.eimusic.databaseModule
import com.eimsound.eimusic.media.MediaPlayerController
import com.eimsound.eimusic.media.NotificationService
import com.eimsound.eimusic.playback.IMediaPlayerController
import com.eimsound.eimusic.storage.IStorage
import com.eimsound.eimusic.util.UpdateService
import com.eimsound.eimusic.viewmodel.SettingViewModel
import org.koin.dsl.module

fun androidPlatformModule() = module {
    includes(databaseModule)

    single<IStorage>(createdAtStart = true) { Storage() }
    single<EIMusicMediaController> {
        EIMusicMediaController().apply { connect() }
    }
    single<IMediaPlayerController>(createdAtStart = true) { MediaPlayerController(get()) }
    single<NotificationService> {
        NotificationService(get<SettingViewModel>().notificationState)
    }
    single<UpdateService> { UpdateService(get()) }
}
