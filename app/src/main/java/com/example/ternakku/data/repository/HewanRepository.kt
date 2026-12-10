// [REPOSITORY] Single source of truth for Livestock (Hewan) CRUD; hides Retrofit & token checks from ViewModels.
// KEYWORDS: repository, hewan, crud, retrofit, dispatchers-io, todomain
package com.example.ternakku.data.repository

import com.example.ternakku.data.local.SessionStorage
import com.example.ternakku.data.remote.ApiErrorParser
import com.example.ternakku.data.remote.api.HewanApiService
import com.example.ternakku.data.remote.dto.HewanRequest
import com.example.ternakku.domain.model.Hewan
import com.example.ternakku.domain.model.HewanInput
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

interface HewanRepository {
    suspend fun getAllHewan(): AppResult<List<Hewan>>
    suspend fun getHewanById(id: Int): AppResult<Hewan>
    suspend fun createHewan(input: HewanInput): AppResult<Hewan>
    suspend fun updateHewan(id: Int, input: HewanInput): AppResult<Hewan>
    suspend fun deleteHewan(id: Int): AppResult<String>
}

class HewanRepositoryImpl(
    private val hewanApiService: HewanApiService,
    private val sessionStorage: SessionStorage
) : HewanRepository {

    override suspend fun getAllHewan(): AppResult<List<Hewan>> =
        executeProtected {
            val response = hewanApiService.getAllHewan()
            if (response.isSuccessful) {
                val items = response.body()?.data.orEmpty().map { it.toDomain() }
                AppResult.Success(items)
            } else {
                ApiErrorParser.parseResponseError(response)
            }
        }

    override suspend fun getHewanById(id: Int): AppResult<Hewan> =
        executeProtected {
            val response = hewanApiService.getHewanById(id)
            if (response.isSuccessful) {
                val item = response.body()?.data?.toDomain()
                if (item != null) {
                    AppResult.Success(item)
                } else {
                    AppResult.Error("Data hewan tidak ditemukan.")
                }
            } else {
                ApiErrorParser.parseResponseError(response)
            }
        }

    override suspend fun createHewan(input: HewanInput): AppResult<Hewan> =
        executeProtected {
            val response = hewanApiService.createHewan(HewanRequest.fromInput(input))
            if (response.isSuccessful) {
                val created = response.body()?.data?.toDomain()
                if (created != null) {
                    AppResult.Success(created)
                } else {
                    AppResult.Error("Gagal membaca data hewan yang baru ditambahkan.")
                }
            } else {
                ApiErrorParser.parseResponseError(response)
            }
        }

    override suspend fun updateHewan(id: Int, input: HewanInput): AppResult<Hewan> =
        executeProtected {
            val response = hewanApiService.updateHewan(id, HewanRequest.fromInput(input))
            if (response.isSuccessful) {
                val updated = response.body()?.data?.toDomain()
                if (updated != null) {
                    AppResult.Success(updated)
                } else {
                    AppResult.Error("Gagal membaca data hewan hasil pembaruan.")
                }
            } else {
                ApiErrorParser.parseResponseError(response)
            }
        }

    override suspend fun deleteHewan(id: Int): AppResult<String> =
        executeProtected {
            val response = hewanApiService.deleteHewan(id)
            if (response.isSuccessful) {
                val msg = response.body()?.message ?: "Data hewan berhasil dihapus"
                AppResult.Success(msg)
            } else {
                ApiErrorParser.parseResponseError(response)
            }
        }

    private suspend fun <T> executeProtected(block: suspend () -> AppResult<T>): AppResult<T> =
        withContext(Dispatchers.IO) {
            if (sessionStorage.getValidToken().isNullOrBlank()) {
                sessionStorage.expireSession(SessionStorage.DEFAULT_EXPIRED_MESSAGE)
                return@withContext AppResult.Error(
                    message = SessionStorage.DEFAULT_EXPIRED_MESSAGE,
                    isUnauthorized = true
                )
            }
            try {
                block()
            } catch (e: Exception) {
                ApiErrorParser.parseThrowable(e)
            }
        }
}
