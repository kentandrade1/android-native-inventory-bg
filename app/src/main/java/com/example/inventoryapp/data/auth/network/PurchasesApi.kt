package com.example.inventoryapp.data.network

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface PurchasesApi {

    @GET("api/purchases")
    suspend fun listPurchases(
        @Query("page") page: Int,
        @Query("limit") limit: Int,
        @Query("status") status: String? = null,
        @Query("fromDate") fromDate: String? = null,   // "YYYY-MM-DD" si tu backend usa eso
        @Query("untilDate") untilDate: String? = null, // "YYYY-MM-DD"
        @Query("userId") userId: String? = null,
        @Query("sortBy") sortBy: String? = null,       // ej: "createdAt"
        @Query("sortDir") sortDir: String? = null      // "asc" | "desc"
    ): ApiResponse<List<PurchaseDto>>

    @POST("api/purchases")
    suspend fun createPurchase(
        @Body body: CreatePurchaseRequest
    ): ApiResponse<PurchaseCreatedDto>
}
