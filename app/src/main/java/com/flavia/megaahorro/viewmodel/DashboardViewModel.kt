package com.flavia.megaahorro.viewmodel

import android.Manifest
import android.app.Application
import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.flavia.megaahorro.data.local.DatabaseProvider
import com.flavia.megaahorro.data.repository.MovimientoRepository
import com.flavia.megaahorro.data.repository.ProductoRepository
import com.flavia.megaahorro.data.repository.TrabajadorRepository
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.Calendar

class DashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val db = DatabaseProvider.getDatabase(application)
    private val productoDao = db.productoDao()
    private val trabajadorDao = db.trabajadorDao()
    private val movimientoDao = db.movimientoDao()
    
    private val productoRepo = ProductoRepository(application)
    private val trabajadorRepo = TrabajadorRepository(application)
    private val movimientoRepo = MovimientoRepository(application)

    var totalItems by mutableIntStateOf(0)
    var activos by mutableIntStateOf(0)
    var movimientosHoy by mutableIntStateOf(0)
    var criticos by mutableIntStateOf(0)

    init {
        viewModelScope.launch { productoRepo.obtenerProductos().collectLatest {} }
        viewModelScope.launch { trabajadorRepo.obtenerTrabajadores().collectLatest {} }
        viewModelScope.launch { movimientoRepo.obtenerMovimientos().collectLatest {} }

        viewModelScope.launch {
            productoDao.countProductos().collectLatest { totalItems = it }
        }
        viewModelScope.launch {
            trabajadorDao.countTrabajadoresActivos().collectLatest { activos = it }
        }
        viewModelScope.launch {
            val hoy = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
            movimientoDao.countMovimientosHoy(hoy).collectLatest { movimientosHoy = it }
        }
        viewModelScope.launch {
            combine(
                productoDao.countStockBajo(),
                productoDao.countAgotados()
            ) { bajo, agotados -> bajo + agotados }.collectLatest { criticos = it }
        }

        // VIGILANTE DE NOTIFICACIONES FLASH
        val uid = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid
        if (uid != null) {
            val firestore = com.google.firebase.firestore.FirebaseFirestore.getInstance()
            viewModelScope.launch {
                try {
                    val doc = firestore.collection("usuarios").document(uid).get().await()
                    val rol = doc.getString("rol") ?: ""
                    
                    if (rol == "admin") {
                        val rtdb = com.google.firebase.database.FirebaseDatabase.getInstance().reference.child("notificaciones_flash")
                        rtdb.addValueEventListener(object : com.google.firebase.database.ValueEventListener {
                            override fun onDataChange(snapshot: com.google.firebase.database.DataSnapshot) {
                                val producto = snapshot.child("producto").value as? String ?: return
                                val stock = snapshot.child("stock").value.toString()
                                val ts = snapshot.child("timestamp").value as? Long ?: 0
                                
                                if (System.currentTimeMillis() - ts < 10000) {
                                    mostrarNotificacionLocal(producto, stock)
                                }
                            }
                            override fun onCancelled(error: com.google.firebase.database.DatabaseError) {}
                        })
                    }
                } catch (_: Exception) {}
            }
        }
    }

    private fun mostrarNotificacionLocal(producto: String, stock: String) {
        val context = getApplication<Application>().applicationContext
        
        // Verificación explícita de permisos para evitar el error de compilación
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                return
            }
        }

        val builder = NotificationCompat.Builder(context, "STOCK_ALERTS")
            .setSmallIcon(android.R.drawable.stat_notify_error)
            .setContentTitle("⚠ Alerta de Stock Bajo")
            .setContentText("El producto $producto tiene solo $stock unidades.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)

        with(NotificationManagerCompat.from(context)) {
            try {
                notify(System.currentTimeMillis().toInt(), builder.build())
            } catch (_: SecurityException) {
                // El compilador exige manejar esta excepción o verificar el permiso
            } catch (_: Exception) {}
        }
    }
}
