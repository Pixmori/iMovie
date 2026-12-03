package com.github.imovie.utils

import cn.smssdk.EventHandler
import cn.smssdk.SMSSDK
import com.github.imovie.App
import com.mob.MobSDK


/**
 * Copyright (C), 2020-2021, 中传互动（湖北）信息技术有限公司
 * @Author: pym
 * @Date: 2022/3/21:10:12
 * @Description:
 */
class MobSmSS {
    private var onVerCodeResult: ((Int, String) -> Unit)? = null

    companion object {
        val INSTANCE: MobSmSS by lazy { MobSmSS() }
    }

    fun init() {
        MobSDK.submitPolicyGrantResult(true, null)
        MobSDK.init(App.INSTANCE)
    }

    fun registerEventHandler(result: (Int, String) -> Unit) {
        this.onVerCodeResult = result
        SMSSDK.registerEventHandler(eventHandler)
    }

    fun unregisterEventHandler() {
        onVerCodeResult = null
        SMSSDK.unregisterEventHandler(eventHandler)
    }

    fun getVerCode(mobile: String) {
        SMSSDK.getVerificationCode("86", mobile)
    }

    fun submitVerCode(mobile: String, code: String) {
        SMSSDK.submitVerificationCode("86", mobile, code)
    }

    private var eventHandler: EventHandler = object : EventHandler() {
        override fun afterEvent(event: Int, result: Int, data: Any) {
            Logger.i("$event>>>$result>>>>$data")
            if (event == SMSSDK.EVENT_GET_VERIFICATION_CODE) {
                when (result) {
                    SMSSDK.RESULT_COMPLETE -> {
                        onVerCodeResult?.invoke(0, "验证发送成功，请注意查收")
                    }
                    else -> {
                        onVerCodeResult?.invoke(-1, "验证码发送失败，请稍后再试")
                    }
                }
            } else if (event == SMSSDK.EVENT_SUBMIT_VERIFICATION_CODE) {
                when (result) {
                    SMSSDK.RESULT_COMPLETE -> {
                        onVerCodeResult?.invoke(1, "验证正确")
                    }
                    else -> {
                        onVerCodeResult?.invoke(-1, "验证码输入有误")
                    }
                }
            }
        }
    }
}