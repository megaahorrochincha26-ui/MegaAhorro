package com.flavia.megaahorro.data.repository

import com.flavia.megaahorro.data.remote.UpcClient

data class ProductoApi(

    val nombre: String,
    val categoria: String,
    val proveedor: String,
    val descripcion: String

)

class UpcRepository {

    suspend fun buscarProducto(codigo: String): ProductoApi? {

        return try {

            val respuesta = UpcClient.api.buscarProducto(codigo)

            if (respuesta.items.isEmpty()) {
                null
            } else {

                val producto = respuesta.items.first()

                ProductoApi(

                    nombre = producto.title,
                    categoria = producto.category,
                    proveedor = producto.brand,
                    descripcion = producto.description ?: ""

                )

            }

        } catch (e: Exception) {

            null

        }

    }

}