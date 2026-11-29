package com.eimsound.eimusic.media

import com.eimsound.eimusic.resolver.track.TrackUriResolverFactory
import com.eimsound.eimusic.playback.IMediaPlayerController

/**
 * 桌面平台的媒体播放控制器实现，全部行为委托给 [JavaStreamPlayerController]。
 */
class DesktopMediaPlayerController(
    trackUriResolverFactory: TrackUriResolverFactory
) : JavaStreamPlayerController(trackUriResolverFactory), IMediaPlayerController
