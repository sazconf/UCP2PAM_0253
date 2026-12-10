// [RETROFIT-API] Defines protected CRUD HTTP endpoints for Livestock (GET, POST, PUT, DELETE).
// KEYWORDS: retrofit, api, endpoint, crud, hewan, get, post, put, delete
package com.example.ternakku.data.remote.api

import com.example.ternakku.data.remote.dto.DeleteHewanResponse
import com.example.ternakku.data.remote.dto.HewanDetailResponse
import com.example.ternakku.data.remote.dto.HewanListResponse
import com.example.ternakku.data.remote.dto.HewanRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface HewanApiService {
    @GET("hewan")
    suspend fun getAllHewan(): Response<HewanListResponse>

    @GET("hewan/{id}")
    suspend fun getHewanById(@Path("id") id: Int): Response<HewanDetailResponse>

    @POST("hewan")
    suspend fun createHewan(@Body request: HewanRequest): Response<HewanDetailResponse>

    @PUT("hewan/{id}")
    suspend fun updateHewan(
        @Path("id") id: Int,
        @Body request: HewanRequest
    ): Response<HewanDetailResponse>

    @DELETE("hewan/{id}")
    suspend fun deleteHewan(@Path("id") id: Int): Response<DeleteHewanResponse>
}
