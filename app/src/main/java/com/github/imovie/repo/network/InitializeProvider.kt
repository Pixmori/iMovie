package com.github.imovie.repo.network

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.net.Uri
import com.github.imovie.utils.Utils

/**
 * Copyright (C), 2020-2021, 中传互动（湖北）信息技术有限公司
 * Author: HeChao
 * Date: 2021/12/21 16:12
 * Description: 注册ActivityCallback provider
 */
internal class InitializeProvider : ContentProvider() {
    override fun onCreate(): Boolean {
        Utils.registerActivityCallbacks()
        return true
    }

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?
    ): Cursor? = null

    override fun getType(uri: Uri): String? = null

    override fun insert(uri: Uri, values: ContentValues?): Uri? = null

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int = 0

    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<out String>?
    ): Int = 0
}