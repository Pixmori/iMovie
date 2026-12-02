package com.github.imovie.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Copyright (C), 2020-2022, 中传互动（湖北）信息技术有限公司
 * Author: HeChao
 * Date: 2022/3/25 14:57
 * Description:
 */
@Entity(tableName = "t_download")
data class DownloadBean(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val vid: Long = 0L,
    val url: String,
    val movie: String,
    val md5: String,
    var directory: String? = null,
    var path: String? = null,
    var progress: Float = 0.0f,

    @ColumnInfo(name = "downloaded_size")
    val downloadedSize: Long = 0,

    @ColumnInfo(name = "total_size")
    val totalSize: Long = 0,

    //已下载ts文件索引
    @ColumnInfo(name = "downloaded_index")
    val downloadedIndex: Int = 0,

    //ts文件总数
    @ColumnInfo(name = "total_count")
    val totalCount: Int = 0,

    var status: Int = 0,/*-1-下载失败，0-未下载，1-等待下载，2-正在下载，3-下载完成*/

    @ColumnInfo(name = "create_time")
    var createTime: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "update_time")
    val updateTime: Long = System.currentTimeMillis(),
) {

    companion object {
        const val DOWNLOAD_STATUS_FAILURE = -1
        const val DOWNLOAD_STATUS_NOT = 0
        const val DOWNLOAD_STATUS_PENDING = 1
        const val DOWNLOAD_STATUS_DOWNLOADING = 2
        const val DOWNLOAD_STATUS_COMPLETE = 3
    }

    fun isDownloaded(): Boolean =
        status == DOWNLOAD_STATUS_COMPLETE && downloadedIndex == totalCount

    fun isDownloading(): Boolean = status == DOWNLOAD_STATUS_DOWNLOADING

    fun isPending(): Boolean = status == DOWNLOAD_STATUS_PENDING

    fun isFailure(): Boolean = status == DOWNLOAD_STATUS_FAILURE
}