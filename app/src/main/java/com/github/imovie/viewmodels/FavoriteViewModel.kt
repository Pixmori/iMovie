package com.github.imovie.viewmodels

import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.cachedIn
import com.github.imovie.entities.FavoriteBean
import com.github.imovie.entities.MovieBean
import com.github.imovie.utils.Constant
import com.github.imovie.viewmodels.paging.FavoriteSource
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
class FavoriteViewModel : BaseViewModel() {
    fun insert(movieBean: MovieBean?) {
        movieBean?.let {
            val favoriteBean =
                FavoriteBean(
                    id = it.id,
                    movie = Gson().toJson(it)
                )
            launch {
                db.favoriteDao().apply {
                    get(favoriteBean.id).first()?.let {
                        this.update(favoriteBean.apply { createTime = it.createTime })
                    } ?: kotlin.run {
                        this.insert(favoriteBean)
                    }
                }
            }
        }
    }

    val favoriteList by lazy {
        Pager(PagingConfig(pageSize = Constant.PAGE_SIZE, prefetchDistance = 0)) {
            FavoriteSource()
        }.flow.cachedIn(viewModelScope)
    }

    fun isCollected(id: Long): Flow<Boolean> {
        return flow {
            emit(value = db.favoriteDao().get(id).first() != null)
        }.flowOn(Dispatchers.IO)
    }

    fun delete(id: Long) {
        launch { db.favoriteDao().apply { get(id).first()?.let { delete(it) } } }
    }

    fun delete(bean: FavoriteBean) {
        launch { db.favoriteDao().delete(bean = bean) }
    }


    fun clearAll() {
        launch { db.favoriteDao().deleteAll() }
    }
}