package com.github.imovie.ui.mine

import android.text.TextUtils
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.AbsoluteRoundedCornerShape
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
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
import com.github.imovie.R
import com.github.imovie.entities.DownloadBean
import com.github.imovie.entities.MovieBean
import com.github.imovie.ui.activities.DetailActivity
import com.github.imovie.ui.widget.*
import com.github.imovie.utils.Constant
import com.github.imovie.utils.LocalNavHostController
import com.github.imovie.utils.Logger
import com.github.imovie.viewmodels.DownloadViewModel
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState
import com.google.gson.Gson
import java.io.File

/**
 * @PackageName : com.github.imovie.ui.mine
 * @Author : Waiting
 * @Date :   2022/2/11 14:46
 */
private val manualRefresh = mutableStateOf(false)

@Composable
fun CacheManagerPage() {
    val navController = LocalNavHostController.current
    val viewModel: DownloadViewModel = viewModel()
    val showAlertDialog = remember {
        mutableStateOf(false)
    }
    Scaffold(modifier = Modifier.fillMaxSize(),
        topBar = {
            CommonTopBar(title = "缓存", {
                TopBarAction(title = "清空") { showAlertDialog.value = true }
            }) { navController.navigateUp() }
        }, backgroundColor = MaterialTheme.colors.background
    ) {
        val lazyMovieItems = viewModel.downloadList.collectAsLazyPagingItems()

        if (!viewModel.downloadTaskRunning.value) {
            val items = lazyMovieItems.itemSnapshotList.items
            Logger.i("start download task $items")
            if (items.isNotEmpty()) {
                items.apply {
                    val downloadList = this.filter { it.isDownloading() }
                    downloadList.take(Constant.DOWNLOAD_LIMIT_COUNT).forEach {
                        viewModel.start(it)
                    }

                    //状态为正在下载的数据小于Constant.DOWNLOAD_LIMIT_COUNT
                    if (downloadList.size < Constant.DOWNLOAD_LIMIT_COUNT) {
                        items.filter { it.isPending() }.take(Constant.DOWNLOAD_LIMIT_COUNT - downloadList.size)
                            .forEach { viewModel.start(it) }
                    }
                }

                viewModel.syncDownloadStatusList()
                viewModel.downloadTaskRunning.value = true
            }
        }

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
                            CacheList(navController, viewModel = viewModel, it)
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
            StandardDialog(content = "确认清空缓存列表?",
                dismissClick = { showAlertDialog.value = false },
                confirmClick = {
                    viewModel.clearAll()
                    lazyMovieItems.refresh()
                    val directory = File(Constant.VIDEO_CACHE_DIRECTORY)
                    if (directory.exists() && directory.isDirectory) {
                        directory.deleteRecursively()
                    }
                    showAlertDialog.value = false
                })
        }

        if (lazyMovieItems.itemCount == 0) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                LottieAnimation(rawRes = R.raw.emptybox, modifier = Modifier.size(150.dp, 150.dp))
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CacheList(navController: NavController, viewModel: DownloadViewModel, bean: DownloadBean) {
    val movieBean = Gson().fromJson(bean.movie, MovieBean::class.java)
    val showDeleteConfirm = remember {
        mutableStateOf(false)
    }

    Row(
        Modifier
            .fillMaxSize()
            .combinedClickable(onClick = {
                DetailActivity.start(
                    navController.context,
                    movieBean.vodId,
                    true
                )
            }, onLongClick = {
                showDeleteConfirm.value = true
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
                .height(160.dp)
        ) {

            val downloadStatus = viewModel.downloadStatus[bean.md5]?.first ?: bean.status
            val downloadProgress = viewModel.downloadStatus[bean.md5]?.second ?: bean.progress

            val statusText = when (downloadStatus) {
                DownloadBean.DOWNLOAD_STATUS_DOWNLOADING -> "正在缓存"
                DownloadBean.DOWNLOAD_STATUS_COMPLETE -> "已缓存"
                DownloadBean.DOWNLOAD_STATUS_PENDING -> "等待缓存"
                DownloadBean.DOWNLOAD_STATUS_FAILURE -> "下载失败"
                else -> ""
            }

            //处理下载完成 状态偶尔出现正在下载中异常
            if (downloadProgress >= 100.0 && downloadStatus != DownloadBean.DOWNLOAD_STATUS_COMPLETE) {
                viewModel.downloadStatus[bean.md5] =
                    Pair(DownloadBean.DOWNLOAD_STATUS_DOWNLOADING, 100.0F)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = movieBean.title, color = MaterialTheme.colors.onPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .padding(horizontal = 4.dp, vertical = 5.dp)
                        .weight(1F),
                    maxLines = 1
                )

                if (downloadStatus == DownloadBean.DOWNLOAD_STATUS_DOWNLOADING) {
                    Box(contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(
                            progress = (downloadProgress) / 100,
                            modifier = Modifier
                                .size(25.dp)
                                .clip(AbsoluteRoundedCornerShape(50)),
                            color = MaterialTheme.colors.onPrimary,
                            strokeWidth = 2.dp
                        )
                        IconButton(onClick = {
                            if (downloadStatus == DownloadBean.DOWNLOAD_STATUS_DOWNLOADING) {
                                viewModel.pause(bean.url)
                            } else {
                                viewModel.enqueue(bean.url, movieBean)
                            }
                        }) {
                            val icon =
                                if (downloadStatus == DownloadBean.DOWNLOAD_STATUS_DOWNLOADING) R.drawable.ic_download_pause else R.drawable.ic_download_start
                            Crossfade(targetState = icon, animationSpec = tween(300)) { target ->
                                Icon(
                                    painter = painterResource(id = target),
                                    contentDescription = null,
                                    tint = MaterialTheme.colors.onPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                } else {
                    Text(
                        text = statusText,
                        color = MaterialTheme.colors.onPrimary.copy(0.4F),
                        fontSize = 12.sp,
                        modifier = Modifier.padding(end = 10.dp)
                    )
                }
            }
            Text(
                text = movieBean.type,
                color = MaterialTheme.colors.onPrimary.copy(0.5F),
                fontSize = 12.sp,
                modifier = Modifier.padding(horizontal = 4.dp),
                maxLines = 1
            )
            Text(
                text = movieBean.introduction, color = MaterialTheme.colors.onPrimary.copy(0.5F),
                fontSize = 12.sp,
                modifier = Modifier.padding(horizontal = 5.dp, vertical = 5.dp),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.weight(1F))

            val serial = if (movieBean.vodTotal > 1 || movieBean.vodSerial > 1) {
                val index = movieBean.m3u8Url?.indexOfFirst { TextUtils.equals(it, bean.url) } ?: 0
                "第${(index + 1)}集"
            } else {
                ""
            }
            Text(
                text = "${statusText}${serial} ${
                    String.format(
                        "%.2f",
                        downloadProgress
                    )
                }%",
                color = MaterialTheme.colors.onPrimary,
                fontSize = 12.sp,
                modifier = Modifier.padding(4.dp)
            )
        }
    }

    if (showDeleteConfirm.value) {
        StandardDialog(content = "确定删除?", dismissClick = {
            showDeleteConfirm.value = false
        }, confirmClick = {
            viewModel.delete(bean = bean)
            showDeleteConfirm.value = false
            manualRefresh.value = true
        })
    }
}