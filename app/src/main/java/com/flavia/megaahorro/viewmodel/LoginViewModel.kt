package com.flavia.megaahorro.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.flavia.megaahorro.data.local.SessionManager
import com.flavia.megaahorro.data.repository.AuthRepository

class LoginViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AuthRepository()
    private val sessionManager = SessionManager(application)

    var correo by mutableStateOf("")
    var password by mutableStateOf("")
    var recordar by mutableStateOf(false)
    var cargando by mutableStateOf(false)
    var mensaje by mutableStateOf("")

    fun actualizarCorreo(valor: String) {

        correo = valor

        if (sessionManager.existeCorreo(valor)) {

            password = sessionManager.obtenerPassword(valor)
            recordar = true

        } else {

            password = ""
            recordar = false

        }

    }

    fun login(onSuccess: (rol: String) -> Unit) {

        if (correo.isBlank()) {
            mensaje = "Ingrese el correo"
            return
        }

        if (password.isBlank()) {
            mensaje = "Ingrese la contraseña"
            return
        }

        cargando = true

        repository.login(
            correo,
            password,
            { rol ->

                cargando = false

                if (recordar) {

                    sessionManager.guardarCredenciales(
                        correo,
                        password,
                        true
                    )

                } else {

                    sessionManager.borrarCredenciales(correo)

                }

                onSuccess(rol)

            },
            {
                cargando = false
                mensaje = it
            }
        )

    }

    fun recuperarPassword() {

        if (correo.isBlank()) {
            mensaje = "Ingrese su correo para recuperar la contraseña."
            return
        }

        repository.recuperarPassword(
            correo,
            onSuccess = {
                mensaje = "Te enviamos un correo para restablecer tu contraseña."
            },
            onError = {
                mensaje = it
            }
        )

    }
    fun limpiarFormulario() {

        correo = ""
        password = ""
        recordar = false
        mensaje = ""
        cargando = false

    }

}