package com.github.imovie.ui.mine

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Phone
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.github.imovie.ui.DigitVisualTransformation
import com.github.imovie.ui.widget.CommonTopBar
import com.github.imovie.utils.LocalNavHostController
import com.github.imovie.utils.Utils
import com.github.imovie.viewmodels.UserViewModel

/**
 * @PackageName : com.github.imovie.ui.mine
 * @Author : Waiting
 * @Date :   2022/2/11 14:46
 */
@Composable
fun FeedbackPage() {
    var navController = LocalNavHostController.current
    val userViewModel: UserViewModel = viewModel()
    userViewModel.feedbackSuccess.value.let {
        LaunchedEffect(key1 = userViewModel.feedbackSuccess.value) {
            if (it) {
                Utils.showToast("反馈成功!")
                navController.navigateUp()
            }
        }

    }
    Scaffold(topBar = {
        CommonTopBar(title = "意见反馈") { navController.navigateUp() }
    }, backgroundColor = MaterialTheme.colors.background) {
        Column(Modifier.padding(20.dp)) {
            val textValue = remember {
                mutableStateOf("")
            }
            OutlinedTextField(
                value = textValue.value,
                onValueChange = {
                    if (textValue.value.length <= 100) {
                        textValue.value = it
                    }
                },
                textStyle = TextStyle(fontSize = 16.sp, textAlign = TextAlign.Left),
                placeholder = {
                    Text(
                        text = "请留下您的宝贵意见帮助我们更多的改善产品，为您提供更好的服务",
                        color = MaterialTheme.colors.onPrimary.copy(0.3F)
                    )
                },
                label = {
                    Text(
                        text = "反馈内容",
                        color = MaterialTheme.colors.onPrimary,
                        fontSize = 15.sp
                    )
                },
                shape = MaterialTheme.shapes.medium,
                colors = TextFieldDefaults.outlinedTextFieldColors(
                    textColor = MaterialTheme.colors.onPrimary,
                    unfocusedBorderColor = MaterialTheme.colors.onPrimary.copy(0.3f),
                    focusedBorderColor = MaterialTheme.colors.onPrimary.copy(0.5f),
                    cursorColor = MaterialTheme.colors.onPrimary.copy(0.5f),
                ),
                modifier = Modifier
                    .height(150.dp)
                    .fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(20.dp))
            val textMobileValue = remember {
                mutableStateOf("")
            }
            OutlinedTextField(
                value = textMobileValue.value,
                onValueChange = {
                    if (textMobileValue.value.length <= 11) {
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
                singleLine = true,
                textStyle = TextStyle(fontSize = 16.sp),
                placeholder = {
                    Text(
                        text = "请留下您的联系方式，方便我们联系",
                        color = MaterialTheme.colors.onPrimary.copy(0.3F),
                        fontSize = 14.sp
                    )
                },
                label = {
                    Text(
                        text = "联系方式",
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
                visualTransformation = DigitVisualTransformation(11),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(40.dp))
            Button(
                onClick = {
                    if (textValue.value.isBlank()) {
                        Utils.showToast("请输入反馈内容")
                        return@Button
                    }
                    userViewModel.addFeedback(textMobileValue.value, textValue.value)
                },
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(backgroundColor = MaterialTheme.colors.primaryVariant),
                modifier = Modifier
                    .height(45.dp)
                    .fillMaxWidth()
            ) {
                Text(text = "提交", color = MaterialTheme.colors.onPrimary, fontSize = 18.sp)
            }
        }
    }
}