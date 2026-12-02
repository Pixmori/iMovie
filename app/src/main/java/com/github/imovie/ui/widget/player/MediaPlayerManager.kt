package com.github.imovie.ui.widget.player

/**
 * Copyright (C), 2020-2022, 中传互动（湖北）信息技术有限公司
 * Author: HeChao
 * Date: 2022/1/28 14:29
 * Description:
 */
object MediaPlayerManager {

    private var controller: AbstractPlayerController? = null

    fun attach(controller: AbstractPlayerController) {
        this.controller = controller
    }

    fun getMediaController(): AbstractPlayerController? {
        return controller
    }

    fun recycler() {
        controller?.recycler()
        controller = null
    }
}
