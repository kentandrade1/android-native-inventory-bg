package com.example.inventoryapp.data.network

import com.example.inventoryapp.data.auth.network.AuthApi
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.atomic.AtomicReference

object ApiClient {

    private const val BASE_URL = "http://192.168.100.67:5242/"

    private val tokenRef = AtomicReference<String?>(null)

    fun setToken(token: String?) {
        tokenRef.set(token)
    }

    private val logger = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    // ✅ visible para inline
    @PublishedApi
    internal val okHttp: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(logger)
            .addInterceptor(AuthInterceptor(tokenRef))
            .build()
    }

    // ✅ visible para inline
    @PublishedApi
    internal val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttp)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    // ✅ forma limpia
    inline fun <reified T> create(): T = retrofit.create(T::class.java)

    // ✅ instancias listas

    val authApi: AuthApi by lazy { create<AuthApi>() }
    val lotsApi: LotsApi by lazy { create<LotsApi>() }
    val favoritesApi: FavoritesApi by lazy { create<FavoritesApi>() }
    val purchasesApi: PurchasesApi by lazy { create<PurchasesApi>() }

}
