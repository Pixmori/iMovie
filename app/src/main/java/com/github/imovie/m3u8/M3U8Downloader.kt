package com.github.imovie.m3u8

import android.content.Context
import com.github.imovie.utils.Constant
import com.github.imovie.utils.Logger
import com.github.imovie.utils.md5
import com.github.imovie.utils.merger
import com.zchd.component.downloader.DownloadManager
import java.io.File

/**
 * Copyright (C), 2020-2022, 中传互动（湖北）信息技术有限公司
 * Author: HeChao
 * Date: 2022/3/29 9:31
 * Description:
 */
class M3U8Downloader(
    private val context: Context,
    private val url: String,
    private val onStart: (File) -> Unit,
    private val onProgress: (Triple<Int, Int, Long>) -> Unit,
    private val onComplete: (Long) -> Unit,
) {
    fun start() {
        val directory = File(Constant.VIDEO_CACHE_DIRECTORY, url.md5())
        DownloadManager.Builder(context = context)
            .directory(directory.absolutePath)
            .url(url = url)
            .fileName(url.md5().plus(".m3u8"))
            .onStart { onStart.invoke(directory) }
            .onSuccess {
                val fileList = directory.listFiles()
                if (directory.exists() && (fileList?.size ?: 0) > 2) {
                    val lastFile = directory.listFiles()?.filter { it.name.endsWith(".ts") }
                        ?.maxByOrNull { it.lastModified() }
                    lastFile?.delete()
                    getVideoFile(directory).delete()
                    Logger.i("delete last file ${lastFile?.name} and mp4 file")
                }

                //视频已下载完成
                if (directory.isDirectory && fileList?.size == 2 && fileList.find { it.name.endsWith(".ts") } == null && fileList.find {
                        it.name.endsWith(".mp4") && it.length() > 1
                    } != null) {
                    onComplete.invoke(-1)
                    return@onSuccess
                }

                val content = File(it.first).readText()
                if (M3U8Parser.hasSecondPart(content = content)) {
                    Logger.i("存在二级m3u8地址")
                    val secondUrl = M3U8Parser.getSecondUrl(url = url, content = content)
                    Logger.i("获取二级m3u8地址：$secondUrl")
                    M3U8Downloader(context = context, secondUrl, onStart = onStart, onProgress = onProgress, onComplete = onComplete).start()
                    Logger.i("开始下载二级m3u8地址：$secondUrl")
                    return@onSuccess
                }

                M3U8Parser.parseSliceUrlList(
                    url,
                    content = content, directory
                )?.let {
                    downloadSlicePart(
                        sliceUrls = it,
                        directory = directory
                    )
                }
            }.start()
    }

    private fun downloadSlicePart(
        sliceUrls: List<String>?,
        directory: File,
    ) {
        val videoFile = getVideoFile(directory = directory)
        val totalSize =
            directory.listFiles { it -> it.name.endsWith(".ts") }?.sumOf { it.length() }
                ?: 0
        if (videoFile.exists() && videoFile.length() != totalSize) {
            Logger.i("delete media file $videoFile")
            videoFile.delete()
        }
        recursionDownloadSlicePart(
            sliceUrls = sliceUrls,
            directory = directory)
    }

    /**
     * 递归下载分片ts文件
     * @param sliceUrls 分片url集合
     */
    private fun recursionDownloadSlicePart(
        sliceUrls: List<String>?,
        index: Int = 0,
        directory: File,
    ) {
        sliceUrls?.takeIf { it.size > index }?.get(index = index)?.let {
            val fileName = it.substring(it.lastIndexOf("/") + 1, it.length)
            val tsFile = File(directory, fileName)
            val videoFile = getVideoFile(directory = directory)
            if (tsFile.exists()) {
                Logger.i("exists ts file ${tsFile.name} merger it")
                videoFile.merger(tsFile)
                if (index == sliceUrls.lastIndex) {
                    val size =
                        directory.listFiles { it -> it.name.endsWith(".ts") }?.sumOf { it.length() }
                            ?: 0
                    onProgress.invoke(Triple(index + 1, sliceUrls.size, size))
                    onComplete.invoke(size)
                    return
                }
                recursionDownloadSlicePart(
                    sliceUrls = sliceUrls,
                    index = index + 1,
                    directory = directory
                )
                return
            }
            Logger.i("download ts file for $it")
            DownloadManager.Builder(context = context).url(it).directory(directory.absolutePath)
                .fileName(fileName = fileName).onSuccess {
                    val size =
                        directory.listFiles { file -> file.name.endsWith(".ts") }
                            ?.sumOf { it.length() }
                            ?: 0
                    onProgress.invoke(Triple(index + 1, sliceUrls.size, size))

                    videoFile.merger(tsFile)

                    if (index >= sliceUrls.lastIndex) {
                        onComplete.invoke(size)

                        //全部下载完成 删除ts缓存文件
                        directory.listFiles()?.filter { it.name.endsWith(".ts") }?.forEach { it.delete() }
                    } else {
                        recursionDownloadSlicePart(
                            sliceUrls = sliceUrls,
                            index = index + 1,
                            directory = directory
                        )
                    }
                }.start()
        }
    }

    private fun getVideoFile(directory: File): File {
        val file = File(directory, url.md5().plus(".mp4"))
        if (directory.exists() && !file.exists()) {
            kotlin.runCatching { file.createNewFile() }
        }
        return file
    }
}