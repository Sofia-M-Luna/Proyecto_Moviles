package com.example.dsy1105_006d_lc7.data.repository

import com.example.dsy1105_006d_lc7.data.local.dao.DaoUbicacion
import com.example.dsy1105_006d_lc7.domain.model.ModeloUbicacion
import com.example.dsy1105_006d_lc7.domain.repository.RepositorioUbicaciones
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementación concreta del repositorio de ubicaciones.
 */
@Singleton
class RepositorioUbicacionesImpl @Inject constructor(
    private val locationDao: DaoUbicacion
) : RepositorioUbicaciones {

    override fun getAllLocations(): Flow<List<ModeloUbicacion>> =
        locationDao.getAllLocations().map { list -> list.map { it.toDomain() } }

    override fun getAvailableLocations(): Flow<List<ModeloUbicacion>> =
        locationDao.getAvailableLocations().map { list -> list.map { it.toDomain() } }

    override suspend fun getLocationById(locationId: Long): ModeloUbicacion? =
        locationDao.getLocationById(locationId)?.toDomain()

    override suspend fun insertLocation(location: ModeloUbicacion): Long =
        locationDao.insertLocation(location.toEntity())

    override suspend fun updateLocation(location: ModeloUbicacion) =
        locationDao.updateLocation(location.toEntity())

    override suspend fun deleteLocation(location: ModeloUbicacion) =
        locationDao.deleteLocation(location.toEntity())
}
