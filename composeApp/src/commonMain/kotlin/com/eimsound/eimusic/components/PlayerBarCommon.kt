package com.eimsound.eimusic.components

import org.koin.compose.viewmodel.koinViewModel
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.eimsound.eimusic.music.Duration
import com.eimsound.eimusic.music.PlayMode
import com.eimsound.eimusic.together.isPlaying
import com.eimsound.eimusic.viewmodel.PlayerViewModel
import eimusic.composeapp.generated.resources.Res
import eimusic.composeapp.generated.resources.queue_music_24px
import eimusic.composeapp.generated.resources.skip_next_fill_24px
import eimusic.composeapp.generated.resources.skip_previous_fill_24px
import org.jetbrains.compose.resources.painterResource

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun CommonPlayerBar(
    modifier: Modifier = Modifier,
    showVolume: Boolean = true,
    showTrackInfo: Boolean = true,
    showDuration: Boolean = true,
    onOpenPlayer: () -> Unit = {},
    onToggleQueue: () -> Unit = {},
    queueOpen: Boolean = false,
) {
    val playerViewModel = koinViewModel<PlayerViewModel>()
    val state by playerViewModel.state.collectAsState()
    val track = state.current ?: return

    BoxWithConstraints(modifier = modifier.widthIn(max = 740.dp).fillMaxWidth()) {
        val narrowLayout = maxWidth < 620.dp
        val showTrackSkip = maxWidth >= 440.dp
        val horizontalPadding = if (narrowLayout) 16.dp else 28.dp
        HorizontalFloatingToolbar(
            expanded = true,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = if (narrowLayout) 64.dp else 88.dp),
            contentPadding = PaddingValues(horizontal = horizontalPadding, vertical = 8.dp),
            colors = FloatingToolbarDefaults.standardFloatingToolbarColors(
                toolbarContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                toolbarContentColor = MaterialTheme.colorScheme.onSurface,
            ),
        ) {
            if (narrowLayout) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TrackInfo(
                        modifier = Modifier.weight(1f),
                        imageSize = 40.dp,
                        textPadding = 8.dp,
                        title = track.name.orEmpty(),
                        artists = track.artists.joinToString(", ") { it.name ?: "" },
                        image = track.album?.image,
                        isPlaying = state.playState.isPlaying,
                        showTrackInfo = showTrackInfo,
                        onOpenPlayer = onOpenPlayer,
                    )
                    if (showTrackSkip) {
                        IconButton(onClick = playerViewModel::sendPrevious) {
                            Icon(
                                painterResource(Res.drawable.skip_previous_fill_24px),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    PlayPauseButton(
                        isPlaying = state.playState.isPlaying,
                        onIsPlayingChanged = playerViewModel::sendIsPlaying,
                        modifier = Modifier.size(44.dp),
                    )
                    if (showTrackSkip) {
                        IconButton(onClick = playerViewModel::sendNext) {
                            Icon(
                                painterResource(Res.drawable.skip_next_fill_24px),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    IconButton(onClick = onToggleQueue) {
                        Icon(
                            painter = painterResource(Res.drawable.queue_music_24px),
                            contentDescription = "Queue",
                            tint = if (queueOpen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TrackInfo(
                        modifier = Modifier.weight(1f),
                        imageSize = 48.dp,
                        textPadding = 12.dp,
                        title = track.name.orEmpty(),
                        artists = track.artists.joinToString(", ") { it.name ?: "" },
                        image = track.album?.image,
                        isPlaying = state.playState.isPlaying,
                        showTrackInfo = showTrackInfo,
                        onOpenPlayer = onOpenPlayer,
                    )
                    PlayerControlGroup(
                        modifier = Modifier.weight(1.35f),
                        playerViewModel = playerViewModel,
                        position = state.position,
                        duration = Duration(state.duration),
                        playMode = state.playMode,
                        isPlaying = state.playState.isPlaying,
                        bufferValue = state.bufferProgress,
                        showBufferProgress = state.playState.isPlaying,
                        showDuration = showDuration,
                    )
                    BoxWithConstraints(modifier = Modifier.weight(1f)) {
                        val volumeSliderWidth = (maxWidth - 96.dp).coerceAtLeast(24.dp)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (showVolume) Volume(
                                volume = state.volume,
                                isMute = state.isMute,
                                onVolumeChanged = playerViewModel::onVolumeChanged,
                                onIsMuteChanged = playerViewModel::onIsMuteChanged,
                                sliderWidth = volumeSliderWidth,
                            )
                            IconButton(onClick = onToggleQueue) {
                                Icon(
                                    painter = painterResource(Res.drawable.queue_music_24px),
                                    contentDescription = "Queue",
                                    tint = if (queueOpen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (state.isLoading) CircularProgressIndicator(
        modifier = Modifier.padding(top = 6.dp).size(16.dp), color = MaterialTheme.colorScheme.primary,
    )
}

@Composable
private fun TrackInfo(
    modifier: Modifier,
    imageSize: Dp,
    textPadding: Dp,
    title: String,
    artists: String,
    image: String?,
    isPlaying: Boolean,
    showTrackInfo: Boolean,
    onOpenPlayer: () -> Unit,
) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        TrackImage(
            modifier = Modifier.size(imageSize),
            image = image,
            isPlaying = isPlaying,
            onPlayClick = onOpenPlayer,
        )
        if (showTrackInfo) {
            Column(modifier = Modifier.weight(1f).padding(start = textPadding)) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    artists,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun PlayerControlGroup(
    modifier: Modifier,
    playerViewModel: PlayerViewModel,
    position: Long,
    duration: Duration,
    playMode: PlayMode,
    isPlaying: Boolean,
    bufferValue: Float,
    showBufferProgress: Boolean,
    showDuration: Boolean,
) {
    PlayerMainControl(
        modifier = modifier,
        position = Duration(position),
        onPositionChanged = { playerViewModel.sendSeek(it) { } },
        duration = duration,
        playMode = playMode,
        onPlayModeChanged = playerViewModel::sendPlayModeChanged,
        isPlaying = isPlaying,
        onIsPlayingChanged = playerViewModel::sendIsPlaying,
        onPreviousClick = playerViewModel::sendPrevious,
        onNextClick = playerViewModel::sendNext,
        bufferValue = bufferValue,
        showBufferProgress = showBufferProgress,
        showDuration = showDuration,
    )
}

@Composable
private fun PlayerMainControl(
    modifier: Modifier = Modifier,
    position: Duration,
    bufferValue: Float,
    showBufferProgress: Boolean,
    showDuration: Boolean = true,
    onPositionChanged: (Duration) -> Unit = {},
    playMode: PlayMode,
    onPlayModeChanged: () -> Unit = {},
    isPlaying: Boolean,
    onIsPlayingChanged: (Boolean) -> Unit = {},
    onPreviousClick: () -> Unit = {},
    onNextClick: () -> Unit = {},
    duration: Duration,
) {
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PlayModeButton(playMode = playMode, onPlayModeChanged = onPlayModeChanged)
            IconButton(onClick = onPreviousClick) {
                Icon(painterResource(Res.drawable.skip_previous_fill_24px), null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            PlayPauseButton(isPlaying = isPlaying, onIsPlayingChanged = onIsPlayingChanged, modifier = Modifier.size(44.dp))
            IconButton(onClick = onNextClick) {
                Icon(painterResource(Res.drawable.skip_next_fill_24px), null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (showDuration) TimeDisplay(
                modifier = Modifier.padding(end = 8.dp), position = position, duration = duration,
                isDragging = false, draggingPosition = position,
            )
            Box(modifier = Modifier.weight(1f).height(24.dp)) {
                PlayerSlider(
                    value = duration.toPercent(position), showBufferProgress = showBufferProgress,
                    bufferValue = bufferValue,
                    onValueChangeFinished = { onPositionChanged(duration.percentOf(it)) },
                )
            }
        }
    }
}
