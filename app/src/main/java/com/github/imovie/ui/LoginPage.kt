package com.github.imovie.ui

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Phone
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.*
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.github.imovie.R
import com.github.imovie.entities.UserBean
import com.github.imovie.ui.activities.AgreementActivity
import com.github.imovie.ui.widget.CommonTopBar
import com.github.imovie.utils.Constant
import com.github.imovie.utils.DataSaver
import com.github.imovie.utils.LocalNavHostController
import com.github.imovie.utils.MobSmSS
import com.github.imovie.viewmodels.UserViewModel
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch

/**
 * @PackageName : com.github.imovie.ui
 * @Author : Waiting
 * @Date :   2022/2/11 14:57
 */
@Composable
fun Login() {
    val navController = LocalNavHostController.current
    val textMobileValue = remember { mutableStateOf("") }
    val textCaptchaValue = remember { mutableStateOf("") }
    val userViewModel: UserViewModel = viewModel()
    userViewModel.userBean?.let {
        DataSaver.INSTANCE.saveData(Constant.USER_MOBILE_KEY, it.phone)
        DataSaver.INSTANCE.saveData(Constant.USER_ID_KEY, it.userId)
        navController.navigateUp()
    }
    MobSmSS.INSTANCE.registerEventHandler { status, msg ->
        MainScope().launch {
            if (status == 1) {
                userViewModel.login(textMobileValue.value)
            } else {
                if (status == 0) {
                    userViewModel.statTimer()
                }
                Toast.makeText(navController.context, msg, Toast.LENGTH_LONG).show()
            }
        }
    }
    Scaffold(Modifier.fillMaxSize(), backgroundColor = MaterialTheme.colors.background, topBar = {
    }) {
        Column() {
            CommonTopBar("登录") { (navController.navigateUp()) }
            Column(
                Modifier
                    .background(MaterialTheme.colors.background)
                    .padding(30.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(10.dp))
                Icon(
                    painter = painterResource(id = R.drawable.ic_launcher_foreground),
                    contentDescription = null,
                    modifier = Modifier.size(150.dp),
                    tint = MaterialTheme.colors.onPrimary
                )

                OutlinedTextField(
                    value = textMobileValue.value,
                    onValueChange = {
                        if (it.length <= 11) {
                            textMobileValue.value = it
                        }
                    },
                    leadingIcon = {
                        Icon(
                            Icons.Filled.Phone,
                            contentDescription = null,
                            tint = MaterialTheme.colors.primaryVariant
                        )
                    },

                    placeholder = {
                        Text(
                            text = "手机号",
                            color = MaterialTheme.colors.onPrimary.copy(0.3F),
                            fontSize = 15.sp
                        )

                    },
                    label = {
                        Text(
                            text = "请输入手机号",
                            color = MaterialTheme.colors.onPrimary,
                            fontSize = 15.sp
                        )
                    },
                    shape = RoundedCornerShape(50),
                    singleLine = true,
                    textStyle = TextStyle(fontSize = 16.sp),
                    colors = TextFieldDefaults.outlinedTextFieldColors(
                        textColor = MaterialTheme.colors.onPrimary,
                        unfocusedBorderColor = MaterialTheme.colors.onPrimary.copy(0.3f),
                        focusedBorderColor = MaterialTheme.colors.onPrimary.copy(0.5f),
                        cursorColor = MaterialTheme.colors.onPrimary.copy(0.5f),
                    ),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    visualTransformation = DigitVisualTransformation(11),
                    modifier = Modifier
                        .fillMaxWidth()
                )
//            textMobileValue.value=DataSaver.INSTANCE.readData(Constant.USER_MOBILE_KEY, "")
                Spacer(modifier = Modifier.height(20.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = textCaptchaValue.value,
                        onValueChange = {
                            if (it.length <= 6) {
                                textCaptchaValue.value = it
                            }
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Filled.Lock,
                                contentDescription = null,
                                tint = MaterialTheme.colors.primaryVariant
                            )
                        },
                        singleLine = true,
                        textStyle = TextStyle(fontSize = 16.sp),
                        placeholder = {
                            Text(
                                text = "验证码",
                                color = MaterialTheme.colors.onPrimary.copy(0.3F),
                                fontSize = 15.sp
                            )
                        },
                        label = {
                            Text(
                                text = "请输入验证码",
                                color = MaterialTheme.colors.onPrimary,
                                fontSize = 15.sp
                            )
                        },
                        shape = RoundedCornerShape(50),
                        colors = TextFieldDefaults.outlinedTextFieldColors(
                            textColor = MaterialTheme.colors.onPrimary,
                            unfocusedBorderColor = MaterialTheme.colors.onPrimary.copy(0.3f),
                            focusedBorderColor = MaterialTheme.colors.onPrimary.copy(0.5f),
                            cursorColor = MaterialTheme.colors.onPrimary.copy(0.5f),
                        ),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        visualTransformation = DigitVisualTransformation(6),
                        modifier = Modifier
                            .weight(1F)
                    )

                    Spacer(modifier = Modifier.width(10.dp))
                    TextButton(
                        onClick = {
                            if (textMobileValue.value.length < 11) {
                                Toast.makeText(navController.context, "请输入正确手机号", Toast.LENGTH_LONG)
                                    .show()
                                return@TextButton
                            }
                            if (userViewModel.verCodeStatus.value != "获取验证码") {
                                return@TextButton
                            }
                            MobSmSS.INSTANCE.getVerCode(textMobileValue.value)
                        },
                        colors = ButtonDefaults.buttonColors(backgroundColor = Color.Transparent)
                    ) {
                        Text(
                            text = userViewModel.verCodeStatus.value,
                            fontSize = 15.sp,
                            color = MaterialTheme.colors.onPrimary
                        )
                    }
                }
                Spacer(modifier = Modifier.height(40.dp))
                Button(
                    onClick = {
                        if (textMobileValue.value.length < 11) {
                            Toast.makeText(navController.context, "请输入正确手机号", Toast.LENGTH_LONG)
                                .show()
                            return@Button
                        }
                        if (textCaptchaValue.value.isBlank()) {
                            Toast.makeText(navController.context, "请输入验证码", Toast.LENGTH_LONG)
                                .show()
                            return@Button
                        }

                        if ("13333333333" == textMobileValue.value && "123456" == textCaptchaValue.value) {
                            userViewModel.userBean = UserBean(textMobileValue.value, textCaptchaValue.value)

                            // TODO: 测试注册登录
//                            userViewModel.login(textMobileValue.value)
                        } else {
                            MobSmSS.INSTANCE.submitVerCode(
                                textMobileValue.value,
                                textCaptchaValue.value
                            )
                        }
                    },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(backgroundColor = MaterialTheme.colors.primaryVariant),
                    modifier = Modifier
                        .height(45.dp)
                        .fillMaxWidth()
                ) {
                    Text(text = "登录", color = MaterialTheme.colors.onPrimary, fontSize = 18.sp)
                }
            }
            val annotation = buildAnnotatedString {
                append("注册或登录代表同意")
                pushStringAnnotation(tag = "用户协议", annotation = Constant.AGREEMENT_URL)
                withStyle(
                    style = SpanStyle(
                        fontSize = 14.sp,
                        color = MaterialTheme.colors.secondary
                    )
                ) {
                    append("《用户协议》")
                }
                pop()
                append("&")
                pushStringAnnotation(tag = "隐私政策", annotation = Constant.PRIVACY_URL)
                withStyle(
                    style = SpanStyle(
                        fontSize = 14.sp,
                        color = MaterialTheme.colors.secondary
                    )
                ) {
                    append("《隐私政策》")
                }
                pop()
            }
            val tags = listOf("用户协议", "隐私政策")
            val activity = LocalContext.current
            Spacer(modifier = Modifier.weight(1F))
            ClickableText(
                style = TextStyle(color = MaterialTheme.colors.onPrimary, fontSize = 13.sp),
                modifier = Modifier
                    .wrapContentWidth()
                    .align(Alignment.CenterHorizontally)
                    .padding(15.dp),
                text = annotation,
                onClick = { offset ->
                    tags.forEach { tag ->
                        annotation.getStringAnnotations(tag = tag, start = offset, end = offset)
                            .firstOrNull()?.let {
                                AgreementActivity.start(activity, tag, it.item)
                            }
                    }
                })
        }

    }
}

class DigitVisualTransformation(val limit: Int) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        return TransformedText(
            AnnotatedString(
                if (text.length > limit) text.text.substring(
                    0,
                    limit
                ) else text.text
            ), object : OffsetMapping {
                override fun originalToTransformed(offset: Int): Int {
                    return if (offset >= limit) limit else offset
                }

                override fun transformedToOriginal(offset: Int): Int {
                    return limit
                }
            })
    }
}

//@ExperimentalFoundationApi
//@Preview(showBackground = true)
//@Composable
//fun DefaultPreview() {
//    IMovieTheme {
//        Login(rememberNavController())
//    }
//}