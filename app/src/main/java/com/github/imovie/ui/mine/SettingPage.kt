package com.github.imovie.ui.mine

import android.text.TextUtils
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Scaffold
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role.Companion.Tab
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.github.imovie.BuildConfig
import com.github.imovie.R
import com.github.imovie.ui.activities.AgreementActivity
import com.github.imovie.ui.activities.Screen
import com.github.imovie.ui.widget.CommonTopBar
import com.github.imovie.ui.widget.StandardDialog
import com.github.imovie.ui.widget.VersionUpdateDialog
import com.github.imovie.utils.Constant
import com.github.imovie.utils.DataSaver
import com.github.imovie.utils.FileUtil
import com.github.imovie.utils.LocalNavHostController
import com.github.imovie.viewmodels.UserViewModel
import kotlinx.coroutines.flow.first

/**
 * Copyright (C), 2020-2022, 中传互动（湖北）信息技术有限公司
 * Author: HeChao
 * Date: 2022/2/16 9:41
 * Description:
 */
private sealed class DialogType(val type: Int, val title: String, val content: String) {
    object ClearCache : DialogType(0, "提示", "确认清除当前所有图片、视频缓存数据吗？")//清理缓存
    object Cancellation : DialogType(1, "确定注销当前账号？", "此操作不可逆，注销后将删除您的所有信息，并且无法用当前手机号再次登录，您也可以用该手机号再次注册")//用户注销
    object Logout : DialogType(2, "提示", "确认退出当前登录帐号？")//退出登录
}

