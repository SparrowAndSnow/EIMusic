package com.eimsound.eimusic.playback

import com.eimsound.eimusic.db.LibraryRepository
import com.eimsound.eimusic.db.SessionRepository
import com.eimsound.eimusic.db.SessionSnapshot
import com.eimsound.eimusic.events.PlaybackEvent
import com.eimsound.eimusic.music.PlayMode
import com.eimsound.eimusic.music.PlayerState
import com.eimsound.eimusic.music.Track
import com.eimsound.eimusic.music.TrackId
import com.eimsound.eimusic.music.TrackSource
import com.eimsound.eimusic.music.name
import com.eimsound.eimusic.storage.IStorage
import com.eimsound.eimusic.storage.StorageKey
import com.eimsound.eimusic.storage.PlaybackSettings
import com.eimsound.eimusic.storage.Settings
import com.eimsound.eimusic.storage.storageJson
import com.eimsound.eimusic.storage.SettingsRepository
import com.eimsound.eimusic.together.PlayState
import com.eimsound.eimusic.together.SyncState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.reflect.KClass
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PlaybackPersistenceTest {
    @Test
    fun restoresSettingsAndSessionSynchronously() {
        val storage = MemoryStorage().apply {
            write(
                StorageKey.Settings,
                storageJson.encodeToString(
                    Settings.serializer(),
                    Settings(
                        playback = PlaybackSettings(
                            volume = 0.35f,
                            isMuted = true,
                            playMode = PlayMode.RepeatOne.name,
                        ),
                    ),
                ),
            )
        }
        val savedTrack = track("saved")
        val session = MemorySession(SessionSnapshot(0, savedTrack.id.toString(), listOf(savedTrack)))
        val controller = MemoryController()
        val persistence = PlaybackPersistence(
            controller,
            SettingsRepository(storage),
            MemoryLibrary(),
            session,
            CoroutineScope(SupervisorJob() + Dispatchers.Unconfined),
        )

        persistence.restore()

        assertEquals(0.35f to true, controller.restoredVolume)
        assertEquals(PlayMode.RepeatOne, controller.restoredPlayMode)
        assertEquals(listOf(savedTrack), controller.restoredQueue)
        assertEquals(savedTrack.id, controller.restoredCurrentId)
    }

    @Test
    fun savesStateAndStopsCollectingWhenBorrowedScopeIsCancelled() {
        val storage = MemoryStorage()
        val library = MemoryLibrary()
        val session = MemorySession()
        val controller = MemoryController()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        val settingsRepository = SettingsRepository(storage)
        val persistence = PlaybackPersistence(controller, settingsRepository, library, session, scope)
        persistence.start()

        val first = track("first")
        controller.mutableState.value = PlayerState(
            queue = listOf(first),
            current = first,
            playMode = PlayMode.RepeatOne,
            volume = 0.6f,
            isMute = true,
        )

        assertEquals(listOf(first), session.savedQueue)
        assertEquals(first.id.toString(), session.savedCurrentTrackId)
        assertEquals(0.6f, settingsRepository.current().playback.volume)
        assertTrue(settingsRepository.current().playback.isMuted)
        assertEquals("RepeatOne", settingsRepository.current().playback.playMode)
        assertEquals(listOf(first), persistence.recentTracks.value)
        assertEquals(listOf(first), library.recordedRecent)

        val savedQueueCount = session.savedQueueCalls
        val savedSettings = settingsRepository.current()
        val recordedRecentCount = library.recordedRecent.size
        scope.cancel()

        val later = track("later")
        controller.mutableState.value = PlayerState(
            queue = listOf(later),
            current = later,
            playMode = PlayMode.Loop,
            volume = 0.2f,
            isMute = false,
        )

        assertEquals(savedQueueCount, session.savedQueueCalls)
        assertEquals(savedSettings, settingsRepository.current())
        assertEquals(recordedRecentCount, library.recordedRecent.size)
        assertEquals(listOf(first), persistence.recentTracks.value)
        assertEquals(false, scope.coroutineContext[Job]?.isActive)
    }

    private fun track(id: String) = Track(
        album = null,
        duration = null,
        id = TrackId(TrackSource.NETEASE, id),
        name = id,
        uri = null,
        source = TrackSource.NETEASE,
    )


    private class MemoryStorage : IStorage {
        private val values = mutableMapOf<StorageKey, String>()
        override fun read(key: StorageKey): String? = values[key]
        override fun write(key: StorageKey, value: String) {
            values[key] = value
        }
    }

    private class MemoryLibrary : LibraryRepository {
        val recordedRecent = mutableListOf<Track>()
        override fun recentTracks(limit: Int): List<Track> = emptyList()
        override fun recordRecent(track: Track) { recordedRecent += track }
        override fun recentSearches(limit: Int): List<String> = emptyList()
        override fun recordSearch(query: String) = Unit
    }

    private class MemorySession(
        private val session: SessionSnapshot = SessionSnapshot(0, null, emptyList()),
    ) : SessionRepository {
        var savedQueue: List<Track> = emptyList()
        var savedCurrentTrackId: String? = null
        var savedQueueCalls: Int = 0
        override fun load(): SessionSnapshot = session
        override fun saveTab(lastTab: Int) = Unit
        override fun savePlayback(queue: List<Track>, currentTrackId: String?) {
            savedQueue = queue
            savedCurrentTrackId = currentTrackId
            savedQueueCalls++
        }
    }

    private class MemoryController : IMediaPlayerController {
        val mutableState = MutableStateFlow(PlayerState())
        override val state: StateFlow<PlayerState> = mutableState.asStateFlow()
        override val event = MutableSharedFlow<PlaybackEvent>()
        var restoredVolume: Pair<Float, Boolean>? = null
        var restoredPlayMode: PlayMode? = null
        var restoredQueue: List<Track> = emptyList()
        var restoredCurrentId: TrackId? = null

        override fun queue(medias: List<Track>, prepareOver: () -> Unit) = Unit
        override fun play(media: Track, origin: PlaybackOrigin) = Unit
        override fun next(isAudioCompleted: Boolean, origin: PlaybackOrigin) = Unit
        override fun addTrack(media: Track, index: Int) = Unit
        override fun removeTrack(index: Int) = Unit
        override fun nextTrack(): Track? = null
        override fun previous(origin: PlaybackOrigin) = Unit
        override fun previousTrack(): Track? = null
        override fun playState(state: PlayState, origin: PlaybackOrigin) = Unit
        override fun playMode(mode: PlayMode, origin: PlaybackOrigin) {
            restoredPlayMode = mode
        }
        override fun volume(volume: Float, isMuted: Boolean) {
            restoredVolume = volume to isMuted
        }
        override fun seek(millis: Long, seekOver: () -> Unit, origin: PlaybackOrigin) = Unit
        override fun release() = Unit
        override fun sync(syncState: SyncState) = Unit
        override fun restore(queue: List<Track>, currentId: TrackId?) {
            restoredQueue = queue
            restoredCurrentId = currentId
        }
    }
}
