// [LOCAL-STORAGE-INTERFACE] Contract for storing, reading, and expiring the user's JWT session reactively.
// KEYWORDS: session, storage, token, stateflow, jwt, logout
package com.example.ternakku.data.local

import com.example.ternakku.domain.model.AuthSession
import kotlinx.coroutines.flow.StateFlow

interface SessionStorage {
    val sessionFlow: StateFlow<AuthSession?>
    val sessionExpiredMessageFlow: StateFlow<String?>

    fun getCurrentSession(): AuthSession?
    fun getValidToken(): String?
    fun saveSession(session: AuthSession)
    fun clearSession()
    fun expireSession(reason: String = DEFAULT_EXPIRED_MESSAGE)
    fun consumeSessionExpiredMessage()

    companion object {
        const val DEFAULT_EXPIRED_MESSAGE = "Sesi login telah berakhir. Silakan login kembali."
    }
}
