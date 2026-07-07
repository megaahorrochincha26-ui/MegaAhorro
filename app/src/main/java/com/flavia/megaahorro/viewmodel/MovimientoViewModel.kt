package com.flavia.megaahorro.viewmodel

import android.app.Application
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.flavia.megaahorro.data.local.entity.MovimientoEntity
import com.flavia.megaahorro.data.local.entity.ProductoEntity
import com.flavia.megaahorro.data.repository.MovimientoRepository
import com.flavia.megaahorro.data.repository.ProductoRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.UUID
import com.flavia.megaahorro.utils.MailSender
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class MovimientoViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = MovimientoRepository(application)
    private val productoRepository = ProductoRepository(application)
    private val firestore = FirebaseFirestore.getInstance()

    var movimientos by mutableStateOf<List<MovimientoEntity>>(emptyList())
    var productos by mutableStateOf<List<ProductoEntity>>(emptyList())

    private var nombreResponsable = "Usuario"

    // Campos del formulario
    var productoSeleccionado by mutableStateOf<ProductoEntity?>(null)

    fun seleccionarProducto(producto: ProductoEntity) {
        productoSeleccionado = producto
        // Autocompletar proveedor al seleccionar producto (solo si es entrada)
        if (tipo == "entrada") {
            proveedor = producto.proveedor
        }
    }
    var tipo by mutableStateOf("entrada")   // "entrada" o "salida"
    var cantidad by mutableStateOf("")
    var motivo by mutableStateOf("")
    var proveedor by mutableStateOf("")
    var observacion by mutableStateOf("")

    var mensaje by mutableStateOf("")
    var cargando by mutableStateOf(false)

    var mostrarAlertaStock by mutableStateOf(false)
    var productoStockBajo by mutableStateOf<ProductoEntity?>(null)

    // Filtro de la lista
    var filtroTipo by mutableStateOf("todos")   // "todos", "entrada", "salida"

    init {
        // Cargar nombre del responsable actual desde Firestore
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        if (uid != null) {
            viewModelScope.launch {
                try {
                    val doc = firestore.collection("usuarios").document(uid).get().await()
                    val nombre = doc.getString("nombre") ?: ""
                    val apellido = doc.getString("apellido") ?: ""
                    nombreResponsable = "$nombre $apellido".trim().ifBlank { "Administrador" }
                } catch (_: Exception) {
                    nombreResponsable = FirebaseAuth.getInstance().currentUser?.email ?: "Administrador"
                }
            }
        }

        viewModelScope.launch {
            repository.obtenerMovimientos().collectLatest {
                movimientos = it
            }
        }
        viewModelScope.launch {
            productoRepository.obtenerProductos().collectLatest {
                productos = it
            }
        }
    }

    fun registrarMovimiento(onSuccess: () -> Unit) {

        val producto = productoSeleccionado
        if (producto == null) {
            mensaje = "Selecciona un producto."
            return
        }

        val cant = cantidad.toIntOrNull()
        if (cant == null || cant <= 0) {
            mensaje = "Ingresa una cantidad válida."
            return
        }

        if (tipo == "salida" && motivo.isBlank()) {
            mensaje = "Selecciona el motivo de la salida."
            return
        }

        val usuario = FirebaseAuth.getInstance().currentUser

        cargando = true

        viewModelScope.launch {

            val movimiento = MovimientoEntity(
                id = UUID.randomUUID().toString(),
                productoId = producto.id,
                productoNombre = producto.nombre,
                tipo = tipo,
                cantidad = cant,
                motivo = if (tipo == "salida") motivo else "",
                proveedor = if (tipo == "entrada") proveedor else "",
                observacion = observacion,
                responsableId = usuario?.uid ?: "",
                responsableNombre = nombreResponsable,
                fecha = System.currentTimeMillis()
            )

            val resultado = repository.registrarMovimiento(movimiento)

            cargando = false

            resultado.onSuccess { productoActualizado ->

                if (
                    tipo == "salida" &&
                    productoActualizado.stock <= productoActualizado.stockMinimo
                ) {
                    productoStockBajo = productoActualizado
                    mostrarAlertaStock = true
                }

                mensaje = "Movimiento registrado correctamente."
                limpiar()
                onSuccess()

            }.onFailure {
                mensaje = it.message ?: "Error al registrar el movimiento."
            }
        }
    }

    fun limpiar() {
        productoSeleccionado = null
        tipo = "entrada"
        cantidad = ""
        motivo = ""
        proveedor = ""
        observacion = ""
    }
    fun enviarAlertaStock(producto: ProductoEntity) {
        MailSender.sendStockAlert(
            producto = producto.nombre,
            codigo = producto.codigo,
            categoria = producto.categoria,
            proveedor = producto.proveedor,
            stock = producto.stock,
            stockMinimo = producto.stockMinimo
        ) { success, msg ->
            mensaje = msg
        }
    }

    fun eliminarTodosLosMovimientos() {
        cargando = true
        viewModelScope.launch {
            val resultado = repository.eliminarTodosLosMovimientos()
            cargando = false
            resultado.onSuccess {
                mensaje = "Todos los movimientos han sido eliminados."
            }.onFailure {
                mensaje = "Error al eliminar movimientos: ${it.message}"
            }
        }
    }
}
