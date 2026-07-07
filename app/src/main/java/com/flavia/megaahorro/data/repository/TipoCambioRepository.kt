package com.flavia.megaahorro.data.repository

import com.flavia.megaahorro.data.remote.ExchangeClient

class TipoCambioRepository {

    suspend fun obtenerPrecioDolar(): Double? {

        return try {

            val respuesta = ExchangeClient.api.obtenerTipoCambio()

            respuesta.rates.pen

        } catch (e: Exception) {

            e.printStackTrace()

            null

        }

    }

}