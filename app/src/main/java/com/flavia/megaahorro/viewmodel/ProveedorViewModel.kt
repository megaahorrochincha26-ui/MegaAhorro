package com.flavia.megaahorro.viewmodel

import android.app.Application
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.flavia.megaahorro.data.local.entity.ProveedorEntity
import com.flavia.megaahorro.data.repository.ProveedorRepository
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.UUID

class ProveedorViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ProveedorRepository(application)
    var proveedores by mutableStateOf<List<ProveedorEntity>>(emptyList())

    // Campos formulario
    var nombre by mutableStateOf("")
    var ruc by mutableStateOf("")
    var telefono by mutableStateOf("")
    var correo by mutableStateOf("")
    var direccion by mutableStateOf("")
    var mensaje by mutableStateOf("")
    var cargando by mutableStateOf(false)

    init {
        viewModelScope.launch {
            repository.obtenerProveedores().collectLatest { proveedores = it }
        }
    }

    fun guardarProveedor(onSuccess: () -> Unit) {
        if (nombre.isBlank() || ruc.isBlank()) {
            mensaje = "Nombre y RUC son obligatorios"
            return
        }
        cargando = true
        viewModelScope.launch {
            val p = ProveedorEntity(
                id = UUID.randomUUID().toString(),
                nombre = nombre,
                ruc = ruc,
                telefono = telefono,
                correo = correo,
                direccion = direccion
            )
            repository.guardar(p)
            cargando = false
            limpiar()
            onSuccess()
        }
    }

    private fun limpiar() {
        nombre = ""
        ruc = ""
        telefono = ""
        correo = ""
        direccion = ""
    }
}
