package com.example.dsy1105_006d_lc7.domain.repository

import com.example.dsy1105_006d_lc7.domain.model.ModeloProveedor
import kotlinx.coroutines.flow.Flow

/**
 * Interfaz de repositorio para proveedores (Domain Layer).
 * Combina datos locales (Room) con sincronización remota (proveedores-service API).
 */
interface RepositorioProveedores {
    fun getActiveSuppliers(): Flow<List<ModeloProveedor>>
    fun getAllSuppliers(): Flow<List<ModeloProveedor>>
    suspend fun getSupplierById(supplierId: Long): ModeloProveedor?
    suspend fun insertSupplier(supplier: ModeloProveedor): Long
    suspend fun updateSupplier(supplier: ModeloProveedor)
    suspend fun deleteSupplier(supplier: ModeloProveedor)

    /**
     * Sincroniza los proveedores desde la API remota (proveedores-service)
     * y los almacena en la base de datos local Room.
     * @return Result con la cantidad de proveedores sincronizados, o el error.
     */
    suspend fun syncFromRemote(): Result<Int>
}
