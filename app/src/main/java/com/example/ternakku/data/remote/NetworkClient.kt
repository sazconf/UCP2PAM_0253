// [NETWORK-CLIENT] Configures Gson, OkHttpClient (timeouts, AuthInterceptor, logging), and Retrofit baseUrl.
// KEYWORDS: retrofit, okhttp, gson, network, base-url, interceptor, logging
package com.example.ternakku.data.remote

import com.example.ternakku.BuildConfig
import com.example.ternakku.data.local.SessionStorage
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import java.util.concurrent.TimeUnit
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object NetworkClient {

    fun createGson(): Gson = GsonBuilder().serializeNulls().create()

    // Builds OkHttp with timeouts, automatic JWT header injection, and debug HTTP logging.
    fun createOkHttpClient(
        sessionStorage: SessionStorage,
        isDebug: Boolean = BuildConfig.DEBUG
    ): OkHttpClient {
        val builder = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .addInterceptor(AuthInterceptor(sessionStorage))

        if (isDebug) {
            val logging = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
                redactHeader("Authorization")
            }
            builder.addInterceptor(logging)
        }

        return builder.build()
    }

    // Builds Retrofit using BuildConfig.API_BASE_URL (default http://10.0.2.2:3000/api/v1/).
    fun createRetrofit(
        okHttpClient: OkHttpClient,
        gson: Gson = createGson(),
        baseUrl: String = BuildConfig.API_BASE_URL
    ): Retrofit {
        val normalizedBaseUrl = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"
        return Retrofit.Builder()
            .baseUrl(normalizedBaseUrl)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }
}
