package com.github.imovie.ui.mine

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import com.github.imovie.R
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Scaffold
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.github.imovie.ui.widget.CommonTopBar
import com.github.imovie.utils.ShareManager

/**
 * Copyright (C), 2020-2021, 中传互动（湖北）信息技术有限公司
 * @Author: pym
 * @Date: 2022/4/8:10:37
 * @Description:
 */
@Composable
fun SharePage(navController: NavController) {
    Scaffold(topBar = {
        CommonTopBar("分享") { navController.navigateUp() }
    }) {
        Box(
            modifier = Modifier
                .fillMaxSize()
        ) {
            Image(
                painter = painterResource(id = R.mipmap.bg_share),
                contentDescription = null
            )

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    modifier = Modifier.padding(vertical = 10.dp),
                    text = "邀请好友下载并登录赚金币",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    modifier = Modifier.padding(vertical = 10.dp),
                    text = "每邀请一位好友奖励60金币",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraLight
                )
                Image(
                    painter = painterResource(id = R.mipmap.ic_er_code),
                    contentDescription = null
                )
                Text(
                    modifier = Modifier.padding(vertical = 10.dp),
                    text = "邀请码:1ad54a",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Column(
                    modifier = Modifier
                        .padding(horizontal = 35.dp, vertical = 15.dp)
                        .background(Color.White, RoundedCornerShape(8.dp)),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        modifier = Modifier.padding(10.dp),
                        painter = painterResource(id = R.mipmap.ic_invite_tip),
                        contentDescription = null
                    )
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(bottom = 10.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = "0人", fontWeight = FontWeight.Bold)
                            Text(text = "已邀请好友", fontSize = 10.sp)
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "0金币",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(text = "获得奖励", fontSize = 10.sp)
                        }
                    }
                }
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .background(
                        Color.White,
                        RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp)
                    )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 26.dp, vertical = 20.dp)
                ) {
                    ShareItem(
                        modifier = Modifier
                            .weight(1F)
                            .clickable {
                                ShareManager.shareWechatFriend()
                            },
                        itemText = "微信",
                        iconId = R.mipmap.ic_share_wx
                    )
                    ShareItem(
                        modifier = Modifier
                            .weight(1F)
                            .clickable {
                                ShareManager.shareQQ()

                            },
                        itemText = "QQ",
                        iconId = R.mipmap.ic_share_qq
                    )
                    ShareItem(
                        modifier = Modifier
                            .weight(1F)
                            .clickable {
                                ShareManager.saveToLocal("")

                            },
                        itemText = "下载",
                        iconId = R.mipmap.ic_save_local
                    )
                    ShareItem(
                        modifier = Modifier
                            .weight(1F)
                            .clickable {
                                ShareManager.copLink()
                            },
                        itemText = "链接",
                        iconId = R.mipmap.ic_share_link
                    )
                }
            }
        }
    }
}

@Composable
fun ShareItem(modifier: Modifier, itemText: String, iconId: Int) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Image(
            painter = painterResource(id = iconId),
            contentDescription = null
        )
        Text(
            text = itemText,
            fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp)
        )
    }
}