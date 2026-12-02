package com.github.imovie.ui.mine

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.Card
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.github.imovie.App
import com.github.imovie.R
import com.github.imovie.ui.activities.AgreementActivity
import com.github.imovie.ui.activities.Screen
import com.github.imovie.ui.widget.LottieAnimation
import com.github.imovie.ui.widget.MainTopBar
import com.github.imovie.ui.widget.VersionUpdateDialog
import com.github.imovie.utils.Constant
import com.github.imovie.utils.DataSaver
import com.github.imovie.utils.LocalNavHostController
import com.github.imovie.utils.Utils
import com.github.imovie.viewmodels.UserViewModel
import com.google.accompanist.insets.statusBarsHeight
import com.umeng.commonsdk.utils.UMUtils


/**
 * Copyright (C), 2020-2022, 中传互动（湖北）信息技术有限公司
 * Author: HeChao
 * Date: 2022/1/24 15:48
 * Description:
 */
@Composable
fun MinePage() {
    val navController = LocalNavHostController.current
    val userViewModel: UserViewModel = viewModel()
    VersionUpdateDialog(userViewModel)
    Box(contentAlignment = Alignment.TopCenter) {
        LottieAnimation(rawRes = R.raw.mine_background, modifier = Modifier
            .height(203.dp)
            .align(alignment = Alignment.TopCenter)
            .background(Color.LightGray))
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .background(MaterialTheme.colors.background.copy(0.5F))
        ) {
            Spacer(
                modifier = Modifier
                    .statusBarsHeight()
                    .fillMaxWidth()
            )

            MainTopBar(
                title = "",
                Icons.Filled.Settings,
                onClick = { navController.navigate(Screen.Setting.route) })
            Row(modifier = Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(100.dp)) {
                    LottieAnimation(rawRes = R.raw.avatar)
                }

                Spacer(modifier = Modifier.width(15.dp))

                Text(
                    text = DataSaver.INSTANCE.readData(Constant.USER_MOBILE_KEY, "注册/登录"),
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 20.sp,
                    modifier = Modifier.clickable {
                        if (DataSaver.INSTANCE.readData(Constant.USER_MOBILE_KEY, "")
                                .isBlank()
                        ) {
                            navController.navigate(Screen.Login.route)
                        }
                    })
            }
            Spacer(modifier = Modifier.height(50.dp))
//        Card(
//            modifier = Modifier
//                .height(80.dp)
//                .fillMaxWidth()
//                .padding(horizontal = 16.dp)
//                .clickable { },
//            backgroundColor = Purple700
//        ) {
//            Column(verticalArrangement = Arrangement.Center, modifier = Modifier.padding(16.dp)) {
//                Text(text = "开通会员")
//            }
//        }
            Card(
                modifier = Modifier.padding(16.dp),
                backgroundColor = MaterialTheme.colors.onBackground,
                elevation = 0.dp
            ) {
                Row(modifier = Modifier.fillMaxWidth()) {

                    MenuItem(
                        modifier = Modifier
                            .weight(1F)
                            .clickable { navController.navigate(Screen.CacheManager.route) },
                        itemText = "缓存",
                        iconId = R.drawable.ic_cache
                    )
                    if (App.INSTANCE?.enabledPlay == true) {
                        MenuItem(
                            modifier = Modifier
                                .weight(1F)
                                .clickable { navController.navigate(Screen.History.route) },
                            itemText = "历史",
                            iconId = R.drawable.ic_history
                        )
                    }
                    MenuItem(
                        modifier = Modifier
                            .weight(1F)
                            .clickable { navController.navigate(Screen.Favorite.route) },
                        itemText = "收藏",
                        iconId = R.drawable.ic_favorite
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Card(
                modifier = Modifier.padding(horizontal = 16.dp),
                backgroundColor = MaterialTheme.colors.onBackground,
                elevation = 0.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                ) {
                    MenuItem(
                        modifier = Modifier
                            .weight(1F)
                            .clickable { navController.navigate(Screen.Feedback.route) },
                        itemText = "意见反馈",
                        iconId = R.drawable.ic_feedback
                    )

                    MenuItem(
                        modifier = Modifier
                            .weight(1F)
                            .clickable {
//                            navController.navigate(Screen.Share.route)
//                            return@clickable
                                val userId = DataSaver.INSTANCE.readData<String>(Constant.USER_ID_KEY)
                                val shareUrl =
                                    if (userId?.isNotBlank() == true) Constant.OFFICIAL_URL + "?uid=${userId}" else Constant.OFFICIAL_URL
                                val intent = Intent(Intent.ACTION_SEND)
                                intent.type = "text/plain"
                                intent.putExtra(
                                    Intent.EXTRA_TEXT,
                                    "告诉你一个秘密，我发现了一个宝藏App，在这里看电影完全免费还没有任何广告，每天更新大量资源，快来下载使用吧:${shareUrl}"
                                )
                                navController.context.startActivity(
                                    Intent.createChooser(
                                        intent,
                                        "将爱电影发送给好友"
                                    )
                                )
                            }, itemText = "应用分享", iconId = R.drawable.ic_share
                    )
                    MenuItem(
                        modifier = Modifier
                            .weight(1F)
                            .clickable {
                                if ("google" == UMUtils.getChannelByXML(navController.context)) {
                                    Utils.openMarket(navController.context)
                                } else {
                                    userViewModel.checkVersion()
                                }
                            }, itemText = "更新应用", iconId = R.drawable.ic_update
                    )
                    MenuItem(
                        modifier = Modifier
                            .weight(1F)
                            .clickable {
//                            navController.navigate(
//                                Screen.Agreement.route + "/免责申明"
//                            )
                                AgreementActivity.start(
                                    navController.context,
                                    "APP免责申明",
                                    Constant.DISCLAIMER_URL
                                )
                            },
                        itemText = "免责申明", iconId = R.drawable.ic_affirms
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
//
//        Card(
//            modifier = Modifier
//                .padding(16.dp)
//                .fillMaxWidth()
//                .height(100.dp),
//            backgroundColor = Purple700
//        ) {
//            Column(
//                verticalArrangement = Arrangement.Center,
//                horizontalAlignment = Alignment.CenterHorizontally
//            ) {
//                Text(text = "广告位")
//            }
//        }
        }
    }
}

@Composable
fun MenuItem(modifier: Modifier, itemText: String, iconId: Int) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Spacer(modifier = Modifier.height(15.dp))
        Icon(
            painterResource(id = iconId),
            contentDescription = null,
            modifier = Modifier.size(30.dp),
            tint = MaterialTheme.colors.onPrimary
        )
        Text(
            text = itemText,
            color = MaterialTheme.colors.onPrimary,
            fontSize = 14.sp,
            modifier = Modifier.padding(vertical = 15.dp)
        )
    }
}