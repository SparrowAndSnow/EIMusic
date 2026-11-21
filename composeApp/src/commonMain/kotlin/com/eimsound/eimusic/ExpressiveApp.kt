package com.eimsound.eimusic

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Typography
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSerializable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.compose.serialization.serializers.SnapshotStateListSerializer
import com.eimsound.eimusic.components.PlayingList
import com.eimsound.eimusic.components.TrackImage
import com.eimsound.eimusic.db.SessionRepository
import com.eimsound.eimusic.di.koinInject
import com.eimsound.eimusic.di.koinViewModel
import com.eimsound.eimusic.lang.Locale
import com.eimsound.eimusic.layout.rememberNavEntryDecorators
import com.eimsound.eimusic.route.LocalRoute
import com.eimsound.eimusic.route.MyRoute
import com.eimsound.eimusic.route.Route
import com.eimsound.eimusic.route.SearchLandingRoute
import com.eimsound.eimusic.route.SearchResultRoute
import com.eimsound.eimusic.route.SettingRoute
import com.eimsound.eimusic.route.TogetherRoute
import com.eimsound.eimusic.route.TopLevelRoute
import com.eimsound.eimusic.route.WelcomeRoute
import com.eimsound.eimusic.route.localizedRouteName
import com.eimsound.eimusic.search.SearchStore
import com.eimsound.eimusic.theme.EIMusicPalette
import com.eimsound.eimusic.theme.EIMusicTheme
import com.eimsound.eimusic.theme.LocalPalette
import com.eimsound.eimusic.together.isPlaying
import com.eimsound.eimusic.util.onBackHandler
import com.eimsound.eimusic.viewmodel.DefaultLayoutViewModel
import com.eimsound.eimusic.viewmodel.PlayerViewModel
import com.eimsound.eimusic.views.ChannelView
import com.eimsound.eimusic.views.FullScreenPlayer
import com.eimsound.eimusic.views.LocalView
import com.eimsound.eimusic.views.MyView
import com.eimsound.eimusic.views.SearchResultView
import com.eimsound.eimusic.views.SettingView
import com.eimsound.eimusic.views.WelcomeView
import com.eimsound.eimusic.views.disposeSearchResultViewModel
import com.eimsound.eimusic.views.rememberSearchResultViewModel
import eimusic.composeapp.generated.resources.Res
import eimusic.composeapp.generated.resources.arrow_back_24px
import eimusic.composeapp.generated.resources.pause_circle_fill_24px
import eimusic.composeapp.generated.resources.play_circle_fill_24px
import eimusic.composeapp.generated.resources.queue_music_24px
import eimusic.composeapp.generated.resources.search_24px
import eimusic.composeapp.generated.resources.settings_fill_24px
import org.jetbrains.compose.resources.painterResource

private val ExpressiveLight = androidx.compose.material3.lightColorScheme(
    primary = Color(0xFF6750A4), onPrimary = Color.White,
    primaryContainer = Color(0xFFEADDFF), onPrimaryContainer = Color(0xFF21005D),
    secondary = Color(0xFF625B71), tertiary = Color(0xFF7D5260),
    background = Color(0xFFFFF7FF), surface = Color(0xFFFFF7FF),
)
private val ExpressiveDark = androidx.compose.material3.darkColorScheme(
    primary = Color(0xFFD0BCFF), onPrimary = Color(0xFF381E72),
    primaryContainer = Color(0xFF4F378B), onPrimaryContainer = Color(0xFFEADDFF),
    secondary = Color(0xFFCCC2DC), tertiary = Color(0xFFEFB8C8),
    background = Color(0xFF141218), surface = Color(0xFF141218),
)
private val PurpleLightPalette = EIMusicPalette(
    Color(0xFF6750A4), Color(0xFF8B78C6), Color(0xFFFFF7FF), Color(0xFFF4EDFA),
    Color(0xE8F4EDFA), Color(0xFFD8CEE8), Color(0xFFAA99C5), Color(0xFF1D1925),
    Color(0xFF625B71), Color(0xFF386A20), Color(0xFFB3261E),
)
private val PurpleDarkPalette = EIMusicPalette(
    Color(0xFFD0BCFF), Color(0xFFB69DF8), Color(0xFF141218), Color(0xFF211D27),
    Color(0xE8211D27), Color(0xFF39333F), Color(0xFF544B5D), Color(0xFFE7E0EB),
    Color(0xFFCAC4D0), Color(0xFF9CD67D), Color(0xFFF2B8B5),
)

