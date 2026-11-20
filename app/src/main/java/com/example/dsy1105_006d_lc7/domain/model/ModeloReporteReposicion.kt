package com.example.dsy1105_006d_lc7.domain.model

/**
 * Modelo para representar una solicitud de reposición agrupada por proveedor.
 */
data class ModeloReporteReposicion(
    val supplier: ModeloProveedor,
    val items: List<ItemReposicion>,
    val generatedAt: Long = System.currentTimeMillis()
) {
    val totalItemsNeeded: Int get() = items.sumOf { it.quantityNeeded }
    val estimatedTotalCost: Double get() = items.sumOf { it.estimatedCost }
}

data class ItemReposicion(
    val product: ModeloProducto,
    val quantityNeeded: Int,
    val estimatedCost: Double
)
