package com.github.imovie.repo.network

import com.github.imovie.utils.JsonUtil
import com.github.imovie.utils.Logger
import okhttp3.FormBody
import okhttp3.Interceptor
import okhttp3.Response
import okhttp3.ResponseBody
import okio.Buffer
import okio.GzipSource
import java.nio.charset.Charset
import java.nio.charset.StandardCharsets

/**
 * Copyright (C), 2020-2021, 中传互动（湖北）信息技术有限公司
 * @Author: pym
 * @Date: 2022/3/16:16:47
 * @Description:
 */
class LoggerInterceptor : Interceptor {
    @Throws(Exception::class)
    override fun intercept(chain: Interceptor.Chain): Response {
        val startTime = System.currentTimeMillis()
        val request = chain.request()
        val response: Response = chain.proceed(chain.request())
        val body: ResponseBody? = response.body
        if (body != null) {
            /*大于5M不打印日志*/
            if (body.contentLength() > 5 * 1000 * 1000) {
                return response
            }
            val endTime = System.currentTimeMillis()
            val duration = endTime - startTime
            val sb = StringBuilder()
            for (i in 0 until request.headers.size) {
                val name = request.headers.name(i)
                if ("Host" != name && "Connection" != name && "Accept-Encoding" != name && "User-Agent" != name) {
                    sb.append(name + "=" + request.headers.value(i) + ",")
                }
            }
            if (sb.length > 1) {
                sb.deleteCharAt(sb.lastIndex)
            }
            val method = request.method
            val requestParams =
                "RequestUrl: {$method ${request.url}}\n| RequestTag: {${
                    request.toString()
                        .substring(
                            request.toString().indexOf("tags={") + 6,
                            request.toString().length - 2
                        )
                }}"
            var params =
                "\n----------------------------------------------------Start----------------------------------------------------\n| $requestParams\n| RequestHeaders: {$sb}\n"
            if ("POST" == method) {
                if (request.body is FormBody) {
                    val requestBody = request.body as FormBody
                    sb.delete(0, sb.length)
                    for (i in 0 until requestBody.size) {
                        sb.append(requestBody.encodedName(i) + "=" + requestBody.encodedValue(i) + ",")
                    }
                    sb.delete(sb.length - 1, sb.length)
                    params += "| RequestParams:{ $sb }\n"
                }/* else {
                   val requestBody = request.body()?.writeTo(BufferedSink())
                }*/
            }
            var content = ""
            val source = body.source()
            try {
                val headers = response.headers
                source.request(Long.MAX_VALUE) // Buffer the entire body.
                var buffer = source.buffer
                if ("gzip".equals(headers["Content-Encoding"], ignoreCase = true)) {
                    GzipSource(buffer.clone()).use { gzippedResponseBody ->
                        buffer = Buffer()
                        buffer.writeAll(gzippedResponseBody)
                    }
                }

                val contentType = body.contentType()
                val charset: Charset =
                    contentType?.charset(StandardCharsets.UTF_8) ?: StandardCharsets.UTF_8

                if (body.contentLength() != 0L) {
                    content = buffer.clone().readString(charset)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }

            Logger.i(
                "$params| Response:\n" + JsonUtil.formatJson(
                    content
                ) + "\n" + "-------------------------------------------------End: $duration ms-------------------------------------------------"
            )
        }
        return response
    }
}