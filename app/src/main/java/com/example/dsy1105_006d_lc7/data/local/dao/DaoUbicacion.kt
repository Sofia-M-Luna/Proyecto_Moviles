package com.example.dsy1105_006d_lc7.data.local.dao

import androidx.room.*
import com.example.dsy1105_006d_lc7.data.local.entities.EntidadUbicacion
import kotlinx.coroutines.flow.Flow

/**
 * DAO para gestionar ubicaciones físicas en la bodega del taller.
 */
@Dao
interface DaoUbicacion {

    @Query("SELECT * FROM locations ORDER BY zone ASC, shelf ASC, rack ASC")
    fun getAllLocations(): Flow<List<EntidadUbicacion>>

    @Query("SELECT * FROM locations WHERE id = :locationId")
    suspend fun getLocationById(locationId: Long): EntidadUbicacion?

    @Query("SELECT * FROM locations WHERE status = 'AVAILABLE' ORDER BY code ASC")
    fun getAvailableLocations(): Flow<List<EntidadUbicacion>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLocation(location: EntidadUbicacion): Long

    @Update
    suspend fun updateLocation(location: EntidadUbicacion)

    @Delete
    suspend fun deleteLocation(location: EntidadUbicacion)
}
