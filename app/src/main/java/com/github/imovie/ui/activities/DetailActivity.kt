package com.github.imovie.ui.activities

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.content.res.Resources
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.text.TextUtils
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.annotation.RequiresApi
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.AbsoluteRoundedCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.github.imovie.App
import com.github.imovie.R
import com.github.imovie.ui.theme.IMovieTheme
import com.github.imovie.ui.theme.contrastAgainst
import com.github.imovie.ui.widget.*
import com.github.imovie.ui.widget.player.MediaPlayerManager
import com.github.imovie.ui.widget.player.VideoPlayer
import com.github.imovie.utils.*
import com.github.imovie.viewmodels.DetailViewModel
import com.github.imovie.viewmodels.DownloadViewModel
import com.github.imovie.viewmodels.FavoriteViewModel
import com.github.imovie.viewmodels.HistoryViewModel
import com.google.accompanist.insets.ProvideWindowInsets
import com.google.accompanist.insets.navigationBarsWithImePadding
import com.google.accompanist.insets.statusBarsHeight
import com.google.accompanist.systemuicontroller.rememberSystemUiController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlin.math.max

/**
 * Copyright (C), 2020-2022, 中传互动（湖北）信息技术有限公司
 * Author: HeChao
 * Date: 2022/1/27 14:32
 * Description:
 */
class DetailActivity : ComponentActivity() {

    companion object {
        fun start(context: Context, id: Int = 1, cached: Boolean = false) {
            context.startActivity(
                Intent(
                    context,
                    DetailActivity::class.java
                ).putExtra(Constant.IntentKey.ID, id).putExtra(Constant.IntentKey.TYPE, cached)
            )
        }
    }

    private val viewModel: DetailViewModel by viewModels()
    private val historyViewModel: HistoryViewModel by viewModels()
    private val downloadViewModel: DownloadViewModel by viewModels()

    @RequiresApi(Build.VERSION_CODES.Q)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        try {
            window.attributes.layoutInDisplayCutoutMode =
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        } catch (e: NoSuchFieldError) {
            e.printStackTrace()
        }

        window.setFlags(
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON,
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
        )

        setContent {
            IMovieTheme(ThemeManager.isDarkThemeMode(this)) {
                ProvideWindowInsets {
                    rememberSystemUiController().run {
                        setStatusBarColor(Color.Transparent)
                        setNavigationBarColor(Color.Transparent)
                    }

                    val movieId = intent.getIntExtra(Constant.IntentKey.ID, -1)
                    LaunchedEffect(Unit) {
                        viewModel.getMovieById(movieId)
                    }
                    viewModel.movieBean?.let { movieBean ->
                        viewModel.queryMovieListByVodClass(movieBean.vodClass)
                        movieBean.m3u8Url?.takeIf { it.isNotEmpty() }?.let { playList ->
                            LaunchedEffect(key1 = playList.first(), block = {
                                viewModel.getHistory(movieBean.id)?.apply {
                                    val uri =
                                        serial.takeIf { it > 0 && playList.size > it }?.let { Uri.parse(playList[it]) }
                                            ?: kotlin.run { Uri.parse(playList.first()) }
                                    play(uri, downloadViewModel)
                                    MediaPlayerManager.getMediaController()?.playIndex?.value =
                                        serial
                                    MediaPlayerManager.getMediaController()?.seekTo(time, 300)
                                } ?: kotlin.run {
                                    historyViewModel.insert(movieBean)
                                    play(Uri.parse(playList.first()), downloadViewModel)
                                }
                            })
                        }
                    }

                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colors.background
                    ) {
                        DetailPage(viewModel)
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        setIntent(intent)
        intent?.getIntExtra(Constant.IntentKey.ID, -1)?.let {
            viewModel.getMovieById(it)
        }
    }

    override fun onResume() {
        super.onResume()
        MediaPlayerManager.getMediaController()?.resume()
    }

    override fun onPause() {
        super.onPause()
        MediaPlayerManager.getMediaController()?.pause()
        updateLocalMovie()
    }

    override fun finish() {
        if (requestedOrientation == ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE) {
            requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        } else {
            lifecycleScope.launchWhenStarted {
                delay(150)// 延迟 方便更新播放历史 updateLocalMovie
                MediaPlayerManager.recycler()
            }
            super.finish()
        }
    }

    private fun updateLocalMovie() {
        historyViewModel.launch {
            MediaPlayerManager.getMediaController()?.apply {
                if (isPlaying && time > 0 && length > 0) {
                    viewModel.movieBean?.let {
                        historyViewModel.update(
                            it.id, time, length,
                            playIndex.value
                        )
                    }
                }
            }
        }
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        val viewModel: DetailViewModel by viewModels()
        if (newConfig.orientation == Configuration.ORIENTATION_LANDSCAPE) {
            viewModel.isPortrait.value = false
            window.addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN)
            window.statusBarColor = android.graphics.Color.TRANSPARENT
            window.navigationBarColor = android.graphics.Color.TRANSPARENT
//            window.decorView.systemUiVisibility =
//                View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION xor View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
        } else if (newConfig.orientation == Configuration.ORIENTATION_PORTRAIT) {
            WindowCompat.setDecorFitsSystemWindows(window, false)
            viewModel.isPortrait.value = true
            window.clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN)
            window.statusBarColor = android.graphics.Color.TRANSPARENT
            window.navigationBarColor = android.graphics.Color.TRANSPARENT
//            window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
//            WindowCompat.setDecorFitsSystemWindows(window, false)
        }
    }
}

