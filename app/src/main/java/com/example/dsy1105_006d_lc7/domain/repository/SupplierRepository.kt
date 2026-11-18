package com.example.dsy1105_006d_lc7.domain.repository

import com.example.dsy1105_006d_lc7.domain.model.Supplier
import kotlinx.coroutines.flow.Flow

/**
 * Interfaz de repositorio para proveedores (Domain Layer).
 * Combina datos locales (Room) con sincronización remota (proveedores-service API).
 */
interface SupplierRepository {
    fun getActiveSuppliers(): Flow<List<Supplier>>
    fun getAllSuppliers(): Flow<List<Supplier>>
    suspend fun getSupplierById(supplierId: Long): Supplier?
    suspend fun insertSupplier(supplier: Supplier): Long
    suspend fun updateSupplier(supplier: Supplier)
    suspend fun deleteSupplier(supplier: Supplier)

    /**
     * Sincroniza los proveedores desde la API remota (proveedores-service)
     * y los almacena en la base de datos local Room.
     * @return Result con la cantidad de proveedores sincronizados, o el error.
     */
    suspend fun syncFromRemote(): Result<Int>
}
