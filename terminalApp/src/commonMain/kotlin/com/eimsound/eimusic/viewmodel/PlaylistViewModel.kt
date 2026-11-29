package com.eimsound.eimusic.viewmodel

import com.eimsound.eimusic.Result
import com.eimsound.eimusic.music.MediaList
import com.eimsound.eimusic.music.Track
import com.eimsound.eimusic.playlist.PlaylistService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel

data class PlaylistUiState(
    val playlists: List<MediaList> = emptyList(),
    val tracks: List<Track> = emptyList(),
    val selectedPlaylist: MediaList? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val addUrlInput: String = "",
    val isAddingPlaylist: Boolean = false,
)

/** terminalApp 的薄壳：歌单逻辑在 shared PlaylistService。 */
class PlaylistViewModel(
    private val service: PlaylistService,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val _state = MutableStateFlow(PlaylistUiState())
    val state: StateFlow<PlaylistUiState> = _state.asStateFlow()

    private var selectionGeneration = 0L

    init {
        scope.launch {
            service.state.collect { shared ->
                _state.update {
                    it.copy(
                        playlists = shared.playlists,
                        isLoading = shared.isLoading,
                        error = shared.error,
                    )
                }
            }
        }
    }

    fun load() = service.load()
    fun addPlaylist(url: String) = service.addPlaylist(url)
    fun createLocalPlaylist(name: String) = service.createLocalPlaylist(name)
    fun removePlaylist(mediaList: MediaList) {
        service.removePlaylist(mediaList)
        if (_state.value.selectedPlaylist?.id == mediaList.id) {
            selectionGeneration++
            _state.update { it.copy(selectedPlaylist = null, tracks = emptyList()) }
        }
    }

    /** 选中与曲目列表由终端自己持有；共享层只提供数据。 */
    fun selectPlaylist(mediaList: MediaList) {
        val generation = ++selectionGeneration
        _state.update { it.copy(selectedPlaylist = mediaList, tracks = emptyList(), isLoading = true) }
        scope.launch {
            val result = service.loadPlaylistTracks(mediaList)
            if (generation != selectionGeneration) return@launch
            when (result) {
                is Result.Success -> _state.update { it.copy(tracks = result.data, isLoading = false) }
                is Result.Error -> _state.update { it.copy(error = result.message, isLoading = false) }
            }
        }
    }

    fun refreshPlaylist() {
        val selection = _state.value.selectedPlaylist ?: return
        val generation = ++selectionGeneration
        scope.launch {
            service.refreshPlaylist(selection)
            val result = service.loadPlaylistTracks(selection)
            if (generation != selectionGeneration) return@launch
            when (result) {
                is Result.Success -> _state.update { it.copy(tracks = result.data, isLoading = false) }
                is Result.Error -> _state.update { it.copy(error = result.message, isLoading = false) }
            }
        }
    }

    fun addTrackToPlaylist(playlistId: String, track: Track) {
        service.addTrackToPlaylist(playlistId, track)
        refreshTracksIfSelected(playlistId)
    }

    fun removeTrackAt(index: Int) {
        val selection = _state.value.selectedPlaylist ?: return
        val track = _state.value.tracks.getOrNull(index) ?: return
        service.removeTrack(selection.id.id, track.id.toString())
        refreshTracksIfSelected(selection.id.id)
    }

    fun moveTrack(from: Int, to: Int) {
        val selection = _state.value.selectedPlaylist ?: return
        service.moveTrack(selection.id.id, from, to)
        refreshTracksIfSelected(selection.id.id)
    }

    private fun refreshTracksIfSelected(playlistId: String) {
        val selection = _state.value.selectedPlaylist ?: return
        if (selection.id.id != playlistId) return
        val generation = selectionGeneration
        scope.launch {
            when (val result = service.loadPlaylistTracks(selection)) {
                is Result.Success -> if (generation == selectionGeneration) {
                    _state.update { it.copy(tracks = result.data) }
                }
                is Result.Error -> if (generation == selectionGeneration) {
                    _state.update { it.copy(error = result.message) }
                }
            }
        }
    }

    fun updateAddUrl(url: String) {
        _state.update { it.copy(addUrlInput = url) }
    }

    fun clearError() = service.clearError()

    fun release() {
        service.release()
        scope.cancel()
    }
}
