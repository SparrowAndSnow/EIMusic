package com.eimsound.eimusic.search

import com.eimsound.eimusic.Result
import com.eimsound.eimusic.db.LibraryRepository
import com.eimsound.eimusic.factory.TrackRepositoryFactory
import com.eimsound.eimusic.music.Track
import com.eimsound.eimusic.music.TrackSource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Shared search operation and recent-search history, independent of UI state. */
class SearchService(
    private val trackRepositoryFactory: TrackRepositoryFactory,
    private val library: LibraryRepository,
) {
    private val _recentSearches = MutableStateFlow(library.recentSearches())
    val recentSearches: StateFlow<List<String>> = _recentSearches.asStateFlow()

    suspend fun searchTracks(query: String): Result<List<Track>> {
        if (query.isBlank()) return Result.Success(emptyList())
        recordRecentSearch(query)
        return try {
            val repository = trackRepositoryFactory.get(TrackSource.NETEASE)
            repository.search(query).also {
                // Some repository implementations absorb cancellation and return normally.
                currentCoroutineContext().ensureActive()
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Throwable) {
            Result.Error("Exception: ${error.message}")
        }
    }

    private fun recordRecentSearch(query: String) {
        val recent = (listOf(query) + _recentSearches.value.filterNot {
            it.equals(query, ignoreCase = true)
        }).take(8)
        _recentSearches.value = recent
        runCatching { library.recordSearch(query) }
    }
}
