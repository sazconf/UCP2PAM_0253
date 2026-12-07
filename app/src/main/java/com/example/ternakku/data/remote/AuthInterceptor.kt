package com.example.ternakku.data.remote

import com.example.ternakku.data.local.SessionStorage
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val sessionStorage: SessionStorage
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val path = originalRequest.url.encodedPath
        val isPublicAuthRoute = path.endsWith("/auth/login") || path.endsWith("/auth/register")

        val requestBuilder = originalRequest.newBuilder()
            .header("Accept", "application/json")

        if (!isPublicAuthRoute) {
            val token = sessionStorage.getValidToken()
            if (!token.isNullOrBlank()) {
                requestBuilder.header("Authorization", "Bearer $token")
            }
        }

        val response = chain.proceed(requestBuilder.build())

        if (!isPublicAuthRoute && (response.code == 401 || response.code == 403)) {
            sessionStorage.expireSession(SessionStorage.DEFAULT_EXPIRED_MESSAGE)
        }

        return response
    }
}
