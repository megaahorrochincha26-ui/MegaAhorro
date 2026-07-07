package com.flavia.megaahorro.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class AuthRepository {

    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    fun login(
        correo: String,
        password: String,
        onSuccess: (rol: String) -> Unit,
        onError: (String) -> Unit
    ) {

        auth.signInWithEmailAndPassword(correo, password)
            .addOnSuccessListener {

                val user = auth.currentUser

                if (user == null || !user.isEmailVerified) {
                    auth.signOut()
                    onError("Verifique su correo electrónico.")
                    return@addOnSuccessListener
                }

                // Consulta el rol y estado en Firestore
                firestore.collection("usuarios")
                    .document(user.uid)
                    .get()
                    .addOnSuccessListener { doc ->

                        if (!doc.exists()) {
                            auth.signOut()
                            onError("No se encontró información del usuario.")
                            return@addOnSuccessListener
                        }

                        val rol = doc.getString("rol") ?: "trabajador"

                        // Verificar estado y eliminación
                        firestore.collection("trabajadores")
                            .document(user.uid)
                            .get()
                            .addOnSuccessListener { trabajadorDoc ->
                                if (trabajadorDoc.exists()) {
                                    val eliminado = trabajadorDoc.getBoolean("eliminado") ?: false
                                    val activo = trabajadorDoc.getBoolean("estado") ?: true

                                    if (eliminado) {
                                        auth.signOut()
                                        onError("Esta cuenta fue eliminada.")
                                    } else if (!activo) {
                                        auth.signOut()
                                        onError("Cuenta desactivada temporalmente.")
                                    } else {
                                        onSuccess(rol)
                                    }
                                } else {
                                    // Si no está en trabajadores (ej. el admin inicial), permite entrar si existe en usuarios
                                    onSuccess(rol)
                                }
                            }
                            .addOnFailureListener {
                                // Si falla al buscar en trabajadores, verificamos si al menos es admin
                                if (rol == "admin") {
                                    onSuccess(rol)
                                } else {
                                    auth.signOut()
                                    onError("Error al verificar el estado de la cuenta.")
                                }
                            }

                    }
                    .addOnFailureListener {
                        auth.signOut()
                        onError("Error al obtener el rol del usuario.")
                    }

            }
            .addOnFailureListener {
                onError(it.message ?: "Error al iniciar sesión")
            }
    }
    fun recuperarPassword(
        correo: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        if (correo.isBlank()) {
            onError("Ingrese su correo para recuperar la contraseña.")
            return
        }

        auth.sendPasswordResetEmail(correo)
            .addOnSuccessListener {
                onSuccess()
            }
            .addOnFailureListener {
                onError(it.message ?: "No se pudo enviar el correo de recuperación.")
            }
    }
}