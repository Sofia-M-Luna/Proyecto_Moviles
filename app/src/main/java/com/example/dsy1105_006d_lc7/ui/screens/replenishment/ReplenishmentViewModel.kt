package com.example.dsy1105_006d_lc7.ui.screens.replenishment

import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dsy1105_006d_lc7.domain.model.ReplenishmentItem
import com.example.dsy1105_006d_lc7.domain.model.ReplenishmentReport
import com.example.dsy1105_006d_lc7.domain.model.Supplier
import com.example.dsy1105_006d_lc7.domain.repository.SupplierRepository
import com.example.dsy1105_006d_lc7.domain.usecase.BuildSupplierEmailIntentUseCase
import com.example.dsy1105_006d_lc7.domain.usecase.GetLowStockProductsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ReplenishmentUiState(
    val isLoading: Boolean = true,
    val isSyncing: Boolean = false,
    val reports: List<ReplenishmentReport> = emptyList(),
    val totalCriticalProducts: Int = 0,
    val grandTotalEstimatedCost: Double = 0.0,
    val errorMessage: String? = null,
    val syncMessage: String? = null
)

@HiltViewModel
class ReplenishmentViewModel @Inject constructor(
    private val getLowStockProductsUseCase: GetLowStockProductsUseCase,
    private val supplierRepository: SupplierRepository,
    private val buildSupplierEmailIntentUseCase: BuildSupplierEmailIntentUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReplenishmentUiState())
    val uiState: StateFlow<ReplenishmentUiState> = _uiState.asStateFlow()

    init {
        // Al iniciar, sincronizar proveedores desde la API y luego cargar reportes
        syncAndLoadReports()
    }

    /**
     * Sincroniza proveedores desde proveedores-service y luego carga los reportes.
     * Si la sincronización falla (ej. sin red), sigue con los datos locales.
     */
    private fun syncAndLoadReports() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, isSyncing = true, errorMessage = null, syncMessage = null) }

            val syncResult = supplierRepository.syncFromRemote()
            syncResult.fold(
                onSuccess = { count ->
                    _uiState.update { it.copy(isSyncing = false, syncMessage = "Proveedores sincronizados: $count") }
                },
                onFailure = { error ->
                    _uiState.update { it.copy(isSyncing = false, syncMessage = "Sin conexión al servidor. Usando datos locales.") }
                }
            )

            loadReplenishmentReports()
        }
    }

    fun loadReplenishmentReports() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                combine(
                    getLowStockProductsUseCase(),
                    supplierRepository.getAllSuppliers()
                ) { lowStockProducts, suppliers ->
                    val supplierMap = suppliers.associateBy { it.id }

                    // Agrupar productos con stock crítico/bajo por proveedor
                    val groupedBySupplier = lowStockProducts.groupBy { it.supplierId ?: 1L }

                    val reportsList = groupedBySupplier.map { (supplierId, products) ->
                        val supplier = supplierMap[supplierId] ?: Supplier(
                            id = supplierId,
                            code = "PROV-GEN",
                            companyName = "Proveedor Desconocido",
                            contactName = "Contacto",
                            email = "proveedor@taller.cl",
                            phone = null,
                            suppliedCategories = emptyList(),
                            isActive = true
                        )

                        val items = products.map { prod ->
                            // Cálculo de cantidad sugerida: TargetStock - CurrentStock
                            val targetStock = if (prod.suggestedReplenishment > 0) {
                                prod.suggestedReplenishment
                            } else {
                                prod.minStock * 2
                            }
                            val needed = maxOf(targetStock - prod.currentStock, 1)
                            val cost = needed * prod.referenceCostPrice

                            ReplenishmentItem(
                                product = prod,
                                quantityNeeded = needed,
                                estimatedCost = cost
                            )
                        }

                        ReplenishmentReport(
                            supplier = supplier,
                            items = items
                        )
                    }

                    val totalProds = lowStockProducts.size
                    val grandCost = reportsList.sumOf { it.estimatedTotalCost }

                    ReplenishmentUiState(
                        isLoading = false,
                        reports = reportsList,
                        totalCriticalProducts = totalProds,
                        grandTotalEstimatedCost = grandCost,
                        syncMessage = _uiState.value.syncMessage
                    )
                }.collect { newState ->
                    _uiState.value = newState
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Error al calcular reposición: ${e.localizedMessage}"
                    )
                }
            }
        }
    }

    /**
     * Fuerza re-sincronización manual desde la API.
     */
    fun refreshFromApi() {
        syncAndLoadReports()
    }

    fun createEmailIntent(report: ReplenishmentReport): Intent {
        return buildSupplierEmailIntentUseCase(
            supplier = report.supplier,
            items = report.items
        )
    }
}
