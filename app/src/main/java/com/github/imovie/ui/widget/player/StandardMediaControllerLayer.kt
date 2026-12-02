package com.github.imovie.ui.widget.player

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.pm.ActivityInfo
import android.media.AudioManager
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.MotionEvent
import androidx.compose.animation.*
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.GridCells
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyVerticalGrid
import androidx.compose.foundation.shape.AbsoluteRoundedCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.outlined.Check
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.motionEventSpy
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.pointerInteropFilter
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.imovie.R
import com.github.imovie.ui.widget.DefaultThumb
import com.github.imovie.ui.widget.DefaultTrack
import com.github.imovie.ui.widget.HorizontalSlider
import com.github.imovie.utils.BatteryUtil
import com.github.imovie.utils.Utils
import com.google.accompanist.insets.statusBarsHeight
import com.zchd.core.utils.NetworkUtil
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.abs
import kotlin.math.min
import kotlin.ranges.contains


/**
 * @PackageName : com.github.imovie.ui.widget.player
 * @Author : Waiting
 * @Date :   2022/2/12 17:56
 */
private val videoScaleList = listOf(
    VideoScale.SURFACE_BEST_FIT,
    VideoScale.SURFACE_FIT_SCREEN,
    VideoScale.SURFACE_FILL,
    VideoScale.SURFACE_16_9,
    VideoScale.SURFACE_4_3,
    VideoScale.SURFACE_ORIGINAL
)
private val videoRateList = listOf(
    VideoRate.RATE_0_5,
    VideoRate.RATE_1_0,
    VideoRate.RATE_1_5,
    VideoRate.RATE_1_75,
    VideoRate.RATE_2_0
)

private val isPortrait = mutableStateOf(true)
private val showLoading = mutableStateOf(true)
private val showReplay = mutableStateOf(false)
private val showPlayButton = mutableStateOf(false)
private val showError = mutableStateOf(true)
private val showSeekContainer = mutableStateOf(false)
private val isPlaying = mutableStateOf(true)
private val showLockContainer = mutableStateOf(false)
private val showScaleContainer = mutableStateOf(false)
private val showRateContainer = mutableStateOf(false)
private val showSerialContainer = mutableStateOf(false)
private val showTopControllerContainer = mutableStateOf(true)
private val showBottomControllerContainer = mutableStateOf(false)
private val showVolumeControllerContainer = mutableStateOf(false)
private val showBrightnessControllerContainer = mutableStateOf(false)

private val lockedStatus = mutableStateOf(false)
private val maxVolumeValue = mutableStateOf(0)
private val currentVolumeValue = mutableStateOf(-1)
var currentVolume = 0

private val currentBrightnessValue = mutableStateOf(-1f)
var currentBrightness = 0f
var scrollDirection = -1
private val centerProgressValue = mutableStateOf(Pair(0L, 0L))
private val isDraggingProgress = mutableStateOf(false)

