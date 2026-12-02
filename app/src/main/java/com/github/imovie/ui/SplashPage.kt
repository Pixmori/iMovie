package com.github.imovie.ui

import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.github.imovie.App
import com.github.imovie.R
import com.github.imovie.ui.activities.AgreementActivity
import com.github.imovie.ui.widget.LottieAnimation
import com.github.imovie.utils.Constant
import com.github.imovie.utils.DataSaver
import com.google.accompanist.systemuicontroller.rememberSystemUiController
import kotlinx.coroutines.delay

/**
 * Copyright (C), 2020-2021, 中传互动（湖北）信息技术有限公司
 * @Author: pym
 * @Date: 2022/1/26:15:27
 * @Description:
 */
@Composable
fun Splash(onClose: () -> Unit, onSplashCompleted: () -> Unit) {
    rememberSystemUiController().run {
        setStatusBarColor(
            Color.Transparent,
            darkIcons = MaterialTheme.colors.isLight
        )
        setNavigationBarColor(Color.Transparent)
    }
    val scale = remember {
        mutableStateOf(0f)
    }
    LaunchedEffect(key1 = Unit, block = {
        animate(0f, 1f, animationSpec = tween(300)) { value, _ ->
            scale.value = value
        }
    })

    Column(
        Modifier
            .fillMaxSize()
            .background(Color.Transparent),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom
    ) {
        Box(
            modifier = Modifier
                .size(100.dp)
        ) {
            LottieAnimation(rawRes = R.raw.loading, modifier = Modifier.graphicsLayer(scaleX = scale.value, scaleY = scale.value))
        }
        Text(
            text = stringResource(id = R.string.app_name),
            color = Color.LightGray,
            fontWeight = FontWeight.SemiBold,
            fontFamily = FontFamily.SansSerif,
            fontSize = 20.sp,
            modifier = Modifier.graphicsLayer(scaleX = scale.value, scaleY = scale.value)
        )

        Spacer(modifier = Modifier.height(50.dp))
    }
    if (!DataSaver.INSTANCE.readData(Constant.IS_AGREEMENT, false)) {
        Dialog(
            onDismissRequest = { }) {
            Column(
                modifier = Modifier
                    .padding(35.dp)
                    .wrapContentHeight()
                    .background(Color(0xFF191919), RoundedCornerShape(4))
            ) {
                Text(
                    text = "用户须知",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 20.dp, bottom = 8.dp),
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colors.onPrimary
                )
                val annotation = buildAnnotatedString {
                    append("“爱电影”主要提供影视查看,我们在向您提供服务时，可能需要收集使用您账号相关信息及调用账号服务,存储,读取手机状态和身份,和一点网络信息及网络服务权限，我们承诺您的个人信息仅用于我们声明的目的。点击“同意”即表示您同意上述内容")
                    pushStringAnnotation(tag = "用户协议", annotation = Constant.AGREEMENT_URL)
                    withStyle(
                        style = SpanStyle(
                            fontSize = 14.sp,
                            color = MaterialTheme.colors.onPrimary
                        )
                    ) {
                        append("用户协议")
                    }
                    pop()
                    append("以及")
                    pushStringAnnotation(tag = "隐私政策", annotation = Constant.PRIVACY_URL)
                    withStyle(
                        style = SpanStyle(
                            fontSize = 14.sp,
                            color = MaterialTheme.colors.onPrimary
                        )
                    ) {
                        append("隐私政策")
                    }
                    pop()
                    append("。")
                }
                val tags = listOf("用户协议", "隐私政策")
                val activity = LocalContext.current
                ClickableText(
                    style = TextStyle(color = MaterialTheme.colors.onPrimary, fontSize = 13.sp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    text = annotation,
                    onClick = { offset ->
                        tags.forEach { tag ->
                            annotation.getStringAnnotations(tag = tag, start = offset, end = offset)
                                .firstOrNull()?.let {
                                    AgreementActivity.start(activity, tag, it.item)
                                }
                        }
                    })
                Spacer(modifier = Modifier.height(15.dp))
                Button(
                    onClick = {
                        DataSaver.INSTANCE.saveData(Constant.IS_AGREEMENT, true)
                        App.INSTANCE?.initSdk()
                        onSplashCompleted()
                    },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(backgroundColor = Color(0xFF1E1E1E)),
                    modifier = Modifier
                        .height(38.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 30.dp)
                ) {
                    Text(text = "同意并继续", color = MaterialTheme.colors.onPrimary, fontSize = 14.sp)
                }
                Text(
                    text = "退出",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(15.dp)
                        .clickable {
                            onClose()
                        },
                    fontSize = 15.sp,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colors.onPrimary
                )
            }
        }
    } else {
        LaunchedEffect(Unit) {
            delay(1000)
            onSplashCompleted()
        }
    }
}