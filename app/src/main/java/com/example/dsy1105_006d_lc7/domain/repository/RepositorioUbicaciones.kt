package com.example.dsy1105_006d_lc7.domain.repository

import com.example.dsy1105_006d_lc7.domain.model.ModeloUbicacion
import kotlinx.coroutines.flow.Flow

/**
 * Interfaz de repositorio para ubicaciones de bodega (Domain Layer).
 */
interface RepositorioUbicaciones {
    fun getAllLocations(): Flow<List<ModeloUbicacion>>
    fun getAvailableLocations(): Flow<List<ModeloUbicacion>>
    suspend fun getLocationById(locationId: Long): ModeloUbicacion?
    suspend fun insertLocation(location: ModeloUbicacion): Long
    suspend fun updateLocation(location: ModeloUbicacion)
    suspend fun deleteLocation(location: ModeloUbicacion)
}
