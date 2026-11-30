package com.eimsound.eimusic.views

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.eimsound.eimusic.components.PlayModeButton
import com.eimsound.eimusic.components.PlayerSlider
import com.eimsound.eimusic.components.Volume
import com.eimsound.eimusic.components.WindowDragHandle
import com.eimsound.eimusic.music.Duration
import com.eimsound.eimusic.music.PlayerState
import com.eimsound.eimusic.together.isPlaying
import com.eimsound.eimusic.util.onBackHandler
import com.eimsound.eimusic.util.platformSupportsVolumeControl
import com.eimsound.eimusic.viewmodel.PlayerViewModel
import eimusic.composeapp.generated.resources.Res
import eimusic.composeapp.generated.resources.action_pause
import eimusic.composeapp.generated.resources.action_play
import eimusic.composeapp.generated.resources.keyboard_arrow_down_24px
import eimusic.composeapp.generated.resources.music_note_24px
import eimusic.composeapp.generated.resources.pause_circle_fill_24px
import eimusic.composeapp.generated.resources.play_circle_fill_24px
import eimusic.composeapp.generated.resources.player_close
import eimusic.composeapp.generated.resources.player_next
import eimusic.composeapp.generated.resources.player_now_playing
import eimusic.composeapp.generated.resources.player_previous
import eimusic.composeapp.generated.resources.player_queue
import eimusic.composeapp.generated.resources.player_unknown_artist
import eimusic.composeapp.generated.resources.player_unknown_track
import eimusic.composeapp.generated.resources.queue_music_24px
import eimusic.composeapp.generated.resources.skip_next_fill_24px
import eimusic.composeapp.generated.resources.skip_previous_fill_24px
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun FullScreenPlayer(
    onDismiss: () -> Unit,
    onOpenQueue: () -> Unit = {},
    queueOpen: Boolean = false,
) {
    val player = koinViewModel<PlayerViewModel>()
    val state by player.state.collectAsState()
    val colors = MaterialTheme.colorScheme
    val showVolume = platformSupportsVolumeControl
    val isPlaying = state.playState.isPlaying
    val playbackAction = stringResource(if (isPlaying) Res.string.action_pause else Res.string.action_play)
    val togglePlayback = { player.sendIsPlaying(!isPlaying) }

    onBackHandler(isBackEnabled = !queueOpen, onBackCompleted = onDismiss)

    Surface(modifier = Modifier.fillMaxSize(), color = colors.surface) {
        Box(Modifier.background(Brush.verticalGradient(listOf(colors.surfaceContainer, colors.surface)))) {
            WindowDragHandle(
                Modifier.align(Alignment.TopCenter).fillMaxWidth().height(32.dp),
            )
            Column(
                modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                PlayerHeader(onDismiss)
                BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
                    val wide = maxWidth >= 720.dp && maxHeight >= 300.dp
                    val contentHeight = maxHeight
                    val artSize = if (wide) {
                        minOf(448.dp, contentHeight - 32.dp)
                    } else {
                        (contentHeight * 0.56f).coerceIn(144.dp, 360.dp)
                    }
                    Box(
                        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                            .heightIn(min = contentHeight).padding(vertical = 16.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (wide) {
                            Row(
                                modifier = Modifier.widthIn(max = 1040.dp).fillMaxWidth().padding(horizontal = 24.dp),
                                horizontalArrangement = Arrangement.spacedBy(48.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                                    PlayerArtwork(state.current?.album?.image, playbackAction, togglePlayback, Modifier.widthIn(max = artSize))
                                }
                                PlayerDetails(
                                    state, player, showVolume, onOpenQueue,
                                    centered = false, modifier = Modifier.weight(1f),
                                )
                            }
                        } else {
                            Column(
                                modifier = Modifier.widthIn(max = 440.dp).fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(24.dp),
                            ) {
                                PlayerArtwork(state.current?.album?.image, playbackAction, togglePlayback, Modifier.widthIn(max = artSize))
                                PlayerDetails(
                                    state, player, showVolume, onOpenQueue,
                                    centered = true, modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlayerHeader(onDismiss: () -> Unit) {
    Row(
        modifier = Modifier.widthIn(max = 1040.dp).fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Spacer(Modifier.width(48.dp))
        Text(
            text = stringResource(Res.string.player_now_playing),
            modifier = Modifier.weight(1f),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.titleSmall,
            textAlign = TextAlign.Center,
        )
        IconButton(onClick = onDismiss) {
            Icon(painterResource(Res.drawable.keyboard_arrow_down_24px), stringResource(Res.string.player_close))
        }
    }
}

@Composable
private fun PlayerArtwork(image: String?, playbackAction: String, onTogglePlayback: () -> Unit, modifier: Modifier) {
    Box(
        modifier = modifier.fillMaxWidth().aspectRatio(1f)
            .clip(MaterialTheme.shapes.extraLarge)
            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
            .clickable(role = Role.Button, onClickLabel = playbackAction, onClick = onTogglePlayback),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(Res.drawable.music_note_24px),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(56.dp),
        )
        if (!image.isNullOrBlank()) {
            AsyncImage(model = image, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        }
    }
}

@Composable
private fun PlayerDetails(
    state: PlayerState,
    player: PlayerViewModel,
    showVolume: Boolean,
    onOpenQueue: () -> Unit,
    centered: Boolean,
    modifier: Modifier,
) {
    val textAlign = if (centered) TextAlign.Center else TextAlign.Start
    val artists = state.current?.artists.orEmpty().mapNotNull { it.name?.takeIf(String::isNotBlank) }
    Column(
        modifier = modifier,
        horizontalAlignment = if (centered) Alignment.CenterHorizontally else Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = state.current?.name?.takeIf(String::isNotBlank) ?: stringResource(Res.string.player_unknown_track),
                modifier = Modifier.fillMaxWidth(),
                style = if (centered) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.headlineMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = textAlign,
            )
            Text(
                text = if (artists.isEmpty()) stringResource(Res.string.player_unknown_artist) else artists.joinToString(", "),
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = textAlign,
            )
        }
        PlayerProgress(state, player::sendSeek)
        PlayerTransport(state, player, showVolume, centered, onOpenQueue)
    }
}

@Composable
private fun PlayerProgress(state: PlayerState, onSeek: (Duration) -> Unit) {
    val duration = Duration(state.duration)
    var seekPreview by remember(state.current?.id) { mutableStateOf<Float?>(null) }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        key(state.current?.id) {
            PlayerSlider(
                value = duration.toPercent(Duration(state.position)),
                bufferValue = state.bufferProgress,
                showBufferProgress = state.playState.isPlaying,
                onValueChange = { seekPreview = it },
                onValueChangeFinished = {
                    onSeek(duration.percentOf(it))
                    seekPreview = null
                },
            )
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            val position = seekPreview?.let(duration::percentOf) ?: Duration(state.position)
            val style = MaterialTheme.typography.labelMedium
            val color = MaterialTheme.colorScheme.onSurfaceVariant
            Text(position.toString(), style = style, color = color)
            Text(duration.toString(), style = style, color = color)
        }
    }
}

@Composable
private fun PlayerTransport(
    state: PlayerState,
    player: PlayerViewModel,
    showVolume: Boolean,
    centered: Boolean,
    onOpenQueue: () -> Unit,
) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val separatePlayback = showVolume && (centered || maxWidth < 408.dp)
        val volumeSliderWidth = if (separatePlayback) (maxWidth - 144.dp).coerceIn(24.dp, 92.dp) else 72.dp
        Column {
            if (separatePlayback) {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    PlaybackButtons(state, player)
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PlayModeButton(playMode = state.playMode, onPlayModeChanged = player::sendPlayModeChanged)
                    if (showVolume && !separatePlayback) {
                        PlaybackButtons(state, player)
                    }
                }
                if (!showVolume) {
                    PlaybackButtons(state, player)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (showVolume) {
                        Volume(
                            volume = state.volume,
                            isMute = state.isMute,
                            onVolumeChanged = player::onVolumeChanged,
                            onIsMuteChanged = player::onIsMuteChanged,
                            sliderWidth = volumeSliderWidth,
                        )
                    }
                    IconButton(onClick = onOpenQueue) {
                        Icon(painterResource(Res.drawable.queue_music_24px), stringResource(Res.string.player_queue))
                    }
                }
            }
        }
    }
}

@Composable
private fun PlaybackButtons(state: PlayerState, player: PlayerViewModel) {
    val isPlaying = state.playState.isPlaying
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = player::sendPrevious) {
            Icon(painterResource(Res.drawable.skip_previous_fill_24px), stringResource(Res.string.player_previous))
        }
        IconButton(modifier = Modifier.size(72.dp), onClick = { player.sendIsPlaying(!isPlaying) }) {
            Icon(
                painter = painterResource(if (isPlaying) Res.drawable.pause_circle_fill_24px else Res.drawable.play_circle_fill_24px),
                contentDescription = stringResource(if (isPlaying) Res.string.action_pause else Res.string.action_play),
                modifier = Modifier.size(68.dp),
                tint = MaterialTheme.colorScheme.primary,
            )
        }
        IconButton(onClick = player::sendNext) {
            Icon(painterResource(Res.drawable.skip_next_fill_24px), stringResource(Res.string.player_next))
        }
    }
}
