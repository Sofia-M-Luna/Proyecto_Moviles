package com.example.dsy1105_006d_lc7.domain.repository

import com.example.dsy1105_006d_lc7.domain.model.ModeloProducto
import kotlinx.coroutines.flow.Flow

/**
 * Interfaz de repositorio para productos (Domain Layer).
 * La implementación concreta reside en la Data Layer.
 */
interface RepositorioProductos {
    fun getAllProducts(): Flow<List<ModeloProducto>>
    fun searchProducts(query: String): Flow<List<ModeloProducto>>
    fun getLowStockProducts(): Flow<List<ModeloProducto>>
    fun getProductsByCategory(category: String): Flow<List<ModeloProducto>>
    fun getProductsBySupplierId(supplierId: Long): Flow<List<ModeloProducto>>
    fun getAllCategories(): Flow<List<String>>
    fun getProductCount(): Flow<Int>
    fun getLowStockCount(): Flow<Int>
    fun getOutOfStockCount(): Flow<Int>
    suspend fun getProductById(productId: Long): ModeloProducto?
    suspend fun getProductByCode(code: String): ModeloProducto?
    suspend fun insertProduct(product: ModeloProducto): Long
    suspend fun updateProduct(product: ModeloProducto)
    suspend fun deleteProduct(product: ModeloProducto)
    suspend fun updateStock(productId: Long, newStock: Int)
}
