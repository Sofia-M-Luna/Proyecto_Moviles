package com.example.dsy1105_006d_lc7.data.local.dao

import androidx.room.*
import com.example.dsy1105_006d_lc7.data.local.entities.EntidadMovimientoInventario
import kotlinx.coroutines.flow.Flow

/**
 * DAO para registrar y consultar movimientos de inventario.
 * Soporta consultas por producto, tipo de movimiento y rango de fecha.
 */
@Dao
interface DaoMovimiento {

    @Query("SELECT * FROM inventory_movements ORDER BY timestamp DESC")
    fun getAllMovements(): Flow<List<EntidadMovimientoInventario>>

    @Query("SELECT * FROM inventory_movements WHERE productId = :productId ORDER BY timestamp DESC")
    fun getMovementsByProduct(productId: Long): Flow<List<EntidadMovimientoInventario>>

    @Query(
        """
        SELECT * FROM inventory_movements 
        WHERE timestamp BETWEEN :startDate AND :endDate 
        ORDER BY timestamp DESC
        """
    )
    fun getMovementsByDateRange(startDate: Long, endDate: Long): Flow<List<EntidadMovimientoInventario>>

    @Query("SELECT * FROM inventory_movements WHERE id = :movementId")
    suspend fun getMovementById(movementId: Long): EntidadMovimientoInventario?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMovement(movement: EntidadMovimientoInventario): Long

    @Update
    suspend fun updateMovement(movement: EntidadMovimientoInventario)

    @Delete
    suspend fun deleteMovement(movement: EntidadMovimientoInventario)

    @Query("SELECT COUNT(*) FROM inventory_movements")
    fun getMovementCount(): Flow<Int>

    @Query(
        """
        SELECT * FROM inventory_movements 
        WHERE movementType = :type 
        ORDER BY timestamp DESC
        """
    )
    fun getMovementsByType(type: String): Flow<List<EntidadMovimientoInventario>>
}
