package com.example.inventoryapp.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "inventory_store")

class TokenStore(private val context: Context) {

    companion object {
        private val KEY_TOKEN = stringPreferencesKey("auth_token")
        private val KEY_CART = stringPreferencesKey("cart_json")
    }

    // ===== TOKEN =====
    val tokenFlow: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[KEY_TOKEN]
    }

    suspend fun getToken(): String? {
        return context.dataStore.data.map { it[KEY_TOKEN] }.first()
    }

    suspend fun saveToken(token: String) {
        context.dataStore.edit { prefs ->
            prefs[KEY_TOKEN] = token
        }
    }

    suspend fun clearToken() {
        context.dataStore.edit { prefs ->
            prefs.remove(KEY_TOKEN)
        }
    }

    // ===== CARRITO (JSON) =====
    val cartJsonFlow: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[KEY_CART]
    }

    suspend fun saveCartJson(json: String) {
        context.dataStore.edit { prefs ->
            prefs[KEY_CART] = json
        }
    }

    suspend fun clearCart() {
        context.dataStore.edit { prefs ->
            prefs.remove(KEY_CART)
        }
    }
}
