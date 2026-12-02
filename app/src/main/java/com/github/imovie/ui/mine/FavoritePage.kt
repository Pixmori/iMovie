package com.github.imovie.ui.mine

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.GridCells
import androidx.compose.foundation.lazy.GridItemSpan
import androidx.compose.foundation.lazy.LazyVerticalGrid
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import com.github.imovie.R
import com.github.imovie.entities.FavoriteBean
import com.github.imovie.entities.MovieBean
import com.github.imovie.ui.widget.*
import com.github.imovie.utils.LocalNavHostController
import com.github.imovie.viewmodels.FavoriteViewModel
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState
import com.google.gson.Gson

/**
 * @PackageName : com.github.imovie.ui.mine
 * @Author : Waiting
 * @Date :   2022/2/11 14:46
 */

private val manualRefresh = mutableStateOf(false)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FavoritePage() {
    var navController = LocalNavHostController.current
    val viewModel: FavoriteViewModel = viewModel()
    val showAlertDialog = remember {
        mutableStateOf(false)
    }
    Scaffold(
        modifier=Modifier.fillMaxSize(),
        topBar = {
        CommonTopBar(title = "收藏夹", {
            TopBarAction(title = "清空") { showAlertDialog.value = true }
        }) { navController.navigateUp() }
    }, backgroundColor = MaterialTheme.colors.background) {
        val lazyMovieItems = viewModel.favoriteList.collectAsLazyPagingItems()
        val scrollState = rememberLazyListState()
        if (manualRefresh.value) {
            lazyMovieItems.refresh()
            manualRefresh.value = false
        }
        Column(
            modifier = Modifier
                .background(MaterialTheme.colors.background),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            LazyVerticalGrid(
                cells = GridCells.Fixed(3),
                contentPadding = PaddingValues(5.dp),
                state = scrollState
            ) {
                items(
                    lazyMovieItems.itemCount,
                ) { index ->
                    lazyMovieItems[index]?.let {
                        FavoriteList(navController = navController, bean = it)
                    }
                }
                lazyMovieItems.apply {
                    when (loadState.append) {
                        is LoadState.Loading -> {
                            item(span = { GridItemSpan(3) }) { FooterLoading() }
                        }
                        else -> {
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            SwipeRefreshLayout(
                state = rememberSwipeRefreshState(lazyMovieItems.loadState.refresh is LoadState.Loading),
                onRefresh = { lazyMovieItems.refresh() },
                content = {},
            )
        }
        if (showAlertDialog.value) {
            StandardDialog(content = "确认清空收藏夹?",
                dismissClick = { showAlertDialog.value = false },
                confirmClick = {
                    viewModel.clearAll()
                    lazyMovieItems.refresh()
                    showAlertDialog.value = false
                })
        }

        if (lazyMovieItems.itemCount == 0) {
           Box(modifier = Modifier.fillMaxSize(),contentAlignment=Alignment.Center) {
               LottieAnimation(rawRes = R.raw.emptybox, modifier = Modifier.size(150.dp, 150.dp))
           }
        }
    }
}

@Composable
fun FavoriteList(navController: NavController, bean: FavoriteBean?) {
    val showDeleteConfirm = remember {
        mutableStateOf(false)
    }
    val movieBean = Gson().fromJson(bean?.movie, MovieBean::class.java)
    ConciseMovieItem(
        navController = navController,
        movieBean = movieBean
    ) {
        showDeleteConfirm.value = true
    }

    if (showDeleteConfirm.value) {
        val viewModel: FavoriteViewModel = viewModel()
        StandardDialog(
            content = "确定删除?",
            dismissClick = { showDeleteConfirm.value = false },
            confirmClick = {
                bean?.let { viewModel.delete(it) }
                showDeleteConfirm.value = false
                manualRefresh.value = true
            })
    }
}