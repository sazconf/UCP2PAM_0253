// [DOMAIN-MODEL] Clean Kotlin models for Livestock (Hewan, HewanInput, HewanStatus) used by ViewModels & UI.
// KEYWORDS: domain, model, hewan, status, livestock
package com.example.ternakku.domain.model

enum class HewanStatus(val apiValue: String, val displayLabel: String) {
    TERSEDIA("tersedia", "Tersedia"),
    TERJUAL("terjual", "Terjual");

    companion object {
        fun fromApiValue(value: String?): HewanStatus {
            return entries.firstOrNull { it.apiValue.equals(value?.trim(), ignoreCase = true) }
                ?: TERSEDIA
        }
    }
}

data class Hewan(
    val id: Int,
    val nama: String,
    val jenis: String,
    val tanggalLahir: String?,
    val harga: Int,
    val status: HewanStatus,
    val createdAt: String? = null,
    val updatedAt: String? = null
)

data class HewanInput(
    val nama: String,
    val jenis: String,
    val tanggalLahir: String?,
    val harga: Int,
    val status: HewanStatus
)
