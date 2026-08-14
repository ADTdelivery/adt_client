package com.adt.adtclient.core.media

import coil3.ComponentRegistry
import coil3.video.VideoFrameDecoder

actual fun ComponentRegistry.Builder.addVideoFrameDecoder(): ComponentRegistry.Builder =
    add(VideoFrameDecoder.Factory())
