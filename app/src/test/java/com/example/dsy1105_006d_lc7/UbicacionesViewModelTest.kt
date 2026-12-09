package com.example.dsy1105_006d_lc7

import com.example.dsy1105_006d_lc7.domain.model.EstadoUbicacionDominio
import com.example.dsy1105_006d_lc7.domain.model.ModeloProducto
import com.example.dsy1105_006d_lc7.domain.model.ModeloUbicacion
import com.example.dsy1105_006d_lc7.domain.repository.RepositorioProductos
import com.example.dsy1105_006d_lc7.domain.repository.RepositorioUbicaciones
import com.example.dsy1105_006d_lc7.ui.screens.location.UbicacionesViewModel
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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Pruebas unitarias básicas para UbicacionesViewModel.
 * Usan repositorios falsos en memoria para no depender de Room ni de Android.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class UbicacionesViewModelTest {

    // Dispatcher de prueba para ejecutar coroutines de forma inmediata en Main
    private val testDispatcher = UnconfinedTestDispatcher()

    private lateinit var fakeUbicacionesRepo: FakeRepositorioUbicaciones
    private lateinit var fakeProductosRepo: FakeRepositorioProductosParaUbicacion
    private lateinit var viewModel: UbicacionesViewModel

    @Before
    fun setup() {
        // Reemplazamos Dispatchers.Main porque en JVM pura no existe el Looper de Android
        Dispatchers.setMain(testDispatcher)
        fakeUbicacionesRepo = FakeRepositorioUbicaciones()
        fakeProductosRepo = FakeRepositorioProductosParaUbicacion()
        viewModel = UbicacionesViewModel(fakeUbicacionesRepo, fakeProductosRepo)
    }

    @After
    fun tearDown() {
        // Restauramos Dispatchers.Main al terminar cada prueba
        Dispatchers.resetMain()
    }

    @Test
    fun `al agregar ubicacion valida se guarda en el listado y muestra mensaje de exito`() = runTest {
        var callbackEjecutado = false

        // Acción: agregamos una nueva ubicación de bodega
        viewModel.addLocation(
            code = "Z1-E1-R1-P1",
            zone = "Zona A",
            shelf = "Estante 1",
            rack = "Repisa 1",
            position = "Posición 1",
            status = EstadoUbicacionDominio.AVAILABLE,
            onSuccess = { callbackEjecutado = true }
        )

        // Verificación: se ejecutó onSuccess, la ubicación quedó en el estado y hay mensaje de éxito
        val state = viewModel.uiState.value
        assertTrue(callbackEjecutado)
        assertEquals(1, state.locations.size)
        assertEquals("Z1-E1-R1-P1", state.locations.first().location.code)
        assertNotNull(state.successMessage)
    }

    @Test
    fun `al agregar ubicacion con codigo duplicado muestra error y no la duplica`() = runTest {
        // Preparación: insertamos primero una ubicación existente
        viewModel.addLocation(
            code = "Z1-E1-R1-P1",
            zone = "Zona A",
            shelf = "Estante 1",
            rack = "Repisa 1",
            position = "Posición 1",
            status = EstadoUbicacionDominio.AVAILABLE,
            onSuccess = {}
        )

        // Acción: intentamos agregar otra ubicación con el mismo código (ignorando mayúsculas)
        viewModel.addLocation(
            code = "z1-e1-r1-p1",
            zone = "Zona B",
            shelf = "Estante 2",
            rack = "Repisa 2",
            position = "Posición 2",
            status = EstadoUbicacionDominio.AVAILABLE,
            onSuccess = {}
        )

        // Verificación: sigue habiendo solo 1 ubicación y se informa el error
        val state = viewModel.uiState.value
        assertEquals(1, state.locations.size)
        assertNotNull(state.errorMessage)
        assertTrue(state.errorMessage!!.contains("Ya existe"))
    }
}

/**
 * Repositorio falso en memoria para simular la tabla de ubicaciones.
 */
private class FakeRepositorioUbicaciones : RepositorioUbicaciones {
    private val items = MutableStateFlow<List<ModeloUbicacion>>(emptyList())
    private var nextId = 1L

    override fun getAllLocations(): Flow<List<ModeloUbicacion>> = items

    override fun getAvailableLocations(): Flow<List<ModeloUbicacion>> =
        items.map { list -> list.filter { it.status == EstadoUbicacionDominio.AVAILABLE } }

    override suspend fun getLocationById(locationId: Long): ModeloUbicacion? =
        items.value.find { it.id == locationId }

    override suspend fun insertLocation(location: ModeloUbicacion): Long {
        val id = nextId++
        items.value = items.value + location.copy(id = id)
        return id
    }

    override suspend fun updateLocation(location: ModeloUbicacion) {
        items.value = items.value.map { if (it.id == location.id) location else it }
    }

    override suspend fun deleteLocation(location: ModeloUbicacion) {
        items.value = items.value.filterNot { it.id == location.id }
    }
}

/**
 * Repositorio falso mínimo de productos en memoria para UbicacionesViewModel.
 */
private class FakeRepositorioProductosParaUbicacion : RepositorioProductos {
    private val items = MutableStateFlow<List<ModeloProducto>>(emptyList())

    override fun getAllProducts(): Flow<List<ModeloProducto>> = items
    override fun searchProducts(query: String): Flow<List<ModeloProducto>> = items
    override fun getLowStockProducts(): Flow<List<ModeloProducto>> = items
    override fun getProductsByCategory(category: String): Flow<List<ModeloProducto>> = items
    override fun getProductsBySupplierId(supplierId: Long): Flow<List<ModeloProducto>> = items
    override fun getAllCategories(): Flow<List<String>> = items.map { emptyList() }
    override fun getProductCount(): Flow<Int> = items.map { it.size }
    override fun getLowStockCount(): Flow<Int> = items.map { 0 }
    override fun getOutOfStockCount(): Flow<Int> = items.map { 0 }
    override suspend fun getProductById(productId: Long): ModeloProducto? = null
    override suspend fun getProductByCode(code: String): ModeloProducto? = null
    override suspend fun insertProduct(product: ModeloProducto): Long = 0L
    override suspend fun updateProduct(product: ModeloProducto) {}
    override suspend fun deleteProduct(product: ModeloProducto) {}
    override suspend fun updateStock(productId: Long, newStock: Int) {}
}
