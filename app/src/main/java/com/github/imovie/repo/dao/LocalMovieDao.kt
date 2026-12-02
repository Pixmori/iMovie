package com.github.imovie.repo.dao

import androidx.paging.PagingSource
import androidx.room.*
import com.github.imovie.entities.LocalMovieBean
import kotlinx.coroutines.flow.Flow

/**
 * Copyright (C), 2020-2022, 中传互动（湖北）信息技术有限公司
 * Author: HeChao
 * Date: 2022/3/22 10:22
 * Description:
 */
@Dao
interface LocalMovieDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(bean: LocalMovieBean)

    @Query("SELECT * FROM t_local_movie order by update_time desc")
    fun getAll(): PagingSource<Int, LocalMovieBean>

    @Query("SELECT * FROM t_local_movie t where t.collect_status=1 order by t.update_time desc")
    fun getFavoriteList(): PagingSource<Int, LocalMovieBean>

    @Query("SELECT * FROM t_local_movie where id=:id")
    fun get(id: Long): Flow<LocalMovieBean?>

    @Delete
    fun delete(bean: LocalMovieBean)

    @Delete
    fun deleteAll(beans: List<LocalMovieBean>)

    @Query("delete from t_local_movie")
    fun deleteAll()

    @Query("update t_local_movie set progress=:progress,downloaded_size=:downloadedSize,downloaded_ts=:downloadedTs,total_size=:totalSize,total_ts=:totalTs,download_status=:status,update_time=:updateTime where id=:id")
    fun update(
        id: Long,
        progress: Float,
        downloadedSize: Long,
        downloadedTs: Int,
        totalSize: Long,
        totalTs: Int,
        status: Int,
        updateTime: Long = System.currentTimeMillis(),
    )

    @Update
    fun update(bean: LocalMovieBean)
}