package com.github.imovie.ui.home

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.material.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.Search
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.rememberImagePainter
import coil.request.CachePolicy
import coil.size.Scale
import com.github.imovie.App
import com.github.imovie.R
import com.github.imovie.ui.activities.DetailActivity
import com.github.imovie.ui.activities.Screen
import com.github.imovie.ui.widget.ConciseMovieItem
import com.github.imovie.ui.widget.PagePlaceholder
import com.github.imovie.ui.widget.SwipeRefreshLayout
import com.github.imovie.ui.widget.VerticalGrid
import com.github.imovie.utils.LocalNavHostController
import com.github.imovie.viewmodels.HomeViewModel
import com.google.accompanist.insets.statusBarsPadding
import com.google.accompanist.pager.ExperimentalPagerApi
import com.google.accompanist.pager.HorizontalPager
import com.google.accompanist.pager.calculateCurrentOffsetForPage
import com.google.accompanist.pager.rememberPagerState
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

/**
 * Copyright (C), 2020-2022, 中传互动（湖北）信息技术有限公司
 * Author: HeChao
 * Date: 2022/1/24 15:48
 * Description:
 */
@ExperimentalPagerApi
@Composable
fun HomePage() {
    val navController = LocalNavHostController.current
    val viewModel: HomeViewModel = viewModel()
    viewModel.getBannerList()
    Box(modifier = Modifier
        .statusBarsPadding()
        .background(MaterialTheme.colors.background)) {
        Column {
            TopBar(navController)
            HomeCategoryTabs(viewModel, navController)
        }
//        val enable = remember { mutableStateOf(false) }
//        val value = animateIntAsState(
//            targetValue = if (enable.value) 260 else 0,
//            animationSpec = tween(
//                durationMillis = 300,
//                delayMillis = 300,
//                easing = FastOutLinearInEasing
//            )
//        )
//        val current = LocalContext.current
//        homeViewModel.history?.let {
//            Column(
//                modifier = Modifier
//                    .align(Alignment.BottomEnd)
//                    .padding(bottom = 30.dp)
//                    .allowInterceptTouchEvent()
//            ) {
//                Row(
//                    modifier = Modifier
//                        .background(
//                            Neutral4.copy(0.7f),
//                            RoundedCornerShape(topStart = 30.dp, bottomStart = 30.dp)
//                        )
//                        .height(40.dp)
//                        .width(value.value.dp)
//                        .padding(start = 20.dp, end = 15.dp)
//                        .clickable {
//                            DetailActivity.start(current, homeViewModel.history?.vodId ?: 0)
//                        }
//                ) {
//                    Text(
//                        text = "播放历史:${homeViewModel.history?.title}",
//                        color = Color.White,
//                        fontSize = 11.sp,
//                        maxLines = 1,
//                        modifier = Modifier
//                            .weight(1f)
//                            .align(Alignment.CenterVertically)
//                            .padding(end = 15.dp)
//                    )
//                    Text(
//                        modifier = Modifier
//                            .align(Alignment.CenterVertically),
//                        text = "继续播放",
//                        color = Color.White,
//                        fontWeight = FontWeight.Bold,
//                        textAlign = TextAlign.Center,
//                        fontSize = 11.sp
//                    )
//                }
//            }
//        }
//        LaunchedEffect(key1 = "last_history", block = {
//            if (App.INSTANCE?.isFirst == true) {
//                val laseHistory = homeViewModel.getLaseHistory()
//                if (laseHistory?.movie?.isNotBlank() == true) {
//                    homeViewModel.history =
//                        Gson().fromJson(laseHistory?.movie, MovieBean::class.java)
//                    enable.value = true
//                    delay(3000)
//                    enable.value = false
//                    App.INSTANCE?.isFirst = false
//                }
//            }
//        })
    }
}

