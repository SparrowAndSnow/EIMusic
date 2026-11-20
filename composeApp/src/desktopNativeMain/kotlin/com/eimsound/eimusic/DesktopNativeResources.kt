package com.eimsound.eimusic

import androidx.compose.runtime.Composable
import eimusic.composeapp.generated.resources.Res
import eimusic.composeapp.generated.resources.app_name
import org.jetbrains.compose.resources.stringResource

@Composable
fun desktopNativeApplicationTitle(): String = stringResource(Res.string.app_name)
