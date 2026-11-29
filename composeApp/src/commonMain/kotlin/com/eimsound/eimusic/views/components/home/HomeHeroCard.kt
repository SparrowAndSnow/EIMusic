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
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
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
import eimusic.composeapp.generated.resources.Res
import eimusic.composeapp.generated.resources.action_play
import eimusic.composeapp.generated.resources.music_note_24px
import eimusic.composeapp.generated.resources.play_arrow_fill_24px
import eimusic.composeapp.generated.resources.refresh
import eimusic.composeapp.generated.resources.refresh_24px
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

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val compact = maxWidth < 560.dp
        val cardHeight = if (compact) 220.dp else 208.dp

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(cardHeight)
                .clip(MaterialTheme.shapes.large)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
        ) {
            // 封面铺满整块，左侧用同色渐变做遮罩，文字直接压在图上
            HeroImage(image = image, title = title, modifier = Modifier.fillMaxSize())
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            0f to MaterialTheme.colorScheme.surfaceContainerHigh,
                            0.55f to MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.92f),
                            1f to MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.35f),
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
            ) {
                Text(
                    text = "EIMUSIC MIX",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = title,
                    style = if (compact) MaterialTheme.typography.headlineSmall
                    else MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                HeroActions(
                    onPlay = onPlay,
                    onRefresh = onRefresh,
                    isLoading = isLoading,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
        }
    }
}

@Composable
private fun HeroImage(image: String?, title: String, modifier: Modifier = Modifier) {
    if (image.isNullOrBlank()) {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            Icon(
                painter = painterResource(Res.drawable.music_note_24px),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.size(56.dp),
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

/** md3ex 连体按钮组：播放（主）+ 刷新（次），共用组内侧圆角。 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun HeroActions(
    onPlay: () -> Unit,
    onRefresh: () -> Unit,
    isLoading: Boolean,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Button(
            onClick = onPlay,
            shape = ButtonGroupDefaults.connectedLeadingButtonShape,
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
        FilledTonalButton(
            onClick = onRefresh,
            enabled = !isLoading,
            shape = ButtonGroupDefaults.connectedTrailingButtonShape,
        ) {
            Text(stringResource(Res.string.refresh))
        }
    }
}
