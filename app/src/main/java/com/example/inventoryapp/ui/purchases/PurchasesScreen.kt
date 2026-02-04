package com.example.inventoryapp.ui.purchases

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.inventoryapp.data.network.PurchaseDto

@Composable
fun PurchasesScreen(vm: PurchasesViewModel) {
    val st by vm.state.collectAsState()

    LaunchedEffect(Unit) { vm.load(resetPage = true) }

    Column(Modifier.fillMaxSize().padding(16.dp)) {

        Text("Compras", style = MaterialTheme.typography.titleLarge)

        if (st.error != null) {
            Spacer(Modifier.height(8.dp))
            Text(st.error!!, color = MaterialTheme.colorScheme.error)
        }

        Spacer(Modifier.height(10.dp))

        if (st.loading) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(10.dp))
        }

        if (st.purchases.isEmpty() && !st.loading) {
            Spacer(Modifier.height(14.dp))
            Text("Aún no tienes compras registradas.")
            return
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 14.dp)
        ) {
            items(st.purchases, key = { it.id }) { p ->
                PurchaseCard(p)
            }

            item {
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    OutlinedButton(onClick = vm::prevPage, enabled = st.meta.hasPrev) { Text("◀ Anterior") }
                    Button(onClick = vm::nextPage, enabled = st.meta.hasNext) { Text("Siguiente ▶") }
                }
                Spacer(Modifier.height(6.dp))
                Text("Página ${st.meta.page} de ${st.meta.totalPages} • Total: ${st.meta.total}")
            }
        }
    }
}

@Composable
private fun PurchaseCard(p: PurchaseDto) {
    Card(elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Compra #${p.id.take(8)}", style = MaterialTheme.typography.titleMedium)
            Text("Estado: ${p.status ?: "—"}")
            Text("Ítems: ${p.itemsCount ?: 0}")
            Text("Total: $${"%.2f".format(p.total ?: 0.0)}")
            Text("Fecha: ${p.createdAt ?: "—"}", style = MaterialTheme.typography.bodySmall)
        }
    }
}
