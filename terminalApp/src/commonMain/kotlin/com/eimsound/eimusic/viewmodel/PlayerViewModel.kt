package com.eimsound.eimusic.viewmodel

import com.eimsound.eimusic.music.AddTrackStrategy
import com.eimsound.eimusic.music.PlayerState
import com.eimsound.eimusic.music.Track
import com.eimsound.eimusic.playback.PlaybackService
import kotlinx.coroutines.flow.StateFlow

/** terminalApp 的薄壳：所有播放/队列/持久化逻辑在 shared PlaybackService。 */
class PlayerViewModel(
    private val service: PlaybackService,
) {
    val state: StateFlow<PlayerState> = service.state
    val recentTracks: StateFlow<List<Track>> = service.recentTracks
    val displayPosition: StateFlow<Long> = service.displayPosition

    fun seekRelative(delta: Long) = service.seekRelative(delta)
    fun togglePlayPause() = service.togglePlayPause()
    fun next() = service.next()
    fun previous() = service.previous()
    fun seek(millis: Long) = service.seek(millis)
    fun togglePlayMode() = service.togglePlayMode()
    fun volumeUp() = service.volumeUp()
    fun adjustVolume(delta: Int) = service.adjustVolume(delta)
    fun volumeDown() = service.volumeDown()
    fun toggleMute() = service.toggleMute()

    fun playNext(track: Track) = service.playNext(track)
    fun addToQueue(track: Track, strategy: AddTrackStrategy = AddTrackStrategy.AddToLast) =
        service.addToQueue(track, strategy)
    fun playTrackFromList(tracks: List<Track>, track: Track) = service.playTrackFromList(tracks, track)
    fun playTrack(track: Track) = service.playTrack(track)
    fun playAll(tracks: List<Track>) = service.playAll(tracks)
    fun removeTrack(index: Int) = service.removeTrack(index)
    fun moveTrack(from: Int, to: Int) = service.moveTrack(from, to)
    fun clearQueue() = service.clearQueue()

    fun release() = service.release()
}
