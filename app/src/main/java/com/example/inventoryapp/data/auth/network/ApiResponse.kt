package com.example.inventoryapp.data.network

data class ApiResponse<T>(
    val success: Boolean,
    val message: String? = null,
    val data: T? = null,
    val errors: Any? = null,
    val meta: PageMetaDto? = null
)

data class PageMetaDto(
    val page: Int = 1,
    val limit: Int = 20,
    val total: Int = 0,
    val totalPages: Int = 1,
    val hasNext: Boolean = false,
    val hasPrev: Boolean = false,
    val filters: Any? = null
)
