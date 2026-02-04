package com.example.inventoryapp.data.auth.network

import com.example.inventoryapp.data.auth.LoginData
import com.example.inventoryapp.data.auth.LoginRequest
import com.example.inventoryapp.data.network.ApiResponse
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {
    @POST("api/auth/login")
    suspend fun login(@Body body: LoginRequest): ApiResponse<LoginData>
}
