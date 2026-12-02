package com.github.imovie.ui.mine

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.items
import coil.compose.rememberImagePainter
import coil.transform.GrayscaleTransformation
import com.github.imovie.App
import com.github.imovie.R
import com.github.imovie.entities.HistoryBean
import com.github.imovie.entities.MovieBean
import com.github.imovie.ui.activities.DetailActivity
import com.github.imovie.ui.widget.*
import com.github.imovie.utils.LocalNavHostController
import com.github.imovie.viewmodels.HistoryViewModel
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState
import com.google.gson.Gson

/**
 * @PackageName : com.github.imovie.ui.mine
 * @Author : Waiting
 * @Date :   2022/2/11 14:46
 */
private val manualRefresh = mutableStateOf(false)

@Composable
fun HistoryPage() {
    val viewModel: HistoryViewModel = viewModel()
    val showAlertDialog = remember {
        mutableStateOf(false)
    }
    val navController = LocalNavHostController.current
    Scaffold(topBar = {
        CommonTopBar(title = "播放历史",
            actionContent = { TopBarAction(title = "清空") { showAlertDialog.value = true } }
        ) { navController.navigateUp() }
    }, backgroundColor = MaterialTheme.colors.background) {
        val lazyMovieItems = viewModel.historyList.collectAsLazyPagingItems()
        val scrollState = rememberLazyListState()
        if (manualRefresh.value) {
            lazyMovieItems.refresh()
            manualRefresh.value = false
        }
        Column(
            modifier = Modifier
                .background(MaterialTheme.colors.background)
                .fillMaxSize()
        ) {
            SwipeRefreshLayout(
                state = rememberSwipeRefreshState(lazyMovieItems.loadState.refresh is LoadState.Loading),
                onRefresh = {
                    lazyMovieItems.refresh()
                }) {
                LazyColumn(state = scrollState) {
                    items(lazyMovieItems) {
                        it?.let {
                            HistoryList(navController, it)
                        }
                    }
                    lazyMovieItems.apply {
                        when (loadState.append) {
                            is LoadState.Loading -> {
                                item { FooterLoading() }
                            }
                            else -> {
                            }
                        }
                    }
                }
            }
        }

        if (showAlertDialog.value) {
            StandardDialog(content = "确认清空播放历史?",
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

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HistoryList(navController: NavController, bean: HistoryBean) {
    val showDeleteConfirm = remember {
        mutableStateOf(false)
    }
    val movieBean = Gson().fromJson(bean.movie, MovieBean::class.java)
    Column {
        Row(
            Modifier
                .fillMaxSize()
                .combinedClickable(onLongClick = {
                    showDeleteConfirm.value = true
                }, onClick = {
                    DetailActivity.start(
                        navController.context,
                        movieBean.vodId
                    )
                })
        ) {
            Card(
                modifier = Modifier
                    .padding(10.dp),
                contentColor = MaterialTheme.colors.background,
                backgroundColor = MaterialTheme.colors.primaryVariant,
                border = BorderStroke(5.dp, Color.Transparent),
                shape = MaterialTheme.shapes.medium
            ) {
                Image(
                    painter = rememberImagePainter(
                        data = movieBean?.cover,
                        builder = {
                            crossfade(true)
                            if (App.INSTANCE?.appConfig?.greyTheme == true) {
                                transformations(GrayscaleTransformation())
                            }
                        }
                    ),
                    contentScale = ContentScale.Crop,
                    contentDescription = null,
                    modifier = Modifier
                        .height(150.dp)
                        .width(100.dp)
                )
            }
            Column(
                Modifier
                    .fillMaxWidth()
                    .height(155.dp)
            ) {
                Text(
                    text = movieBean.title, color = MaterialTheme.colors.onPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 5.dp),
                    maxLines = 1
                )
                Text(
                    text = movieBean.type,
                    color = MaterialTheme.colors.onPrimary.copy(0.5F),
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 4.dp),
                    maxLines = 1
                )
                Text(
                    text = movieBean.introduction,
                    color = MaterialTheme.colors.onPrimary.copy(0.5F),
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 5.dp),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.weight(1F))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Button(
                        modifier = Modifier
                            .height(35.dp)
                            .padding(horizontal = 4.dp),
                        onClick = {
                            DetailActivity.start(
                                navController.context,
                                movieBean.vodId
                            )
                        },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(backgroundColor = MaterialTheme.colors.primaryVariant)
                    ) {
                        Text(
                            text = "继续播放",
                            color = MaterialTheme.colors.onPrimary,
                            fontSize = 14.sp
                        )
                    }

                    val percent = if (bean.length > 0) {
                        (bean.time / bean.length.toFloat()) * 100
                    } else 0f
                    val hint = if (movieBean.vodTotal > 1) {
                        "播放至第${bean.serial + 1}集 ${
                            String.format(
                                "%.0f",
                                1f.coerceAtLeast(percent)
                            )
                        }%"
                    } else {
                        "播放至 ${String.format("%.0f", 1f.coerceAtLeast(percent))}%"
                    }
                    Text(
                        text = hint,
                        fontSize = 12.sp,
                        color = MaterialTheme.colors.onPrimary.copy(0.5F)
                    )
                }
            }
        }
    }

    if (showDeleteConfirm.value) {
        val viewModel: HistoryViewModel = viewModel()
        StandardDialog(content = "确定删除?", dismissClick = {
            showDeleteConfirm.value = false
        }, confirmClick = {
            viewModel.delete(bean = bean)
            showDeleteConfirm.value = false
            manualRefresh.value = true
        })
    }
}