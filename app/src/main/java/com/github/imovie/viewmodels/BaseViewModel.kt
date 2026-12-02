package com.github.imovie.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.imovie.repo.db.AppDatabase
import com.github.imovie.utils.Utils
import kotlinx.coroutines.*

/**
 * Copyright (C), 2020-2022, 中传互动（湖北）信息技术有限公司
 * Author: HeChao
 * Date: 2022/3/23 15:52
 * Description:
 */
open class BaseViewModel : ViewModel() {

    protected val db: AppDatabase by lazy { AppDatabase.getInstance(Utils.getApplication()) }

    fun launch(
        thread: CoroutineDispatcher = Dispatchers.IO,
        block: suspend CoroutineScope.() -> Unit,
    ) {
        viewModelScope.launch(thread, block = block)
//        viewModelScope.launch(CoroutineExceptionHandler { _, exception ->
//            exception.printStackTrace()
//        }, block = block)
    }

    fun launchGlobal(
        thread: CoroutineDispatcher = Dispatchers.IO,
        block: suspend CoroutineScope.() -> Unit,
    ) {
        MainScope().launch(thread, block = block)
    }
}