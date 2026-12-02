package com.github.imovie.ui.widget.player

import android.app.Activity
import android.content.Context
import android.net.Uri
import android.view.View
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.MutableLiveData
import com.github.imovie.utils.Logger
import com.zchd.core.utils.NetworkUtil
import kotlinx.coroutines.*
import org.videolan.libvlc.MediaPlayer
import org.videolan.libvlc.RendererItem
import org.videolan.libvlc.util.DisplayManager
import org.videolan.libvlc.util.VLCVideoLayout

/**
 * Copyright (C), 2020-2022, 中传互动（湖北）信息技术有限公司
 * Author: HeChao
 * Date: 2022/3/18 9:18
 * Description:
 */
class PlayerController(private val mediaPlayer: MediaPlayer) : AbstractPlayerController() {

    private var mListener: ((PlayerState) -> Unit)? = null
    private var mPlayIndex = mutableStateOf(0)
    private var mDisplayManager: DisplayManager? = null

    private var mDuration = -1L
    private var mLength = -1L

    override fun initial(context: Context): View {
        return VLCVideoLayout(context).apply {
            val rendererItem = MutableLiveData<RendererItem>()
            mDisplayManager =
                DisplayManager(context as Activity, rendererItem, true, false, true)
            mediaPlayer.attachViews(this, mDisplayManager, true, true)
            launch {
                mediaPlayer.videoScale = MediaPlayer.ScaleType.SURFACE_BEST_FIT
                mediaPlayer.rate = 1.0f
            }
            mListener?.invoke(PlayerState.IDLE)
            handleConnectionStatus(context = context)
            mediaPlayer.setEventListener { event ->
                when (event.type) {
                    MediaPlayer.Event.MediaChanged, MediaPlayer.Event.Opening -> {
                        mDuration = -1L
                        mLength = -1L
                        mListener?.invoke(PlayerState.Prepare)
                    }
                    MediaPlayer.Event.Buffering -> {
                        mListener?.invoke(PlayerState.Buffering)
                    }
                    MediaPlayer.Event.Playing -> {
                        mListener?.invoke(PlayerState.Playing)
                    }
                    MediaPlayer.Event.Paused -> {
                        mListener?.invoke(PlayerState.Paused)
                    }
                    MediaPlayer.Event.Stopped -> {
                        mListener?.invoke(PlayerState.Stopped)
                    }
                    MediaPlayer.Event.TimeChanged,
                    -> {
                        mDuration = event.timeChanged
                        mListener?.invoke(PlayerState.Changed(mDuration))
                    }
                    MediaPlayer.Event.EncounteredError -> {
                        mListener?.invoke(PlayerState.Error)
                    }
                    MediaPlayer.Event.EndReached -> {
                        if (NetworkUtil.isNetworkConnected(context)) {
                            mListener?.invoke(PlayerState.Completed)
                        }
                    }
                }
                handleConnectionStatus(context = context)
            }
        }
    }

    private fun handleConnectionStatus(context: Context) {
        if (!NetworkUtil.isNetworkConnected(context)) {
            if (mediaPlayer.isPlaying) {
                launch { mediaPlayer.stop() }
            }
            mListener?.invoke(PlayerState.Error)
        }
    }

    override val isPlaying: Boolean
        get() = mediaPlayer.isPlaying

    override val getUrl: String
        get() = mediaPlayer.media?.uri.toString()

