package com.flavia.megaahorro.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface UpcItemApi {

    @GET("prod/trial/lookup")
    suspend fun buscarProducto(

        @Query("upc") upc: String

    ): UpcResponse

}