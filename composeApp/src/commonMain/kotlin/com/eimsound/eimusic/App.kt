package com.eimsound.eimusic

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSerializable
import androidx.compose.ui.Modifier
import androidx.savedstate.compose.serialization.serializers.SnapshotStateListSerializer
import com.eimsound.eimusic.db.SessionRepository
import com.eimsound.eimusic.layout.BottomBar
import com.eimsound.eimusic.layout.DefaultLayout
import com.eimsound.eimusic.layout.SideBar
import com.eimsound.eimusic.layout.SidebarComponent
import com.eimsound.eimusic.layout.TopBar
import com.eimsound.eimusic.route.LocalRoute
import com.eimsound.eimusic.route.MyRoute
import com.eimsound.eimusic.route.Route
import com.eimsound.eimusic.route.SearchResultRoute
import com.eimsound.eimusic.route.SettingRoute
import com.eimsound.eimusic.route.TogetherRoute
import com.eimsound.eimusic.route.WelcomeRoute
import com.eimsound.eimusic.route.routes
import com.eimsound.eimusic.theme.EIMusicTheme
import com.eimsound.eimusic.viewmodel.DefaultLayoutViewModel
import com.eimsound.eimusic.views.ChannelView
import com.eimsound.eimusic.views.FullScreenPlayer
import com.eimsound.eimusic.views.LocalView
import com.eimsound.eimusic.views.MyView
import com.eimsound.eimusic.views.SearchResultView
import com.eimsound.eimusic.views.SettingView
import com.eimsound.eimusic.views.WelcomeView
import com.eimsound.eimusic.views.disposeSearchResultViewModel
import com.eimsound.eimusic.views.rememberSearchResultViewModel
import com.eimsound.eimusic.di.koinInject
import com.eimsound.eimusic.di.koinViewModel
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.core.qualifier.named
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module

@Composable
fun App(
    windowFrame: @Composable (
        content: @Composable (windowInset: WindowInsets, contentInset: WindowInsets) -> Unit
    ) -> Unit = { it(WindowInsets(), WindowInsets()) },
) {
    AppEnvironment {
        EIMusicTheme {
            val defaultLayoutViewModel = koinViewModel<DefaultLayoutViewModel>()
            val sideBarState by defaultLayoutViewModel.sideBarState.collectAsState()
            val navigationDrawerState by defaultLayoutViewModel.navigationDrawerState.collectAsState()
            val showFullScreenPlayer by defaultLayoutViewModel.fullScreenPlayerState.collectAsState()
            val sessionRepository = koinInject<SessionRepository>()
            val backStack: MutableList<Route> = rememberSerializable(serializer = SnapshotStateListSerializer()) {
                mutableStateListOf(routes.getOrNull(sessionRepository.load().lastTab) ?: WelcomeRoute)
            }
            windowFrame { windowInset, contentInset ->
                // 主界面
                DefaultLayout(
                    modifier = Modifier.statusBarsPadding()
                        .windowInsetsPadding(windowInset),
                    topBar = { TopBar({ backStack.add(SearchResultRoute(it)) }) },
                    bottomBar = { BottomBar() },
                    isNavigationDrawerExpanded = navigationDrawerState.isExpanded,
                    onToggleNavigationDrawer = { defaultLayoutViewModel.toggleDrawer() },
                    showSideBar = sideBarState.showSideBar,
                    sideBar = {
                        SideBar(sideBarState.sidebarComponent) {
                            defaultLayoutViewModel.updateSideBar(
                                false,
                                SidebarComponent.PLAYLIST
                            )
                        }
                    },
                    floatingActionButton = {
//                            FloatingActionButton()
                    },
                    backStack = backStack
                ) {
                    entry<WelcomeRoute> {
                        WelcomeView()
                    }
                    entry<SearchResultRoute> {
                        SearchResultView(
                            it.query,
                            rememberSearchResultViewModel(),
                            ::disposeSearchResultViewModel,
                        )
                    }
                    entry<MyRoute> {
                        MyView()
                    }
                    entry<LocalRoute> {
                        LocalView()
                    }
                    entry<TogetherRoute> {
                        ChannelView(onBack = { /* 返回处理 */ })
                    }
                    entry<SettingRoute> {
                        SettingView(it.showLogin)
                    }
                }
            }

            // 全屏播放界面
            AnimatedVisibility(
                visible = showFullScreenPlayer.isShow,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
            ) {
                FullScreenPlayer(
                    onDismiss = { defaultLayoutViewModel.updateFullScreenPlayer(false) }
                )
            }
        }
    }
}


val viewModelModule = module {
    single(createdAtStart = true) { DefaultLayoutViewModel(get()) }
}

fun initKoin(
    platformModule: Module,
    appDeclaration: KoinAppDeclaration = {},
) =
    startKoin {
        appDeclaration()
        modules(
            platformModule,
            *featureModules().toTypedArray(),
            viewModelModule,
        )
    }.also { registerFeatureFactories(it.koin) }
