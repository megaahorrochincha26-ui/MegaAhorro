package com.flavia.megaahorro.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.flavia.megaahorro.data.local.entity.TrabajadorEntity
import com.flavia.megaahorro.data.repository.TrabajadorRepository
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class TrabajadorViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = TrabajadorRepository(application)

    var trabajadores by mutableStateOf<List<TrabajadorEntity>>(emptyList())

    var nombres by mutableStateOf("")
    var apellidos by mutableStateOf("")
    var dni by mutableStateOf("")
    var telefono by mutableStateOf("")
    var correo by mutableStateOf("")
    var direccion by mutableStateOf("")
    var password by mutableStateOf("")

    var buscando by mutableStateOf("")
    var mensaje by mutableStateOf("")
    var cargando by mutableStateOf(false)
    // Agregar junto a las demás variables de estado:
    var rol by mutableStateOf("trabajador")   // "admin" o "trabajador"

    private var trabajadorEditandoId: String? = null

    var mostrarDialogoEliminar by mutableStateOf(false)
    var trabajadorAEliminar by mutableStateOf<TrabajadorEntity?>(null)

    init {
        viewModelScope.launch {
            repository.obtenerTrabajadores().collectLatest {
                trabajadores = it
            }
        }
    }

    fun cargarTrabajador(id: String) {
        viewModelScope.launch {
            val t = repository.obtenerPorId(id) ?: return@launch
            trabajadorEditandoId = t.id
            nombres = t.nombres
            apellidos = t.apellidos
            dni = t.dni
            telefono = t.telefono
            correo = t.correo
            direccion = t.direccion
            rol = t.rol
        }
    }

    fun guardarTrabajador(onSuccess: () -> Unit) {

        if (nombres.isBlank() || apellidos.isBlank() || dni.isBlank() ||
            telefono.isBlank() || correo.isBlank() || direccion.isBlank()) {
            mensaje = "Complete todos los campos."
            return
        }

        if (dni.length != 8) {
            mensaje = "El DNI debe tener 8 dígitos."
            return
        }

        if (telefono.length != 9 || !telefono.startsWith("9")) {
            mensaje = "El teléfono debe tener 9 dígitos y empezar con 9."
            return
        }

        // Solo se pide password al crear un trabajador nuevo
        if (trabajadorEditandoId == null && password.length < 6) {
            mensaje = "La contraseña debe tener mínimo 6 caracteres."
            return
        }

        cargando = true

        viewModelScope.launch {

            if (trabajadorEditandoId == null) {

                if (repository.existeCorreo(correo)) {
                    mensaje = "Ya existe un trabajador con ese correo."
                    cargando = false
                    return@launch
                }

                val resultado = repository.registrarTrabajador(
                    nombres = nombres,
                    apellidos = apellidos,
                    dni = dni,
                    telefono = telefono,
                    correo = correo,
                    direccion = direccion,
                    rol = rol,
                    password = password
                )

                cargando = false

                resultado.onSuccess {
                    mensaje = "Trabajador registrado correctamente."
                    limpiar()
                    onSuccess()
                }.onFailure {
                    mensaje = it.message ?: "Error al registrar trabajador."
                }

            } else {

                val actual = repository.obtenerPorId(trabajadorEditandoId!!)
                val actualizado = TrabajadorEntity(
                    id = trabajadorEditandoId!!,
                    nombres = nombres,
                    apellidos = apellidos,
                    dni = dni,
                    telefono = telefono,
                    correo = correo,
                    direccion = direccion,
                    rol = rol,
                    estado = actual?.estado ?: true,
                    eliminado = actual?.eliminado ?: false,
                    fechaRegistro = actual?.fechaRegistro ?: System.currentTimeMillis()
                )

                repository.actualizar(actualizado)
                cargando = false
                mensaje = "Trabajador actualizado correctamente."
                limpiar()
                onSuccess()

            }

        }

    }

    fun confirmarEliminar(trabajador: TrabajadorEntity) {
        trabajadorAEliminar = trabajador
        mostrarDialogoEliminar = true
    }

    fun toggleEstado(trabajador: TrabajadorEntity) {
        viewModelScope.launch {
            repository.actualizar(trabajador.copy(estado = !trabajador.estado))
        }
    }

    fun eliminarConfirmado() {
        viewModelScope.launch {
            trabajadorAEliminar?.let {
                repository.eliminar(it)
            }
            trabajadorAEliminar = null
            mostrarDialogoEliminar = false
        }
    }

    fun cancelarEliminar() {
        trabajadorAEliminar = null
        mostrarDialogoEliminar = false
    }

    fun limpiar() {
        trabajadorEditandoId = null
        nombres = ""
        apellidos = ""
        dni = ""
        telefono = ""
        correo = ""
        direccion = ""
        password = ""
        mensaje = ""
        rol = "trabajador"
    }
}