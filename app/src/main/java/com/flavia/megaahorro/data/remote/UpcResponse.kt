package com.flavia.megaahorro.data.remote

data class UpcResponse(

    val code:String,

    val items:List<UpcProducto>

)

data class UpcProducto(

    val title:String,

    val brand:String,

    val category:String,

    val description:String?

)