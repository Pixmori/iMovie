package com.github.imovie.ui.home

import android.text.TextUtils
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.GridCells
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyVerticalGrid
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import com.github.imovie.R
import com.github.imovie.entities.MovieBean
import com.github.imovie.ui.widget.*
import com.github.imovie.utils.LocalNavHostController
import com.github.imovie.utils.Logger
import com.github.imovie.viewmodels.SearchViewModel
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState
import kotlinx.coroutines.flow.retry

/**
 * Copyright (C), 2020-2022, 中传互动（湖北）信息技术有限公司
 * Author: HeChao
 * Date: 2022/2/16 9:45
 * Description:
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SearchPage() {
    val navController = LocalNavHostController.current
    val focusRequester = remember { FocusRequester() }
    val viewModel: SearchViewModel = viewModel()
    viewModel.getHotSearchList()
    val lazyMovieItems = viewModel.searchItems.collectAsLazyPagingItems()
    val scrollState = rememberLazyListState()
    var searchText = remember { mutableStateOf("") }
    val textFieldValue = remember {
        mutableStateOf(
            TextFieldValue(
                text = searchText.value,
                selection = TextRange(searchText.value.length)
            )
        )
    }
    Scaffold(topBar = {
        TopAppBar(title = {
            SearchTopBar(
                textFieldValue = textFieldValue,
                focusRequester = focusRequester,
                navigationBlock = { navController.navigateUp() },
                valueChangeBlock = {
                    if (it.isNotBlank()) {
                        viewModel.keyWords.value = it
                        lazyMovieItems.refresh()
                    } else {
                        viewModel.keyWords.value = ""
                    }

                })
        }, modifier = Modifier.height(80.dp), backgroundColor = MaterialTheme.colors.background)
    }) {
        focusRequester.requestFocus()
        Box(
            modifier = Modifier
                .fillMaxSize()
        ) {
            if (viewModel.keyWords.value.isNotBlank()) {
                SwipeRefreshLayout(
                    state = rememberSwipeRefreshState(lazyMovieItems.loadState.refresh is LoadState.Loading),
                    onRefresh = {
                        lazyMovieItems.refresh()
                    }) {
                    LazyColumn(state = scrollState) {
                        val count =
                            if (!TextUtils.isEmpty(viewModel.keyWords.value) && lazyMovieItems.itemCount == 0) 5 else lazyMovieItems.itemCount
                        items(count) { index ->
                            if (lazyMovieItems.itemCount == 0 && !lazyMovieItems.loadState.prepend.endOfPaginationReached) {
                                SearchMovieItem(navController = navController, movieBean = null)
                            } else if (lazyMovieItems.itemCount > 0) {
                                SearchMovieItem(navController, lazyMovieItems[index])
                            }
                        }
                        lazyMovieItems.apply {
                            when (loadState.append) {
                                is LoadState.Loading -> {
                                    item { FooterLoading() }
                                }
                                else -> {}
                            }
                        }
                    }
                }
            }
            if (viewModel.keyWords.value.isBlank() && viewModel.hotSearchList != null) {
                Column(Modifier.padding(horizontal = 20.dp)) {
                    Text(
                        modifier = Modifier.padding(vertical = 10.dp),
                        fontWeight = FontWeight.Bold,
                        text = "热门搜索",
                        fontSize = 16.sp,
                        color = MaterialTheme.colors.onPrimary
                    )
                    LazyVerticalGrid(
                        cells = GridCells.Fixed(2),
                        content = {
                            items(viewModel.hotSearchList?.size ?: 0) { index ->
                                val item = viewModel.hotSearchList?.get(index)
                                Row(modifier = Modifier
                                    .clickable {
                                        searchText.value = item?.title ?: ""
                                        textFieldValue.value = TextFieldValue(
                                            text = searchText.value,
                                            selection = TextRange(searchText.value.length)
                                        )
                                        viewModel.keyWords.value = searchText.value
                                        lazyMovieItems.refresh()
                                    }
                                    .padding(vertical = 4.dp)) {
                                    Text(
                                        text = item?.title ?: "", fontSize = 14.sp,
                                        color = MaterialTheme.colors.onPrimary
                                    )
                                    if (index < 2) {
                                        Icon(
                                            painterResource(id = R.mipmap.ic_search_hot),
                                            contentDescription = null,
                                            modifier = Modifier
                                                .size(20.dp)
                                                .padding(start = 2.dp),
                                            tint = Color.Red
                                        )
                                    }

                                }

                            }
                        })
                }
            }
            PagePlaceholder {}
        }
    }
}
