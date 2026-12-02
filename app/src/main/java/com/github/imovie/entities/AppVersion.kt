package com.github.imovie.entities

/**
 * Copyright (C), 2020-2021, 中传互动（湖北）信息技术有限公司
 * @Author: pym
 * @Date: 2022/3/22:11:27
 * @Description:
 */
data class AppVersion(
    val title: String,
    val content: String,
    val versionName: String,
    val versionCode: String,
    val forceUpdate: Boolean,
    val enabled: Boolean,
    val downloadUrl: String

) {
}