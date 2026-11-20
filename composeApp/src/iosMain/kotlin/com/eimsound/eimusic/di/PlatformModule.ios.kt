package com.eimsound.eimusic.di

import com.eimsound.eimusic.data.Storage
import com.eimsound.eimusic.data.createEIMusicDatabase
import com.eimsound.eimusic.databaseModule
import com.eimsound.eimusic.media.IosMediaPlayerController
import com.eimsound.eimusic.media.NotificationService
import com.eimsound.eimusic.media.IosNotificationService
import com.eimsound.eimusic.playback.IMediaPlayerController
import com.eimsound.eimusic.storage.IStorage
import com.eimsound.eimusic.util.UpdateService
import com.eimsound.eimusic.util.IosUpdateService
import com.eimsound.eimusic.viewmodel.SettingViewModel
import com.eimsound.eimusic.viewmodel.SearchResultViewModel
import org.koin.dsl.module

fun iosPlatformModule() = module {
    includes(databaseModule(::createEIMusicDatabase))

    single<IStorage>(createdAtStart = true) { Storage() }
    single<IMediaPlayerController>(createdAtStart = true) { IosMediaPlayerController(get()) }
    single<NotificationService> {
        IosNotificationService(get<SettingViewModel>().notificationState)
    }
    single<UpdateService> { IosUpdateService(get()) }
    factory { SearchResultViewModel(get()) }
}
