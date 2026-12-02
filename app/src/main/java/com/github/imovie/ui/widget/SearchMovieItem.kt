package com.github.imovie.ui.widget

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.rememberImagePainter
import coil.transform.GrayscaleTransformation
import com.github.imovie.App
import com.github.imovie.entities.MovieBean
import com.github.imovie.ui.activities.DetailActivity

/**
 * Copyright (C), 2020-2021, 中传互动（湖北）信息技术有限公司
 * @Author: pym
 * @Date: 2022/3/29:17:04
 * @Description:
 */

@Composable
fun SearchMovieItem(navController: NavController, movieBean: MovieBean?) {
    Spacer(modifier = Modifier.height(6.dp))
    Row(
        Modifier
            .padding(horizontal = 10.dp)
            .fillMaxSize()
    ) {
        Card(
            modifier = Modifier
                .padding(5.dp),
            contentColor = MaterialTheme.colors.background,
            backgroundColor = MaterialTheme.colors.primaryVariant,
            border = BorderStroke(5.dp, Color.Transparent),
            shape = MaterialTheme.shapes.medium
        ) {
            Image(
                painter = rememberImagePainter(
                    data = movieBean?.cover,
                    builder = {
                        crossfade(true)
                        if (App.INSTANCE?.appConfig?.greyTheme == true) {
                            transformations(GrayscaleTransformation())
                        }
                    }
                ),
                contentScale = ContentScale.Crop,
                contentDescription = null,
                modifier = Modifier
                    .height(150.dp)
                    .width(100.dp)
                    .applyPlaceholder(movieBean == null)
            )
        }
        Column(
            Modifier
                .fillMaxWidth()
                .height(150.dp)
        ) {
            Text(
                text = movieBean?.title ?: "", color = MaterialTheme.colors.onPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .padding(horizontal = 4.dp, vertical = 5.dp)
                    .fillMaxWidth()
                    .applyPlaceholder(movieBean == null),
                maxLines = 1
            )
            Text(
                text = movieBean?.type ?: "",
                color = MaterialTheme.colors.onPrimary.copy(0.5F),
                fontSize = 12.sp,
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .fillMaxWidth()
                    .applyPlaceholder(movieBean == null),
                maxLines = 1
            )
            Text(
                text = movieBean?.introduction ?: "", color = MaterialTheme.colors.onPrimary.copy(0.5F),
                fontSize = 12.sp,
                modifier = Modifier
                    .padding(horizontal = 4.dp, vertical = 5.dp)
                    .fillMaxWidth()
                    .applyPlaceholder(movieBean == null),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.weight(1F))
            Button(
                modifier = Modifier
                    .height(35.dp)
                    .padding(horizontal = 4.dp),
                onClick = {
                    movieBean?.apply {
                        DetailActivity.start(navController.context, vodId)
                    }
                },
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(backgroundColor = MaterialTheme.colors.primaryVariant)
            ) {
                val text = if (App.INSTANCE?.enabledPlay == true) "立即播放" else "查看详情"
                Text(text = text, color = MaterialTheme.colors.onPrimary, fontSize = 14.sp, modifier = Modifier.applyPlaceholder(movieBean == null))
            }
        }
    }
}