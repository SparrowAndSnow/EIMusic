package com.eimsound.eimusic.views

import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.eimsound.eimusic.theme.LocalPalette
import com.eimsound.eimusic.theme.LocalRadii
import com.eimsound.eimusic.Result
import com.eimsound.eimusic.components.MessageStateView
import com.eimsound.eimusic.music.MediaList
import com.eimsound.eimusic.viewmodel.MyViewModel
import com.eimsound.eimusic.viewmodel.PlayingListViewModel
import com.eimsound.eimusic.views.components.RefreshButton
import com.eimsound.eimusic.views.components.my.AddPlaylistDialog
import com.eimsound.eimusic.views.components.my.CreateLocalPlaylistDialog
import com.eimsound.eimusic.views.components.my.MyLibraryScaffold
import com.eimsound.eimusic.views.components.my.PlaylistCollectionPane
import com.eimsound.eimusic.views.components.my.PlaylistDetailPane
import eimusic.composeapp.generated.resources.Res
import eimusic.composeapp.generated.resources.add_24px
import eimusic.composeapp.generated.resources.library_favorites_description
import eimusic.composeapp.generated.resources.library_favorites_title
import eimusic.composeapp.generated.resources.library_tab_favorites
import eimusic.composeapp.generated.resources.library_tab_local
import eimusic.composeapp.generated.resources.library_tab_playlists
import eimusic.composeapp.generated.resources.my_add_playlist
import eimusic.composeapp.generated.resources.my_create_local
import eimusic.composeapp.generated.resources.my_error_title
import eimusic.composeapp.generated.resources.my_playlist_count
import eimusic.composeapp.generated.resources.my_subtitle
import eimusic.composeapp.generated.resources.my_title
import eimusic.composeapp.generated.resources.ok
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

private enum class LibraryTab { Playlists, Favorites, Local }

