package com.example.dsy1105_006d_lc7.data.repository

import com.example.dsy1105_006d_lc7.data.local.entities.*
import com.example.dsy1105_006d_lc7.data.remote.dto.DtoProveedor
import com.example.dsy1105_006d_lc7.domain.model.*

/**
 * Funciones de extensión para mapear entre entidades Room y modelos de dominio.
 */

// ── ModeloProducto Mappers ──

fun EntidadProducto.toDomain(): ModeloProducto = ModeloProducto(
    id = id,
    code = code,
    name = name,
    description = description,
    category = category,
    brand = brand,
    unitMeasure = unitMeasure,
    currentStock = currentStock,
    minStock = minStock,
    suggestedReplenishment = suggestedReplenishment,
    referenceCostPrice = referenceCostPrice,
    referenceSalePrice = referenceSalePrice,
    status = status.toDomain(),
    lastEntryDate = lastEntryDate,
    lastExitDate = lastExitDate,
    supplierId = supplierId,
    locationId = locationId
)

fun ModeloProducto.toEntity(): EntidadProducto = EntidadProducto(
    id = id,
    code = code,
    name = name,
    description = description,
    category = category,
    brand = brand,
    unitMeasure = unitMeasure,
    currentStock = currentStock,
    minStock = minStock,
    suggestedReplenishment = suggestedReplenishment,
    referenceCostPrice = referenceCostPrice,
    referenceSalePrice = referenceSalePrice,
    status = status.toEntity(),
    lastEntryDate = lastEntryDate,
    lastExitDate = lastExitDate,
    supplierId = supplierId,
    locationId = locationId
)

fun EstadoProductoEntidad.toDomain(): EstadoProductoDominio = when (this) {
    EstadoProductoEntidad.ACTIVE -> EstadoProductoDominio.ACTIVE
    EstadoProductoEntidad.INACTIVE -> EstadoProductoDominio.INACTIVE
    EstadoProductoEntidad.AVAILABLE -> EstadoProductoDominio.AVAILABLE
    EstadoProductoEntidad.LOW_STOCK -> EstadoProductoDominio.LOW_STOCK
    EstadoProductoEntidad.OUT_OF_STOCK -> EstadoProductoDominio.OUT_OF_STOCK
    EstadoProductoEntidad.DISCONTINUED -> EstadoProductoDominio.DISCONTINUED
}

fun EstadoProductoDominio.toEntity(): EstadoProductoEntidad = when (this) {
    EstadoProductoDominio.ACTIVE -> EstadoProductoEntidad.ACTIVE
    EstadoProductoDominio.INACTIVE -> EstadoProductoEntidad.INACTIVE
    EstadoProductoDominio.AVAILABLE -> EstadoProductoEntidad.AVAILABLE
    EstadoProductoDominio.LOW_STOCK -> EstadoProductoEntidad.LOW_STOCK
    EstadoProductoDominio.OUT_OF_STOCK -> EstadoProductoEntidad.OUT_OF_STOCK
    EstadoProductoDominio.DISCONTINUED -> EstadoProductoEntidad.DISCONTINUED
}

// ── Movement Mappers ──

fun EntidadMovimientoInventario.toDomain(): ModeloMovimientoInventario = ModeloMovimientoInventario(
    id = id,
    movementType = movementType.toDomain(),
    productId = productId,
    quantity = quantity,
    timestamp = timestamp,
    reason = reason,
    observation = observation,
    previousStock = previousStock,
    resultingStock = resultingStock,
    userId = userId
)

fun ModeloMovimientoInventario.toEntity(): EntidadMovimientoInventario = EntidadMovimientoInventario(
    id = id,
    movementType = movementType.toEntity(),
    productId = productId,
    quantity = quantity,
    timestamp = timestamp,
    reason = reason,
    observation = observation,
    previousStock = previousStock,
    resultingStock = resultingStock,
    userId = userId
)

