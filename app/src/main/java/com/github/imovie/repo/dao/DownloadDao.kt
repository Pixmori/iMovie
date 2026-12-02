package com.github.imovie.repo.dao

import androidx.paging.PagingSource
import androidx.room.*
import com.github.imovie.entities.DownloadBean
import kotlinx.coroutines.flow.Flow

/**
 * Copyright (C), 2020-2022, 中传互动（湖北）信息技术有限公司
 * Author: HeChao
 * Date: 2022/3/25 15:00
 * Description:
 */
@Dao
interface DownloadDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(bean: DownloadBean)

    @Query("SELECT * FROM t_download order by update_time desc")
    fun getPagingList(): PagingSource<Int, DownloadBean>

    @Transaction
    @Query("SELECT * FROM t_download t where t.status=:status order by t.update_time desc")
    fun getDownloadList(status: Int): Flow<List<DownloadBean>?>

    @Query("SELECT * FROM t_download")
    fun getDownloadList(): List<DownloadBean>?

    @Query("SELECT * FROM t_download where id=:id")
    fun get(id: Long): Flow<DownloadBean?>

    @Query("SELECT * FROM t_download where vid=:vid")
    fun getByVid(vid: Long): Flow<DownloadBean?>

    @Query("SELECT * FROM t_download where md5=:urlMd5")
    fun get(urlMd5: String): Flow<DownloadBean?>

    @Delete
    fun delete(bean: DownloadBean)

    @Query("delete from t_download")
    suspend fun deleteAll()

    @Query("update t_download set progress=:progress,downloaded_size=:downloadedSize,downloaded_index=:downloadedIndex,total_size=:totalSize,total_count=:totalCount,status=:status,update_time=:updateTime where id=:id")
    fun update(
        id: Long,
        progress: Float,
        downloadedSize: Long,
        downloadedIndex: Int,
        totalSize: Long,
        totalCount: Int,
        status: Int,
        updateTime: Long = System.currentTimeMillis(),
    )

    @Query("update t_download set progress=:progress,downloaded_index=:index,total_count=:count,downloaded_size=:downloadedSize,update_time=:current,status=2 where md5=:md5")
    fun updateProgress(
        md5: String,
        progress: Float,
        index: Int,
        count: Int,
        downloadedSize: Long,
        current: Long = System.currentTimeMillis(),
    )

    @Query("update t_download set status=:status,total_size=:totalSize,update_time=:current where md5=:md5")
    fun updateStatus(
        md5: String,
        status: Int,
        totalSize: Long = 0L,
        current: Long = System.currentTimeMillis(),
    )

    @Update
    fun update(bean: DownloadBean)
}