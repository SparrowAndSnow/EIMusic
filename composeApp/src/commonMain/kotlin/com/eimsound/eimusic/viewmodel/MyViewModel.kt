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

data class MyState(
    val tracks: List<Track> = emptyList(),
    val playlists: List<MediaList> = emptyList(),
    val selectedMediaList: MediaList? = null,
    val selectedTrack: Track? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

/** composeApp 的薄壳：歌单逻辑在 shared PlaylistService。 */
class MyViewModel(
    private val service: PlaylistService,
) : AppViewModel() {
    private val _state = MutableStateFlow(MyState())
    val state: StateFlow<MyState> = _state.asStateFlow()

    private var selectionGeneration = 0L

    init {
        viewModelScope.launch {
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
    fun add(url: String) = service.addPlaylist(url)
    suspend fun createLocalPlaylistResult(name: String) = service.createLocalPlaylistResult(name)
    fun addTrackToPlaylist(playlistId: String, track: Track) {
        service.addTrackToPlaylist(playlistId, track)
        refreshTracksIfSelected(playlistId)
    }
    fun removeTrackAt(index: Int) {
        val selection = _state.value.selectedMediaList ?: return
        val track = _state.value.tracks.getOrNull(index) ?: return
        service.removeTrack(selection.id.id, track.id.toString())
        refreshTracksIfSelected(selection.id.id)
    }
    fun moveTrack(from: Int, to: Int) {
        val selection = _state.value.selectedMediaList ?: return
        service.moveTrack(selection.id.id, from, to)
        refreshTracksIfSelected(selection.id.id)
    }
    fun remove(mediaList: MediaList) {
        service.removePlaylist(mediaList)
        if (_state.value.selectedMediaList?.id == mediaList.id) clearSelectedMediaList()
    }
    fun refreshMediaList(mediaList: MediaList) {
        viewModelScope.launch {
            service.refreshPlaylist(mediaList)
            if (_state.value.selectedMediaList?.id == mediaList.id) loadTracks(mediaList.id.id)
        }
    }

    /** 选中态与曲目列表由界面自己持有；只向共享层要数据。 */
    suspend fun selectMediaListResult(mediaList: MediaList): Result<List<Track>> {
        val generation = ++selectionGeneration
        _state.update { it.copy(selectedMediaList = mediaList, tracks = emptyList(), isLoading = true) }
        val result = service.loadPlaylistTracks(mediaList)
        if (generation == selectionGeneration) {
            when (result) {
                is Result.Success -> _state.update {
                    it.copy(tracks = result.data, isLoading = false)
                }
                is Result.Error -> _state.update {
                    it.copy(isLoading = false, error = result.message)
                }
            }
        }
        return result
    }

    fun clearSelectedMediaList() {
        selectionGeneration++
        _state.update { it.copy(selectedMediaList = null, tracks = emptyList(), isLoading = false) }
    }

    fun clearError() = service.clearError()

    private fun refreshTracksIfSelected(playlistId: String) {
        val selection = _state.value.selectedMediaList ?: return
        if (selection.id.id != playlistId) return
        viewModelScope.launch { loadTracks(playlistId) }
    }

    private fun loadTracks(playlistId: String) {
        val selection = _state.value.selectedMediaList ?: return
        viewModelScope.launch {
            val generation = selectionGeneration
            when (val result = service.loadPlaylistTracks(selection)) {
                is Result.Success -> if (generation == selectionGeneration) {
                    _state.update { it.copy(tracks = result.data, isLoading = false) }
                }
                is Result.Error -> if (generation == selectionGeneration) {
                    _state.update { it.copy(error = result.message, isLoading = false) }
                }
            }
        }
    }
}
