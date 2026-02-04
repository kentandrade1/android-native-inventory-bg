package com.example.inventoryapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.inventoryapp.data.auth.AuthRepository
import com.example.inventoryapp.data.local.TokenStore
import com.example.inventoryapp.data.network.CreatePurchaseItem
import com.example.inventoryapp.data.repository.FavoritesRepository
import com.example.inventoryapp.data.repository.LotsRepository
import com.example.inventoryapp.data.repository.PurchasesRepository
import com.example.inventoryapp.ui.auth.LoginScreen
import com.example.inventoryapp.ui.auth.LoginViewModel
import com.example.inventoryapp.ui.cart.CartViewModel
import com.example.inventoryapp.ui.favorites.FavoritesScreen
import com.example.inventoryapp.ui.favorites.FavoritesViewModel
import com.example.inventoryapp.ui.products.ProductsScreen
import com.example.inventoryapp.ui.products.ProductsViewModel
import com.example.inventoryapp.ui.purchases.PurchasesScreen
import com.example.inventoryapp.ui.purchases.PurchasesViewModel
import com.example.inventoryapp.ui.theme.InventoryAppTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val tokenStore = TokenStore(applicationContext)

        val authRepo = AuthRepository(tokenStore)
        val loginVm = LoginViewModel(authRepo)

        val cartVm = CartViewModel(tokenStore)

        val lotsRepo = LotsRepository()
        val favRepo = FavoritesRepository()

        val productsVm = ProductsViewModel(lotsRepo, favRepo)
        val favoritesVm = FavoritesViewModel(favRepo)

        // ✅ Purchases
        val purchasesRepo = PurchasesRepository()
        val purchasesVm = PurchasesViewModel(purchasesRepo)

        setContent {
            InventoryAppTheme {
                AppRoot(
                    authRepo = authRepo,
                    loginVm = loginVm,
                    cartVm = cartVm,
                    productsVm = productsVm,
                    favoritesVm = favoritesVm,
                    purchasesVm = purchasesVm
                )
            }
        }
    }
}

