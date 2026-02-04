package com.example.inventoryapp.ui.products

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.inventoryapp.data.network.LotDto
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore


private val Magenta = Color(0xFFE91E63)
private val MagentaSoftBg = Color(0xFFFFF2F7)
private val CardBorder = Color(0xFFF8BBD0)

@Composable
fun ProductsScreen(
    vm: ProductsViewModel,
    onAddToCart: (String, String, Double, Int) -> Unit
) {
    val st by vm.state.collectAsState()

    // carga al entrar
    LaunchedEffect(Unit) { vm.load(page = 1) }

    // modal cantidad
    var qtyDialogLot by remember { mutableStateOf<LotDto?>(null) }
    var qtyText by remember { mutableStateOf("1") }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MagentaSoftBg
    ) {
        Column(Modifier.fillMaxSize()) {

            // ============ FILTROS ============
            FilterPanel(
                search = st.search,
                inStockOnly = st.inStockOnly,
                sortBy = st.sortBy,
                sortDir = st.sortDir,
                limit = st.limit,
                onSearchChange = vm::setSearch,
                onInStockChange = vm::setInStockOnly,
                onSortChange = vm::setSort,
                onLimitChange = vm::setLimit,
                onApply = vm::applyFilters,
                onRefresh = { vm.load(page = st.page) }
            )

            if (st.error != null) {
                Spacer(Modifier.height(6.dp))
                Text(
                    st.error!!,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            Spacer(Modifier.height(8.dp))

            if (st.loading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Magenta)
                }
                return@Column
            }

            if (st.lots.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No hay productos disponibles.", color = Color(0xFF444444))
                }
                return@Column
            }

            // ============ LISTA ============
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(st.lots, key = { it.id }) { lot ->
                    val isFav = st.favoritesMap.containsKey(lot.id)
                    val favLoading = st.togglingFavIds.contains(lot.id)

                    LotCardMagenta(
                        lot = lot,
                        isFavorite = isFav,
                        favLoading = favLoading,
                        onToggleFav = { vm.toggleFavorite(lot.id) },
                        onAdd = {
                            qtyDialogLot = lot
                            qtyText = "1"
                        }
                    )
                }

                item {
                    PaginationBar(
                        page = st.meta.page,
                        totalPages = st.meta.totalPages,
                        total = st.meta.total,
                        limit = st.meta.limit,
                        hasPrev = st.meta.hasPrev,
                        hasNext = st.meta.hasNext,
                        onPrev = vm::prevPage,
                        onNext = vm::nextPage
                    )
                }
            }
        }
    }

    // =========================
    // Modal cantidad
    // =========================
    qtyDialogLot?.let { lot ->
        val stock = lot.stock ?: 0
        val currentQty = qtyText.toIntOrNull() ?: 1
        val validQty = currentQty.coerceIn(1, maxOf(1, stock))

        AlertDialog(
            onDismissRequest = { qtyDialogLot = null },
            containerColor = Color.White,
            title = { Text("Cantidad a agregar", color = Magenta, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(lot.product?.name ?: "Producto", style = MaterialTheme.typography.titleMedium)

                    val desc = lot.product?.description
                    if (!desc.isNullOrBlank()) {
                        Text(desc, style = MaterialTheme.typography.bodySmall, color = Color(0xFF666666))
                    }

                    Text("Proveedor: ${lot.supplier?.name ?: "—"}", style = MaterialTheme.typography.bodySmall, color = Color(0xFF666666))
                    Text("Lote: ${lot.lotNumber ?: "—"}  •  Stock: $stock", style = MaterialTheme.typography.bodySmall, color = Color(0xFF666666))

                    OutlinedTextField(
                        value = qtyText,
                        onValueChange = { v -> qtyText = v.filter { it.isDigit() }.take(4) },
                        label = { Text("Cantidad") },
                        singleLine = true
                    )

                    if (stock <= 0) {
                        Text("Sin stock.", color = MaterialTheme.colorScheme.error)
                    } else if (currentQty != validQty) {
                        Text("Cantidad ajustada a $validQty por stock.", color = Color(0xFF666666))
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = stock > 0,
                    colors = ButtonDefaults.buttonColors(containerColor = Magenta),
                    onClick = {
                        val name = buildString {
                            append(lot.product?.name ?: "Producto")
                            lot.lotNumber?.let { append(" • Lote $it") }
                        }
                        val price = lot.price ?: 0.0
                        onAddToCart(lot.id, name, price, validQty)
                        qtyDialogLot = null
                    }
                ) { Text("Agregar", color = Color.White) }
            },
            dismissButton = {
                TextButton(onClick = { qtyDialogLot = null }) {
                    Text("Cancelar", color = Magenta)
                }
            }
        )
    }
}
@Composable
private fun FilterPanel(
    search: String,
    inStockOnly: Boolean,
    sortBy: String,
    sortDir: String,
    limit: Int,
    onSearchChange: (String) -> Unit,
    onInStockChange: (Boolean) -> Unit,
    onSortChange: (String, String) -> Unit,
    onLimitChange: (Int) -> Unit,
    onApply: () -> Unit,
    onRefresh: () -> Unit,
) {
    val shape = RoundedCornerShape(18.dp)

    // ✅ estado colapsable
    var expanded by remember { mutableStateOf(true) }

    // ✅ contador simple de filtros "activos"
    val activeCount = remember(search, inStockOnly, sortBy, sortDir, limit) {
        var c = 0
        if (search.isNotBlank()) c++
        if (inStockOnly) c++
        // sortBy/sortDir siempre vienen seteados en tu UI, pero igual lo dejamos por si cambias defaults
        if (sortBy != "createdAt" || sortDir != "desc") c++
        if (limit != 20) c++
        c
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(Modifier.fillMaxWidth()) {

            // =========================
            // ✅ Header clickeable
            // =========================
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "Filtros",
                        color = Magenta,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        if (activeCount == 0) "Sin filtros aplicados"
                        else "$activeCount filtro(s) activo(s)",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF666666)
                    )
                }

                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = if (expanded) "Colapsar" else "Expandir",
                    tint = Magenta
                )
            }

            // =========================
            // ✅ Contenido colapsable
            // =========================
            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn(animationSpec = tween(150)) + expandVertically(animationSpec = tween(180)),
                exit = fadeOut(animationSpec = tween(120)) + shrinkVertically(animationSpec = tween(160))
            ) {
                Column(
                    modifier = Modifier.padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {

                    OutlinedTextField(
                        value = search,
                        onValueChange = onSearchChange,
                        label = { Text("Buscar (producto / proveedor / lote)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Switch(
                                checked = inStockOnly,
                                onCheckedChange = onInStockChange,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = Magenta
                                )
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Solo con stock", color = Color(0xFF444444))
                        }

                        LimitDropdown(limit = limit, onLimitChange = onLimitChange)
                    }

                    SortDropdown(
                        sortBy = sortBy,
                        sortDir = sortDir,
                        onSortChange = onSortChange
                    )

                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            modifier = Modifier.weight(1f).height(44.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Magenta),
                            onClick = onApply
                        ) {
                            Text("Aplicar", color = Color.White)
                        }

                        OutlinedButton(
                            modifier = Modifier.weight(1f).height(44.dp),
                            onClick = onRefresh
                        ) {
                            Text("Refrescar", color = Magenta)
                        }
                    }
                }
            }
        }
    }
}
@Composable
private fun LimitDropdown(limit: Int, onLimitChange: (Int) -> Unit) {
    var open by remember { mutableStateOf(false) }
    val options = listOf(10, 20, 30, 50)

    Box {
        OutlinedButton(onClick = { open = true }) {
            Text("Limit: $limit", color = Magenta)
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            options.forEach { v ->
                DropdownMenuItem(
                    text = { Text("$v") },
                    onClick = { open = false; onLimitChange(v) }
                )
            }
        }
    }
}

