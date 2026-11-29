package com.eimsound.eimusic.playback

import com.eimsound.eimusic.events.EventBus
import com.eimsound.eimusic.events.EventSource
import com.eimsound.eimusic.events.PlaybackEvent
import com.eimsound.eimusic.events.PlayingListEvent
import com.eimsound.eimusic.music.Duration
import com.eimsound.eimusic.together.PlayState
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

/**
 * 共享的播放事件桥。
 *
 * 本地 UI 直接调用 [PlaybackService]；这里只处理：
 * - Remote：来自 Together/远端的播放与队列事件；
 * - System：Android 媒体通知等系统入口；
 * - 平台播放器产生的事件：转发到 EventBus，供 Together 同步使用。
 *
 * User 事件不再回灌到播放器，避免 UI -> EventBus -> 播放器 的回显循环。
 */
class PlaybackEventBridge(
    private val controller: IMediaPlayerController,
    private val store: PlaybackService,
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
) {
    private val scope = CoroutineScope(SupervisorJob() + dispatcher)

    init {
        scope.launch {
            EventBus.PlaybackEventBus.receive { event ->
                when (event.source) {
                    EventSource.Remote -> handleRemotePlaybackEvent(event)
                    EventSource.System -> handleSystemPlaybackEvent(event)
                    else -> Unit
                }
            }
        }

        scope.launch {
            EventBus.PlayingListEventBus.receive { event ->
                if (event.source == EventSource.Remote) handleRemotePlayingListEvent(event)
            }
        }

        // 平台播放器产生的事件需要通知 Together；Remote 事件本来就来自 EventBus，避免回显。
        scope.launch {
            controller.event.collect { event ->
                if (event.source != EventSource.Remote) EventBus.PlaybackEventBus.send(event)
            }
        }
    }

    fun release() {
        scope.cancel()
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
}
