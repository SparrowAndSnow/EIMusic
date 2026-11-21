package com.eimsound.eimusic.views

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.DisposableEffect
import com.eimsound.eimusic.components.LoadingStateView
import com.eimsound.eimusic.viewmodel.SearchResultViewModel
import com.eimsound.eimusic.search.SearchFilter
import com.eimsound.eimusic.views.components.LibraryPane
import eimusic.composeapp.generated.resources.Res
import eimusic.composeapp.generated.resources.search_results_for
import eimusic.composeapp.generated.resources.search_results_title
import org.jetbrains.compose.resources.stringResource

@Composable
fun SearchResultView(
    query: String,
    searchResultViewModel: SearchResultViewModel,
    filter: SearchFilter = SearchFilter.All,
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
        false -> {
            val tracks = when (filter) {
                SearchFilter.All, SearchFilter.Tracks -> state.value.tracks
                SearchFilter.Albums -> state.value.tracks.filter {
                    it.album?.name?.contains(query, ignoreCase = true) == true
                }
                SearchFilter.Artists -> state.value.tracks.filter { track ->
                    track.artists.any { it.name?.contains(query, ignoreCase = true) == true }
                }
                SearchFilter.Playlists -> emptyList()
            }
            LibraryPane(
                title = stringResource(Res.string.search_results_title),
                subtitle = stringResource(Res.string.search_results_for, query),
                tracks = tracks,
            )
        }
    }
}
