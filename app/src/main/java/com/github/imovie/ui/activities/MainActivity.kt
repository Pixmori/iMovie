package com.github.imovie.ui.activities

import android.content.Intent
import android.os.Bundle
import android.text.TextUtils
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.activity.compose.setContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import com.alibaba.fastjson.JSONObject
import com.fm.openinstall.OpenInstall
import com.fm.openinstall.listener.AppInstallAdapter
import com.fm.openinstall.listener.AppWakeUpAdapter
import com.fm.openinstall.model.AppData
import com.github.imovie.ui.Login
import com.github.imovie.ui.category.CategoryListPage
import com.github.imovie.ui.category.CategoryPage
import com.github.imovie.ui.home.HomePage
import com.github.imovie.ui.home.SearchPage
import com.github.imovie.ui.mine.*
import com.github.imovie.ui.theme.IMovieTheme
import com.github.imovie.ui.widget.VersionUpdateDialog
import com.github.imovie.utils.*
import com.github.imovie.viewmodels.UserViewModel
import com.google.accompanist.insets.ProvideWindowInsets
import com.google.accompanist.insets.navigationBarsHeight
import com.google.accompanist.navigation.animation.AnimatedNavHost
import com.google.accompanist.navigation.animation.composable
import com.google.accompanist.navigation.animation.rememberAnimatedNavController
import com.google.accompanist.pager.ExperimentalPagerApi
import com.google.accompanist.systemuicontroller.rememberSystemUiController

class MainActivity : ComponentActivity() {

    @OptIn(ExperimentalFoundationApi::class, ExperimentalAnimationApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, false)

        setContent {
            IMovieTheme(ThemeManager.isDarkThemeMode(this)) {
                ProvideWindowInsets {
                    Surface(color = MaterialTheme.colors.background) {
                        Column {
                            Column(modifier = Modifier.weight(1F)) {
                                InitialNavigation()
                            }
                            Spacer(
                                modifier = Modifier
                                    .navigationBarsHeight()
                                    .fillMaxWidth()
                            )
                        }
                    }
                    val userViewModel: UserViewModel = viewModel()
                    VersionUpdateDialog(userViewModel)
                    userViewModel.checkVersion(false)
                }
            }
        }
//        val executor = Executors.newCachedThreadPool() as ThreadPoolExecutor
//        JankStats.createAndTrack(window, executor) {
//            Logger.e("UiNanos==${it.frameDurationUiNanos}>>>${it.isJank}")
//        }
        OpenInstall.getInstall(object : AppInstallAdapter() {
            override fun onInstall(appData: AppData) {
                saveInstallData(appData)
            }
        })
        OpenInstall.getWakeUp(intent, wakeUpAdapter)
    }

    var wakeUpAdapter: AppWakeUpAdapter? = object : AppWakeUpAdapter() {
        override fun onWakeUp(appData: AppData) {
            saveInstallData(appData)
        }
    }

    private fun saveInstallData(appData: AppData) {
        appData.data?.let {
            val data = JSONObject.parseObject(it)
            if (null != data && data.isNotEmpty()) {
                DataSaver.INSTANCE.saveData(Constant.KEY_INVITE_USER_ID, data.getString("uid"))
            }
        }
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        OpenInstall.getWakeUp(intent, wakeUpAdapter)
    }

    override fun onDestroy() {
        super.onDestroy()
        wakeUpAdapter = null
    }
}

