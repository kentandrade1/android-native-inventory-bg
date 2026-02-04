package com.example.inventoryapp.data.auth

data class LoginRequest(
    val email: String,
    val password: String
)

data class LoginData(
    val token: String,
    val user: LoginUser? = null
)

data class LoginUser(
    val id: String? = null,
    val email: String? = null,
    val roles: List<String>? = null
)
