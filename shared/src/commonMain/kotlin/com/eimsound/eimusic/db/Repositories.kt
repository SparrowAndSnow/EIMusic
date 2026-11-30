package com.eimsound.eimusic.db

import com.eimsound.eimusic.music.MediaList
import com.eimsound.eimusic.music.Track as DomainTrack
import com.eimsound.eimusic.music.TrackSource

/** Persistence contracts used by shared stores; platform implementations may be transient. */
interface PlaylistRepository {
    fun localPlaylists(): List<MediaList.PlaylistMediaList>
    fun importedPlaylists(): List<MediaList.PlaylistMediaList>
    fun playlist(id: String): MediaList.PlaylistMediaList?
    fun tracks(playlistId: String): List<DomainTrack>
    fun createLocal(name: String): MediaList.PlaylistMediaList
    fun renameLocal(id: String, name: String)
    fun deleteLocal(id: String)
    fun deletePlaylistRecord(id: String)
    fun addTrack(playlistId: String, track: DomainTrack)
    fun removeTrack(playlistId: String, trackId: String)
    fun moveTrack(playlistId: String, from: Int, to: Int)
    fun importPlaylist(
        source: TrackSource,
        externalId: String,
        name: String,
        importedTracks: List<DomainTrack>,
    ): MediaList.PlaylistMediaList
}

interface LibraryRepository {
    fun recentTracks(limit: Int = 12): List<DomainTrack>
    fun recordRecent(track: DomainTrack)
    fun recentSearches(limit: Int = 8): List<String>
    fun recordSearch(query: String)
}

interface NavigationSessionRepository {
    fun loadLastTab(): Int
    fun saveTab(lastTab: Int)
}

interface PlaybackSessionRepository {
    fun load(): PlaybackSessionSnapshot
    fun savePlayback(queue: List<DomainTrack>, currentTrackId: String?)
}

/** 当前曲目与播放队列（领域模型，不含数据库行类型）。 */
data class PlaybackSessionSnapshot(
    val currentTrackId: String?,
    val queue: List<DomainTrack>,
)
