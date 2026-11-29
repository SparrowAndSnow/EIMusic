package com.eimsound.eimusic.views.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import eimusic.composeapp.generated.resources.Res
import eimusic.composeapp.generated.resources.refresh
import org.jetbrains.compose.resources.stringResource

/** 刷新动作，用 M3 的 tonal 按钮而不是手写胶囊背景。 */
@Composable
fun RefreshButton(onRefresh: () -> Unit, enabled: Boolean = true) {
    FilledTonalButton(
        onClick = onRefresh,
        enabled = enabled,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
    ) {
        Text(
            text = stringResource(Res.string.refresh),
            style = MaterialTheme.typography.labelMedium,
        )
    }
}
