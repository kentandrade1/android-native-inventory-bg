package com.example.inventoryapp.ui.purchases

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.inventoryapp.data.network.CreatePurchaseItem
import com.example.inventoryapp.data.network.PageMetaDto
import com.example.inventoryapp.data.network.PurchaseDto
import com.example.inventoryapp.data.repository.PurchaseListQuery
import com.example.inventoryapp.data.repository.PurchasesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class PurchasesUiState(
    val loading: Boolean = false,
    val creating: Boolean = false,
    val error: String? = null,

    val purchases: List<PurchaseDto> = emptyList(),
    val meta: PageMetaDto = PageMetaDto(),

    // filtros básicos
    val status: String? = null,
    val sortBy: String = "createdAt",
    val sortDir: String = "desc",
    val limit: Int = 20,
    val page: Int = 1,

    // feedback de creación
    val lastCreatedId: String? = null
)

class PurchasesViewModel(
    private val repo: PurchasesRepository
) : ViewModel() {

    private val _state = MutableStateFlow(PurchasesUiState())
    val state: StateFlow<PurchasesUiState> = _state

    fun load(resetPage: Boolean = false) {
        viewModelScope.launch {
            val st0 = _state.value
            val page = if (resetPage) 1 else st0.page
            _state.value = st0.copy(loading = true, error = null, page = page)

            val res = repo.listPurchases(
                PurchaseListQuery(
                    page = page,
                    limit = st0.limit,
                    status = st0.status,
                    sortBy = st0.sortBy,
                    sortDir = st0.sortDir
                )
            )

            if (res.isFailure) {
                _state.value = _state.value.copy(
                    loading = false,
                    error = res.exceptionOrNull()?.message ?: "Error listando compras"
                )
                return@launch
            }

            val pageRes = res.getOrNull()!!
            _state.value = _state.value.copy(
                loading = false,
                purchases = pageRes.items,
                meta = pageRes.meta
            )
        }
    }

    fun setLimit(limit: Int) {
        _state.value = _state.value.copy(limit = limit, page = 1)
    }

    fun setSort(sortBy: String, sortDir: String) {
        _state.value = _state.value.copy(sortBy = sortBy, sortDir = sortDir, page = 1)
    }

    fun setStatus(status: String?) {
        _state.value = _state.value.copy(status = status, page = 1)
    }

    fun applyFilters() = load(resetPage = true)

    fun nextPage() {
        val st = _state.value
        if (!st.meta.hasNext) return
        _state.value = st.copy(page = st.page + 1)
        load()
    }

    fun prevPage() {
        val st = _state.value
        if (!st.meta.hasPrev || st.page <= 1) return
        _state.value = st.copy(page = st.page - 1)
        load()
    }

    fun createPurchase(items: List<CreatePurchaseItem>, onSuccess: (() -> Unit)? = null) {
        viewModelScope.launch {
            val st0 = _state.value
            _state.value = st0.copy(creating = true, error = null, lastCreatedId = null)

            val res = repo.createPurchaseFromCart(items)

            if (res.isFailure) {
                _state.value = _state.value.copy(
                    creating = false,
                    error = res.exceptionOrNull()?.message ?: "Error creando compra"
                )
                return@launch
            }

            val created = res.getOrNull()!!
            _state.value = _state.value.copy(
                creating = false,
                lastCreatedId = created.id
            )

            // refrescar lista
            load(resetPage = true)
            onSuccess?.invoke()
        }
    }
}
