package com.example.dsy1105_006d_lc7.ui.navigation

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.dsy1105_006d_lc7.domain.model.RolUsuario
import com.example.dsy1105_006d_lc7.domain.model.ModeloSesionUsuario
import com.example.dsy1105_006d_lc7.ui.screens.auth.PantallaInicioSesion
import com.example.dsy1105_006d_lc7.ui.screens.location.PantallaUbicaciones
import com.example.dsy1105_006d_lc7.ui.screens.movement.PantallaHistorialMovimientos
import com.example.dsy1105_006d_lc7.ui.screens.movement.PantallaRegistrarMovimiento
import com.example.dsy1105_006d_lc7.ui.screens.product_detail.PantallaDetalleProducto
import com.example.dsy1105_006d_lc7.ui.screens.product_entry.PantallaFormularioProducto
import com.example.dsy1105_006d_lc7.ui.screens.product_list.PantallaListaProductos
import com.example.dsy1105_006d_lc7.ui.screens.replenishment.PantallaReposicion

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NavegacionPrincipal() {
    val navController = rememberNavController()
    var currentSession by remember {
        mutableStateOf<ModeloSesionUsuario?>(null)
    }

    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStackEntry?.destination?.route

    val isTopLevelDestination = currentRoute in listOf(
        RutaPantalla.ProductList.route,
        RutaPantalla.MovementHistory.route,
        RutaPantalla.Replenishment.route,
        RutaPantalla.ModeloUbicacion.route
    )

    var showLogoutDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            if (currentSession != null && isTopLevelDestination) {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = "Taller Puente Alto",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${currentSession?.displayName} • ${currentSession?.role?.displayName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = { showLogoutDialog = true }) {
                            Icon(Icons.Default.ExitToApp, contentDescription = "Cerrar sesión")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
            }
        },
        bottomBar = {
            if (currentSession != null && isTopLevelDestination) {
                NavigationBar(
                    tonalElevation = 6.dp
                ) {
                    NavigationBarItem(
                        selected = currentRoute == RutaPantalla.ProductList.route,
                        onClick = {
                            navController.navigate(RutaPantalla.ProductList.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(Icons.Default.Inventory2, contentDescription = "Inventario") },
                        label = { Text("Inventario") }
                    )

                    NavigationBarItem(
                        selected = false,
                        onClick = {
                            navController.navigate(RutaPantalla.RegisterMovement.createRoute())
                        },
                        icon = { Icon(Icons.Default.SwapHoriz, contentDescription = "Registrar") },
                        label = { Text("Registrar") }
                    )

                    NavigationBarItem(
                        selected = currentRoute == RutaPantalla.MovementHistory.route,
                        onClick = {
                            navController.navigate(RutaPantalla.MovementHistory.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(Icons.Default.History, contentDescription = "Historial") },
                        label = { Text("Historial") }
                    )

                    NavigationBarItem(
                        selected = currentRoute == RutaPantalla.Replenishment.route,
                        onClick = {
                            navController.navigate(RutaPantalla.Replenishment.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(Icons.Default.LocalShipping, contentDescription = "Reposición") },
                        label = { Text("Reposición") }
                    )

                    NavigationBarItem(
                        selected = currentRoute == RutaPantalla.ModeloUbicacion.route,
                        onClick = {
                            navController.navigate(RutaPantalla.ModeloUbicacion.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(Icons.Default.Place, contentDescription = "Bodega") },
                        label = { Text("Bodega") }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = RutaPantalla.Login.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            // ── LOGIN ──
            composable(RutaPantalla.Login.route) {
                PantallaInicioSesion(
                    onLoginSuccess = { session ->
                        currentSession = session
                        navController.navigate(RutaPantalla.ProductList.route) {
                            popUpTo(RutaPantalla.Login.route) { inclusive = true }
                        }
                    }
                )
            }

            // ── LISTADO PRODUCTOS ──
            composable(RutaPantalla.ProductList.route) {
                val role = currentSession?.role ?: RolUsuario.OPERATOR
                PantallaListaProductos(
                    userRole = role,
                    onProductClick = { productId ->
                        navController.navigate(RutaPantalla.ProductDetail.createRoute(productId))
                    },
                    onAddProduct = {
                        navController.navigate(RutaPantalla.AddEditProduct.createRoute())
                    }
                )
            }

            // ── DETALLE PRODUCTO ──
            composable(
                route = RutaPantalla.ProductDetail.route,
                arguments = listOf(
                    navArgument("productId") { type = NavType.LongType }
                )
            ) {
                val role = currentSession?.role ?: RolUsuario.OPERATOR
                PantallaDetalleProducto(
                    userRole = role,
                    onNavigateBack = { navController.popBackStack() },
                    onEditProduct = { productId ->
                        navController.navigate(RutaPantalla.AddEditProduct.createRoute(productId))
                    },
                    onRegisterMovement = { productId ->
                        navController.navigate(RutaPantalla.RegisterMovement.createRoute(productId))
                    }
                )
            }

            // ── AGREGAR / EDITAR PRODUCTO ──
            composable(
                route = RutaPantalla.AddEditProduct.route,
                arguments = listOf(
                    navArgument("productId") {
                        type = NavType.LongType
                        defaultValue = -1L
                    }
                )
            ) {
                val role = currentSession?.role ?: RolUsuario.OPERATOR
                PantallaFormularioProducto(
                    userRole = role,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            // ── REGISTRAR MOVIMIENTO ──
            composable(
                route = RutaPantalla.RegisterMovement.route,
                arguments = listOf(
                    navArgument("productId") {
                        type = NavType.LongType
                        defaultValue = -1L
                    }
                )
            ) {
                val username = currentSession?.username ?: "operador"
                val role = currentSession?.role ?: RolUsuario.OPERATOR
                PantallaRegistrarMovimiento(
                    currentUsername = username,
                    userRole = role,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            // ── HISTORIAL MOVIMIENTOS ──
            composable(RutaPantalla.MovementHistory.route) {
                PantallaHistorialMovimientos(
                    onRegisterMovement = {
                        navController.navigate(RutaPantalla.RegisterMovement.createRoute())
                    },
                    onProductClick = { productId ->
                        navController.navigate(RutaPantalla.ProductDetail.createRoute(productId))
                    }
                )
            }

            // ── REPOSICIÓN ──
            composable(RutaPantalla.Replenishment.route) {
                val role = currentSession?.role ?: RolUsuario.OPERATOR
                PantallaReposicion(
                    userRole = role,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            // ── UBICACIONES ──
            composable(RutaPantalla.ModeloUbicacion.route) {
                PantallaUbicaciones(
                    onNavigateBack = { navController.popBackStack() },
                    onProductClick = { productId ->
                        navController.navigate(RutaPantalla.ProductDetail.createRoute(productId))
                    }
                )
            }
        }
    }

    // Diálogo confirmación cerrar sesión
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Cerrar Sesión") },
            text = { Text("¿Deseas cerrar la sesión activa del taller?") },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        currentSession = null
                        navController.navigate(RutaPantalla.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                ) {
                    Text("Cerrar Sesión")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}