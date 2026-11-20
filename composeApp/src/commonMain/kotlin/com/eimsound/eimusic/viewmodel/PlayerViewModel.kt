package com.eimsound.eimusic.viewmodel

import com.eimsound.eimusic.events.EventBus
import com.eimsound.eimusic.events.EventSource
import com.eimsound.eimusic.events.PlaybackEvent
import com.eimsound.eimusic.events.PlayingListEvent
import com.eimsound.eimusic.music.AddTrackStrategy
import com.eimsound.eimusic.music.Duration
import com.eimsound.eimusic.music.PlayMode
import com.eimsound.eimusic.music.Track
import com.eimsound.eimusic.playback.IMediaPlayerController
import com.eimsound.eimusic.playback.PlaybackOrigin
import com.eimsound.eimusic.playback.PlaybackStore
import com.eimsound.eimusic.together.PlayState
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

/**
 * composeApp 的薄壳：本地播放/队列命令直接走 [PlaybackStore]，与 terminalApp 一致。
 * EventBus 只用于接收 Remote/System 输入，以及把平台播放器产生的事件转给 Together。
 */
class PlayerViewModel(
    private val store: PlaybackStore,
    private val controller: IMediaPlayerController,
) : AppViewModel() {

    val state = store.state
    val event = controller.event

    init {
        viewModelScope.launch {
            EventBus.PlaybackEventBus.receive { event ->
                when (event.source) {
                    EventSource.Remote -> handleRemotePlaybackEvent(event)
                    EventSource.System -> handleSystemPlaybackEvent(event)
                    else -> Unit
                }
            }
        }

        viewModelScope.launch {
            EventBus.PlayingListEventBus.receive { event ->
                // 本地 UI 已直接调用 PlaybackStore；这里只应用远端同步事件。
                if (event.source == EventSource.Remote) handleRemotePlayingListEvent(event)
            }
        }

        // 平台播放器产生的事件需要通知 Together；Remote 事件本来就来自 EventBus，避免回显。
        controller.event.onEach { event ->
            if (event.source != EventSource.Remote) EventBus.PlaybackEventBus.send(event)
        }.launchIn(viewModelScope)
    }

    private fun handleRemotePlaybackEvent(event: PlaybackEvent) {
        val current = controller.state.value
        when (event) {
            is PlaybackEvent.PlayStateChanged -> {
                val eventPosition = event.position
                val alreadyApplied = event.isPlaying == (current.playState == PlayState.PLAYING) &&
                    (eventPosition == null || eventPosition.milliseconds == current.position)
                if (!alreadyApplied) {
                    controller.seek(
                        (eventPosition ?: Duration(0)).milliseconds,
                        seekOver = {
                            controller.playState(
                                if (event.isPlaying) PlayState.PLAYING else PlayState.PAUSED,
                                PlaybackOrigin.RemoteSync,
                            )
                        },
                        origin = PlaybackOrigin.RemoteSync,
                    )
                }
            }
            is PlaybackEvent.PlayModeChanged -> {
                if (event.playMode != current.playMode) {
                    controller.playMode(event.playMode, PlaybackOrigin.RemoteSync)
                }
            }
            is PlaybackEvent.Seek -> {
                if (event.position.milliseconds != current.position) {
                    controller.seek(event.position.milliseconds, event.seekOver, PlaybackOrigin.RemoteSync)
                }
            }
            is PlaybackEvent.TrackChanged -> {
                if (event.track.id != current.current?.id) {
                    controller.play(event.track, PlaybackOrigin.RemoteSync)
                }
            }
            is PlaybackEvent.Next -> controller.next(event.isAudioCompleted, PlaybackOrigin.RemoteSync)
            is PlaybackEvent.Previous -> controller.previous(PlaybackOrigin.RemoteSync)
        }
    }

    private fun handleSystemPlaybackEvent(event: PlaybackEvent) {
        val current = controller.state.value
        when (event) {
            is PlaybackEvent.PlayStateChanged -> {
                if (event.isPlaying != (current.playState == PlayState.PLAYING)) {
                    store.setPlayState(event.isPlaying)
                }
            }
            is PlaybackEvent.PlayModeChanged -> {
                if (event.playMode != current.playMode) store.setPlayMode(event.playMode)
            }
            is PlaybackEvent.Seek -> {
                if (event.position.milliseconds != current.position) store.seek(event.position.milliseconds)
            }
            is PlaybackEvent.Next -> store.next()
            is PlaybackEvent.Previous -> store.previous()
            is PlaybackEvent.TrackChanged -> {
                if (event.track.id != current.current?.id) store.playTrack(event.track)
            }
        }
    }

    private fun handleRemotePlayingListEvent(event: PlayingListEvent) {
        when (event) {
            is PlayingListEvent.TrackListChanged ->
                store.applyTrackListChanged(event.tracks, event.track, event.source)
            is PlayingListEvent.TrackAdded -> store.applyTrackAdded(event.track, event.strategy)
            is PlayingListEvent.TrackRemoved -> store.applyTrackRemoved(event.track)
            is PlayingListEvent.TrackMoved -> controller.moveTrack(event.from, event.to)
        }
    }

    fun sendTrackChanged(track: Track, isAudioCompleted: Boolean = false, source: EventSource = EventSource.User) {
        store.playTrack(track)
    }

    fun onPlayModeChanged(value: PlayMode, origin: PlaybackOrigin = PlaybackOrigin.LocalUi) =
        store.setPlayMode(value, origin)

    fun sendPlayModeChanged() = store.togglePlayMode()

    fun onVolumeChanged(value: Float) = store.setVolume(value)
    fun onIsMuteChanged(value: Boolean) = store.setMute(value)

    fun onPlayingTrackChanged(tracks: List<Track>, track: Track? = null, source: EventSource = EventSource.User) =
        store.applyTrackListChanged(tracks, track, source)

    fun onPlayingTrackAdded(track: Track, strategy: AddTrackStrategy) = store.applyTrackAdded(track, strategy)

    fun onPlayingTrackRemoved(track: Track) = store.applyTrackRemoved(track)

    fun changeTrack(track: Track, origin: PlaybackOrigin = PlaybackOrigin.LocalUi) {
        if (track.id == state.value.current?.id) return
        if (origin == PlaybackOrigin.RemoteSync) {
            controller.play(track, origin)
        } else {
            store.playTrack(track)
        }
    }

    fun sendNext(isAudioCompleted: Boolean = false) = store.next()

    fun sendPrevious() = store.previous()

    fun isPlaying(value: Boolean, origin: PlaybackOrigin = PlaybackOrigin.LocalUi) {
        if (origin == PlaybackOrigin.RemoteSync) {
            controller.playState(if (value) PlayState.PLAYING else PlayState.PAUSED, origin)
        } else {
            store.setPlayState(value)
        }
    }

    fun sendIsPlaying(value: Boolean) = store.setPlayState(value)

    fun seek(
        value: Duration,
        seekOver: () -> Unit = {},
        origin: PlaybackOrigin = PlaybackOrigin.LocalUi,
    ) {
        if (origin == PlaybackOrigin.RemoteSync) {
            controller.seek(value.milliseconds, seekOver = { seekOver() }, origin = origin)
        } else {
            store.seek(value.milliseconds)
            seekOver()
        }
    }

    fun sendSeek(position: Duration, seekOver: () -> Unit = {}) {
        store.seek(position.milliseconds)
        seekOver()
    }
}