private enum class DrawerDest { PRODUCTS, FAVORITES, PURCHASES, CART }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppRoot(
    authRepo: AuthRepository,
    loginVm: LoginViewModel,
    cartVm: CartViewModel,
    productsVm: ProductsViewModel,
    favoritesVm: FavoritesViewModel,
    purchasesVm: PurchasesViewModel
) {
    val cartState by cartVm.state.collectAsState()
    val loginState by loginVm.state.collectAsState()

    // ✅ arranca leyendo sesión (token guardado)
    var checkedSession by remember { mutableStateOf(false) }
    var isLoggedIn by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val ok = authRepo.restoreSession()
        isLoggedIn = ok
        checkedSession = true
    }

    // ✅ cuando login success -> logged
    LaunchedEffect(loginState.success) {
        if (loginState.success) isLoggedIn = true
    }

    if (!checkedSession) {
        Box(Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    if (!isLoggedIn) {
        LoginScreen(vm = loginVm, onSuccess = { isLoggedIn = true })
        return
    }

    var selected by remember { mutableStateOf(DrawerDest.PRODUCTS) }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val snackbarHostState = remember { SnackbarHostState() }

    // ✅ modal confirmar logout
    var showLogoutDialog by remember { mutableStateOf(false) }

    // ✅ modal confirmar compra
    var showConfirmPurchase by remember { mutableStateOf(false) }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Spacer(Modifier.height(10.dp))
                Text(
                    "Menú",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )

                NavigationDrawerItem(
                    label = { Text("Productos") },
                    selected = selected == DrawerDest.PRODUCTS,
                    onClick = { selected = DrawerDest.PRODUCTS; scope.launch { drawerState.close() } },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )

                NavigationDrawerItem(
                    label = { Text("Favoritos") },
                    selected = selected == DrawerDest.FAVORITES,
                    onClick = { selected = DrawerDest.FAVORITES; scope.launch { drawerState.close() } },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )

                NavigationDrawerItem(
                    label = { Text("Compras") },
                    selected = selected == DrawerDest.PURCHASES,
                    onClick = { selected = DrawerDest.PURCHASES; scope.launch { drawerState.close() } },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )

                NavigationDrawerItem(
                    label = { Text("Carrito (${cartState.totalCount})") },
                    selected = selected == DrawerDest.CART,
                    onClick = { selected = DrawerDest.CART; scope.launch { drawerState.close() } },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )

                Spacer(Modifier.height(12.dp))
                HorizontalDivider()
                Spacer(Modifier.height(8.dp))

                // ✅ LOGOUT
                NavigationDrawerItem(
                    label = { Text("Cerrar sesión") },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        showLogoutDialog = true
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )

                Spacer(Modifier.height(12.dp))
            }
        }
    ) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            when (selected) {
                                DrawerDest.PRODUCTS -> "Productos"
                                DrawerDest.FAVORITES -> "Favoritos"
                                DrawerDest.PURCHASES -> "Compras"
                                DrawerDest.CART -> "Carrito"
                            }
                        )
                    },
                    navigationIcon = {
                        TextButton(
                            onClick = {
                                scope.launch {
                                    if (drawerState.isClosed) drawerState.open() else drawerState.close()
                                }
                            }
                        ) { Text("☰") }
                    },
                    actions = {
                        TextButton(onClick = { selected = DrawerDest.CART }) {
                            Text("🛒 ${cartState.totalCount}")
                        }
                    }
                )
            }
        ) { inner ->
            Box(Modifier.fillMaxSize().padding(inner)) {
                when (selected) {
                    DrawerDest.PRODUCTS -> {
                        ProductsScreen(
                            vm = productsVm,
                            onAddToCart = { id, name, price, qty ->
                                cartVm.addItem(id, name, price, qty)
                            }
                        )
                    }

                    DrawerDest.FAVORITES -> {
                        FavoritesScreen(
                            vm = favoritesVm,
                            onAddToCart = { id, name, price, qty ->
                                cartVm.addItem(id, name, price, qty)
                            }
                        )
                    }

                    DrawerDest.PURCHASES -> {
                        PurchasesScreen(vm = purchasesVm)
                    }

                    DrawerDest.CART -> {
                        CartScreen(
                            cartVm = cartVm,
                            onCheckout = {
                                if (cartState.items.isEmpty()) {
                                    scope.launch { snackbarHostState.showSnackbar("Tu carrito está vacío.") }
                                } else {
                                    showConfirmPurchase = true
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    // ==========================
    // ✅ Confirmación de logout
    // ==========================
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Cerrar sesión") },
            text = { Text("¿Seguro que quieres cerrar sesión?") },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        scope.launch {
                            authRepo.logout()
                            cartVm.clear()
                            isLoggedIn = false
                            selected = DrawerDest.PRODUCTS
                        }
                    }
                ) { Text("Salir") }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    // ==========================
    // ✅ Confirmación de compra
    // ==========================
    if (showConfirmPurchase) {
        AlertDialog(
            onDismissRequest = { showConfirmPurchase = false },
            title = { Text("Finalizar compra") },
            text = {
                Text(
                    "Vas a comprar ${cartState.totalCount} ítems por $${"%.2f".format(cartState.totalPrice)}.\n¿Deseas continuar?"
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showConfirmPurchase = false

                        // payload: productSupplierLotId = item.id, quantity = item.qty
                        val items = cartState.items.map { item ->
                            CreatePurchaseItem(
                                productSupplierLotId = item.id,
                                quantity = item.qty
                            )
                        }

                        purchasesVm.createPurchase(items) {
                            // si el POST fue OK: vaciar carrito y navegar a compras
                            cartVm.clear()
                            selected = DrawerDest.PURCHASES
                        }

                        scope.launch {
                            snackbarHostState.showSnackbar("Procesando compra...")
                        }
                    }
                ) { Text("Confirmar") }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmPurchase = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    // ==========================
    // ✅ Mensajes por resultado de compra
    // ==========================
    val purchasesState by purchasesVm.state.collectAsState()
    LaunchedEffect(purchasesState.error, purchasesState.lastCreatedId) {
        purchasesState.error?.let {
            snackbarHostState.showSnackbar(it)
        }
        purchasesState.lastCreatedId?.let { id ->
            snackbarHostState.showSnackbar("Compra creada: #${id.take(8)}")
        }
    }
}

@Composable
private fun CartScreen(
    cartVm: com.example.inventoryapp.ui.cart.CartViewModel,
    onCheckout: () -> Unit
) {
    val st by cartVm.state.collectAsState()

    Column(
        Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Carrito", style = MaterialTheme.typography.titleLarge)

        if (st.items.isEmpty()) {
            Text("Tu carrito está vacío.")
            return
        }

        st.items.forEach { item ->
            Card(elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)) {
                Row(
                    Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(item.name, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "$${"%.2f".format(item.price)} c/u",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { cartVm.decItem(item.id) }) { Text("-") }
                        Text(item.qty.toString(), modifier = Modifier.padding(top = 10.dp))
                        Button(onClick = { cartVm.addItem(item.id, item.name, item.price) }) { Text("+") }
                    }
                }
            }
        }

        HorizontalDivider()

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Total:", style = MaterialTheme.typography.titleMedium)
            Text("$${"%.2f".format(st.totalPrice)}", style = MaterialTheme.typography.titleMedium)
        }

        Button(
            modifier = Modifier.fillMaxWidth().height(48.dp),
            onClick = onCheckout
        ) { Text("Finalizar compra") }

        OutlinedButton(
            modifier = Modifier.fillMaxWidth().height(48.dp),
            onClick = { cartVm.clear() }
        ) { Text("Vaciar carrito") }
    }
}
