package com.flavia.megaahorro.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "trabajadores")
data class TrabajadorEntity(

    @PrimaryKey
    val id: String = "",

    val nombres: String = "",
    val apellidos: String = "",
    val dni: String = "",
    val telefono: String = "",
    val correo: String = "",
    val direccion: String = "",
    val rol: String = "trabajador",
    val avatarUrl: String = "default",
    val estado: Boolean = true,
    val eliminado: Boolean = false,
    val fechaRegistro: Long = 0
)