@OptIn(ExperimentalPagerApi::class, ExperimentalAnimationApi::class)
@ExperimentalFoundationApi
@Composable
fun InitialNavigation() {
    val bottomBarItems = listOf(Screen.Home, Screen.Category, Screen.Mine)
    val navController = rememberAnimatedNavController()
    val activity = LocalContext.current
    LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher?.addCallback(object :
        OnBackPressedCallback(true) {
        override fun handleOnBackPressed() {
            if (TextUtils.equals(
                    navController.currentBackStackEntry?.destination?.route,
                    Screen.Home.route
                )
            ) {
                val intent = Intent(Intent.ACTION_MAIN)
                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
                intent.addCategory(Intent.CATEGORY_HOME)
                activity.startActivity(intent)
            } else {
                navController.navigateUp()
            }
        }
    })

    val hasBottomBar = navController
        .currentBackStackEntryAsState().value?.destination?.route in bottomBarItems.map { it.route }

    rememberSystemUiController().run {
        setStatusBarColor(Color.Transparent, darkIcons = MaterialTheme.colors.isLight)
        setNavigationBarColor(Color.Transparent)
    }

    Scaffold(
        bottomBar = {
            if (hasBottomBar) {
                BottomNavigation(
                    modifier = Modifier.padding(vertical = 0.dp),
                    backgroundColor = MaterialTheme.colors.background
                ) {
                    val navBackStackEntry by navController.currentBackStackEntryAsState()
                    val currentDestination = navBackStackEntry?.destination
                    bottomBarItems.forEach { screen ->
                        BottomNavigationItem(
                            modifier = Modifier.align(Alignment.CenterVertically),
                            selectedContentColor = MaterialTheme.colors.secondary,
                            unselectedContentColor = MaterialTheme.colors.secondaryVariant,
                            icon = {
                                Icon(
                                    when (screen.route) {
                                        Screen.Home.route -> Icons.Filled.Home
                                        Screen.Category.route -> Icons.Filled.List
                                        else -> Icons.Filled.Person
                                    }, contentDescription = null
                                )
                            },
                            label = { Text(screen.name) },
                            selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }) { innerPadding ->
        ProvideNavHostController(navHostController = navController) {
            AnimatedNavHost(
                navController = LocalNavHostController.current,
                startDestination = Screen.Home.route,
                Modifier
                    .padding(innerPadding),
            ) {
                composable(Screen.Login.route) { Login() }
                composable(
                    Screen.Home.route) {
                    HomePage()
                }
                composable(Screen.Category.route) { CategoryPage() }
                composable(
                    Screen.Mine.route) { MinePage() }

                composable(Screen.CategoryList.route + "/{title}/{category}", enterTransition = {
                    slideInHorizontally(initialOffsetX = {
                        it
                    })
                },
                    exitTransition = {
                        slideOutHorizontally(targetOffsetX = {
                            it
                        })
                    }) { navBackStack ->
                    CategoryListPage(
                        navBackStack.arguments?.getString("title"),
                        navBackStack.arguments?.getString("category")
                    )
                }
                composable(Screen.Search.route,
                    enterTransition = {
                        slideInHorizontally(initialOffsetX = {
                            it
                        })
                    },
                    exitTransition = {
                        slideOutHorizontally(targetOffsetX = {
                            it
                        })
                    }) { SearchPage() }
                composable(Screen.Setting.route,
                    enterTransition = {
                        slideInHorizontally(initialOffsetX = {
                            it
                        })
                    },
                    exitTransition = {
                        slideOutHorizontally(targetOffsetX = {
                            it
                        })
                    }) { SettingPage() }
                composable(Screen.CacheManager.route,
                    enterTransition = {
                        slideInHorizontally(initialOffsetX = {
                            it
                        })
                    },
                    exitTransition = {
                        slideOutHorizontally(targetOffsetX = {
                            it
                        })
                    }) { CacheManagerPage() }
                composable(Screen.History.route, enterTransition = {
                    slideInHorizontally(initialOffsetX = {
                        it
                    })
                },
                    exitTransition = {
                        slideOutHorizontally(targetOffsetX = {
                            it
                        })
                    }) { HistoryPage() }
                composable(Screen.Favorite.route, enterTransition = {
                    slideInHorizontally(initialOffsetX = {
                        it
                    })
                },
                    exitTransition = {
                        slideOutHorizontally(targetOffsetX = {
                            it
                        })
                    }) { FavoritePage() }
                composable(Screen.Feedback.route, enterTransition = {
                    slideInHorizontally(initialOffsetX = {
                        it
                    })
                }, exitTransition = {
                    slideOutHorizontally(targetOffsetX = {
                        it
                    })
                }) { FeedbackPage() }
                composable(Screen.Theme.route,
                    enterTransition = {
                        slideInHorizontally(initialOffsetX = {
                            it
                        })
                    },
                    exitTransition = {
                        slideOutHorizontally(targetOffsetX = {
                            it
                        })
                    }) { ThemePage() }
            }
        }
    }
}

//@ExperimentalFoundationApi
//@Preview(showBackground = true)
//@Composable
//fun DefaultPreview() {
//    IMovieTheme {
//        InitialNavigation()
//    }
//}

sealed class Screen(val route: String, val name: String) {
    object Splash : Screen("Splash", "引导页")
    object Login : Screen("Login", "登录")
    object Home : Screen("Home", "首页")
    object Search : Screen("Search", "搜索")
    object Category : Screen("Category", "分类")
    object Mine : Screen("Mine", "我的")
    object Setting : Screen("Setting", "设置")
    object CategoryList : Screen("CategoryList", "分类列表")
    object CacheManager : Screen("CacheManager", "缓存管理")
    object History : Screen("History", "播放历史")
    object Favorite : Screen("Favorite", "收藏夹")
    object Feedback : Screen("Feedback", "意见反馈")
    object Agreement : Screen("Agreement", "隐私协议")
    object Theme : Screen("Theme", "主题设置")
    object Share : Screen("Share", "分享")
}