private val handler: Handler = Handler(Looper.getMainLooper())

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun StandardMediaControllerLayer(
    title: String?,
    playList: List<String>?,
    mediaPlayer: AbstractPlayerController,
) {
    val activity = LocalContext.current as Activity
    init(activity = activity)

    val viewSize = remember {
        mutableStateOf(IntSize(0, 0))
    }
    val initOffset = remember {
        mutableStateOf(Offset(0F, 0F))
    }

    Box(
        modifier = Modifier
            .fillMaxHeight()
            .onGloballyPositioned {
                viewSize.value = IntSize(it.size.width, it.size.height)
            }
            .motionEventSpy {
                if (it.actionMasked == MotionEvent.ACTION_UP || it.actionMasked == MotionEvent.ACTION_CANCEL) {
                    if (scrollDirection == 0) {
                        mediaPlayer.seekTo(centerProgressValue.value.first)
                    }
                    scrollDirection = -1
                    showBrightnessControllerContainer.value = false
                    showVolumeControllerContainer.value = false
                    showSeekContainer.value = false
                }
            }
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = {
                        if (it.x <= 100 && it.y <= 150) {
                            finish(context = activity)
                        }
                        if (showError.value) {
                            return@detectTapGestures
                        }
                        if (lockedStatus.value) {
                            showLockContainer.value = !showLockContainer.value
                            if (showLockContainer.value) {
                                startTimedHideTask()
                            }
                            return@detectTapGestures
                        }
                        if (showScaleContainer.value || showRateContainer.value || showSerialContainer.value) {
                            showScaleContainer.value = false
                            showRateContainer.value = false
                            showSerialContainer.value = false
                        } else {
                            showBottomControllerContainer.value =
                                !showBottomControllerContainer.value
                            showPlayButton.value = showBottomControllerContainer.value
                            showLockContainer.value =
                                !isPortrait.value && showBottomControllerContainer.value
                            showTopControllerContainer.value = showBottomControllerContainer.value
                        }
                        startTimedHideTask()
                    },
                    onDoubleTap = {
                        if (showError.value) {
                            return@detectTapGestures
                        }
                        if (!lockedStatus.value) {
                            togglePlay(mediaPlayer = mediaPlayer)
                        }
                    },
                )
            }
            .pointerInteropFilter {
                initOffset.value = Offset(it.x, it.y)
                currentVolume = getCurrentVolume(activity = activity)
                currentBrightness = getCurrentBrightness(activity = activity)
                currentVolumeValue.value = currentVolume
                currentBrightnessValue.value = currentBrightness
                false
            }
            .pointerInput(Unit) {
                detectTransformGestures { centroid, pan, _, _ ->

                    //已锁屏或滑动起始坐标小于100，禁止滑动
                    if (lockedStatus.value || initOffset.value.y < 100 || viewSize.value.height - initOffset.value.y < 100) {
                        return@detectTransformGestures
                    }

                    hideTopAction()

                    if (scrollDirection == -1) {//锁定当前滑动方向
                        scrollDirection = if (abs(pan.x) > abs(pan.y)) {
                            0
                        } else {
                            1
                        }
                    }
                    if (scrollDirection == 0) {
                        showSeekContainer.value = true
                        showBrightnessControllerContainer.value = false
                        showVolumeControllerContainer.value = false
                        val distance = -(initOffset.value.x - centroid.x)
                        val length = mediaPlayer.length
                        val currentTime = mediaPlayer.time
                        val delta = distance / viewSize.value.width * length + currentTime
                        val time = 0f.coerceAtLeast(delta)
                        centerProgressValue.value = Pair(min(time.toLong(), length), length)
                    } else {
                        showSeekContainer.value = false
                        if (centroid.x > viewSize.value.width / 2) {
                            showBrightnessControllerContainer.value = false
                            showVolumeControllerContainer.value = true
                            val distance = initOffset.value.y - centroid.y
                            var delta =
                                (distance * 1.5F / viewSize.value.height * maxVolumeValue.value) + currentVolume

                            if (delta < 0) delta = 0f
                            if (delta > maxVolumeValue.value) delta = maxVolumeValue.value.toFloat()
                            currentVolumeValue.value = delta.toInt()
                        } else {
                            showVolumeControllerContainer.value = false
                            showBrightnessControllerContainer.value = true
                            val distance = initOffset.value.y - centroid.y
                            var delta =
                                distance * 1.5F / viewSize.value.height * 1.0f + currentBrightness
                            if (delta < 0) delta = 0F
                            if (delta > 1.0f) delta = 1.0f
                            currentBrightnessValue.value = delta
                        }
                    }
                }
            }
    ) {

        LockControllerContainer(modifier = Modifier.align(Alignment.CenterStart))

        BottomControllerContainer(modifier = Modifier.align(Alignment.BottomCenter), mediaPlayer)

        ScaleControllerContainer(modifier = Modifier.align(Alignment.CenterEnd), mediaPlayer)

        RateControllerContainer(modifier = Modifier.align(Alignment.CenterEnd), mediaPlayer)

        SerialContainer(
            urls = playList,
            modifier = Modifier.align(Alignment.CenterEnd),
            mediaPlayer
        )

        TopControllerContainer(title, playList, modifier = Modifier.align(Alignment.TopCenter))

        ContentControllerContainer(modifier = Modifier.align(Alignment.Center), mediaPlayer)

        ContentSeekContainer(modifier = Modifier.align(Alignment.Center))

        VolumeContainer(modifier = Modifier.align(Alignment.TopCenter))

        BrightnessContainer(modifier = Modifier.align(Alignment.TopCenter))
    }
}

private fun init(activity: Activity) {
    lockedStatus.value = false
    isPortrait.value =
        activity.requestedOrientation == ActivityInfo.SCREEN_ORIENTATION_PORTRAIT || activity.requestedOrientation == ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
    showLockContainer.value = !isPortrait.value
    showError.value = false
    resetState(true)
    startTimedHideTask()
    showAllViews()

    initBrightness(activity = activity)
    initVolume(activity = activity)
}

private fun startTimedHideTask() {
    clearTimedHideTask()
    handler.postDelayed({
        resetState(false)
    }, 3500)
}

