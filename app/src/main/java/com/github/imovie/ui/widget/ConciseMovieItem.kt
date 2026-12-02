package com.github.imovie.ui.widget

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.AbsoluteRoundedCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.rememberImagePainter
import coil.request.CachePolicy
import coil.size.Scale
import coil.transform.GrayscaleTransformation
import com.github.imovie.App
import com.github.imovie.R
import com.github.imovie.entities.MovieBean
import com.github.imovie.ui.activities.DetailActivity

/**
 * @PackageName : com.github.imovie.ui.widget
 * @Author : Waiting
 * @Date :   2022/3/19 19:54
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ConciseMovieItem(
    movieBean: MovieBean?,
    navController: NavController,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit) = {},
) {
    Column(
        modifier = modifier
            .padding(5.dp)
            .background(MaterialTheme.colors.onBackground, shape = RoundedCornerShape(6.dp))
            .clip(RoundedCornerShape(6.dp))
            .applyPlaceholder(movieBean == null)
            .combinedClickable(onClick = {
                movieBean?.vodId?.let { DetailActivity.start(navController.context, it) }
            }, onLongClick = onLongClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box {
            Image(
                painter = rememberImagePainter(
                    data = movieBean?.cover,
                    builder = {
                        scale(Scale.FILL)
                        crossfade(300)
                        placeholder(R.drawable.ic_launcher_placeholder)
                        memoryCachePolicy(CachePolicy.ENABLED)
                        diskCachePolicy(CachePolicy.ENABLED)
                        if (App.INSTANCE?.appConfig?.greyTheme == true) {
                            transformations(GrayscaleTransformation())
                        }
                    }
                ),
                contentScale = ContentScale.Crop,
                contentDescription = null,
                modifier = Modifier
                    .height(150.dp)
                    .fillMaxWidth()
                    .clip(
                        shape = AbsoluteRoundedCornerShape(
                            topLeftPercent = 6,
                            topRightPercent = 6
                        )
                    )
            )
            Text(
                text = movieBean?.rating.toString(),
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(brush = Brush.verticalGradient(
                        arrayListOf(
                            MaterialTheme.colors.background.copy(0F),
                            MaterialTheme.colors.background.copy(0.1F),
                            MaterialTheme.colors.background.copy(0.2F),
                            MaterialTheme.colors.background.copy(0.3F),
                            MaterialTheme.colors.background.copy(0.4F),
                            MaterialTheme.colors.background.copy(0.5F),
                        )
                    ))
                    .padding(5.dp),
                fontWeight = FontWeight.SemiBold,
                color = Color.Red,
                fontSize = 12.sp,
                textAlign = TextAlign.End
            )
        }
        Text(
            text = movieBean?.title ?: "",
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(8.dp),
            color = MaterialTheme.colors.onPrimary,
            fontSize = 13.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}