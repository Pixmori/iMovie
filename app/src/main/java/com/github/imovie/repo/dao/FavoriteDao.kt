package com.github.imovie.repo.dao

import androidx.paging.PagingSource
import androidx.room.*
import com.github.imovie.entities.FavoriteBean
import kotlinx.coroutines.flow.Flow

/**
 * Copyright (C), 2020-2022, 中传互动（湖北）信息技术有限公司
 * Author: HeChao
 * Date: 2022/3/22 10:22
 * Description:
 */
@Dao
interface FavoriteDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(bean: FavoriteBean)

    @Query("SELECT * FROM t_favorite order by update_time desc")
    fun getAll(): PagingSource<Int, FavoriteBean>

    @Query("SELECT * FROM t_favorite where id=:id")
    fun get(id: Long): Flow<FavoriteBean?>

    @Delete
    fun delete(bean: FavoriteBean)

    @Delete
    suspend fun deleteAll(beans: List<FavoriteBean>)

    @Query("delete from t_favorite")
    suspend fun deleteAll()

    @Update
    fun update(bean: FavoriteBean)
}