private fun clearTimedHideTask() {
    handler.removeCallbacksAndMessages(null)
}

private fun resetState(isManual: Boolean = false) {
    if (isManual) {
        showScaleContainer.value = false
        showRateContainer.value = false
        showSerialContainer.value = false
        showVolumeControllerContainer.value = false
        showBrightnessControllerContainer.value = false
    }
    showLockContainer.value = false
    showTopControllerContainer.value = false
    showBottomControllerContainer.value = false
    showPlayButton.value = false
}

private fun showAllViews() {
    showTopControllerContainer.value = true
    showLockContainer.value = true
    showBottomControllerContainer.value = true
}

private fun hideTopAction() {
    showSerialContainer.value = false
    showRateContainer.value = false
    showScaleContainer.value = false
}

private fun initVolume(activity: Activity) {
    val audioManager =
        activity.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    maxVolumeValue.value = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
    currentVolumeValue.value = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
}

private fun initBrightness(activity: Activity) {
    currentBrightnessValue.value = getCurrentBrightness(activity = activity)
}

private fun getCurrentVolume(activity: Activity): Int {
    val audioManager =
        activity.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    return audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
}

private fun getCurrentBrightness(activity: Activity): Float {
    val attributes = activity.window.attributes
    return if (attributes.screenBrightness != -1f)
        attributes.screenBrightness
    else {
        val contentResolver = activity.application.contentResolver
        if (Settings.System.getInt(
                contentResolver,
                Settings.System.SCREEN_BRIGHTNESS_MODE,
                Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC
            ) == Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC
        ) {
            0.5f
        } else Settings.System.getInt(contentResolver, Settings.System.SCREEN_BRIGHTNESS, 128)
            .toFloat() / 255
    }
}

