package com.github.imovie.repo.network

import android.util.Log
import com.github.imovie.repo.network.dialog.LoadingDialog
import com.github.imovie.repo.network.dialog.createLoadingDialog
import com.github.imovie.utils.Utils
import kotlinx.coroutines.*
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.net.UnknownServiceException

/**
 * Copyright (C), 2020-2021, 中传互动（湖北）信息技术有限公司
 * @Author: pym
 * @Date: 2021/5/18 16:38
 * @Description:
 */

internal const val INTERNAL_ERROR_CODE_NETWORK = -1
internal const val INTERNAL_ERROR_CODE_OTHER = -2

class Request<T> {

    private var start: (() -> Unit)? = null
    private var isLoading: () -> Boolean = { false }
    private var showToast: () -> Boolean = { true }
    private lateinit var load: suspend () -> BaseResponse<T>
    private var onSuccess: ((T?) -> Unit)? = null
    private var onFailed: ((Int, Throwable) -> Unit)? = null
    private var onError: (Throwable) -> Unit = {}
    private var onComplete: (() -> Unit)? = null
    private var loadingDialog: LoadingDialog? = null

    infix fun start(start: (() -> Unit)?) {
        this.start = start
    }

    infix fun isLoading(isLoading: () -> Boolean) {
        this.isLoading = isLoading
    }

    infix fun showToast(showToast: () -> Boolean) {
        this.showToast = showToast
    }

    infix fun load(load: suspend () -> BaseResponse<T>) {
        this.load = load
    }

    infix fun onSuccess(onSuccess: ((T?) -> Unit)?) {
        this.onSuccess = onSuccess
    }

    @Deprecated(message = "Replace to onFailed")
    infix fun onError(onError: (Throwable) -> Unit) {
        this.onError = onError
    }

    infix fun onFailed(onFailed: (Int, Throwable) -> Unit) {
        this.onFailed = onFailed
    }

    infix fun onComplete(onComplete: (() -> Unit)?) {
        this.onComplete = onComplete
    }

    fun request() {
//        if (!Utils.isNetworkConnected() || !Utils.isNetworkValidated()) {
//            onFailed?.invoke(
//                INTERNAL_ERROR_CODE_NETWORK,
//                Exception("The network is not connected or invalid")
//            )
//            return
//        }
        MainScope().launch(CoroutineExceptionHandler { _, throwable ->
            throwable.printStackTrace()
            onFailed?.invoke(INTERNAL_ERROR_CODE_OTHER, throwable)
        }) {
            start?.invoke()
            if (isLoading()) {
                Utils.mActivity?.get()?.also { loadingDialog = createLoadingDialog(it) }
                loadingDialog?.show()
            }
            try {
                val deferred = async(Dispatchers.IO, start = CoroutineStart.LAZY) {
                    load()
                }
                val result = deferred.await()
                if (result.isSuccess()) {
                    onSuccess?.invoke(result.data)
                } else {
                    if (result.msg.isNotBlank() && showToast()) {
                        Utils.showToast(result.msg)
                    }
                    onFailed?.invoke(result.code, Exception(result.msg))
                }
            } catch (e: Exception) {
                e.printStackTrace()
                onError.invoke(e)
                onFailed?.invoke(INTERNAL_ERROR_CODE_OTHER, e)
                handlerThrowable(e)
            } finally {
                onComplete?.invoke()
                delay(500)
                loadingDialog?.dismiss()
            }
            cancel()
        }
    }

    private fun handlerThrowable(throwable: Throwable) {
        when (throwable) {
            is UnknownHostException,
            is UnknownServiceException,
            is ConnectException,
            is SocketTimeoutException
            -> {
                Utils.showToast("网络连接异常")
            }
            else -> {
                Log.e("Request", "${throwable.message}")
            }
        }
    }
}

inline fun <T> request(buildRequest: Request<T>.() -> Unit) {
    Request<T>().apply(buildRequest).request()
}
