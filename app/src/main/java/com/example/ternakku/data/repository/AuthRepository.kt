// [REPOSITORY] Single source of truth for Login, Register, Logout, and active JWT session state.
// KEYWORDS: repository, auth, login, register, logout, coroutine, dispatchers-io, jwt
package com.example.ternakku.data.repository

import com.example.ternakku.data.local.JwtExpiryParser
import com.example.ternakku.data.local.SessionStorage
import com.example.ternakku.data.remote.ApiErrorParser
import com.example.ternakku.data.remote.api.AuthApiService
import com.example.ternakku.data.remote.dto.LoginRequest
import com.example.ternakku.data.remote.dto.RegisterRequest
import com.example.ternakku.domain.model.AuthSession
import com.example.ternakku.domain.model.User
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext

interface AuthRepository {
    val sessionFlow: StateFlow<AuthSession?>
    val sessionExpiredMessageFlow: StateFlow<String?>

    suspend fun login(email: String, password: String): AppResult<AuthSession>
    suspend fun register(username: String, email: String, password: String): AppResult<User>
    fun logout()
    fun consumeSessionExpiredMessage()
}

class AuthRepositoryImpl(
    private val authApiService: AuthApiService,
    private val sessionStorage: SessionStorage
) : AuthRepository {

    override val sessionFlow: StateFlow<AuthSession?> = sessionStorage.sessionFlow
    override val sessionExpiredMessageFlow: StateFlow<String?> = sessionStorage.sessionExpiredMessageFlow

    // [API-LOGIN] Runs on Dispatchers.IO, calls POST /auth/login, extracts JWT expiry, and saves encrypted session.
    override suspend fun login(email: String, password: String): AppResult<AuthSession> =
        withContext(Dispatchers.IO) {
            try {
                val cleanEmail = email.trim()
                val response = authApiService.login(LoginRequest(email = cleanEmail, password = password))
                if (response.isSuccessful) {
                    val body = response.body()
                    val token = body?.token
                    val userDto = body?.user
                    if (token.isNullOrBlank() || userDto == null) {
                        AppResult.Error("Respons login dari server tidak lengkap.")
                    } else {
                        val session = AuthSession(
                            token = token,
                            user = userDto.toDomain(fallbackEmail = cleanEmail),
                            expiresAtEpochMillis = JwtExpiryParser.extractExpirationMillis(token)
                        )
                        sessionStorage.saveSession(session)
                        AppResult.Success(session)
                    }
                } else {
                    ApiErrorParser.parseResponseError(response, isAuthEndpoint = true)
                }
            } catch (e: Exception) {
                ApiErrorParser.parseThrowable(e, isAuthEndpoint = true)
            }
        }

    override suspend fun register(
        username: String,
        email: String,
        password: String
    ): AppResult<User> = withContext(Dispatchers.IO) {
        try {
            val response = authApiService.register(
                RegisterRequest(
                    username = username.trim(),
                    email = email.trim(),
                    password = password
                )
            )
            if (response.isSuccessful) {
                val userDto = response.body()?.data
                if (userDto == null) {
                    AppResult.Error("Respons registrasi dari server tidak lengkap.")
                } else {
                    AppResult.Success(userDto.toDomain(fallbackEmail = email.trim()))
                }
            } else {
                ApiErrorParser.parseResponseError(response, isAuthEndpoint = true)
            }
        } catch (e: Exception) {
            ApiErrorParser.parseThrowable(e, isAuthEndpoint = true)
        }
    }

    override fun logout() {
        sessionStorage.clearSession()
    }

    override fun consumeSessionExpiredMessage() {
        sessionStorage.consumeSessionExpiredMessage()
    }
}
