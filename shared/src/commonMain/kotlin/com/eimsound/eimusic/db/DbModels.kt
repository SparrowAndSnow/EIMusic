package com.eimsound.eimusic.db

import com.eimsound.eimusic.music.TrackSource

/** SQLDelight 行类型：只在 db 包内部使用，业务层见 domain 模型。 */
data class DbTrack(
    val id: String,
    val source: TrackSource,
    val externalId: String,
    val title: String,
    val artist: String?,
    val album: String?,
    val duration: Long?,
    val uri: String?,
    val artUrl: String?,
)

/** 歌单；只有 source == LOCAL 才可编辑。 */
data class DbPlaylist(
    val id: String,
    val name: String,
    val source: TrackSource,
    val externalId: String?,
    val tracks: List<DbTrack>,
) {
    val editable: Boolean get() = source == TrackSource.LOCAL
}
