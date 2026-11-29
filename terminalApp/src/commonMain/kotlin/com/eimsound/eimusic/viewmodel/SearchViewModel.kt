package com.eimsound.eimusic.viewmodel

import com.eimsound.eimusic.Result
import com.eimsound.eimusic.music.Track
import com.eimsound.eimusic.search.SearchService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SearchUiState(
    val query: String = "",
    val results: List<Track> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val recentSearches: List<String> = emptyList(),
)

class SearchViewModel(
    private val service: SearchService,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val _state = MutableStateFlow(SearchUiState(recentSearches = service.recentSearches.value))
    val state: StateFlow<SearchUiState> = _state.asStateFlow()
    private var searchJob: Job? = null

    init {
        scope.launch {
            service.recentSearches.collect { history ->
                _state.value = _state.value.copy(recentSearches = history)
            }
        }
    }

    fun updateQuery(query: String) {
        searchJob?.cancel()
        searchJob = null
        _state.value = _state.value.copy(query = query, results = emptyList(), isLoading = false, error = null)
    }

    fun submitSearch() {
        val query = _state.value.query
        searchJob?.cancel()
        if (query.isBlank()) {
            _state.value = _state.value.copy(results = emptyList(), isLoading = false, error = null)
            searchJob = null
            return
        }
        _state.value = _state.value.copy(isLoading = true, results = emptyList(), error = null)
        val job = scope.launch(start = CoroutineStart.LAZY) {
            val completed = try {
                when (val result = service.searchTracks(query)) {
                    is Result.Success -> SearchUiState(query = query, results = result.data, recentSearches = service.recentSearches.value)
                    is Result.Error -> SearchUiState(query = query, error = result.message, recentSearches = service.recentSearches.value)
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            }
            currentCoroutineContext().ensureActive()
            if (searchJob === currentCoroutineContext()[Job]) {
                _state.value = completed.copy(query = _state.value.query)
            }
        }
        searchJob = job
        job.start()
    }

    fun reset() {
        searchJob?.cancel()
        searchJob = null
        _state.value = SearchUiState(recentSearches = service.recentSearches.value)
    }

    fun release() {
        searchJob?.cancel()
        searchJob = null
        scope.cancel()
    }
}
