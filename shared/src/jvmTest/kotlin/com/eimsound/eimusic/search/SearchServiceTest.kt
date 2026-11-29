package com.eimsound.eimusic.search

import com.eimsound.eimusic.Result
import com.eimsound.eimusic.db.DbTrack
import com.eimsound.eimusic.db.LibraryRepository
import com.eimsound.eimusic.factory.TrackRepositoryFactory
import com.eimsound.eimusic.music.*
import com.eimsound.eimusic.repository.TrackRepository
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals

class SearchServiceTest {
    @Test
    fun blankQueryDoesNotSearchOrRecordHistory() = runBlocking {
        val library = TestLibrary()
        val repository = TestTrackRepository()
        TrackRepositoryFactory.register(TrackSource.NETEASE, repository)
        val service = SearchService(TrackRepositoryFactory, library)

        assertEquals(Result.Success(emptyList()), service.searchTracks("  "))
        assertEquals(emptyList(), library.recorded)
        assertEquals(emptyList(), repository.queries)
    }

    @Test
    fun searchingDoesNotRecordHistory() = runBlocking {
        val library = TestLibrary()
        val service = SearchService(TrackRepositoryFactory, library)

        service.searchTracks("term1")

        assertEquals(emptyList(), library.recorded)
        assertEquals(emptyList(), service.recentSearches.value)
    }

    @Test
    fun recordedHistoryIsCaseInsensitiveDeduplicatedAndLimitedToEight() {
        val library = TestLibrary()
        val service = SearchService(TrackRepositoryFactory, library)

        for (index in 1..9) service.recordSearch("term$index")
        service.recordSearch("TERM5")

        assertEquals(listOf("TERM5", "term9", "term8", "term7", "term6", "term4", "term3", "term2"), service.recentSearches.value)
        assertEquals("TERM5", library.recorded.last())
    }

    private class TestLibrary : LibraryRepository {
        val recorded = mutableListOf<String>()
        override fun recentTracks(limit: Int): List<DbTrack> = emptyList()
        override fun recordRecent(track: DbTrack) = Unit
        override fun recentSearches(limit: Int): List<String> = emptyList()
        override fun recordSearch(query: String) { recorded += query }
    }

    private class TestTrackRepository : TrackRepository {
        val queries = mutableListOf<String>()
        override suspend fun universalMediaList(mediaListType: MediaListType, id: String): Result<MediaList> = error("unused")
        override suspend fun search(query: String, limit: Int): Result<List<Track>> {
            queries += query
            return Result.Success(emptyList())
        }
        override suspend fun track(id: String): Result<Track?> = error("unused")
        override suspend fun playlist(id: String): Result<Playlist?> = error("unused")
        override suspend fun album(id: String): Result<Album?> = error("unused")
    }
}
