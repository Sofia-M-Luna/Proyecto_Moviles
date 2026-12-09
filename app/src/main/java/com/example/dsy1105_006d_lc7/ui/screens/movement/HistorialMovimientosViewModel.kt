package com.example.dsy1105_006d_lc7.ui.screens.movement

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dsy1105_006d_lc7.domain.model.ModeloMovimientoInventario
import com.example.dsy1105_006d_lc7.domain.model.TipoMovimientoDominio
import com.example.dsy1105_006d_lc7.domain.repository.RepositorioMovimientos
import com.example.dsy1105_006d_lc7.domain.repository.RepositorioProductos
import com.example.dsy1105_006d_lc7.domain.usecase.ActualizarMovimientoCasoUso
import com.example.dsy1105_006d_lc7.domain.usecase.EliminarMovimientoCasoUso
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HistorialMovimientosUiState(
    val isLoading: Boolean = true,
    val movements: List<ModeloMovimientoInventario> = emptyList(),
    val searchQuery: String = "",
    val selectedType: TipoMovimientoDominio? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

@HiltViewModel
class HistorialMovimientosViewModel @Inject constructor(
    private val movementRepository: RepositorioMovimientos,
    private val productRepository: RepositorioProductos,
    private val updateMovementUseCase: ActualizarMovimientoCasoUso,
    private val deleteMovementUseCase: EliminarMovimientoCasoUso
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistorialMovimientosUiState())
    val uiState: StateFlow<HistorialMovimientosUiState> = _uiState.asStateFlow()

    init {
        loadMovements()
    }

    private fun loadMovements() {
        viewModelScope.launch {
            combine(
                movementRepository.getAllMovements(),
                productRepository.getAllProducts()
            ) { movements, products ->
                val productMap = products.associateBy { it.id }
                movements.map { mov ->
                    val prod = productMap[mov.productId]
                    mov.copy(
                        productName = prod?.name ?: "Producto #${mov.productId}",
                        productCode = prod?.code ?: ""
                    )
                }
            }.collect { enrichedMovements ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        movements = enrichedMovements
                    )
                }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun onTypeSelected(type: TipoMovimientoDominio?) {
        _uiState.update { it.copy(selectedType = type) }
    }

    fun updateMovement(
        movementId: Long,
        newType: TipoMovimientoDominio,
        newQuantity: Int,
        newReason: String,
        newObservation: String?,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            val result = updateMovementUseCase(
                movementId = movementId,
                newType = newType,
                newQuantity = newQuantity,
                newReason = newReason,
                newObservation = newObservation
            )
            result.onSuccess {
                _uiState.update {
                    it.copy(
                        errorMessage = null,
                        successMessage = "Movimiento actualizado correctamente"
                    )
                }
                onSuccess()
            }.onFailure { error ->
                _uiState.update {
                    it.copy(errorMessage = error.localizedMessage ?: "Error al actualizar movimiento")
                }
            }
        }
    }

    fun deleteMovement(movementId: Long, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val result = deleteMovementUseCase(movementId)
            result.onSuccess {
                _uiState.update {
                    it.copy(
                        errorMessage = null,
                        successMessage = "Movimiento eliminado y stock revertido"
                    )
                }
                onSuccess()
            }.onFailure { error ->
                _uiState.update {
                    it.copy(errorMessage = error.localizedMessage ?: "Error al eliminar movimiento")
                }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