@Composable
private fun TopBar(navController: NavController) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .height(40.dp)
            .padding(horizontal = 16.dp)
    ) {
        Text(
            text = stringResource(id = R.string.app_name),
            color = MaterialTheme.colors.onPrimary,
            fontStyle = FontStyle.Italic,
            fontWeight = FontWeight.Bold
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier
                .weight(1F)
                .padding(horizontal = 10.dp)
                .height(35.dp)
                .background(MaterialTheme.colors.onBackground, shape = RoundedCornerShape(50.dp))
                .clip(RoundedCornerShape(50.dp))
                .clickable { navController.navigate(Screen.Search.route) }

        ) {
            Icon(
                imageVector = Icons.Outlined.Search,
                tint = MaterialTheme.colors.onPrimary.copy(0.3F),
                contentDescription = "搜索",
                modifier = Modifier.wrapContentWidth()
            )
            Text(
                "搜索",
                modifier = Modifier
                    .wrapContentWidth(), color = MaterialTheme.colors.onPrimary.copy(0.3F)
            )
        }
        IconButton(
            onClick = { navController.navigate(Screen.Favorite.route) },
            modifier = Modifier
                .size(25.dp)
        ) {
            Icon(
                Icons.Outlined.Favorite,
                contentDescription = null,
                tint = MaterialTheme.colors.onPrimary.copy(0.5F)
            )
        }

        Spacer(modifier = Modifier.width(10.dp))
        if (App.INSTANCE?.enabledPlay == true) {
            IconButton(
                onClick = { navController.navigate(Screen.History.route) },
                modifier = Modifier
                    .size(25.dp)
            ) {
                Icon(
                    painterResource(id = R.drawable.ic_history_fill),
                    contentDescription = null,
                    tint = MaterialTheme.colors.onPrimary.copy(0.5F)
                )
            }
        }
    }
}

