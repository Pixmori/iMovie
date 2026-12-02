package com.github.imovie.viewmodels

import com.github.imovie.entities.LocalMovieBean
import com.github.imovie.entities.MovieBean
import com.google.gson.Gson

/**
 * Copyright (C), 2020-2022, 中传互动（湖北）信息技术有限公司
 * Author: HeChao
 * Date: 2022/3/29 15:07
 * Description:
 */
class LocalViewModel : BaseViewModel() {

    fun insert(movieBean: MovieBean?, time: Long = 0, length: Long = 0, serial: Int = 0) {
        movieBean?.let {
            val localMovieBean =
                LocalMovieBean(
                    id = it.id,
                    movie = Gson().toJson(it),
                    time = time,
                    length = length,
                    serial = serial
                )
            launch {
//                db.localMovieDao().apply {
//                    get(localMovieBean.id).first()?.let {
//                        update(localMovieBean.apply { createTime = it.createTime })
//                    } ?: kotlin.run {
//                        insert(localMovieBean)
//                    }
//                }
            }
        }
    }

//    val favoriteList: Flow<PagingData<LocalMovieBean>> =
//        getPager(LocalMovieSource.QUERY_TYPE_FAVORITE)
//
//    val historyList: Flow<PagingData<LocalMovieBean>> = getPager()
//
//    private fun getPager(type: Int = LocalMovieSource.QUERY_TYPE_HISTORY): Flow<PagingData<LocalMovieBean>> =
//        Pager(
//            PagingConfig(
//                pageSize = Constant.PAGE_SIZE,
//                enablePlaceholders = true,
//                maxSize = 200
//            )
//        ) {
//            LocalMovieSource(type)
//        }.flow

//    fun get(id: Long): Flow<LocalMovieBean?> {
//        return flow {
//            emit(value = db.localMovieDao().get(id).first())
//        }.flowOn(Dispatchers.IO)
//    }
//
//    fun isCollected(id: Long): Flow<Boolean> {
//        return flow {
//            emit(value = db.localMovieDao().get(id).first()?.isCollected() == true)
//        }.flowOn(Dispatchers.IO)
//    }
//
//    fun isDownloading(id: Long): Flow<Boolean> {
//        return flow {
//            emit(value = db.localMovieDao().get(id).first()?.isDownloaded() == true)
//        }.flowOn(Dispatchers.IO)
//    }
//
//    fun collect(id: Long, collection: Boolean) {
//        launch {
//            db.localMovieDao().apply {
//                get(id).first()?.let {
//                    update(bean = it.apply {
//                        collectStatus = if (collection) 1 else 0;createTime = it.createTime
//                    })
//                }
//            }
//        }
//    }
//
//    fun delete(bean: LocalMovieBean) {
//        launch { db.localMovieDao().delete(bean = bean) }
//    }
//
//    fun delete(id: Long) {
//        launch { db.localMovieDao().apply { get(id).first()?.let { delete(it) } } }
//    }
}