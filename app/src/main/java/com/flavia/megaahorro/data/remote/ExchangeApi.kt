package com.flavia.megaahorro.data.remote


import retrofit2.http.GET

interface ExchangeApi {

    @GET("v6/e7d05774d4377015db1614fa/latest/USD")
    suspend fun obtenerTipoCambio(): ExchangeResponse

}