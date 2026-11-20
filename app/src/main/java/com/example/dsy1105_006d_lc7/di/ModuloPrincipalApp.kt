package com.example.dsy1105_006d_lc7.di

import com.example.dsy1105_006d_lc7.data.repository.RepositorioUbicacionesImpl
import com.example.dsy1105_006d_lc7.data.repository.RepositorioMovimientosImpl
import com.example.dsy1105_006d_lc7.data.repository.RepositorioProductosImpl
import com.example.dsy1105_006d_lc7.data.repository.RepositorioProveedoresImpl
import com.example.dsy1105_006d_lc7.domain.repository.RepositorioUbicaciones
import com.example.dsy1105_006d_lc7.domain.repository.RepositorioMovimientos
import com.example.dsy1105_006d_lc7.domain.repository.RepositorioProductos
import com.example.dsy1105_006d_lc7.domain.repository.RepositorioProveedores
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Módulo Hilt principal que enlaza las interfaces de repositorio
 * con sus implementaciones concretas.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class ModuloPrincipalApp {

    @Binds
    @Singleton
    abstract fun bindProductRepository(impl: RepositorioProductosImpl): RepositorioProductos

    @Binds
    @Singleton
    abstract fun bindMovementRepository(impl: RepositorioMovimientosImpl): RepositorioMovimientos

    @Binds
    @Singleton
    abstract fun bindSupplierRepository(impl: RepositorioProveedoresImpl): RepositorioProveedores

    @Binds
    @Singleton
    abstract fun bindLocationRepository(impl: RepositorioUbicacionesImpl): RepositorioUbicaciones
}
