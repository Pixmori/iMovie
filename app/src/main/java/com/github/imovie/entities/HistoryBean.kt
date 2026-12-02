package com.github.imovie.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Copyright (C), 2020-2022, 中传互动（湖北）信息技术有限公司
 * Author: HeChao
 * Date: 2022/3/22 10:12
 * Description:
 */
@Entity(tableName = "t_history")
data class HistoryBean(
    @PrimaryKey val id: Long,
    val movie: String, var time: Long, var length: Long, var serial: Int,
    @ColumnInfo(name = "create_time") var createTime: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "update_time") var updateTime: Long = System.currentTimeMillis(),
)