fun TipoMovimientoEntidad.toDomain(): TipoMovimientoDominio = when (this) {
    TipoMovimientoEntidad.ENTRY -> TipoMovimientoDominio.ENTRY
    TipoMovimientoEntidad.SALE -> TipoMovimientoDominio.SALE
    TipoMovimientoEntidad.SERVICE_CONSUMPTION -> TipoMovimientoDominio.SERVICE_CONSUMPTION
    TipoMovimientoEntidad.ADJUSTMENT -> TipoMovimientoDominio.ADJUSTMENT
    TipoMovimientoEntidad.RETURN -> TipoMovimientoDominio.RETURN
}

fun TipoMovimientoDominio.toEntity(): TipoMovimientoEntidad = when (this) {
    TipoMovimientoDominio.ENTRY -> TipoMovimientoEntidad.ENTRY
    TipoMovimientoDominio.SALE -> TipoMovimientoEntidad.SALE
    TipoMovimientoDominio.SERVICE_CONSUMPTION -> TipoMovimientoEntidad.SERVICE_CONSUMPTION
    TipoMovimientoDominio.ADJUSTMENT -> TipoMovimientoEntidad.ADJUSTMENT
    TipoMovimientoDominio.RETURN -> TipoMovimientoEntidad.RETURN
}

// ── ModeloUbicacion Mappers ──

fun EntidadUbicacion.toDomain(): ModeloUbicacion = ModeloUbicacion(
    id = id,
    code = code,
    zone = zone,
    shelf = shelf,
    rack = rack,
    position = position,
    status = status.toDomain(),
    lastUpdated = lastUpdated
)

fun ModeloUbicacion.toEntity(): EntidadUbicacion = EntidadUbicacion(
    id = id,
    code = code,
    zone = zone,
    shelf = shelf,
    rack = rack,
    position = position,
    status = status.toEntity(),
    lastUpdated = lastUpdated
)

fun EstadoUbicacionEntidad.toDomain(): EstadoUbicacionDominio = when (this) {
    EstadoUbicacionEntidad.AVAILABLE -> EstadoUbicacionDominio.AVAILABLE
    EstadoUbicacionEntidad.OCCUPIED -> EstadoUbicacionDominio.OCCUPIED
    EstadoUbicacionEntidad.REORGANIZING -> EstadoUbicacionDominio.REORGANIZING
    EstadoUbicacionEntidad.OUT_OF_SERVICE -> EstadoUbicacionDominio.OUT_OF_SERVICE
}

fun EstadoUbicacionDominio.toEntity(): EstadoUbicacionEntidad = when (this) {
    EstadoUbicacionDominio.AVAILABLE -> EstadoUbicacionEntidad.AVAILABLE
    EstadoUbicacionDominio.OCCUPIED -> EstadoUbicacionEntidad.OCCUPIED
    EstadoUbicacionDominio.REORGANIZING -> EstadoUbicacionEntidad.REORGANIZING
    EstadoUbicacionDominio.OUT_OF_SERVICE -> EstadoUbicacionEntidad.OUT_OF_SERVICE
}

// ── ModeloProveedor Mappers ──

fun EntidadProveedor.toDomain(): ModeloProveedor = ModeloProveedor(
    id = id,
    code = code,
    companyName = companyName,
    contactName = contactName,
    email = email,
    phone = phone,
    suppliedCategories = suppliedCategories,
    isActive = isActive
)

fun ModeloProveedor.toEntity(): EntidadProveedor = EntidadProveedor(
    id = id,
    code = code,
    companyName = companyName,
    contactName = contactName,
    email = email,
    phone = phone,
    suppliedCategories = suppliedCategories,
    isActive = isActive
)

// ── ModeloProveedor API DTO Mappers ──

fun DtoProveedor.toDomain(): ModeloProveedor = ModeloProveedor(
    id = id,
    code = code,
    companyName = companyName,
    contactName = contactName,
    email = email,
    phone = phone,
    suppliedCategories = suppliedCategories,
    isActive = isActive
)

fun DtoProveedor.toEntity(): EntidadProveedor = EntidadProveedor(
    id = id,
    code = code,
    companyName = companyName,
    contactName = contactName,
    email = email,
    phone = phone,
    suppliedCategories = suppliedCategories,
    isActive = isActive
)
