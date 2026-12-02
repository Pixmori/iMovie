package com.github.imovie.repo

import com.github.imovie.BuildConfig
import com.github.imovie.entities.*
import com.github.imovie.repo.network.BaseResponse
import com.github.imovie.utils.Constant
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

/**
 * Copyright (C), 2020-2022, 中传互动（湖北）信息技术有限公司
 * Author: HeChao
 * Date: 2022/1/25 14:40
 * Description:
 */
interface ApiHub {
    @GET("/tMovie/getBanner")
    suspend fun getBanner(): BaseResponse<ArrayList<MovieBean>>

    /**
     * 分类--根据分类类型查询视频
     */
    @GET("/tMovie/queryCategory/{currentPage}/{pageSize}/{type}/{area}/{time}/{className}")
    suspend fun queryCategoryList(
        @Path("currentPage") page: Int,
        @Path("pageSize") pageSize: Int = Constant.PAGE_SIZE,
        @Path("type") type: String = "全部",
        @Path("area") area: String = "全部",
        @Path("time") time: String = "全部",
        @Path("className") className: String = "全部",
    ): BaseResponse<ArrayList<MovieBean>>

    /**
     * 根据影视vodId查询影视
     */
    @GET("/tMovie/queryMovieById/{vodId}")
    suspend fun queryMovieById(
        @Path("vodId") vodId: Int,
    ): BaseResponse<MovieBean>

    /**
     * 模糊搜索
     */
    @GET("/tMovie/searchMovieByTitle/{currentPage}/{pageSize}/{title}")
    suspend fun searchMovieByTitle(
        @Path("currentPage") page: Int,
        @Path("pageSize") pageSize: Int = Constant.PAGE_SIZE,
        @Path("title") title: String? = "再见",
    ): BaseResponse<ArrayList<MovieBean>>


    /**
     * 首页根据类型查询影视列表
     */
    @GET("/tMovie/queryMovieListByType/{type}")
    suspend fun queryMovieListByType(
        @Path("type") type: String? = "",
    ): BaseResponse<HomeMovieBean>

    /**
     * 详情底部vodClass查询影视列表
     */
    @GET("/tMovie/queryMovieListByVodClass/{vodClass}")
    suspend fun queryMovieListByVodClass(
        @Path("vodClass") vodClass: String? = "",
    ): BaseResponse<ArrayList<MovieBean>>

    /**
     * 登录注册
     */
    @POST("/tUser/loginOrRegister")
    suspend fun login(@Body body: UserBean): BaseResponse<UserBean>

    /**
     * 根据手机号查询用户信息
     */
    @GET("/tMovie/queryUserByMobile/{mobile}")
    suspend fun queryUserByMobile(@Path("mobile") mobile: String): BaseResponse<UserBean>


    /**
     * 检查版本更新
     */
    @GET("/tAppVersion/checkVersion/{versionCode}")
    suspend fun checkVersion(@Path("versionCode") versionCode: Int): BaseResponse<AppVersion>


    /**
     * 意见反馈
     */
    @POST("/tFeedback/addFeedback")
    suspend fun addFeedback(@Body body: FeedbackBean): BaseResponse<Any>


    /**
     * 获取全局配置
     */
    @GET("/tAppConfig/getAppConfig/{versionCode}")
    suspend fun getAppConfig(@Path("versionCode") versionCode: Int = BuildConfig.VERSION_CODE): BaseResponse<AppConfig>


    /**
     * 获取热门搜索
     */
    @GET("/tMovieRecord/queryHotList")
    suspend fun getHotSearchList(): BaseResponse<ArrayList<MovieBean>>

    @GET("/tUser/cancellation/{mobile}")
    suspend fun cancellation(@Path("mobile") mobile: String):BaseResponse<Any>

}