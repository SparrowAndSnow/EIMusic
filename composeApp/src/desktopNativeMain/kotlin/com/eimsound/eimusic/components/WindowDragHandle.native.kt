package com.eimsound.eimusic.components

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
actual fun WindowDragHandle(modifier: Modifier) {
    // The Compose Native desktop window is currently a plain SDL window.
    // Custom title-bar dragging can be wired here later.
    Box(modifier)
}
