package com.flavia.megaahorro.ui.movimientos

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.flavia.megaahorro.data.local.entity.MovimientoEntity
import com.flavia.megaahorro.ui.theme.*
import com.flavia.megaahorro.viewmodel.MovimientoViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovimientosScreen(
    esAdmin: Boolean,
    onRegistrarMovimiento: (String) -> Unit
) {
    val vm: MovimientoViewModel = viewModel()
    var showFabMenu by remember { mutableStateOf(false) }
    var mostrarConfirmacionBorrado by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    // Escuchar cambios en el mensaje del VM para mostrar Snackbar
    LaunchedEffect(vm.mensaje) {
        if (vm.mensaje.isNotEmpty()) {
            snackbarHostState.showSnackbar(vm.mensaje)
            vm.mensaje = "" // Limpiar después de mostrar
        }
    }

    if (mostrarConfirmacionBorrado) {
        AlertDialog(
            onDismissRequest = { mostrarConfirmacionBorrado = false },
            title = { Text("Eliminar todo el historial", fontWeight = FontWeight.Bold) },
            text = { Text("¿Estás seguro de que deseas borrar todos los movimientos? Esta acción no se puede deshacer y se reflejará en todos los dispositivos.") },
            confirmButton = {
                Button(
                    onClick = {
                        vm.eliminarTodosLosMovimientos()
                        mostrarConfirmacionBorrado = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RojoCritico)
                ) {
                    Text("Eliminar Todo", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarConfirmacionBorrado = false }) {
                    Text("Cancelar")
                }
            },
            shape = RoundedCornerShape(24.dp)
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            if (vm.filtroTipo == "todos") {
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (showFabMenu) {
                        ExtendedFloatingActionButton(
                            onClick = {
                                showFabMenu = false
                                onRegistrarMovimiento("entrada")
                            },
                            containerColor = VerdeExito,
                            contentColor = Color.White,
                            icon = { Icon(Icons.Default.ArrowDownward, null) },
                            text = { Text("Nueva Entrada") }
                        )

                        ExtendedFloatingActionButton(
                            onClick = {
                                showFabMenu = false
                                onRegistrarMovimiento("salida")
                            },
                            containerColor = NaranjaAviso,
                            contentColor = Color.White,
                            icon = { Icon(Icons.Default.ArrowUpward, null) },
                            text = { Text("Nueva Salida") }
                        )
                    }

                    FloatingActionButton(
                        onClick = { showFabMenu = !showFabMenu },
                        containerColor = if (showFabMenu) Color.Gray else AzulPrincipal,
                        shape = CircleShape
                    ) {
                        Icon(
                            imageVector = if (showFabMenu) Icons.Default.Close else Icons.Default.Add,
                            contentDescription = null,
                            tint = Color.White
                        )
                    }
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Header Curvo Profesional
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        AzulPrincipal,
                        shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)
                    )
                    .padding(horizontal = 24.dp, vertical = 24.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Historial de Movimientos",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        
                        if (esAdmin) {
                            IconButton(
                                onClick = { 
                                    if (vm.movimientos.isEmpty()) {
                                        vm.mensaje = "No hay movimientos para eliminar"
                                    } else {
                                        mostrarConfirmacionBorrado = true 
                                    }
                                },
                                modifier = Modifier
                                    .background(Color.White.copy(alpha = 0.2f), CircleShape)
                                    .size(40.dp)
                            ) {
                                Icon(Icons.Default.DeleteSweep, null, tint = Color.White, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Filtros modernos
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        listOf(
                            "todos" to "Todos",
                            "entrada" to "Entradas",
                            "salida" to "Salidas"
                        ).forEach { (valor, etiqueta) ->
                            val seleccionado = vm.filtroTipo == valor
                            Surface(
                                onClick = { vm.filtroTipo = valor },
                                shape = RoundedCornerShape(12.dp),
                                color = if (seleccionado) Color.White.copy(alpha = 0.25f) else Color.Transparent,
                                border = if (!seleccionado) androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.3f)) else null
                            ) {
                                Text(
                                    text = etiqueta,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                    fontWeight = if (seleccionado) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                }
            }

            val filtrados = vm.movimientos.filter {
                vm.filtroTipo == "todos" || it.tipo == vm.filtroTipo
            }

            if (filtrados.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.History, null, tint = Color.Gray, modifier = Modifier.size(64.dp))
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("No hay movimientos registrados", color = Color.Gray)
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filtrados) { mov ->
                        MovimientoCard(mov)
                    }
                    item { Spacer(modifier = Modifier.height(80.dp)) }
                }
            }
        }
    }

    // Alerta Stock Bajo
    val producto = vm.productoStockBajo
    if (vm.mostrarAlertaStock && producto != null) {
        AlertDialog(
            onDismissRequest = {
                vm.mostrarAlertaStock = false
                vm.productoStockBajo = null
            },
            title = { Text("⚠ Stock bajo detectado") },
            text = {
                Text("El producto \"${producto.nombre}\" tiene un stock crítico de ${producto.stock} unidades. ¿Notificar al administrador?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        vm.enviarAlertaStock(producto)
                        vm.mostrarAlertaStock = false
                        vm.productoStockBajo = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AzulPrincipal)
                ) {
                    Text("Enviar Alerta")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        vm.mostrarAlertaStock = false
                        vm.productoStockBajo = null
                    }
                ) {
                    Text("Omitir")
                }
            },
            shape = RoundedCornerShape(24.dp)
        )
    }
}

@Composable
fun MovimientoCard(mov: MovimientoEntity) {
    val esEntrada = mov.tipo == "entrada"
    val colorAccent = if (esEntrada) VerdeExito else NaranjaAviso
    val formato = remember { SimpleDateFormat("dd MMM, yyyy · HH:mm", Locale.getDefault()) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(2.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(48.dp),
                shape = CircleShape,
                color = colorAccent.copy(alpha = 0.1f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (esEntrada) Icons.Default.ArrowDownward else Icons.Default.ArrowUpward,
                        contentDescription = null,
                        tint = colorAccent,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = mov.productoNombre,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (esEntrada) "Entrada · ${mov.proveedor.ifBlank { "Proveedor Desconocido" }}"
                           else "Salida · ${mov.motivo}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
                Text(
                    text = "Por: ${mov.responsableNombre}",
                    style = MaterialTheme.typography.bodySmall,
                    color = AzulPrincipal,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = formato.format(Date(mov.fecha)),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.Gray
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = (if (esEntrada) "+" else "-") + mov.cantidad,
                    color = colorAccent,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Black
                )
                if (mov.observacion.isNotBlank()) {
                    Icon(
                        Icons.Default.Info, 
                        null, 
                        tint = Color.Gray.copy(alpha = 0.5f), 
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}