    override var videoScale: VideoScale
        get() = when (mediaPlayer.videoScale) {
            MediaPlayer.ScaleType.SURFACE_BEST_FIT -> {
                VideoScale.SURFACE_BEST_FIT
            }
            MediaPlayer.ScaleType.SURFACE_FIT_SCREEN -> {
                VideoScale.SURFACE_FIT_SCREEN
            }
            MediaPlayer.ScaleType.SURFACE_FILL -> {
                VideoScale.SURFACE_FILL
            }
            MediaPlayer.ScaleType.SURFACE_16_9 -> {
                VideoScale.SURFACE_16_9
            }
            MediaPlayer.ScaleType.SURFACE_4_3 -> {
                VideoScale.SURFACE_4_3
            }
            else -> VideoScale.SURFACE_BEST_FIT
        }
        set(value) {
            launch {
                when (value) {
                    VideoScale.SURFACE_BEST_FIT -> {
                        mediaPlayer.videoScale = MediaPlayer.ScaleType.SURFACE_BEST_FIT
                    }
                    VideoScale.SURFACE_FIT_SCREEN -> {
                        mediaPlayer.videoScale = MediaPlayer.ScaleType.SURFACE_FIT_SCREEN
                    }
                    VideoScale.SURFACE_FILL -> {
                        mediaPlayer.videoScale = MediaPlayer.ScaleType.SURFACE_FILL
                    }
                    VideoScale.SURFACE_16_9 -> {
                        mediaPlayer.videoScale = MediaPlayer.ScaleType.SURFACE_16_9
                    }
                    VideoScale.SURFACE_4_3 -> {
                        mediaPlayer.videoScale = MediaPlayer.ScaleType.SURFACE_4_3
                    }
                    else -> {
                        mediaPlayer.videoScale = MediaPlayer.ScaleType.SURFACE_BEST_FIT
                    }
                }
            }
        }

    override var time: Long
        get() = mDuration.takeIf { it > 0 } ?: mediaPlayer.time.also { mDuration = it }
        set(value) {
            launch {
                mediaPlayer.time = value
            }
        }

    override val length: Long
        get() = kotlin.runCatching {
            mLength.takeIf { it > 0 } ?: mediaPlayer.length.also {
                mLength = it
            }
        }.getOrDefault(0L)

    override var rate: Float
        get() = mediaPlayer.rate
        set(value) {
            launch {
                mediaPlayer.rate = value
            }
        }

    override var playIndex: MutableState<Int>
        get() = mPlayIndex
        set(value) {
            mPlayIndex.value = value.value
        }

    override fun resume() {
        launch { mediaPlayer.play() }
    }

    override fun play(path: String) {
        launch { mediaPlayer.play(path) }
    }

    override fun play(uri: Uri) {
        launch { mediaPlayer.play(uri) }
    }

    override fun replay() {
        launch { mediaPlayer.media?.let { mediaPlayer.play(it) } }
    }

    override fun pause() {
        launch { mediaPlayer.pause() }
    }

    override fun stop() {
        launch {
            mediaPlayer.media?.setEventListener(null)
            mediaPlayer.media?.release()
            mediaPlayer.setEventListener(null)
            mediaPlayer.stop()
        }
    }

    override fun release() {
        mDisplayManager?.release()
        mDisplayManager = null
        launch {
            mediaPlayer.detachViews()
            if (!mediaPlayer.isReleased) {
//                mediaPlayer.release()  // FIXME: will throw  VLCObject (org.videolan.libvlc.Media) finalized but not natively released (1 refs)
            }
        }
    }

    override fun detachViews() {
        launch {
            mediaPlayer.detachViews()
        }
    }

    override fun seekTo(position: Long) {
        seekTo(position = position, 0)
    }

    override fun seekTo(position: Long, delay: Long) {
        if (delay > 0) {
            launch(delay = delay) {
                time = position
            }
        } else {
            this.time = position
        }
    }

    override fun setEventListener(block: (PlayerState) -> Unit) {
        mListener = block
    }

    override fun recycler() {
        playIndex.value = 0
        stop()
        release()
    }

    private fun launch(delay: Long = 0L, block: suspend CoroutineScope.() -> Unit) {
        MainScope().launch(CoroutineExceptionHandler { coroutineContext, throwable ->
            Logger.e("PlayerController RuntimeException coroutineContext $coroutineContext ${throwable.printStackTrace()}")
            throwable.printStackTrace()
        }) {
            if (delay > 0) {
                delay(delay)
            }
            withContext(Dispatchers.IO) {
                block()
            }
            cancel()
        }
    }
}