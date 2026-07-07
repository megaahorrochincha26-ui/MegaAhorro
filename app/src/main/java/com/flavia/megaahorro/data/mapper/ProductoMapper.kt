package com.flavia.megaahorro.data.mapper

import com.flavia.megaahorro.data.local.entity.ProductoEntity
import com.flavia.megaahorro.data.model.Producto

fun Producto.toEntity() = ProductoEntity(
    id,
    codigo,
    nombre,
    categoria,
    descripcion,
    proveedor,
    precioCompra,
    stock,
    stockMinimo,
    fechaRegistro
)

fun ProductoEntity.toModel() = Producto(
    id,
    codigo,
    nombre,
    categoria,
    descripcion,
    precioCompra,
    stock,
    stockMinimo,
    proveedor,
    fechaRegistro
)