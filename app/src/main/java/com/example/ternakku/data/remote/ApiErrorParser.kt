// [ERROR-PARSER] Converts backend JSON error responses and network exceptions into friendly Indonesian messages.
// KEYWORDS: error-handling, parser, http-status, timeout, network-error, validation-errors
package com.example.ternakku.data.remote

import com.example.ternakku.data.repository.AppResult
import com.google.gson.JsonParser
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import retrofit2.HttpException
import retrofit2.Response

object ApiErrorParser {

    fun parseErrorBody(rawBody: String?, statusCode: Int, isAuthEndpoint: Boolean = false): AppResult.Error {
        var parsedMessage: String? = null
        val fieldErrors = mutableMapOf<String, String>()

        if (!rawBody.isNullOrBlank()) {
            try {
                val root = JsonParser.parseString(rawBody).asJsonObject
                if (root.has("message") && !root.get("message").isJsonNull) {
                    parsedMessage = root.get("message").asString
                }
                if (root.has("errors") && root.get("errors").isJsonArray) {
                    val errorsArray = root.getAsJsonArray("errors")
                    val messages = mutableListOf<String>()
                    errorsArray.forEach { element ->
                        if (element.isJsonObject) {
                            val obj = element.asJsonObject
                            val msg = obj.get("msg")?.takeIf { !it.isJsonNull }?.asString
                            val path = obj.get("path")?.takeIf { !it.isJsonNull }?.asString
                            if (!msg.isNullOrBlank()) {
                                messages.add(msg)
                                if (!path.isNullOrBlank() && !fieldErrors.containsKey(path)) {
                                    fieldErrors[path] = msg
                                }
                            }
                        }
                    }
                    if (parsedMessage.isNullOrBlank() && messages.isNotEmpty()) {
                        parsedMessage = messages.joinToString("\n")
                    }
                }
            } catch (_: Exception) {
                // Non-JSON error body; fall through to default status message.
            }
        }

        val isUnauthorized = !isAuthEndpoint && (statusCode == 401 || statusCode == 403)
        val fallbackMessage = when {
            isUnauthorized -> "Sesi login tidak valid atau telah berakhir. Silakan login kembali."
            statusCode == 400 -> "Data yang dikirim tidak valid. Periksa kembali isian Anda."
            statusCode == 401 -> "Email atau password salah."
            statusCode == 404 -> "Data tidak ditemukan."
            statusCode in 500..599 -> "Terjadi kesalahan pada server. Coba lagi beberapa saat."
            else -> "Permintaan gagal (HTTP $statusCode)."
        }

        return AppResult.Error(
            message = parsedMessage?.takeIf { it.isNotBlank() } ?: fallbackMessage,
            isUnauthorized = isUnauthorized,
            fieldErrors = fieldErrors
        )
    }

    fun <T> parseResponseError(response: Response<T>, isAuthEndpoint: Boolean = false): AppResult.Error {
        val rawBody = try {
            response.errorBody()?.string()
        } catch (_: Exception) {
            null
        }
        return parseErrorBody(rawBody, response.code(), isAuthEndpoint)
    }

    fun parseThrowable(throwable: Throwable, isAuthEndpoint: Boolean = false): AppResult.Error {
        return when (throwable) {
            is HttpException -> {
                val rawBody = try {
                    throwable.response()?.errorBody()?.string()
                } catch (_: Exception) {
                    null
                }
                parseErrorBody(rawBody, throwable.code(), isAuthEndpoint)
            }
            is SocketTimeoutException -> AppResult.Error(
                message = "Koneksi ke server habis waktu (timeout). Pastikan backend berjalan.",
                isNetworkError = true
            )
            is ConnectException, is UnknownHostException -> AppResult.Error(
                message = "Tidak dapat terhubung ke server. Periksa koneksi jaringan dan pastikan backend aktif.",
                isNetworkError = true
            )
            is IOException -> AppResult.Error(
                message = "Gangguan jaringan saat menghubungi server. Coba lagi.",
                isNetworkError = true
            )
            else -> AppResult.Error(
                message = throwable.message?.takeIf { it.isNotBlank() }
                    ?: "Terjadi kesalahan tak terduga."
            )
        }
    }
}
