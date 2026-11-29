package com.eimsound.eimusic.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable

/**
 * 平台的系统配色（Material You 动态取色）。取不到时返回 null，由调用方回退到内置色板。
 */
@Composable
expect fun systemColorScheme(isDark: Boolean): ColorScheme?

/** 当前平台是否支持系统配色（Android 12+ 的壁纸取色）。 */
expect val systemColorSupported: Boolean
