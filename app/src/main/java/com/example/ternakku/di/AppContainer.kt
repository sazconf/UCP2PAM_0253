package com.example.ternakku.di

import android.content.Context
import com.example.ternakku.BuildConfig
import com.example.ternakku.data.local.KeystoreCryptoManager
import com.example.ternakku.data.local.SecureSessionManager
import com.example.ternakku.data.local.SessionStorage
import com.example.ternakku.data.remote.NetworkClient
import com.example.ternakku.data.remote.api.AuthApiService
import com.example.ternakku.data.remote.api.HewanApiService
import com.example.ternakku.data.repository.AuthRepository
import com.example.ternakku.data.repository.AuthRepositoryImpl
import com.example.ternakku.data.repository.HewanRepository
import com.example.ternakku.data.repository.HewanRepositoryImpl

class AppContainer(
    context: Context,
    baseUrl: String = BuildConfig.API_BASE_URL
) {
    private val gson = NetworkClient.createGson()

    val sessionStorage: SessionStorage = SecureSessionManager(
        context = context.applicationContext,
        cryptoManager = KeystoreCryptoManager(),
        gson = gson
    )

    private val okHttpClient = NetworkClient.createOkHttpClient(
        sessionStorage = sessionStorage,
        isDebug = BuildConfig.DEBUG
    )

    private val retrofit = NetworkClient.createRetrofit(
        okHttpClient = okHttpClient,
        gson = gson,
        baseUrl = baseUrl
    )

    private val authApiService: AuthApiService = retrofit.create(AuthApiService::class.java)
    private val hewanApiService: HewanApiService = retrofit.create(HewanApiService::class.java)

    val authRepository: AuthRepository = AuthRepositoryImpl(
        authApiService = authApiService,
        sessionStorage = sessionStorage
    )

    val hewanRepository: HewanRepository = HewanRepositoryImpl(
        hewanApiService = hewanApiService,
        sessionStorage = sessionStorage
    )
}
