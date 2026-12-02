package com.github.imovie.viewmodels

import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.cachedIn
import com.github.imovie.entities.HistoryBean
import com.github.imovie.entities.MovieBean
import com.github.imovie.utils.Constant
import com.github.imovie.viewmodels.paging.HistorySource
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

/**
 * Copyright (C), 2020-2022, 中传互动（湖北）信息技术有限公司
 * Author: HeChao
 * Date: 2022/3/22 11:27
 * Description:
 */
class HistoryViewModel : BaseViewModel() {
    fun insert(movieBean: MovieBean?, time: Long = 0, length: Long = 0, serial: Int = 0) {
        movieBean?.let {
            val historyBean =
                HistoryBean(
                    id = it.id,
                    movie = Gson().toJson(it),
                    time = time,
                    length = length,
                    serial = serial
                )
            launch {
                db.historyDao().apply {
                    get(historyBean.id).first()?.let {
                        update(historyBean.apply { createTime = it.createTime })
                    } ?: kotlin.run {
                        insert(historyBean)
                    }
                }
            }
        }
    }

    val historyList by lazy {
        Pager(
            PagingConfig(
                pageSize = Constant.PAGE_SIZE,
                enablePlaceholders = true,
                maxSize = 200
            )
        ) {
            HistorySource()
        }.flow.cachedIn(viewModelScope)
    }

    fun get(id: Long): Flow<HistoryBean?> {
        return flow {
            emit(value = db.historyDao().get(id).first())
        }.flowOn(Dispatchers.IO)
    }

    fun update(id: Long, time: Long, length: Long, serial: Int) {
        launch {
            db.historyDao().apply {
                get(id).first()?.let { oldBean ->
                    update(oldBean.apply {
                        this.time = time
                        this.length = length
                        this.serial = serial
                        this.updateTime = System.currentTimeMillis()
                    })
                }
            }
        }
    }

    fun delete(bean: HistoryBean) {
        launch { db.historyDao().delete(bean = bean) }
    }

    fun clearAll() {
        launch {
            db.historyDao().deleteAll()
        }
    }
}