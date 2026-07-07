package com.flavia.megaahorro.ui.alertas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.flavia.megaahorro.data.local.entity.ProductoEntity
import com.flavia.megaahorro.viewmodel.ProductoViewModel
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlertasScreen(
    rol: String = "trabajador"
) {
    val vm: ProductoViewModel = viewModel()
    val snackbarHostState = remember { SnackbarHostState() }
    
    // Solo los trabajadores pueden notificar al admin
    val puedeNotificar = rol == "trabajador"

    val agotados = vm.productos.filter { it.stock == 0 }
    val stockBajo = vm.productos.filter { it.stock > 0 && it.stock <= it.stockMinimo }

    LaunchedEffect(vm.mensajeNotificacion) {
        if (vm.mensajeNotificacion.isNotEmpty()) {
            snackbarHostState.showSnackbar(vm.mensajeNotificacion)
            vm.mensajeNotificacion = ""
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Alertas de Stock") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF0B8F3A),
                    titleContentColor = Color.White
                )
            )
        }
    ) { padding ->

        Column(modifier = Modifier.padding(padding).padding(16.dp)) {

            // Resumen (Como al comienzo pero con estilo limpio)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {

                ResumenAlertaCard(
                    titulo = "Agotados",
                    cantidad = agotados.size,
                    color = Color.Red,
                    fondo = Color(0xFFFFEBEE),
                    modifier = Modifier.weight(1f)
                )

                ResumenAlertaCard(
                    titulo = "Stock bajo",
                    cantidad = stockBajo.size,
                    color = Color(0xFFF57F17),
                    fondo = Color(0xFFFFFDE7),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (agotados.isEmpty() && stockBajo.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Inventory, null, tint = Color(0xFF0B8F3A), modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Todo el inventario está en buen estado", color = Color.Gray)
                    }
                }
            } else {
                LazyColumn {
                    if (agotados.isNotEmpty()) {
                        item {
                            Text(
                                "Productos agotados",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.Red,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                        items(agotados) { producto ->
                            AlertaProductoCard(
                                producto = producto,
                                mostrarBoton = puedeNotificar,
                                onNotificar = { vm.notificarAdminStockBajo(producto) },
                                notificando = vm.notificando
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                    }

                    if (stockBajo.isNotEmpty()) {
                        item {
                            Text(
                                "Stock bajo",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color(0xFFF57F17),
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                        items(stockBajo) { producto ->
                            AlertaProductoCard(
                                producto = producto,
                                mostrarBoton = puedeNotificar,
                                onNotificar = { vm.notificarAdminStockBajo(producto) },
                                notificando = vm.notificando
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ResumenAlertaCard(
    titulo: String,
    cantidad: Int,
    color: Color,
    fondo: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = fondo),
        shape = RoundedCornerShape(15.dp),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("$cantidad", style = MaterialTheme.typography.headlineMedium, color = color, fontWeight = FontWeight.ExtraBold)
            Text(titulo, color = color, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun AlertaProductoCard(
    producto: ProductoEntity,
    mostrarBoton: Boolean,
    onNotificar: () -> Unit,
    notificando: Boolean
) {
    val agotado = producto.stock == 0
    val color = if (agotado) Color.Red else Color(0xFFF57F17)

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(4.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (agotado) Icons.Default.ErrorOutline else Icons.Default.Warning,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(28.dp)
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(producto.nombre, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Mínimo requerido: ${producto.stockMinimo}", color = Color.Gray, fontSize = 12.sp)
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        "${producto.stock}",
                        style = MaterialTheme.typography.headlineSmall,
                        color = color,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text("en stock", color = Color.Gray, fontSize = 11.sp)
                }
            }

            if (mostrarBoton) {
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onNotificar,
                    enabled = !notificando,
                    colors = ButtonDefaults.buttonColors(containerColor = color),
                    modifier = Modifier.align(Alignment.End).height(38.dp),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp)
                ) {
                    if (notificando) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Default.NotificationsActive, null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Notificar Admin", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
