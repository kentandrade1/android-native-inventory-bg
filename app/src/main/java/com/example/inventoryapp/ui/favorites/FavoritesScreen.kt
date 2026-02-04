package com.example.inventoryapp.ui.favorites

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.inventoryapp.data.network.FavoriteDto

@Composable
fun FavoritesScreen(
    vm: FavoritesViewModel,
    onAddToCart: (String, String, Double, Int) -> Unit
) {
    val st by vm.state.collectAsState()

    LaunchedEffect(Unit) { vm.load() }

    var qtyDialogFav by remember { mutableStateOf<FavoriteDto?>(null) }
    var qtyText by remember { mutableStateOf("1") }

    Column(Modifier.fillMaxSize().padding(16.dp)) {

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Favoritos", style = MaterialTheme.typography.titleLarge)
            TextButton(onClick = vm::load) { Text("Refrescar") }
        }

        if (st.error != null) {
            Spacer(Modifier.height(8.dp))
            Text(st.error!!, color = MaterialTheme.colorScheme.error)
        }

        Spacer(Modifier.height(10.dp))

        if (st.loading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return
        }

        if (st.favorites.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No tienes favoritos.")
            }
            return
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 12.dp)
        ) {
            items(st.favorites, key = { it.productSupplierLotId }) { fav ->
                FavoriteCard(
                    fav = fav,
                    removing = st.removingLotIds.contains(fav.productSupplierLotId),
                    onRemove = { vm.removeFavoriteByLotId(fav.productSupplierLotId) }, // ✅ AQUI
                    onAdd = { qtyDialogFav = fav; qtyText = "1" }
                )
            }
        }
    }

    qtyDialogFav?.let { fav ->
        val stock = fav.stock ?: 0
        val currentQty = qtyText.toIntOrNull() ?: 1
        val validQty = currentQty.coerceIn(1, maxOf(1, stock))
        val price = fav.price ?: 0.0

        AlertDialog(
            onDismissRequest = { qtyDialogFav = null },
            title = { Text("Cantidad a agregar") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(fav.product?.name ?: "Producto", style = MaterialTheme.typography.titleMedium)

                    if (!fav.product?.description.isNullOrBlank()) {
                        Text(
                            fav.product?.description!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Text(
                        "Proveedor: ${fav.supplier?.name ?: "—"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        "Lote: ${fav.lotNumber ?: "—"}  •  Stock: $stock",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedTextField(
                        value = qtyText,
                        onValueChange = { v -> qtyText = v.filter { it.isDigit() }.take(4) },
                        label = { Text("Cantidad") },
                        singleLine = true,
                        supportingText = {
                            if (stock <= 0) Text("Sin stock.")
                            else if (currentQty != validQty) Text("Cantidad ajustada a $validQty por stock.")
                        }
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = stock > 0,
                    onClick = {
                        val name = buildString {
                            append(fav.product?.name ?: "Producto")
                            fav.lotNumber?.let { append(" • Lote $it") }
                        }

                        onAddToCart(fav.productSupplierLotId, name, price, validQty)
                        qtyDialogFav = null
                    }
                ) { Text("Agregar") }
            },
            dismissButton = {
                TextButton(onClick = { qtyDialogFav = null }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun FavoriteCard(
    fav: FavoriteDto,
    removing: Boolean,
    onRemove: () -> Unit,
    onAdd: () -> Unit
) {
    Card(elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)) {
        Column(
            Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(fav.product?.name ?: "Producto", style = MaterialTheme.typography.titleMedium)

            if (!fav.product?.description.isNullOrBlank()) {
                Text(
                    fav.product?.description!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                "Proveedor: ${fav.supplier?.name ?: "—"}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                "Lote: ${fav.lotNumber ?: "—"}  •  Stock: ${fav.stock ?: 0}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            HorizontalDivider()

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("$${"%.2f".format(fav.price ?: 0.0)}", style = MaterialTheme.typography.titleMedium)

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onRemove, enabled = !removing) {
                        if (removing) {
                            CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                        } else {
                            Text("Quitar")
                        }
                    }

                    Button(onClick = onAdd, enabled = (fav.stock ?: 0) > 0) {
                        Text(if ((fav.stock ?: 0) > 0) "Agregar" else "Sin stock")
                    }
                }
            }
        }
    }
}
