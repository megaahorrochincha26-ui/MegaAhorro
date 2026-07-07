package com.flavia.megaahorro.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object TipoCambioClient {

    private val retrofit = Retrofit.Builder()

        .baseUrl("https://api.apis.net.pe/")

        .addConverterFactory(GsonConverterFactory.create())

        .build()

    val api = retrofit.create(TipoCambioApi::class.java)

}