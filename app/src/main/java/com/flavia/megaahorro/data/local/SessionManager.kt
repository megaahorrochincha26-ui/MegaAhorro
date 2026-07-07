package com.flavia.megaahorro.data.local

import android.content.Context

class SessionManager(context: Context) {

    private val prefs =
        context.getSharedPreferences("megaahorro_session", Context.MODE_PRIVATE)

    fun guardarCredenciales(
        correo: String,
        password: String,
        recordar: Boolean
    ) {

        prefs.edit()
            .putString("password_$correo", password)
            .putBoolean("recordar_$correo", recordar)
            .apply()

    }

    fun borrarCredenciales(correo: String) {

        prefs.edit()
            .remove("password_$correo")
            .remove("recordar_$correo")
            .apply()

    }

    fun obtenerCorreo(): String {

        return prefs.getString("correo", "") ?: ""

    }

    fun obtenerPassword(): String {

        return prefs.getString("password", "") ?: ""

    }

    fun recordarSesion(): Boolean {

        return prefs.getBoolean("recordar", false)

    }
    fun existeCorreo(correo: String): Boolean {

        return prefs.contains("password_$correo")

    }

    fun obtenerPassword(correo: String): String {

        return prefs.getString("password_$correo", "") ?: ""

    }

}