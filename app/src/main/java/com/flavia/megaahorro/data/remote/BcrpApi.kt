package com.flavia.megaahorro.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path

data class BcrpResponse(
    val periods: List<BcrpPeriod>?
)

data class BcrpPeriod(
    val name: String,
    val values: List<String>
)

interface BcrpApi {
    @GET("estadisticas/series/api/{serie}/json")
    suspend fun obtenerSerie(
        @Path("serie") serie: String
    ): BcrpResponse
}

object BcrpClient {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://estadisticas.bcrp.gob.pe/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val api: BcrpApi = retrofit.create(BcrpApi::class.java)
}