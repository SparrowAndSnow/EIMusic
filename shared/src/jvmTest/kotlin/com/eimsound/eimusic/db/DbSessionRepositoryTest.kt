package com.eimsound.eimusic.db

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.eimsound.eimusic.music.Track
import com.eimsound.eimusic.music.TrackId
import com.eimsound.eimusic.music.TrackSource
import kotlin.test.Test
import kotlin.test.assertEquals

class DbSessionRepositoryTest {
    private fun repository(): DbSessionRepository {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        EIMusicDatabase.Schema.create(driver)
        return DbSessionRepository(EIMusicDatabase(driver))
    }

    private fun track(id: String, title: String) = Track(
        album = null,
        artists = emptyList(),
        duration = null,
        id = TrackId(TrackSource.NETEASE, id.substringAfter(':')),
        name = title,
        uri = null,
        source = TrackSource.NETEASE,
    )

    @Test
    fun savesAndRestoresQueueAndCurrent() {
        val repo = repository()
        val queue = listOf(track("netease:1", "one"), track("netease:2", "two"))
        val navigation: NavigationSessionRepository = repo
        val playback: PlaybackSessionRepository = repo
        navigation.saveTab(3)
        playback.savePlayback(queue, queue.last().id.toString())

        assertEquals(3, navigation.loadLastTab())
        val savedPlayback = playback.load()
        assertEquals(queue.last().id.toString(), savedPlayback.currentTrackId)
        assertEquals(listOf("one", "two"), savedPlayback.queue.map { it.name })
    }

    @Test
    fun savingTabKeepsCurrentTrack() {
        val repo = repository()
        val single = track("netease:1", "one")
        repo.savePlayback(listOf(single), single.id.toString())
        val navigation: NavigationSessionRepository = repo
        val playback: PlaybackSessionRepository = repo
        navigation.saveTab(4)
        assertEquals(single.id.toString(), playback.load().currentTrackId)
        assertEquals(4, navigation.loadLastTab())
    }

    @Test
    fun existingSessionDataRemainsReadableAndSavingPlaybackKeepsTab() {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        EIMusicDatabase.Schema.create(driver)
        val database = EIMusicDatabase(driver)
        val saved = track("netease:legacy", "legacy")
        val dbTrack = saved.toDbTrack()
        database.trackQueries.upsertTrack(
            id = dbTrack.id,
            source = dbTrack.source.name,
            external_id = dbTrack.externalId,
            title = dbTrack.title,
            artist = dbTrack.artist,
            album = dbTrack.album,
            duration = dbTrack.duration,
            uri = dbTrack.uri,
            art_url = dbTrack.artUrl,
        )
        driver.execute(null, "INSERT INTO session(id, last_tab, current_track_id) VALUES (1, 2, ?)", 1) {
            bindString(0, saved.id.toString())
        }
        database.sessionQueries.insertQueueItem(0, saved.id.toString())

        val repo = DbSessionRepository(database)
        val navigation: NavigationSessionRepository = repo
        val playback: PlaybackSessionRepository = repo
        assertEquals(2, navigation.loadLastTab())
        assertEquals(saved.id.toString(), playback.load().currentTrackId)
        assertEquals(listOf("legacy"), playback.load().queue.map { it.name })

        val replacement = track("netease:replacement", "replacement")
        playback.savePlayback(listOf(replacement), replacement.id.toString())

        assertEquals(2, navigation.loadLastTab())
        assertEquals(replacement.id.toString(), playback.load().currentTrackId)
        assertEquals(listOf("replacement"), playback.load().queue.map { it.name })
    }

    @Test
    fun navigationLoadDefaultsWithoutSessionRow() {
        val repo = repository()
        assertEquals(0, (repo as NavigationSessionRepository).loadLastTab())
    }
}
