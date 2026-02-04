package com.example.inventoryapp.ui.products

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.inventoryapp.data.network.FavoriteDto
import com.example.inventoryapp.data.network.LotDto
import com.example.inventoryapp.data.network.PageMetaDto
import com.example.inventoryapp.data.repository.FavoritesRepository
import com.example.inventoryapp.data.repository.LotListQuery
import com.example.inventoryapp.data.repository.LotsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class ProductsUiState(
    val loading: Boolean = false,
    val error: String? = null,

    val lots: List<LotDto> = emptyList(),
    val meta: PageMetaDto = PageMetaDto(),

    // ✅ filtros (tal cual tu pantalla)
    val search: String = "",
    val inStockOnly: Boolean = false, // Switch: true => inStock=true, false => inStock=null
    val sortBy: String = "createdAt",
    val sortDir: String = "desc",
    val limit: Int = 20,
    val page: Int = 1,

    // fav: lotId -> favoriteId
    val favoritesMap: Map<String, String> = emptyMap(),
    val togglingFavIds: Set<String> = emptySet(),
)

class ProductsViewModel(
    private val lotsRepo: LotsRepository,
    private val favRepo: FavoritesRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ProductsUiState())
    val state: StateFlow<ProductsUiState> = _state

    /**
     * ✅ Carga lotes usando filtros actuales
     * - Si pasas page explícito, lo usa.
     * - Si resetPage=true fuerza página 1.
     */
    fun load(page: Int? = null, resetPage: Boolean = false) {
        viewModelScope.launch {
            val st0 = _state.value

            val nextPage = when {
                resetPage -> 1
                page != null -> page
                else -> st0.page
            }

            _state.value = st0.copy(loading = true, error = null, page = nextPage)

            // ✅ inStockOnly => query.inStock = true / null
            val inStockParam: Boolean? = if (_state.value.inStockOnly) true else null

            val lotsRes = lotsRepo.listLots(
                LotListQuery(
                    page = nextPage,
                    limit = _state.value.limit,
                    search = _state.value.search.takeIf { it.isNotBlank() },
                    inStock = inStockParam,
                    sortBy = _state.value.sortBy,
                    sortDir = _state.value.sortDir
                )
            )

            if (lotsRes.isFailure) {
                _state.value = _state.value.copy(
                    loading = false,
                    error = lotsRes.exceptionOrNull()?.message ?: "Error listando lotes"
                )
                return@launch
            }

            val pageRes = lotsRes.getOrNull()!!

            // ✅ favoritos (para pintar corazones)
            val favRes: Result<List<FavoriteDto>> = favRepo.listFavorites()
            val favs: List<FavoriteDto> = favRes.getOrElse { emptyList() }

            // OJO: tu backend usa productSupplierLotId como referencia al lotId
            val map: Map<String, String> = favs.associate { it.productSupplierLotId to it.id }

            _state.value = _state.value.copy(
                loading = false,
                lots = pageRes.items,
                meta = pageRes.meta,
                favoritesMap = map
            )
        }
    }

    fun setSearch(v: String) {
        _state.value = _state.value.copy(search = v, page = 1)
    }

    fun setInStockOnly(v: Boolean) {
        _state.value = _state.value.copy(inStockOnly = v, page = 1)
    }

    fun setSort(sortBy: String, sortDir: String) {
        _state.value = _state.value.copy(sortBy = sortBy, sortDir = sortDir, page = 1)
    }

    fun setLimit(limit: Int) {
        _state.value = _state.value.copy(limit = limit, page = 1)
    }

    fun applyFilters() {
        load(resetPage = true)
    }

    fun nextPage() {
        val st = _state.value
        if (!st.meta.hasNext) return
        val next = st.page + 1
        _state.value = st.copy(page = next)
        load(page = next)
    }

    fun prevPage() {
        val st = _state.value
        if (!st.meta.hasPrev || st.page <= 1) return
        val prev = st.page - 1
        _state.value = st.copy(page = prev)
        load(page = prev)
    }

    fun toggleFavorite(lotId: String) {
        viewModelScope.launch {
            val st = _state.value
            if (st.togglingFavIds.contains(lotId)) return@launch

            _state.value = st.copy(togglingFavIds = st.togglingFavIds + lotId, error = null)

            val currentFavId = st.favoritesMap[lotId]
            val result = if (currentFavId == null) {
                // add: backend espera productSupplierLotId = lotId
                favRepo.addFavorite(lotId).map { }
            } else {
                // delete por FAVORITE ID
                favRepo.deleteFavoriteByLotId(currentFavId)
            }

            if (result.isFailure) {
                _state.value = _state.value.copy(
                    togglingFavIds = _state.value.togglingFavIds - lotId,
                    error = result.exceptionOrNull()?.message ?: "Error favoritos"
                )
                return@launch
            }

            // refrescar fav map
            val favRes: Result<List<FavoriteDto>> = favRepo.listFavorites()
            val favs: List<FavoriteDto> = favRes.getOrElse { emptyList() }
            val map: Map<String, String> = favs.associate { it.productSupplierLotId to it.id }

            _state.value = _state.value.copy(
                togglingFavIds = _state.value.togglingFavIds - lotId,
                favoritesMap = map
            )
        }
    }
}
