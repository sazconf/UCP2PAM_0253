// [LOCAL-SESSION] Persists encrypted JWT session in SharedPreferences and exposes StateFlow for Auth Gate.
// KEYWORDS: session, sharedpreferences, encrypted, stateflow, token, persistence
package com.example.ternakku.data.local

import android.content.Context
import androidx.core.content.edit
import com.example.ternakku.domain.model.AuthSession
import com.example.ternakku.domain.model.User
import com.google.gson.Gson
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SecureSessionManager(
    context: Context,
    private val cryptoManager: KeystoreCryptoManager = KeystoreCryptoManager(),
    private val gson: Gson = Gson()
) : SessionStorage {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val lock = Any()

    private val _sessionFlow = MutableStateFlow<AuthSession?>(null)
    override val sessionFlow: StateFlow<AuthSession?> = _sessionFlow.asStateFlow()

    private val _sessionExpiredMessageFlow = MutableStateFlow<String?>(null)
    override val sessionExpiredMessageFlow: StateFlow<String?> = _sessionExpiredMessageFlow.asStateFlow()

    init {
        val restored = loadFromDiskLocked()
        if (restored != null && restored.isExpired()) {
            clearDiskLocked()
            _sessionFlow.value = null
            _sessionExpiredMessageFlow.value = SessionStorage.DEFAULT_EXPIRED_MESSAGE
        } else {
            _sessionFlow.value = restored
        }
    }

    override fun getCurrentSession(): AuthSession? = synchronized(lock) {
        val current = _sessionFlow.value ?: return null
        if (current.isExpired()) {
            clearDiskLocked()
            _sessionFlow.value = null
            _sessionExpiredMessageFlow.value = SessionStorage.DEFAULT_EXPIRED_MESSAGE
            return null
        }
        return current
    }

    override fun getValidToken(): String? = getCurrentSession()?.token

    override fun saveSession(session: AuthSession) {
        synchronized(lock) {
            val resolvedExpiry = session.expiresAtEpochMillis
                ?: JwtExpiryParser.extractExpirationMillis(session.token)
            val normalizedSession = session.copy(expiresAtEpochMillis = resolvedExpiry)
            val payload = EncryptedSessionPayload(
                token = normalizedSession.token,
                userId = normalizedSession.user.id,
                username = normalizedSession.user.username,
                email = normalizedSession.user.email,
                expiresAtEpochMillis = normalizedSession.expiresAtEpochMillis
            )
            val encrypted = cryptoManager.encrypt(gson.toJson(payload))
            prefs.edit {
                putString(KEY_ENCRYPTED_SESSION, encrypted)
            }
            _sessionFlow.value = normalizedSession
            _sessionExpiredMessageFlow.value = null
        }
    }

    override fun clearSession() {
        synchronized(lock) {
            clearDiskLocked()
            _sessionFlow.value = null
        }
    }

    override fun expireSession(reason: String) {
        synchronized(lock) {
            val hadSession = _sessionFlow.value != null || prefs.contains(KEY_ENCRYPTED_SESSION)
            clearDiskLocked()
            _sessionFlow.value = null
            if (hadSession) {
                _sessionExpiredMessageFlow.value = reason
            }
        }
    }

    override fun consumeSessionExpiredMessage() {
        _sessionExpiredMessageFlow.value = null
    }

    private fun loadFromDiskLocked(): AuthSession? {
        val encrypted = prefs.getString(KEY_ENCRYPTED_SESSION, null) ?: return null
        val decrypted = cryptoManager.decrypt(encrypted)
        if (decrypted == null) {
            clearDiskLocked()
            return null
        }
        return try {
            val payload = gson.fromJson(decrypted, EncryptedSessionPayload::class.java)
            if (payload?.token.isNullOrBlank() || payload.userId.isNullOrBlank()) {
                clearDiskLocked()
                null
            } else {
                AuthSession(
                    token = payload.token,
                    user = User(
                        id = payload.userId,
                        username = payload.username.orEmpty(),
                        email = payload.email.orEmpty()
                    ),
                    expiresAtEpochMillis = payload.expiresAtEpochMillis
                        ?: JwtExpiryParser.extractExpirationMillis(payload.token)
                )
            }
        } catch (_: Exception) {
            clearDiskLocked()
            null
        }
    }

    private fun clearDiskLocked() {
        prefs.edit { remove(KEY_ENCRYPTED_SESSION) }
    }

    private data class EncryptedSessionPayload(
        val token: String?,
        val userId: String?,
        val username: String?,
        val email: String?,
        val expiresAtEpochMillis: Long?
    )

    companion object {
        private const val PREFS_NAME = "ternakku_secure_session_prefs"
        private const val KEY_ENCRYPTED_SESSION = "encrypted_session_blob"
    }
}
