package com.github.imovie.utils

import com.mob.MobSDK


/**
 * Copyright (C), 2020-2021, 中传互动（湖北）信息技术有限公司
 * @Author: pym
 * @Date: 2022/3/18:17:37
 * @Description:
 */
class MobSDKUtils {
    fun init() {
        MobSDK.submitPolicyGrantResult(true, null)
    }
}