@Composable
private fun TopControllerContainer(title: String?, playList: List<String>?, modifier: Modifier) {
    val titleBarHeight = if (isPortrait.value) 40.dp else 45.dp
    AnimatedVisibility(
        visible = showTopControllerContainer.value, modifier = modifier,
        enter = expandVertically(), exit = slideOutVertically(targetOffsetY = { -it })
    ) {
        Column(
            modifier = modifier
                .allowInterceptTouchEvent()
                .background(
                    brush = Brush.verticalGradient(
                        arrayListOf(
                            Color.Black.copy(0.5F),
                            Color.Black.copy(0.4F),
                            Color.Black.copy(0.3F),
                            Color.Black.copy(0.2F),
                            Color.Black.copy(0.1F),
                            Color.Black.copy(0F),
                        )
                    )
                )
        ) {
            Spacer(modifier = Modifier.statusBarsHeight())

            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .height(titleBarHeight)
                        .padding(
                            start = if (isPortrait.value) 0.dp else 65.dp,
                            end = if (isPortrait.value) 0.dp else 10.dp
                        )
                        .fillMaxWidth()
                ) {
                    if (isPortrait.value) {
                        Spacer(modifier = Modifier.weight(1F))
                    } else {
                        Text(
                            text = "$title",
                            color = Color.White.copy(0.5F),
                            fontSize = 18.sp,
                            modifier = Modifier.weight(1F)
                        )

                        if (playList?.size ?: 0 > 1) {
                            TextButton(onClick = {
                                showRateContainer.value = false
                                showScaleContainer.value = false
                                showSerialContainer.value = !showSerialContainer.value
                                if (showSerialContainer.value) {
                                    clearTimedHideTask()
                                }
                            }, modifier = Modifier.offset(x = 10.dp)) {
                                Text(
                                    text = "选集",
                                    color = Color.White.copy(0.5F),
                                    fontSize = 13.sp,
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = {
                            showScaleContainer.value = false
                            showSerialContainer.value = false
                            showRateContainer.value = !showRateContainer.value
                            if (showRateContainer.value) {
                                clearTimedHideTask()
                            }
                        }, modifier = Modifier
                            .size(35.dp)
                            .padding(5.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_speed),
                            contentDescription = "倍速",
                            tint = Color.White.copy(0.5F),
                        )
                    }

                    IconButton(
                        onClick = {
                            showRateContainer.value = false
                            showSerialContainer.value = false
                            showScaleContainer.value = !showScaleContainer.value
                            if (showScaleContainer.value) {
                                clearTimedHideTask()
                            }
                        },
                        modifier = Modifier
                            .size(35.dp)
                            .padding(5.dp)
                    ) {
                        Icon(
                            painterResource(id = R.drawable.ic_real_size),
                            contentDescription = "缩放",
                            tint = Color.White.copy(0.5F),
                        )
                    }
                    Spacer(modifier = Modifier.width(if (isPortrait.value) 10.dp else 20.dp))
                }
                if (!isPortrait.value) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .height(20.dp)
                            .fillMaxWidth()
                    ) {

                        val context = LocalContext.current

                        val batteryBean = remember {
                            mutableStateOf(BatteryUtil.getBattery(context))
                        }
                        val time = SimpleDateFormat(
                            "HH:mm",
                            Locale.getDefault()
                        ).format(Date())
                        Text(text = time, color = Color.White.copy(0.5F), fontSize = 10.sp)
                        Spacer(modifier = Modifier.width(5.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val icon = when (batteryBean.value?.battery ?: 0.0) {
                                in 0.0..0.2 -> {
                                    R.drawable.ic_battery_20
                                }
                                in 0.21..0.4 -> {
                                    R.drawable.ic_battery_40
                                }
                                in 0.41..0.6 -> {
                                    R.drawable.ic_battery_60
                                }
                                in 0.61..0.9 -> {
                                    R.drawable.ic_battery_80
                                }
                                in 0.91..1.0 -> {
                                    R.drawable.ic_battery_100
                                }
                                else -> {
                                    0
                                }
                            }
                            if (icon > 0) {
                                Icon(
                                    painter = painterResource(id = icon),
                                    contentDescription = null, tint = Color.White.copy(0.5F),
                                    modifier = Modifier
                                        .height(15.dp)
                                        .padding(start = 0.dp)
                                )
                            }
                            if (icon > 0 && batteryBean.value?.isCharging() == true) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_battery_recharge),
                                    contentDescription = null, tint = Color.White.copy(0.5F),
                                    modifier = Modifier
                                        .height(8.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(3.dp))

                            if (NetworkUtil.isWifiConnected(context)) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_wifi),
                                    contentDescription = null, tint = Color.White.copy(0.5F),
                                    modifier = Modifier
                                        .height(13.dp)
                                        .padding(bottom = 1.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    AnimatedVisibility(
        visible = if (isPortrait.value) true else showTopControllerContainer.value,
        enter = expandVertically(),
        exit = slideOutVertically(targetOffsetY = { -it })
    ) {
        Column(
            modifier = Modifier
                .allowInterceptTouchEvent()
                .padding(
                    start = if (isPortrait.value) 0.dp else 20.dp
                )
        ) {
            Spacer(modifier = Modifier.statusBarsHeight())
            val context = LocalContext.current
            Row(
                modifier = Modifier
                    .height(titleBarHeight),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = {
                    finish(context = context)
                }) {
                    Icon(
                        Icons.Filled.ArrowBack,
                        contentDescription = "返回",
                        tint = Color.White.copy(0.5F),
                        modifier = Modifier
                            .size(35.dp)
                            .padding(5.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
private fun VolumeContainer(modifier: Modifier) {
    AnimatedVisibility(
        visible = showVolumeControllerContainer.value, modifier = modifier,
        enter = slideInVertically(initialOffsetY = { -it }),
        exit = slideOutVertically(targetOffsetY = { -it })
    ) {
        Column(modifier = modifier.padding(top = 35.dp)) {
            Spacer(
                modifier = Modifier
                    .statusBarsHeight()
            )
            Row(
                modifier = modifier
                    .background(Color.Black.copy(0.2f), shape = RoundedCornerShape(50))
                    .width(200.dp)
                    .height(30.dp)
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val percent = currentVolumeValue.value.toFloat() / maxVolumeValue.value
                val icon = when (percent * 100) {
                    0.0f -> R.drawable.ic_volume_off
                    in 0.001..40.0 -> R.drawable.ic_volume_low
                    in 40.0..75.0 -> R.drawable.ic_volume_medium
                    in 75.0..100.0 -> R.drawable.ic_volume_high
                    else -> 0
                }
                AnimatedContent(targetState = icon, transitionSpec = {
                    fadeIn(animationSpec = tween(durationMillis = 200)) with
                            fadeOut(animationSpec = tween(durationMillis = 300))
                }) { targetState ->
                    if (icon > 0) {
                        Icon(
                            painter = painterResource(id = targetState),
                            contentDescription = null,
                            tint = Color.LightGray,
                            modifier = Modifier
                                .size(25.dp)
                                .padding(end = 5.dp)
                        )
                    }
                }
                LinearProgressIndicator(
                    progress = percent,
                    color = Color.LightGray,
                    backgroundColor = Color.LightGray.copy(0.2F),
                    modifier = Modifier
                        .height(1.5.dp)
                        .clip(AbsoluteRoundedCornerShape(50))
                )
            }
        }
    }

    val audioManager =
        LocalContext.current.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    audioManager.setStreamVolume(
        AudioManager.STREAM_MUSIC,
        currentVolumeValue.value,
        0
    )
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
private fun BrightnessContainer(modifier: Modifier) {
    AnimatedVisibility(
        visible = showBrightnessControllerContainer.value, modifier = modifier,
        enter = slideInVertically(initialOffsetY = { -it }),
        exit = slideOutVertically(targetOffsetY = { -it })
    ) {
        Column(modifier = modifier.padding(top = 35.dp)) {
            Spacer(
                modifier = Modifier
                    .statusBarsHeight()
            )
            Row(
                modifier = modifier
                    .background(Color.Black.copy(0.2f), shape = RoundedCornerShape(50))
                    .width(200.dp)
                    .height(30.dp)
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val icon = when (currentBrightnessValue.value) {
                    in 0.0..0.3 -> R.drawable.ic_brightness_low
                    in 0.31..0.6 -> R.drawable.ic_brightness_medium
                    else -> R.drawable.ic_brightness_high
                }
                AnimatedContent(targetState = icon, transitionSpec = {
                    fadeIn(animationSpec = tween(durationMillis = 200)) with
                            fadeOut(animationSpec = tween(durationMillis = 300))
                }) { targetState ->
                    Icon(
                        painter = painterResource(id = targetState),
                        contentDescription = null,
                        tint = Color.LightGray,
                        modifier = Modifier
                            .size(25.dp)
                            .padding(end = 5.dp)
                    )
                }

                LinearProgressIndicator(
                    progress = currentBrightnessValue.value,
                    color = Color.LightGray,
                    backgroundColor = Color.LightGray.copy(0.2F),
                    modifier = Modifier
                        .height(1.5.dp)
                        .clip(AbsoluteRoundedCornerShape(50))
                )
            }
        }
    }

    val activity = LocalContext.current as Activity
    val attributes = activity.window.attributes
    attributes.screenBrightness = currentBrightnessValue.value
    activity.window.attributes = attributes
}

@Composable
private fun ContentSeekContainer(modifier: Modifier) {
    AnimatedVisibility(
        visible = showSeekContainer.value, modifier = modifier, enter = fadeIn(),
        exit = fadeOut()
    ) {
        Row(
            modifier = modifier
                .background(
                    Color.Black.copy(0.2F),
                    shape = RoundedCornerShape(50)
                )
                .height(40.dp)
                .padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${Utils.formatVideoTime(if (centerProgressValue.value.first < 0) 0 else centerProgressValue.value.first)} / ${
                    Utils.formatVideoTime(centerProgressValue.value.second)
                }", color = Color.LightGray, fontSize = 30.sp, fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun ContentControllerContainer(modifier: Modifier, mediaPlayer: AbstractPlayerController) {
    AnimatedVisibility(
        visible = showLoading.value,
        modifier = modifier,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        com.github.imovie.ui.widget.LottieAnimation(
            rawRes = R.raw.video_loading
        )
    }

    AnimatedVisibility(
        visible = showPlayButton.value, modifier = modifier,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        IconButton(onClick = {
            togglePlay(mediaPlayer = mediaPlayer)
        }, modifier = Modifier.allowInterceptTouchEvent()) {
            val icon =
                if (isPlaying.value) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play
            Crossfade(icon, animationSpec = tween(800)) { target ->
                Icon(
                    painter = painterResource(id = target),
                    contentDescription = null,
                    tint = Color.LightGray,
                    modifier = Modifier.size(50.dp)
                )
            }
        }
    }

    AnimatedVisibility(
        visible = showReplay.value,
        modifier = modifier
            .allowInterceptTouchEvent(),
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        TextButton(
            colors = ButtonDefaults.buttonColors(backgroundColor = Color.Black.copy(0.5F)),
            shape = AbsoluteRoundedCornerShape(50),
            onClick = {
                showReplay.value = false
                mediaPlayer.replay()
            },
            modifier = Modifier
                .background(Color.Black.copy(0.2F), shape = AbsoluteRoundedCornerShape(50))
                .clip(AbsoluteRoundedCornerShape(50))
        ) {
            Icon(
                painterResource(id = R.drawable.ic_replay),
                contentDescription = null,
                tint = MaterialTheme.colors.onPrimary,
                modifier = Modifier.size(30.dp)
            )
            Text(
                text = "重新播放",
                color = Color.LightGray,
                fontSize = 18.sp,
                modifier = Modifier.padding(start = 5.dp)
            )
        }
    }

    AnimatedVisibility(
        visible = showError.value,
        modifier = modifier.allowInterceptTouchEvent(),
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize(), contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                TextButton(colors = ButtonDefaults.buttonColors(
                    backgroundColor = Color.Black.copy(
                        0.5F
                    )
                ),
                    shape = AbsoluteRoundedCornerShape(50),
                    onClick = {
                        mediaPlayer.replay()
                    }) {
                    Text(text = "播放出错，请重试", color = Color.LightGray, fontSize = 16.sp)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painterResource(id = R.drawable.ic_tips),
                        contentDescription = null,
                        tint = MaterialTheme.colors.onPrimary.copy(0.5F),
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "可以尝试切换网络后再重试哦~",
                        color = MaterialTheme.colors.onPrimary.copy(0.5F),
                        fontSize = 10.sp
                    )
                }
            }
        }
    }
}

@SuppressLint("UnrememberedMutableState")
@Composable
private fun BottomControllerContainer(modifier: Modifier, mediaPlayer: AbstractPlayerController) {

    val length by mutableStateOf(mediaPlayer.length)

    val currentTime = remember { mutableStateOf(Utils.formatVideoTime(0L)) }
    val totalTime = mutableStateOf(Utils.formatVideoTime(length))

    val currentProgress = remember { mutableStateOf(0L) }
    val totalProgress = mutableStateOf(length.let { if (it < 0) 0 else it })

    mediaPlayer.setEventListener {
        when (it) {
            PlayerState.IDLE, PlayerState.Prepare -> {
                showLoading.value = true
            }
            PlayerState.Buffering -> {
                showLoading.value = true
                showError.value = false
                showReplay.value = false
                totalProgress.value = length
                totalTime.value = Utils.formatVideoTime(length)
            }
            PlayerState.Playing -> {
                showError.value = false
                if (!isPlaying.value) {
                    isPlaying.value = true
                }
            }
            is PlayerState.Changed -> {
                showLoading.value = false
                if (!isPlaying.value) {
                    isPlaying.value = true
                }
                showError.value = false
                showReplay.value = false
                currentTime.value = Utils.formatVideoTime(it.value)
                if (!isDraggingProgress.value) {
                    currentProgress.value = it.value
                }
            }
            PlayerState.Paused -> {
                showLoading.value = false
                isPlaying.value = false
            }
            PlayerState.Stopped -> {
                showLoading.value = false
            }
            PlayerState.Error -> {
                showReplay.value = false
                showLoading.value = false
                showError.value = true
            }
            PlayerState.Completed -> {
                showReplay.value = true
                showLoading.value = false
            }
        }
    }
    AnimatedVisibility(
        visible = showBottomControllerContainer.value,
        modifier = modifier,
        enter = slideInVertically(initialOffsetY = { it }),
        exit = slideOutVertically(targetOffsetY = { it })
    ) {
        val horizontalPadding = if (isPortrait.value) 0.dp else 10.dp
        Row(
            modifier = modifier
                .background(
                    brush = Brush.verticalGradient(
                        arrayListOf(
                            Color.Black.copy(0F),
                            Color.Black.copy(0.1F),
                            Color.Black.copy(0.2F),
                            Color.Black.copy(0.3F),
                            Color.Black.copy(0.4F),
                            Color.Black.copy(0.5F),
                        )
                    )
                )
                .padding(
                    top = 10.dp,
                    bottom = if (isPortrait.value) 5.dp else 15.dp,
                    start = horizontalPadding,
                    end = horizontalPadding
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = currentTime.value,
                color = Color.White.copy(0.5F),
                fontSize = 12.sp,
                textAlign = TextAlign.Justify,
                modifier = Modifier
                    .padding(start = 10.dp, end = 5.dp, bottom = 2.dp)
                    .sizeIn(minWidth = 30.dp, maxWidth = 80.dp)
            )
            val progressAnimation by animateFloatAsState(
                targetValue = 0F.coerceAtLeast(currentProgress.value.toFloat()),
                animationSpec = tween(
                    durationMillis = if (isDraggingProgress.value) 0 else 300,
                    easing = FastOutSlowInEasing
                )
            )

            HorizontalSlider(
                value = progressAnimation,
                onValueChange = {
                    if (!showBottomControllerContainer.value) {
                        showBottomControllerContainer.value = true
                    }
                    isDraggingProgress.value = true
                    currentProgress.value = it.toLong()
                },
                thumbSizeInDp = DpSize(10.dp, 10.dp),
                onValueChangeFinished = {
                    mediaPlayer.seekTo(currentProgress.value)
                    isDraggingProgress.value = false
                    startTimedHideTask()
                },
                valueRange = 0f..0F.coerceAtLeast(totalProgress.value.toFloat()),
                steps = 0,
                modifier = Modifier
                    .weight(1F)
                    .heightIn(min = 2.dp, max = 2.dp),
                track = { p1, p2, p3, p4, p5 ->
                    DefaultTrack(
                        p1,
                        p2,
                        p3,
                        p4,
                        p5,
                        colorTrack = Color.LightGray.copy(0.2F),
                        colorProgress = Color.LightGray.copy(0.7F)
                    )
                },
                thumb = { p1, p2, p3, p4, p5 ->
                    DefaultThumb(
                        p1,
                        p2,
                        p3,
                        p4,
                        p5,
                        color = Color.LightGray
                    )
                }
            )
            Text(
                text = totalTime.value,
                color = Color.White.copy(0.5F),
                fontSize = 12.sp,
                textAlign = TextAlign.Justify,
                modifier = Modifier
                    .padding(
                        start =
                        5.dp, end = 10.dp, bottom = 2.dp
                    )
                    .sizeIn(minWidth = 30.dp, maxWidth = 80.dp)
            )

            val context = LocalContext.current
            IconButton(
                onClick = {
                    context.let {
                        it as Activity
                    }.let {
                        if (it.requestedOrientation == ActivityInfo.SCREEN_ORIENTATION_PORTRAIT || it.requestedOrientation == ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED) {
                            isPortrait.value = false
                            it.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                        } else {
                            isPortrait.value = true
                            it.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                        }
                    }
                }, modifier = Modifier
                    .padding(end = 10.dp)
                    .size(20.dp)
            ) {
                Icon(
                    painterResource(id = if (isPortrait.value) R.drawable.ic_fullscreen else R.drawable.ic_smallscreen),
                    contentDescription = null,
                    tint = Color.White.copy(0.5F)
                )
            }
        }
    }

    AnimatedVisibility(
        visible = !showBottomControllerContainer.value, modifier = modifier,
        enter = slideInVertically(initialOffsetY = { it }),
        exit = slideOutVertically(targetOffsetY = { it })
    ) {
        val progressAnimation by animateFloatAsState(
            targetValue = currentProgress.value.toFloat() / totalProgress.value.toFloat(),
            animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing)
        )
        LinearProgressIndicator(
            progress = progressAnimation,
            modifier = modifier
                .fillMaxWidth()
                .height(0.5.dp)
                .clip(RoundedCornerShape(20.dp)),
            color = Color.LightGray.copy(0.5F),
            backgroundColor = Color.DarkGray.copy(0.5F)
        )
    }
}

@Composable
private fun LockControllerContainer(modifier: Modifier) {
    AnimatedVisibility(
        visible = showLockContainer.value && !isPortrait.value,
        modifier = modifier
            .padding(if (isPortrait.value) 5.dp else 30.dp)
            .allowInterceptTouchEvent(),
        enter = slideInHorizontally(initialOffsetX = { -it }),
        exit = slideOutHorizontally(targetOffsetX = { -it })
    ) {
        IconButton(onClick = {
            lockedStatus.value = !lockedStatus.value
            if (lockedStatus.value) {
                resetState(true)
            } else {
                showAllViews()
            }
        }) {
            Icon(
                painterResource(id = if (lockedStatus.value) R.drawable.ic_lock else R.drawable.ic_unlock),
                contentDescription = null,
                modifier = Modifier.size(30.dp),
                tint = Color.White.copy(0.5F)
            )
        }
    }
}

@Composable
private fun ScaleControllerContainer(modifier: Modifier, mediaPlayer: AbstractPlayerController) {
    val checkedIndex = remember {
        mutableStateOf(0)
    }
    if (showScaleContainer.value) {
        resetState(false)
    }
    AnimatedVisibility(
        visible = showScaleContainer.value, modifier = modifier,
        enter = slideInHorizontally(initialOffsetX = { it }),
        exit = slideOutHorizontally(targetOffsetX = { it })
    ) {
        LazyColumn(
            modifier = Modifier
                .allowInterceptTouchEvent()
                .background(Color.Black.copy(0.5f))
                .width(110.dp)
                .padding(
                    top = if (isPortrait.value) 40.dp else 20.dp,
                    bottom = 20.dp,
                    start = 10.dp,
                    end = 10.dp
                )
                .fillMaxHeight(),
            verticalArrangement = Arrangement.Center
        ) {
            items(videoScaleList.size) { index ->
                VideoCustomItem(
                    title = videoScaleList[index].description,
                    checkedIndex.value == index
                ) {
                    mediaPlayer.videoScale = videoScaleList[index]
                    showScaleContainer.value = false
                    checkedIndex.value = index
                    startTimedHideTask()
                }
            }
        }
    }
}

@Composable
private fun RateControllerContainer(modifier: Modifier, mediaPlayer: AbstractPlayerController) {
    val checkedIndex = remember {
        mutableStateOf(1)
    }
    if (showRateContainer.value) {
        resetState(false)
    }
    AnimatedVisibility(
        visible = showRateContainer.value, modifier = modifier,
        enter = slideInHorizontally(initialOffsetX = { it }),
        exit = slideOutHorizontally(targetOffsetX = { it })
    ) {
        LazyColumn(
            modifier = Modifier
                .allowInterceptTouchEvent()
                .background(Color.Black.copy(0.5f))
                .width(110.dp)
                .padding(
                    top = if (isPortrait.value) 40.dp else 20.dp,
                    bottom = 20.dp,
                    start = 10.dp,
                    end = 10.dp
                )
                .fillMaxHeight(),
            verticalArrangement = Arrangement.Center
        ) {
            items(videoRateList.size) { index ->
                VideoCustomItem(
                    videoRateList[index].description,
                    checkedIndex.value == index
                ) {
                    mediaPlayer.rate = videoRateList[index].value
                    showRateContainer.value = false
                    checkedIndex.value = index
                    startTimedHideTask()
                }
            }
        }
    }
}

@Composable
private fun VideoCustomItem(title: String, isChecked: Boolean, onClick: () -> Unit) {
    TextButton(
        onClick = { onClick() },
        Modifier
            .height(40.dp)
            .fillMaxWidth()
    ) {
        Text(
            text = title,
            color = Color.White.copy(0.5F),
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
        Icon(
            Icons.Outlined.Check,
            contentDescription = null,
            tint = Color.White.copy(if (isChecked) 0.5f else 0f)
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SerialContainer(
    urls: List<String>?,
    modifier: Modifier,
    mediaPlayer: AbstractPlayerController,
) {
    if (showSerialContainer.value) {
        resetState(false)
    }
    AnimatedVisibility(
        visible = showSerialContainer.value, modifier = modifier,
        enter = slideInHorizontally(initialOffsetX = { it }),
        exit = slideOutHorizontally(targetOffsetX = { it })
    ) {
        LazyVerticalGrid(
            cells = GridCells.Fixed(4),
            modifier = Modifier
                .allowInterceptTouchEvent()
                .background(Color.Black.copy(0.6f))
                .width(270.dp)
                .fillMaxHeight()
                .padding(top = 20.dp, bottom = 10.dp),
            content = {
                items(urls?.size ?: 0) { index ->
                    val isChecked = mediaPlayer.playIndex.value == index
                    Card(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                        contentColor = if (isChecked) Color.DarkGray else Color.Gray,
                        backgroundColor = if (isChecked) Color.White.copy(0.6F) else Color.LightGray.copy(
                            0.3F
                        ),
                        elevation = 0.dp
                    ) {
                        Column(
                            Modifier
                                .height(35.dp)
                                .width(35.dp)
                                .clickable {
                                    showSerialContainer.value = false
                                    mediaPlayer.playIndex.value = index
                                    mediaPlayer
                                        .play(Uri.parse(urls?.get(index = index) ?: ""))
                                    startTimedHideTask()
                                },
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "${index + 1}",
                                fontStyle = FontStyle.Italic,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp
                            )
                        }
                    }
                }
            })
    }
}

private fun finish(context: Context) {
    context.let { it as Activity }.let {
        if (it.requestedOrientation == ActivityInfo.SCREEN_ORIENTATION_PORTRAIT || it.requestedOrientation == ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED) {
            it.finish()
        } else {
            isPortrait.value = true
            it.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
    }
}

//允许子元素拦截父元素touch事件
internal fun Modifier.allowInterceptTouchEvent(): Modifier {
    return this.pointerInput(Unit) {
        detectTransformGestures { _, _, _, _ -> }
    }
}

private fun togglePlay(mediaPlayer: AbstractPlayerController) {
    if (isPlaying.value) {
        mediaPlayer.pause()
        isPlaying.value = false
    } else {
        mediaPlayer.resume()
        isPlaying.value = true
    }
}