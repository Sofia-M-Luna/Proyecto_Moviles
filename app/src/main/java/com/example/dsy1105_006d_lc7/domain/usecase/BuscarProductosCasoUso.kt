package com.example.dsy1105_006d_lc7.domain.usecase

import com.example.dsy1105_006d_lc7.domain.model.ModeloProducto
import com.example.dsy1105_006d_lc7.domain.repository.RepositorioProductos
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Caso de uso para buscar productos por nombre, código, categoría o marca.
 */
class BuscarProductosCasoUso @Inject constructor(
    private val productRepository: RepositorioProductos
) {
    operator fun invoke(query: String): Flow<List<ModeloProducto>> {
        return if (query.isBlank()) {
            productRepository.getAllProducts()
        } else {
            productRepository.searchProducts(query.trim())
        }
    }
}
