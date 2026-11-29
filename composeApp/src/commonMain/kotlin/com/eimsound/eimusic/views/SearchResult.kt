package com.eimsound.eimusic.views

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.eimsound.eimusic.components.LoadingStateView
import com.eimsound.eimusic.components.MessageStateView
import com.eimsound.eimusic.viewmodel.SearchResultViewModel
import com.eimsound.eimusic.search.SearchFilter
import com.eimsound.eimusic.views.components.LibraryPane
import eimusic.composeapp.generated.resources.Res
import eimusic.composeapp.generated.resources.error_text
import eimusic.composeapp.generated.resources.loading_text
import eimusic.composeapp.generated.resources.search_results_for
import eimusic.composeapp.generated.resources.search_results_title
import org.jetbrains.compose.resources.stringResource

@Composable
fun SearchResultView(
    query: String,
    searchResultViewModel: SearchResultViewModel,
    filter: SearchFilter = SearchFilter.All,
) {
    val state by searchResultViewModel.state.collectAsState()
    LaunchedEffect(query) {
        searchResultViewModel.search(query)
    }
    val error = state.error
    when {
        state.query != query || state.loading -> LoadingStateView(stringResource(Res.string.loading_text))
        error != null -> MessageStateView(stringResource(Res.string.error_text), error)
        else -> {
            val tracks = when (filter) {
                SearchFilter.All, SearchFilter.Tracks -> state.tracks
                SearchFilter.Albums -> state.tracks.filter {
                    it.album?.name?.contains(query, ignoreCase = true) == true
                }
                SearchFilter.Artists -> state.tracks.filter { track ->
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
