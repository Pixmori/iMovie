package com.github.imovie.viewmodels.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.github.imovie.entities.MovieBean
import com.github.imovie.repo.Retrofit
import com.github.imovie.utils.Constant
import kotlinx.coroutines.delay

/**
 * Copyright (C), 2020-2021, 中传互动（湖北）信息技术有限公司
 * @Author: pym
 * @Date: 2022/1/26:19:36
 * @Description:
 */
class MovieSource(var type: String, var area: String, var time: String, var className: String) :
    PagingSource<Int, MovieBean>() {
    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, MovieBean> {
        return try {
            val nextPage = params.key ?: 1
            val data = Retrofit.INSTANCE.queryCategoryList(
                page = nextPage,
                type = type,
                area = area,
                time = time,
                className = className
            ).data
                ?: mutableListOf<MovieBean>()
            delay(800)
            LoadResult.Page(
                data = data,
                prevKey = if (nextPage == 1) null else nextPage - 1,
                nextKey = if (data.size < Constant.PAGE_SIZE) null else nextPage + 1
            )
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }

    override fun getRefreshKey(state: PagingState<Int, MovieBean>): Int? {
        return null
    }
}