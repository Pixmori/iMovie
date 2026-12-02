package com.github.imovie.ui.widget.player

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.github.imovie.utils.Logger
import org.videolan.libvlc.LibVLC
import org.videolan.libvlc.MediaPlayer

/**
 * Copyright (C), 2020-2022, 中传互动（湖北）信息技术有限公司
 * Author: HeChao
 * Date: 2022/1/28 10:50
 * Description:
 */
@Composable
fun VideoPlayer(title: String?, urls: List<String>?) {
    val controller = MediaPlayerManager.getMediaController() ?: run {
        val options = arrayListOf<String>()
        options.add("--grayscale")
        options.add("--network-caching=10000")
//        options.add("--vout=android-display")
//        options.add("--no-fullscreen")
//        options.add("--sharpen-sigma=0.5")
        PlayerController(MediaPlayer(LibVLC(LocalContext.current.applicationContext, options)))
    }

    AndroidView(factory = { context ->
        controller.initial(context)
    }, update = {
        MediaPlayerManager.attach(controller = controller)
    })

    StandardMediaControllerLayer(title, urls,
        mediaPlayer = controller
    )
}


