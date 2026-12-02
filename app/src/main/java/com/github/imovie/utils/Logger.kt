package com.github.imovie.utils

import com.orhanobut.logger.AndroidLogAdapter
import com.orhanobut.logger.PrettyFormatStrategy

/**
 * @PackageName : com.github.imovie.utils
 * @Author : Waiting
 * @Date :   2022/2/15 21:16
 */
object Logger {

    private val TAG = Logger::class.simpleName ?: "Logger"

    init {
        com.orhanobut.logger.Logger.addLogAdapter(AndroidLogAdapter(PrettyFormatStrategy.newBuilder()
            .showThreadInfo(true)
            .tag("IMOVIE")
            .build()))
    }

    fun i(msg: String) {
        com.orhanobut.logger.Logger.i(msg)
    }

    fun d(msg: String) {
        com.orhanobut.logger.Logger.d(msg)
    }

    fun e(msg: String) {
        com.orhanobut.logger.Logger.e(msg)
    }

    fun w(msg: String) {
        com.orhanobut.logger.Logger.w(msg)
    }

    fun json(msg: String) {
        com.orhanobut.logger.Logger.json(msg)
    }
}