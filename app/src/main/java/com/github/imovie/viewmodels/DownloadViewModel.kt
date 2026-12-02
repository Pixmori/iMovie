package com.github.imovie.viewmodels

import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.github.imovie.entities.DownloadBean
import com.github.imovie.entities.MovieBean
import com.github.imovie.m3u8.M3U8Downloader
import com.github.imovie.utils.Constant
import com.github.imovie.utils.Logger
import com.github.imovie.utils.Utils
import com.github.imovie.utils.md5
import com.github.imovie.viewmodels.paging.DownloadSource
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import java.io.File

/**
 * Copyright (C), 2020-2022, 中传互动（湖北）信息技术有限公司
 * Author: HeChao
 * Date: 2022/3/25 16:54
 * Description:
 */
class DownloadViewModel : BaseViewModel() {

    val downloadStatus = mutableStateMapOf(Pair("urlMd5", Pair(0, 0.0F)))
    val downloadTaskRunning = mutableStateOf(false)

    val downloadList: Flow<PagingData<DownloadBean>> =
        Pager(
            PagingConfig(
                pageSize = Constant.PAGE_SIZE,
                enablePlaceholders = true,
                maxSize = 200
            )
        ) {
            DownloadSource()
        }.flow

    fun syncDownloadStatusList() {
        launch {
            db.downloadDao().getDownloadList(DownloadBean.DOWNLOAD_STATUS_DOWNLOADING).collect { list ->
                list?.forEach {
                    if (it.isDownloaded() || it.progress >= 100) {
                        downloadStatus[it.md5] = Pair(DownloadBean.DOWNLOAD_STATUS_COMPLETE, 100.0F)
                    } else {
                        downloadStatus[it.md5] = Pair(it.status, it.progress)
                    }
                }
            }
        }
    }

    fun get(id: Long): Flow<DownloadBean?> {
        return flow { emit(value = db.downloadDao().get(id).first()) }.flowOn(Dispatchers.IO)
    }

    fun get(urlMd5: String): Flow<DownloadBean?> {
        return flow { emit(value = db.downloadDao().get(urlMd5).first()) }.flowOn(Dispatchers.IO)
    }

    private fun getPendingList(): Flow<List<DownloadBean?>> {
        return flow {
            db.downloadDao().getDownloadList(DownloadBean.DOWNLOAD_STATUS_PENDING).first()?.let { emit(value = it) }
        }
    }

    fun pause(url: String) {
        // TODO: 待完善
    }

    /**
     * 恢复异常中断未下载完成的任务
     */
    fun resume(url: String) {
        launch {
            flow {
                emit(value = db.downloadDao().get(urlMd5 = url.md5()).first())
            }.flowOn(Dispatchers.IO).collect {
                it?.let { enqueue(it.url, Gson().fromJson(it.movie, MovieBean::class.java)) }
            }
        }
    }

    /**
     * 加入下载队列
     * @param url 下载地址
     * @param movieBean 下载对象
     */
    fun enqueue(url: String, movieBean: MovieBean) {
        val downloadBean =
            DownloadBean(
                vid = movieBean.id, url = url, movie = Gson().toJson(movieBean),
                md5 = url.md5()
            )
        launch {
            db.downloadDao().getDownloadList(DownloadBean.DOWNLOAD_STATUS_DOWNLOADING).first()?.apply {
                if (this.size >= Constant.DOWNLOAD_LIMIT_COUNT) {/*当前下载队列超过3个时 插入等待中*/
                    insert(downloadBean.apply { status = DownloadBean.DOWNLOAD_STATUS_PENDING })
                } else {
                    start(downloadBean)
                }
            }
        }
    }

    /**
     * 开始下载
     * @param downloadBean 下载对象
     */
    fun start(downloadBean: DownloadBean) {
        val url = downloadBean.url
        launch {
            M3U8Downloader(Utils.getApplication(), url = url,
                onStart = {
                    Logger.i("start download for file: $it , url: $url")
                    insert(downloadBean.apply {
                        directory = it.absolutePath;path =
                        File(it, url.md5().plus(".mp4")).absolutePath
                    })
                    updateStatus(url, DownloadBean.DOWNLOAD_STATUS_PENDING)
                },
                onProgress = {
                    val progress = (it.first.toFloat() / it.second) * 100.0F
                    updateProgress(url,
                        progress,
                        it.first,
                        it.second,
                        it.third)
                    downloadStatus[url.md5()] = Pair(DownloadBean.DOWNLOAD_STATUS_DOWNLOADING, progress)
                    if (progress >= 100) {
                        updateStatus(url, status = DownloadBean.DOWNLOAD_STATUS_COMPLETE, it.third)
                        downloadStatus[url.md5()] = Pair(DownloadBean.DOWNLOAD_STATUS_COMPLETE, 100.0F)
                    }
                },
                onComplete = {
                    updateStatus(url, status = DownloadBean.DOWNLOAD_STATUS_COMPLETE, it)
                    downloadStatus[url.md5()] = Pair(DownloadBean.DOWNLOAD_STATUS_COMPLETE, 100.0F)

                    //下载完成后，重新获取待下载列表数据 开始下载
                    launch {
                        getPendingList().collect {
                            it.firstOrNull()?.apply {
                                start(this)
                            }
                        }
                    }
                }).start()
        }
    }

    private fun insert(bean: DownloadBean) {
        launch {
            db.downloadDao().get(bean.md5).collect {
                if (it != null) {
                    update(bean)
                } else {
                    db.downloadDao().insert(bean = bean)
                }
            }
        }
    }

    fun update(bean: DownloadBean) {
        launch { db.downloadDao().update(bean = bean) }
    }

    private fun updateProgress(
        url: String,
        progress: Float,
        index: Int,
        count: Int,
        downloadedSize: Long,
    ) {
        launchGlobal {
            db.downloadDao().updateProgress(url.md5(),
                progress = progress,
                index,
                count,
                downloadedSize = downloadedSize)
        }
    }

    private fun updateStatus(url: String, status: Int, totalSize: Long = 0L) {
        launchGlobal {
            delay(500)
            db.downloadDao().updateStatus(url.md5(), status = status, totalSize)
        }
    }

    fun delete(bean: DownloadBean) {
        launch {
            db.downloadDao().delete(bean = bean)
            val directory = File(Constant.VIDEO_CACHE_DIRECTORY, bean.url.md5())
            if (directory.exists() && directory.isDirectory) {
                directory.deleteRecursively()
            }
        }
    }

    fun clearAll() {
        launch {
            db.downloadDao().deleteAll()
        }
    }
}