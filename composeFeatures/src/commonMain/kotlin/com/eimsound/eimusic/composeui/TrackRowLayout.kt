package com.eimsound.eimusic.composeui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/** Shared track row geometry; cover and app-specific details/actions stay injectable. */
@Composable
fun TrackRowLayout(
    modifier: Modifier = Modifier,
    index: Int?,
    isPlaying: Boolean,
    title: String,
    duration: String,
    primaryColor: Color,
    secondaryColor: Color,
    accentColor: Color,
    onTitleClick: () -> Unit,
    cover: @Composable () -> Unit,
    details: @Composable () -> Unit,
    actions: @Composable RowScope.(hovered: Boolean) -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()

    Row(
        modifier = modifier
            .fillMaxWidth()
            .hoverable(interactionSource)
            .background(
                color = if (hovered) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                else MaterialTheme.colorScheme.surface.copy(alpha = 0f),
                shape = RoundedCornerShape(12.dp)
            )
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = index?.toString() ?: "",
            color = if (isPlaying) accentColor else secondaryColor,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.size(20.dp)
        )
        Box { cover() }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = if (isPlaying) accentColor else primaryColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.clickable(onClick = onTitleClick)
            )
            details()
        }
        Text(
            text = duration,
            style = MaterialTheme.typography.labelSmall,
            color = secondaryColor,
            modifier = Modifier.alpha(if (hovered || isPlaying) 1f else 0.72f)
        )
        actions(hovered)
    }
}
