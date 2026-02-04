package com.example.inventoryapp.data.network

data class FavoriteDto(
    val id: String,
    val productSupplierLotId: String,
    val createdAt: String? = null,

    // ✅ vienen en el GET /api/favorites según tu JSON:
    val product: FavoriteProductDto? = null,
    val supplier: FavoriteSupplierDto? = null,
    val price: Double? = null,
    val stock: Int? = null,
    val lotNumber: String? = null,
    val lotCreatedAt: String? = null,
)

data class FavoriteProductDto(
    val id: String? = null,
    val name: String? = null,
    val description: String? = null
)

data class FavoriteSupplierDto(
    val id: String? = null,
    val name: String? = null
)
