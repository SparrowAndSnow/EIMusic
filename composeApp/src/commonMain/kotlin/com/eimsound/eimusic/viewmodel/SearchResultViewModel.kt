package com.eimsound.eimusic.viewmodel

import com.eimsound.eimusic.music.Track
import com.eimsound.eimusic.Result
import com.eimsound.eimusic.search.SearchService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SearchResultState(
    val query: String? = null,
    val tracks: List<Track> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null,
)

class SearchResultViewModel(
    private val service: SearchService,
) : AppViewModel() {
    private val _state = MutableStateFlow(SearchResultState())
    val state: StateFlow<SearchResultState> = _state.asStateFlow()
    private var searchJob: Job? = null

    fun search(keyword: String) {
        val current = _state.value
        if (current.query == keyword && current.error == null) return
        searchJob?.cancel()

        _state.value = SearchResultState(query = keyword, loading = keyword.isNotBlank())
        if (keyword.isBlank()) return
        service.recordSearch(keyword)

        searchJob = viewModelScope.launch {
            val completed = try {
                when (val result = service.searchTracks(keyword)) {
                    is Result.Success -> SearchResultState(query = keyword, tracks = result.data)
                    is Result.Error -> SearchResultState(query = keyword, error = result.message)
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Throwable) {
                SearchResultState(query = keyword, error = "Exception: ${error.message}")
            }
            currentCoroutineContext().ensureActive()
            _state.value = completed
        }
    }

    override fun onCleared() {
        searchJob?.cancel()
        searchJob = null
        super.onCleared()
    }
}
