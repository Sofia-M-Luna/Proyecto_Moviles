package com.example.dsy1105_006d_lc7

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.dsy1105_006d_lc7.ui.components.BarraBusquedaInventario
import com.example.dsy1105_006d_lc7.ui.theme.DSY1105006DLC7Theme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

/**
 * Prueba instrumentada (View / Compose UI) para el componente BarraBusquedaInventario.
 * Verifica que el texto ingresado se muestre y que el botón de limpiar reinicie la búsqueda.
 */
class BarraBusquedaInventarioTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun barraBusqueda_muestraTextoYAlPresionarLimpiarVaciaLaConsulta() {
        var textoActualizado = "Filtro"

        // Renderizamos la barra de búsqueda con un texto inicial
        composeTestRule.setContent {
            DSY1105006DLC7Theme {
                BarraBusquedaInventario(
                    query = textoActualizado,
                    onQueryChange = { nuevoTexto -> textoActualizado = nuevoTexto }
                )
            }
        }

        // Verificamos que el texto actual esté visible en pantalla
        composeTestRule.onNodeWithText("Filtro").assertIsDisplayed()

        // Presionamos el ícono "Limpiar búsqueda" y verificamos que envíe cadena vacía
        composeTestRule.onNodeWithContentDescription("Limpiar búsqueda").performClick()
        assertEquals("", textoActualizado)
    }
}
