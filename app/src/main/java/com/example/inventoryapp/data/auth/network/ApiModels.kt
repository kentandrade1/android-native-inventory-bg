package com.example.inventoryapp.data.network

import com.google.gson.annotations.SerializedName


data class Meta(
    val page: Int? = null,
    val limit: Int? = null,
    val total: Int? = null,
    val totalPages: Int? = null,
    val hasNext: Boolean? = null,
    val hasPrev: Boolean? = null,
    val filters: Any? = null
)

// ===== LOTS =====
data class LotDto(
    val id: String,
    val productId: String? = null,
    val supplierId: String? = null,
    val lotNumber: String? = null,
    val price: Double? = null,
    val stock: Int? = null,
    val createdAt: String? = null,
    val product: ProductDto? = null,
    val supplier: SupplierDto? = null
)

data class ProductDto(
    val id: String,
    val name: String? = null,
    val description: String? = null
)

data class SupplierDto(
    val id: String,
    val name: String? = null
)


data class AddFavoriteRequest(
    val productSupplierLotId: String
)
