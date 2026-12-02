package com.github.imovie.ui.activities

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material.Surface
import androidx.compose.ui.graphics.Color
import androidx.core.view.WindowCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.github.imovie.R
import com.github.imovie.ui.Splash
import com.github.imovie.ui.theme.IMovieTheme
import com.github.imovie.viewmodels.MainViewModel
import com.google.accompanist.insets.ProvideWindowInsets

/**
 * Copyright (C), 2020-2022, 中传互动（湖北）信息技术有限公司
 * Author: HeChao
 * Date: 2022/4/20 19:05
 * Description:
 */
class SplashActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
//        installSplashScreen()
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)

        setContent {
            val viewModel: MainViewModel = viewModel()
            viewModel.initAppConfig()
            IMovieTheme(true) {
                ProvideWindowInsets {
                    Surface(color = Color.Transparent) {
                        Splash(onClose = { finish() }) {
                            startActivity(Intent(this, MainActivity::class.java))
                            finish()
                        }
                    }
                }
            }
        }
    }

    override fun finish() {
        super.finish()
        overridePendingTransition(0, R.anim.fade_out)
    }
}