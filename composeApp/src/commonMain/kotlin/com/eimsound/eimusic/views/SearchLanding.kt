package com.eimsound.eimusic.views

import com.eimsound.eimusic.layout.PageHorizontalPadding
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.foundation.clickable
import androidx.compose.material3.DockedSearchBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.SearchBar
import com.eimsound.eimusic.components.TrackImage
import com.eimsound.eimusic.viewmodel.SearchLandingViewModel
import com.eimsound.eimusic.viewmodel.SearchLandingState
import com.eimsound.eimusic.music.Track
import eimusic.composeapp.generated.resources.loading_text
import eimusic.composeapp.generated.resources.error_text
import eimusic.composeapp.generated.resources.search_no_results
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.eimsound.eimusic.playback.PlaybackService
import com.eimsound.eimusic.search.SearchFilter
import com.eimsound.eimusic.search.SearchService
import com.eimsound.eimusic.views.components.home.RecentTracksRow
import eimusic.composeapp.generated.resources.Res
import eimusic.composeapp.generated.resources.close_24px
import eimusic.composeapp.generated.resources.arrow_back_24px
import eimusic.composeapp.generated.resources.action_back
import eimusic.composeapp.generated.resources.search_24px
import eimusic.composeapp.generated.resources.search_clear
import eimusic.composeapp.generated.resources.search_no_recent
import eimusic.composeapp.generated.resources.search_placeholder
import eimusic.composeapp.generated.resources.search_recent
import eimusic.composeapp.generated.resources.search_recommended
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SearchLanding(
    onSearch: (String, SearchFilter) -> Unit,
) {
    val searchService = koinInject<SearchService>()
    val searchViewModel = koinViewModel<SearchLandingViewModel>()
    val suggestionState by searchViewModel.state.collectAsState()
    val playbackService = koinInject<PlaybackService>()
    val recentSearches by searchService.recentSearches.collectAsState()
    val recentTracks by playbackService.recentTracks.collectAsState()
    val playerState by playbackService.state.collectAsState()
    var query by rememberSaveable { mutableStateOf("") }
    var expanded by rememberSaveable { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = PageHorizontalPadding, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        SearchBar(
            query = query,
            expanded = expanded,
            recentSearches = recentSearches,
            onQueryChange = {
                query = it
                searchViewModel.onQueryChange(it)
            },
            onExpandedChange = { expanded = it },
            onClear = {
                query = ""
                searchViewModel.clear()
            },
            onSearch = {
                if (query.isNotBlank()) {
                    searchViewModel.confirmSearch(query)
                    focusManager.clearFocus()
                    expanded = false
                    onSearch(query, SearchFilter.All)
                }
            },
            onRecentSearch = { recent ->
                query = recent
                searchViewModel.onQueryChange(recent)
                searchViewModel.confirmSearch(recent)
                focusManager.clearFocus()
                expanded = false
                onSearch(recent, SearchFilter.All)
            },
            suggestions = suggestionState,
            onPlaySuggestion = { track ->
                searchViewModel.confirmSearch(query)
                playbackService.playTrackFromList(suggestionState.results, track)
            },
            modifier = Modifier.fillMaxWidth(),
        )
        if (recentTracks.isNotEmpty()) {
            Text(
                text = stringResource(Res.string.search_recommended),
                style = MaterialTheme.typography.titleMedium,
            )
            RecentTracksRow(
                tracks = recentTracks,
                currentTrackId = playerState.current?.id,
                onPlay = { track -> playbackService.playTrackFromList(recentTracks, track) },
            )
        }

        Text(
            text = stringResource(Res.string.search_recent),
            style = MaterialTheme.typography.titleMedium,
        )
        if (recentSearches.isEmpty()) {
            Text(
                text = stringResource(Res.string.search_no_recent),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                recentSearches.forEach { recent ->
                    AssistChip(
                        onClick = {
                            query = recent
                            onSearch(recent, SearchFilter.All)
                        },
                        label = { Text(recent) },
                        leadingIcon = {
                            Icon(
                                painter = painterResource(Res.drawable.search_24px),
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                        },
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SearchBar(
    query: String,
    expanded: Boolean,
    recentSearches: List<String>,
    onQueryChange: (String) -> Unit,
    onExpandedChange: (Boolean) -> Unit,
    onClear: () -> Unit,
    onSearch: () -> Unit,
    onRecentSearch: (String) -> Unit,
    suggestions: SearchLandingState,
    onPlaySuggestion: (Track) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    DockedSearchBar(
        modifier = modifier,
        colors = SearchBarDefaults.colors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            dividerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            inputFieldColors = SearchBarDefaults.inputFieldColors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
            ),
        ),
        inputField = {
            SearchBarDefaults.InputField(
                query = query,
                onQueryChange = onQueryChange,
                onSearch = { onSearch() },
                expanded = expanded,
                onExpandedChange = onExpandedChange,
                placeholder = { Text(stringResource(Res.string.search_placeholder)) },
                leadingIcon = {
                    if (expanded) {
                        Icon(
                            painter = painterResource(Res.drawable.arrow_back_24px),
                            contentDescription = stringResource(Res.string.action_back),
                            modifier = Modifier.clickable {
                                onExpandedChange(false)
                                onClear()
                            },
                        )
                    } else {
                        Icon(
                            painter = painterResource(Res.drawable.search_24px),
                            contentDescription = null,
                        )
                    }
                },
                trailingIcon = {
                    if (query.isNotBlank()) {
                        IconButton(onClick = onClear) {
                            Icon(
                                painter = painterResource(Res.drawable.close_24px),
                                contentDescription = stringResource(Res.string.search_clear),
                            )
                        }
                    }
                },
            )
        },
        expanded = expanded,
        onExpandedChange = onExpandedChange,
        content = {
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
                // 有输入时展示即时结果，空输入回到最近搜索
                if (query.isNotBlank()) {
                    when {
                        suggestions.isSearching -> Text(
                            text = stringResource(Res.string.loading_text),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp),
                        )
                        suggestions.error != null -> Text(
                            text = stringResource(Res.string.error_text, suggestions.error),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp),
                        )
                        suggestions.results.isEmpty() -> Text(
                            text = stringResource(Res.string.search_no_results),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp),
                        )
                        else -> suggestions.results.forEach { track ->
                            ListItem(
                                colors = ListItemDefaults.colors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                ),
                                headlineContent = { Text(track.name.orEmpty()) },
                                supportingContent = {
                                    Text(track.artists.joinToString(", ") { it.name.orEmpty() })
                                },
                                leadingContent = {
                                    TrackImage(
                                        modifier = Modifier.size(40.dp),
                                        image = track.album?.image,
                                    )
                                },
                                modifier = Modifier.clickable { onPlaySuggestion(track) },
                            )
                        }
                    }
                    return@Column
                }
                Text(
                    text = stringResource(Res.string.search_recent),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp),
                )
                if (recentSearches.isEmpty()) {
                    Text(
                        text = stringResource(Res.string.search_no_recent),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp),
                    )
                } else {
                    recentSearches.forEach { recent ->
                        ListItem(
                            colors = ListItemDefaults.colors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            ),
                            headlineContent = { Text(recent) },
                            leadingContent = {
                                Icon(
                                    painter = painterResource(Res.drawable.search_24px),
                                    contentDescription = null,
                                )
                            },
                            modifier = Modifier.clickable { onRecentSearch(recent) },
                        )
                    }
                }
            }
        },
    )
}
