package com.flavia.megaahorro.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object UpcClient {

    val api: UpcItemApi =
        Retrofit.Builder()
            .baseUrl("https://api.upcitemdb.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(UpcItemApi::class.java)

}