package com.eimsound.eimusic.util

import androidx.compose.runtime.Composable

/** 键盘是否可见；只有 Android 有 IME inset，其余平台恒为 false。 */
@Composable
expect fun isImeVisible(): Boolean
