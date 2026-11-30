package com.eimsound.eimusic.db

import com.eimsound.eimusic.music.Track as DomainTrack
import com.eimsound.eimusic.music.TrackSource

data class DbSession(
    val lastTab: Int,
    val currentTrackId: String?,
    val queue: List<DbTrack>,
)

class DbSessionRepository(
    private val db: EIMusicDatabase,
) : NavigationSessionRepository, PlaybackSessionRepository {
    private val session get() = db.sessionQueries
    private val tracks get() = db.trackQueries

    override fun loadLastTab(): Int = session.selectLastTab().executeAsOneOrNull()?.toInt() ?: 0

    override fun load(): PlaybackSessionSnapshot {
        val row = session.selectSession().executeAsOneOrNull()
        return PlaybackSessionSnapshot(
            currentTrackId = row?.current_track_id,
            queue = session.selectQueue().executeAsList().map { toTrack(it).toDomain() },
        )
    }

    override fun saveTab(lastTab: Int) {
        val currentTrackId = session.selectSession().executeAsOneOrNull()?.current_track_id
        session.upsertSession(lastTab.toLong(), currentTrackId)
    }

    override fun savePlayback(queue: List<DomainTrack>, currentTrackId: String?) {
        val dbQueue = queue.map { it.toDbTrack() }
        val existingTab = session.selectSession().executeAsOneOrNull()?.last_tab?.toInt() ?: 0
        db.transaction {
            dbQueue.forEach { track ->
                tracks.upsertTrack(
                    id = track.id,
                    source = track.source.name,
                    external_id = track.externalId,
                    title = track.title,
                    artist = track.artist,
                    album = track.album,
                    duration = track.duration,
                    uri = track.uri,
                    art_url = track.artUrl,
                )
            }
            session.upsertSession(existingTab.toLong(), currentTrackId)
            session.deleteQueueItems()
            dbQueue.forEachIndexed { index, track ->
                session.insertQueueItem(index.toLong(), track.id)
            }
        }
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
