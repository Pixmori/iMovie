package com.github.imovie.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.github.imovie.entities.HistoryBean
import com.github.imovie.entities.HomeMovieBean
import com.github.imovie.entities.MovieBean
import com.github.imovie.repo.Retrofit
import com.github.imovie.repo.network.request
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

/**
 * Copyright (C), 2020-2021, 中传互动（湖北）信息技术有限公司
 * @Author: pym
 * @Date: 2022/1/26:17:11
 * @Description:
 */
class HomeViewModel : BaseViewModel() {
    var history: MovieBean? by mutableStateOf(null)
    val isRefresh = mutableStateOf(false)
    val titles = arrayListOf("推荐", "电影", "电视剧", "动漫", "综艺")
    var banner: ArrayList<MovieBean>? by mutableStateOf(null)
    var mItems = mutableStateMapOf(Pair<String, HomeMovieBean?>("推荐", null))

    fun getBannerList() {
        request<ArrayList<MovieBean>> {
            isLoading { false }
            load { Retrofit.INSTANCE.getBanner() }
            onSuccess {
                banner = it
            }
        }
    }

    suspend fun getLaseHistory(): HistoryBean? {
        return flow { emit(db.historyDao().getLaseMovie()) }.flowOn(Dispatchers.IO).first()
    }

    fun getHomeRecommend(type: String) {
        request<HomeMovieBean> {
            isLoading { false }
            load {
                Retrofit.INSTANCE.queryMovieListByType(type)
            }
            onSuccess {
                mItems[type] = it
                launch { delay(500);isRefresh.value = false }
            }
            onFailed { _, _ ->
                isRefresh.value = false
            }
        }
    }
}