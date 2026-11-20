package com.example.dsy1105_006d_lc7.data.repository

import com.example.dsy1105_006d_lc7.data.local.dao.DaoProducto
import com.example.dsy1105_006d_lc7.data.local.entities.EstadoProductoEntidad
import com.example.dsy1105_006d_lc7.domain.model.ModeloProducto
import com.example.dsy1105_006d_lc7.domain.repository.RepositorioProductos
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementación concreta del repositorio de productos.
 * Accede a Room como fuente primaria (Offline-First).
 */
@Singleton
class RepositorioProductosImpl @Inject constructor(
    private val productDao: DaoProducto
) : RepositorioProductos {

    override fun getAllProducts(): Flow<List<ModeloProducto>> =
        productDao.getAllProducts().map { list -> list.map { it.toDomain() } }

    override fun searchProducts(query: String): Flow<List<ModeloProducto>> =
        productDao.searchProducts(query).map { list -> list.map { it.toDomain() } }

    override fun getLowStockProducts(): Flow<List<ModeloProducto>> =
        productDao.getLowStockProducts().map { list -> list.map { it.toDomain() } }

    override fun getProductsByCategory(category: String): Flow<List<ModeloProducto>> =
        productDao.getProductsByCategory(category).map { list -> list.map { it.toDomain() } }

    override fun getProductsBySupplierId(supplierId: Long): Flow<List<ModeloProducto>> =
        productDao.getProductsBySupplierId(supplierId).map { list -> list.map { it.toDomain() } }

    override fun getAllCategories(): Flow<List<String>> =
        productDao.getAllCategories()

    override fun getProductCount(): Flow<Int> =
        productDao.getProductCount()

    override fun getLowStockCount(): Flow<Int> =
        productDao.getLowStockCount()

    override fun getOutOfStockCount(): Flow<Int> =
        productDao.getOutOfStockCount()

    override suspend fun getProductById(productId: Long): ModeloProducto? =
        productDao.getProductById(productId)?.toDomain()

    override suspend fun getProductByCode(code: String): ModeloProducto? =
        productDao.getProductByCode(code)?.toDomain()

    override suspend fun insertProduct(product: ModeloProducto): Long =
        productDao.insertProduct(product.toEntity())

    override suspend fun updateProduct(product: ModeloProducto) =
        productDao.updateProduct(product.toEntity())

    override suspend fun deleteProduct(product: ModeloProducto) =
        productDao.deleteProduct(product.toEntity())

    override suspend fun updateStock(productId: Long, newStock: Int) {
        val status = when {
            newStock == 0 -> EstadoProductoEntidad.OUT_OF_STOCK
            else -> EstadoProductoEntidad.AVAILABLE
        }
        productDao.updateStock(productId, newStock, status)
    }
}