@RequiresApi(Build.VERSION_CODES.Q)
@OptIn(ExperimentalMaterialApi::class)
@Composable
fun DetailPage(viewModel: DetailViewModel) {
    val current = LocalContext.current as Activity
    rememberSystemUiController().setNavigationBarColor(Color.Transparent)
    Column {
        if (App.INSTANCE?.enabledPlay == true) {
            VideoContainer(viewModel)
        } else {
            Spacer(
                modifier = Modifier
                    .statusBarsHeight()
                    .fillMaxWidth()
            )
            CommonTopBar("详情") { (current.finish()) }
        }

        Box {
            if (viewModel.isPortrait.value) {
                BottomSheetDialog(viewModel = viewModel())
                PagePlaceholder {
                    if (viewModel.movieBean == null) {
                        viewModel.getMovieById(
                            current.intent.getIntExtra(
                                Constant.IntentKey.ID,
                                -1
                            )
                        )
                    }
                }
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.Q)
@Composable
fun VideoContainer(viewModel: DetailViewModel) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(if (viewModel.isPortrait.value) 250.dp else Resources.getSystem().displayMetrics.heightPixels.dp)
            .background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        viewModel.movieBean?.apply {
            VideoPlayer(title, m3u8Url)
        } ?: kotlin.run {
            if (!LocalConnectionState.current.value.first) {
                LottieAnimation(rawRes = R.raw.network_error_wifi, modifier = Modifier.size(150.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterialApi::class, androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun BottomSheetDialog(
    viewModel: DetailViewModel,
    scaffoldState: BottomSheetScaffoldState = rememberBottomSheetScaffoldState(),
) {
    val coroutineScope = rememberCoroutineScope()
    val dialogType = remember { mutableStateOf(0/*0-影片简介，1-电视剧集*/) }

    BottomSheetScaffold(sheetContent = {
        Box(modifier = Modifier.defaultMinSize(minHeight = 1.dp)) {
            //简介弹框
            if (dialogType.value == 0) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxHeight()
                        .background(MaterialTheme.colors.background)
                        .padding(vertical = 10.dp)
                ) {
                    item {
                        Spacer(modifier = Modifier.height(10.dp))
                        Summary(
                            viewModel = viewModel,
                            coroutineScope = coroutineScope,
                            scaffoldState = scaffoldState,
                            dialogType,
                            false
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .applyPlaceholder(viewModel.movieBean == null)
                            .fillMaxWidth()) {
                            Text(
                                text = "导演: ",
                                fontSize = 14.sp,
                                color = MaterialTheme.colors.onPrimary.copy(0.5F)
                            )
                            Text(
                                text = "${viewModel.movieBean?.director}",
                                fontSize = 14.sp,
                                color = MaterialTheme.colors.onPrimary.copy(0.5F)
                            )
                        }
                        Spacer(modifier = Modifier.height(5.dp))
                        Row(modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .applyPlaceholder(viewModel.movieBean == null)
                            .fillMaxWidth()) {
                            Text(
                                text = "主演: ",
                                fontSize = 14.sp,
                                color = MaterialTheme.colors.onPrimary.copy(0.5F)
                            )
                            Text(
                                text = "${viewModel.movieBean?.actors}",
                                fontSize = 14.sp,
                                color = MaterialTheme.colors.onPrimary.copy(0.5F)

                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "简介：${viewModel.movieBean?.introduction}",
                            modifier = Modifier
                                .padding(horizontal = 16.dp)
                                .fillMaxWidth()
                                .applyPlaceholder(viewModel.movieBean == null),
                            fontSize = 14.sp,
                            color = MaterialTheme.colors.onPrimary.copy(0.5F),
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }
            }

            //剧集弹框
            else if (dialogType.value == 1) {
                LazyVerticalGrid(
                    cells = GridCells.Fixed(6),
                    modifier = Modifier
                        .background(MaterialTheme.colors.background)
                        .fillMaxHeight()
                        .padding(vertical = 10.dp), content = {
                        items(viewModel.movieBean?.vodSerial ?: 0) { index ->
                            SerialItem(
                                index = index,
                                viewModel.movieBean?.m3u8Url?.takeIf { it.size > index }?.get(index),
                                Modifier.padding(vertical = 5.dp)
                            )
                        }
                    })
            }
        }
    }, sheetPeekHeight = 1.dp, scaffoldState = scaffoldState, snackbarHost = {
        SnackbarHost(it) { data ->
            Snackbar(
                snackbarData = data,
                backgroundColor = MaterialTheme.colors.background,
                contentColor = MaterialTheme.colors.onPrimary.copy(0.5f),
                shape = AbsoluteRoundedCornerShape(50),
                modifier = Modifier
                    .padding(bottom = 10.dp)
            )
        }
    }) {
        val navController = rememberNavController()
        LaunchedEffect(key1 = "bottomSheetState", block = {
            coroutineScope.launch { scaffoldState.bottomSheetState.collapse() }
        })
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colors.background)
                .navigationBarsWithImePadding()
        ) {
            item {

                Spacer(modifier = Modifier.height(10.dp))

                //简介
                Summary(viewModel = viewModel, coroutineScope, scaffoldState, dialogType, true)
                Spacer(modifier = Modifier.height(15.dp))

                if (viewModel.movieBean?.vodSerial ?: 0 > 1) {
                    //剧集
                    Column() {
                        Row(
                            modifier = Modifier.padding(start = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "选集",
                                fontSize = 16.sp,
                                color = MaterialTheme.colors.onPrimary,
                                modifier = Modifier.weight(1F)
                            )
                            TextButton(onClick = {
                                coroutineScope.launch {
                                    dialogType.value = 1
                                    scaffoldState.bottomSheetState.expand()
                                }
                            }, modifier = Modifier.padding(end = 5.dp)) {
                                Text(
                                    text = "查看全部",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colors.onPrimary.copy(0.5F)
                                )
                            }
                        }

                        val index = viewModel.movieBean?.let {
                            max(
                                0,
                                MediaPlayerManager.getMediaController()?.playIndex?.value ?: 0 - 1
                            )
                        } ?: 0
                        LazyRow(state = rememberLazyListState(index)) {
                            items(viewModel.movieBean?.vodSerial ?: 0) { index ->
                                SerialItem(
                                    index = index,
                                    viewModel.movieBean?.m3u8Url?.takeIf { it.size > index }
                                        ?.get(index = index),
                                    Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(15.dp))
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    val favoriteViewModel: FavoriteViewModel = viewModel()
                    val downloadViewModel: DownloadViewModel = viewModel()
                    val collected = remember {
                        mutableStateOf(false)
                    }
                    viewModel.movieBean?.let {
                        collected.value =
                            favoriteViewModel.isCollected(it.id)
                                .collectAsState(initial = false).value
                    }

                    Spacer(modifier = Modifier.width(25.dp))

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1F)
                            .background(
                                MaterialTheme.colors.primaryVariant.copy(0.3F),
                                shape = RoundedCornerShape(6.dp)
                            )
                            .clip(RoundedCornerShape(6.dp))
                            .clickable {
                                viewModel.movieBean?.let { movieBean ->
                                    if (MediaPlayerManager.getMediaController()?.getUrl?.endsWith(".mp4") == true) {
                                        coroutineScope.launch {
                                            scaffoldState.snackbarHostState.showSnackbar("视频已缓存")
                                        }
                                    } else {
                                        downloadViewModel.launch {
                                            downloadViewModel
                                                .get(
                                                    MediaPlayerManager.getMediaController()?.getUrl?.md5()
                                                        ?: ""
                                                )
                                                .collect {
                                                    if (it?.isDownloading() == true) {
                                                        coroutineScope.launch {
                                                            scaffoldState.snackbarHostState.showSnackbar(
                                                                "正在下载中"
                                                            )
                                                        }
                                                    } else {
                                                        downloadViewModel.enqueue(
                                                            MediaPlayerManager.getMediaController()?.getUrl
                                                                ?: "",
                                                            movieBean
                                                        )
                                                        coroutineScope.launch {
                                                            scaffoldState.snackbarHostState.showSnackbar(
                                                                "已添加到下载队列"
                                                            )
                                                        }
                                                    }
                                                }
                                        }
                                    }
                                }
                            }
                    ) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Icon(
                            painterResource(id = R.drawable.ic_movie_download),
                            contentDescription = null,
                            tint = MaterialTheme.colors.secondaryVariant,
                            modifier = Modifier.size(35.dp)
                        )
                        Spacer(modifier = Modifier.height(5.dp))
                        Text(
                            text = "缓存",
                            color = MaterialTheme.colors.onPrimary.copy(0.5F),
                            fontSize = 15.sp
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                    Spacer(modifier = Modifier.width(25.dp))
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1F)
                            .background(
                                MaterialTheme.colors.primaryVariant.copy(0.3F),
                                shape = RoundedCornerShape(6.dp)
                            )
                            .clip(RoundedCornerShape(6.dp))
                            .clickable {
                                if (collected.value) {
                                    favoriteViewModel.delete(viewModel.movieBean?.id ?: 0)
                                    collected.value = false
                                } else {
                                    favoriteViewModel.insert(viewModel.movieBean)
                                    collected.value = true
                                }
                            }

                    ) {
                        Spacer(modifier = Modifier.height(10.dp))
                        val tintColor by animateColorAsState(
                            targetValue = if (collected.value) MaterialTheme.colors.secondary.copy(
                                0.8F
                            ) else MaterialTheme.colors.secondaryVariant,
                            animationSpec = tween(200)
                        )
                        Icon(
                            painterResource(id = R.drawable.ic_movie_favorite),
                            contentDescription = null,
                            tint = tintColor,
                            modifier = Modifier.size(35.dp)
                        )
                        Spacer(modifier = Modifier.height(5.dp))
                        Text(
                            text = if (collected.value) "已收藏" else "收藏",
                            color = MaterialTheme.colors.onPrimary.copy(0.5F),
                            fontSize = 15.sp
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                    Spacer(modifier = Modifier.width(25.dp))
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1F)
                            .background(
                                MaterialTheme.colors.primaryVariant.copy(0.3F),
                                shape = RoundedCornerShape(6.dp)
                            )
                            .clip(RoundedCornerShape(6.dp))
                            .clickable {
                                val intent = Intent(Intent.ACTION_SEND)
                                intent.type = "text/plain"
                                intent.putExtra(
                                    Intent.EXTRA_TEXT,
                                    "我在爱电影上发现一部非常好看的影视剧《${viewModel.movieBean?.title}》，快来一起看吧!爱电影官网:${Constant.OFFICIAL_URL}"
                                )
                                navController.context.startActivity(
                                    Intent.createChooser(
                                        intent,
                                        "分享给好友"
                                    )
                                )
                            }

                    ) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Icon(
                            painterResource(id = R.drawable.ic_movie_share),
                            contentDescription = null,
                            tint = MaterialTheme.colors.secondaryVariant,
                            modifier = Modifier.size(35.dp)
                        )
                        Spacer(modifier = Modifier.height(5.dp))
                        Text(
                            text = "分享",
                            color = MaterialTheme.colors.onPrimary.copy(0.5F),
                            fontSize = 15.sp
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                    Spacer(modifier = Modifier.width(25.dp))
                }

                //广告
//                Card(
//                    modifier = Modifier
//                        .padding(16.dp)
//                        .height(80.dp)
//                        .fillMaxWidth(),
//                    contentColor = Background,
//                    backgroundColor = MaterialTheme.colors.onPrimary
//                ) {
//                    Column(
//                        verticalArrangement = Arrangement.Center,
//                        horizontalAlignment = Alignment.CenterHorizontally
//                    ) {
//                        Text(text = "广告位")
//                    }
//                }
                Spacer(modifier = Modifier.height(15.dp))
                //猜你喜欢
                Row(
                    modifier = Modifier.padding(start = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "猜你喜欢",
                        fontSize = 16.sp,
                        color = MaterialTheme.colors.onPrimary,
                        modifier = Modifier.weight(1F),
                        fontWeight = FontWeight.Medium
                    )

//                    TextButton(
//                        onClick = { navController.navigate(Screen.CategoryList.route) },
//                        modifier = Modifier.padding(end = 5.dp)
//                    ) {
//                        Text(
//                            text = "查看更多",
//                            fontSize = 13.sp,
//                            color = MaterialTheme.colors.onPrimary
//                        )
//                    }
                }
                Spacer(modifier = Modifier.height(5.dp))
                VerticalGrid(columns = 3, modifier = Modifier.padding(horizontal = 10.dp)) {
                    viewModel.movieItems?.apply {
                        forEach {
                            ConciseMovieItem(it, navController = rememberNavController())
                        }
                    } ?: kotlin.run {
                        for (index in 0 until 6) {
                            ConciseMovieItem(
                                movieBean = null,
                                navController = rememberNavController()
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(15.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun Summary(
    viewModel: DetailViewModel,
    coroutineScope: CoroutineScope,
    scaffoldState: BottomSheetScaffoldState,
    dialogType: MutableState<Int>,
    hasSummaryButton: Boolean,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "${viewModel.movieBean?.title}",
            fontSize = 18.sp,
            color = MaterialTheme.colors.onPrimary,
            fontStyle = FontStyle.Italic,
            modifier = Modifier
                .weight(1F)
                .padding(horizontal = 16.dp)
                .applyPlaceholder(viewModel.movieBean == null),
            fontWeight = FontWeight.SemiBold
        )
        if (hasSummaryButton) {
            TextButton(onClick = {
                coroutineScope.launch {
                    if (scaffoldState.bottomSheetState.isCollapsed) {
                        dialogType.value = 0
                        scaffoldState.bottomSheetState.expand()
                    } else {
                        scaffoldState.bottomSheetState.collapse()
                    }
                }
            }, modifier = Modifier.padding(end = 5.dp)) {
                Text(
                    text = "简介>",
                    fontSize = 13.sp,
                    color = MaterialTheme.colors.onPrimary.copy(0.5F)
                )
            }
        }
    }
    if (!hasSummaryButton) {
        Spacer(modifier = Modifier.height(10.dp))
    }
    Spacer(modifier = Modifier.height(5.dp))
    Row(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .applyPlaceholder(viewModel.movieBean == null)
    ) {
        Text(
            text = "${viewModel.movieBean?.year} | ",
            color = MaterialTheme.colors.onPrimary.copy(0.5F),
            fontSize = 14.sp
        )
        Text(
            text = "${viewModel.movieBean?.rating} | ",
            color = MaterialTheme.colors.onPrimary.copy(0.5F),
            fontSize = 14.sp
        )
        Text(
            text = "${viewModel.movieBean?.area} | ",
            color = MaterialTheme.colors.onPrimary.copy(0.5F),
            fontSize = 14.sp
        )
        Text(
            text = "${viewModel.movieBean?.type}",
            color = MaterialTheme.colors.onPrimary.copy(0.5F),
            fontSize = 14.sp
        )
    }
}

@Composable
fun SerialItem(index: Int, url: String?, modifier: Modifier) {
    val isChecked =
        MediaPlayerManager.getMediaController()?.playIndex?.value == index

    val contentColor by animateColorAsState(
        targetValue = if (isChecked) MaterialTheme.colors.primaryVariant else MaterialTheme.colors.primary,
        animationSpec = tween(500)
    )
    val backgroundColor by animateColorAsState(
        targetValue = if (isChecked) MaterialTheme.colors.secondary.copy(0.8F) else MaterialTheme.colors.secondary.copy(
            0.3F
        ),
        animationSpec = tween(500)
    )
    Card(
        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
        contentColor = contentColor,
        backgroundColor = backgroundColor,
        elevation = 0.dp
    ) {
        val downloadViewModel: DownloadViewModel = viewModel()
        Column(
            Modifier
                .fillMaxSize()
                .clickable {
                    MediaPlayerManager.getMediaController()?.playIndex?.value = index
                    url?.let {
//                        MediaPlayerManager
//                            .getMediaController()
//                            ?.stop()
                        play(uri = Uri.parse(it), downloadViewModel = downloadViewModel)
                    }
                },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "${index + 1}",
                fontStyle = FontStyle.Italic,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = modifier
            )
        }
    }
}

@Composable
fun DynamicTheme(imageUrl: String, content: @Composable (color: Color) -> Unit) {
    val surfaceColor = MaterialTheme.colors.surface
    val dominantColorState = rememberDominantColorState(
        defaultColor = MaterialTheme.colors.surface
    ) { color ->
        color.contrastAgainst(surfaceColor) >= 1f
    }


    DynamicThemePrimaryColorsFromImage(dominantColorState) {
        LaunchedEffect(imageUrl) {
            if (imageUrl.isNotEmpty()) {
                dominantColorState.updateColorsFromImageUrl(imageUrl)
            } else {
                dominantColorState.reset()
            }
        }
        val primary = animateColorAsState(
            targetValue = dominantColorState.color,
            TweenSpec(1400)
        )
        content(primary.value)
    }
}

private fun play(uri: Uri, downloadViewModel: DownloadViewModel) {
    if (App.INSTANCE?.enabledPlay == false) return
    downloadViewModel.launch {
        downloadViewModel.get(uri.toString().md5()).collect {
            it?.takeIf { it.isDownloaded() && !TextUtils.isEmpty(it.path) }?.let {
                Logger.i("play for cache ${it.path}")
                MediaPlayerManager.getMediaController()?.play(it.path ?: "")
            } ?: kotlin.run {
                Logger.i("play for url $uri")
                MediaPlayerManager.getMediaController()?.play(uri)
            }
        }
    }
}

//@RequiresApi(Build.VERSION_CODES.Q)
//@Preview(showBackground = true)
//@Composable
//fun DetailPreview() {
//    IMovieTheme {
//        DetailPage(viewModel())
//    }
//}