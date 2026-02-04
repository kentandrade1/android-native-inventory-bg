package com.example.inventoryapp.data.network

data class PurchaseDto(
    val id: String,
    val status: String? = null,
    val total: Double? = null,
    val itemsCount: Int? = null,
    val createdAt: String? = null
)

// Request POST /api/purchases
data class CreatePurchaseRequest(
    val items: List<CreatePurchaseItem>
)

data class CreatePurchaseItem(
    val productSupplierLotId: String,
    val quantity: Int
)

// Respuesta típica al crear compra (ajusta si tu backend devuelve otra cosa)
data class PurchaseCreatedDto(
    val id: String,
    val status: String? = null,
    val total: Double? = null,
    val itemsCount: Int? = null,
    val createdAt: String? = null
)