@Composable
fun MyView(onBackToHome: (() -> Unit)? = null) {
    val myViewModel = koinViewModel<MyViewModel>()
    val playingListViewModel = koinViewModel<PlayingListViewModel>()
    val state by myViewModel.state.collectAsState()
    val playingListState by playingListViewModel.state.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var playlistUrl by rememberSaveable { mutableStateOf("") }
    var localPlaylistName by rememberSaveable { mutableStateOf("") }
    var showCompactDetail by rememberSaveable { mutableStateOf(false) }
    var requestedMediaList by remember { mutableStateOf<MediaList?>(null) }
    var isCreatingPlaylist by remember { mutableStateOf(false) }
    var createPlaylistError by remember { mutableStateOf<String?>(null) }
    var selectedTab by rememberSaveable { mutableStateOf(LibraryTab.Playlists) }
    val scope = rememberCoroutineScope()

    fun handleBack() {
        if (onBackToHome == null) {
            showCompactDetail = false
            return
        }
        if (requestedMediaList != null || state.selectedMediaList != null) {
            requestedMediaList = null
            showCompactDetail = false
            myViewModel.clearSelectedMediaList()
        } else {
            onBackToHome()
        }
    }

    LaunchedEffect(state.selectedMediaList?.id) {
        if (state.selectedMediaList == null) {
            showCompactDetail = false
        }
    }

    LaunchedEffect(requestedMediaList?.id) {
        val requested = requestedMediaList ?: return@LaunchedEffect
        when (myViewModel.selectMediaListResult(requested)) {
            is Result.Success -> if (requestedMediaList?.id == requested.id) requestedMediaList = null
            is Result.Error -> if (requestedMediaList?.id == requested.id) requestedMediaList = null
        }
    }

    CreateLocalPlaylistDialog(
        visible = showCreateDialog,
        name = localPlaylistName,
        onNameChange = { localPlaylistName = it },
        onDismiss = {
            if (!isCreatingPlaylist) {
                showCreateDialog = false
                localPlaylistName = ""
                createPlaylistError = null
            }
        },
        onConfirm = {
            if (!isCreatingPlaylist) {
                isCreatingPlaylist = true
                createPlaylistError = null
                scope.launch {
                    try {
                        when (val result = myViewModel.createLocalPlaylistResult(localPlaylistName)) {
                            is Result.Success -> {
                                localPlaylistName = ""
                                showCreateDialog = false
                            }
                            is Result.Error -> createPlaylistError = result.message
                        }
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } finally {
                        isCreatingPlaylist = false
                    }
                }
            }
        },
        isSaving = isCreatingPlaylist,
        error = createPlaylistError,
    )

    AddPlaylistDialog(
        visible = showAddDialog,
        url = playlistUrl,
        isLoading = state.isLoading,
        onUrlChange = { playlistUrl = it },
        onDismiss = {
            showAddDialog = false
            playlistUrl = ""
        },
        onConfirm = {
            if (playlistUrl.isNotBlank()) {
                myViewModel.add(playlistUrl.trim())
                playlistUrl = ""
                showAddDialog = false
            }
        }
    )

    if (state.error != null) {
        AlertDialog(
            onDismissRequest = { myViewModel.clearError() },
            title = { Text(stringResource(Res.string.my_error_title)) },
            text = { Text(state.error.orEmpty()) },
            confirmButton = {
                TextButton(onClick = { myViewModel.clearError() }) {
                    Text(stringResource(Res.string.ok))
                }
            }
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val compact = maxWidth < 600.dp
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                val tabs = LibraryTab.entries
                tabs.forEachIndexed { index, tab ->
                    SegmentedButton(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = tabs.size),
                        label = {
                            Text(
                                text = stringResource(
                                    when (tab) {
                                        LibraryTab.Playlists -> Res.string.library_tab_playlists
                                        LibraryTab.Favorites -> Res.string.library_tab_favorites
                                        LibraryTab.Local -> Res.string.library_tab_local
                                    }
                                ),
                                maxLines = 1,
                            )
                        },
                    )
                }
            }

        when (selectedTab) {
            LibraryTab.Playlists -> MyLibraryScaffold(
                modifier = Modifier.weight(1f),
                isCompactDetailVisible = showCompactDetail && (requestedMediaList ?: state.selectedMediaList) != null,
                collectionPane = {
                    if (compact) {
                        Column {
                            CompactLibraryHeader(
                                playlistCount = state.playlists.size,
                                onAddPlaylist = { showAddDialog = true },
                                onCreateLocal = { showCreateDialog = true },
                                onRefresh = myViewModel::load,
                                isLoading = state.isLoading
                            )
                            PlaylistCollectionPane(
                                mediaLists = state.playlists,
                                selectedMediaListId = (requestedMediaList ?: state.selectedMediaList)?.id,
                                isLoading = state.isLoading,
                                onRefresh = myViewModel::load,
                                onSelectMediaList = { mediaList ->
                                    requestedMediaList = mediaList
                                    showCompactDetail = true
                                },
                                modifier = Modifier.weight(1f),
                                compact = compact,
                            )
                        }
                    } else {
                        Column {
                            MyHeroSection(
                                playlistCount = state.playlists.size,
                                onAddPlaylist = { showAddDialog = true },
                                onCreateLocal = { showCreateDialog = true },
                                onRefresh = myViewModel::load,
                                isLoading = state.isLoading
                            )
                            PlaylistCollectionPane(
                                mediaLists = state.playlists,
                                selectedMediaListId = (requestedMediaList ?: state.selectedMediaList)?.id,
                                isLoading = state.isLoading,
                                onRefresh = myViewModel::load,
                                onSelectMediaList = { mediaList ->
                                    requestedMediaList = mediaList
                                    showCompactDetail = true
                                },
                                modifier = Modifier.weight(1f),
                                compact = compact,
                            )
                        }
                    }
                },
                detailPane = { showCompactBack ->
                    PlaylistDetailPane(
                        mediaList = requestedMediaList ?: state.selectedMediaList,
                        isLoading = state.isLoading,
                        showCompactBack = showCompactBack,
                        onBack = ::handleBack,
                        backEnabled = !showAddDialog && !showCreateDialog && state.error == null &&
                            (onBackToHome != null || requestedMediaList != null || state.selectedMediaList != null),
                        onRemove = {
                            state.selectedMediaList?.let { playlist ->
                                myViewModel.remove(playlist)
                            }
                        },
                        onRefresh = {
                            val mediaList = state.selectedMediaList
                            if (mediaList != null) myViewModel.refreshMediaList(mediaList)
                        },
                        onRemoveTrack = { index -> myViewModel.removeTrackAt(index) },
                        onMoveTrack = { from, to -> myViewModel.moveTrack(from, to) },
                    )
                }
            )

            LibraryTab.Favorites -> Box(Modifier.weight(1f)) {
                MessageStateView(
                    title = stringResource(Res.string.library_favorites_title),
                    description = stringResource(Res.string.library_favorites_description),
                )
            }

            LibraryTab.Local -> LocalView()
            }
        }
    }
}
@Composable
private fun CompactLibraryHeader(
    playlistCount: Int,
    onAddPlaylist: () -> Unit,
    onCreateLocal: () -> Unit,
    onRefresh: () -> Unit,
    isLoading: Boolean = false,
) {
    val palette = LocalPalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = stringResource(Res.string.my_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = palette.textPrimary
                )
                Text(
                    text = stringResource(Res.string.my_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
            RefreshButton(onRefresh, !isLoading)
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(top = 4.dp)
        ) {
            Text(
                text = stringResource(Res.string.my_playlist_count, playlistCount),
                style = MaterialTheme.typography.labelLarge,
                color = palette.accent,
                modifier = Modifier.weight(1f),
            )
            LibraryActions(
                onCreateLocal = onCreateLocal,
                onAddPlaylist = onAddPlaylist,
            )
        }
    }
}

