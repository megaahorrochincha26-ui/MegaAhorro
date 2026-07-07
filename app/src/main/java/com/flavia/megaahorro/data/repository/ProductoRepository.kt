package com.flavia.megaahorro.data.repository

import android.content.Context
import com.flavia.megaahorro.data.local.DatabaseProvider
import com.flavia.megaahorro.data.local.entity.ProductoEntity
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.*

class ProductoRepository(context: Context) {

    private val dao = DatabaseProvider
        .getDatabase(context)
        .productoDao()

    private val firestore = FirebaseFirestore.getInstance()
    private val database = FirebaseDatabase.getInstance().reference.child("productos")
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    fun obtenerProductos(): Flow<List<ProductoEntity>> {
        sincronizarEnTiempoReal()
        return dao.obtenerProductos()
    }

    private fun sincronizarEnTiempoReal() {
        database.addValueEventListener(object : com.google.firebase.database.ValueEventListener {
            override fun onDataChange(snapshot: com.google.firebase.database.DataSnapshot) {
                val lista = mutableListOf<ProductoEntity>()
                for (prodSnapshot in snapshot.children) {
                    prodSnapshot.getValue(ProductoEntity::class.java)?.let {
                        lista.add(it)
                    }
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

    suspend fun obtenerPorId(id: String): ProductoEntity? {
        return dao.obtenerProducto(id)
    }
    suspend fun buscarPorCodigo(codigo: String): ProductoEntity? {
        return dao.buscarPorCodigo(codigo)
    }
    suspend fun guardar(producto: ProductoEntity) {
        dao.insertar(producto)
        try {
            firestore.collection("productos")
                .document(producto.id)
                .set(producto)
                .await()
            database.child(producto.id).setValue(producto).await()
        } catch (e: Exception) { }
    }

    suspend fun actualizar(producto: ProductoEntity) {
        dao.actualizar(producto)
        try {
            firestore.collection("productos")
                .document(producto.id)
                .set(producto)
                .await()
            database.child(producto.id).setValue(producto).await()
        } catch (e: Exception) { }
    }

    suspend fun eliminar(producto: ProductoEntity) {
        dao.eliminar(producto)
        try {
            firestore.collection("productos")
                .document(producto.id)
                .delete()
                .await()
            database.child(producto.id).removeValue().await()
        } catch (e: Exception) { }
    }
    suspend fun existeCodigo(codigo: String): Boolean {

        return dao.existeCodigo(codigo) > 0

    }
    suspend fun existeCodigo(codigo: String, id: String): Boolean {

        return dao.existeCodigo(codigo, id) > 0
    }
}