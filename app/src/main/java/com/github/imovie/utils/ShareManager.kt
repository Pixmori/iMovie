package com.github.imovie.utils

import android.content.*
import android.text.TextUtils
import android.widget.Toast


/**
 * Copyright (C), 2020-2021, 中传互动（湖北）信息技术有限公司
 * @Author: pym
 * @Date: 2022/4/8:15:13
 * @Description:
 */
object ShareManager {
    private const val PACKAGE_WECHAT = "com.tencent.mm"
    private const val PACKAGE_MOBILE_QQ = "com.tencent.mobileqq"
    private const val content =
        "告诉你一个秘密，我发现了一个宝藏App，在这里看电影完全免费还没有任何广告，每天更新大量资源，快来下载使用吧:${Constant.OFFICIAL_URL}"

    private fun isInstallApp(appPackage: String): Boolean {
        var packageManager = Utils.mActivity?.get()?.packageManager
        packageManager?.getInstalledPackages(0)?.forEach {
            if (it.packageName.equals(appPackage)) {
                return true
            }
        }
        return false
    }

    fun shareWechatFriend() {
        if (isInstallApp(PACKAGE_WECHAT)) {
            val intent = Intent()
            val cop = ComponentName("com.tencent.mm", "com.tencent.mm.ui.tools.ShareImgUI")
            intent.component = cop
            intent.action = Intent.ACTION_SEND
            intent.putExtra("android.intent.extra.TEXT", content)
            intent.putExtra("Kdescription", if (!TextUtils.isEmpty(content)) content else "")
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
            Utils.mActivity?.get()?.startActivity(intent)
        } else {
            Toast.makeText(Utils.mActivity?.get(), "您需要安装微信客户端", Toast.LENGTH_LONG).show()
        }
    }

    fun shareQQ() {
        if (isInstallApp(PACKAGE_MOBILE_QQ)) {
            val intent = Intent("android.intent.action.SEND")
            intent.type = "text/plain"
            intent.putExtra(Intent.EXTRA_SUBJECT, "分享")
            intent.putExtra(Intent.EXTRA_TEXT, content)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
            intent.component =
                ComponentName("com.tencent.mobileqq", "com.tencent.mobileqq.activity.JumpActivity")
            Utils.mActivity?.get()?.startActivity(intent)
        } else {
            Toast.makeText(Utils.mActivity?.get(), "您需要安装QQ客户端", Toast.LENGTH_LONG).show()
        }
    }

    fun copLink() {
        val cm: ClipboardManager? =
            Utils.mActivity?.get()?.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager?
        val mClipData = ClipData.newPlainText("Label", content)
        cm?.setPrimaryClip(mClipData)
        Toast.makeText(Utils.mActivity?.get(), "已复制成功", Toast.LENGTH_LONG).show()

    }

    fun saveToLocal(content: String?) {
    }
}