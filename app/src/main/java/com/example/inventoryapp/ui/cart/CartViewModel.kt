package com.example.inventoryapp.ui.cart

import androidx.lifecycle.ViewModel
import com.example.inventoryapp.data.local.TokenStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlin.math.max


data class CartState(
    val items: List<CartItem> = emptyList()
) {
    val totalCount: Int get() = items.sumOf { it.qty }
    val totalPrice: Double get() = items.sumOf { it.price * it.qty }
}

class CartViewModel(
    private val tokenStore: TokenStore
) : ViewModel() {

    private val _state = MutableStateFlow(CartState())
    val state: StateFlow<CartState> = _state

    fun addItem(id: String, name: String, price: Double, qty: Int = 1) {
        val addQty = max(1, qty)

        val current = _state.value.items.toMutableList()
        val idx = current.indexOfFirst { it.id == id }

        if (idx >= 0) {
            val old = current[idx]
            current[idx] = old.copy(qty = old.qty + addQty)
        } else {
            current.add(CartItem(id = id, name = name, price = price, qty = addQty))
        }

        _state.value = CartState(items = current)
    }

    fun decItem(id: String) {
        val current = _state.value.items.toMutableList()
        val idx = current.indexOfFirst { it.id == id }
        if (idx < 0) return

        val old = current[idx]
        val newQty = old.qty - 1
        if (newQty <= 0) current.removeAt(idx)
        else current[idx] = old.copy(qty = newQty)

        _state.value = CartState(items = current)
    }

    fun clear() {
        _state.value = CartState()
    }
}
