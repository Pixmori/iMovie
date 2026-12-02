package com.github.imovie.viewmodels.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.github.imovie.entities.FavoriteBean
import com.github.imovie.repo.db.AppDatabase
import com.github.imovie.utils.Utils

/**
 * Copyright (C), 2020-2022, 中传互动（湖北）信息技术有限公司
 * Author: HeChao
 * Date: 2022/3/22 11:37
 * Description:
 */
class FavoriteSource :
    PagingSource<Int, FavoriteBean>() {
    override fun getRefreshKey(state: PagingState<Int, FavoriteBean>): Int? {
        return null
    }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, FavoriteBean> {
        return try {
            AppDatabase.getInstance(Utils.getApplication()).favoriteDao().getAll()
                .load(params = params)
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }
}