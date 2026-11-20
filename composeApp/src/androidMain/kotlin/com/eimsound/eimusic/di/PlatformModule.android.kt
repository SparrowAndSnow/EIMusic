package com.eimsound.eimusic.di

import com.eimsound.eimusic.EIMusicMediaController
import com.eimsound.eimusic.data.Storage
import com.eimsound.eimusic.data.createEIMusicDatabase
import com.eimsound.eimusic.databaseModule
import com.eimsound.eimusic.media.AndroidMediaPlayerController
import com.eimsound.eimusic.media.NotificationService
import com.eimsound.eimusic.media.AndroidNotificationService
import com.eimsound.eimusic.playback.IMediaPlayerController
import com.eimsound.eimusic.storage.IStorage
import com.eimsound.eimusic.util.UpdateService
import com.eimsound.eimusic.util.AndroidUpdateService
import com.eimsound.eimusic.viewmodel.SettingViewModel
import com.eimsound.eimusic.viewmodel.SearchResultViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

fun androidPlatformModule() = module {
    includes(databaseModule(::createEIMusicDatabase))

    single<IStorage>(createdAtStart = true) { Storage() }
    single<EIMusicMediaController> {
        EIMusicMediaController().apply { connect() }
    }
    single<IMediaPlayerController>(createdAtStart = true) { AndroidMediaPlayerController(get()) }
    single<NotificationService> {
        AndroidNotificationService(get<SettingViewModel>().notificationState)
    }
    single<UpdateService> { AndroidUpdateService(get()) }
    viewModel { SearchResultViewModel(get()) }
}
