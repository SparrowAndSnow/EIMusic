package com.eimsound.eimusic.db

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.eimsound.eimusic.music.Track
import com.eimsound.eimusic.music.TrackId
import com.eimsound.eimusic.music.TrackSource
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class DbPlaylistRepositoryTest {
    private fun repository(): DbPlaylistRepository {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        EIMusicDatabase.Schema.create(driver)
        return DbPlaylistRepository(EIMusicDatabase(driver))
    }

    private fun track(id: String, source: TrackSource = TrackSource.NETEASE) = Track(
        album = null,
        artists = emptyList(),
        duration = null,
        id = TrackId(source, id.substringAfter(':')),
        name = "title-$id",
        uri = null,
        source = source,
    )

    @Test
    fun localPlaylistCrudKeepsOrder() {
        val repo = repository()
        val playlist = repo.createLocal("Mix")
        val playlistId = playlist.id.id

        repo.addTrack(playlistId, track("netease:1"))
        repo.addTrack(playlistId, track("netease:2"))
        repo.addTrack(playlistId, track("netease:3"))
        assertEquals(
            listOf("title-netease:1", "title-netease:2", "title-netease:3"),
            repo.tracks(playlistId).map { it.name },
        )

        repo.moveTrack(playlistId, 2, 0)
        assertEquals(
            listOf("title-netease:3", "title-netease:1", "title-netease:2"),
            repo.tracks(playlistId).map { it.name },
        )

        val second = repo.tracks(playlistId).first { it.name == "title-netease:1" }
        repo.removeTrack(playlistId, second.id.toString())
        assertEquals(
            listOf("title-netease:3", "title-netease:2"),
            repo.tracks(playlistId).map { it.name },
        )
    }

    @Test
    fun importedPlaylistIsReadOnlyAndSyncReplacesTracks() {
        val repo = repository()
        val imported = repo.importPlaylist(
            source = TrackSource.NETEASE,
            externalId = "42",
            name = "Imported",
            importedTracks = listOf(track("netease:1"), track("netease:2")),
        )
        val importedId = imported.id.id
        assertFailsWith<IllegalStateException> { repo.addTrack(importedId, track("netease:3")) }

        repo.importPlaylist(TrackSource.NETEASE, "42", "Imported v2", listOf(track("netease:3")))
        assertEquals(listOf("title-netease:3"), repo.tracks(importedId).map { it.name })
        assertEquals("Imported v2", repo.playlist(importedId)?.playlist?.name)
    }

    @Test
    fun localPlaylistCanMixSources() {
        val repo = repository()
        val playlist = repo.createLocal("Mixed")
        val playlistId = playlist.id.id
        repo.addTrack(playlistId, track("netease:1", TrackSource.NETEASE))
        repo.addTrack(playlistId, track("spotify:abc", TrackSource.SPOTIFY))
        repo.addTrack(playlistId, track("local:x", TrackSource.LOCAL))
        assertEquals(3, repo.tracks(playlistId).size)
        assertEquals(TrackSource.SPOTIFY, repo.tracks(playlistId)[1].source)
    }
}
