package com.eimsound.eimusic.viewmodel

import com.eimsound.eimusic.local.LocalService
import com.eimsound.eimusic.music.Track
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class LocalViewModel(
    private val service: LocalService,
) : AppViewModel() {
    val tracks: StateFlow<List<Track>> = service.state
        .map { it.tracks }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val localPaths: StateFlow<Set<String>> = service.state
        .map { it.paths }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())

    val isLoading: StateFlow<Boolean> = service.state
        .map { it.isLoading }
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    fun refreshTracks() = service.refresh()
    fun updateLocalPaths(paths: Set<String>) = service.setPaths(paths)
}
