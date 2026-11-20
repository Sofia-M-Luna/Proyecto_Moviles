package com.example.dsy1105_006d_lc7.di

import com.example.dsy1105_006d_lc7.data.remote.api.ServicioApiGeneral
import com.example.dsy1105_006d_lc7.data.remote.api.ServicioApiProveedores
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Named
import javax.inject.Singleton

/**
 * Módulo Hilt para proveer las dependencias de red (Retrofit, OkHttp, Moshi).
 * Configura dos instancias de Retrofit:
 *   - Una para la API general de productos (ficticia en MVP).
 *   - Una para el microservicio real de proveedores (proveedores-service).
 */
@Module
@InstallIn(SingletonComponent::class)
object ModuloRed {

    private const val BASE_URL = "https://api.taller-automotriz.cl/"

    /**
     * URL base del microservicio proveedores-service.
     * Usa 10.0.2.2 para acceder al localhost del host desde el emulador Android.
     * En dispositivo físico, cambiar a la IP de la máquina en la red local.
     */
    private const val PROVEEDORES_BASE_URL = "http://10.0.2.2:8080/"

    @Provides
    @Singleton
    fun provideMoshi(): Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        return OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    @Named("default")
    fun provideRetrofit(okHttpClient: OkHttpClient, moshi: Moshi): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
    }

    @Provides
    @Singleton
    @Named("proveedores")
    fun provideProveedoresRetrofit(okHttpClient: OkHttpClient, moshi: Moshi): Retrofit {
        return Retrofit.Builder()
            .baseUrl(PROVEEDORES_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
    }

    @Provides
    @Singleton
    fun provideApiService(@Named("default") retrofit: Retrofit): ServicioApiGeneral {
        return retrofit.create(ServicioApiGeneral::class.java)
    }

    @Provides
    @Singleton
    fun provideProveedorApiService(@Named("proveedores") retrofit: Retrofit): ServicioApiProveedores {
        return retrofit.create(ServicioApiProveedores::class.java)
    }
}
