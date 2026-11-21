package com.eimsound.eimusic.views

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.DisposableEffect
import com.eimsound.eimusic.components.LoadingStateView
import com.eimsound.eimusic.viewmodel.SearchResultViewModel
import com.eimsound.eimusic.views.components.LibraryPane

@Composable
fun SearchResultView(
    query: String,
    searchResultViewModel: SearchResultViewModel,
    onViewModelDisposed: (SearchResultViewModel) -> Unit = { it.releaseFromRoute() },
) {
    DisposableEffect(searchResultViewModel) {
        onDispose { onViewModelDisposed(searchResultViewModel) }
    }
    val state = searchResultViewModel.state.collectAsState()
    LaunchedEffect(query){
        searchResultViewModel.search(query)
    }
    when(state.value.loading){
        true -> LoadingStateView("Loading...")
        false -> LibraryPane(
            title = "SearchResult Collection",
            subtitle = "SearchResult for \"$query\"",
            tracks = state.value.tracks,
        )
    }
}
