package com.github.imovie.utils

@Suppress("UNUSED_PARAMETER")
class MobSmSS private constructor() {
    private var onResult: ((Int, String) -> Unit)? = null

    fun init() = Unit

    fun registerEventHandler(result: (Int, String) -> Unit) {
        onResult = result
    }

    fun unregisterEventHandler() {
        onResult = null
    }

    fun getVerCode(mobile: String) = reportUnavailable()

    fun submitVerCode(mobile: String, code: String) = reportUnavailable()

    private fun reportUnavailable() {
        onResult?.invoke(-1, "???????????")
    }

    companion object {
        val INSTANCE = MobSmSS()
    }
}
