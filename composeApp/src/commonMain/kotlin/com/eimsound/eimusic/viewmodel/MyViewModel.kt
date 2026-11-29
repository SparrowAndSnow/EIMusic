package com.eimsound.eimusic.viewmodel

import com.eimsound.eimusic.Result
import com.eimsound.eimusic.music.MediaList
import com.eimsound.eimusic.music.Track
import com.eimsound.eimusic.playlist.PlaylistStore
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

/** composeApp 的薄壳：歌单逻辑在 shared PlaylistStore。 */
class MyViewModel(
    private val store: PlaylistStore,
) : AppViewModel() {
    private val _state = MutableStateFlow(MyState())
    val state: StateFlow<MyState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            store.state.collect { shared ->
                _state.update {
                    it.copy(
                        tracks = shared.tracks,
                        playlists = shared.playlists,
                        selectedMediaList = shared.selectedPlaylist,
                        isLoading = shared.isLoading,
                        error = shared.error,
                    )
                }
            }
        }
    }

    fun load() = store.load()
    fun add(url: String) = store.addPlaylist(url)
    suspend fun createLocalPlaylistResult(name: String) = store.createLocalPlaylistResult(name)
    fun addTrackToPlaylist(playlistId: String, track: Track) = store.addTrackToPlaylist(playlistId, track)
    fun removeTrackAt(index: Int) = store.removeTrackAt(index)
    fun moveTrack(from: Int, to: Int) = store.moveTrack(from, to)
    fun remove(mediaList: MediaList) = store.removePlaylist(mediaList)
    fun refreshMediaList(mediaList: MediaList) = store.refreshPlaylist(mediaList)
    suspend fun selectMediaListResult(mediaList: MediaList): Result<List<Track>> =
        store.selectPlaylistResult(mediaList)
    fun clearSelectedMediaList() = store.clearSelectedPlaylist()
    fun clearError() = store.clearError()
}
