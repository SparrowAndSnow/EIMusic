package com.eimsound.eimusic.viewmodel

import com.eimsound.eimusic.music.Track
import com.eimsound.eimusic.playback.PlaybackStore

/** composeApp 的队列 UI 薄壳：所有队列操作直接走 shared PlaybackStore。 */
class PlayingListViewModel(
    private val store: PlaybackStore,
) : AppViewModel() {
    val state = store.state

    fun sendTrackChanged(track: Track) = store.playTrack(track)

    fun sendRemoveTrack(track: Track) {
        val index = state.value.queue.indexOfFirst { it.id == track.id }
        if (index >= 0) store.removeTrack(index)
    }

    fun sendMoveTrack(from: Int, to: Int) = store.moveTrack(from, to)

    fun sendClearQueue() = store.clearQueue()

    fun scroll(doScroll: (Int) -> Unit) {
        if (state.value.current != null && state.value.queue.isNotEmpty()) {
            val index = state.value.queue.indexOfFirst { state.value.current?.id == it.id }
            if (index != -1) doScroll(index)
        }
    }
}
