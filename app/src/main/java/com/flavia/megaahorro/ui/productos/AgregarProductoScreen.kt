package com.flavia.megaahorro.ui.productos

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.flavia.megaahorro.ui.theme.*
import com.flavia.megaahorro.viewmodel.ProductoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgregarProductoScreen(
    productoId: String,
    onGuardar: () -> Unit,
    navController: NavController
) {
    val vm: ProductoViewModel = viewModel()
    var expandedCat by remember { mutableStateOf(false) }
    var expandedProv by remember { mutableStateOf(false) }

    LaunchedEffect(productoId) {
        if (productoId != "nuevo") {
            vm.cargarProducto(productoId)
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    val savedStateHandle = navController.currentBackStackEntry?.savedStateHandle

    LaunchedEffect(Unit) {
        savedStateHandle?.getLiveData<String>("codigoEscaneado")?.observe(lifecycleOwner) { codigo ->
            if (!codigo.isNullOrBlank()) {
                vm.procesarCodigoEscaneado(codigo)
                savedStateHandle.remove<String>("codigoEscaneado")
            }
        }
    }

    val esEditar = productoId != "nuevo"
    val colorTema = if (esEditar) VerdeExito else AzulPrincipal

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = colorTema,
        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
        focusedLabelColor = colorTema,
        cursorColor = colorTema,
        focusedContainerColor = MaterialTheme.colorScheme.surface,
        unfocusedContainerColor = MaterialTheme.colorScheme.surface
    )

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
                            text = if (esEditar) "Editar Producto" else "Nuevo Producto",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                    Text(
                        text = "Complete la información detallada del artículo",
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
                // Botón Escanear Flotante
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = colorTema),
                    elevation = CardDefaults.cardElevation(8.dp),
                    onClick = {
                        vm.mensajeEscaneo = ""
                        vm.cargandoEscaneo = false
                        navController.navigate("escaner")
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Default.QrCodeScanner, null, tint = Color.White)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Escanear Código", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }

                if (vm.cargandoEscaneo) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth().padding(top = 12.dp), color = colorTema)
                }
                
                if (vm.mensajeEscaneo.isNotEmpty()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                        color = if (vm.mensajeEscaneo.contains("✅")) VerdeSuave else NaranjaSuave,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(vm.mensajeEscaneo, modifier = Modifier.padding(12.dp), color = if (vm.mensajeEscaneo.contains("✅")) VerdeExito else NaranjaAviso, fontSize = 13.sp)
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Card(
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(2.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        FormItem("Código de barras", vm.codigo, { vm.codigo = it }, fieldColors, Icons.Default.Tag)
                        FormItem("Nombre del producto", vm.nombre, { vm.nombre = it }, fieldColors, Icons.Default.Inventory2)

                        ExposedDropdownMenuBox(
                            expanded = expandedCat,
                            onExpandedChange = { expandedCat = it }
                        ) {
                            OutlinedTextField(
                                value = vm.categoria,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Categoría") },
                                leadingIcon = { Icon(Icons.Default.Category, null, tint = colorTema) },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expandedCat) },
                                modifier = Modifier.fillMaxWidth().menuAnchor(),
                                shape = RoundedCornerShape(16.dp),
                                colors = fieldColors
                            )
                            ExposedDropdownMenu(expanded = expandedCat, onDismissRequest = { expandedCat = false }) {
                                vm.categorias.forEach { cat ->
                                    DropdownMenuItem(text = { Text(cat) }, onClick = { vm.categoria = cat; expandedCat = false })
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        FormItem("Descripción", vm.descripcion, { vm.descripcion = it }, fieldColors, Icons.Default.Description)

                        ExposedDropdownMenuBox(
                            expanded = expandedProv,
                            onExpandedChange = { expandedProv = it }
                        ) {
                            OutlinedTextField(
                                value = vm.proveedor,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Proveedor") },
                                leadingIcon = { Icon(Icons.Default.Business, null, tint = colorTema) },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expandedProv) },
                                modifier = Modifier.fillMaxWidth().menuAnchor(),
                                shape = RoundedCornerShape(16.dp),
                                colors = fieldColors
                            )
                            ExposedDropdownMenu(expanded = expandedProv, onDismissRequest = { expandedProv = false }) {
                                vm.listaProveedores.forEach { prov ->
                                    DropdownMenuItem(text = { Text(prov) }, onClick = { vm.proveedor = prov; expandedProv = false })
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        FormItem("Precio Compra (S/.)", vm.precioCompra, { if (it.matches(Regex("^\\d*\\.?\\d*$"))) vm.precioCompra = it }, fieldColors, Icons.Default.Payments, KeyboardType.Decimal)

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Box(modifier = Modifier.weight(1f)) {
                                FormItem("Stock", vm.stock, { if (it.all { c -> c.isDigit() }) vm.stock = it }, fieldColors, Icons.Default.AddShoppingCart, KeyboardType.Number)
                            }
                            Box(modifier = Modifier.weight(1f)) {
                                FormItem("Mínimo", vm.stockMinimo, { if (it.all { c -> c.isDigit() }) vm.stockMinimo = it }, fieldColors, Icons.Default.Warning, KeyboardType.Number)
                            }
                        }

                        Spacer(modifier = Modifier.height(32.dp))

                        Button(
                            onClick = { vm.guardarProducto { onGuardar() } },
                            modifier = Modifier.fillMaxWidth().height(58.dp),
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = colorTema)
                        ) {
                            Icon(Icons.Default.Save, null, tint = Color.White)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(if (esEditar) "Actualizar Datos" else "Registrar Producto", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }

                        if (vm.mensaje.isNotEmpty() && !vm.mensaje.contains("correctamente")) {
                            Text(vm.mensaje, color = RojoCritico, modifier = Modifier.fillMaxWidth().padding(top = 16.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
fun FormItem(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    colors: TextFieldColors,
    icon: ImageVector,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        leadingIcon = { Icon(icon, null, tint = MaterialTheme.colorScheme.primary) },
        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = colors,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        singleLine = true
    )
}
