package com.github.imovie.ui.widget

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.github.imovie.viewmodels.UserViewModel

/**
 * Copyright (C), 2020-2021, 中传互动（湖北）信息技术有限公司
 * @Author: pym
 * @Date: 2022/3/22:14:59
 * @Description:
 */
@Composable
fun VersionUpdateDialog(userViewModel: UserViewModel) {
    if (userViewModel.updateDialog.value) {
        Dialog(
            onDismissRequest = { }) {
            Column(
                modifier = Modifier
                    .padding(45.dp)
                    .wrapContentHeight()
                    .background(MaterialTheme.colors.background.copy(0.8f), RoundedCornerShape(4))
            ) {
                Text(
                    text = "版本更新",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 20.dp, bottom = 4.dp),
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colors.onPrimary
                )
                Text(
                    text = userViewModel.appVersion?.content ?: "",
                    modifier = Modifier
                        .wrapContentWidth()
                        .align(Alignment.Start)
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    fontSize = 14.sp,
                    color = MaterialTheme.colors.onPrimary
                )
                Spacer(modifier = Modifier.height(35.dp))

                if (userViewModel.progress.value == 0f) {
                    Button(
                        onClick = {
                            userViewModel.downLoad(userViewModel)
                        },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(backgroundColor = MaterialTheme.colors.background),
                        modifier = Modifier
                            .height(38.dp)
                            .fillMaxWidth()
                            .padding(horizontal = 30.dp)
                    ) {
                        Text(
                            text = "立即升级",
                            color = MaterialTheme.colors.onPrimary,
                            fontSize = 14.sp
                        )
                    }
                } else {
                    val progress = userViewModel.progress.value / 100f
                    Box(
                        modifier = Modifier
                            .height(38.dp)
                            .align(Alignment.CenterHorizontally),
                        contentAlignment = Alignment.Center
                    ) {
                        LinearProgressIndicator(
                            progress,
                            modifier = Modifier
                                .padding(horizontal = 15.dp)
                                .fillMaxHeight()
                                .shadow(3.dp, shape = CircleShape)
                                .clip(CircleShape),
                            color = MaterialTheme.colors.onSecondary,
                            backgroundColor = MaterialTheme.colors.background
                        )
                        Text(
                            modifier = Modifier
                                .wrapContentSize()
                                .align(Alignment.Center),
                            text = "已下载${userViewModel.progress.value.toInt()}%",
                            color = MaterialTheme.colors.onPrimary,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                Spacer(modifier = Modifier.height(15.dp))
                if (userViewModel.appVersion?.forceUpdate == false) {
                    Text(
                        text = "取消",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 0.dp, bottom = 15.dp, start = 15.dp, end = 15.dp)
                            .clickable {
                                userViewModel.updateDialog.value = false
                            },
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colors.onPrimary
                    )
                }

            }
        }

//
//
//        AlertDialog(onDismissRequest = { }, title = {
//            Text(
//                text = userViewModel.appVersion?.title ?: "",
//                color = MaterialTheme.colors.onPrimary,
//                fontSize = 15.sp
//            )
//        }, text = {
//            Text(
//                text = userViewModel.appVersion?.content ?: "",
//                color = MaterialTheme.colors.onPrimary,
//                fontSize = 13.sp
//            )
//        },
//            confirmButton = {
//                TextButton(onClick = {
//                    userViewModel.openDialog.value = false
//                    downLoad(userViewModel)
//                }) {
//                    Text(text = "升级", color = MaterialTheme.colors.onPrimary, fontSize = 14.sp)
//                }
//            },
//            dismissButton = {
//                TextButton(onClick = {
//                    userViewModel.openDialog.value = false
//                }) {
//                    Text(text = "取消", color = MaterialTheme.colors.onPrimary, fontSize = 14.sp)
//                }
//            })
    }
}

