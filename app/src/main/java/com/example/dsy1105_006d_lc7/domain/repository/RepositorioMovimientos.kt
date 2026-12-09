package com.example.dsy1105_006d_lc7.domain.repository

import com.example.dsy1105_006d_lc7.domain.model.ModeloMovimientoInventario
import kotlinx.coroutines.flow.Flow

/**
 * Interfaz de repositorio para movimientos de inventario (Domain Layer).
 */
interface RepositorioMovimientos {
    fun getAllMovements(): Flow<List<ModeloMovimientoInventario>>
    fun getMovementsByProduct(productId: Long): Flow<List<ModeloMovimientoInventario>>
    fun getMovementsByDateRange(startDate: Long, endDate: Long): Flow<List<ModeloMovimientoInventario>>
    fun getMovementCount(): Flow<Int>
    suspend fun getMovementById(movementId: Long): ModeloMovimientoInventario?
    suspend fun insertMovement(movement: ModeloMovimientoInventario): Long
    suspend fun updateMovement(movement: ModeloMovimientoInventario)
    suspend fun deleteMovement(movement: ModeloMovimientoInventario)
}
