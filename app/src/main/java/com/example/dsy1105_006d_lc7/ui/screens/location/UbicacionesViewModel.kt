package com.example.dsy1105_006d_lc7.ui.screens.location

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
    val errorMessage: String? = null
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

                UbicacionesUiState(
                    isLoading = false,
                    locations = grouped,
                    zones = allZones,
                    selectedZone = _uiState.value.selectedZone
                )
            }.collect { state ->
                _uiState.value = state
            }
        }
    }

    fun onZoneSelected(zone: String) {
        _uiState.update { it.copy(selectedZone = zone) }
    }
}
