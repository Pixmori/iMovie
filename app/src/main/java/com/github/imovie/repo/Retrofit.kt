package com.github.imovie.repo

import android.annotation.SuppressLint
import com.github.imovie.repo.network.LoggerInterceptor
import com.github.imovie.utils.Constant
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.security.SecureRandom
import java.security.cert.CertificateException
import java.security.cert.X509Certificate
import java.util.concurrent.TimeUnit
import javax.net.ssl.*

/**
 * Copyright (C), 2020-2021, 中传互动（湖北）信息技术有限公司
 * @Author: pym
 * @Date: 2022/1/26:19:17
 * @Description:
 */
object Retrofit {
    val INSTANCE by lazy { buildRetrofitService() }
    private fun buildRetrofitService(): ApiHub {
        val client = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .addInterceptor(LoggerInterceptor())
            .sslSocketFactory(SSLSocketClient.sSLSocketFactory, SSLSocketClient.trustManager)
            .build()
        val retrofit = Retrofit.Builder().client(client).baseUrl(Constant.API_HOST)
            .addConverterFactory(GsonConverterFactory.create()).build()
        return retrofit.create(ApiHub::class.java)
    }

    object SSLSocketClient {
        //获取这个SSLSocketFactory
        val sSLSocketFactory: SSLSocketFactory
            get() = try {
                val sslContext =
                    SSLContext.getInstance("SSL")
                sslContext.init(
                    null,
                    trustManagers,
                    SecureRandom()
                )
                sslContext.socketFactory
            } catch (e: Exception) {
                throw java.lang.RuntimeException(e)
            }

        //获取TrustManager
        private val trustManagers: Array<TrustManager>
            get() {
                return arrayOf(trustManager)
            }

        //获取HostnameVerifier
        val hostnameVerifier: HostnameVerifier
            get() {
                return HostnameVerifier { _, _ -> true }
            }

        val trustManager: X509TrustManager
            get() = MyTrustManager()

        @SuppressLint("TrustAllX509TrustManager", "CustomX509TrustManager")
        private class MyTrustManager : X509TrustManager {
            @Throws(CertificateException::class)
            override fun checkClientTrusted(
                chain: Array<X509Certificate>,
                authType: String
            ) {
            }

            @Throws(CertificateException::class)
            override fun checkServerTrusted(
                chain: Array<X509Certificate>,
                authType: String
            ) {
            }

            override fun getAcceptedIssuers(): Array<X509Certificate?> {
                return arrayOfNulls(0)
            }
        }
    }
}