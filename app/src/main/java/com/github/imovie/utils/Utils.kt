package com.github.imovie.utils

import android.app.Activity
import android.app.Application
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Looper
import android.text.TextUtils
import android.view.Gravity
import android.widget.Toast
import androidx.core.content.FileProvider
import java.io.File
import java.lang.ref.WeakReference
import java.util.*

/**
 * Copyright (C), 2020-2021, 中传互动（湖北）信息技术有限公司
 * Author: HeChao
 * Date: 2021/12/21 11:20
 * Description:
 */
internal object Utils {

    private val mApplication: Application by lazy { getApplication() }
    internal var mActivity: WeakReference<Activity>? = null

    internal fun registerActivityCallbacks() {
        mApplication.registerActivityLifecycleCallbacks(object :
            Application.ActivityLifecycleCallbacks {
            override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {
                mActivity = WeakReference(activity)
            }

            override fun onActivityStarted(activity: Activity) {
            }

            override fun onActivityResumed(activity: Activity) {
            }

            override fun onActivityPaused(activity: Activity) {
            }

            override fun onActivityStopped(activity: Activity) {
            }

            override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {
            }

            override fun onActivityDestroyed(activity: Activity) {
                mActivity?.clear()
            }
        })
    }

    fun getApplication(): Application {
        val activityThread = Class.forName("android.app.ActivityThread")
        return try {
            val currentApplication = activityThread.getDeclaredMethod("currentApplication")
            val currentActivityThread = activityThread.getDeclaredMethod("currentActivityThread")
            val current = currentActivityThread.invoke(null)
            currentApplication.invoke(current) as Application
        } catch (e: Exception) {
            e.printStackTrace()
            Application()
        }
    }

    internal fun showToast(message: String?) {
        if (TextUtils.isEmpty(message)) return
        try {
            val toast = Toast.makeText(
                mApplication.applicationContext,
                message,
                Toast.LENGTH_SHORT
            )
            toast.setGravity(Gravity.CENTER_VERTICAL, 0, 0)
            toast.show()
        } catch (e: Exception) {
            Looper.prepare()
            val toast = Toast.makeText(
                mApplication.applicationContext,
                message,
                Toast.LENGTH_SHORT
            )
            toast.setGravity(Gravity.CENTER_VERTICAL, 0, 0)
            toast.show()
            Looper.loop()
        }
    }

    fun formatVideoTime(time: Long): String {
        val totalSecond = time / 1000
        val second = totalSecond % 60
        val minute = (totalSecond / 60) % 60
        val hour = totalSecond / 3600
        val stringBuilder = StringBuilder()
        val formatter = Formatter(stringBuilder, Locale.CHINA)
        return if (hour > 0) {
            formatter.format("%d:%02d:%02d", hour, minute, second).toString()
        } else {
            formatter.format("%02d:%02d", minute, second).toString()
        }
    }

    fun startInstallApk(context: Context, file: File) {
        context.startActivity(getInstallApkIntent(context, file))
    }

    fun getInstallApkIntent(context: Context, file: File): Intent {
        val intent = Intent(Intent.ACTION_VIEW)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
        val apkUri: Uri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            FileProvider.getUriForFile(
                context,
                context.packageName + ".fileprovider",
                file
            )
        } else {
            Uri.fromFile(file)
        }
        intent.setDataAndType(apkUri, "application/vnd.android.package-archive")
        val resolveLists =
            context.packageManager.queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY)
        for (resolveInfo in resolveLists) {
            val packageName = resolveInfo.activityInfo.packageName
            context.grantUriPermission(
                packageName,
                apkUri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            )
        }
        return intent
    }

    fun openMarket(context: Context) {
        kotlin.runCatching {
            val uri: Uri = Uri.parse("market://details?id=${context.packageName}")
            val intent = Intent(Intent.ACTION_VIEW, uri)
            intent.setPackage("com.android.vending")/*google play*/
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }
    }
}