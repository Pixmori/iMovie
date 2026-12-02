package com.github.imovie.ui.mine

import android.app.UiModeManager
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.GridCells
import androidx.compose.foundation.lazy.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.imovie.ui.theme.currentTheme
import com.github.imovie.ui.widget.CommonTopBar
import com.github.imovie.utils.Constant
import com.github.imovie.utils.DataSaver
import com.github.imovie.utils.LocalNavHostController
import com.github.imovie.utils.ThemeManager

/**
 * Copyright (C), 2020-2022, 中传互动（湖北）信息技术有限公司
 * Author: HeChao
 * Date: 2022/4/12 16:13
 * Description:
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ThemePage() {
    var navController = LocalNavHostController.current
    Scaffold(topBar = {
        CommonTopBar(title = "主题设置") { navController.navigateUp() }
    }, backgroundColor = MaterialTheme.colors.background) {

        val followSystem = remember {
            mutableStateOf(ThemeManager.isFollowSystem())
        }
        val custom = remember {
            mutableStateOf(ThemeManager.isCustomTheme() && !followSystem.value)
        }
        val context = LocalContext.current

        Column {
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                Text(
                    text = "跟随系统",
                    fontSize = 14.sp,
                    color = MaterialTheme.colors.onPrimary,
                    modifier = Modifier.weight(1F)
                )

                Switch(checked = followSystem.value, colors = SwitchDefaults.colors(
                    checkedThumbColor = MaterialTheme.colors.secondary,
                    checkedTrackColor = MaterialTheme.colors.secondary.copy(0.5F),
                    uncheckedThumbColor = MaterialTheme.colors.secondaryVariant,
                    uncheckedTrackColor = MaterialTheme.colors.secondaryVariant.copy(0.5F)
                ), onCheckedChange = {
                    DataSaver.INSTANCE.saveData(Constant.THEME_MODE_FOLLOW_SYSTEM, it)
                    followSystem.value = it
                    if (it) {
                        custom.value = false
                        if (ThemeManager.isDarkThemeMode(context)) {
                            currentTheme.value = ThemeManager.ThemeMode.Dark
                        } else {
                            currentTheme.value = ThemeManager.ThemeMode.Custom
                        }
                        DataSaver.INSTANCE.saveData(
                            Constant.THEME_CURRENT,
                            ThemeManager.ThemeMode.Custom.name
                        )
                    } else {
                        if (DataSaver.INSTANCE.readData<String>(Constant.THEME_CURRENT) != null) {
                            custom.value = true
                            currentTheme.value = ThemeManager.ThemeMode.Dark
                            currentTheme.value = ThemeManager.ThemeMode.Custom
                        }
                    }
                })
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                Text(
                    text = "自定义",
                    fontSize = 14.sp,
                    color = MaterialTheme.colors.onPrimary,
                    modifier = Modifier.weight(1F)
                )

                Switch(checked = custom.value, enabled = !followSystem.value,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = MaterialTheme.colors.secondary,
                        checkedTrackColor = MaterialTheme.colors.secondary.copy(0.5F),
                        uncheckedThumbColor = MaterialTheme.colors.secondaryVariant,
                        uncheckedTrackColor = MaterialTheme.colors.secondaryVariant.copy(0.5F),
                        disabledUncheckedThumbColor = Color.DarkGray,
                        disabledUncheckedTrackColor = Color.Gray.copy(0.3F)
                    ),
                    onCheckedChange = {
                        custom.value = it
                        DataSaver.INSTANCE.saveData(Constant.THEME_MODE_CUSTOM, it)

                        if (it) {
                            (context.getSystemService(Context.UI_MODE_SERVICE) as? UiModeManager)?.nightMode =
                                UiModeManager.MODE_NIGHT_NO
                        } else {
                            currentTheme.value = ThemeManager.ThemeMode.Custom
                            DataSaver.INSTANCE.saveData(
                                Constant.THEME_CURRENT,
                                ThemeManager.ThemeMode.Custom.name
                            )
                        }
                    })
            }

            AnimatedVisibility(
                visible = custom.value,
                enter = fadeIn(tween(300)),
                exit = fadeOut(tween(300))
            ) {
                LazyVerticalGrid(
                    cells = GridCells.Fixed(3),
                    contentPadding = PaddingValues(20.dp),
                    content = {
                        items(ThemeManager.themeList()) { theme ->
                            ThemeColorItem(theme)
                        }
                    })
            }
        }
    }
}

@Composable
fun ThemeColorItem(theme: ThemeManager.ThemeMode) {
    Card(
        backgroundColor = theme.colors.primary,
        contentColor = theme.colors.primaryVariant,
        elevation = 10.dp,
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier
            .padding(5.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable {
                DataSaver.INSTANCE.saveData(Constant.THEME_CURRENT, theme.name)
                currentTheme.value = theme
            }) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .size(50.dp, 50.dp)
                .background(theme.colors.primaryVariant)
        ) {
            Text(text = theme.name, color = theme.colors.onPrimary, fontSize = 15.sp)

            if (currentTheme.value == theme) {
                Icon(Icons.Filled.Check, contentDescription = null, tint = theme.colors.onPrimary)
            }
        }
    }
}