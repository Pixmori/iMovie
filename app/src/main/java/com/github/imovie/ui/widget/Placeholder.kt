package com.github.imovie.ui.widget

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.unit.dp
import com.github.imovie.R
import com.github.imovie.utils.LocalConnectionState
import com.google.accompanist.placeholder.PlaceholderHighlight
import com.google.accompanist.placeholder.placeholder
import com.google.accompanist.placeholder.shimmer

/**
 * Copyright (C), 2020-2022, 中传互动（湖北）信息技术有限公司
 * Author: HeChao
 * Date: 2022/4/14 11:23
 * Description:
 */
fun Modifier.applyPlaceholder(visible: Boolean): Modifier = composed {
    placeholder(visible,
        color = MaterialTheme.colors.onBackground,
        highlight = PlaceholderHighlight.shimmer(MaterialTheme.colors.onPrimary.copy(0.1F))
    )
}

@Composable
fun PagePlaceholder(retry: (() -> Unit)? = null) {
    val isConnected = LocalConnectionState.current.value.first
    AnimatedVisibility(visible = !isConnected, modifier = Modifier.fillMaxSize(), enter = fadeIn(tween(300)), exit = fadeOut(tween(300))) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier
            .background(MaterialTheme.colors.background)
            .clickable { }) {
            LottieAnimation(rawRes = R.raw.network_error, modifier = Modifier.size(200.dp))
        }
    }

    if (isConnected && LocalConnectionState.current.value.third) {
        retry?.invoke()
    }
}