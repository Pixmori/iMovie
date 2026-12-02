package com.github.imovie.ui.widget

import androidx.compose.foundation.layout.*
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * @PackageName : com.github.imovie.ui.widget
 * @Author : Waiting
 * @Date :   2022/2/9 17:19
 */
@Composable
fun MainTopBar(title: String, imageVector: ImageVector?, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
        ) {
            Text(
                title,
                modifier = Modifier
                    .wrapContentWidth()
                    .align(Alignment.Center),
                color = MaterialTheme.colors.onPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            imageVector?.let {
                IconButton(
                    onClick = { onClick() }, modifier = Modifier
                        .align(Alignment.CenterEnd)
                ) {
                    Icon(
                        imageVector,
                        contentDescription = null,
                        tint = MaterialTheme.colors.onPrimary
                    )
                }
            }

        }
    }
}