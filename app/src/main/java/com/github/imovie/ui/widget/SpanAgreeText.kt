package com.github.imovie.ui.widget

import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import com.github.imovie.utils.Constant

/**
 * Copyright (C), 2020-2021, 中传互动（湖北）信息技术有限公司
 * @Author: pym
 * @Date: 2022/3/31:19:41
 * @Description:
 */
@Composable
fun SpanText() {
    buildAnnotatedString {
        append("我们在向您提供服务时，可能需要收集使用您账号相关信息及调用账号服务,存储,读取手机状态和身份,和一点网络信息及网络服务权限，我们承诺您的个人信息仅用于我们声明的目的。点击“同意”即表示您同意上述内容")
        pushStringAnnotation(tag = "tag1", annotation = Constant.AGREEMENT_URL)
        withStyle(style = SpanStyle(color = Color.Blue)){
            append("爱电影用户协议")
        }
        pop()
        append("以及")
        pushStringAnnotation(tag = "tag2", annotation = Constant.PRIVACY_URL)
        withStyle(style = SpanStyle(color = Color.Red)){
            append("爱电影隐私声明")
        }
        pop()
        append("。")
    }
}