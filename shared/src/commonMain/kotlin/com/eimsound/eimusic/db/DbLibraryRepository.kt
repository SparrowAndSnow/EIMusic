package com.eimsound.eimusic.db

import com.eimsound.eimusic.music.Track as DomainTrack
import com.eimsound.eimusic.music.TrackSource
import kotlin.time.Clock

class DbLibraryRepository(
    private val db: EIMusicDatabase,
) : LibraryRepository {
    private val recent get() = db.recentQueries
    private val tracks get() = db.trackQueries

    override fun recentTracks(limit: Int): List<DomainTrack> =
        recent.selectRecent(limit.toLong()).executeAsList().map { toTrack(it).toDomain() }

    override fun recordRecent(track: DomainTrack) {
        val row = track.toDbTrack()
        db.transaction {
            tracks.upsertTrack(
                id = row.id,
                source = row.source.name,
                external_id = row.externalId,
                title = row.title,
                artist = row.artist,
                album = row.album,
                duration = row.duration,
                uri = row.uri,
                art_url = row.artUrl,
            )
            recent.upsertRecent(row.id, Clock.System.now().toEpochMilliseconds())
        }
    }

    override fun recentSearches(limit: Int): List<String> =
        recent.selectSearches(limit.toLong()).executeAsList()

    override fun recordSearch(query: String) {
        recent.upsertSearch(query, Clock.System.now().toEpochMilliseconds())
    }

    private fun toTrack(row: Track): DbTrack = DbTrack(
        id = row.id,
        source = runCatching { TrackSource.valueOf(row.source) }.getOrDefault(TrackSource.UNKNOWN),
        externalId = row.external_id,
        title = row.title,
        artist = row.artist,
        album = row.album,
        duration = row.duration,
        uri = row.uri,
        artUrl = row.art_url,
    )
}
