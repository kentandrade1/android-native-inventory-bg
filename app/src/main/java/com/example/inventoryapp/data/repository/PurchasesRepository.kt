package com.example.inventoryapp.data.repository

import com.example.inventoryapp.data.network.*
import com.example.inventoryapp.data.network.ApiClient

data class PurchasesPage(
    val items: List<PurchaseDto>,
    val meta: PageMetaDto
)

data class PurchaseListQuery(
    val page: Int = 1,
    val limit: Int = 20,
    val status: String? = null,
    val fromDate: String? = null,
    val untilDate: String? = null,
    val userId: String? = null,
    val sortBy: String? = "createdAt",
    val sortDir: String? = "desc",
)

class PurchasesRepository {

    private val api: PurchasesApi = ApiClient.purchasesApi

    suspend fun listPurchases(query: PurchaseListQuery): Result<PurchasesPage> {
        return try {
            val res = api.listPurchases(
                page = query.page,
                limit = query.limit,
                status = query.status,
                fromDate = query.fromDate,
                untilDate = query.untilDate,
                userId = query.userId,
                sortBy = query.sortBy,
                sortDir = query.sortDir
            )

            if (!res.success) {
                return Result.failure(Exception(res.message ?: "Error listando compras"))
            }

            val items = res.data ?: emptyList()
            val meta = res.meta ?: PageMetaDto(page = query.page, limit = query.limit)

            Result.success(PurchasesPage(items = items, meta = meta))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createPurchaseFromCart(items: List<CreatePurchaseItem>): Result<PurchaseCreatedDto> {
        return try {
            if (items.isEmpty()) {
                return Result.failure(Exception("El carrito está vacío"))
            }

            val res = api.createPurchase(CreatePurchaseRequest(items = items))

            if (!res.success) {
                return Result.failure(Exception(res.message ?: "Error creando compra"))
            }

            val created = res.data
                ?: return Result.failure(Exception("Compra creada pero respuesta sin data"))

            Result.success(created)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
