// [DTO] Data Transfer Objects matching the JSON fields of /hewan endpoints and mapping to Domain models.
// KEYWORDS: dto, gson, json, serializedname, hewan, todomain
package com.example.ternakku.data.remote.dto

import com.example.ternakku.domain.model.Hewan
import com.example.ternakku.domain.model.HewanInput
import com.example.ternakku.domain.model.HewanStatus
import com.google.gson.annotations.SerializedName

data class HewanDto(
    @SerializedName("id") val id: Int?,
    @SerializedName("nama") val nama: String?,
    @SerializedName("jenis") val jenis: String?,
    @SerializedName("tanggal_lahir") val tanggalLahir: String?,
    @SerializedName("harga") val harga: Int?,
    @SerializedName("status") val status: String?,
    @SerializedName("createdAt") val createdAt: String? = null,
    @SerializedName("updatedAt") val updatedAt: String? = null
) {
    fun toDomain(): Hewan = Hewan(
        id = id ?: 0,
        nama = nama.orEmpty(),
        jenis = jenis.orEmpty(),
        tanggalLahir = tanggalLahir?.takeIf { it.isNotBlank() },
        harga = harga ?: 0,
        status = HewanStatus.fromApiValue(status),
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

data class HewanRequest(
    @SerializedName("nama") val nama: String,
    @SerializedName("jenis") val jenis: String,
    @SerializedName("tanggal_lahir") val tanggalLahir: String?,
    @SerializedName("harga") val harga: Int,
    @SerializedName("status") val status: String
) {
    companion object {
        fun fromInput(input: HewanInput): HewanRequest = HewanRequest(
            nama = input.nama.trim(),
            jenis = input.jenis.trim(),
            tanggalLahir = input.tanggalLahir?.trim()?.takeIf { it.isNotEmpty() },
            harga = input.harga,
            status = input.status.apiValue
        )
    }
}

data class HewanListResponse(
    @SerializedName("success") val success: Boolean?,
    @SerializedName("message") val message: String?,
    @SerializedName("data") val data: List<HewanDto>?
)

data class HewanDetailResponse(
    @SerializedName("success") val success: Boolean?,
    @SerializedName("message") val message: String?,
    @SerializedName("data") val data: HewanDto?
)

data class DeleteHewanResponse(
    @SerializedName("success") val success: Boolean?,
    @SerializedName("message") val message: String?
)
