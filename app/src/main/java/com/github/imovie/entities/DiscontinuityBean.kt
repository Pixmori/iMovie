package com.github.imovie.entities

/**
 * Copyright (C), 2020-2022, 中传互动（湖北）信息技术有限公司
 * Author: HeChao
 * Date: 2022/3/29 10:22
 * Description:
 */
data class DiscontinuityBean(
    val url: String,
    var method: String? = null,
    var key: ByteArray? = byteArrayOf(),
    var keyUrl: String? = null,
    var iv: ByteArray = byteArrayOf(),
    var sliceUrlList: ArrayList<String> = arrayListOf<String>(),
    var sliceFileList: ArrayList<String> = arrayListOf<String>(),
)