package com.eimsound.eimusic.components

import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.eimsound.eimusic.music.Track
import com.eimsound.eimusic.music.TrackSource
import com.eimsound.eimusic.viewmodel.MyViewModel
import com.eimsound.eimusic.viewmodel.PlayingListViewModel
import com.eimsound.eimusic.views.components.my.LocalPlaylistPickerDialog
import eimusic.composeapp.generated.resources.Res
import eimusic.composeapp.generated.resources.delete_24px
import eimusic.composeapp.generated.resources.my_location_fill_24px
import eimusic.composeapp.generated.resources.queue_clear
import eimusic.composeapp.generated.resources.queue_title
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun PlayingList() {
    val playingListViewModel = koinViewModel<PlayingListViewModel>()
    val state by playingListViewModel.state.collectAsState()
    val myViewModel = koinViewModel<MyViewModel>()
    val myState by myViewModel.state.collectAsState()
    var pickerTrack by remember { mutableStateOf<Track?>(null) }
    val lazyListState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    Column(Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(Res.string.queue_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Row {
                IconButton(onClick = { playingListViewModel.sendClearQueue() }) {
                    Icon(
                        painter = painterResource(Res.drawable.delete_24px),
                        contentDescription = stringResource(Res.string.queue_clear),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = {
                    playingListViewModel.scroll {
                        scope.launch {
                            lazyListState.animateScrollToItem(it)
                        }
                    }
                }) {
                    Icon(
                        painter = painterResource(Res.drawable.my_location_fill_24px),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        ColumnList(state = lazyListState, list = state.queue, key = Track::id) {
            TrackItem(
                track = it,
                isPlaying = it.id == state.current?.id,
                onPlayClick = {
                    playingListViewModel.sendTrackChanged(it)
                },
                showAddToQueue = false,
                showRemoveFromQueue = state.current?.id != it.id,
                onRemoveFromPlaylist = { track ->
                    playingListViewModel.sendRemoveTrack(track)
                },
                onAddToLibraryPlaylist = { pickerTrack = it },
                showMoveOptions = true,
                canMoveUp = state.queue.indexOf(it) > 0,
                canMoveDown = state.queue.indexOf(it) in 0 until state.queue.lastIndex,
                onMoveUp = {
                    val index = state.queue.indexOf(it)
                    if (index > 0) playingListViewModel.sendMoveTrack(index, index - 1)
                },
                onMoveDown = {
                    val index = state.queue.indexOf(it)
                    if (index in 0 until state.queue.lastIndex) playingListViewModel.sendMoveTrack(index, index + 1)
                },
            )
        }
    }

    LocalPlaylistPickerDialog(
        visible = pickerTrack != null,
        playlists = myState.playlists.filter { it.id.source == TrackSource.LOCAL },
        onDismiss = { pickerTrack = null },
        onSelect = { playlist ->
            pickerTrack?.let { myViewModel.addTrackToPlaylist(playlist.id.id, it) }
            pickerTrack = null
        },
    )
}
