package com.flavia.megaahorro.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.flavia.megaahorro.data.local.dao.*
import com.flavia.megaahorro.data.local.entity.*

@Database(
    entities = [
        ProductoEntity::class,
        TrabajadorEntity::class,
        MovimientoEntity::class,
        ProveedorEntity::class
    ],
    version = 6,
    exportSchema = false
)
abstract class MegaAhorroDatabase : RoomDatabase() {
    abstract fun productoDao(): ProductoDao
    abstract fun trabajadorDao(): TrabajadorDao
    abstract fun movimientoDao(): MovimientoDao
    abstract fun proveedorDao(): ProveedorDao
}
