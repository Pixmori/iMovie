//package com.github.imovie.viewmodels.paging
//
//import androidx.paging.PagingSource
//import androidx.paging.PagingState
//import com.github.imovie.entities.LocalMovieBean
//import com.github.imovie.repo.db.AppDatabase
//import com.github.imovie.utils.Utils
//
///**
// * Copyright (C), 2020-2022, 中传互动（湖北）信息技术有限公司
// * Author: HeChao
// * Date: 2022/3/22 11:37
// * Description:
// */
//class LocalMovieSource(private val queryType: Int = QUERY_TYPE_HISTORY) :
//    PagingSource<Int, LocalMovieBean>() {
//
//    companion object {
//        const val QUERY_TYPE_HISTORY = 0
//        const val QUERY_TYPE_FAVORITE = 1
//    }
//
//    override fun getRefreshKey(state: PagingState<Int, LocalMovieBean>): Int? {
//        return null
//    }
//
//    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, LocalMovieBean> {
//        return try {
//            when (queryType) {
//                QUERY_TYPE_FAVORITE -> /*收藏列表*/
//                    AppDatabase.getInstance(Utils.getApplication()).localMovieDao().getFavoriteList()
//                        .load(params = params)
//
//                else -> /*播放历史*/
//                    AppDatabase.getInstance(Utils.getApplication()).localMovieDao().getAll()
//                        .load(params = params)
//            }
//        } catch (e: Exception) {
//            LoadResult.Error(e)
//        }
//    }
//}