package com.example.dsy1105_006d_lc7.domain.usecase

import com.example.dsy1105_006d_lc7.domain.model.ModeloProducto
import com.example.dsy1105_006d_lc7.domain.repository.RepositorioProductos
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Caso de uso para obtener productos con stock bajo (currentStock <= minStock).
 * Utilizado en la pantalla de reposición y alertas.
 */
class ObtenerProductosStockBajoCasoUso @Inject constructor(
    private val productRepository: RepositorioProductos
) {
    operator fun invoke(): Flow<List<ModeloProducto>> {
        return productRepository.getLowStockProducts()
    }
}
