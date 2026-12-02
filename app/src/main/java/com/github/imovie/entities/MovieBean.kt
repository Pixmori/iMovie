package com.github.imovie.entities

/**
 * Copyright (C), 2020-2021, 中传互动（湖北）信息技术有限公司
 * @Author: pym
 * @Date: 2022/1/26:17:13
 * @Description:
 */
data class MovieBean(
    val id: Long,
    val cover: String,
    val title: String,
    val alias: String,
    val language: String,
    val area: String,
    val year: String,
    val rating: String,
    val director: String,
    val writer: String,
    val actors: String,
    val type: String,
    val typeMark: Int,/*0-电影，1-电视剧，2-动漫，3-综艺*/
    val releaseDate: String,
    val duration: String,
    val introduction: String,
    val trailer: String,
    val ranking: Int,
    val hot: Boolean,
    val latest: Boolean,
    val playUrl: String,
    val vodTotal: Int,
    val vodSerial: Int,
    val vodClass: String,
    val vodVersion: String,
    val vodId: Int,
    val typeId: Int,
    val m3u8Url: List<String>?,
    val webUrl: List<String>?

)