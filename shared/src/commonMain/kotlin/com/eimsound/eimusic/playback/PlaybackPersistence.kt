package com.eimsound.eimusic.playback

import com.eimsound.eimusic.db.LibraryRepository
import com.eimsound.eimusic.db.SessionRepository
import com.eimsound.eimusic.db.toDbTrack
import com.eimsound.eimusic.db.toTrack
import com.eimsound.eimusic.music.PlayMode
import com.eimsound.eimusic.music.Track
import com.eimsound.eimusic.music.TrackId
import com.eimsound.eimusic.music.name
import com.eimsound.eimusic.storage.IStorage
import com.eimsound.eimusic.storage.Settings
import com.eimsound.eimusic.storage.get
import com.eimsound.eimusic.storage.save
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
    private val storage: IStorage,
    private val library: LibraryRepository,
    private val session: SessionRepository,
    private val scope: CoroutineScope,
) {
    private val _recentTracks = MutableStateFlow(library.recentTracks().map { it.toTrack() })
    val recentTracks: StateFlow<List<Track>> = _recentTracks.asStateFlow()

    fun restore() {
        val savedVolume = storage.get(Settings::volume, 1.0f)
        val savedMuted = storage.get(Settings::isMuted, false)
        val savedPlayMode = storage.get(Settings::playMode, PlayMode.Loop.name)
        controller.volume(savedVolume, savedMuted)
        controller.playMode(PlayMode.of(savedPlayMode))

        val savedSession = session.load()
        if (savedSession.queue.isNotEmpty() || savedSession.currentTrackId != null) {
            val queue = savedSession.queue.map { it.toTrack() }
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
                    session.savePlayback(queue.map { it.toDbTrack() }, currentId?.toString())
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
                    storage.save(Settings::volume, volume)
                    storage.save(Settings::isMuted, isMute)
                    storage.save(Settings::playMode, playMode)
                }
        }
    }

    private fun recordRecentTrack(track: Track) {
        val updated = (listOf(track) + _recentTracks.value.filterNot { it.id == track.id }).take(12)
        if (updated == _recentTracks.value) return
        _recentTracks.value = updated
        library.recordRecent(track.toDbTrack())
    }
}
