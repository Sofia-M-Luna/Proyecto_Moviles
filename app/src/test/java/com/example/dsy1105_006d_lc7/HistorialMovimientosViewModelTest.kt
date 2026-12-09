package com.example.dsy1105_006d_lc7

import com.example.dsy1105_006d_lc7.domain.model.ModeloMovimientoInventario
import com.example.dsy1105_006d_lc7.domain.model.ModeloProducto
import com.example.dsy1105_006d_lc7.domain.model.TipoMovimientoDominio
import com.example.dsy1105_006d_lc7.domain.repository.RepositorioMovimientos
import com.example.dsy1105_006d_lc7.domain.repository.RepositorioProductos
import com.example.dsy1105_006d_lc7.domain.usecase.ActualizarMovimientoCasoUso
import com.example.dsy1105_006d_lc7.domain.usecase.EliminarMovimientoCasoUso
import com.example.dsy1105_006d_lc7.ui.screens.movement.HistorialMovimientosViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test

/**
 * Pruebas unitarias básicas para HistorialMovimientosViewModel.
 * Verifican el filtrado de movimientos y la reversión de stock al eliminar un movimiento.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class HistorialMovimientosViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    private lateinit var fakeMovimientosRepo: FakeRepositorioMovimientos
    private lateinit var fakeProductosRepo: FakeRepositorioProductosParaMovimientos
    private lateinit var viewModel: HistorialMovimientosViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)

        // Creamos un producto de ejemplo con stock actual = 15 (10 iniciales + 5 de entrada)
        val productoInicial = ModeloProducto(
            id = 1L,
            code = "FIL-001",
            name = "Filtro de Aceite",
            currentStock = 15,
            minStock = 5
        )
        // Creamos un movimiento de entrada de 5 unidades
        val movimientoInicial = ModeloMovimientoInventario(
            id = 10L,
            movementType = TipoMovimientoDominio.ENTRY,
            productId = 1L,
            quantity = 5,
            reason = "Compra proveedor",
            previousStock = 10,
            resultingStock = 15,
            userId = "admin"
        )

        fakeProductosRepo = FakeRepositorioProductosParaMovimientos(listOf(productoInicial))
        fakeMovimientosRepo = FakeRepositorioMovimientos(listOf(movimientoInicial))

        viewModel = HistorialMovimientosViewModel(
            movementRepository = fakeMovimientosRepo,
            productRepository = fakeProductosRepo,
            updateMovementUseCase = ActualizarMovimientoCasoUso(fakeProductosRepo, fakeMovimientosRepo),
            deleteMovementUseCase = EliminarMovimientoCasoUso(fakeProductosRepo, fakeMovimientosRepo)
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `al cambiar filtro de busqueda y tipo se actualiza el estado del ViewModel`() = runTest {
        // Acción: seleccionamos filtro de búsqueda y tipo ENTRY
        viewModel.onSearchQueryChange("Filtro")
        viewModel.onTypeSelected(TipoMovimientoDominio.ENTRY)

        // Verificación: el estado refleja los filtros y el movimiento tiene el nombre del producto
        val state = viewModel.uiState.value
        assertEquals("Filtro", state.searchQuery)
        assertEquals(TipoMovimientoDominio.ENTRY, state.selectedType)
        assertEquals(1, state.movements.size)
        assertEquals("Filtro de Aceite", state.movements.first().productName)
    }

    @Test
    fun `al eliminar un movimiento de entrada se revierte el stock del producto`() = runTest {
        // Acción: eliminamos el movimiento de entrada (+5 unidades)
        viewModel.deleteMovement(movementId = 10L) {}

        // Verificación: el listado queda vacío, hay mensaje de éxito y el stock vuelve a 10
        val state = viewModel.uiState.value
        assertEquals(0, state.movements.size)
        assertNotNull(state.successMessage)

        val productoActualizado = fakeProductosRepo.getProductById(1L)
        assertEquals(10, productoActualizado?.currentStock)
    }
}

/**
 * Repositorio falso en memoria para movimientos de inventario.
 */
private class FakeRepositorioMovimientos(
    initial: List<ModeloMovimientoInventario>
) : RepositorioMovimientos {
    private val items = MutableStateFlow(initial)

    override fun getAllMovements(): Flow<List<ModeloMovimientoInventario>> = items
    override fun getMovementsByProduct(productId: Long): Flow<List<ModeloMovimientoInventario>> =
        items.map { list -> list.filter { it.productId == productId } }
    override fun getMovementsByDateRange(startDate: Long, endDate: Long): Flow<List<ModeloMovimientoInventario>> = items
    override fun getMovementCount(): Flow<Int> = items.map { it.size }
    override suspend fun getMovementById(movementId: Long): ModeloMovimientoInventario? =
        items.value.find { it.id == movementId }
    override suspend fun insertMovement(movement: ModeloMovimientoInventario): Long = movement.id
    override suspend fun updateMovement(movement: ModeloMovimientoInventario) {
        items.value = items.value.map { if (it.id == movement.id) movement else it }
    }
    override suspend fun deleteMovement(movement: ModeloMovimientoInventario) {
        items.value = items.value.filterNot { it.id == movement.id }
    }
}

/**
 * Repositorio falso en memoria para productos usados en pruebas de movimientos.
 */
private class FakeRepositorioProductosParaMovimientos(
    initial: List<ModeloProducto>
) : RepositorioProductos {
    private val items = MutableStateFlow(initial)

    override fun getAllProducts(): Flow<List<ModeloProducto>> = items
    override fun searchProducts(query: String): Flow<List<ModeloProducto>> = items
    override fun getLowStockProducts(): Flow<List<ModeloProducto>> = items
    override fun getProductsByCategory(category: String): Flow<List<ModeloProducto>> = items
    override fun getProductsBySupplierId(supplierId: Long): Flow<List<ModeloProducto>> = items
    override fun getAllCategories(): Flow<List<String>> = items.map { emptyList() }
    override fun getProductCount(): Flow<Int> = items.map { it.size }
    override fun getLowStockCount(): Flow<Int> = items.map { 0 }
    override fun getOutOfStockCount(): Flow<Int> = items.map { 0 }
    override suspend fun getProductById(productId: Long): ModeloProducto? =
        items.value.find { it.id == productId }
    override suspend fun getProductByCode(code: String): ModeloProducto? =
        items.value.find { it.code == code }
    override suspend fun insertProduct(product: ModeloProducto): Long = product.id
    override suspend fun updateProduct(product: ModeloProducto) {
        items.value = items.value.map { if (it.id == product.id) product else it }
    }
    override suspend fun deleteProduct(product: ModeloProducto) {}
    override suspend fun updateStock(productId: Long, newStock: Int) {
        items.value = items.value.map {
            if (it.id == productId) it.copy(currentStock = newStock) else it
        }
    }
}
