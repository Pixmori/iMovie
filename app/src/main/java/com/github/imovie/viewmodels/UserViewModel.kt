package com.github.imovie.viewmodels

import android.app.PendingIntent
import android.os.CountDownTimer
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import com.github.imovie.BuildConfig
import com.github.imovie.R
import com.github.imovie.entities.AppVersion
import com.github.imovie.entities.FeedbackBean
import com.github.imovie.entities.UserBean
import com.github.imovie.repo.Retrofit
import com.github.imovie.repo.network.request
import com.github.imovie.utils.Constant
import com.github.imovie.utils.FileUtil
import com.github.imovie.utils.Utils
import com.zchd.component.downloader.DownloadManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Copyright (C), 2020-2021, 中传互动（湖北）信息技术有限公司
 * @Author: pym
 * @Date: 2022/3/18:14:34
 * @Description:
 */
class UserViewModel : BaseViewModel() {
    val updateDialog = mutableStateOf(false)
    val progress = mutableStateOf(0f)
    val showDialog = mutableStateOf(false)
    val feedbackSuccess = mutableStateOf(false)

    private var countDownTimer = object : CountDownTimer(60 * 1000, 1000) {
        override fun onTick(p0: Long) {
            verCodeStatus.value = "${p0 / 1000}秒重新获取"
        }

        override fun onFinish() {
            verCodeStatus.value = "获取验证码"
        }
    }
    val verCodeStatus = mutableStateOf("获取验证码")
    var userBean: UserBean? by mutableStateOf(null)
    var appVersion: AppVersion? by mutableStateOf(null)

    fun login(mobile: String) {
        request<UserBean> {
            isLoading { false }
            load { Retrofit.INSTANCE.login(UserBean(mobile)) }
            onSuccess {
                userBean = it
            }
        }
    }

    fun queryUserByMobile(mobile: String) {
        request<UserBean> {
            isLoading { false }
            load { Retrofit.INSTANCE.queryUserByMobile(mobile) }
            onSuccess {
            }
        }
    }

    fun checkVersion(hasLoading: Boolean = true) {
        request<AppVersion> {
            isLoading { hasLoading }
            load { Retrofit.INSTANCE.checkVersion(versionCode = BuildConfig.VERSION_CODE) }
            onSuccess {
                appVersion = it
                if (it?.enabled == true) {
                    updateDialog.value = true
                }
            }
        }
    }

    fun addFeedback(mobile: String, content: String) {
        request<Any> {
            isLoading { false }
            load {
                Retrofit.INSTANCE.addFeedback(
                    FeedbackBean(
                        mobile,
                        content,
                        BuildConfig.VERSION_NAME
                    )
                )
            }
            onSuccess {
                feedbackSuccess.value = true
            }
        }
    }

    fun cancellation(mobile: String, block: () -> Unit) {
        request<Any> {
            isLoading { true }
            load { Retrofit.INSTANCE.cancellation(mobile = mobile) }
            onSuccess {
                viewModelScope.launch(Dispatchers.IO) {
                    db.downloadDao().deleteAll()
                    db.historyDao().deleteAll()
                    db.favoriteDao().deleteAll()
                    withContext(Dispatchers.Main) {
                        block.invoke()
                    }
                }
            }
        }
    }

    fun downLoad(userViewModel: UserViewModel) {
        val dir = FileUtil.getDownloadCacheFilePath(Utils.getApplication())
        val dirFile = File(dir)
        if (!dirFile.exists()) dirFile.mkdirs()
        val file =
            File(
                dirFile,
                "imovie${userViewModel.appVersion?.versionCode + "_" + userViewModel.appVersion?.versionName}.apk"
            )
        DownloadManager.Builder(Utils.getApplication())
            .url(userViewModel.appVersion?.downloadUrl ?: "")
            .fileName(file.name)
            .override(true)
            .directory(dir)
            .override(true)
            .notification(true)
            .notificationSmallIcon(R.mipmap.ic_launcher)
            .notificationTitle(Utils.getApplication().resources.getString(R.string.app_name) + "新版本下载中")
            .notificationPendingIntent(
                PendingIntent.getActivity(
                    Utils.getApplication(), 0, Utils.getInstallApkIntent(
                        Utils.getApplication(),
                        file
                    ), PendingIntent.FLAG_IMMUTABLE
                )
            )
            .onStart {

            }
            .onProgress { fl, _, _ ->
                progress.value = fl
            }
            .onSuccess { pair ->
                pair.first.let { Utils.startInstallApk(Utils.getApplication(), File(it)) }

            }
            .onFailure {
                Utils.showToast("下载失败稍后重试")
            }.start()
    }

    val getCacheSize by lazy {
        flow<Long> {
            emit(FileUtil.getDirectorySize(Constant.VIDEO_CACHE_DIRECTORY) + FileUtil.getFileSize(Constant.IMAGE_CACHE_DIRECTORY))
        }
    }

    fun clearCache(completion: () -> Unit) {
        launch {
            File(Constant.IMAGE_CACHE_DIRECTORY).deleteRecursively()
            db.downloadDao().getDownloadList().let {
                val downloadingList = it?.filter { it.isDownloading() }//删除列表
                it?.forEach {//删除数据库非正在下载的数据
                    if (!it.isDownloading()) {
                        db.downloadDao().delete(it)
                    }
                }

                val localFiles = File(
                    Utils.getApplication().cacheDir,
                    "video_cache"
                )
                localFiles.listFiles()?.forEach { file ->//删除本地已下载文件
                    if (downloadingList?.map { it.md5 }?.find { it == file.name } == null) {
                        file.deleteRecursively()
                    }
                }
                completion.invoke()
            }
        }
    }

    fun statTimer() {
        countDownTimer.start()
    }

    fun cancel() {
        countDownTimer.cancel()
    }
}