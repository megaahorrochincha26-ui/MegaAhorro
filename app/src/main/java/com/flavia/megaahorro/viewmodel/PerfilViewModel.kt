package com.flavia.megaahorro.viewmodel

import android.app.Application
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class PerfilViewModel(application: Application) : AndroidViewModel(application) {

    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()
    private val dbRef = FirebaseDatabase.getInstance().reference

    var nombre by mutableStateOf("")
    var apellido by mutableStateOf("")
    var correo by mutableStateOf("")
    var telefono by mutableStateOf("")
    var rol by mutableStateOf("")
    var avatarUrl by mutableStateOf("")

    var passwordActual by mutableStateOf("")
    var passwordNueva by mutableStateOf("")
    var passwordConfirmar by mutableStateOf("")

    var mensaje by mutableStateOf("")
    var mensajePassword by mutableStateOf("")
    var cargando by mutableStateOf(false)
    var editando by mutableStateOf(false)

    // Lista de avatares predeterminados profesionales y felices (DiceBear)
    val avataresDisponibles = listOf(
        "https://api.dicebear.com/7.x/avataaars/png?seed=Felix&mouth=smile&eyebrows=default",
        "https://api.dicebear.com/7.x/avataaars/png?seed=Aneka&mouth=smile&eyebrows=default",
        "https://api.dicebear.com/7.x/avataaars/png?seed=Jasper&mouth=smile&eyebrows=default",
        "https://api.dicebear.com/7.x/avataaars/png?seed=Sasha&mouth=smile&eyebrows=default",
        "https://api.dicebear.com/7.x/avataaars/png?seed=Milo&mouth=smile&eyebrows=default",
        "https://api.dicebear.com/7.x/avataaars/png?seed=Luna&mouth=smile&eyebrows=default",
        "https://api.dicebear.com/7.x/avataaars/png?seed=Coco&mouth=smile&eyebrows=default",
        "https://api.dicebear.com/7.x/avataaars/png?seed=Toby&mouth=smile&eyebrows=default",
        "https://api.dicebear.com/7.x/avataaars/png?seed=Buster&mouth=smile&eyebrows=default",
        "https://api.dicebear.com/7.x/avataaars/png?seed=Zoe&mouth=smile&eyebrows=default",
        "https://api.dicebear.com/7.x/avataaars/png?seed=Leo&mouth=smile&eyebrows=default",
        "https://api.dicebear.com/7.x/avataaars/png?seed=Mia&mouth=smile&eyebrows=default"
    )

    init {
        cargarPerfil()
    }

    fun cargarPerfil() {

        val uid = auth.currentUser?.uid ?: run {
            // Si no hay usuario, limpiamos todo para evitar que se vea el anterior
            nombre = ""
            apellido = ""
            correo = ""
            telefono = ""
            avatarUrl = "default"
            return
        }
        correo = auth.currentUser?.email ?: ""

        viewModelScope.launch {
            try {
                val doc = firestore.collection("usuarios").document(uid).get().await()
                nombre = doc.getString("nombre") ?: ""
                apellido = doc.getString("apellido") ?: ""
                rol = doc.getString("rol") ?: ""
                avatarUrl = doc.getString("avatar") ?: "default"
                // Intentar cargar teléfono de usuarios primero (más fiable para admin)
                telefono = doc.getString("telefono") ?: ""

                // Si no está en usuarios y es trabajador, buscar en su tabla específica
                if (telefono.isEmpty() && (rol == "trabajador" || rol == "admin")) {
                    val docTrabajador = firestore.collection("trabajadores").document(uid).get().await()
                    if (docTrabajador.exists()) {
                        telefono = docTrabajador.getString("telefono") ?: ""
                    }
                }
            } catch (e: Exception) {
                mensaje = "No se pudo cargar el perfil."
            }
        }
    }

    fun seleccionarAvatar(url: String) {
        val uid = auth.currentUser?.uid ?: return
        cargando = true
        
        viewModelScope.launch {
            try {
                // 1. Actualizar en Usuarios (Firestore y RTDB)
                firestore.collection("usuarios").document(uid).update("avatar", url).await()
                dbRef.child("usuarios").child(uid).child("avatar").setValue(url).await()
                
                // 2. Actualizar en Trabajadores si existe
                val docTrabajador = firestore.collection("trabajadores").document(uid).get().await()
                if (docTrabajador.exists()) {
                    firestore.collection("trabajadores").document(uid).update("avatarUrl", url).await()
                    dbRef.child("trabajadores").child(uid).child("avatarUrl").setValue(url).await()
                }

                avatarUrl = url
                mensaje = "Avatar actualizado correctamente."
            } catch (e: Exception) {
                mensaje = "Error al actualizar avatar."
            } finally {
                cargando = false
            }
        }
    }

    fun guardarCambios() {

        if (nombre.isBlank() || apellido.isBlank()) {
            mensaje = "Nombre y apellido no pueden estar vacíos."
            return
        }

        if (telefono.isNotEmpty() && (telefono.length != 9 || !telefono.startsWith("9"))) {
            mensaje = "El teléfono debe tener 9 dígitos y empezar con 9."
            return
        }

        val uid = auth.currentUser?.uid ?: return
        cargando = true

        viewModelScope.launch {
            try {

                firestore.collection("usuarios").document(uid)
                    .update(
                        mapOf(
                            "nombre" to nombre,
                            "apellido" to apellido,
                            "telefono" to telefono
                        )
                    ).await()

                // Si tiene documento de trabajador, también actualiza ahí
                val docTrabajador = firestore.collection("trabajadores").document(uid).get().await()
                if (docTrabajador.exists()) {
                    firestore.collection("trabajadores").document(uid)
                        .update(
                            mapOf(
                                "nombres" to nombre,
                                "apellidos" to apellido,
                                "telefono" to telefono
                            )
                        ).await()
                }

                cargando = false
                editando = false
                mensaje = "Perfil actualizado correctamente."

            } catch (e: Exception) {
                cargando = false
                mensaje = e.message ?: "Error al actualizar el perfil."
            }
        }
    }

    fun cambiarPassword() {

        if (passwordActual.isBlank() || passwordNueva.isBlank()) {
            mensajePassword = "Complete ambos campos de contraseña."
            return
        }

        if (passwordNueva.length < 6) {
            mensajePassword = "La nueva contraseña debe tener mínimo 6 caracteres."
            return
        }

        if (passwordNueva != passwordConfirmar) {
            mensajePassword = "Las contraseñas no coinciden."
            return
        }

        val user = auth.currentUser ?: return
        val credencial = com.google.firebase.auth.EmailAuthProvider
            .getCredential(correo, passwordActual)

        cargando = true

        user.reauthenticate(credencial)
            .addOnSuccessListener {
                user.updatePassword(passwordNueva)
                    .addOnSuccessListener {
                        cargando = false
                        mensajePassword = "Contraseña actualizada correctamente."
                        passwordActual = ""
                        passwordNueva = ""
                        passwordConfirmar = ""
                    }
                    .addOnFailureListener {
                        cargando = false
                        mensajePassword = it.message ?: "Error al actualizar la contraseña."
                    }
            }
            .addOnFailureListener {
                cargando = false
                mensajePassword = "La contraseña actual es incorrecta."
            }
    }

    fun cerrarSesion() {
        auth.signOut()
    }
}