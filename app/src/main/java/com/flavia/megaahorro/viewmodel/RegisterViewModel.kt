package com.flavia.megaahorro.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.flavia.megaahorro.data.repository.RegisterRepository

class RegisterViewModel:ViewModel(){

    private val repository=RegisterRepository()

    var nombre by mutableStateOf("")

    var apellido by mutableStateOf("")

    var correo by mutableStateOf("")

    var password by mutableStateOf("")

    var confirmar by mutableStateOf("")

    var mensaje by mutableStateOf("")

    var cargando by mutableStateOf(false)

    fun registrar(

        onSuccess:()->Unit

    ){

        if(nombre.isBlank()){

            mensaje="Ingrese el nombre"

            return

        }

        if(apellido.isBlank()){

            mensaje="Ingrese el apellido"

            return

        }

        if(correo.isBlank()){

            mensaje="Ingrese el correo"

            return

        }

        if(password.length<6){

            mensaje="La contraseña debe tener mínimo 6 caracteres"

            return

        }

        if(password!=confirmar){

            mensaje="Las contraseñas no coinciden"

            return

        }

        cargando=true

        repository.registrarAdmin(

            nombre,

            apellido,

            correo,

            password,

            {

                cargando=false

                onSuccess()

            },

            {

                cargando=false

                mensaje=it

            }

        )

    }

}