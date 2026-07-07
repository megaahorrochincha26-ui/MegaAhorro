package com.flavia.megaahorro.data.repository

import com.flavia.megaahorro.data.remote.BcrpClient

data class TipoCambioBcrp(
    val compra: Double,
    val venta: Double,
    val fecha: String
)

class BcrpRepository {

    suspend fun obtenerTipoCambio(): Result<TipoCambioBcrp> {
        return try {
            val respuestaCompra = BcrpClient.api.obtenerSerie("PD04637PD")
            val respuestaVenta = BcrpClient.api.obtenerSerie("PD04638PD")

            val periodoCompra = respuestaCompra.periods
                ?.lastOrNull { it.values.firstOrNull() != "n.d." }

            val periodoVenta = respuestaVenta.periods
                ?.lastOrNull { it.values.firstOrNull() != "n.d." }

            val compra = periodoCompra?.values?.firstOrNull()?.toDoubleOrNull() ?: 0.0
            val venta = periodoVenta?.values?.firstOrNull()?.toDoubleOrNull() ?: 0.0
            val fecha = periodoVenta?.name ?: ""

            if (compra == 0.0 || venta == 0.0) {
                Result.failure(Exception("No se pudo obtener el tipo de cambio del BCRP."))
            } else {
                Result.success(TipoCambioBcrp(compra, venta, fecha))
            }

        } catch (e: Exception) {
            Result.failure(Exception("Error al conectar con el BCRP."))
        }
    }
}