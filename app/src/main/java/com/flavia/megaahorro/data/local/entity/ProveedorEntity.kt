package com.flavia.megaahorro.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "proveedores")
data class ProveedorEntity(
    @PrimaryKey
    val id: String = "",
    val nombre: String = "",
    val ruc: String = "",
    val telefono: String = "",
    val correo: String = "",
    val direccion: String = "",
    val fechaRegistro: Long = System.currentTimeMillis()
)
