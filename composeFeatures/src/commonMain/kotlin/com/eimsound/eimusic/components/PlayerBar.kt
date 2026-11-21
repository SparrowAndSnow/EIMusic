package com.eimsound.eimusic.components

import androidx.compose.runtime.Composable

@Composable
expect fun PlayerBar(
    onOpenPlayer: () -> Unit = {},
    onToggleQueue: () -> Unit = {},
    queueOpen: Boolean = false,
)
