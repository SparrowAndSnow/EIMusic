package com.eimsound.eimusic.di

import com.eimsound.eimusic.data.Storage
import com.eimsound.eimusic.media.WasmMediaPlayerController
import com.eimsound.eimusic.media.NotificationService
import com.eimsound.eimusic.media.WasmNotificationService
import com.eimsound.eimusic.playback.IMediaPlayerController
import com.eimsound.eimusic.storage.IStorage
import com.eimsound.eimusic.util.UpdateService
import com.eimsound.eimusic.util.WasmUpdateService
import com.eimsound.eimusic.storage.NotificationSettingsStore
import org.koin.dsl.module

fun platformModule() = module {
    includes(inMemoryModule)

    single<IStorage>(createdAtStart = true) { Storage() }
    single<IMediaPlayerController>(createdAtStart = true) { WasmMediaPlayerController(get()) }
    single<NotificationService> {
        WasmNotificationService(get<NotificationSettingsStore>().state)
    }
    single<UpdateService> { WasmUpdateService(get()) }
}
