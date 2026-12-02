package com.github.imovie.m3u8

import com.github.imovie.entities.DiscontinuityBean
import com.github.imovie.utils.Logger
import java.io.File

/**
 * Copyright (C), 2020-2022, 中传互动（湖北）信息技术有限公司
 * Author: HeChao
 * Date: 2022/3/29 10:07
 * Description:
 */
object M3U8Parser {

    fun parseSliceUrlList(url: String, content: String, directory: File): List<String>? {
        return parseM3u8Content(url = url, content = content, directory)?.sliceUrlList
    }

    private fun parseM3u8Content(
        url: String,
        content: String,
        directory: File,
    ): DiscontinuityBean? {
        if (isValid(content = content))
            return null

        val parts = content.split("#EXT-X-DISCONTINUITY")
        val discontinuityBean = DiscontinuityBean(url)
        parts.forEach {
            it.split("\n").forEach {

                //处理加载的m3u8
                if (it.contains("#EXT-X-KEY")) {
                    Logger.i("m3u8地址已加密")
                    // 有加密，设置method, keyUrl, key, IV
                    discontinuityBean.apply {
                        method = parseMethod(it)
                        keyUrl = parseKeyUrl(url = url, it)
                        key = parseKey(it)
                        iv = parseIV(it)
                    }
                }
                if (it.contains(".ts")) {
                    discontinuityBean.sliceUrlList.add(parseSliceUrl(url = url, it))
                    discontinuityBean.sliceFileList.add(
                        File(
                            directory,
                            it.substring(it.lastIndexOf("/") + 1)
                        ).absolutePath
                    )
                }
            }
        }
        return discontinuityBean
    }

    private fun isValid(content: String): Boolean {
        return !content.contains("#EXTM3U")
    }

    fun hasSecondPart(content: String): Boolean {
        return content.contains(".m3u8")
    }

    fun getSecondUrl(url: String, content: String): String {
        val lines = content.split("\n")
        // 如果存在多种分辨率(码率)，分别解析并保存
        val urls = ArrayList<Pair<Int, String>>()
        for (i in 1 until lines.size step 2) {
            if (lines[i].contains("BANDWIDTH")) {
                val bandwidth = lines[i].split(",")[1].split("=")[1]
                urls.add(Pair(bandwidth.toInt(), lines[i + 1]))
            }
        }
        // 选择最高码率下载
        val maxBandwidth = urls.maxByOrNull { it.first }
        val maxUrl = maxBandwidth?.second
        if (maxUrl != null) {
            return if (maxUrl.contains("http")) {
                maxUrl
            } else {
                val split = url.split("/")
                split[0] + "//" + split[2] + maxUrl
            }
        }
        return "获取重定向链接异常"
    }

    private fun parseSliceUrl(url: String, s: String): String {
        return when {
            s.contains("http") -> {
                // 以绝对地址形式给出
                s
            }
            s.contains("/") -> {
                // 以相对根路径地址给出
                val split = url.split("/")
                split[0] + "//" + split[2] + s
            }
            else -> {
                // 只替换URL最后一节
                url.substring(0, url.lastIndexOf("/") + 1) + s
            }
        }
    }

    private fun parseMethod(s: String): String {
        //#EXT-X-KEY:METHOD=AES-128,URI="https://ts2.zhiyuanhongda.com/20210305/KbpCFCGq/1000kb/hls/key.key",IV=0x30eb47c22ac4db01433ef459d6d36a43
        return s.split(",")[0]
            .split(":")[1]
            .split("=")[1]
    }

    private fun parseKeyUrl(url: String, s: String): String {
        val uri = s.split(",")[1].split("\"")[1]
        return if (uri.contains("http")) uri
        else {
            val split = url.split("/")
            split[0] + "//" + split[2] + s
        }
    }

    private fun parseKey(keyUrl: String): ByteArray {
        val key = ByteArray(16)
        try {
//            key = Downloader().downloadSync(keyUrl)!!.body!!.bytes()
        } catch (e: Exception) {
            // 大概是没获取到key？
            e.printStackTrace()
        }
        return key
    }

    private fun parseIV(s: String): ByteArray {
        if (s.contains("IV=")) {
            val value = s.split(",")[2].split("=")[1]
            val output = ByteArray(16)
            for (i in 2 until 33 step 2) {
                val tmp = value.substring(i, i + 2).toInt(16)
                output[i / 2 - 1] = tmp.toByte()
            }
            return output
        } else {
            return ByteArray(16)
        }
    }
}