package com.github.imovie

import android.app.Application
import android.content.Intent
import com.fm.openinstall.OpenInstall
import com.fm.openinstall.listener.AppInstallAdapter
import com.fm.openinstall.listener.AppWakeUpAdapter
import com.fm.openinstall.model.AppData

internal class InstallAttribution(private val onData: (String) -> Unit) {
    private var wakeUpAdapter: AppWakeUpAdapter? = object : AppWakeUpAdapter() {
        override fun onWakeUp(appData: AppData) {
            appData.data?.let(onData)
        }
    }

    fun onCreate(intent: Intent?) {
        OpenInstall.getInstall(object : AppInstallAdapter() {
            override fun onInstall(appData: AppData) {
                appData.data?.let(onData)
            }
        })
        onNewIntent(intent)
    }

    fun onNewIntent(intent: Intent?) {
        OpenInstall.getWakeUp(intent, wakeUpAdapter)
    }

    fun onDestroy() {
        wakeUpAdapter = null
    }

    companion object {
        fun init(application: Application) {
            OpenInstall.init(application)
        }
    }
}
