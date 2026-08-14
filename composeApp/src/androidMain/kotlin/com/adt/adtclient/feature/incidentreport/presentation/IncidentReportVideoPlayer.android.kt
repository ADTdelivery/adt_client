package com.adt.adtclient.feature.incidentreport.presentation

import android.net.Uri
import android.widget.MediaController
import android.widget.VideoView
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

@Composable
actual fun VideoPlayerContent(
    url: String,
    onAbrirExterno: () -> Unit,
    modifier: Modifier
) {
    AndroidView(
        modifier = modifier.fillMaxSize(),
        factory = { context ->
            VideoView(context).apply {
                setVideoURI(Uri.parse(url))
                val controller = MediaController(context)
                controller.setAnchorView(this)
                setMediaController(controller)
                setOnPreparedListener { mediaPlayer -> mediaPlayer.start() }
            }
        }
    )
}
