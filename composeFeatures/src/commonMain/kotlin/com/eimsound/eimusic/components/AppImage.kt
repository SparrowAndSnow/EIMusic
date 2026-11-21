package com.eimsound.eimusic.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale

/**
 * Cross-platform asynchronous image composable.
 *
 * Android/JVM/iOS/Wasm delegate to Coil. Kotlin/Native desktop uses a small
 * Skiko-based loader because Coil's Compose integration has no Linux/Windows
 * native variants.
 */
@Composable
expect fun AppImage(
    url: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
)
