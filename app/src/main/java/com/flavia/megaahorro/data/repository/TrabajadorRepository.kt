package com.flavia.megaahorro.data.repository

import android.content.Context
import com.flavia.megaahorro.data.local.DatabaseProvider
import com.flavia.megaahorro.data.local.entity.TrabajadorEntity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.*

class TrabajadorRepository(context: Context) {

    private val dao = DatabaseProvider
        .getDatabase(context)
        .trabajadorDao()

    private val firestore = FirebaseFirestore.getInstance()
    private val dbRef = FirebaseDatabase.getInstance().reference
    private val database = dbRef.child("trabajadores")
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    // Instancia secundaria de Auth para no cerrar la sesión del admin
    private val secondaryAuth: FirebaseAuth by lazy {
        val appName = "TrabajadorAuth"
        val app = com.google.firebase.FirebaseApp.getApps(context).find { it.name == appName }
            ?: com.google.firebase.FirebaseApp.initializeApp(
                context,
                com.google.firebase.FirebaseApp.getInstance().options,
                appName
            )
        FirebaseAuth.getInstance(app)
    }

    fun obtenerTrabajadores(): Flow<List<TrabajadorEntity>> {
        sincronizarEnTiempoReal()
        return dao.obtenerTrabajadores()
    }

    private fun sincronizarEnTiempoReal() {
        database.addValueEventListener(object : com.google.firebase.database.ValueEventListener {
            override fun onDataChange(snapshot: com.google.firebase.database.DataSnapshot) {
                val lista = mutableListOf<TrabajadorEntity>()
                for (trabSnapshot in snapshot.children) {
                    trabSnapshot.getValue(TrabajadorEntity::class.java)?.let {
                        lista.add(it)
                    }
                }
                if (lista.isNotEmpty()) {
                    scope.launch {
                        lista.forEach { dao.insertar(it) }
                    }
                }
            }
            override fun onCancelled(error: com.google.firebase.database.DatabaseError) { }
        })
    }

    suspend fun obtenerPorId(id: String): TrabajadorEntity? {
        return dao.obtenerPorId(id)
    }

    // Crea la cuenta en Firebase Auth + guarda datos en Firestore y Room
    suspend fun registrarTrabajador(
        nombres: String,
        apellidos: String,
        dni: String,
        telefono: String,
        correo: String,
        direccion: String,
        rol: String,
        password: String
    ): Result<TrabajadorEntity> {

        return try {

            val authResult = secondaryAuth
                .createUserWithEmailAndPassword(correo, password)
                .await()

            val uid = authResult.user?.uid
                ?: return Result.failure(Exception("No se pudo crear la cuenta"))

            authResult.user?.sendEmailVerification()?.await()

            val trabajador = TrabajadorEntity(
                id = uid,
                nombres = nombres,
                apellidos = apellidos,
                dni = dni,
                telefono = telefono,
                correo = correo,
                direccion = direccion,
                rol = rol,
                estado = true,
                fechaRegistro = System.currentTimeMillis()
            )

            val usuarioMap = mapOf(
                "uid" to uid,
                "nombre" to nombres,
                "apellido" to apellidos,
                "correo" to correo,
                "rol" to rol,
                "avatar" to "default",
                "estado" to "activo"
            )

            firestore.collection("usuarios").document(uid).set(usuarioMap).await()
            firestore.collection("trabajadores").document(uid).set(trabajador).await()
            
            // Sincronización con Realtime Database
            dbRef.child("usuarios").child(uid).setValue(usuarioMap).await()
            dbRef.child("trabajadores").child(uid).setValue(trabajador).await()

            // Limpiamos cualquier registro previo con este correo que esté marcado como eliminado
            dao.limpiarEliminadoPorCorreo(correo)

            dao.insertar(trabajador)
            secondaryAuth.signOut()

            Result.success(trabajador)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun actualizar(trabajador: TrabajadorEntity) {
        dao.actualizar(trabajador)
        try {
            firestore.collection("trabajadores")
                .document(trabajador.id)
                .set(trabajador)
                .await()
            dbRef.child("trabajadores").child(trabajador.id).setValue(trabajador).await()
        } catch (_: Exception) { }
    }

    suspend fun eliminar(trabajador: TrabajadorEntity) {
        val trabajadorEliminado = trabajador.copy(eliminado = true, estado = false)
        dao.actualizar(trabajadorEliminado)
        try {
            // Marcamos como eliminado en la nube para que el login lo detecte
            firestore.collection("trabajadores")
                .document(trabajador.id)
                .set(trabajadorEliminado)
                .await()
            
            dbRef.child("trabajadores").child(trabajador.id).setValue(trabajadorEliminado).await()
            
            // También actualizamos el estado en la colección de usuarios
            firestore.collection("usuarios").document(trabajador.id).update("estado", "eliminado").await()
            dbRef.child("usuarios").child(trabajador.id).child("estado").setValue("eliminado").await()

        } catch (_: Exception) { }
    }

    suspend fun existeCorreo(correo: String): Boolean {
        return dao.existeCorreo(correo) > 0
    }
}
