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
        repo.saveTab(3)
        repo.savePlayback(queue, queue.last().id.toString())

        val session = repo.load()
        assertEquals(3, session.lastTab)
        assertEquals(queue.last().id.toString(), session.currentTrackId)
        assertEquals(listOf("one", "two"), session.queue.map { it.name })
    }

    @Test
    fun savingTabKeepsCurrentTrack() {
        val repo = repository()
        val single = track("netease:1", "one")
        repo.savePlayback(listOf(single), single.id.toString())
        repo.saveTab(4)
        assertEquals(single.id.toString(), repo.load().currentTrackId)
        assertEquals(4, repo.load().lastTab)
    }
}
