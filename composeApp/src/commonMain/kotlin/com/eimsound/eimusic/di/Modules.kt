package com.eimsound.eimusic.di

import com.eimsound.eimusic.AppVersion
import com.eimsound.eimusic.config.AppConfig
import com.eimsound.eimusic.auth.AuthRepository
import com.eimsound.eimusic.auth.AuthService
import com.eimsound.eimusic.data.InMemoryRepositories
import com.eimsound.eimusic.db.DbLibraryRepository
import com.eimsound.eimusic.db.DbPlaylistRepository
import com.eimsound.eimusic.db.DbSessionRepository
import com.eimsound.eimusic.db.EIMusicDatabase
import com.eimsound.eimusic.db.LibraryRepository
import com.eimsound.eimusic.db.PlaylistRepository
import com.eimsound.eimusic.db.NavigationSessionRepository
import com.eimsound.eimusic.db.PlaybackSessionRepository
import com.eimsound.eimusic.resolver.share.ShareLinkResolverFactory
import com.eimsound.eimusic.repository.TrackRepositoryFactory
import com.eimsound.eimusic.resolver.track.TrackUriResolverFactory
import com.eimsound.eimusic.getPlatform
import com.eimsound.eimusic.local.LocalService
import com.eimsound.eimusic.music.TrackSource
import com.eimsound.eimusic.network.AuthApi
import com.eimsound.eimusic.network.AuthApiImpl
import com.eimsound.eimusic.network.FallbackHttpClientFactory
import com.eimsound.eimusic.network.GitHubUpdateApi
import com.eimsound.eimusic.network.HttpClientProvider
import com.eimsound.eimusic.network.NeteaseApi
import com.eimsound.eimusic.network.NeteaseApiImpl
import com.eimsound.eimusic.network.RequestUrlProvider
import com.eimsound.eimusic.together.TogetherWebSocketClient
import com.eimsound.eimusic.network.UpdateApi
import com.eimsound.eimusic.playback.PlaybackEventBridge
import com.eimsound.eimusic.playback.PlaybackService
import com.eimsound.eimusic.playlist.PlaylistService
import com.eimsound.eimusic.repository.NeteaseTrackRepository
import com.eimsound.eimusic.repository.TrackRepository
import com.eimsound.eimusic.resolver.share.NeteaseShareLinkResolver
import com.eimsound.eimusic.resolver.share.ShareLinkResolver
import com.eimsound.eimusic.resolver.track.LocalUriResolver
import com.eimsound.eimusic.resolver.track.NeteaseUriResolver
import com.eimsound.eimusic.resolver.track.TrackUriResolver
import com.eimsound.eimusic.search.SearchService
import com.eimsound.eimusic.storage.IStorage
import com.eimsound.eimusic.storage.SettingsRepository
import com.eimsound.eimusic.storage.ConfigRepository
import com.eimsound.eimusic.together.TogetherService
import com.eimsound.eimusic.together.TogetherSyncManager
import com.eimsound.eimusic.util.UpdateService
import com.eimsound.eimusic.util.loadTrackFiles
import com.eimsound.eimusic.viewmodel.AuthViewModel
import com.eimsound.eimusic.viewmodel.ChannelViewModel
import com.eimsound.eimusic.viewmodel.ConfigViewModel
import com.eimsound.eimusic.viewmodel.LocalViewModel
import com.eimsound.eimusic.viewmodel.MyViewModel
import com.eimsound.eimusic.viewmodel.PlayerViewModel
import com.eimsound.eimusic.viewmodel.PlayingListViewModel
import com.eimsound.eimusic.viewmodel.SearchLandingViewModel
import com.eimsound.eimusic.viewmodel.SearchResultViewModel
import com.eimsound.eimusic.viewmodel.SettingViewModel
import com.eimsound.eimusic.viewmodel.TrackListViewModel
import com.eimsound.eimusic.viewmodel.UpdateViewModel
import com.eimsound.eimusic.viewmodel.WelcomeViewModel
import kotlinx.coroutines.Dispatchers
import org.koin.core.Koin
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.core.qualifier.named
import org.koin.dsl.module

/**
 * Koin 装配：以下模块按依赖方向排列，与平台无关；平台存储实现由各入口的 `platformModule()`
 * 选择 [databaseModule] 或 [inMemoryModule]。
 */

/** 服务端地址、数据源和通知设置的持久化。 */
val configModule = module {
    single { SettingsRepository(get()) }
    single { ConfigRepository(get()) }
    single<AppConfig> { get<ConfigRepository>().current() }
}

/** 登录态。 */
val authModule = module {
    single<AuthRepository> { AuthRepository(get()) }
    single<AuthService> { AuthService(get(), lazy { get() }) }
}

/** 一起听的同步与状态。 */
val togetherModule = module {
    single<TogetherSyncManager> { TogetherSyncManager(get(), get()) }
    single { TogetherService(get(), get(), get()) }
}

