package com.example.dsy1105_006d_lc7.domain.usecase

import com.example.dsy1105_006d_lc7.domain.model.EstadoProductoDominio
import com.example.dsy1105_006d_lc7.domain.model.ModeloMovimientoInventario
import com.example.dsy1105_006d_lc7.domain.model.TipoMovimientoDominio
import com.example.dsy1105_006d_lc7.domain.repository.RepositorioMovimientos
import com.example.dsy1105_006d_lc7.domain.repository.RepositorioProductos
import javax.inject.Inject

/**
 * Caso de uso para modificar un movimiento de inventario existente,
 * ajustando el stock del producto de forma consistente.
 */
class ActualizarMovimientoCasoUso @Inject constructor(
    private val productRepository: RepositorioProductos,
    private val movementRepository: RepositorioMovimientos
) {
    suspend operator fun invoke(
        movementId: Long,
        newType: TipoMovimientoDominio,
        newQuantity: Int,
        newReason: String,
        newObservation: String?
    ): Result<Unit> {
        if (newQuantity <= 0) {
            return Result.failure(IllegalArgumentException("La cantidad debe ser mayor a 0"))
        }
        if (newReason.isBlank()) {
            return Result.failure(IllegalArgumentException("El motivo no puede estar vacío"))
        }

        val oldMovement = movementRepository.getMovementById(movementId)
            ?: return Result.failure(IllegalArgumentException("Movimiento no encontrado"))

        val product = productRepository.getProductById(oldMovement.productId)
            ?: return Result.failure(IllegalArgumentException("Producto asociado no encontrado"))

        val oldEffect = oldMovement.resultingStock - oldMovement.previousStock
        val baseStock = product.currentStock - oldEffect

        val newResultingStock = when (newType) {
            TipoMovimientoDominio.ENTRY, TipoMovimientoDominio.RETURN -> oldMovement.previousStock + newQuantity
            TipoMovimientoDominio.SALE, TipoMovimientoDominio.SERVICE_CONSUMPTION -> oldMovement.previousStock - newQuantity
            TipoMovimientoDominio.ADJUSTMENT -> newQuantity
        }
        val newEffect = newResultingStock - oldMovement.previousStock
        val newProductStock = baseStock + newEffect

        if (newProductStock < 0) {
            return Result.failure(
                IllegalStateException(
                    "Stock insuficiente para aplicar esta modificación (el stock resultaría en $newProductStock)."
                )
            )
        }

        val updatedMovement = ModeloMovimientoInventario(
            id = oldMovement.id,
            movementType = newType,
            productId = oldMovement.productId,
            quantity = newQuantity,
            timestamp = oldMovement.timestamp,
            reason = newReason.trim(),
            observation = newObservation?.trim()?.ifBlank { null },
            previousStock = oldMovement.previousStock,
            resultingStock = newResultingStock,
            userId = oldMovement.userId
        )

        return try {
            movementRepository.updateMovement(updatedMovement)
            val newStatus = when {
                newProductStock == 0 -> EstadoProductoDominio.OUT_OF_STOCK
                newProductStock <= product.minStock -> EstadoProductoDominio.LOW_STOCK
                else -> EstadoProductoDominio.AVAILABLE
            }
            productRepository.updateProduct(
                product.copy(
                    currentStock = newProductStock,
                    status = newStatus
                )
            )
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
