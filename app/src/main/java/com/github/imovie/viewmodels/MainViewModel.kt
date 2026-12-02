package com.github.imovie.viewmodels

import androidx.lifecycle.ViewModel
import com.github.imovie.entities.AppConfig
import com.github.imovie.repo.Retrofit
import com.github.imovie.repo.network.request
import com.github.imovie.utils.Constant
import com.github.imovie.utils.DataSaver

/**
 * Copyright (C), 2020-2022, 中传互动（湖北）信息技术有限公司
 * Author: HeChao
 * Date: 2022/1/27 10:25
 * Description:
 */
class MainViewModel : ViewModel() {
    fun initAppConfig() {
        request<AppConfig> {
            isLoading { false }
            load { Retrofit.INSTANCE.getAppConfig() }
            onSuccess {
                DataSaver.INSTANCE.saveData(Constant.APP_CONFIG, it)
            }
        }
    }
}