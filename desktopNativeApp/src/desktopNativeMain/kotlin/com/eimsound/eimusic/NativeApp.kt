package com.eimsound.eimusic

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.dp
import com.eimsound.eimusic.components.CommonPlayerBar
import com.eimsound.eimusic.components.PlayingList
import com.eimsound.eimusic.components.ToastView
import com.eimsound.eimusic.db.SessionRepository
import com.eimsound.eimusic.di.koinInject
import com.eimsound.eimusic.playlist.PlaylistStore
import com.eimsound.eimusic.layout.SideBar
import com.eimsound.eimusic.layout.SidebarComponent
import com.eimsound.eimusic.layout.TopBar
import com.eimsound.eimusic.theme.EIMusicTheme
import com.eimsound.eimusic.views.ChannelView
import com.eimsound.eimusic.views.FullScreenPlayer
import com.eimsound.eimusic.views.LocalView
import com.eimsound.eimusic.views.MyView
import com.eimsound.eimusic.views.SearchResultView
import com.eimsound.eimusic.views.SettingView
import com.eimsound.eimusic.views.WelcomeView

private enum class NativeDestination(val title: String) {
    HOME("Home"), LIBRARY("Playlists"), QUEUE("Queue"), SEARCH("Search"),
    LOCAL("Local music"), TOGETHER("Together"), SETTINGS("Settings"),
}

@Composable
fun NativeApp() {
    AppEnvironment {
        EIMusicTheme(typographyOverride = Typography()) {
            NativeNavigationShell()
        }
    }
}

@Composable
private fun NativeNavigationShell() {
    val rootFocusRequester = remember { FocusRequester() }
    val sessionRepository = koinInject<SessionRepository>()
    val playlistStore = koinInject<PlaylistStore>()
    val legacyDestinations = remember {
        listOf(
            NativeDestination.HOME,
            NativeDestination.LIBRARY,
            NativeDestination.LOCAL,
            NativeDestination.TOGETHER,
            NativeDestination.SETTINGS,
        )
    }
    val history = remember {
        mutableStateListOf(legacyDestinations.getOrElse(sessionRepository.load().lastTab) { NativeDestination.HOME })
    }
    var query by remember { mutableStateOf("") }
    var fullScreenPlayer by remember { mutableStateOf(false) }
    var queueOpen by remember { mutableStateOf(false) }
    var libraryCompositionKey by remember { mutableStateOf(0) }
    val destination = history.last()

    fun navigate(target: NativeDestination) {
        if (target == destination) {
            if (target == NativeDestination.LIBRARY) {
                queueOpen = false
                playlistStore.clearSelectedPlaylist()
                libraryCompositionKey++
            }
            return
        }
        if (target == NativeDestination.SEARCH || target == NativeDestination.QUEUE) {
            if (destination == NativeDestination.SEARCH || destination == NativeDestination.QUEUE) {
                history[history.lastIndex] = target
            } else history.add(target)
        } else {
            history.clear()
            history.add(target)
        }
        queueOpen = false
    }

    LaunchedEffect(destination) {
        val legacyIndex = legacyDestinations.indexOf(destination)
        if (legacyIndex >= 0) sessionRepository.saveTab(legacyIndex)
    }

    fun goBack() {
        when {
            fullScreenPlayer -> fullScreenPlayer = false
            destination == NativeDestination.QUEUE && history.size > 1 -> {
                history.removeAt(history.lastIndex)
                queueOpen = false
            }
            queueOpen -> queueOpen = false
            history.size > 1 -> history.removeAt(history.lastIndex)
            destination != NativeDestination.HOME -> {
                history.clear()
                history.add(NativeDestination.HOME)
            }
        }
    }

    BoxWithConstraints(
        Modifier.fillMaxSize().focusRequester(rootFocusRequester).onKeyEvent { event ->
            if (event.key == Key.Escape && event.type == KeyEventType.KeyUp) {
                when {
                    fullScreenPlayer -> { fullScreenPlayer = false; true }
                    queueOpen && destination != NativeDestination.QUEUE -> { queueOpen = false; true }
                    destination == NativeDestination.LIBRARY -> false
                    else -> { goBack(); true }
                }
            } else false
        }.focusable()
    ) {
        LaunchedEffect(Unit) { rootFocusRequester.requestFocus() }
        val width = maxWidth
        val wide = width >= 820.dp
        Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    "EIMusic",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 12.dp),
                )
                TopBar(onSearch = { text -> query = text; navigate(NativeDestination.SEARCH) }, modifier = Modifier.weight(1f))
            }
            Box(Modifier.weight(1f).fillMaxWidth().padding(top = 12.dp)) {
                Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    if (wide) {
                        NativeMenu(destination, onNavigate = ::navigate, modifier = Modifier.width(190.dp))
                    }
                    Surface(Modifier.weight(1f).fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
                        key(if (destination == NativeDestination.LIBRARY) libraryCompositionKey else 0) {
                            NativeScreen(destination, query, onBack = ::goBack, modifier = Modifier.padding(if (wide) 20.dp else 16.dp))
                        }
                    }
                    if (wide && queueOpen && destination != NativeDestination.QUEUE) {
                        Surface(Modifier.width(330.dp).fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
                            SideBar(SidebarComponent.PLAYLIST, onDismiss = { queueOpen = false })
                        }
                    }
                }
                if (!wide && queueOpen && destination != NativeDestination.QUEUE) {
                    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
                        SideBar(SidebarComponent.PLAYLIST, onDismiss = { queueOpen = false })
                    }
                }
            }
            if (!wide) {
                NativeMenu(destination, onNavigate = ::navigate, compact = true, modifier = Modifier.fillMaxWidth())
            }
            CommonPlayerBar(
                showVolume = width >= 720.dp,
                showDuration = width >= 560.dp,
                onOpenPlayer = { fullScreenPlayer = true },
                onToggleQueue = {
                    when {
                        destination == NativeDestination.QUEUE -> goBack()
                        queueOpen -> queueOpen = false
                        wide -> queueOpen = !queueOpen
                        else -> {
                            queueOpen = true
                            navigate(NativeDestination.QUEUE)
                            queueOpen = true
                        }
                    }
                },
                queueOpen = queueOpen || destination == NativeDestination.QUEUE,
            )
        }
        ToastView(Modifier.align(androidx.compose.ui.Alignment.BottomCenter).fillMaxWidth().padding(bottom = 72.dp))
        if (fullScreenPlayer) {
            FullScreenPlayer(onDismiss = { fullScreenPlayer = false })
        }
    }
}

