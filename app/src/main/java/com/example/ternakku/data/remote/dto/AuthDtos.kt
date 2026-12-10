// [DTO] Data Transfer Objects matching the exact JSON fields of /auth/login and /auth/register.
// KEYWORDS: dto, gson, json, serializedname, login, register, todomain
package com.example.ternakku.data.remote.dto

import com.example.ternakku.domain.model.User
import com.google.gson.annotations.SerializedName

data class LoginRequest(
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String
)

data class RegisterRequest(
    @SerializedName("username") val username: String,
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String
)

data class UserDto(
    @SerializedName("id") val id: String?,
    @SerializedName("username") val username: String?,
    @SerializedName("email") val email: String? = null
) {
    fun toDomain(fallbackEmail: String = ""): User = User(
        id = id.orEmpty(),
        username = username.orEmpty(),
        email = email?.takeIf { it.isNotBlank() } ?: fallbackEmail
    )
}

data class LoginResponse(
    @SerializedName("message") val message: String?,
    @SerializedName("token") val token: String?,
    @SerializedName("user") val user: UserDto?
)

data class RegisterResponse(
    @SerializedName("message") val message: String?,
    @SerializedName("data") val data: UserDto?
)
