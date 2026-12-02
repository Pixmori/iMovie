package com.github.imovie.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import kotlin.math.max
import kotlin.math.min


val Red500 = Color(0xFFF44336)

val Default100 = Color(0xFFCFD8DC)
val Default300 = Color(0xFF90A4AE)
val Default500 = Color(0xFF607D8B)
val Default600 = Color(0xFF546E7A)
val Default700 = Color(0xFF455A64)
val Default800 = Color(0xFF37474F)

val ThemeBlack = Color(0xFF26282F)

fun Color.contrastAgainst(background: Color): Float {
    val fg = if (alpha < 1f) compositeOver(background) else this

    val fgLuminance = fg.luminance() + 0.05f
    val bgLuminance = background.luminance() + 0.05f

    return max(fgLuminance, bgLuminance) / min(fgLuminance, bgLuminance)
}
