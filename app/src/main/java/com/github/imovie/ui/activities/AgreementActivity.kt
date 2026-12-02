package com.github.imovie.ui.activities

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.webkit.WebSettings
import android.webkit.WebView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Scaffold
import androidx.compose.material.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import com.github.imovie.ui.theme.IMovieTheme
import com.github.imovie.ui.widget.CommonTopBar
import com.github.imovie.utils.ThemeManager
import com.google.accompanist.insets.ProvideWindowInsets
import com.google.accompanist.insets.statusBarsHeight
import com.google.accompanist.systemuicontroller.rememberSystemUiController

/**
 * Copyright (C), 2020-2021, 中传互动（湖北）信息技术有限公司
 * @Author: pym
 * @Date: 2022/4/1:10:59
 * @Description:
 */
class AgreementActivity : ComponentActivity() {
    val title get() = intent.getStringExtra("title") ?: ""
    val webUrl get() = intent.getStringExtra("url") ?: ""

    companion object {
        fun start(context: Context, title: String, url: String) {
            context.startActivity(
                Intent(
                    context,
                    AgreementActivity::class.java
                ).putExtra("title", title).putExtra("url", url)
            )
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContent {
            IMovieTheme(ThemeManager.isDarkThemeMode(this)) {
                ProvideWindowInsets {
                    rememberSystemUiController().run {
                        setStatusBarColor(
                            Color.Transparent,
                            darkIcons = MaterialTheme.colors.isLight
                        )
                        setNavigationBarColor(Color.Transparent)
                    }
                    Surface(color = MaterialTheme.colors.background) {
                        Column {
//                            Spacer(
//                                modifier = Modifier
//                                    .statusBarsHeight()
//                                    .fillMaxWidth()
//                            )

                            Scaffold(
                                topBar = {
                                    CommonTopBar(title) { finish() }
                                }) {
                                AndroidView(modifier = Modifier
                                    .fillMaxSize()
                                    .background(MaterialTheme.colors.background), factory = { ctx ->
                                    WebView(ctx).apply {
                                        settings.useWideViewPort = true
                                        settings.defaultFontSize = 50
                                        settings.defaultFontSize
                                        settings.cacheMode = WebSettings.LOAD_NO_CACHE
                                        settings.javaScriptEnabled = true
                                        setBackgroundColor(0)
                                        loadUrl(webUrl)
                                    }
                                })
                            }
                        }
                    }
                }
            }
        }
    }
}