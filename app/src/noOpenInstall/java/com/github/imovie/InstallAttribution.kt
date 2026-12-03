package com.github.imovie

import android.app.Application
import android.content.Intent

@Suppress("UNUSED_PARAMETER")
internal class InstallAttribution(onData: (String) -> Unit) {
    fun onCreate(intent: Intent?) = Unit
    fun onNewIntent(intent: Intent?) = Unit
    fun onDestroy() = Unit

    companion object {
        fun init(application: Application) = Unit
    }
}
