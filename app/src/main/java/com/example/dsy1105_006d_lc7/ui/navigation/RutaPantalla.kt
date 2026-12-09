package com.example.dsy1105_006d_lc7.ui.navigation

sealed class RutaPantalla(val route: String) {
    data object Login : RutaPantalla("login")
    data object ProductList : RutaPantalla("product_list")
    data object MovementHistory : RutaPantalla("movement_history")
    data object Replenishment : RutaPantalla("replenishment")
    data object ModeloUbicacion : RutaPantalla("location")

    data object ProductDetail : RutaPantalla("product_detail/{productId}") {
        fun createRoute(productId: Long) = "product_detail/$productId"
    }

    data object AddEditProduct : RutaPantalla("product_entry?productId={productId}") {
        fun createRoute(productId: Long? = null) =
            if (productId != null) "product_entry?productId=$productId" else "product_entry"
    }

    data object RegisterMovement : RutaPantalla("movement?productId={productId}") {
        fun createRoute(productId: Long? = null) =
            if (productId != null) "movement?productId=$productId" else "movement"
    }
}
