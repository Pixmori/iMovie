package com.github.imovie.ui.widget

import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.sp

/**
 * Copyright (C), 2020-2022, 中传互动（湖北）信息技术有限公司
 * Author: HeChao
 * Date: 2022/3/23 18:22
 * Description:
 */
@Composable
fun TopBarAction(title: String, action: () -> Unit) {
    TextButton(onClick = {
        action.invoke()
    }) {
        Text(text = title, fontSize = 14.sp, color = MaterialTheme.colors.onPrimary)
    }
}