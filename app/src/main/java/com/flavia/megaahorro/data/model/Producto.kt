package com.flavia.megaahorro.data.model

data class Producto(

    val id:String="",

    val codigo:String="",

    val nombre:String="",

    val categoria:String="",

    val descripcion:String="",

    val precioCompra:Double=0.0,

    val stock:Int=0,

    val stockMinimo:Int=0,

    val proveedor:String="",

    val fechaRegistro:Long=System.currentTimeMillis()

)