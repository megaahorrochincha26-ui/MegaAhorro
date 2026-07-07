package com.flavia.megaahorro.viewmodel

import android.app.Application
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.flavia.megaahorro.data.local.entity.ProductoEntity
import com.flavia.megaahorro.data.repository.ProductoRepository
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.UUID
import com.flavia.megaahorro.data.repository.UpcRepository

import com.flavia.megaahorro.data.repository.ProveedorRepository

class ProductoViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ProductoRepository(application)
    private val upcRepository = UpcRepository()
    private val proveedorRepository = ProveedorRepository(application)

    fun procesarCodigoEscaneado(codigoEscaneado: String) {

        cargandoEscaneo = true
        mensajeEscaneo = ""

        viewModelScope.launch {

            val productoRoom = repository.buscarPorCodigo(codigoEscaneado)

            if (productoRoom != null) {

                productoEditandoId = productoRoom.id
                fechaRegistroOriginal = productoRoom.fechaRegistro

                codigo = productoRoom.codigo
                nombre = productoRoom.nombre
                categoria = productoRoom.categoria
                descripcion = productoRoom.descripcion
                proveedor = productoRoom.proveedor
                precioCompra = productoRoom.precioCompra.toString()
                stock = productoRoom.stock.toString()
                stockMinimo = productoRoom.stockMinimo.toString()

                mensajeEscaneo = "✅ Producto encontrado en MegaAhorro."

            } else {

                limpiar()

                codigo = codigoEscaneado

                val productoApi = upcRepository.buscarProducto(codigoEscaneado)

                if (productoApi != null) {

                    nombre = productoApi.nombre
                    categoria = productoApi.categoria
                    proveedor = productoApi.proveedor
                    descripcion = productoApi.descripcion

                    mensajeEscaneo = "✅ Producto encontrado en UPCitemDB."

                } else {

                    mensajeEscaneo = "⚠ Producto no encontrado. Complete los datos."

                }

            }

            cargandoEscaneo = false

        }

    }

    var productos by mutableStateOf<List<ProductoEntity>>(emptyList())
    var listaProveedores by mutableStateOf<List<String>>(emptyList())

    var codigo by mutableStateOf("")
    var nombre by mutableStateOf("")
    var categoria by mutableStateOf("")

    val proveedores = listOf(
        "Titi",
        "Jarussa",
        "Porcelain",
        "Externo"
    )

    val categorias = listOf(
        "Aseo",
        "Utilies Escolares",
        "Hogar",
        "Cumpleaños",
        "Maquillaje",
        "Plástico",
        "Variado"
    )

    var descripcion by mutableStateOf("")
    var proveedor by mutableStateOf("")
    var precioCompra by mutableStateOf("")
    var stock by mutableStateOf("")
    var stockMinimo by mutableStateOf("")
    var mensaje by mutableStateOf("")
    var buscando by mutableStateOf("")

    private var productoEditandoId: String? = null
    private var fechaRegistroOriginal: Long = System.currentTimeMillis()

    var mostrarDialogoEliminar by mutableStateOf(false)
    var productoAEliminar by mutableStateOf<ProductoEntity?>(null)

    // Agrega esto junto a las demás variables de estado
    var cargandoEscaneo by mutableStateOf(false)
    var mensajeEscaneo by mutableStateOf("")

    // Notificaciones de Stock
    var notificando by mutableStateOf(false)
    var mensajeNotificacion by mutableStateOf("")

    fun notificarAdminStockBajo(producto: ProductoEntity) {
        notificando = true
        
        // 1. Enviar Correo (Respaldo)
        com.flavia.megaahorro.utils.MailSender.sendStockAlert(
            producto = producto.nombre,
            codigo = producto.codigo,
            categoria = producto.categoria,
            proveedor = producto.proveedor,
            stock = producto.stock,
            stockMinimo = producto.stockMinimo
        ) { exito, error ->
            notificando = false
            mensajeNotificacion = if (exito) "Notificación enviada." else "Error correo: $error"
        }

        // 2. Notificación Push Instantánea (Vía Realtime Database)
        val dbRef = com.google.firebase.database.FirebaseDatabase.getInstance().reference
        val alertaMap = mapOf(
            "producto" to producto.nombre,
            "stock" to producto.stock,
            "timestamp" to System.currentTimeMillis()
        )
        dbRef.child("notificaciones_flash").setValue(alertaMap)
    }


    init {
        viewModelScope.launch {
            repository.obtenerProductos().collectLatest {
                productos = it
            }
        }
        viewModelScope.launch {
            proveedorRepository.obtenerProveedores().collectLatest { provs ->
                listaProveedores = if (provs.isEmpty()) {
                    proveedores
                } else {
                    provs.map { it.nombre }
                }
            }
        }
    }
    fun cargarProducto(id: String) {
        viewModelScope.launch {

            val producto = repository.obtenerPorId(id) ?: return@launch

            productoEditandoId = producto.id
            fechaRegistroOriginal = producto.fechaRegistro

            codigo = producto.codigo
            nombre = producto.nombre
            categoria = producto.categoria
            descripcion = producto.descripcion
            proveedor = producto.proveedor
            precioCompra = producto.precioCompra.toString()
            stock = producto.stock.toString()
            stockMinimo = producto.stockMinimo.toString()
        }
    }

    fun guardarProducto(onSuccess: () -> Unit) {
        mensaje = ""
        // ... validaciones existentes ...

        if (codigo.isBlank()) {
            mensaje = "Ingrese el código del producto"
            return
        }

        if (nombre.isBlank()) {
            mensaje = "Ingrese el nombre del producto"
            return
        }

        if (categoria.isBlank()) {
            mensaje = "Seleccione una categoría"
            return
        }

        if (descripcion.isBlank()) {
            mensaje = "Ingrese la descripción"
            return
        }

        if (proveedor.isBlank()) {
            mensaje = "Ingrese el proveedor"
            return
        }

        if (precioCompra.isBlank()) {
            mensaje = "Ingrese el precio de compra"
            return
        }

        if (stock.isBlank()) {
            mensaje = "Ingrese el stock"
            return
        }

        if (stockMinimo.isBlank()) {
            mensaje = "Ingrese el stock mínimo"
            return
        }

        val precio = precioCompra.toDoubleOrNull()

        if (precio == null || precio <= 0) {
            mensaje = "El precio debe ser mayor que 0"
            return
        }

        val stockActual = stock.toIntOrNull()

        if (stockActual == null || stockActual < 0) {
            mensaje = "El stock es inválido"
            return
        }

        val minimo = stockMinimo.toIntOrNull()

        if (minimo == null || minimo < 0) {
            mensaje = "El stock mínimo es inválido"
            return
        }

        if (minimo > stockActual) {
            mensaje = "El stock mínimo no puede ser mayor que el stock"
            return
        }

        viewModelScope.launch {

            if (productoEditandoId == null) {

                if (repository.existeCodigo(codigo)) {

                    mensaje = "Ya existe un producto con ese código."
                    return@launch

                }

            } else {

                if (repository.existeCodigo(codigo, productoEditandoId!!)) {

                    mensaje = "Ya existe un producto con ese código."
                    return@launch

                }

            }

            val producto = ProductoEntity(

                id = productoEditandoId ?: UUID.randomUUID().toString(),
                codigo = codigo,
                nombre = nombre,
                categoria = categoria,
                descripcion = descripcion,
                proveedor = proveedor,
                precioCompra = precio,
                stock = stockActual,
                stockMinimo = minimo,
                fechaRegistro = fechaRegistroOriginal

            )

            if (productoEditandoId != null) {

                repository.actualizar(producto)
                mensaje = "Producto actualizado correctamente"

            } else {

                repository.guardar(producto)
                mensaje = "Producto registrado correctamente"

            }

            limpiar()
            onSuccess()
        }
    }

    fun confirmarEliminar(producto: ProductoEntity) {

        productoAEliminar = producto
        mostrarDialogoEliminar = true

    }

    fun eliminarConfirmado() {

        viewModelScope.launch {

            productoAEliminar?.let {

                repository.eliminar(it)

            }

            productoAEliminar = null
            mostrarDialogoEliminar = false

        }

    }

    fun cancelarEliminar() {

        productoAEliminar = null
        mostrarDialogoEliminar = false

    }

    private fun limpiar() {

        productoEditandoId = null

        codigo = ""
        nombre = ""
        categoria = ""
        descripcion = ""
        proveedor = proveedores.first() // Proveedor por defecto
        precioCompra = ""
        stock = ""
        stockMinimo = ""

    }
}