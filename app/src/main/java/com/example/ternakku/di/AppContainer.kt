// [DEPENDENCY-INJECTION] Manual DI container that builds & shares SessionStorage, OkHttp, Retrofit, and Repositories.
// KEYWORDS: di, dependency-injection, appcontainer, retrofit, okhttp, repository, singleton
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

    // Encrypted local storage for the user's JWT session.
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

    // Retrofit API interfaces generated from Kotlin interface definitions.
    private val authApiService: AuthApiService = retrofit.create(AuthApiService::class.java)
    private val hewanApiService: HewanApiService = retrofit.create(HewanApiService::class.java)

    // Repositories exposed to ViewModels via ViewModelProvider.Factory.
    val authRepository: AuthRepository = AuthRepositoryImpl(
        authApiService = authApiService,
        sessionStorage = sessionStorage
    )

    val hewanRepository: HewanRepository = HewanRepositoryImpl(
        hewanApiService = hewanApiService,
        sessionStorage = sessionStorage
    )
}
