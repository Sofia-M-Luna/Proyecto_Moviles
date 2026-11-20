package com.example.dsy1105_006d_lc7.data.remote.dto

import com.squareup.moshi.JsonClass

/**
 * DTO que mapea la respuesta JSON del microservicio proveedores-service.
 * Corresponde al modelo Proveedor del backend Spring Boot.
 */
@JsonClass(generateAdapter = true)
data class DtoProveedor(
    val id: Long,
    val code: String,
    val companyName: String,
    val contactName: String,
    val email: String,
    val phone: String?,
    val suppliedCategories: List<String>,
    val isActive: Boolean
)
