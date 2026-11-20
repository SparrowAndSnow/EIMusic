package com.eimsound.eimusic.viewmodel

import com.eimsound.eimusic.events.EventBus
import com.eimsound.eimusic.events.EventSource
import com.eimsound.eimusic.events.PlaybackEvent
import com.eimsound.eimusic.events.PlayingListEvent
import com.eimsound.eimusic.music.AddTrackStrategy
import com.eimsound.eimusic.music.Duration
import com.eimsound.eimusic.music.PlayMode
import com.eimsound.eimusic.music.Track
import com.eimsound.eimusic.music.change
import com.eimsound.eimusic.playback.IMediaPlayerController
import com.eimsound.eimusic.playback.PlaybackOrigin
import com.eimsound.eimusic.playback.PlaybackStore
import com.eimsound.eimusic.playback.toPlaybackOrigin
import com.eimsound.eimusic.together.PlayState
import com.eimsound.eimusic.together.TogetherSyncManager
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

/** composeApp 的薄壳：保留 EventBus 桥接 + AndroidX 生命周期。 */
class PlayerViewModel(
    private val store: PlaybackStore,
    private val syncManager: TogetherSyncManager,
    private val controller: IMediaPlayerController,
) : AppViewModel() {

    val state = store.state
    val event = controller.event

    init {
        viewModelScope.launch {
            EventBus.PlaybackEventBus.receive { event ->
                if (event.source != EventSource.System) handlePlaybackEvent(event)
            }
        }

        viewModelScope.launch {
            EventBus.PlayingListEventBus.receive { event ->
                // 本地 UI 已直接调用 PlaybackStore；这里只应用远端同步事件。
                if (event.source == EventSource.Remote) handlePlayingListEvent(event)
            }
        }

        event.onEach { EventBus.PlaybackEventBus.send(it) }.launchIn(viewModelScope)
    }

    private fun handlePlaybackEvent(event: PlaybackEvent) {
        // 平台播放器在应用命令后也会发回同一个 EventBus 事件。
        // 如果事件与当前状态一致，说明这是回显，不能再应用一次，否则会形成
        // seek / playState / playMode 的反馈循环，表现为进度条和声音“抽搐”。
        val current = controller.state.value
        when (event) {
            is PlaybackEvent.PlayStateChanged -> {
                val eventPosition = event.position
                val alreadyApplied = event.isPlaying == (current.playState == PlayState.PLAYING) &&
                    (eventPosition == null || eventPosition.milliseconds == current.position)
                if (!alreadyApplied) handlePlayStateChanged(event)
            }
            is PlaybackEvent.PlayModeChanged -> {
                if (event.playMode != current.playMode) {
                    onPlayModeChanged(event.playMode, event.source.toPlaybackOrigin())
                }
            }
            is PlaybackEvent.Seek -> {
                if (event.position.milliseconds != current.position) {
                    seek(event.position, event.seekOver, event.source.toPlaybackOrigin())
                }
            }
            is PlaybackEvent.Next -> if (event.source == EventSource.User) {
                controller.next(event.isAudioCompleted, event.source.toPlaybackOrigin())
            }
            is PlaybackEvent.Previous -> if (event.source == EventSource.User) {
                controller.previous(event.source.toPlaybackOrigin())
            }
            is PlaybackEvent.TrackChanged -> handleTrackChanged(event)
        }
    }

    private fun handlePlayStateChanged(event: PlaybackEvent.PlayStateChanged) {
        when (event.source) {
            EventSource.Player -> Unit
            EventSource.User, EventSource.System -> isPlaying(event.isPlaying, event.source.toPlaybackOrigin())
            EventSource.Remote -> seek(
                event.position ?: Duration(0),
                seekOver = { isPlaying(event.isPlaying, PlaybackOrigin.RemoteSync) },
                origin = PlaybackOrigin.RemoteSync,
            )
            else -> {}
        }
    }

    private fun handleTrackChanged(event: PlaybackEvent.TrackChanged) {
        if (event.source != EventSource.Player) changeTrack(event.track, event.source.toPlaybackOrigin())
    }

    private fun handlePlayingListEvent(event: PlayingListEvent) {
        when (event) {
            is PlayingListEvent.TrackListChanged ->
                store.applyTrackListChanged(event.tracks, event.track, event.source)
            is PlayingListEvent.TrackAdded -> store.applyTrackAdded(event.track, event.strategy)
            is PlayingListEvent.TrackRemoved -> store.applyTrackRemoved(event.track)
            is PlayingListEvent.TrackMoved -> controller.moveTrack(event.from, event.to)
        }
    }

    fun sendTrackChanged(track: Track, isAudioCompleted: Boolean = false, source: EventSource = EventSource.User) {
        EventBus.PlaybackEventBus.send(
            PlaybackEvent.TrackChanged(track, isAudioCompleted = isAudioCompleted, autoPlay = true, source = source),
        )
    }

    private fun previous() = controller.previous()
    private fun next() = controller.next()

    fun onPlayModeChanged(value: PlayMode, origin: PlaybackOrigin = PlaybackOrigin.LocalUi) =
        store.setPlayMode(value, origin)

    fun sendPlayModeChanged() {
        val value = state.value.playMode.change { state.value.queue.size }
        EventBus.PlaybackEventBus.send(PlaybackEvent.PlayModeChanged(value))
    }

    fun onVolumeChanged(value: Float) = store.setVolume(value)
    fun onIsMuteChanged(value: Boolean) = store.setMute(value)

    fun onPlayingTrackChanged(tracks: List<Track>, track: Track? = null, source: EventSource = EventSource.User) =
        store.applyTrackListChanged(tracks, track, source)

    fun onPlayingTrackAdded(track: Track, strategy: AddTrackStrategy) = store.applyTrackAdded(track, strategy)

    fun onPlayingTrackRemoved(track: Track) = store.applyTrackRemoved(track)

    fun changeTrack(track: Track, origin: PlaybackOrigin = PlaybackOrigin.LocalUi) {
        if (track.id == state.value.current?.id) return
        controller.play(track, origin)
    }

    fun sendNext(isAudioCompleted: Boolean = false) {
        EventBus.PlaybackEventBus.send(PlaybackEvent.Next(isAudioCompleted, controller.nextTrack()))
    }

    fun sendPrevious() {
        EventBus.PlaybackEventBus.send(PlaybackEvent.Previous(controller.previousTrack()))
    }

    fun isPlaying(value: Boolean, origin: PlaybackOrigin = PlaybackOrigin.LocalUi) {
        controller.playState(if (value) PlayState.PLAYING else PlayState.PAUSED, origin)
    }

    fun sendIsPlaying(value: Boolean) {
        EventBus.PlaybackEventBus.send(PlaybackEvent.PlayStateChanged(value, Duration(state.value.position)))
    }

    fun seek(
        value: Duration,
        seekOver: () -> Unit = {},
        origin: PlaybackOrigin = PlaybackOrigin.LocalUi,
    ) {
        controller.seek(value.milliseconds, seekOver = { seekOver() }, origin = origin)
    }

    fun sendSeek(position: Duration, seekOver: () -> Unit = {}) {
        EventBus.PlaybackEventBus.send(PlaybackEvent.Seek(position, seekOver))
    }
}
