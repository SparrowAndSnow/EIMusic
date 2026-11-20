package com.eimsound.eimusic.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.dp

@Composable
actual fun navigationLayoutType(): NavigationLayoutType {
    return if (LocalWindowInfo.current.containerDpSize.width >= 600.dp) {
        NavigationLayoutType.NavigationRail
    } else {
        NavigationLayoutType.NavigationBar
    }
}