@Composable
private fun NativeMenu(
    selected: NativeDestination,
    onNavigate: (NativeDestination) -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val destinations = listOf(
        NativeDestination.HOME, NativeDestination.LIBRARY, NativeDestination.QUEUE,
        NativeDestination.LOCAL, NativeDestination.TOGETHER, NativeDestination.SETTINGS,
    )
    if (compact) {
        Row(modifier, horizontalArrangement = Arrangement.SpaceEvenly) {
            destinations.forEach { item ->
                TextButton(onClick = { onNavigate(item) }) {
                    Text(item.title, color = if (item == selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                }
            }
        }
    } else {
        LazyColumn(modifier) {
            items(destinations.size) { index ->
                val item = destinations[index]
                Text(
                    item.title,
                    Modifier.fillMaxWidth().clickable { onNavigate(item) }.padding(horizontal = 16.dp, vertical = 14.dp),
                    color = if (item == selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    style = if (item == selected) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyLarge,
                )
            }
        }
    }
}

@Composable
private fun NativeScreen(
    destination: NativeDestination,
    query: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (destination) {
        NativeDestination.HOME -> WelcomeView()
        NativeDestination.LIBRARY -> MyView(onBackToHome = onBack)
        NativeDestination.QUEUE -> PlayingList()
        NativeDestination.SEARCH -> Column(modifier) {
            TextButton(onClick = onBack) { Text("Back") }
            SearchResultView(query, koinInject())
        }
        NativeDestination.LOCAL -> LocalView()
        NativeDestination.TOGETHER -> ChannelView(onBack = onBack)
        NativeDestination.SETTINGS -> SettingView(showLoginDialog = false)
    }
}
