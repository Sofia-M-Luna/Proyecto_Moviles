package com.example.dsy1105_006d_lc7.data.remote.api

import com.example.dsy1105_006d_lc7.data.remote.dto.DtoProducto
import retrofit2.Response
import retrofit2.http.*

/**
 * Servicio API REST para sincronización background con un servidor remoto (ficticio para el MVP).
 * En producción se conectaría a un backend real para sincronizar inventario.
 */
interface ServicioApiGeneral {

    @GET("api/products")
    suspend fun getProducts(): Response<List<DtoProducto>>

    @GET("api/products/{id}")
    suspend fun getProductById(@Path("id") id: Long): Response<DtoProducto>

    @POST("api/products")
    suspend fun createProduct(@Body product: DtoProducto): Response<DtoProducto>

    @PUT("api/products/{id}")
    suspend fun updateProduct(@Path("id") id: Long, @Body product: DtoProducto): Response<DtoProducto>

    @DELETE("api/products/{id}")
    suspend fun deleteProduct(@Path("id") id: Long): Response<Unit>

    @POST("api/sync/products")
    suspend fun syncProducts(@Body products: List<DtoProducto>): Response<List<DtoProducto>>
}
