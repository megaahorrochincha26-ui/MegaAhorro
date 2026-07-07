package com.flavia.megaahorro.data.repository

import android.content.Context
import com.flavia.megaahorro.data.local.DatabaseProvider
import com.flavia.megaahorro.data.local.entity.ProveedorEntity
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.*

class ProveedorRepository(context: Context) {

    private val dao = DatabaseProvider.getDatabase(context).proveedorDao()
    private val firestore = FirebaseFirestore.getInstance()
    private val dbRef = FirebaseDatabase.getInstance().reference
    private val database = dbRef.child("proveedores")
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    fun obtenerProveedores(): Flow<List<ProveedorEntity>> {
        sincronizarEnTiempoReal()
        return dao.obtenerProveedores()
    }

    private fun sincronizarEnTiempoReal() {
        database.addValueEventListener(object : com.google.firebase.database.ValueEventListener {
            override fun onDataChange(snapshot: com.google.firebase.database.DataSnapshot) {
                val lista = mutableListOf<ProveedorEntity>()
                for (snapshotProv in snapshot.children) {
                    snapshotProv.getValue(ProveedorEntity::class.java)?.let { lista.add(it) }
                }
                if (lista.isNotEmpty()) {
                    scope.launch {
                        dao.eliminarTodos()
                        dao.insertarTodos(lista)
                    }
                }
            }
            override fun onCancelled(error: com.google.firebase.database.DatabaseError) { }
        })
    }

    suspend fun guardar(proveedor: ProveedorEntity) {
        dao.insertar(proveedor)
        try {
            firestore.collection("proveedores").document(proveedor.id).set(proveedor).await()
            database.child(proveedor.id).setValue(proveedor).await()
        } catch (_: Exception) { }
    }

    suspend fun actualizar(proveedor: ProveedorEntity) {
        dao.actualizar(proveedor)
        try {
            firestore.collection("proveedores").document(proveedor.id).set(proveedor).await()
            database.child(proveedor.id).setValue(proveedor).await()
        } catch (_: Exception) { }
    }

    suspend fun eliminar(proveedor: ProveedorEntity) {
        dao.eliminar(proveedor)
        try {
            firestore.collection("proveedores").document(proveedor.id).delete().await()
            database.child(proveedor.id).removeValue().await()
        } catch (_: Exception) { }
    }
}
