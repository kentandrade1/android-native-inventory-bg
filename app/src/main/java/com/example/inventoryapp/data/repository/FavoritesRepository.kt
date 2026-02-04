package com.example.inventoryapp.data.repository

import com.example.inventoryapp.data.network.AddFavoriteRequest
import com.example.inventoryapp.data.network.ApiClient
import com.example.inventoryapp.data.network.FavoriteDto

class FavoritesRepository {

    private val api = ApiClient.favoritesApi

    suspend fun listFavorites(): Result<List<FavoriteDto>> {
        return try {
            val res = api.listFavorites()
            if (!res.success) {
                Result.failure(Exception(res.message ?: "Error listando favoritos"))
            } else {
                Result.success(res.data ?: emptyList())
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addFavorite(lotId: String): Result<FavoriteDto> {
        return try {
            val res = api.addFavorite(AddFavoriteRequest(productSupplierLotId = lotId))
            if (!res.success || res.data == null) {
                Result.failure(Exception(res.message ?: "Error agregando favorito"))
            } else {
                Result.success(res.data)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteFavoriteByLotId(productSupplierLotId: String): Result<Unit> {
        return try {
            val res = api.deleteByLotId(productSupplierLotId)
            if (res.success) Result.success(Unit)
            else Result.failure(Exception(res.message ?: "Error eliminando favorito"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
