package com.flavia.megaahorro.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "movimientos")
data class MovimientoEntity(

    @PrimaryKey
    val id: String = "",
    val productoId: String = "",
    val productoNombre: String = "",
    val tipo: String = "",
    val cantidad: Int = 0,
    val motivo: String = "",
    val proveedor: String = "",
    val observacion: String = "",
    val responsableId: String = "",
    val responsableNombre: String = "",
    val fecha: Long = 0
)