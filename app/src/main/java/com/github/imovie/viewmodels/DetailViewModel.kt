package com.github.imovie.viewmodels

import androidx.compose.animation.animateColorAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import com.github.imovie.entities.HistoryBean
import com.github.imovie.entities.MovieBean
import com.github.imovie.repo.Retrofit
import com.github.imovie.repo.network.request
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

/**
 * Copyright (C), 2020-2022, 中传互动（湖北）信息技术有限公司
 * Author: HeChao
 * Date: 2022/1/27 19:59
 * Description:
 */
class DetailViewModel : BaseViewModel() {

    val isPortrait = mutableStateOf(true)
    var movieBean: MovieBean? by mutableStateOf(null)
    var movieItems: ArrayList<MovieBean>? by mutableStateOf(null)
    var historyMovieBean: HistoryBean? = null
    fun getMovieById(id: Int) {
        request<MovieBean> {
            isLoading { false }
            load { Retrofit.INSTANCE.queryMovieById(vodId = id) }
            onSuccess {
                movieBean = it
            }
        }
    }

    fun queryMovieListByVodClass(vodClass: String) {
        request<ArrayList<MovieBean>> {
            isLoading { false }
            load { Retrofit.INSTANCE.queryMovieListByVodClass(vodClass) }
            onSuccess {
                movieItems = it
            }
        }
    }

    suspend fun getHistory(id: Long): HistoryBean? {
        return flow { emit(db.historyDao().get(id).first()) }.flowOn(Dispatchers.IO).first()
    }
}