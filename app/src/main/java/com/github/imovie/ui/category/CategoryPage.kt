package com.github.imovie.ui.category

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.AbsoluteRoundedCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import coil.compose.rememberImagePainter
import coil.request.CachePolicy
import coil.size.Scale
import coil.transform.GrayscaleTransformation
import com.github.imovie.App
import com.github.imovie.R
import com.github.imovie.entities.MovieBean
import com.github.imovie.ui.activities.DetailActivity
import com.github.imovie.ui.activities.Screen
import com.github.imovie.ui.widget.FooterLoading
import com.github.imovie.ui.widget.MainTopBar
import com.github.imovie.ui.widget.PagePlaceholder
import com.github.imovie.ui.widget.applyPlaceholder
import com.github.imovie.utils.LocalNavHostController
import com.github.imovie.viewmodels.CategoryViewModel
import com.google.accompanist.insets.statusBarsPadding

/**
 * Copyright (C), 2020-2022, 中传互动（湖北）信息技术有限公司
 * Author: HeChao
 * Date: 2022/1/24 15:48
 * Description:
 */
@ExperimentalFoundationApi
@Composable
fun CategoryPage() {
    val navController = LocalNavHostController.current
    val viewModel: CategoryViewModel = viewModel()
    val PLACEHOLDER_COUNT = 9
    val lazyMovieItems = viewModel.mCategoryItems.collectAsLazyPagingItems()
    val itemCount = lazyMovieItems.itemCount
    val count = if (itemCount == 0) PLACEHOLDER_COUNT else itemCount
    val scrollState =
        if ((itemCount) > 0) viewModel.listState else LazyListState()
    Column(modifier = Modifier
        .statusBarsPadding()
        .background(MaterialTheme.colors.background)) {
        MainTopBar(title = "全部分类", Icons.Filled.Search) {
            navController.navigate(Screen.Search.route)
        }
        Box {
            LazyVerticalGrid(
                cells = GridCells.Fixed(3),
                contentPadding = PaddingValues(5.dp),
                state = scrollState
            ) {
                item(span = {
                    GridItemSpan(3)
                }) {
                    CategoryHeader(lazyMovieItems, viewModel)
                }
                items(count, span = {
                    GridItemSpan(1)
                }) { index ->
                    if (itemCount == 0) {
                        VideoItem(movieBean = null, navController = navController)
                    } else {
                        lazyMovieItems.takeIf { it.itemCount > index }?.get(index).apply {
                            VideoItem(movieBean = this, navController = navController)
                        }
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

            if (itemCount <= PLACEHOLDER_COUNT) {
                PagePlaceholder {
                    lazyMovieItems.refresh()
                }
            }
        }
    }
}


@Composable
fun CategoryHeader(lazyMovieItems: LazyPagingItems<MovieBean>, viewModel: CategoryViewModel) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
    ) {
        TabCategory(tabs = viewModel.categoryItems, tabIndex = viewModel.categoryTabIndex.value) {
            viewModel.categoryTabIndex.value = it
            lazyMovieItems.refresh()
        }

        Spacer(modifier = Modifier.height(5.dp))
        TabCategory(tabs = viewModel.areaItems, tabIndex = viewModel.areaTabIndex.value) {
            viewModel.areaTabIndex.value = it
            lazyMovieItems.refresh()
        }
        Spacer(modifier = Modifier.height(5.dp))
        TabCategory(tabs = viewModel.typeItems, tabIndex = viewModel.typeTabIndex.value) {
            viewModel.typeTabIndex.value = it
            lazyMovieItems.refresh()
        }
        Spacer(modifier = Modifier.height(5.dp))
        TabCategory(tabs = viewModel.yearItems, tabIndex = viewModel.yearTabIndex.value) {
            viewModel.yearTabIndex.value = it
            lazyMovieItems.refresh()
        }
        Spacer(modifier = Modifier.height(15.dp))
    }
}

@Composable
fun TabCategory(tabs: ArrayList<String>, tabIndex: Int, onSelectListener: (Int) -> Unit) {
    LazyRow(modifier = Modifier.padding(horizontal = 10.dp)) {
        tabs.forEachIndexed { index, s ->
            item(s) {
                val selected = index == tabIndex
                Surface(
                    color = when {
                        selected -> MaterialTheme.colors.secondaryVariant.copy(0.1F)
                        else -> MaterialTheme.colors.background
                    },
                    contentColor = when {
                        selected -> MaterialTheme.colors.secondary
                        else -> MaterialTheme.colors.secondaryVariant
                    },
                    shape = MaterialTheme.shapes.small,

                    modifier = Modifier
                        .wrapContentWidth()
                        .padding(0.dp)
                        .clip(MaterialTheme.shapes.small)
                        .clickable { onSelectListener.invoke(index) }
                ) {
                    Text(
                        text = s,
                        fontSize = 15.sp,
                        style = MaterialTheme.typography.body2,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .padding(vertical = 4.dp, horizontal = 10.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun VideoItem(movieBean: MovieBean?, navController: NavController) {
    Column(
        modifier = Modifier
            .padding(5.dp)
            .background(
                MaterialTheme.colors.onBackground,
                shape = RoundedCornerShape(6.dp)
            )
            .clip(RoundedCornerShape(6.dp))
            .applyPlaceholder(movieBean == null)
            .clickable { movieBean?.vodId?.let { DetailActivity.start(navController.context, it) } }
    ) {
        Box(contentAlignment = Alignment.BottomCenter) {
            Image(
                painter = rememberImagePainter(
                    data = movieBean?.cover,
                    builder = {
                        scale(Scale.FILL)
                        crossfade(500)
                        placeholder(R.drawable.ic_launcher_placeholder)
                        memoryCachePolicy(CachePolicy.ENABLED)
                        diskCachePolicy(CachePolicy.ENABLED)
                        if (App.INSTANCE?.appConfig?.greyTheme == true) {
                            transformations(GrayscaleTransformation())
                        }
                    }),
                contentScale = ContentScale.Crop,
                contentDescription = null,
                modifier = Modifier
                    .height(150.dp)
                    .fillMaxWidth()
                    .clip(shape = AbsoluteRoundedCornerShape(topLeftPercent = 6, topRightPercent = 6))
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .background(brush = Brush.verticalGradient(
                        arrayListOf(
                            MaterialTheme.colors.background.copy(0F),
                            MaterialTheme.colors.background.copy(0.1F),
                            MaterialTheme.colors.background.copy(0.2F),
                            MaterialTheme.colors.background.copy(0.3F),
                            MaterialTheme.colors.background.copy(0.4F),
                            MaterialTheme.colors.background.copy(0.5F),
                        )
                    ))
            ) {
                val text =
                    when {
                        movieBean?.typeMark ?: 0 <= 0 -> {
                            ""
                        }
                        movieBean?.vodSerial ?: 0 != movieBean?.vodTotal ?: 0 -> {
                            "更新至${movieBean?.vodSerial}集"
                        }
                        else -> {
                            "全${movieBean?.vodTotal}集"
                        }
                    }
                Text(
                    text = text,
                    color = Color.White,
                    fontSize = 11.sp,
                    modifier = Modifier
                        .padding(horizontal = 4.dp, vertical = 5.dp)
                        .weight(1F),
                )

                Text(
                    text = movieBean?.rating.toString(),
                    color = Color.Red,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Left,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .padding(end = 5.dp)
                )
            }
        }

        Text(
            text = movieBean?.title ?: "",
            color = MaterialTheme.colors.onPrimary,
            fontSize = 14.sp,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 5.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = movieBean?.actors ?: "",
            color = MaterialTheme.colors.onPrimary.copy(0.5F),
            fontSize = 12.sp,
            modifier = Modifier.padding(horizontal = 4.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(5.dp))
    }
}