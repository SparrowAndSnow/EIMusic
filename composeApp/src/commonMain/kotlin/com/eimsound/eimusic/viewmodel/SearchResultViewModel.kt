package com.eimsound.eimusic.viewmodel

import com.eimsound.eimusic.music.Track
import com.eimsound.eimusic.Result
import com.eimsound.eimusic.search.SearchStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SearchResultState(
    val tracks: List<Track> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null,
)

class SearchResultViewModel(
    private val store: SearchStore,
) : AppViewModel() {
    private val _state = MutableStateFlow(SearchResultState())
    val state: StateFlow<SearchResultState> = _state.asStateFlow()
    private var requestedQuery: String? = null
    private var searchJob: Job? = null

    fun search(keyword: String) {
        if (requestedQuery == keyword) return
        requestedQuery = keyword
        searchJob?.cancel()

        if (keyword.isBlank()) {
            _state.update { SearchResultState() }
            return
        }

        _state.update { it.copy(loading = true, error = null) }
        searchJob = viewModelScope.launch {
            try {
                val result = store.searchTracks(keyword)
                currentCoroutineContext().ensureActive()
                when (result) {
                    is Result.Success -> _state.update {
                        it.copy(tracks = result.data, loading = false, error = null)
                    }
                    is Result.Error -> _state.update {
                        it.copy(loading = false, error = result.message)
                    }
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Throwable) {
                _state.update { it.copy(loading = false, error = "Exception: ${error.message}") }
            }
        }
    }

    override fun onCleared() {
        searchJob?.cancel()
        searchJob = null
        super.onCleared()
    }

    /** Used by non-Android composition-owned instances. Android is cleared by its entry owner. */
    fun releaseFromRoute() = onCleared()
}
