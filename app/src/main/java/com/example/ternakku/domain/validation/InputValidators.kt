// [DOMAIN-VALIDATION] Pure Kotlin form validation rules (shared across Auth and Hewan ViewModels & unit tests).
// KEYWORDS: validation, email, password, username, harga, date, form
package com.example.ternakku.domain.validation

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object InputValidators {
    private val EMAIL_REGEX = Regex(
        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    )
    private val DATE_REGEX = Regex("^\\d{4}-\\d{2}-\\d{2}$")

    fun validateUsername(username: String): String? {
        val trimmed = username.trim()
        return when {
            trimmed.isEmpty() -> "Username wajib diisi"
            trimmed.length < 3 -> "Username minimal 3 karakter"
            trimmed.any { it.isWhitespace() } -> "Username tidak boleh mengandung spasi"
            else -> null
        }
    }

    fun validateEmail(email: String): String? {
        val trimmed = email.trim()
        return when {
            trimmed.isEmpty() -> "Email wajib diisi"
            !EMAIL_REGEX.matches(trimmed) -> "Format email tidak valid"
            else -> null
        }
    }

    fun validateLoginPassword(password: String): String? {
        return if (password.isEmpty()) "Password wajib diisi" else null
    }

    fun validateRegisterPassword(password: String): String? {
        return when {
            password.isEmpty() -> "Password wajib diisi"
            password.length < 8 -> "Password minimal 8 karakter"
            else -> null
        }
    }

    fun validateConfirmPassword(password: String, confirmPassword: String): String? {
        return when {
            confirmPassword.isEmpty() -> "Konfirmasi password wajib diisi"
            confirmPassword != password -> "Konfirmasi password tidak cocok"
            else -> null
        }
    }

    fun validateHewanName(nama: String): String? {
        val trimmed = nama.trim()
        return when {
            trimmed.isEmpty() -> "Nama hewan wajib diisi"
            trimmed.length < 2 -> "Nama hewan minimal 2 karakter"
            else -> null
        }
    }

    fun validateHewanJenis(jenis: String): String? {
        val trimmed = jenis.trim()
        return when {
            trimmed.isEmpty() -> "Jenis hewan wajib diisi"
            else -> null
        }
    }

    fun validateHewanHarga(hargaInput: String): String? {
        val trimmed = hargaInput.trim()
        if (trimmed.isEmpty()) return "Harga wajib diisi"
        val parsed = trimmed.toLongOrNull() ?: return "Harga harus berupa angka bulat"
        return when {
            parsed <= 0L -> "Harga harus lebih dari 0"
            parsed > Int.MAX_VALUE.toLong() -> "Harga melebihi batas maksimum"
            else -> null
        }
    }

    fun validateOptionalBirthDate(tanggalLahir: String): String? {
        val trimmed = tanggalLahir.trim()
        if (trimmed.isEmpty()) return null
        if (!DATE_REGEX.matches(trimmed)) {
            return "Gunakan format YYYY-MM-DD"
        }
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                isLenient = false
            }
            sdf.parse(trimmed)
            val todayIso = sdf.format(Date())
            if (trimmed > todayIso) {
                "Tanggal lahir tidak boleh di masa depan"
            } else {
                null
            }
        } catch (_: Exception) {
            "Tanggal lahir tidak valid"
        }
    }
}
