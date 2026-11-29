package com.eimsound.eimusic.viewmodel

import com.eimsound.eimusic.events.EventSource
import com.eimsound.eimusic.music.AddTrackStrategy
import com.eimsound.eimusic.music.Duration
import com.eimsound.eimusic.music.PlayMode
import com.eimsound.eimusic.music.Track
import com.eimsound.eimusic.playback.PlaybackOrigin
import com.eimsound.eimusic.playback.PlaybackService

/** composeApp 的播放 UI 薄壳：本地命令直接走 shared PlaybackService，与 terminalApp 一致。 */
class PlayerViewModel(
    private val service: PlaybackService,
) : AppViewModel() {

    val state = service.state

    fun sendTrackChanged(track: Track, isAudioCompleted: Boolean = false, source: EventSource = EventSource.User) {
        service.playTrack(track)
    }

    fun onPlayModeChanged(value: PlayMode, origin: PlaybackOrigin = PlaybackOrigin.LocalUi) =
        service.setPlayMode(value, origin)

    fun sendPlayModeChanged() = service.togglePlayMode()

    fun onVolumeChanged(value: Float) = service.setVolume(value)
    fun onIsMuteChanged(value: Boolean) = service.setMute(value)

    fun onPlayingTrackChanged(tracks: List<Track>, track: Track? = null, source: EventSource = EventSource.User) =
        service.applyTrackListChanged(tracks, track, source)

    fun onPlayingTrackAdded(track: Track, strategy: AddTrackStrategy) = service.applyTrackAdded(track, strategy)

    fun onPlayingTrackRemoved(track: Track) = service.applyTrackRemoved(track)

    fun changeTrack(track: Track) {
        if (track.id == state.value.current?.id) return
        service.playTrack(track)
    }

    fun sendNext(isAudioCompleted: Boolean = false) = service.next()

    fun sendPrevious() = service.previous()

    fun isPlaying(value: Boolean) = service.setPlayState(value)

    fun sendIsPlaying(value: Boolean) = service.setPlayState(value)

    fun seek(value: Duration, seekOver: () -> Unit = {}) {
        service.seek(value.milliseconds)
        seekOver()
    }

    fun sendSeek(position: Duration, seekOver: () -> Unit = {}) {
        service.seek(position.milliseconds)
        seekOver()
    }
}
