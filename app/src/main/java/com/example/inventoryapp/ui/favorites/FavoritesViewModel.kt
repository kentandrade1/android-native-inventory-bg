package com.example.inventoryapp.ui.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.inventoryapp.data.network.FavoriteDto
import com.example.inventoryapp.data.repository.FavoritesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class FavoritesUiState(
    val loading: Boolean = false,
    val error: String? = null,
    val favorites: List<FavoriteDto> = emptyList(),
    val removingLotIds: Set<String> = emptySet() // ✅ ahora guardamos lotIds, no favIds
)

class FavoritesViewModel(
    private val repo: FavoritesRepository
) : ViewModel() {

    private val _state = MutableStateFlow(FavoritesUiState())
    val state: StateFlow<FavoritesUiState> = _state

    fun load() {
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, error = null)

            val res = repo.listFavorites()
            _state.value = if (res.isSuccess) {
                _state.value.copy(
                    loading = false,
                    favorites = res.getOrNull() ?: emptyList()
                )
            } else {
                _state.value.copy(
                    loading = false,
                    error = res.exceptionOrNull()?.message ?: "Error cargando favoritos"
                )
            }
        }
    }

    fun removeFavoriteByLotId(productSupplierLotId: String) {
        viewModelScope.launch {
            val st = _state.value
            if (st.removingLotIds.contains(productSupplierLotId)) return@launch

            _state.value = st.copy(
                error = null,
                removingLotIds = st.removingLotIds + productSupplierLotId
            )

            val res = repo.deleteFavoriteByLotId(productSupplierLotId)

            _state.value = _state.value.copy(
                removingLotIds = _state.value.removingLotIds - productSupplierLotId
            )

            if (res.isFailure) {
                _state.value = _state.value.copy(
                    error = res.exceptionOrNull()?.message ?: "Error eliminando favorito"
                )
                return@launch
            }

            load()
        }
    }
}
