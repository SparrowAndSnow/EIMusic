package com.eimsound.eimusic

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSerializable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.compose.serialization.serializers.SnapshotStateListSerializer
import coil3.compose.AsyncImage
import com.eimsound.eimusic.auth.AuthState
import com.eimsound.eimusic.components.CommonPlayerBar
import com.eimsound.eimusic.components.PlayingList
import com.eimsound.eimusic.db.NavigationSessionRepository
import com.eimsound.eimusic.layout.ExpressiveNavigationScaffold
import com.eimsound.eimusic.route.MyRoute
import com.eimsound.eimusic.route.Route
import com.eimsound.eimusic.route.SearchLandingRoute
import com.eimsound.eimusic.route.SearchResultRoute
import com.eimsound.eimusic.route.SettingRoute
import com.eimsound.eimusic.route.TogetherRoute
import com.eimsound.eimusic.route.TopLevelRoute
import com.eimsound.eimusic.route.WelcomeRoute
import com.eimsound.eimusic.route.localizedRouteName
import com.eimsound.eimusic.search.SearchFilter
import com.eimsound.eimusic.theme.EIMusicTheme
import com.eimsound.eimusic.util.onBackHandler
import com.eimsound.eimusic.util.platformSupportsVolumeControl
import com.eimsound.eimusic.viewmodel.AuthViewModel
import com.eimsound.eimusic.views.ChannelView
import com.eimsound.eimusic.views.FullScreenPlayer
import com.eimsound.eimusic.views.MyView
import com.eimsound.eimusic.views.SearchLanding
import com.eimsound.eimusic.views.SearchResultView
import com.eimsound.eimusic.views.SettingView
import com.eimsound.eimusic.views.WelcomeView
import eimusic.composeapp.generated.resources.Res
import eimusic.composeapp.generated.resources.action_back
import eimusic.composeapp.generated.resources.arrow_back_24px
import eimusic.composeapp.generated.resources.person_24px
import eimusic.composeapp.generated.resources.search
import eimusic.composeapp.generated.resources.search_24px
import eimusic.composeapp.generated.resources.search_results_title
import eimusic.composeapp.generated.resources.setting_account
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ExpressiveApp(
    windowFrame: @Composable (
        content: @Composable (windowInset: WindowInsets, contentInset: WindowInsets) -> Unit
    ) -> Unit = { it(WindowInsets(), WindowInsets()) },
) {
    // 全 App 共用一个 ViewModelStore：ViewModel 首次用到时创建，切页面不重建，
    // 只在退出组合时统一清理。上游已有 owner（Android Activity）时沿用上游。
    val parentOwner = LocalViewModelStoreOwner.current
    val rootOwner = remember {
        object : ViewModelStoreOwner {
            override val viewModelStore = ViewModelStore()
        }
    }
    DisposableEffect(rootOwner) {
        onDispose { rootOwner.viewModelStore.clear() }
    }
    CompositionLocalProvider(LocalViewModelStoreOwner provides (parentOwner ?: rootOwner)) {
        AppEnvironment {
            EIMusicTheme {
                windowFrame { windowInset, _ ->
                    Box(Modifier.fillMaxSize().windowInsetsPadding(windowInset)) {
                        ExpressiveShell()
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExpressiveShell() {
    val sessionRepository = koinInject<NavigationSessionRepository>()
    val settingsRoute = SettingRoute()
    val primaryRoutes = listOf(WelcomeRoute, SearchLandingRoute, MyRoute, TogetherRoute)
    val backStack: MutableList<Route> = rememberSerializable(serializer = SnapshotStateListSerializer()) {
        val root = when (sessionRepository.loadLastTab()) {
            1, 2 -> MyRoute
            3 -> TogetherRoute
            else -> WelcomeRoute
        }
        mutableStateListOf(root)
    }
    val settingsSelected = backStack.lastOrNull() is SettingRoute
    val selectedRoot = backStack.lastOrNull { it in primaryRoutes } ?: WelcomeRoute
    var queueVisible by remember { mutableStateOf(false) }
    var isFullScreen by remember { mutableStateOf(false) }
    var playerBarHeight by remember { mutableStateOf(0.dp) }
    val density = LocalDensity.current

    fun openRoot(route: Route) {
        backStack.clear()
        backStack.add(route)
        val legacyIndex = when (route) {
            WelcomeRoute -> 0
            MyRoute -> 1
            TogetherRoute -> 3
            else -> null
        }
        legacyIndex?.let(sessionRepository::saveTab)
    }

    fun goBack() {
        if (backStack.size > 1) backStack.removeLastOrNull()
        else if (backStack.lastOrNull() != WelcomeRoute) openRoot(WelcomeRoute)
    }

    fun submitSearch(query: String, filter: SearchFilter) {
        if (query.isNotBlank() && backStack.lastOrNull() == SearchLandingRoute) {
            backStack.add(SearchResultRoute(query.trim(), filter.key))
        }
    }

    fun openSettings() {
        if (backStack.lastOrNull() !is SettingRoute) backStack.add(settingsRoute)
    }

    onBackHandler(
        isBackEnabled = !isFullScreen && !queueVisible &&
            (settingsSelected || (backStack.size == 1 && selectedRoot != WelcomeRoute)),
        onBackCompleted = ::goBack,
    )
    Box(Modifier.fillMaxSize()) {
        ExpressiveNavigationScaffold(
            modifier = if (isFullScreen) Modifier.clearAndSetSemantics {} else Modifier,
            routes = primaryRoutes,
            selectedRoute = selectedRoot,
            settingsSelected = settingsSelected,
            onSettings = ::openSettings,
            onSelect = ::openRoot,
            icon = { route ->
                Icon(
                    painter = painterResource(
                        if (route == SearchLandingRoute) Res.drawable.search_24px
                        else (route as TopLevelRoute).icon
                    ),
                    contentDescription = routeLabel(route),
                )
            },
            label = { Text(routeLabel(it)) },
        ) {
            // 内容区内的 Box：播放器栏与导航栏右侧对齐，而不是横跨整个窗口；
            // IME 弹起时连同浮动播放器栏一起抬到键盘上方
            Box(Modifier.fillMaxSize()) {
                Scaffold(
                    modifier = Modifier.fillMaxSize().statusBarsPadding(),
                    topBar = {
                        val title = if (backStack.size > 1 && backStack.lastOrNull() is SearchResultRoute) {
                            stringResource(Res.string.search_results_title)
                        } else null
                        DefaultAppTopBar(title = title, onBack = ::goBack)
                    },
                ) { padding ->
                    NavDisplay(
                        modifier = Modifier.fillMaxSize().padding(padding).padding(bottom = playerBarHeight),
                        backStack = backStack,
                        onBack = { goBack() },
                        entryDecorators = listOf(rememberSaveableStateHolderNavEntryDecorator()),
                        entryProvider = entryProvider {
                            entry<WelcomeRoute> { WelcomeView() }
                            entry<SearchLandingRoute> {
                                SearchLanding(
                                    onSearch = ::submitSearch,
                                )
                            }
                            entry<SearchResultRoute> {
                                SearchResultView(
                                    it.query,
                                    koinViewModel(),
                                    SearchFilter.fromKey(it.filter),
                                )
                            }
                            entry<MyRoute> { MyView() }
                            entry<TogetherRoute> { ChannelView(onBack = ::goBack) }
                            entry<SettingRoute> { SettingView(it.showLogin) }
                        },
                    )
                }

                if (!isFullScreen) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(horizontal = 16.dp)
                            .padding(bottom = 16.dp)
                            .onSizeChanged {
                                // 没有当前曲目时栏高度为 0，内容区的让位也随之消失
                                playerBarHeight = with(density) { it.height.toDp() }
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        CommonPlayerBar(
                            showVolume = platformSupportsVolumeControl,
                            onOpenPlayer = { isFullScreen = true },
                            onToggleQueue = { queueVisible = !queueVisible },
                            queueOpen = queueVisible,
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = isFullScreen,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
        ) {
            Surface(
                modifier = Modifier.fillMaxSize().zIndex(1f).pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Main)
                            event.changes.forEach { if (!it.isConsumed) it.consume() }
                        }
                    }
                },
                color = MaterialTheme.colorScheme.background,
            ) {
                FullScreenPlayer(
                    onDismiss = { isFullScreen = false },
                    onOpenQueue = { queueVisible = true },
                    queueOpen = queueVisible,
                )
            }
        }

        if (queueVisible) {
            ModalBottomSheet(onDismissRequest = { queueVisible = false }) { PlayingList() }
        }
    }
}

@Composable
private fun DefaultAppTopBar(title: String?, onBack: () -> Unit) {
    val authViewModel = koinViewModel<AuthViewModel>()
    val authState by authViewModel.authState.collectAsState()
    val user = (authState as? AuthState.Authenticated)?.user

    Row(
        Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (title != null) {
            IconButton(onClick = onBack) {
                Icon(
                    painter = painterResource(Res.drawable.arrow_back_24px),
                    contentDescription = stringResource(Res.string.action_back),
                )
            }
            Text(
                title,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        } else {
            Spacer(Modifier.weight(1f))
        }
        val colors = MaterialTheme.colorScheme
        val accountLabel = user?.username?.takeIf(String::isNotBlank)
            ?: stringResource(Res.string.setting_account)
        Box(
            modifier = Modifier.padding(end = 8.dp).size(32.dp).clip(CircleShape)
                .background(colors.primaryContainer)
                .clearAndSetSemantics { contentDescription = accountLabel },
            contentAlignment = Alignment.Center,
        ) {
            val initial = user?.username?.trim()?.firstOrNull()?.uppercase()
            if (initial != null) {
                Text(initial, style = MaterialTheme.typography.labelLarge, color = colors.onPrimaryContainer)
            } else {
                Icon(painterResource(Res.drawable.person_24px), null, tint = colors.onPrimaryContainer)
            }
            val avatar = user?.avatar
            if (!avatar.isNullOrBlank()) {
                AsyncImage(
                    model = avatar,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
}

@Composable
private fun routeLabel(route: Route): String = when (route) {
    SearchLandingRoute -> stringResource(Res.string.search)
    else -> (route as TopLevelRoute).localizedRouteName()
}
