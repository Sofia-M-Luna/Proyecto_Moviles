package com.example.dsy1105_006d_lc7.ui.screens.location

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dsy1105_006d_lc7.domain.model.EstadoUbicacionDominio
import com.example.dsy1105_006d_lc7.domain.model.ModeloUbicacion
import com.example.dsy1105_006d_lc7.domain.model.ModeloProducto
import com.example.dsy1105_006d_lc7.domain.repository.RepositorioUbicaciones
import com.example.dsy1105_006d_lc7.domain.repository.RepositorioProductos
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class UbicacionConProductos(
    val location: ModeloUbicacion,
    val products: List<ModeloProducto>
)

data class UbicacionesUiState(
    val isLoading: Boolean = true,
    val locations: List<UbicacionConProductos> = emptyList(),
    val zones: List<String> = emptyList(),
    val selectedZone: String = "Todas",
    val errorMessage: String? = null,
    val successMessage: String? = null
)

@HiltViewModel
class UbicacionesViewModel @Inject constructor(
    private val locationRepository: RepositorioUbicaciones,
    private val productRepository: RepositorioProductos
) : ViewModel() {

    private val _uiState = MutableStateFlow(UbicacionesUiState())
    val uiState: StateFlow<UbicacionesUiState> = _uiState.asStateFlow()

    init {
        loadLocations()
    }

    private fun loadLocations() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            combine(
                locationRepository.getAllLocations(),
                productRepository.getAllProducts()
            ) { locs, products ->
                val grouped = locs.map { loc ->
                    val prodsInLocation = products.filter { it.locationId == loc.id }
                    UbicacionConProductos(location = loc, products = prodsInLocation)
                }

                val allZones = listOf("Todas") + locs.map { it.zone }.distinct().sorted()

                _uiState.update { current ->
                    val validSelectedZone = if (current.selectedZone in allZones) current.selectedZone else "Todas"
                    current.copy(
                        isLoading = false,
                        locations = grouped,
                        zones = allZones,
                        selectedZone = validSelectedZone
                    )
                }
            }.collect { }
        }
    }

    fun onZoneSelected(zone: String) {
        _uiState.update { it.copy(selectedZone = zone) }
    }

    fun addLocation(
        code: String,
        zone: String,
        shelf: String,
        rack: String,
        position: String,
        status: EstadoUbicacionDominio,
        onSuccess: () -> Unit
    ) {
        val cleanCode = code.trim()
        val duplicate = _uiState.value.locations.any {
            it.location.code.equals(cleanCode, ignoreCase = true)
        }
        if (duplicate) {
            _uiState.update { it.copy(errorMessage = "Ya existe una ubicación con el código '$cleanCode'") }
            return
        }

        viewModelScope.launch {
            try {
                locationRepository.insertLocation(
                    ModeloUbicacion(
                        code = cleanCode,
                        zone = zone.trim(),
                        shelf = shelf.trim(),
                        rack = rack.trim(),
                        position = position.trim(),
                        status = status,
                        lastUpdated = System.currentTimeMillis()
                    )
                )
                _uiState.update {
                    it.copy(
                        errorMessage = null,
                        successMessage = "Ubicación '$cleanCode' agregada"
                    )
                }
                onSuccess()
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(errorMessage = e.localizedMessage ?: "Error al agregar ubicación")
                }
            }
        }
    }

    fun updateLocation(
        location: ModeloUbicacion,
        code: String,
        zone: String,
        shelf: String,
        rack: String,
        position: String,
        status: EstadoUbicacionDominio,
        onSuccess: () -> Unit
    ) {
        val cleanCode = code.trim()
        val duplicate = _uiState.value.locations.any {
            it.location.id != location.id && it.location.code.equals(cleanCode, ignoreCase = true)
        }
        if (duplicate) {
            _uiState.update { it.copy(errorMessage = "Ya existe otra ubicación con el código '$cleanCode'") }
            return
        }

        viewModelScope.launch {
            try {
                locationRepository.updateLocation(
                    location.copy(
                        code = cleanCode,
                        zone = zone.trim(),
                        shelf = shelf.trim(),
                        rack = rack.trim(),
                        position = position.trim(),
                        status = status,
                        lastUpdated = System.currentTimeMillis()
                    )
                )
                _uiState.update {
                    it.copy(
                        errorMessage = null,
                        successMessage = "Ubicación '$cleanCode' actualizada"
                    )
                }
                onSuccess()
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(errorMessage = e.localizedMessage ?: "Error al actualizar ubicación")
                }
            }
        }
    }

    fun deleteLocation(location: ModeloUbicacion) {
        viewModelScope.launch {
            try {
                locationRepository.deleteLocation(location)
                _uiState.update {
                    it.copy(
                        errorMessage = null,
                        successMessage = "Ubicación '${location.code}' eliminada"
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(errorMessage = e.localizedMessage ?: "Error al eliminar ubicación")
                }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
