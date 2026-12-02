package com.github.imovie

import android.app.Application
import com.fm.openinstall.OpenInstall
import com.github.imovie.entities.AppConfig
import com.github.imovie.utils.Constant
import com.github.imovie.utils.DataSaver
import com.github.imovie.utils.MobSmSS
import com.umeng.commonsdk.UMConfigure
import com.umeng.commonsdk.utils.UMUtils

/**
 * Copyright (C), 2020-2022, 中传互动（湖北）信息技术有限公司
 * Author: HeChao
 * Date: 2022/1/27 16:33
 * Description:
 */
class App : Application() {
    companion object {
        var INSTANCE: App? = null
    }

    val appConfig: AppConfig? by lazy {
        DataSaver.INSTANCE.readData(Constant.APP_CONFIG)
    }
    var isFirst: Boolean = true
    val enabledPlay: Boolean by lazy { appConfig?.enabledPlay ?: false }

    override fun onCreate() {
        super.onCreate()
        INSTANCE = this
        initSdk()
    }

    fun initSdk() {
        val channel = UMUtils.getChannelByXML(this)
        UMConfigure.preInit(this, "62454a636adb343c47e9b34e",
            channel)
        if (DataSaver.INSTANCE.readData(Constant.IS_AGREEMENT, false)) {
            MobSmSS.INSTANCE.init()
            OpenInstall.init(this)
            UMConfigure.submitPolicyGrantResult(this, true)
            UMConfigure.setLogEnabled(false)
            UMConfigure.init(
                this,
                "62454a636adb343c47e9b34e",
                channel,
                UMConfigure.DEVICE_TYPE_PHONE,
                ""
            )
        }
    }
}