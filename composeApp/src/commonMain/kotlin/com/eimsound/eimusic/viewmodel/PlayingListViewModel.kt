package com.eimsound.eimusic.viewmodel

import com.eimsound.eimusic.music.Track
import com.eimsound.eimusic.playback.PlaybackService

/** composeApp 的队列 UI 薄壳：所有队列操作直接走 shared PlaybackService。 */
class PlayingListViewModel(
    private val service: PlaybackService,
) : AppViewModel() {
    val state = service.state

    fun sendTrackChanged(track: Track) = service.playTrack(track)

    fun sendRemoveTrack(track: Track) {
        val index = state.value.queue.indexOfFirst { it.id == track.id }
        if (index >= 0) service.removeTrack(index)
    }

    fun sendMoveTrack(from: Int, to: Int) = service.moveTrack(from, to)

    fun sendClearQueue() = service.clearQueue()

    fun scroll(doScroll: (Int) -> Unit) {
        if (state.value.current != null && state.value.queue.isNotEmpty()) {
            val index = state.value.queue.indexOfFirst { state.value.current?.id == it.id }
            if (index != -1) doScroll(index)
        }
    }
}