@Composable
private fun MyHeroSection(
    playlistCount: Int,
    onAddPlaylist: () -> Unit,
    onCreateLocal: () -> Unit,
    onRefresh: () -> Unit,
    isLoading: Boolean = false
) {
    val palette = LocalPalette.current
    val radii = LocalRadii.current

    val textBlock: @Composable () -> Unit = {
        Column {
            Text(
                text = stringResource(Res.string.my_title),
                style = MaterialTheme.typography.headlineSmall,
                color = palette.textPrimary
            )
            Text(
                text = stringResource(Res.string.my_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary,
                modifier = Modifier.padding(top = 4.dp)
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 10.dp)
            ) {
                Text(
                    text = stringResource(Res.string.my_playlist_count, playlistCount),
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.accent,
                )
                RefreshButton(onRefresh, !isLoading)
            }
        }
    }

    val buttons: @Composable () -> Unit = {
        LibraryActions(
            onCreateLocal = onCreateLocal,
            onAddPlaylist = onAddPlaylist,
        )
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = radii.medium,
        color = palette.surfaceGlass,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 18.dp)
        ) {
            if (maxWidth < 600.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    textBlock()
                    buttons()
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) { textBlock() }
                    buttons()
                }
            }
        }
    }
}

/** 歌单页的连体按钮组：新建本地歌单 / 添加歌单。 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun LibraryActions(
    onCreateLocal: () -> Unit,
    onAddPlaylist: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FilledTonalButton(
            onClick = onCreateLocal,
            shape = ButtonGroupDefaults.connectedLeadingButtonShape,
        ) {
            Text(stringResource(Res.string.my_create_local))
        }
        FilledTonalButton(
            onClick = onAddPlaylist,
            shape = ButtonGroupDefaults.connectedTrailingButtonShape,
        ) {
            Icon(
                painter = painterResource(Res.drawable.add_24px),
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = stringResource(Res.string.my_add_playlist),
                modifier = Modifier.padding(start = 6.dp),
            )
        }
    }
}
