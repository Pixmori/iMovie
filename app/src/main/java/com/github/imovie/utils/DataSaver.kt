package com.github.imovie.utils

import android.os.Parcelable
import com.github.imovie.App
import com.google.gson.Gson
import com.tencent.mmkv.MMKV

/**
 * Copyright (C), 2020-2021, 中传互动（湖北）信息技术有限公司
 * @Author: pym
 * @Date: 2022/3/21:09:32
 * @Description:
 */
class DataSaver : DataSaverInterface {
    val kv: MMKV by lazy { MMKV.defaultMMKV() }

    companion object {
        val INSTANCE: DataSaver by lazy { build() }
        private fun build(): DataSaver {
            MMKV.initialize(App.INSTANCE)
            return DataSaver()
        }
    }

    override fun <T> saveData(key: String, data: T) {
        with(kv) {
            when (data) {
                is Long -> encode(key, data)
                is Int -> encode(key, data)
                is String -> encode(key, data)
                is Boolean -> encode(key, data)
                is Float -> encode(key, data)
                is Double -> encode(key, data)
                is Parcelable -> encode(key, data)
                is ByteArray -> encode(key, data)
                else -> encode(key, Gson().toJson(data))
            }
        }
    }

    override fun <T> readData(key: String, default: T): T = with(kv) {
        val res: Any = when (default) {
            is Long -> decodeLong(key, default)
            is Int -> decodeInt(key, default)
            is String -> decodeString(key, default)!!
            is Boolean -> decodeBool(key, default)
            is Float -> decodeFloat(key, default)
            is Double -> decodeDouble(key, default)
            else -> throw IllegalArgumentException("This type of data is not supported!")
        }
        return@with res as T
    }

    inline fun <reified T : Any> readData(key: String): T? = with(kv) {
        return if (hasKey(key)) Gson().fromJson(
            decodeString(key), T::class.java
        ) else null
    }

    fun hasKey(key: String): Boolean {
        return try {
            kv?.containsKey(key)
        } catch (e: IllegalStateException) {
            try {
                build()
            } catch (e: UnsatisfiedLinkError) {
                false
            }
            false
        }
    }

    override fun clearAll() {
        with(kv) {
            clearAll()
        }
    }
}

interface DataSaverInterface {
    fun <T> saveData(key: String, data: T)
    fun <T> readData(key: String, default: T): T
    fun clearAll()

}