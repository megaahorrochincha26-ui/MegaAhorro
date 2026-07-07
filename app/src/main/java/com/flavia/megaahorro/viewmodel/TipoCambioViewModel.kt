package com.flavia.megaahorro.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.flavia.megaahorro.data.repository.TipoCambioRepository
import com.flavia.megaahorro.data.repository.BcrpRepository
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TipoCambioViewModel : ViewModel() {

    private val repository = TipoCambioRepository()
    private val bcrpRepository = BcrpRepository()  // ← nuevo

    // ExchangeRate (sin tocar)
    var precioDolar by mutableDoubleStateOf(0.0)
    var compra by mutableDoubleStateOf(0.0)
    var venta by mutableDoubleStateOf(0.0)
    var cargando by mutableStateOf(true)
    var error by mutableStateOf("")
    var ultimaActualizacion by mutableStateOf("")

    // BCRP (nuevo)
    var compraBcrp by mutableDoubleStateOf(0.0)
    var ventaBcrp by mutableDoubleStateOf(0.0)
    var fechaBcrp by mutableStateOf("")
    var cargandoBcrp by mutableStateOf(false)
    var errorBcrp by mutableStateOf("")

    init {
        obtenerTipoCambio()
        obtenerTipoCambioBcrp()  // ← nuevo
    }

    // ExchangeRate (sin tocar)
    fun obtenerTipoCambio() {
        viewModelScope.launch {
            cargando = true
            error = ""
            val precio = repository.obtenerPrecioDolar()
            if (precio != null) {
                precioDolar = precio
                compra = precio - 0.05
                venta = precio + 0.05
                val formato = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).apply {
                    timeZone = java.util.TimeZone.getTimeZone("America/Lima")
                }
                ultimaActualizacion = formato.format(Date())
            } else {
                error = "No se pudo obtener el tipo de cambio."
            }
            cargando = false
        }
    }

    // BCRP (nuevo)
    fun obtenerTipoCambioBcrp() {
        viewModelScope.launch {
            cargandoBcrp = true
            errorBcrp = ""
            val resultado = bcrpRepository.obtenerTipoCambio()
            resultado.onSuccess { tipoCambio ->
                compraBcrp = tipoCambio.compra
                ventaBcrp = tipoCambio.venta
                fechaBcrp = tipoCambio.fecha
            }.onFailure {
                errorBcrp = it.message ?: "Error al obtener datos del BCRP."
            }
            cargandoBcrp = false
        }
    }

    fun actualizar() {
        obtenerTipoCambio()
        obtenerTipoCambioBcrp()  // ← actualiza ambos
    }
}