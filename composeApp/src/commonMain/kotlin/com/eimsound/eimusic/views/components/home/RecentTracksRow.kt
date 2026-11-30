package com.eimsound.eimusic.views.components.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.eimsound.eimusic.components.TrackImage
import com.eimsound.eimusic.music.Track
import com.eimsound.eimusic.music.TrackId

@Composable
fun RecentTracksRow(
    tracks: List<Track>,
    currentTrackId: TrackId?,
    onPlay: (Track) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(start = 2.dp, end = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(tracks.take(8), key = { it.id.toString() }) { track ->
            Column(
                modifier = Modifier
                    .width(128.dp)
                    .clip(MaterialTheme.shapes.small)
                    .clickable { onPlay(track) }
                    .padding(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                TrackImage(
                    modifier = Modifier.size(116.dp),
                    image = track.album?.image,
                    isPlaying = track.id == currentTrackId,
                    onPlayClick = { onPlay(track) },
                )
                Text(
                    text = track.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = track.artists.joinToString(", ") { it.name.orEmpty() },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
