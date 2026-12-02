package com.github.imovie.ui.widget.player

/**
 * Copyright (C), 2020-2022, 中传互动（湖北）信息技术有限公司
 * Author: HeChao
 * Date: 2022/1/28 11:29
 * Description:
 */
sealed class PlayerState(val state: Int, val description: String) {
    object IDLE : PlayerState(0, "空闲")
    object Prepare : PlayerState(1, "准备播放")
    object Buffering : PlayerState(2, "正在缓冲")
    object Playing : PlayerState(3, "播放中")
    data class Changed(val value: Long) : PlayerState(4, "播放中")
    object Paused : PlayerState(5, "已暂停")
    object Stopped : PlayerState(6, "停止")
    object Error : PlayerState(7, "错误")
    object Completed : PlayerState(8, "播放完成")
}