package com.github.imovie.repo.dao

import androidx.paging.PagingSource
import androidx.room.*
import com.github.imovie.entities.HistoryBean
import kotlinx.coroutines.flow.Flow

/**
 * Copyright (C), 2020-2022, 中传互动（湖北）信息技术有限公司
 * Author: HeChao
 * Date: 2022/3/22 10:22
 * Description:
 */
@Dao
interface HistoryDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(bean: HistoryBean)

    @Query("SELECT * FROM t_history order by update_time desc")
    fun getAll(): PagingSource<Int, HistoryBean>

    @Query("SELECT * FROM t_history  ORDER BY update_time DESC LIMIT (1)")
    fun getLaseMovie(): HistoryBean

    @Query("SELECT * FROM t_history where id=:id")
    fun get(id: Long): Flow<HistoryBean?>

    @Delete
    fun delete(bean: HistoryBean)

    @Delete
    fun deleteAll(beans: List<HistoryBean>)

    @Query("delete from t_history")
    fun deleteAll()

    @Update
    fun update(bean: HistoryBean)
}