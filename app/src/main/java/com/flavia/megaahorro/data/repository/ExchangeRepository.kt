package com.flavia.megaahorro.data.repository

import com.flavia.megaahorro.data.remote.ExchangeClient

class ExchangeRepository {

    suspend fun obtenerTipoCambio(): Pair<Double, Double>? {

        return try {

            val response = ExchangeClient.api.obtenerTipoCambio()

            val venta = response.rates.pen
            val compra = venta - 0.03

            Pair(compra, venta)

        } catch (e: Exception) {

            null

        }

    }

}