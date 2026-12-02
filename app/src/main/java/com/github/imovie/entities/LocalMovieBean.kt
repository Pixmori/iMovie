package com.github.imovie.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.github.imovie.utils.md5

/**
 * Copyright (C), 2020-2022, 中传互动（湖北）信息技术有限公司
 * Author: HeChao
 * Date: 2022/3/29 14:54
 * Description:
 */
@Entity(tableName = "t_local_movie")
data class LocalMovieBean(
    @PrimaryKey
    val id: Long,/*视频id*/
    val movie: String,/*视频json信息*/
    val url: String? = null,/*当前播放url*/
    var serial: Int = 0,/*电视、动漫、综艺集数*/
    val md5: String = url?.md5() ?: "",/*url md5*/
    val path: String? = null,/*本地存储信息*/
    var time: Long = 0,/*当前播放时间*/
    var length: Long = 0,/*视频总长度*/
    @ColumnInfo(name = "collect_status")
    var collectStatus: Int = 0,/*收藏状态，0-未收藏，1-已收藏*/

//    下载相关
    val progress: Float = 0.0f,/*下载进度*/
    @ColumnInfo(name = "downloaded_size")
    val downloadedSize: Long = 0,
    @ColumnInfo(name = "total_size")
    val totalSize: Long = 0,
    @ColumnInfo(name = "downloaded_ts")
    val downloadedTs: Int = 0,
    @ColumnInfo(name = "total_ts")
    val totalTs: Int = 0,
    @ColumnInfo(name = "download_status")
    val downloadStatus: Int = 0,/*-1-下载失败，0-未下载，1-等待下载，2-正在下载，3-下载完成*/

    @ColumnInfo(name = "create_time")
    var createTime: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "update_time")
    val updateTime: Long = System.currentTimeMillis(),
) {

    fun isCollected(): Boolean = collectStatus == 1
    fun isDownloaded(): Boolean = downloadStatus == 3 && downloadedSize == totalSize
    fun isDownloading(): Boolean = downloadStatus == 2
}