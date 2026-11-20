package com.eimsound.eimusic.di

import com.eimsound.eimusic.data.Storage
import com.eimsound.eimusic.inMemoryModule
import com.eimsound.eimusic.media.WasmMediaPlayerController
import com.eimsound.eimusic.media.NotificationService
import com.eimsound.eimusic.media.WasmNotificationService
import com.eimsound.eimusic.playback.IMediaPlayerController
import com.eimsound.eimusic.storage.IStorage
import com.eimsound.eimusic.util.UpdateService
import com.eimsound.eimusic.util.WasmUpdateService
import com.eimsound.eimusic.viewmodel.SettingViewModel
import com.eimsound.eimusic.viewmodel.SearchResultViewModel
import org.koin.dsl.module

fun wasmPlatformModule() = module {
    includes(inMemoryModule)

    single<IStorage>(createdAtStart = true) { Storage() }
    single<IMediaPlayerController>(createdAtStart = true) { WasmMediaPlayerController(get()) }
    single<NotificationService> {
        WasmNotificationService(get<SettingViewModel>().notificationState)
    }
    single<UpdateService> { WasmUpdateService(get()) }
    factory { SearchResultViewModel(get()) }
}
