package com.eimsound.eimusic.util

import io.github.vinceglb.filekit.PlatformFile

expect suspend fun openDirectoryPicker(): PlatformFile?
