package com.github.imovie.utils

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.mutableStateOf
import com.zchd.core.utils.NetworkUtil

/**
 * Copyright (C), 2020-2022, 中传互动（湖北）信息技术有限公司
 * Author: HeChao
 * Date: 2022/4/14 15:45
 * Description:
 */
internal val LocalConnectionState = compositionLocalOf {
    val state = mutableStateOf(Triple(first = NetworkUtil.isNetworkConnected(Utils.getApplication())/*网络是否连接*/,
        second = NetworkUtil.isWifiConnected(Utils.getApplication())/*是否为wifi*/,
        third = false)/*网络是否恢复*/)
    NetworkUtil.registerListener(Utils.getApplication()) {
        state.runCatching {
            value = it
        }
    }
    state
}
