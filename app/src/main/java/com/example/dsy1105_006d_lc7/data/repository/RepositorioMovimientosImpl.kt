package com.example.dsy1105_006d_lc7.data.repository

import com.example.dsy1105_006d_lc7.data.local.dao.DaoMovimiento
import com.example.dsy1105_006d_lc7.domain.model.ModeloMovimientoInventario
import com.example.dsy1105_006d_lc7.domain.repository.RepositorioMovimientos
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementación concreta del repositorio de movimientos de inventario.
 */
@Singleton
class RepositorioMovimientosImpl @Inject constructor(
    private val movementDao: DaoMovimiento
) : RepositorioMovimientos {

    override fun getAllMovements(): Flow<List<ModeloMovimientoInventario>> =
        movementDao.getAllMovements().map { list -> list.map { it.toDomain() } }

    override fun getMovementsByProduct(productId: Long): Flow<List<ModeloMovimientoInventario>> =
        movementDao.getMovementsByProduct(productId).map { list -> list.map { it.toDomain() } }

    override fun getMovementsByDateRange(startDate: Long, endDate: Long): Flow<List<ModeloMovimientoInventario>> =
        movementDao.getMovementsByDateRange(startDate, endDate).map { list -> list.map { it.toDomain() } }

    override fun getMovementCount(): Flow<Int> =
        movementDao.getMovementCount()

    override suspend fun getMovementById(movementId: Long): ModeloMovimientoInventario? =
        movementDao.getMovementById(movementId)?.toDomain()

    override suspend fun insertMovement(movement: ModeloMovimientoInventario): Long =
        movementDao.insertMovement(movement.toEntity())

    override suspend fun updateMovement(movement: ModeloMovimientoInventario) =
        movementDao.updateMovement(movement.toEntity())

    override suspend fun deleteMovement(movement: ModeloMovimientoInventario) =
        movementDao.deleteMovement(movement.toEntity())
}