/** SQLDelight 数据库与仓储；Wasm 改用 [inMemoryModule]。 */
fun databaseModule(createDatabase: () -> EIMusicDatabase) = module {
    single(createdAtStart = true) { createDatabase() }
    single { DbPlaylistRepository(get()) }
    single { DbLibraryRepository(get()) }
    single { DbSessionRepository(get()) }
    single<PlaylistRepository> { get<DbPlaylistRepository>() }
    single<LibraryRepository> { get<DbLibraryRepository>() }
    single<NavigationSessionRepository> { get<DbSessionRepository>() }
    single<PlaybackSessionRepository> { get<DbSessionRepository>() }
}

/** 浏览器会话内的内存仓储。 */
val inMemoryModule = module {
    single<PlaylistRepository> { InMemoryRepositories.playlist }
    single<LibraryRepository> { InMemoryRepositories.library }
    single<NavigationSessionRepository> { InMemoryRepositories.navigationSession }
    single<PlaybackSessionRepository> { InMemoryRepositories.playbackSession }
}

/** HTTP / WebSocket 客户端与后端接口。 */
val networkModule = module {
    single<RequestUrlProvider> {
        RequestUrlProvider(get<AppConfig>().sources[TrackSource.NETEASE] ?: emptyList())
    }
    single<AuthApi> { AuthApiImpl(get<AppConfig>().server.http, get()) }
    single<HttpClientProvider> { HttpClientProvider("${get<AppConfig>().server.http}/auth/refresh", get()) }
    single<TogetherWebSocketClient> { TogetherWebSocketClient(get<AppConfig>().server.ws, get(), get()) }
    single<UpdateApi> { GitHubUpdateApi(get()) }
    single<NeteaseApi> {
        val requestUrlProvider = get<RequestUrlProvider>()
        NeteaseApiImpl(requestUrlProvider.url, FallbackHttpClientFactory.create(requestUrlProvider))
    }
}

/** 曲目/分享链接解析器，按数据源命名。 */
val resolverModule = module {
    single<TrackUriResolver>(named(TrackSource.NETEASE)) { NeteaseUriResolver(get(named(TrackSource.NETEASE))) }
    single<TrackUriResolver>(named(TrackSource.LOCAL)) { LocalUriResolver() }
    single<ShareLinkResolver>(named(TrackSource.NETEASE)) { NeteaseShareLinkResolver() }
}

/** 数据源仓储与工厂引用（工厂本身是 shared 里的 object，注入只为按类型取用）。 */
val repositoryModule = module {
    single<TrackRepository>(named(TrackSource.NETEASE)) { NeteaseTrackRepository(get()) }

    single<TrackUriResolverFactory> { TrackUriResolverFactory }
    single<ShareLinkResolverFactory> { ShareLinkResolverFactory }
    single<TrackRepositoryFactory> { TrackRepositoryFactory }
}

/** 应用状态容器（播放、搜索、歌单、本地曲库）。 */
val storeModule = module {
    single { PlaybackService(get(), get(), get(), get(), get(), Dispatchers.Default) }
    single(createdAtStart = true) { PlaybackEventBridge(get(), get(), Dispatchers.Default) }
    single { SearchService(get(), get()) }
    single { PlaylistService(get(), get(), get(), get()) }
    single { LocalService(get(), ::loadTrackFiles) }
}

/**
 * 界面 ViewModel 由应用宿主的 ViewModelStore 持有，切换路由时复用。宿主销毁时，
 * `AppViewModel.onCleared()` 取消其 viewModelScope。
 */
val viewModelModule = module {
    viewModel { SettingViewModel(get()) }
    viewModel { PlayingListViewModel(get()) }
    viewModel { PlayerViewModel(get()) }
    viewModel { ConfigViewModel(get()) }
    viewModel { AuthViewModel(get()) }
    viewModel { ChannelViewModel(get(), get()) }
    viewModel { MyViewModel(get()) }
    viewModel { TrackListViewModel(get(), get()) }
    viewModel { WelcomeViewModel(get()) }
    viewModel { LocalViewModel(get()) }
    viewModel { UpdateViewModel(get(), AppVersion.VERSION_NAME, getPlatform().type) }
    viewModel { SearchResultViewModel(get()) }
    viewModel { SearchLandingViewModel(get()) }
}

fun featureModules(): List<Module> = listOf(
    configModule,
    authModule,
    togetherModule,
    networkModule,
    resolverModule,
    repositoryModule,
    storeModule,
    viewModelModule,
)

/** 工厂注册表按数据源登记，必须在 Koin 启动后完成一次。 */
fun registerFeatureFactories(koin: Koin) {
    TrackRepositoryFactory.register(TrackSource.NETEASE, koin.get(named(TrackSource.NETEASE)))
    TrackUriResolverFactory.register(TrackSource.NETEASE, koin.get(named(TrackSource.NETEASE)))
    TrackUriResolverFactory.register(TrackSource.LOCAL, koin.get(named(TrackSource.LOCAL)))
    ShareLinkResolverFactory.register(TrackSource.NETEASE, koin.get(named(TrackSource.NETEASE)))
}
