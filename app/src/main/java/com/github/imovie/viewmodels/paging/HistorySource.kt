package com.github.imovie.viewmodels.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.github.imovie.entities.HistoryBean
import com.github.imovie.repo.db.AppDatabase
import com.github.imovie.utils.Utils

/**
 * Copyright (C), 2020-2022, 中传互动（湖北）信息技术有限公司
 * Author: HeChao
 * Date: 2022/3/22 11:37
 * Description:
 */
class HistorySource :
    PagingSource<Int, HistoryBean>() {
    override fun getRefreshKey(state: PagingState<Int, HistoryBean>): Int? {
        return null
    }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, HistoryBean> {
        return try {
            AppDatabase.getInstance(Utils.getApplication()).historyDao().getAll()
                .load(params = params)
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }
}