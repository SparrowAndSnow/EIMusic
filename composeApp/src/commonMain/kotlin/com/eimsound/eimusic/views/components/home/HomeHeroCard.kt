package com.eimsound.eimusic.views.components.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.eimsound.eimusic.theme.LocalPalette
import com.eimsound.eimusic.views.components.RefreshButton
import eimusic.composeapp.generated.resources.Res
import eimusic.composeapp.generated.resources.action_play
import eimusic.composeapp.generated.resources.music_note_24px
import eimusic.composeapp.generated.resources.play_arrow_fill_24px
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun HomeHeroCard(
    title: String,
    subtitle: String,
    image: String? = null,
    modifier: Modifier = Modifier,
    onPlay: () -> Unit = {},
    onRefresh: () -> Unit = {},
    isLoading: Boolean = false,
) {
    val palette = LocalPalette.current

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val compact = maxWidth < 560.dp
        val cardHeight = if (compact) 300.dp else 208.dp

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(cardHeight)
                .clip(RoundedCornerShape(if (compact) 24.dp else 24.dp))
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            palette.accent.copy(alpha = 0.38f),
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
                            MaterialTheme.colorScheme.surface.copy(alpha = 0.82f),
                        )
                    )
                )
        ) {
            if (compact) {
                Column(Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(0.42f)
                            .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        HeroImage(image = image, title = title, modifier = Modifier.fillMaxSize())
                    }
                    Column(
                        modifier = Modifier
                            .weight(0.58f)
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Text(
                            text = "EIMUSIC MIX",
                            style = MaterialTheme.typography.labelLarge,
                            color = palette.textSecondary,
                        )
                        Text(
                            text = title,
                            style = MaterialTheme.typography.headlineSmall,
                            color = palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Row(
                            modifier = Modifier.padding(top = 3.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Button(
                                onClick = onPlay,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = palette.accent,
                                    contentColor = MaterialTheme.colorScheme.onPrimary,
                                ),
                                contentPadding = ButtonDefaults.ContentPadding,
                            ) {
                                Icon(
                                    painter = painterResource(Res.drawable.play_arrow_fill_24px),
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = stringResource(Res.string.action_play),
                                    modifier = Modifier.padding(start = 5.dp),
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }
                            RefreshButton(onRefresh, !isLoading)
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxSize().padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "EIMUSIC MIX",
                            style = MaterialTheme.typography.labelLarge,
                            color = palette.textSecondary,
                        )
                        Text(
                            text = title,
                            style = MaterialTheme.typography.headlineLarge,
                            color = palette.textPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Row(
                            modifier = Modifier.padding(top = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Button(
                                onClick = onPlay,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = palette.accent,
                                    contentColor = MaterialTheme.colorScheme.onPrimary,
                                ),
                            ) {
                                Icon(
                                    painter = painterResource(Res.drawable.play_arrow_fill_24px),
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = stringResource(Res.string.action_play),
                                    modifier = Modifier.padding(start = 6.dp),
                                )
                            }
                            RefreshButton(onRefresh, !isLoading)
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(152.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.45f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        HeroImage(image = image, title = title, modifier = Modifier.fillMaxSize())
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroImage(image: String?, title: String, modifier: Modifier = Modifier) {
    val palette = LocalPalette.current
    if (image.isNullOrBlank()) {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            Icon(
                painter = painterResource(Res.drawable.music_note_24px),
                contentDescription = null,
                tint = palette.textSecondary,
                modifier = Modifier.size(48.dp),
            )
        }
    } else {
        AsyncImage(
            model = image,
            contentDescription = title,
            modifier = modifier,
            contentScale = ContentScale.Crop,
        )
    }
}
