package com.eimsound.eimusic.media

import com.eimsound.eimusic.audio.NativeAudioEngine
import com.eimsound.eimusic.audio.PlayerController
import com.eimsound.eimusic.playback.IMediaPlayerController
import com.eimsound.eimusic.util.log
import io.github.vinceglb.filekit.cacheDir
import io.github.vinceglb.filekit.path
import io.ktor.client.HttpClient
import io.ktor.client.engine.curl.Curl

class NativeMediaPlayerController : IMediaPlayerController by PlayerController(
    engine = NativeAudioEngine(log = ::log),
    httpClient = HttpClient(Curl),
    cacheDir = FileKitCacheDir.value,
    log = ::log,
)

private object FileKitCacheDir {
    val value: String by lazy { io.github.vinceglb.filekit.FileKit.cacheDir.path }
}
