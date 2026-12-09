package com.example.dsy1105_006d_lc7.domain.usecase

import com.example.dsy1105_006d_lc7.domain.model.EstadoProductoDominio
import com.example.dsy1105_006d_lc7.domain.repository.RepositorioMovimientos
import com.example.dsy1105_006d_lc7.domain.repository.RepositorioProductos
import javax.inject.Inject

/**
 * Caso de uso para eliminar un movimiento de inventario y revertir su impacto en el stock.
 */
class EliminarMovimientoCasoUso @Inject constructor(
    private val productRepository: RepositorioProductos,
    private val movementRepository: RepositorioMovimientos
) {
    suspend operator fun invoke(movementId: Long): Result<Unit> {
        val movement = movementRepository.getMovementById(movementId)
            ?: return Result.failure(IllegalArgumentException("Movimiento no encontrado"))

        val product = productRepository.getProductById(movement.productId)
            ?: return Result.failure(IllegalArgumentException("Producto asociado no encontrado"))

        val effect = movement.resultingStock - movement.previousStock
        val revertedStock = product.currentStock - effect

        if (revertedStock < 0) {
            return Result.failure(
                IllegalStateException(
                    "No se puede eliminar este movimiento porque dejaría el stock del producto en negativo ($revertedStock)."
                )
            )
        }

        return try {
            movementRepository.deleteMovement(movement)
            val newStatus = when {
                revertedStock == 0 -> EstadoProductoDominio.OUT_OF_STOCK
                revertedStock <= product.minStock -> EstadoProductoDominio.LOW_STOCK
                else -> EstadoProductoDominio.AVAILABLE
            }
            productRepository.updateProduct(
                product.copy(
                    currentStock = revertedStock,
                    status = newStatus
                )
            )
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
