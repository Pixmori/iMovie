package com.github.imovie.repo.network

import java.io.Serializable

/**
 * Copyright (C), 2020-2021, 中传互动（湖北）信息技术有限公司
 * @Author: pym
 * @Date: 2021/5/18 17:13
 * @Description:
 */
class BaseResponse<T> : Serializable {
    var data: T? = null
    var code: Int = 0
    var msg: String = ""
    fun isSuccess(): Boolean = code == 0
}