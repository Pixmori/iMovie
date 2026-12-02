package com.github.imovie.entities

/**
 * Copyright (C), 2020-2022, 中传互动（湖北）信息技术有限公司
 * Author: HeChao
 * Date: 2022/3/25 11:56
 * Description:
 */
data class BatteryBean(var status: Int, var battery: Double) {
    fun isCharging(): Boolean = status == 2
}