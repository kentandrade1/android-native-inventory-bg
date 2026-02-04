package com.example.inventoryapp.data.auth

import com.example.inventoryapp.data.local.TokenStore
import com.example.inventoryapp.data.network.ApiClient

class AuthRepository(
    private val tokenStore: TokenStore
) {
    private val api = ApiClient.authApi

    suspend fun restoreSession(): Boolean {
        val token = tokenStore.getToken()
        ApiClient.setToken(token)
        return !token.isNullOrBlank()
    }

    suspend fun login(email: String, password: String): Result<Unit> {
        return try {
            val res = api.login(LoginRequest(email, password))

            if (!res.success) {
                return Result.failure(Exception(res.message ?: "Login falló"))
            }

            val token = res.data?.token
            if (token.isNullOrBlank()) {
                return Result.failure(Exception("Login OK pero no vino token"))
            }

            tokenStore.saveToken(token)
            ApiClient.setToken(token)

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ✅ AGREGA ESTO
    suspend fun logout() {
        tokenStore.clearToken()      // o saveToken("") según tu TokenStore
        ApiClient.setToken(null)
    }
}
