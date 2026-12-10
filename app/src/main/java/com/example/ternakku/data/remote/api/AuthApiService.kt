// [RETROFIT-API] Defines HTTP endpoints for user registration and login (relative to API_BASE_URL).
// KEYWORDS: retrofit, api, endpoint, post, auth, register, login
package com.example.ternakku.data.remote.api

import com.example.ternakku.data.remote.dto.LoginRequest
import com.example.ternakku.data.remote.dto.LoginResponse
import com.example.ternakku.data.remote.dto.RegisterRequest
import com.example.ternakku.data.remote.dto.RegisterResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApiService {
    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<RegisterResponse>

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>
}
