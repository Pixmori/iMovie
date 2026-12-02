package com.github.imovie.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.TweenSpec
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material.Colors
import androidx.compose.material.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import com.github.imovie.utils.Constant
import com.github.imovie.utils.DataSaver
import com.github.imovie.utils.ThemeManager

val currentTheme = mutableStateOf(when (DataSaver.INSTANCE.readData<String>(Constant.THEME_CURRENT)) {
    ThemeManager.ThemeMode.Light.name -> {
        ThemeManager.ThemeMode.Light
    }
    ThemeManager.ThemeMode.Dark.name -> {
        ThemeManager.ThemeMode.Dark
    }
    ThemeManager.ThemeMode.Custom.name -> {
        ThemeManager.ThemeMode.Custom
    }
    else -> {
        ThemeManager.ThemeMode.Dark
    }
})

@Composable
fun IMovieTheme(darkTheme: Boolean = isSystemInDarkTheme(), themeMode: ThemeManager.ThemeMode = currentTheme.value, content: @Composable () -> Unit) {
    val colors =
        if ((darkTheme && ThemeManager.isFollowSystem())) {
            ThemeManager.ThemeMode.Dark.colors
        } else {
            when (themeMode) {
                ThemeManager.ThemeMode.Dark -> {
                    ThemeManager.ThemeMode.Dark.colors
                }
                ThemeManager.ThemeMode.Light -> {
                    ThemeManager.ThemeMode.Light.colors
                }
                else -> {
                    ThemeManager.ThemeMode.Custom.colors
                }
            }
        }

    val primary = animateColorAsState(targetValue = colors.primary, TweenSpec(600))
    val primaryVariant = animateColorAsState(targetValue = colors.primaryVariant, TweenSpec(600))
    val secondary = animateColorAsState(targetValue = colors.secondary, TweenSpec(600))
    val secondaryVariant = animateColorAsState(targetValue = colors.secondaryVariant, TweenSpec(600))
    val background = animateColorAsState(targetValue = colors.background, TweenSpec(600))
    val onPrimary = animateColorAsState(targetValue = colors.onPrimary, TweenSpec(600))

    val currentColors = Colors(primary = primary.value,
        primaryVariant = primaryVariant.value,
        secondary = secondary.value,
        secondaryVariant = secondaryVariant.value,
        background = background.value,
        surface = colors.surface,
        error = colors.error,
        onPrimary = onPrimary.value,
        onSecondary = colors.onSecondary,
        onBackground = colors.onBackground,
        onSurface = colors.onSurface,
        onError = colors.onError,
        isLight = colors.isLight
    )

    MaterialTheme(
        colors = currentColors,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}