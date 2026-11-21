package com.eimsound.eimusic.components

import androidx.compose.runtime.Composable

@Composable
actual fun PlayerBar(onOpenPlayer: () -> Unit, onToggleQueue: () -> Unit, queueOpen: Boolean) {
    CommonPlayerBar(onOpenPlayer = onOpenPlayer, onToggleQueue = onToggleQueue, queueOpen = queueOpen)
}
