package com.github.imovie.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.navigation.NavHostController
import okhttp3.internal.and
import java.io.File
import java.security.MessageDigest
import java.security.NoSuchAlgorithmException

/**
 * Copyright (C), 2020-2022, 中传互动（湖北）信息技术有限公司
 * Author: HeChao
 * Date: 2022/3/29 9:46
 * Description:
 */
fun String.md5(): String {
    val hash: ByteArray = try {
        MessageDigest.getInstance("MD5").digest(this.toByteArray())
    } catch (e: NoSuchAlgorithmException) {
        throw RuntimeException("NoSuchAlgorithmException", e)
    }
    val hex = StringBuilder(hash.size * 2)
    hash.forEach {
        if (it and 0xFF < 0x10) hex.append(0)
        hex.append(Integer.toHexString(it and 0xff))
    }
    return hex.toString()
}

fun File.merger(file: File) {
    if (file.isFile && file.exists()) {
        appendBytes(file.inputStream().readBytes())
    }
}

val LocalNavHostController = staticCompositionLocalOf<NavHostController> {
    error("CompositionLocal NavHostController not present")
}

@Composable
fun ProvideNavHostController(
    navHostController: NavHostController,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalNavHostController provides navHostController) {
        content()
    }
}