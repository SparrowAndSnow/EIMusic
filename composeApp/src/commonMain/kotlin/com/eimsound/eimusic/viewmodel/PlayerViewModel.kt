package com.eimsound.eimusic.viewmodel

import com.eimsound.eimusic.events.EventSource
import com.eimsound.eimusic.music.AddTrackStrategy
import com.eimsound.eimusic.music.Duration
import com.eimsound.eimusic.music.PlayMode
import com.eimsound.eimusic.music.Track
import com.eimsound.eimusic.playback.PlaybackOrigin
import com.eimsound.eimusic.playback.PlaybackStore

/** composeApp 的播放 UI 薄壳：本地命令直接走 shared PlaybackStore，与 terminalApp 一致。 */
class PlayerViewModel(
    private val store: PlaybackStore,
) : AppViewModel() {

    val state = store.state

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

    fun changeTrack(track: Track) {
        if (track.id == state.value.current?.id) return
        store.playTrack(track)
    }

    fun sendNext(isAudioCompleted: Boolean = false) = store.next()

    fun sendPrevious() = store.previous()

    fun isPlaying(value: Boolean) = store.setPlayState(value)

    fun sendIsPlaying(value: Boolean) = store.setPlayState(value)

    fun seek(value: Duration, seekOver: () -> Unit = {}) {
        store.seek(value.milliseconds)
        seekOver()
    }

    fun sendSeek(position: Duration, seekOver: () -> Unit = {}) {
        store.seek(position.milliseconds)
        seekOver()
    }
}
