package com.eimsound.eimusic.playback

import com.eimsound.eimusic.db.LibraryRepository
import com.eimsound.eimusic.db.PlaybackSessionRepository
import com.eimsound.eimusic.db.toDbTrack
import com.eimsound.eimusic.db.toTrack
import com.eimsound.eimusic.music.PlayMode
import com.eimsound.eimusic.music.Track
import com.eimsound.eimusic.music.TrackId
import com.eimsound.eimusic.music.name
import com.eimsound.eimusic.storage.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/** Persistence wiring for the shared player. It borrows the store's scope and controller state. */
internal class PlaybackPersistence(
    private val controller: IMediaPlayerController,
    private val settings: SettingsRepository,
    private val library: LibraryRepository,
    private val session: PlaybackSessionRepository,
    private val scope: CoroutineScope,
) {
    private val _recentTracks = MutableStateFlow(library.recentTracks())
    val recentTracks: StateFlow<List<Track>> = _recentTracks.asStateFlow()

    fun restore() {
        val saved = settings.current().playback
        val savedVolume = saved.volume
        val savedMuted = saved.isMuted
        val savedPlayMode = saved.playMode
        controller.volume(savedVolume, savedMuted)
        controller.playMode(PlayMode.of(savedPlayMode))

        val savedSession = session.load()
        if (savedSession.queue.isNotEmpty() || savedSession.currentTrackId != null) {
            val queue = savedSession.queue
            val currentId = savedSession.currentTrackId?.let {
                runCatching { TrackId.parse(it) }.getOrNull()
            }
            controller.restore(queue, currentId)
        }
    }

    fun start() {
        val state = controller.state
        scope.launch {
            state.map { it.queue to it.current?.id }
                .distinctUntilChanged()
                .collect { (queue, currentId) ->
                    session.savePlayback(queue, currentId?.toString())
                }
        }

        scope.launch {
            state.map { it.current }
                .distinctUntilChanged()
                .collect { track -> if (track != null) recordRecentTrack(track) }
        }

        scope.launch {
            state.map { Triple(it.volume, it.isMute, it.playMode.name) }
                .distinctUntilChanged()
                .collect { (volume, isMute, playMode) ->
                    // 三条设置一次写入，避免 read-modify-write 丢失其它字段
                    scope.launch {
                        settings.updatePlayback {
                            it.copy(volume = volume, isMuted = isMute, playMode = playMode)
                        }
                    }
                }
        }
    }

    private fun recordRecentTrack(track: Track) {
        val updated = (listOf(track) + _recentTracks.value.filterNot { it.id == track.id }).take(12)
        if (updated == _recentTracks.value) return
        _recentTracks.value = updated
        library.recordRecent(track)
    }
}
