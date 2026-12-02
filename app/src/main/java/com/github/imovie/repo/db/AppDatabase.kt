package com.github.imovie.repo.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.github.imovie.entities.DownloadBean
import com.github.imovie.entities.FavoriteBean
import com.github.imovie.entities.HistoryBean
import com.github.imovie.repo.dao.DownloadDao
import com.github.imovie.repo.dao.FavoriteDao
import com.github.imovie.repo.dao.HistoryDao

/**
 * Copyright (C), 2020-2022, 中传互动（湖北）信息技术有限公司
 * Author: HeChao
 * Date: 2022/3/22 10:12
 * Description:
 */
@Database(
    entities = [HistoryBean::class, FavoriteBean::class, DownloadBean::class],
    version = 1
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun historyDao(): HistoryDao
    abstract fun favoriteDao(): FavoriteDao
    abstract fun downloadDao(): DownloadDao

    companion object {

        @Volatile
        private var instance: AppDatabase? = null
        private val mMigration_1_0: Migration = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("CREATE TABLE t_history(id bigint PRIMARY KEY  NOT NULL ,movie text NOT NULL ,progress Long default 0,serial int default 0,create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP)")
                database.execSQL("CREATE TABLE t_favorite(id bigint PRIMARY KEY  NOT NULL ,movie text NOT NULL,create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP)")
                database.execSQL("CREATE TABLE t_download(id bigint PRIMARY KEY  NOT NULL ,movie text NOT NULL,url varchar(500) NOT NULL,md5 varchar(32) NOT NULL,path varchar(200),progress float default 0.0,downloaded_size Long default 0,total_size Long,downloaded_index int default 0,total_count int default 0,status int default 0,create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP)")
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return instance ?: synchronized(this) {
                instance ?: buildDatabase(context).also { instance = it }
            }
        }

        private fun buildDatabase(context: Context): AppDatabase {
            return Room.databaseBuilder(context, AppDatabase::class.java, "imovie.db")
                .addMigrations(
                    mMigration_1_0
                )
                .build()
        }
    }
}