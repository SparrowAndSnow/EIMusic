package com.eimsound.eimusic.viewmodel

import com.eimsound.eimusic.Result
import com.eimsound.eimusic.music.Track
import com.eimsound.eimusic.search.SearchService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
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
                _state.update { it.copy(recentSearches = history) }
            }
        }
    }

    fun updateQuery(query: String) {
        // 输入变化立即作废在飞请求并清空结果
        searchJob?.cancel()
        searchJob = null
        _state.update {
            it.copy(query = query, results = emptyList(), isLoading = false, error = null)
        }
    }

    /**
     * 新搜索会先 `cancelAndJoin` 上一次请求，等它真正退出后再启动；
     * 这样旧协程不可能再写状态，不需要额外请求令牌。
     */
    fun submitSearch() {
        val previous = searchJob
        searchJob = scope.launch {
            previous?.cancelAndJoin()
            val query = _state.value.query
            if (query.isBlank()) {
                _state.update { it.copy(results = emptyList(), isLoading = false, error = null) }
                return@launch
            }
            service.recordSearch(query)
            _state.update { it.copy(isLoading = true, results = emptyList(), error = null) }
            val outcome = try {
                service.searchTracks(query)
            } catch (cancelled: CancellationException) {
                throw cancelled
            }
            currentCoroutineContext().ensureActive()
            _state.update { current ->
                if (current.query != query) {
                    current
                } else {
                    when (outcome) {
                        is Result.Success -> current.copy(results = outcome.data, isLoading = false)
                        is Result.Error -> current.copy(
                            results = emptyList(),
                            isLoading = false,
                            error = outcome.message,
                        )
                    }
                }
            }
        }
    }

    fun reset() {
        searchJob?.cancel()
        searchJob = null
        _state.update {
            SearchUiState(recentSearches = service.recentSearches.value)
        }
    }

    fun release() {
        searchJob?.cancel()
        searchJob = null
        scope.cancel()
    }
}
