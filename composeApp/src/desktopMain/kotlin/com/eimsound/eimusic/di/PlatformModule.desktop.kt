package com.eimsound.eimusic.di

import com.eimsound.eimusic.data.Storage
import com.eimsound.eimusic.data.createEIMusicDatabase
import com.eimsound.eimusic.databaseModule
import com.eimsound.eimusic.media.DesktopMediaPlayerController
import com.eimsound.eimusic.media.NotificationService
import com.eimsound.eimusic.media.DesktopNotificationService
import com.eimsound.eimusic.playback.IMediaPlayerController
import com.eimsound.eimusic.storage.IStorage
import com.eimsound.eimusic.util.UpdateService
import com.eimsound.eimusic.util.DesktopUpdateService
import com.eimsound.eimusic.viewmodel.SettingViewModel
import com.eimsound.eimusic.viewmodel.SearchResultViewModel
import org.koin.dsl.module

fun desktopPlatformModule() = module {
    includes(databaseModule(::createEIMusicDatabase))

    single<IStorage>(createdAtStart = true) { Storage() }
    single<IMediaPlayerController>(createdAtStart = true) { DesktopMediaPlayerController(get()) }
    single<NotificationService> {
        DesktopNotificationService(get<SettingViewModel>().notificationState)
    }
    single<UpdateService> { DesktopUpdateService(get()) }
    factory { SearchResultViewModel(get()) }
}
