package com.example.dsy1105_006d_lc7

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.dsy1105_006d_lc7.domain.model.EstadoProductoDominio
import com.example.dsy1105_006d_lc7.domain.model.ModeloProducto
import com.example.dsy1105_006d_lc7.ui.components.TarjetaProducto
import com.example.dsy1105_006d_lc7.ui.theme.DSY1105006DLC7Theme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/**
 * Prueba instrumentada (View / Compose UI) para el componente TarjetaProducto.
 * Verifica que la vista muestre los datos del producto y responda al clic del usuario.
 */
class TarjetaProductoTest {

    // Regla de Compose para renderizar componentes UI en androidTest
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun tarjetaProducto_muestraNombreEstadoYRespondeAlClic() {
        var fuePresionada = false

        val productoPrueba = ModeloProducto(
            id = 1L,
            code = "FRE-001",
            name = "Pastillas de Freno Cerámicas",
            brand = "Brembo",
            category = "Frenos",
            currentStock = 3,
            minStock = 5,
            referenceSalePrice = 25990.0,
            status = EstadoProductoDominio.LOW_STOCK
        )

        // Renderizamos la vista dentro del tema de la aplicación
        composeTestRule.setContent {
            DSY1105006DLC7Theme {
                TarjetaProducto(
                    product = productoPrueba,
                    onClick = { fuePresionada = true }
                )
            }
        }

        // Verificamos que el nombre y la insignia de estado "Stock Bajo" sean visibles
        composeTestRule.onNodeWithText("Pastillas de Freno Cerámicas").assertIsDisplayed()
        composeTestRule.onNodeWithText("Stock Bajo").assertIsDisplayed()

        // Simulamos un clic sobre la tarjeta y comprobamos el callback
        composeTestRule.onNodeWithText("Pastillas de Freno Cerámicas").performClick()
        assertTrue(fuePresionada)
    }
}
