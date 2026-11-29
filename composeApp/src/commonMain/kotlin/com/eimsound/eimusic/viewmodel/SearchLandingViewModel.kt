package com.eimsound.eimusic.viewmodel

import com.eimsound.eimusic.Result
import com.eimsound.eimusic.music.Track
import com.eimsound.eimusic.search.SearchService
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn

data class SearchLandingState(
    val query: String = "",
    val results: List<Track> = emptyList(),
    val isSearching: Boolean = false,
    val error: String? = null,
)

/**
 * 搜索页的输入即时建议：输入 debounce 后自动查询，`flatMapLatest` 取消上一次请求，
 * 因此不需要请求令牌，也不可能把旧结果写回新查询。
 */
@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class SearchLandingViewModel(
    private val service: SearchService,
) : AppViewModel() {
    private val queryFlow = MutableStateFlow("")

    val state: StateFlow<SearchLandingState> = queryFlow
        .debounce(300)
        .distinctUntilChanged()
        .flatMapLatest { query ->
            if (query.isBlank()) {
                flowOf(SearchLandingState())
            } else {
                flow {
                    emit(SearchLandingState(query = query, isSearching = true))
                    emit(
                        when (val result = service.searchTracks(query)) {
                            is Result.Success -> SearchLandingState(query = query, results = result.data)
                            is Result.Error -> SearchLandingState(query = query, error = result.message)
                        }
                    )
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SearchLandingState())

    fun onQueryChange(query: String) {
        queryFlow.value = query
    }

    fun clear() {
        queryFlow.value = ""
    }

    /** 用户确认搜索（回车 / 点建议项）：记一条历史。 */
    fun confirmSearch(query: String) {
        service.recordSearch(query)
    }
}
