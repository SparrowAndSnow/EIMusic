package com.eimsound.eimusic.db

import com.eimsound.eimusic.music.Album
import com.eimsound.eimusic.music.Artist
import com.eimsound.eimusic.music.Duration
import com.eimsound.eimusic.music.MediaList
import com.eimsound.eimusic.music.MediaListId
import com.eimsound.eimusic.music.MediaListType
import com.eimsound.eimusic.music.Playlist
import com.eimsound.eimusic.music.Track as DomainTrack
import com.eimsound.eimusic.music.TrackId

fun DbTrack.toTrack(): DomainTrack = DomainTrack(
    album = if (album != null || artUrl != null) {
        Album(
            artists = emptyList(),
            id = "",
            image = artUrl,
            name = album.orEmpty(),
            releaseDate = null,
            totalTracks = 0,
            tracks = emptyList(),
        )
    } else {
        null
    },
    artists = artist?.let { listOf(Artist(image = null, id = source.name, name = it)) } ?: emptyList(),
    duration = duration?.let(::Duration),
    id = runCatching { TrackId.parse(id) }.getOrElse { TrackId(source, externalId) },
    name = title,
    uri = uri,
    source = source,
)

fun DomainTrack.toDbTrack(): DbTrack = DbTrack(
    id = id.toString(),
    source = id.source,
    externalId = id.id,
    title = name,
    artist = artists?.joinToString("/") { it.name },
    album = album?.name,
    duration = duration?.milliseconds,
    uri = uri,
    artUrl = album?.image,
)

/** 语义化别名：db.DbTrack -> 领域 Track。 */
fun DbTrack.toDomain(): DomainTrack = toTrack()

fun DbPlaylist.toMediaList(): MediaList.PlaylistMediaList {
    val domainTracks = tracks.map(DbTrack::toDomain)
    return MediaList.PlaylistMediaList(
        playlist = Playlist(
            tracks = domainTracks,
            name = name,
            id = id,
            creator = null,
            image = null,
            description = null,
            totalTracks = domainTracks.size,
        ),
        source = source,
        id = MediaListId(source, MediaListType.PLAYLIST, id),
    )
}
