package com.flavia.megaahorro.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ExchangeClient {

    private val retrofit = Retrofit.Builder()
        .baseUrl("https://v6.exchangerate-api.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val api: ExchangeApi =
        retrofit.create(ExchangeApi::class.java)

}