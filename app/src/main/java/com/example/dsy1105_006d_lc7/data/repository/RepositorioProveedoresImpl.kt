package com.example.dsy1105_006d_lc7.data.repository

import android.util.Log
import com.example.dsy1105_006d_lc7.data.local.dao.DaoProveedor
import com.example.dsy1105_006d_lc7.data.remote.api.ServicioApiProveedores
import com.example.dsy1105_006d_lc7.domain.model.ModeloProveedor
import com.example.dsy1105_006d_lc7.domain.repository.RepositorioProveedores
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementación concreta del repositorio de proveedores.
 * Estrategia: los datos locales (Room) son la fuente primaria de lectura.
 * [syncFromRemote] descarga los proveedores desde proveedores-service y los
 * persiste en Room mediante REPLACE, manteniendo la caché local actualizada.
 */
@Singleton
class RepositorioProveedoresImpl @Inject constructor(
    private val supplierDao: DaoProveedor,
    private val proveedorApiService: ServicioApiProveedores
) : RepositorioProveedores {

    companion object {
        private const val TAG = "SupplierRepo"
    }

    override fun getActiveSuppliers(): Flow<List<ModeloProveedor>> =
        supplierDao.getActiveSuppliers().map { list -> list.map { it.toDomain() } }

    override fun getAllSuppliers(): Flow<List<ModeloProveedor>> =
        supplierDao.getAllSuppliers().map { list -> list.map { it.toDomain() } }

    override suspend fun getSupplierById(supplierId: Long): ModeloProveedor? =
        supplierDao.getSupplierById(supplierId)?.toDomain()

    override suspend fun insertSupplier(supplier: ModeloProveedor): Long =
        supplierDao.insertSupplier(supplier.toEntity())

    override suspend fun updateSupplier(supplier: ModeloProveedor) =
        supplierDao.updateSupplier(supplier.toEntity())

    override suspend fun deleteSupplier(supplier: ModeloProveedor) =
        supplierDao.deleteSupplier(supplier.toEntity())

    /**
     * Descarga todos los proveedores desde la API remota y los inserta/actualiza
     * en la base de datos local Room. Usa OnConflictStrategy.REPLACE en el DAO,
     * por lo que proveedores existentes se actualizan y nuevos se insertan.
     */
    override suspend fun syncFromRemote(): Result<Int> {
        return try {
            Log.d(TAG, "Iniciando sincronización de proveedores desde API remota...")
            val response = proveedorApiService.getAllProveedores()

            if (response.isSuccessful) {
                val dtos = response.body() ?: emptyList()
                val entities = dtos.map { it.toEntity() }
                entities.forEach { supplierDao.insertSupplier(it) }
                Log.d(TAG, "Sincronización exitosa: ${entities.size} proveedores guardados.")
                Result.success(entities.size)
            } else {
                val errorMsg = "Error HTTP ${response.code()}: ${response.message()}"
                Log.e(TAG, errorMsg)
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error de red al sincronizar proveedores", e)
            Result.failure(e)
        }
    }
}
