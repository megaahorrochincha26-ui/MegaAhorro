package com.flavia.megaahorro.data.repository

import android.content.Context
import com.flavia.megaahorro.data.local.DatabaseProvider
import com.flavia.megaahorro.data.local.entity.MovimientoEntity
import com.flavia.megaahorro.data.local.entity.ProductoEntity
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.*

class MovimientoRepository(context: Context) {

    private val movimientoDao = DatabaseProvider.getDatabase(context).movimientoDao()
    private val productoDao = DatabaseProvider.getDatabase(context).productoDao()
    private val firestore = FirebaseFirestore.getInstance()
    private val dbRef = FirebaseDatabase.getInstance().reference
    private val database = dbRef.child("movimientos")
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    fun obtenerMovimientos(): Flow<List<MovimientoEntity>> {
        sincronizarEnTiempoReal()
        return movimientoDao.obtenerMovimientos()
    }

    private fun sincronizarEnTiempoReal() {
        database.addValueEventListener(object : com.google.firebase.database.ValueEventListener {
            override fun onDataChange(snapshot: com.google.firebase.database.DataSnapshot) {
                val lista = mutableListOf<MovimientoEntity>()
                for (movSnapshot in snapshot.children) {
                    movSnapshot.getValue(MovimientoEntity::class.java)?.let {
                        lista.add(it)
                    }
                }
                scope.launch {
                    movimientoDao.eliminarTodos()
                    if (lista.isNotEmpty()) {
                        movimientoDao.insertarTodos(lista)
                    }
                }
            }
            override fun onCancelled(error: com.google.firebase.database.DatabaseError) { }
        })
    }

    suspend fun eliminarTodosLosMovimientos(): Result<Unit> {
        return try {
            // 1. Borrar en Realtime Database
            database.removeValue().await()
            
            // 2. Borrar en Firestore (requiere borrar documento por documento en colecciones)
            val batch = firestore.batch()
            val snapshot = firestore.collection("movimientos").get().await()
            for (doc in snapshot.documents) {
                batch.delete(doc.reference)
            }
            batch.commit().await()
            
            // La base de datos local se limpia sola gracias al listener de sync
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Registra el movimiento Y actualiza el stock del producto en una sola operación
    suspend fun registrarMovimiento(
        movimiento: MovimientoEntity
    ): Result<ProductoEntity> {

        return try {

            val producto = productoDao.obtenerProducto(movimiento.productoId)
                ?: return Result.failure(Exception("El producto ya no existe."))

            val nuevoStock = if (movimiento.tipo == "entrada") {
                producto.stock + movimiento.cantidad
            } else {
                producto.stock - movimiento.cantidad
            }

            if (nuevoStock < 0) {
                return Result.failure(Exception("No hay suficiente stock para esta salida."))
            }

            val productoActualizado = producto.copy(stock = nuevoStock)

            // 1. Actualiza stock localmente, Firestore y Realtime Database
            productoDao.actualizar(productoActualizado)
            try {
                firestore.collection("productos")
                    .document(productoActualizado.id)
                    .set(productoActualizado)
                    .await()
                dbRef.child("productos").child(productoActualizado.id).setValue(productoActualizado).await()
            } catch (_: Exception) { }

            // 2. Guarda el movimiento localmente, Firestore y Realtime Database
            movimientoDao.insertar(movimiento)
            try {
                firestore.collection("movimientos")
                    .document(movimiento.id)
                    .set(movimiento)
                    .await()
                dbRef.child("movimientos").child(movimiento.id).setValue(movimiento).await()
            } catch (_: Exception) { }

            Result.success(productoActualizado)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
