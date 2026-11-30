package com.eimsound.eimusic.di

import com.eimsound.eimusic.audio.NativeAudioEngine
import com.eimsound.eimusic.console.restoreConsoleMode
import com.eimsound.eimusic.defaultCacheDir
import com.eimsound.eimusic.audio.PlayerController
import com.eimsound.eimusic.auth.AuthRepository
import com.eimsound.eimusic.auth.AuthService
import com.eimsound.eimusic.config.AppConfig
import com.eimsound.eimusic.db.DbLibraryRepository
import com.eimsound.eimusic.db.DbPlaylistRepository
import com.eimsound.eimusic.db.DbSessionRepository
import com.eimsound.eimusic.db.LibraryRepository
import com.eimsound.eimusic.db.PlaylistRepository
import com.eimsound.eimusic.db.NavigationSessionRepository
import com.eimsound.eimusic.db.PlaybackSessionRepository
import com.eimsound.eimusic.db.createNativeEIMusicDatabase
import com.eimsound.eimusic.nativeConfigDir
import com.eimsound.eimusic.resolver.share.ShareLinkResolverFactory
import com.eimsound.eimusic.repository.TrackRepositoryFactory
import com.eimsound.eimusic.resolver.track.TrackUriResolverFactory
import com.eimsound.eimusic.music.TrackSource
import com.eimsound.eimusic.network.AuthApi
import com.eimsound.eimusic.network.AuthApiImpl
import com.eimsound.eimusic.network.GitHubUpdateApi
import com.eimsound.eimusic.network.UpdateApi
import com.eimsound.eimusic.network.HttpClientProvider
import com.eimsound.eimusic.network.NeteaseApi
import com.eimsound.eimusic.network.NeteaseApiImpl
import com.eimsound.eimusic.network.FallbackHttpClientFactory
import com.eimsound.eimusic.network.RequestUrlProvider
import com.eimsound.eimusic.playback.IMediaPlayerController
import com.eimsound.eimusic.playback.PlaybackService
import com.eimsound.eimusic.playlist.PlaylistService
import com.eimsound.eimusic.local.LocalService
import com.eimsound.eimusic.util.loadTrackFiles
import com.eimsound.eimusic.search.SearchService
import com.eimsound.eimusic.repository.NeteaseTrackRepository
import com.eimsound.eimusic.repository.TrackRepository
import com.eimsound.eimusic.resolver.track.LocalUriResolver
import com.eimsound.eimusic.resolver.track.NeteaseUriResolver
import com.eimsound.eimusic.storage.IStorage
import com.eimsound.eimusic.storage.SettingsRepository
import com.eimsound.eimusic.storage.NativeStorage
import com.eimsound.eimusic.storage.ConfigRepository
import com.eimsound.eimusic.together.TogetherWebSocketClient
import com.eimsound.eimusic.resolver.share.NeteaseShareLinkResolver
import com.eimsound.eimusic.together.TogetherService
import com.eimsound.eimusic.together.TogetherSyncManager
import com.eimsound.eimusic.util.TuiLogger
import com.eimsound.eimusic.viewmodel.AuthViewModel
import com.eimsound.eimusic.viewmodel.ChannelViewModel
import com.eimsound.eimusic.viewmodel.LocalViewModel
import com.eimsound.eimusic.viewmodel.PlaylistViewModel
import com.eimsound.eimusic.viewmodel.PlayerViewModel
import com.eimsound.eimusic.viewmodel.SearchViewModel
import org.koin.core.context.startKoin
import org.koin.core.KoinApplication
import org.koin.dsl.module

fun systemModule() = module {
    single { NativeAudioEngine(TuiLogger::log, ::restoreConsoleMode) }
    single<IMediaPlayerController> {
        PlayerController(
            engine = get(),
            httpClient = get<HttpClientProvider>().client,
            cacheDir = defaultCacheDir(),
            log = TuiLogger::log,
        )
    }
    single<IStorage> { NativeStorage() }
    single(createdAtStart = true) { createNativeEIMusicDatabase(nativeConfigDir(), TuiLogger::log) }
    single { DbPlaylistRepository(get()) }
    single { DbLibraryRepository(get()) }
    single { DbSessionRepository(get()) }
    single<PlaylistRepository> { get<DbPlaylistRepository>() }
    single<LibraryRepository> { get<DbLibraryRepository>() }
    single<NavigationSessionRepository> { get<DbSessionRepository>() }
    single<PlaybackSessionRepository> { get<DbSessionRepository>() }
    single { SettingsRepository(get()) }
    single { ConfigRepository(get()) }
    single<AppConfig> { get<ConfigRepository>().current() }
    single { HttpClientProvider("${get<AppConfig>().server.http}/auth/refresh", get()) }
    single<UpdateApi> { GitHubUpdateApi(get()) }
    single<AuthApi> { AuthApiImpl(get<AppConfig>().server.http, get()) }
    single { AuthRepository(get()) }
    single { AuthService(get(), lazy { get() }) }
}

fun networkModule() = module {
    single { RequestUrlProvider(get<AppConfig>().sources[TrackSource.NETEASE] ?: emptyList()) }
    single<NeteaseApi> {
        val requestUrlProvider = get<RequestUrlProvider>()
        NeteaseApiImpl(requestUrlProvider.url, FallbackHttpClientFactory.create(requestUrlProvider) { failed, next ->
            TuiLogger.log("Switching netease domain: $failed -> $next")
        })
    }
}

val repositoryModule = module {
    single<TrackRepository> { NeteaseTrackRepository(get()) }
    single { TrackRepositoryFactory }
    single { TrackUriResolverFactory }
    single { ShareLinkResolverFactory }
}

fun viewModelModule() = module {
    single { PlaybackService(get(), get(), get(), get(), get()) }
    single(createdAtStart = true) { com.eimsound.eimusic.playback.PlaybackEventBridge(get(), get()) }
    single { PlayerViewModel(get()) }
    single { SearchService(get(), get()) }
    single { SearchViewModel(get()) }
    single { AuthViewModel(get()) }
    single { TogetherWebSocketClient(get<AppConfig>().server.ws, get(), get()) }
    single { TogetherSyncManager(get(), get()) }
    single { TogetherService(get(), get(), get(), TuiLogger::log) }
    single { PlaylistService(get(), get(), get(), get(), TuiLogger::log) }
    single { PlaylistViewModel(get()) }
    single { LocalService(get(), ::loadTrackFiles) }
    single { LocalViewModel(get()) }
    single { ChannelViewModel(get()) }
}

fun initKoin(): KoinApplication = startKoin {
    modules(systemModule(), networkModule(), repositoryModule, viewModelModule())
}.also { koinApp ->
    val koin = koinApp.koin
    TrackRepositoryFactory.register(TrackSource.NETEASE, koin.get<TrackRepository>())
    TrackUriResolverFactory.register(TrackSource.NETEASE, NeteaseUriResolver(koin.get()))
    TrackUriResolverFactory.register(TrackSource.LOCAL, LocalUriResolver())

    ShareLinkResolverFactory.register(TrackSource.NETEASE, NeteaseShareLinkResolver())
}
