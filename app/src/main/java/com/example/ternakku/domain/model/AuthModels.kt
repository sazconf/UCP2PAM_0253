// [DOMAIN-MODEL] Clean Kotlin models for authenticated User and JWT AuthSession (independent of JSON/Retrofit).
// KEYWORDS: domain, model, user, authsession, jwt, expiry
package com.example.ternakku.domain.model

data class User(
    val id: String,
    val username: String,
    val email: String = ""
)

data class AuthSession(
    val token: String,
    val user: User,
    val expiresAtEpochMillis: Long? = null
) {
    fun isExpired(nowMillis: Long = System.currentTimeMillis()): Boolean {
        val exp = expiresAtEpochMillis ?: return false
        return nowMillis >= exp
    }
}