@OptIn(ExperimentalPagerApi::class)
@Composable
private fun HomeCategoryTabs(
    viewModel: HomeViewModel,
    navController: NavController,
) {
    val pagerState = rememberPagerState()
    val scope = rememberCoroutineScope()
    val currentTitle = viewModel.titles[pagerState.currentPage]
    LaunchedEffect(key1 = currentTitle) {
        if (viewModel.mItems[currentTitle] == null) {
            viewModel.getHomeRecommend(currentTitle)
        }
    }
    ScrollableTabRow(
        selectedTabIndex = pagerState.currentPage,
        indicator = { tabPositions: List<TabPosition> ->
            HomeCategoryTabIndicator(
                Modifier.tabIndicatorOffset(tabPositions[pagerState.currentPage])
            )
        },
        backgroundColor = MaterialTheme.colors.background,
        edgePadding = 0.dp,
        tabs = {
            viewModel.titles.forEachIndexed { index, category ->
                Tab(
                    selected = index == pagerState.currentPage,
                    onClick = {
                        scope.launch {
                            pagerState.scrollToPage(index)
                        }
                    },
                    text = {
                        Text(
                            text = category,
                            style = MaterialTheme.typography.body2,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    selectedContentColor = MaterialTheme.colors.secondary,
                    unselectedContentColor = MaterialTheme.colors.secondaryVariant
                )
            }
        }
    )
    Box {
        HorizontalPager(
            count = viewModel.titles.size,
            state = pagerState,
            modifier = Modifier
                .fillMaxSize(),
            content = { page ->
                Content(viewModel.titles[page], viewModel, navController)
            })

        if (viewModel.mItems[currentTitle] == null) {
            PagePlaceholder { viewModel.getHomeRecommend(currentTitle) }
        }
    }
}

@OptIn(ExperimentalPagerApi::class)
@Composable
private fun Banner(viewModel: HomeViewModel) {
    val current = LocalContext.current
//    val screenWidth = LocalConfiguration.current.screenWidthDp
//    Box(contentAlignment = Alignment.BottomCenter, modifier = Modifier.padding(top = 10.dp)) {
//        val pagerState = rememberLazyListState(0, 150)
//        val mainScope = MainScope()

//        DisposableEffect(pagerState.isScrollInProgress) {
//            onDispose {
//                val firstVisibleItemIndex = pagerState.firstVisibleItemIndex
//                val totalCount = pagerState.layoutInfo.totalItemsCount
//                val last = pagerState.layoutInfo.visibleItemsInfo.last()
//                if (!pagerState.isScrollInProgress) {
//                    val offset =
//                        if (firstVisibleItemIndex == 0) 0 else if (last.index == (totalCount - 1)) screenWidth else 150
//                    mainScope.launch {
//                        pagerState.scrollToItem(pagerState.firstVisibleItemIndex, offset)
//                    }
//                }
//            }
//        }

//        LazyRow(
//            state = pagerState,
//            modifier = Modifier
//                .fillMaxWidth()
//                .applyPlaceholder(viewModel.banner == null),
//        ) {
//            items(viewModel.banner?.size ?: 0) { index ->
//                val item = viewModel.banner?.get(index)
//                Image(
//                    painter = rememberImagePainter(data = item?.cover,
//                        builder = {
//                            crossfade(true)
//                            memoryCachePolicy(CachePolicy.ENABLED)
//                            diskCachePolicy(CachePolicy.ENABLED)
//                        }),
//                    contentDescription = "Banner",
//                    contentScale = ContentScale.Crop,
//                    modifier = Modifier
//                        .padding(vertical = 10.dp, horizontal = 4.dp)
//                        .width(120.dp)
//                        .height(190.dp)
//                        .clickable {
//                            DetailActivity.start(current, item?.vodId ?: 0)
//                        }
//                        .clip(shape = RoundedCornerShape(6)))
//            }
//        }

    HorizontalPager(count = viewModel.banner?.size ?: 0, modifier = Modifier.padding(top = 15.dp),
        state = rememberPagerState(1),
        contentPadding = PaddingValues(horizontal = 90.dp)) { index ->
        val item = viewModel.banner?.get(index)
        Box(
            contentAlignment = Alignment.Center, modifier = Modifier
                .graphicsLayer {
                    val pageOffset = calculateCurrentOffsetForPage(index).absoluteValue
                    lerp(0.80.dp, 1.dp, fraction = 1f - pageOffset.coerceIn(0f, 1f)).also { scaleX = it.value;scaleY = it.value }
                    alpha = lerp(0.80.dp, 1.dp, fraction = 1f - pageOffset.coerceIn(0f, 1f)).value
                }) {
            Image(
                painter = rememberImagePainter(data = item?.cover,
                    builder = {
                        scale(Scale.FILL)
                        crossfade(300)
                        placeholder(R.drawable.ic_launcher_placeholder)
                        memoryCachePolicy(CachePolicy.ENABLED)
                        diskCachePolicy(CachePolicy.ENABLED)
                    }),
                contentDescription = "Banner",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .width(200.dp)
                    .height(260.dp)
                    .clip(shape = RoundedCornerShape(5))
                    .background(MaterialTheme.colors.onBackground)
                    .clickable {
                        DetailActivity.start(current, item?.vodId ?: 0)
                    })
        }
    }
}

@Composable
private fun Content(title: String, viewModel: HomeViewModel, navController: NavController) {
    SwipeRefreshLayout(
        state = rememberSwipeRefreshState(viewModel.isRefresh.value),
        onRefresh = {
            viewModel.isRefresh.value = true
            viewModel.getHomeRecommend(title)
        }) {
        Column(Modifier.verticalScroll(rememberScrollState())) {
            if (viewModel.banner?.isNotEmpty() == true && title == "推荐") {
                Banner(viewModel)
            }
            CategoryTitle(title = "今日推荐") {
                val str = if (title == "推荐") "全部" else title
                navController.navigate(Screen.CategoryList.route + "/${it}/${str}")
            }
            VerticalGrid(Modifier.padding(horizontal = 10.dp)) {
                viewModel.mItems[title]?.todayMovieList?.onEach {
                    ConciseMovieItem(it, navController)
                } ?: kotlin.run {
                    for (index in 0 until 6) {
                        ConciseMovieItem(null, navController)
                    }
                }
            }
//            Box(
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .padding(16.dp)
//                    .height(100.dp)
//            ) {
//                Column(
//                    modifier = Modifier
//                        .background(MaterialTheme.colors.onPrimary)
//                        .fillMaxSize(),
//                    horizontalAlignment = Alignment.CenterHorizontally,
//                    verticalArrangement = Arrangement.Center
//                ) {
//                    Text(text = "广告位")
//                }
//            }
            CategoryTitle(title = "热门${title}") {
                val str = if (title == "推荐") "全部" else title
                navController.navigate(Screen.CategoryList.route + "/${it}/${str}")
            }
            VerticalGrid(Modifier.padding(horizontal = 10.dp)) {
                viewModel.mItems[title]?.hotMovieList?.onEach {
                    ConciseMovieItem(it, navController)
                } ?: kotlin.run {
                    for (index in 0 until 6) {
                        ConciseMovieItem(null, navController)
                    }
                }
            }
        }
    }
}

@Composable
fun HomeCategoryTabIndicator(
    modifier: Modifier = Modifier,
) {
    Spacer(
        modifier
            .padding(horizontal = 24.dp)
            .height(4.dp)
            .background(
                MaterialTheme.colors.onPrimary,
                RoundedCornerShape(topStartPercent = 100, topEndPercent = 100)
            )
    )
}

@Composable
fun CategoryTitle(title: String, block: (String) -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .weight(1F),
            color = MaterialTheme.colors.onPrimary,
            fontSize = 16.sp,
            textAlign = TextAlign.Left,
            fontWeight = FontWeight.Medium
        )

        TextButton(onClick = { block.invoke(title) }) {
            Text(
                text = "更多",
                color = MaterialTheme.colors.onPrimary.copy(0.5F),
                fontSize = 13.sp
            )
            Icon(
                painter = painterResource(id = R.drawable.ic_next_array),
                contentDescription = null,
                Modifier.size(20.dp),
                tint = MaterialTheme.colors.onPrimary.copy(0.5F)
            )
        }
    }
}

