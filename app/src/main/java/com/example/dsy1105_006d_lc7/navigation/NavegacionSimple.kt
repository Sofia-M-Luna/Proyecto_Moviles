package com.example.dsy1105_006d_lc7.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.dsy1105_006d_lc7.ui.home.PantallaMuestraDatos
import com.example.dsy1105_006d_lc7.ui.login.PantallaInicioSesionAlternativa
import com.example.dsy1105_006d_lc7.view.MenuLateralCategorias

@Composable
fun NavegacionSimple(){
    val navController= rememberNavController()
    NavHost(navController=navController, startDestination = "login") {
        composable("login") {
            PantallaInicioSesionAlternativa(navController = navController)
        }// fin composable

        composable(
          //  route = "muestraDatos/{username}",
            route = "MenuLateralCategorias/{username}",
            arguments = listOf(
                navArgument("username") {
                    type = NavType.StringType
                }
            )// fin list Of

        )// fin composable

        { //inicio back
                backStackEntry ->
            val username = backStackEntry.arguments?.getString("username").orEmpty()
          //  PantallaMuestraDatos(username = username, navController = navController)
            MenuLateralCategorias(username = username, navController = navController)
        }// termino back

    }// Fin Nav
}//fin NavegacionSimple