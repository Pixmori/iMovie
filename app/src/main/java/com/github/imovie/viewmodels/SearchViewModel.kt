package com.github.imovie.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.cachedIn
import com.github.imovie.entities.MovieBean
import com.github.imovie.repo.Retrofit
import com.github.imovie.repo.network.request
import com.github.imovie.utils.Constant
import com.github.imovie.viewmodels.paging.SearchMovieSource

/**
 * Copyright (C), 2020-2021, 中传互动（湖北）信息技术有限公司
 * @Author: pym
 * @Date: 2022/3/17:09:40
 * @Description:
 */
class SearchViewModel : ViewModel() {
    val keyWords = mutableStateOf("")
    var hotSearchList: ArrayList<MovieBean>? by mutableStateOf(null)
    val searchItems by lazy {
        Pager(PagingConfig(pageSize = Constant.PAGE_SIZE, prefetchDistance = 1)) {
            SearchMovieSource(keyWords.value)
        }.flow.cachedIn(viewModelScope)
    }

    fun getHotSearchList() {
        request<ArrayList<MovieBean>> {
            isLoading { false }
            load { Retrofit.INSTANCE.getHotSearchList() }
            onSuccess {
                hotSearchList = it
            }
        }
    }

}