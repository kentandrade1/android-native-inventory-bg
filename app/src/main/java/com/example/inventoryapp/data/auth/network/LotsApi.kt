package com.example.inventoryapp.data.network

import retrofit2.http.GET
import retrofit2.http.Query

interface LotsApi {

    @GET("api/lots")
    suspend fun listLots(
        @Query("page") page: Int,
        @Query("limit") limit: Int,
        @Query("productId") productId: String? = null,
        @Query("supplierId") supplierId: String? = null,
        @Query("search") search: String? = null,
        @Query("inStock") inStock: Boolean? = null,
        @Query("sortBy") sortBy: String? = null,
        @Query("sortDir") sortDir: String? = null,
    ): ApiResponse<List<LotDto>>
}
