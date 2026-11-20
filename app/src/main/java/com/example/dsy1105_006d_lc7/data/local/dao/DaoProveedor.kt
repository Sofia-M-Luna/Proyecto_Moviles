package com.example.dsy1105_006d_lc7.data.local.dao

import androidx.room.*
import com.example.dsy1105_006d_lc7.data.local.entities.EntidadProveedor
import kotlinx.coroutines.flow.Flow

/**
 * DAO para gestionar proveedores de productos automotrices.
 */
@Dao
interface DaoProveedor {

    @Query("SELECT * FROM suppliers WHERE isActive = 1 ORDER BY companyName ASC")
    fun getActiveSuppliers(): Flow<List<EntidadProveedor>>

    @Query("SELECT * FROM suppliers ORDER BY companyName ASC")
    fun getAllSuppliers(): Flow<List<EntidadProveedor>>

    @Query("SELECT * FROM suppliers WHERE id = :supplierId")
    suspend fun getSupplierById(supplierId: Long): EntidadProveedor?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSupplier(supplier: EntidadProveedor): Long

    @Update
    suspend fun updateSupplier(supplier: EntidadProveedor)

    @Delete
    suspend fun deleteSupplier(supplier: EntidadProveedor)
}
