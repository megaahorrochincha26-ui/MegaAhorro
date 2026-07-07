package com.flavia.megaahorro.ui.movimientos

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.flavia.megaahorro.ui.theme.*
import com.flavia.megaahorro.viewmodel.MovimientoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistrarMovimientoScreen(
    tipoMovimiento: String,
    onGuardar: () -> Unit
) {
    val vm: MovimientoViewModel = viewModel()
    val esEntrada = tipoMovimiento == "entrada"
    val colorTema = if (esEntrada) VerdeExito else NaranjaAviso

    LaunchedEffect(tipoMovimiento) {
        vm.tipo = tipoMovimiento
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = colorTema,
        focusedLabelColor = colorTema,
        cursorColor = colorTema,
        focusedContainerColor = MaterialTheme.colorScheme.surface,
        unfocusedContainerColor = MaterialTheme.colorScheme.surface
    )

    val motivosSalida = listOf(
        "Venta", "Producto dañado", "Producto vencido", 
        "Traslado a otra sucursal", "Uso interno", "Donación", 
        "Ajuste de inventario", "Devolución a proveedor"
    )

    var expandedProducto by remember { mutableStateOf(false) }
    var expandedMotivo by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Header Curvo Profesional
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        colorTema,
                        shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)
                    )
                    .padding(top = 40.dp, bottom = 40.dp)
            ) {
                Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onGuardar) {
                            Icon(Icons.Default.ArrowBack, null, tint = Color.White)
                        }
                        Text(
                            text = if (esEntrada) "Entrada de Stock" else "Salida de Stock",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                    Text(
                        text = if (esEntrada) "Registra nuevos productos que ingresan" else "Registra productos que salen del inventario",
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.8f),
                        modifier = Modifier.padding(start = 12.dp, top = 4.dp)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .offset(y = (-20).dp)
            ) {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(4.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Text(
                            "Detalles del Movimiento",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = colorTema
                        )
                        Spacer(modifier = Modifier.height(20.dp))

                        // Selector de producto
                        ExposedDropdownMenuBox(
                            expanded = expandedProducto,
                            onExpandedChange = { expandedProducto = it }
                        ) {
                            OutlinedTextField(
                                value = vm.productoSeleccionado?.nombre ?: "",
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Seleccionar Producto") },
                                leadingIcon = { Icon(Icons.Default.Inventory, null, tint = colorTema) },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedProducto) },
                                modifier = Modifier.fillMaxWidth().menuAnchor(),
                                shape = RoundedCornerShape(16.dp),
                                colors = fieldColors
                            )
                            ExposedDropdownMenu(
                                expanded = expandedProducto,
                                onDismissRequest = { expandedProducto = false }
                            ) {
                                vm.productos.forEach { producto ->
                                    DropdownMenuItem(
                                        text = { Text("${producto.nombre} (Stock: ${producto.stock})") },
                                        onClick = {
                                            vm.seleccionarProducto(producto)
                                            expandedProducto = false
                                        }
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        OutlinedTextField(
                            value = vm.cantidad,
                            onValueChange = { vm.cantidad = it },
                            label = { Text("Cantidad") },
                            leadingIcon = { Icon(Icons.Default.AddCircleOutline, null, tint = colorTema) },
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(16.dp),
                            colors = fieldColors
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        if (esEntrada) {
                            OutlinedTextField(
                                value = vm.proveedor,
                                onValueChange = { vm.proveedor = it },
                                label = { Text("Proveedor / Origen") },
                                leadingIcon = { Icon(Icons.Default.LocalShipping, null, tint = colorTema) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = fieldColors
                            )
                        } else {
                            ExposedDropdownMenuBox(
                                expanded = expandedMotivo,
                                onExpandedChange = { expandedMotivo = it }
                            ) {
                                OutlinedTextField(
                                    value = vm.motivo,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Motivo de la salida") },
                                    leadingIcon = { Icon(Icons.Default.Label, null, tint = colorTema) },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedMotivo) },
                                    modifier = Modifier.fillMaxWidth().menuAnchor(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = fieldColors
                                )
                                ExposedDropdownMenu(
                                    expanded = expandedMotivo,
                                    onDismissRequest = { expandedMotivo = false }
                                ) {
                                    motivosSalida.forEach { opcion ->
                                        DropdownMenuItem(
                                            text = { Text(opcion) },
                                            onClick = {
                                                vm.motivo = opcion
                                                expandedMotivo = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        OutlinedTextField(
                            value = vm.observacion,
                            onValueChange = { vm.observacion = it },
                            label = { Text("Observación adicional") },
                            leadingIcon = { Icon(Icons.Default.Notes, null, tint = colorTema) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = fieldColors,
                            minLines = 2
                        )

                        Spacer(modifier = Modifier.height(32.dp))

                        Button(
                            onClick = { vm.registrarMovimiento { onGuardar() } },
                            enabled = !vm.cargando,
                            modifier = Modifier.fillMaxWidth().height(58.dp),
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = colorTema)
                        ) {
                            if (vm.cargando) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                            } else {
                                Icon(Icons.Default.CheckCircle, null, tint = Color.White)
                                Spacer(modifier = Modifier.width(12.dp))
                                Text("Registrar Movimiento", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        if (vm.mensaje.isNotEmpty()) {
                            Text(
                                text = vm.mensaje,
                                color = if (vm.mensaje.contains("correctamente")) VerdeExito else RojoCritico,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}
