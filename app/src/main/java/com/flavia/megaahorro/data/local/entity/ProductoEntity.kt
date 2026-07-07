package com.flavia.megaahorro.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "productos")
data class ProductoEntity(

    @PrimaryKey
    val id: String = "",

    val codigo: String = "",

    val nombre: String = "",

    val categoria: String = "",

    val descripcion: String = "",

    val proveedor: String = "",

    val precioCompra: Double = 0.0,

    val stock: Int = 0,

    val stockMinimo: Int = 0,

    val fechaRegistro: Long = 0

)