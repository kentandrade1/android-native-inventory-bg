package com.example.inventoryapp.data.network

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path



interface FavoritesApi {

    @GET("api/favorites")
    suspend fun listFavorites(): ApiResponse<List<FavoriteDto>>

    @POST("api/favorites")
    suspend fun addFavorite(@Body body: AddFavoriteRequest): ApiResponse<FavoriteDto>

    @DELETE("api/favorites/{productSupplierLotId}")
    suspend fun deleteByLotId(@Path("productSupplierLotId") productSupplierLotId: String): ApiResponse<Unit>
}
