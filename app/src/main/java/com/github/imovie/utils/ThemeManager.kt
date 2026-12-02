package com.github.imovie.utils

import android.app.UiModeManager
import android.content.Context
import androidx.compose.material.Colors
import androidx.compose.material.darkColors
import androidx.compose.material.lightColors
import androidx.compose.ui.graphics.Color
import com.github.imovie.ui.theme.*

/**
 * Copyright (C), 2020-2022, 中传互动（湖北）信息技术有限公司
 * Author: HeChao
 * Date: 2022/4/12 17:05
 * Description:
 */
object ThemeManager {

    fun themeList(): List<ThemeMode> {
        return arrayListOf(ThemeMode.Dark, ThemeMode.Light, ThemeMode.Custom)
    }

    fun isFollowSystem(): Boolean {
        return DataSaver.INSTANCE.readData(Constant.THEME_MODE_FOLLOW_SYSTEM, true)
    }

    fun isCustomTheme(): Boolean {
        return DataSaver.INSTANCE.readData(Constant.THEME_MODE_CUSTOM, false)
    }

    fun isDarkThemeMode(context: Context): Boolean {
        val uiModeManager = context.getSystemService(Context.UI_MODE_SERVICE) as UiModeManager
        return uiModeManager.nightMode == UiModeManager.MODE_NIGHT_YES
    }

    sealed class ThemeMode(val name: String, val colors: Colors) {
        object Custom : ThemeMode("自定义", Colors(
            primary = Default700,
            primaryVariant = Default800,
            secondary = Default100,
            secondaryVariant = Default500,
            background = Default700,
            surface = Default600,
            error = Red500,
            onPrimary = Default100,
            onSecondary = Default100,
            onBackground = Default800.copy(0.5F),
            onSurface = Default300,
            onError = Color.White,
            isLight = false
        ))

        object Light : ThemeMode("浅色", lightColors(
            primary = Color(0xFFEDEDED),
            primaryVariant = Color(0xFFEDEDED),
            secondary = Color.Gray,
            secondaryVariant = Color.LightGray,
            background = Color.White,
            error = Red500,
            onPrimary = Color.Gray,
            onBackground = Color(0xFFEDEDED).copy(0.25F),
            onSecondary = Color.DarkGray,
            onError = Color.White,
        ))

        object Dark : ThemeMode("深色", darkColors(
            primary = Color(0xFF111111),
            primaryVariant = Color(0xFF111111),
            secondary = Color.LightGray,
            secondaryVariant = Color.DarkGray,
            background = Color(0xFF191919),
            onPrimary = Color.White.copy(0.6F),
            onBackground = Color(0xFF1E1E1E),
            onSecondary = Color.White.copy(0.9F),
        ))
    }
}