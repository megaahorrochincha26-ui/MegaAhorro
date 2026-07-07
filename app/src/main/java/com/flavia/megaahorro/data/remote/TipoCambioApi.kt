package com.flavia.megaahorro.data.remote

import retrofit2.http.GET
import retrofit2.http.Header

interface TipoCambioApi {

    @GET("v2/sunat/tipo-cambio")
    suspend fun obtenerTipoCambio(

        @Header("Authorization")
        token: String

    ): TipoCambioResponse

}