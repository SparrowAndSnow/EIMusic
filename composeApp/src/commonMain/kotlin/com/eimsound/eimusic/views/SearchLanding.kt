package com.eimsound.eimusic.views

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
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.foundation.clickable
import androidx.compose.material3.DockedSearchBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.SearchBar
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
import com.eimsound.eimusic.playback.PlaybackStore
import com.eimsound.eimusic.search.SearchFilter
import com.eimsound.eimusic.search.SearchStore
import com.eimsound.eimusic.views.components.home.RecentTracksRow
import eimusic.composeapp.generated.resources.Res
import eimusic.composeapp.generated.resources.close_24px
import eimusic.composeapp.generated.resources.arrow_back_24px
import eimusic.composeapp.generated.resources.action_back
import eimusic.composeapp.generated.resources.search_24px
import eimusic.composeapp.generated.resources.search_clear
import eimusic.composeapp.generated.resources.search_filter_albums
import eimusic.composeapp.generated.resources.search_filter_all
import eimusic.composeapp.generated.resources.search_filter_artists
import eimusic.composeapp.generated.resources.search_filter_playlists
import eimusic.composeapp.generated.resources.search_filter_tracks
import eimusic.composeapp.generated.resources.search_no_recent
import eimusic.composeapp.generated.resources.search_placeholder
import eimusic.composeapp.generated.resources.search_recent
import eimusic.composeapp.generated.resources.search_recommended
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SearchLanding(
    onSearch: (String, SearchFilter) -> Unit,
) {
    val searchStore = koinInject<SearchStore>()
    val playbackStore = koinInject<PlaybackStore>()
    val state by searchStore.state.collectAsState()
    val recentTracks by playbackStore.recentTracks.collectAsState()
    val playerState by playbackStore.state.collectAsState()
    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf(SearchFilter.All) }
    var expanded by rememberSaveable { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        SearchBar(
            query = query,
            expanded = expanded,
            recentSearches = state.recentSearches,
            onQueryChange = {
                query = it
                searchStore.updateQuery(it)
            },
            onExpandedChange = { expanded = it },
            onClear = {
                query = ""
                searchStore.updateQuery("")
            },
            onSearch = {
                if (query.isNotBlank()) {
                    focusManager.clearFocus()
                    expanded = false
                    onSearch(query, filter)
                }
            },
            onRecentSearch = { recent ->
                query = recent
                searchStore.updateQuery(recent)
                focusManager.clearFocus()
                expanded = false
                onSearch(recent, filter)
            },
            modifier = Modifier.fillMaxWidth(),
        )
        // md3ex 的连体分段按钮：单选筛选
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            SearchFilter.entries.forEachIndexed { index, entry ->
                SegmentedButton(
                    selected = filter == entry,
                    onClick = { filter = entry },
                    shape = SegmentedButtonDefaults.itemShape(
                        index = index,
                        count = SearchFilter.entries.size,
                    ),
                    label = { Text(searchFilterLabel(entry), maxLines = 1) },
                )
            }
        }

        if (recentTracks.isNotEmpty()) {
            Text(
                text = stringResource(Res.string.search_recommended),
                style = MaterialTheme.typography.titleMedium,
            )
            RecentTracksRow(
                tracks = recentTracks,
                currentTrackId = playerState.current?.id,
                onPlay = { track -> playbackStore.playTrackFromList(recentTracks, track) },
            )
        }

        Text(
            text = stringResource(Res.string.search_recent),
            style = MaterialTheme.typography.titleMedium,
        )
        if (state.recentSearches.isEmpty()) {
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
                state.recentSearches.forEach { recent ->
                    AssistChip(
                        onClick = {
                            query = recent
                            searchStore.updateQuery(recent)
                            onSearch(recent, filter)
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

@Composable
private fun searchFilterLabel(filter: SearchFilter): String = stringResource(
    when (filter) {
        SearchFilter.All -> Res.string.search_filter_all
        SearchFilter.Tracks -> Res.string.search_filter_tracks
        SearchFilter.Albums -> Res.string.search_filter_albums
        SearchFilter.Artists -> Res.string.search_filter_artists
        SearchFilter.Playlists -> Res.string.search_filter_playlists
    }
)