@Composable
fun ExpressiveApp(
    windowFrame: @Composable (
        content: @Composable (windowInset: WindowInsets, contentInset: WindowInsets) -> Unit
    ) -> Unit = { it(WindowInsets(), WindowInsets()) },
) {
    AppEnvironment {
        EIMusicTheme(typographyOverride = Typography()) {
            val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
            CompositionLocalProvider(LocalPalette provides if (dark) PurpleDarkPalette else PurpleLightPalette) {
                MaterialExpressiveTheme(
                    colorScheme = if (dark) ExpressiveDark else ExpressiveLight,
                    typography = Typography(),
                ) {
                    windowFrame { windowInset, _ ->
                        Box(Modifier.fillMaxSize().windowInsetsPadding(windowInset)) {
                            ExpressiveShell()
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExpressiveShell() {
    val defaultLayoutViewModel = koinViewModel<DefaultLayoutViewModel>()
    val fullscreenState by defaultLayoutViewModel.fullScreenPlayerState.collectAsState()
    val playerViewModel = koinViewModel<PlayerViewModel>()
    val playerState by playerViewModel.state.collectAsState()
    val sessionRepository = koinInject<SessionRepository>()
    val backStack: MutableList<Route> = rememberSerializable(serializer = SnapshotStateListSerializer()) {
        val root = when (sessionRepository.load().lastTab) {
            1, 2 -> MyRoute
            3 -> TogetherRoute
            else -> WelcomeRoute
        }
        mutableStateListOf(root)
    }
    val selectedRoot = backStack.lastOrNull {
        it == WelcomeRoute || it == SearchLandingRoute || it == MyRoute || it == TogetherRoute
    } ?: WelcomeRoute
    var queueVisible by remember { mutableStateOf(false) }
    val isFullScreen = fullscreenState.isShow
    val navigationSuiteType = NavigationSuiteScaffoldDefaults.calculateFromAdaptiveInfo(currentWindowAdaptiveInfo())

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
    }

    fun submitSearch(query: String) {
        if (query.isNotBlank() && backStack.lastOrNull() == SearchLandingRoute) {
            backStack.add(SearchResultRoute(query.trim()))
        }
    }

    onBackHandler(
        isBackEnabled = !isFullScreen && !queueVisible && backStack.size == 1 && selectedRoot != WelcomeRoute,
        onBackCompleted = { openRoot(WelcomeRoute) },
    )

    androidx.compose.foundation.layout.Box(Modifier.fillMaxSize()) {
        NavigationSuiteScaffold(
            modifier = if (isFullScreen) Modifier.clearAndSetSemantics {} else Modifier,
            navigationSuiteItems = {
                listOf(WelcomeRoute, SearchLandingRoute, MyRoute, TogetherRoute).forEach { route ->
                    val selected = route == selectedRoot
                    item(
                        icon = {
                            Icon(
                                painter = painterResource(
                                    if (route == SearchLandingRoute) Res.drawable.search_24px
                                    else (route as TopLevelRoute).icon
                                ),
                                contentDescription = routeLabel(route),
                            )
                        },
                        label = { Text(routeLabel(route)) },
                        selected = selected,
                        onClick = { openRoot(route) },
                    )
                }
            },
            layoutType = navigationSuiteType,
        ) {
            Scaffold(
                modifier = Modifier.fillMaxSize().statusBarsPadding(),
                topBar = {
                    val currentRoute = backStack.lastOrNull() ?: WelcomeRoute
                    val showBack = currentRoute is SearchResultRoute || currentRoute is SettingRoute || currentRoute == LocalRoute
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (showBack) {
                            IconButton(onClick = ::goBack) {
                                Icon(painterResource(Res.drawable.arrow_back_24px), contentDescription = localized("返回", "Back"))
                            }
                        }
                        Text(
                            text = destinationTitle(currentRoute),
                            modifier = Modifier.weight(1f).padding(start = if (showBack) 0.dp else 12.dp),
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                        )
                        if (currentRoute == MyRoute) {
                            TextButton(onClick = { backStack.add(LocalRoute) }) {
                                Text(localized("本地音乐", "Local music"))
                            }
                        }
                        IconButton(onClick = {
                            if (backStack.lastOrNull() !is SettingRoute) backStack.add(SettingRoute())
                        }) {
                            Icon(painterResource(Res.drawable.settings_fill_24px), contentDescription = localized("设置", "Settings"))
                        }
                    }
                },
                bottomBar = {
                    if (playerState.current != null) {
                        Row(
                            Modifier.fillMaxWidth()
                                .then(if (navigationSuiteType == NavigationSuiteType.NavigationBar) Modifier else Modifier.navigationBarsPadding())
                                .clickable { defaultLayoutViewModel.updateFullScreenPlayer(true) }
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            TrackImage(
                                modifier = Modifier.size(52.dp),
                                image = playerState.current?.album?.image,
                                isPlaying = playerState.playState.isPlaying,
                                onPlayClick = { defaultLayoutViewModel.updateFullScreenPlayer(true) },
                            )
                            Column(Modifier.weight(1f).clickable { defaultLayoutViewModel.updateFullScreenPlayer(true) }) {
                                Text(playerState.current?.name.orEmpty(), maxLines = 1, style = MaterialTheme.typography.titleSmall)
                                Text(playerState.current?.artists?.joinToString(", ") { it.name ?: "" }.orEmpty(), maxLines = 1, style = MaterialTheme.typography.bodySmall)
                            }
                            IconButton(onClick = { playerViewModel.sendIsPlaying(!playerState.playState.isPlaying) }) {
                                Icon(
                                    painter = painterResource(if (playerState.playState.isPlaying) Res.drawable.pause_circle_fill_24px else Res.drawable.play_circle_fill_24px),
                                    contentDescription = localized(if (playerState.playState.isPlaying) "暂停" else "播放", if (playerState.playState.isPlaying) "Pause" else "Play"),
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            }
                            IconButton(onClick = { queueVisible = true }) {
                                Icon(painterResource(Res.drawable.queue_music_24px), contentDescription = localized("播放队列", "Queue"))
                            }
                        }
                    }
                },
            ) { padding ->
                NavDisplay(
                    modifier = Modifier.fillMaxSize().padding(padding).imePadding(),
                    backStack = backStack,
                    onBack = { goBack() },
                    entryDecorators = rememberNavEntryDecorators(),
                    entryProvider = entryProvider {
                        entry<WelcomeRoute> { WelcomeView() }
                        entry<SearchLandingRoute> { SearchLanding(onSearch = ::submitSearch) }
                        entry<SearchResultRoute> {
                            SearchResultView(it.query, rememberSearchResultViewModel(), ::disposeSearchResultViewModel)
                        }
                        entry<MyRoute> { MyView() }
                        entry<LocalRoute> { LocalView() }
                        entry<TogetherRoute> { ChannelView(onBack = ::goBack) }
                        entry<SettingRoute> { SettingView(it.showLogin) }
                    },
                )
            }
        }

        if (queueVisible && !isFullScreen) {
            ModalBottomSheet(onDismissRequest = { queueVisible = false }) { PlayingList() }
        }

        if (isFullScreen) {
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
                FullScreenPlayer(onDismiss = { defaultLayoutViewModel.updateFullScreenPlayer(false) })
            }
        }
    }
}

@Composable
private fun SearchLanding(onSearch: (String) -> Unit) {
    val searchStore = koinInject<SearchStore>()
    val state by searchStore.state.collectAsState()
    var query by rememberSaveable { mutableStateOf("") }
    val focusManager = LocalFocusManager.current
    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it; searchStore.updateQuery(it) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text(localized("歌曲、艺人或专辑", "Tracks, artists, albums")) },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = {
                if (query.isNotBlank()) {
                    focusManager.clearFocus()
                    onSearch(query)
                }
            }),
        )
        Text(localized("最近搜索", "Recent searches"), style = MaterialTheme.typography.titleMedium)
        state.recentSearches.forEach { recent ->
            TextButton(
                onClick = {
                    query = recent
                    searchStore.updateQuery(recent)
                    onSearch(recent)
                },
                modifier = Modifier.fillMaxWidth(),
            ) { Text(recent) }
        }
    }
}

@Composable
private fun routeLabel(route: Route): String = when (route) {
    WelcomeRoute -> localized("首页", "Home")
    SearchLandingRoute -> localized("搜索", "Search")
    MyRoute -> localized("音乐库", "Library")
    TogetherRoute -> localized("一起听", "Together")
    else -> (route as TopLevelRoute).localizedRouteName()
}

@Composable
private fun destinationTitle(route: Route): String = when (route) {
    WelcomeRoute -> "EIMusic"
    is SearchResultRoute -> localized("搜索结果", "Search results")
    SearchLandingRoute -> localized("搜索", "Search")
    MyRoute -> localized("音乐库", "Library")
    LocalRoute -> localized("本地音乐", "Local music")
    is SettingRoute -> localized("设置", "Settings")
    TogetherRoute -> localized("一起听", "Together")
}

@Composable
private fun localized(chinese: String, english: String): String =
    if (Locale.current.startsWith("zh", ignoreCase = true)) chinese else english
