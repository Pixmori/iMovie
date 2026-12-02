package com.github.imovie.ui.widget

import androidx.compose.material.AlertDialog
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Copyright (C), 2020-2022, 中传互动（湖北）信息技术有限公司
 * Author: HeChao
 * Date: 2022/3/23 18:02
 * Description:
 */
@Composable
fun StandardDialog(
    title: String = "提示",
    content: String,
    dismissText: String = "取消",
    dismissClick: (() -> Unit)? = null,
    confirmText: String = "确定",
    confirmClick: (() -> Unit)? = null,
) {
    AlertDialog(
        backgroundColor = MaterialTheme.colors.background,
        onDismissRequest = { dismissClick?.invoke() },
        title = {
            Text(
                text = title,
                fontSize = 18.sp,
                color = MaterialTheme.colors.onPrimary.copy(0.5F),
                fontWeight = FontWeight.SemiBold
            )
        },
        text = {
            Text(
                text = content,
                fontSize = 16.sp,
                color = MaterialTheme.colors.onPrimary
            )
        },
        confirmButton = {
            TextButton(onClick = {
                confirmClick?.invoke()
            }) {
                Text(text = confirmText, fontSize = 14.sp, color = MaterialTheme.colors.secondary)
            }
        },
        dismissButton = {
            TextButton(onClick = {
                dismissClick?.invoke()
            }) {
                Text(text = dismissText, fontSize = 14.sp, color = MaterialTheme.colors.secondary)
            }
        })
}