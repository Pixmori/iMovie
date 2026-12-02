package com.github.imovie.ui.widget.player

import android.content.Context
import android.net.Uri
import android.view.View
import androidx.compose.runtime.MutableState

/**
 * Copyright (C), 2020-2022, 中传互动（湖北）信息技术有限公司
 * Author: HeChao
 * Date: 2022/1/28 10:50
 * Description:
 */
abstract class AbstractPlayerController {

    abstract fun initial(context: Context): View

    abstract fun play(path: String)

    abstract fun play(uri: Uri)

    abstract fun replay()

    abstract fun resume()

    abstract fun pause()

    abstract val isPlaying: Boolean

    abstract val getUrl: String

    abstract fun stop()

    abstract fun release()

    abstract fun detachViews()

    abstract var videoScale: VideoScale

    abstract var time: Long

    abstract val length: Long

    abstract var rate: Float

    abstract var playIndex: MutableState<Int>

    abstract fun seekTo(position: Long)

    abstract fun seekTo(position: Long, delay: Long)

    abstract fun recycler()

    abstract fun setEventListener(block: (PlayerState) -> Unit)
}