package com.github.imovie.ui.widget

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.accompanist.insets.statusBarsPadding

/**
 * @PackageName : com.github.imovie.ui.widget
 * @Author : Waiting
 * @Date :   2022/2/9 15:15
 */
@Composable
fun CommonTopBar(
    title: String = "标题",
    actionContent: @Composable (() -> Unit?)? = null,
    navigationBlock: () -> Unit,
) {
    TopAppBar(title = {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.statusBarsPadding()) {
            IconButton(onClick = { navigationBlock() }, modifier = Modifier.size(25.dp)) {
                Icon(
                    Icons.Filled.ArrowBack,
                    contentDescription = null,
                    tint = MaterialTheme.colors.onPrimary
                )
            }
            Text(
                text = title,
                color = MaterialTheme.colors.onPrimary,
                modifier = Modifier
                    .padding(horizontal = 10.dp)
                    .weight(1F),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            actionContent?.invoke()
        }
    }, modifier = Modifier.height(80.dp), backgroundColor = MaterialTheme.colors.background)
}