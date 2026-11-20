package com.example.dsy1105_006d_lc7.data.remote.api

import com.example.dsy1105_006d_lc7.data.remote.dto.DtoProveedor
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path

/**
 * Servicio Retrofit para consumir la API REST del microservicio proveedores-service.
 * Endpoints disponibles:
 *   GET /api/v1/proveedores       → Lista todos los proveedores
 *   GET /api/v1/proveedores/{id}  → Obtiene un proveedor por ID
 */
interface ServicioApiProveedores {

    @GET("api/v1/proveedores")
    suspend fun getAllProveedores(): Response<List<DtoProveedor>>

    @GET("api/v1/proveedores/{id}")
    suspend fun getProveedorById(@Path("id") id: Long): Response<DtoProveedor>
}
