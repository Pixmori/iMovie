package com.github.imovie.viewmodels

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.cachedIn
import com.github.imovie.utils.Constant
import com.github.imovie.viewmodels.paging.MovieSource

/**
 * Copyright (C), 2020-2022, 中传互动（湖北）信息技术有限公司
 * Author: HeChao
 * Date: 2022/1/26 16:52
 * Description:
 */
class CategoryViewModel : ViewModel() {
    var listState: LazyListState by mutableStateOf(LazyListState())
    var category: String by mutableStateOf("全部")
    val categoryTabIndex = mutableStateOf(0)
    val areaTabIndex = mutableStateOf(0)
    val yearTabIndex = mutableStateOf(0)
    val typeTabIndex = mutableStateOf(0)
    val categoryItems = arrayListOf("全部", "电影", "电视剧", "动漫", "综艺")
    val areaItems = arrayListOf(
        "全部",
        "中国",
        "香港",
        "台湾",
        "美国",
        "韩国",
        "日本",
        "英国",
        "法国",
        "德国",
        "印度",
        "泰国",
        "俄罗斯",
        "伊朗",
        "意大利",
        "西班牙",
        "加拿大",
        "澳大利亚",
        "爱尔兰",
        "瑞典",
        "巴西",
        "丹麦",
        "其他"
    )
    val yearItems = arrayListOf(
        "全部", "2022", "2021", "2020", "2019", "2018", "2017", "2016", "2015",
        "2014", "2013-2011", "2010-2006", "2005-2000", "90年代", "80年代",
        "其他"
    )
    val typeItems = arrayListOf(
        "全部",
        "动作",
        "爱情",
        "战争",
        "犯罪",
        "科幻",
        "恐怖",
        "喜剧",
        "纪录",
        "剧情",
        "动画",
        "悬疑",
        "惊悚",
        "武侠",
        "灾难",
        "冒险",
        "奇幻",
        "其他"
    )

    val mCategoryItems by mutableStateOf(
        Pager(PagingConfig(pageSize = Constant.PAGE_SIZE, prefetchDistance = 1)) {
            MovieSource(
                categoryItems[categoryTabIndex.value],
                areaItems[areaTabIndex.value],
                yearItems[yearTabIndex.value],
                typeItems[typeTabIndex.value]
            )
        }.flow.cachedIn(viewModelScope)
    )

    val mItemsByCategory by lazy {
        Pager(PagingConfig(pageSize = Constant.PAGE_SIZE, prefetchDistance = 1)) {
            MovieSource(
                category,
                "全部",
                "全部",
                "全部"
            )
        }.flow.cachedIn(viewModelScope)
    }
}