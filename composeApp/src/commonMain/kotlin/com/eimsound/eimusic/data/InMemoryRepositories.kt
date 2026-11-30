package com.eimsound.eimusic.data

import com.eimsound.eimusic.db.LibraryRepository
import com.eimsound.eimusic.db.PlaylistRepository
import com.eimsound.eimusic.db.NavigationSessionRepository
import com.eimsound.eimusic.db.PlaybackSessionRepository
import com.eimsound.eimusic.db.PlaybackSessionSnapshot
import com.eimsound.eimusic.music.MediaList
import com.eimsound.eimusic.music.MediaListId
import com.eimsound.eimusic.music.MediaListType
import com.eimsound.eimusic.music.Playlist
import com.eimsound.eimusic.music.Track
import com.eimsound.eimusic.music.TrackSource
import kotlin.time.Clock

/** Browser-only, page-lifetime persistence. Reloading the page clears these values. */
internal object InMemoryRepositories {
    val playlist: PlaylistRepository = MemoryPlaylists()
    val library: LibraryRepository = MemoryLibrary()
    private val session = MemorySession()
    val navigationSession: NavigationSessionRepository = session
    val playbackSession: PlaybackSessionRepository = session
}

/** 内存实现直接用领域模型，和 SQLDelight 实现暴露同一种类型。 */
private class MemoryPlaylists : PlaylistRepository {
    private val playlists = linkedMapOf<String, MediaList.PlaylistMediaList>()

    override fun localPlaylists() = playlists.values.filter { it.source == TrackSource.LOCAL }
    override fun importedPlaylists() = playlists.values.filter { it.source != TrackSource.LOCAL }
    override fun playlist(id: String) = playlists[id]
    override fun tracks(playlistId: String) = playlists[playlistId]?.playlist?.tracks.orEmpty()

    override fun createLocal(name: String): MediaList.PlaylistMediaList {
        val now = Clock.System.now().toEpochMilliseconds()
        val id = "local-${now.toString(16)}-${playlists.size}"
        return playlistOf(id, name, TrackSource.LOCAL, emptyList()).also { playlists[id] = it }
    }

    override fun renameLocal(id: String, name: String) {
        playlists[id] = editable(id).withName(name)
    }

    override fun deleteLocal(id: String) {
        editable(id)
        playlists.remove(id)
    }

    override fun deletePlaylistRecord(id: String) { playlists.remove(id) }

    override fun addTrack(playlistId: String, track: Track) {
        val old = editable(playlistId)
        if (old.playlist.tracks.none { it.id == track.id }) {
            playlists[playlistId] = old.withTracks(old.playlist.tracks + track)
        }
    }

    override fun removeTrack(playlistId: String, trackId: String) {
        val old = editable(playlistId)
        playlists[playlistId] = old.withTracks(old.playlist.tracks.filterNot { it.id.toString() == trackId })
    }

    override fun moveTrack(playlistId: String, from: Int, to: Int) {
        val old = editable(playlistId)
        val tracks = old.playlist.tracks
        if (from !in tracks.indices || to !in tracks.indices) return
        val moved = tracks.toMutableList().apply { add(to, removeAt(from)) }
        playlists[playlistId] = old.withTracks(moved)
    }

    override fun importPlaylist(
        source: TrackSource,
        externalId: String,
        name: String,
        importedTracks: List<Track>,
    ): MediaList.PlaylistMediaList {
        require(source != TrackSource.LOCAL) { "local playlists are created locally" }
        val id = playlists.values.firstOrNull { it.source == source && it.id.id.endsWith(externalId) }?.id?.id
            ?: "${source.name.lowercase()}-$externalId"
        return playlistOf(id, name, source, importedTracks).also { playlists[id] = it }
    }

    private fun editable(id: String): MediaList.PlaylistMediaList {
        val value = playlists[id] ?: error("playlist not found: $id")
        check(value.source == TrackSource.LOCAL) { "imported playlist is read-only" }
        return value
    }

    private fun playlistOf(id: String, name: String, source: TrackSource, tracks: List<Track>) =
        MediaList.PlaylistMediaList(
            playlist = Playlist(
                tracks = tracks,
                name = name,
                id = id,
                creator = null,
                image = null,
                description = null,
                totalTracks = tracks.size,
            ),
            source = source,
            id = MediaListId(source, MediaListType.PLAYLIST, id),
        )
}

private fun MediaList.PlaylistMediaList.withName(name: String) = copy(
    playlist = playlist.copy(name = name),
)

private fun MediaList.PlaylistMediaList.withTracks(tracks: List<Track>) = copy(
    playlist = playlist.copy(tracks = tracks, totalTracks = tracks.size),
)

private class MemoryLibrary : LibraryRepository {
    private val recent = mutableListOf<Pair<Long, Track>>()
    private val searches = mutableListOf<Pair<Long, String>>()

    override fun recentTracks(limit: Int) =
        recent.sortedByDescending { it.first }.take(limit).map { it.second }

    override fun recordRecent(track: Track) {
        recent.removeAll { it.second.id == track.id }
        recent += Clock.System.now().toEpochMilliseconds() to track
    }

    override fun recentSearches(limit: Int) =
        searches.sortedByDescending { it.first }.take(limit).map { it.second }

    override fun recordSearch(query: String) {
        searches.removeAll { it.second == query }
        searches += Clock.System.now().toEpochMilliseconds() to query
    }
}

private class MemorySession : NavigationSessionRepository, PlaybackSessionRepository {
    private var lastTab = 0
    private var currentTrackId: String? = null
    private var queue = emptyList<Track>()

    override fun loadLastTab() = lastTab
    override fun load() = PlaybackSessionSnapshot(currentTrackId, queue.toList())
    override fun saveTab(lastTab: Int) { this.lastTab = lastTab }
    override fun savePlayback(queue: List<Track>, currentTrackId: String?) {
        this.queue = queue.toList()
        this.currentTrackId = currentTrackId
    }
}
