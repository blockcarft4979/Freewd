package com.freewdcmkt.bck.util.network

import com.freewdcmkt.bck.util.TokenManager
import com.freewdcmkt.bck.util.UserInfoManager
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Protocol
import okhttp3.Response

class AuthInterceptor : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val requestToken = TokenManager.getToken()

        val request = if (requestToken != null) {
            originalRequest.newBuilder()
                .header("Authorization", "Bearer $requestToken")
                .build()
        } else originalRequest

        val response = chain.proceed(request)

        val path = originalRequest.url.encodedPath
        val isLoginPath = path == "/login" || path.endsWith("/login")

        if (response.code == 401 && !isLoginPath) {
            // 非阻塞、只清一次；TokenManager 内部异步持久化
            TokenManager.invalidateIfMatches(requestToken)
            // response 原样返回，body 交给 Retrofit 消费，不需要 close
        }
        return response
    }
}