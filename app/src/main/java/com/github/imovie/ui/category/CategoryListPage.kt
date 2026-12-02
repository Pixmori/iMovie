package com.github.imovie.ui.category

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.GridCells
import androidx.compose.foundation.lazy.GridItemSpan
import androidx.compose.foundation.lazy.LazyVerticalGrid
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import com.github.imovie.ui.widget.CommonTopBar
import com.github.imovie.ui.widget.FooterLoading
import com.github.imovie.ui.widget.HeaderLoading
import com.github.imovie.ui.widget.PagePlaceholder
import com.github.imovie.utils.LocalNavHostController
import com.github.imovie.viewmodels.CategoryViewModel

/**
 * Copyright (C), 2020-2022, 中传互动（湖北）信息技术有限公司
 * Author: HeChao
 * Date: 2022/1/26 10:02
 * Description:
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CategoryListPage(
    title: String? = null,
    category: String? = null
) {
    var navController = LocalNavHostController.current
    Scaffold(topBar = {
        CommonTopBar(
            title = title ?: navController.previousBackStackEntry?.arguments?.getString("title")
            ?: ""
        ) { navController.navigateUp() }
    }, backgroundColor = MaterialTheme.colors.background) {
        val PLACEHOLDER_COUNT = 12
        val viewModel: CategoryViewModel = viewModel()
        viewModel.category = category.toString()
        val lazyMovieItems = viewModel.mItemsByCategory.collectAsLazyPagingItems()
        val scrollState = rememberLazyListState()

        Box {
            LazyVerticalGrid(
                cells = GridCells.Fixed(3),
                contentPadding = PaddingValues(5.dp),
                state = scrollState
            ) {
                val count =
                    if (lazyMovieItems.itemCount == 0) PLACEHOLDER_COUNT else lazyMovieItems.itemCount
                items(count, span = {
                    GridItemSpan(1)
                }) { item ->
                    if (lazyMovieItems.itemCount == 0) {
                        VideoItem(movieBean = null, navController = navController)
                    } else {
                        lazyMovieItems[item]?.apply {
                            VideoItem(movieBean = this, navController = navController)
                        }
                    }
                }
                lazyMovieItems.apply {
                    when (loadState.append) {
                        is LoadState.Loading -> {
                            item(span = { GridItemSpan(3) }) { FooterLoading() }
                        }
                        else -> {}
                    }
                }
            }
            if (lazyMovieItems.itemCount <= PLACEHOLDER_COUNT) {
                PagePlaceholder {
                    lazyMovieItems.refresh()
                }
            }
        }
        HeaderLoading(
            empty = lazyMovieItems.itemCount == 0,
            emptyContent = {
//                CenterLoading()
            },
            loading = lazyMovieItems.loadState.refresh is LoadState.Loading,
            onRefresh = {
                lazyMovieItems.refresh()
            },
            content = {
            })
    }
}