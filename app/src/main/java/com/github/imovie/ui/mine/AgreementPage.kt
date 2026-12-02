package com.github.imovie.ui.mine

import android.webkit.WebSettings
import android.webkit.WebView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.navigation.NavController
import com.github.imovie.ui.widget.CommonTopBar
import com.github.imovie.utils.Constant

/**
 * Copyright (C), 2020-2021, 中传互动（湖北）信息技术有限公司
 * @Author: pym
 * @Date: 2022/3/21:18:06
 * @Description:
 */
@Composable
fun AgreementPage(navController: NavController, title: String?) {
    Scaffold(
        backgroundColor = MaterialTheme.colors.background,
        topBar = {
            CommonTopBar(title ?: "") { navController.navigateUp() }
        }) {
        val webUrl = if ("APP隐私政策" == title) Constant.PRIVACY_URL else if ("免责申明" == title) {
            Constant.DISCLAIMER_URL
        } else Constant.AGREEMENT_URL
        AndroidView(modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colors.background), factory = { ctx ->
            WebView(ctx).apply {
                settings.setSupportZoom(true)
                settings.defaultFontSize = 50
                settings.useWideViewPort = true
                settings.cacheMode = WebSettings.LOAD_NO_CACHE
                loadUrl(webUrl)
            }
        })
    }
}