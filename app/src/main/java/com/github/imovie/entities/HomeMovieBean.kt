package com.github.imovie.entities

/**
 * Copyright (C), 2020-2021, 中传互动（湖北）信息技术有限公司
 * @Author: pym
 * @Date: 2022/3/17:14:21
 * @Description:
 */
data class HomeMovieBean(
    val todayMovieList: List<MovieBean>,
    val hotMovieList: List<MovieBean>
) {
}