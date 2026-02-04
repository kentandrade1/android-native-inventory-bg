package com.example.inventoryapp.data.repository

import com.example.inventoryapp.data.network.ApiClient
import com.example.inventoryapp.data.network.LotDto
import com.example.inventoryapp.data.network.LotsApi
import com.example.inventoryapp.data.network.PageMetaDto

data class LotsPage(
    val items: List<LotDto>,
    val meta: PageMetaDto
)

data class LotListQuery(
    val page: Int = 1,
    val limit: Int = 20,
    val productId: String? = null,
    val supplierId: String? = null,
    val search: String? = null,
    val inStock: Boolean? = null,
    val sortBy: String? = "createdAt",
    val sortDir: String? = "desc",
)

class LotsRepository {

    private val api: LotsApi = ApiClient.lotsApi 

    suspend fun listLots(query: LotListQuery): Result<LotsPage> {
        return try {
            val res = api.listLots(
                page = query.page,
                limit = query.limit,
                productId = query.productId,
                supplierId = query.supplierId,
                search = query.search,
                inStock = query.inStock,
                sortBy = query.sortBy,
                sortDir = query.sortDir
            )

            if (!res.success) {
                return Result.failure(Exception(res.message ?: "Error listando lotes"))
            }

            val items = res.data ?: emptyList()
            val meta = res.meta ?: PageMetaDto(page = query.page, limit = query.limit)

            Result.success(LotsPage(items = items, meta = meta))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