@Composable
private fun SortDropdown(sortBy: String, sortDir: String, onSortChange: (String, String) -> Unit) {
    var open by remember { mutableStateOf(false) }

    val label = when (sortBy) {
        "price" -> "Precio"
        "stock" -> "Stock"
        else -> "Fecha"
    } + " (${sortDir.uppercase()})"

    Box(Modifier.fillMaxWidth()) {
        OutlinedButton(onClick = { open = true }, modifier = Modifier.fillMaxWidth()) {
            Text("Orden: $label", color = Magenta)
        }

        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            DropdownMenuItem(text = { Text("Fecha (DESC)") }, onClick = { open = false; onSortChange("createdAt", "desc") })
            DropdownMenuItem(text = { Text("Fecha (ASC)") }, onClick = { open = false; onSortChange("createdAt", "asc") })
            DropdownMenuItem(text = { Text("Precio (DESC)") }, onClick = { open = false; onSortChange("price", "desc") })
            DropdownMenuItem(text = { Text("Precio (ASC)") }, onClick = { open = false; onSortChange("price", "asc") })
            DropdownMenuItem(text = { Text("Stock (DESC)") }, onClick = { open = false; onSortChange("stock", "desc") })
            DropdownMenuItem(text = { Text("Stock (ASC)") }, onClick = { open = false; onSortChange("stock", "asc") })
        }
    }
}

@Composable
private fun PaginationBar(
    page: Int,
    totalPages: Int,
    total: Int,
    limit: Int,
    hasPrev: Boolean,
    hasNext: Boolean,
    onPrev: () -> Unit,
    onNext: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp, bottom = 14.dp)
            .border(1.dp, CardBorder, RoundedCornerShape(16.dp)),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Página $page de $totalPages • Total: $total • Limit: $limit", color = Color(0xFF444444))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                OutlinedButton(onClick = onPrev, enabled = hasPrev) { Text("◀ Anterior", color = Magenta) }
                Button(onClick = onNext, enabled = hasNext, colors = ButtonDefaults.buttonColors(containerColor = Magenta)) {
                    Text("Siguiente ▶", color = Color.White)
                }
            }
        }
    }
}

@Composable
private fun LotCardMagenta(
    lot: LotDto,
    isFavorite: Boolean,
    favLoading: Boolean,
    onToggleFav: () -> Unit,
    onAdd: () -> Unit,
) {
    val shape = RoundedCornerShape(18.dp)
    val stock = lot.stock ?: 0
    val price = lot.price ?: 0.0

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, CardBorder, shape),
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {

            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        lot.product?.name ?: "Producto",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF222222)
                    )
                    Text(
                        "Proveedor: ${lot.supplier?.name ?: "—"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF666666)
                    )
                    Text(
                        "Lote: ${lot.lotNumber ?: "—"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF666666)
                    )
                }

                IconButton(onClick = onToggleFav, enabled = !favLoading) {
                    if (favLoading) {
                        CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(18.dp), color = Magenta)
                    } else {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Favorito",
                            tint = Magenta
                        )
                    }
                }
            }

            Divider(color = Color(0xFFEEEEEE))

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Precio: $price", color = Color(0xFF444444))
                Text(
                    "Stock: $stock",
                    color = if (stock > 0) Color(0xFF2E7D32) else MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Button(
                onClick = onAdd,
                enabled = stock > 0,
                modifier = Modifier.fillMaxWidth().height(44.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Magenta)
            ) {
                Text("Agregar al carrito", color = Color.White)
            }
        }
    }
}
