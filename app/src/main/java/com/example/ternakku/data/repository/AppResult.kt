// [RESULT-WRAPPER] Sealed interface representing either Success(data) or Error(message/flags) from repositories.
// KEYWORDS: result, sealed-interface, success, error, repository
package com.example.ternakku.data.repository

sealed interface AppResult<out T> {
    data class Success<T>(val data: T) : AppResult<T>

    data class Error(
        val message: String,
        val isUnauthorized: Boolean = false,
        val isNetworkError: Boolean = false,
        val fieldErrors: Map<String, String> = emptyMap()
    ) : AppResult<Nothing>
}
