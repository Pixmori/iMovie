package com.github.imovie.utils

import java.io.File

/**
 * Copyright (C), 2020-2021, 中传互动（湖北）信息技术有限公司
 * @Author: pym
 * @Date: 2022/3/17:11:39
 * @Description:
 */
object Constant {
    const val PAGE_SIZE = 30
    const val DOWNLOAD_LIMIT_COUNT = 3//最大下载数量
    const val USER_MOBILE_KEY = "user_mobile_key"
    const val USER_ID_KEY = "user_id_key"
    const val APP_CONFIG = "app_config"
    const val API_HOST = "http://124.222.242.16:8080"

    //    const val API_HOST = "http://192.168.31.134:8080"
    val VIDEO_CACHE_DIRECTORY: String by lazy {
        File(
            Utils.getApplication().cacheDir,
            "video_cache"
        ).absolutePath
    }

    val IMAGE_CACHE_DIRECTORY: String by lazy {
        File(
            Utils.getApplication().cacheDir,
            "image_cache"
        ).absolutePath
    }

    const val AGREEMENT_URL = "http://124.222.242.16:8082/agreement.html"
    const val PRIVACY_URL = "http://124.222.242.16:8082/privacy.html"
    const val DISCLAIMER_URL = "http://124.222.242.16:8082/disclaimer.html"
    const val OFFICIAL_URL = "http://www.idianying.link"

    const val IS_AGREEMENT = "isAgreement"
    const val KEY_INVITE_USER_ID = "inviteUserId"

    const val THEME_MODE_FOLLOW_SYSTEM = "theme_mode_follow_system"

    const val THEME_MODE_CUSTOM = "theme_mode_custom"

    const val THEME_CURRENT = "theme_current"

    interface IntentKey {
        companion object {
            const val ID = "id";
            const val TYPE = "type";
        }
    }
}