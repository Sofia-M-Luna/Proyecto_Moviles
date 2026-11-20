package com.example.dsy1105_006d_lc7.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.dsy1105_006d_lc7.data.local.dao.DaoUbicacion
import com.example.dsy1105_006d_lc7.data.local.dao.DaoMovimiento
import com.example.dsy1105_006d_lc7.data.local.dao.DaoProducto
import com.example.dsy1105_006d_lc7.data.local.dao.DaoProveedor
import com.example.dsy1105_006d_lc7.data.local.entities.EntidadMovimientoInventario
import com.example.dsy1105_006d_lc7.data.local.entities.EntidadUbicacion
import com.example.dsy1105_006d_lc7.data.local.entities.EntidadProducto
import com.example.dsy1105_006d_lc7.data.local.entities.ConvertidorListaString
import com.example.dsy1105_006d_lc7.data.local.entities.EntidadProveedor

/**
 * Base de datos principal de la aplicación de inventario automotriz.
 * Contiene las tablas: products, inventory_movements, locations, suppliers.
 */
@Database(
    entities = [
        EntidadProducto::class,
        EntidadMovimientoInventario::class,
        EntidadUbicacion::class,
        EntidadProveedor::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(ConvertidorListaString::class)
abstract class BaseDatosApp : RoomDatabase() {
    abstract fun productDao(): DaoProducto
    abstract fun movementDao(): DaoMovimiento
    abstract fun locationDao(): DaoUbicacion
    abstract fun supplierDao(): DaoProveedor
}
