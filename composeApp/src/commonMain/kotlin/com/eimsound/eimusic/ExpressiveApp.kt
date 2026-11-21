package com.eimsound.eimusic

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.draw.clip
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
import com.eimsound.eimusic.components.PlayPauseButton
import com.eimsound.eimusic.components.PlayerSlider
import com.eimsound.eimusic.components.PlayingList
import com.eimsound.eimusic.components.TrackImage
import com.eimsound.eimusic.db.SessionRepository
import com.eimsound.eimusic.music.Duration
import com.eimsound.eimusic.playback.PlaybackStore
import com.eimsound.eimusic.di.koinInject
import com.eimsound.eimusic.di.koinViewModel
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
import com.eimsound.eimusic.search.SearchFilter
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
import com.eimsound.eimusic.views.components.home.RecentTracksRow
import com.eimsound.eimusic.views.disposeSearchResultViewModel
import com.eimsound.eimusic.views.rememberSearchResultViewModel
import eimusic.composeapp.generated.resources.Res
import eimusic.composeapp.generated.resources.action_back
import eimusic.composeapp.generated.resources.app_name
import eimusic.composeapp.generated.resources.arrow_back_24px
import eimusic.composeapp.generated.resources.music_note_24px
import eimusic.composeapp.generated.resources.close_24px
import eimusic.composeapp.generated.resources.pause_circle_fill_24px
import eimusic.composeapp.generated.resources.player_next
import eimusic.composeapp.generated.resources.player_previous
import eimusic.composeapp.generated.resources.player_queue
import eimusic.composeapp.generated.resources.play_circle_fill_24px
import eimusic.composeapp.generated.resources.queue_music_24px
import eimusic.composeapp.generated.resources.route_local
import eimusic.composeapp.generated.resources.route_my
import eimusic.composeapp.generated.resources.route_setting
import eimusic.composeapp.generated.resources.route_together
import eimusic.composeapp.generated.resources.route_welcome
import eimusic.composeapp.generated.resources.search
import eimusic.composeapp.generated.resources.search_24px
import eimusic.composeapp.generated.resources.search_clear
import eimusic.composeapp.generated.resources.search_filter_albums
import eimusic.composeapp.generated.resources.search_filter_all
import eimusic.composeapp.generated.resources.search_filter_artists
import eimusic.composeapp.generated.resources.search_filter_playlists
import eimusic.composeapp.generated.resources.search_filter_tracks
import eimusic.composeapp.generated.resources.search_landing_subtitle
import eimusic.composeapp.generated.resources.search_no_recent
import eimusic.composeapp.generated.resources.search_placeholder
import eimusic.composeapp.generated.resources.search_recent
import eimusic.composeapp.generated.resources.search_recommended
import eimusic.composeapp.generated.resources.search_results_title
import eimusic.composeapp.generated.resources.skip_next_fill_24px
import eimusic.composeapp.generated.resources.skip_previous_fill_24px
import eimusic.composeapp.generated.resources.settings_fill_24px
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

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

    fun submitSearch(query: String, filter: SearchFilter) {
        if (query.isNotBlank() && backStack.lastOrNull() == SearchLandingRoute) {
            backStack.add(SearchResultRoute(query.trim(), filter.key))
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
                                Icon(painterResource(Res.drawable.arrow_back_24px), contentDescription = stringResource(Res.string.action_back))
                            }
                        } else if (currentRoute == WelcomeRoute) {
                            Box(
                                modifier = Modifier
                                    .padding(start = 8.dp)
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    painter = painterResource(Res.drawable.music_note_24px),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(19.dp),
                                )
                            }
                        }
                        Text(
                            text = destinationTitle(currentRoute),
                            modifier = Modifier.weight(1f).padding(start = if (showBack) 0.dp else 10.dp),
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                        )
                        IconButton(onClick = {
                            if (backStack.lastOrNull() !is SettingRoute) backStack.add(SettingRoute())
                        }) {
                            Icon(painterResource(Res.drawable.settings_fill_24px), contentDescription = stringResource(Res.string.route_setting))
                        }
                    }
                },
                bottomBar = {
                    if (playerState.current != null) {
                        BoxWithConstraints(Modifier.fillMaxWidth()) {
                            val compactPlayer = maxWidth < 600.dp
                            Column(
                                Modifier.fillMaxWidth()
                                    .then(if (navigationSuiteType == NavigationSuiteType.NavigationBar) Modifier else Modifier.navigationBarsPadding())
                                    .padding(top = 6.dp, bottom = 4.dp),
                            ) {
                                Row(
                                    Modifier.fillMaxWidth()
                                        .clickable { defaultLayoutViewModel.updateFullScreenPlayer(true) }
                                        .padding(horizontal = 16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    TrackImage(
                                        modifier = Modifier.size(48.dp),
                                        image = playerState.current?.album?.image,
                                        isPlaying = playerState.playState.isPlaying,
                                        onPlayClick = { defaultLayoutViewModel.updateFullScreenPlayer(true) },
                                    )
                                    Column(Modifier.weight(1f).clickable { defaultLayoutViewModel.updateFullScreenPlayer(true) }) {
                                        Text(
                                            playerState.current?.name.orEmpty(),
                                            maxLines = 1,
                                            style = MaterialTheme.typography.titleSmall,
                                        )
                                        Text(
                                            playerState.current?.artists?.joinToString(", ") { it.name.orEmpty() }.orEmpty(),
                                            maxLines = 1,
                                            style = MaterialTheme.typography.bodySmall,
                                        )
                                    }
                                    if (!compactPlayer) {
                                        IconButton(onClick = playerViewModel::sendPrevious) {
                                            Icon(
                                                painterResource(Res.drawable.skip_previous_fill_24px),
                                                contentDescription = stringResource(Res.string.player_previous),
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                    PlayPauseButton(
                                        isPlaying = playerState.playState.isPlaying,
                                        onIsPlayingChanged = playerViewModel::sendIsPlaying,
                                        modifier = Modifier.size(if (compactPlayer) 48.dp else 40.dp),
                                    )
                                    if (!compactPlayer) {
                                        IconButton(onClick = playerViewModel::sendNext) {
                                            Icon(
                                                painterResource(Res.drawable.skip_next_fill_24px),
                                                contentDescription = stringResource(Res.string.player_next),
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                    IconButton(onClick = { queueVisible = true }) {
                                        Icon(
                                            painterResource(Res.drawable.queue_music_24px),
                                            contentDescription = stringResource(Res.string.player_queue),
                                        )
                                    }
                                }
                                if (!compactPlayer) {
                                    Box(Modifier.padding(horizontal = 16.dp)) {
                                        PlayerSlider(
                                            value = Duration(playerState.duration).toPercent(Duration(playerState.position)),
                                            bufferValue = playerState.bufferProgress,
                                            showBufferProgress = playerState.playState.isPlaying,
                                            onValueChangeFinished = { progress ->
                                                playerState.duration.let { duration ->
                                                    playerViewModel.sendSeek(Duration(duration).percentOf(progress))
                                                }
                                            },
                                        )
                                    }
                                }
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
                            SearchResultView(
                                it.query,
                                rememberSearchResultViewModel(),
                                SearchFilter.fromKey(it.filter),
                                ::disposeSearchResultViewModel,
                            )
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
                FullScreenPlayer(
                    onDismiss = { defaultLayoutViewModel.updateFullScreenPlayer(false) },
                    onOpenQueue = {
                        defaultLayoutViewModel.updateFullScreenPlayer(false)
                        queueVisible = true
                    },
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SearchLanding(onSearch: (String, SearchFilter) -> Unit) {
    val searchStore = koinInject<SearchStore>()
    val playbackStore = koinInject<PlaybackStore>()
    val state by searchStore.state.collectAsState()
    val recentTracks by playbackStore.recentTracks.collectAsState()
    val playerState by playbackStore.state.collectAsState()
    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf(SearchFilter.All) }
    val focusManager = LocalFocusManager.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = stringResource(Res.string.search),
            style = MaterialTheme.typography.headlineMedium,
        )
        Text(
            text = stringResource(Res.string.search_landing_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedTextField(
            value = query,
            onValueChange = { query = it; searchStore.updateQuery(it) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            leadingIcon = {
                Icon(
                    painter = painterResource(Res.drawable.search_24px),
                    contentDescription = null,
                )
            },
            trailingIcon = if (query.isNotBlank()) {
                {
                    IconButton(onClick = {
                        query = ""
                        searchStore.updateQuery("")
                        focusManager.clearFocus()
                    }) {
                        Icon(
                            painter = painterResource(Res.drawable.close_24px),
                            contentDescription = stringResource(Res.string.search_clear),
                        )
                    }
                }
            } else null,
            placeholder = { Text(stringResource(Res.string.search_placeholder)) },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = {
                if (query.isNotBlank()) {
                    focusManager.clearFocus()
                    onSearch(query, filter)
                }
            }),
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            SearchFilter.entries.forEach { entry ->
                FilterChip(
                    selected = filter == entry,
                    onClick = { filter = entry },
                    label = { Text(searchFilterLabel(entry)) },
                )
            }
        }

        if (recentTracks.isNotEmpty()) {
            Text(
                text = stringResource(Res.string.search_recommended),
                style = MaterialTheme.typography.titleMedium,
            )
            RecentTracksRow(
                tracks = recentTracks,
                currentTrackId = playerState.current?.id,
                onPlay = { track -> playbackStore.playTrackFromList(recentTracks, track) },
            )
        }

        Text(
            text = stringResource(Res.string.search_recent),
            style = MaterialTheme.typography.titleMedium,
        )
        if (state.recentSearches.isEmpty()) {
            Text(
                text = stringResource(Res.string.search_no_recent),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                state.recentSearches.forEach { recent ->
                    AssistChip(
                        onClick = {
                            query = recent
                            searchStore.updateQuery(recent)
                            onSearch(recent, filter)
                        },
                        label = { Text(recent) },
                        leadingIcon = {
                            Icon(
                                painter = painterResource(Res.drawable.search_24px),
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun searchFilterLabel(filter: SearchFilter): String = stringResource(
    when (filter) {
        SearchFilter.All -> Res.string.search_filter_all
        SearchFilter.Tracks -> Res.string.search_filter_tracks
        SearchFilter.Albums -> Res.string.search_filter_albums
        SearchFilter.Artists -> Res.string.search_filter_artists
        SearchFilter.Playlists -> Res.string.search_filter_playlists
    }
)

@Composable
private fun routeLabel(route: Route): String = when (route) {
    SearchLandingRoute -> stringResource(Res.string.search)
    else -> (route as TopLevelRoute).localizedRouteName()
}

@Composable
private fun destinationTitle(route: Route): String = when (route) {
    WelcomeRoute -> stringResource(Res.string.app_name)
    is SearchResultRoute -> stringResource(Res.string.search_results_title)
    SearchLandingRoute -> stringResource(Res.string.search)
    MyRoute -> stringResource(Res.string.route_my)
    LocalRoute -> stringResource(Res.string.route_local)
    is SettingRoute -> stringResource(Res.string.route_setting)
    TogetherRoute -> stringResource(Res.string.route_together)
}