@Composable
fun SettingPage() {
    val userViewModel: UserViewModel = viewModel()
    val navController = LocalNavHostController.current
    val cacheSize = remember {
        mutableStateOf(0L)
    }
    val refreshCache = remember {
        mutableStateOf(false)
    }
    val currentDialog = remember {
        mutableStateOf(-1)
    }
    LaunchedEffect(key1 = refreshCache.value, block = {
        cacheSize.value = userViewModel.getCacheSize.first()
    })

    VersionUpdateDialog(userViewModel)

    val triple: Triple<String, String, () -> Unit> = when (currentDialog.value) {
        DialogType.ClearCache.type ->
            Triple(DialogType.ClearCache.title, DialogType.ClearCache.content) {
                userViewModel.showDialog.value = false
                userViewModel.clearCache {
                    refreshCache.value = true
                }
            }
        DialogType.Cancellation.type -> {
            Triple(DialogType.Cancellation.title, DialogType.Cancellation.content) {
                DataSaver.INSTANCE.readData(
                    Constant.USER_MOBILE_KEY,
                    ""
                ).apply {
                    if (!TextUtils.isEmpty(this)) {
                        userViewModel.cancellation(this) {
                            Toast.makeText(navController.context, "帐号已注销", Toast.LENGTH_SHORT).show()
                            userViewModel.showDialog.value = false
                            DataSaver.INSTANCE.clearAll()
                            System.exit(1)
                        }
                    }
                }
            }
        }
        DialogType.Logout.type -> {
            Triple(DialogType.Logout.title, DialogType.Logout.content) {
                userViewModel.showDialog.value = false
                navController.navigate(Screen.Home.route)
                DataSaver.INSTANCE.clearAll()
            }
        }
        else -> {
            Triple("", "") {
            }
        }
    }

    RemindDialog(title = triple.first, content = triple.second, confirmClick = triple.third)

    Scaffold(topBar = {
        CommonTopBar("设置") { navController.navigateUp() }
    }) {
        Column(
            modifier = Modifier
                .background(MaterialTheme.colors.background)
                .fillMaxSize()
        ) {
            Row(
                modifier = Modifier
                    .padding(top = 10.dp)
                    .clickable(
                        onClick = {
                            userViewModel.checkVersion()
                        },
                        role = Tab
                    )
            ) {
                Text(
                    text = "当前版本",
                    color = MaterialTheme.colors.onPrimary,
                    fontSize = 15.sp,
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 15.dp, horizontal = 15.dp)
                )
                Text(
                    text = BuildConfig.VERSION_NAME,
                    color = MaterialTheme.colors.onPrimary,
                    fontSize = 12.sp,
                    modifier = Modifier.align(Alignment.CenterVertically)
                )
                Icon(
                    painter = painterResource(id = R.drawable.ic_next_array),
                    contentDescription = null,
                    Modifier
                        .size(20.dp)
                        .align(Alignment.CenterVertically),
                    tint = MaterialTheme.colors.onPrimary
                )
                Spacer(modifier = Modifier.size(10.dp))
            }
            Row(
                modifier = Modifier
                    .clickable(
                        onClick = {
                            navController.navigate(Screen.Theme.route)
                        },
                        role = Tab
                    )
            ) {
                Text(
                    text = "主题设置",
                    color = MaterialTheme.colors.onPrimary,
                    fontSize = 15.sp,
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 15.dp, horizontal = 15.dp)
                )
                Icon(
                    painter = painterResource(id = R.drawable.ic_next_array),
                    contentDescription = null,
                    Modifier
                        .size(20.dp)
                        .align(Alignment.CenterVertically),
                    tint = MaterialTheme.colors.onPrimary
                )
                Spacer(modifier = Modifier.size(10.dp))
            }

            Row(
                modifier = Modifier
                    .clickable(
                        onClick = {
                            currentDialog.value = DialogType.ClearCache.type
                            userViewModel.showDialog.value = true
                        },
                        role = Tab
                    )
            ) {
                Text(
                    text = "清理缓存",
                    color = MaterialTheme.colors.onPrimary,
                    fontSize = 15.sp,
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 15.dp, horizontal = 15.dp)
                )
                Text(
                    text = FileUtil.formatSize(cacheSize.value),
                    color = MaterialTheme.colors.onPrimary.copy(0.5F),
                    fontSize = 12.sp,
                    modifier = Modifier
                        .align(Alignment.CenterVertically)
                        .padding(horizontal = 5.dp)
                )
                Icon(
                    painter = painterResource(id = R.drawable.ic_next_array),
                    contentDescription = null,
                    Modifier
                        .size(20.dp)
                        .align(Alignment.CenterVertically),
                    tint = MaterialTheme.colors.onPrimary
                )
                Spacer(modifier = Modifier.size(10.dp))
            }

            Row(
                modifier = Modifier
                    .clickable(
                        onClick = {
//                            navController.navigate(
//                                Screen.Agreement.route + "/${"用户协议"}"
//                            )
                            AgreementActivity.start(
                                navController.context,
                                "用户协议",
                                Constant.AGREEMENT_URL
                            )

                        },
                        role = Tab
                    )
            ) {
                Text(
                    text = "用户协议",
                    color = MaterialTheme.colors.onPrimary,
                    fontSize = 15.sp,
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 15.dp, horizontal = 15.dp)
                )
                Icon(
                    painter = painterResource(id = R.drawable.ic_next_array),
                    contentDescription = null,
                    Modifier
                        .size(20.dp)
                        .align(Alignment.CenterVertically),
                    tint = MaterialTheme.colors.onPrimary
                )
                Spacer(modifier = Modifier.size(10.dp))

            }

            Row(
                modifier = Modifier
                    .clickable(
                        onClick = {
                            AgreementActivity.start(
                                navController.context,
                                "APP隐私政策",
                                Constant.PRIVACY_URL
                            )
//                            navController.navigate(
//                                Screen.Agreement.route + "/${"APP隐私政策"}"
//                            )
                        },
                        role = Tab
                    )
            ) {
                Text(
                    text = "隐私政策",
                    color = MaterialTheme.colors.onPrimary,
                    fontSize = 15.sp,
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 15.dp, horizontal = 15.dp)
                )
                Icon(
                    painter = painterResource(id = R.drawable.ic_next_array),
                    contentDescription = null,
                    Modifier
                        .size(20.dp)
                        .align(Alignment.CenterVertically),
                    tint = MaterialTheme.colors.onPrimary
                )
                Spacer(modifier = Modifier.size(10.dp))
            }

            if (DataSaver.INSTANCE.readData(Constant.USER_MOBILE_KEY, "").isNotBlank()){
            Row(
                modifier = Modifier
                    .clickable(
                        onClick = {
//                            userViewModel.isCancellation.value = true
                            currentDialog.value = DialogType.Cancellation.type
                            userViewModel.showDialog.value = true
                        },
                        role = Tab
                    )
            ) {
                Text(
                    text = "账号注销",
                    color = MaterialTheme.colors.onPrimary,
                    fontSize = 15.sp,
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 15.dp, horizontal = 15.dp)
                )
            }
            Row(
                modifier = Modifier
                    .clickable(
                        onClick = {
                            currentDialog.value = DialogType.Logout.type
                            userViewModel.showDialog.value = true
                        },
                        role = Tab
                    )
            ) {
                Text(
                    text = "退出登录",
                    color = MaterialTheme.colors.onPrimary,
                    fontSize = 15.sp,
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 15.dp, horizontal = 15.dp)
                )
            }
                }
        }
    }
}

@Composable
fun RemindDialog(title: String, content: String, confirmClick: () -> Unit) {
    val viewModel: UserViewModel = viewModel()

    if (viewModel.showDialog.value) {
        StandardDialog(title = title, content = content,
            dismissClick = { viewModel.showDialog.value = false },
            confirmClick = confirmClick
        )
    }
}

