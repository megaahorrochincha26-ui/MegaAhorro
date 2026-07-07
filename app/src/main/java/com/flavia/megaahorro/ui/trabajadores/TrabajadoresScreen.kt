package com.flavia.megaahorro.ui.trabajadores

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
import com.flavia.megaahorro.data.local.entity.TrabajadorEntity
import com.flavia.megaahorro.ui.theme.*
import com.flavia.megaahorro.viewmodel.TrabajadorViewModel
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrabajadoresScreen(
    onAgregarTrabajador: () -> Unit,
    onEditarTrabajador: (String) -> Unit
) {
    val vm: TrabajadorViewModel = viewModel()

    if (vm.mostrarDialogoEliminar) {
        AlertDialog(
            onDismissRequest = { vm.cancelarEliminar() },
            title = { Text("Eliminar trabajador") },
            text = {
                Text(
                    "¿Está seguro? Esta acción eliminará permanentemente al trabajador ${vm.trabajadorAEliminar?.nombres} de todos los sistemas."
                )
            },
            confirmButton = {
                Button(
                    onClick = { vm.eliminarConfirmado() },
                    colors = ButtonDefaults.buttonColors(containerColor = RojoCritico)
                ) {
                    Text("Eliminar definitivamente", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { vm.cancelarEliminar() }) {
                    Text("Cancelar")
                }
            },
            shape = RoundedCornerShape(24.dp)
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAgregarTrabajador,
                containerColor = AzulPrincipal,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, contentDescription = null, tint = Color.White)
            }
        }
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
                    .padding(horizontal = 24.dp, vertical = 32.dp)
            ) {
                Column {
                    Text(
                        "Gestión de Personal",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Text(
                        "Administre los accesos y datos de sus trabajadores",
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    // Barra de búsqueda moderna dentro del header
                    TextField(
                        value = vm.buscando,
                        onValueChange = { vm.buscando = it },
                        placeholder = { Text("Buscar por nombre o DNI...", color = Color.Gray) },
                        leadingIcon = { Icon(Icons.Default.Search, null, tint = Color.Gray) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            disabledContainerColor = MaterialTheme.colorScheme.surface,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            cursorColor = AzulPrincipal
                        )
                    )
                }
            }

            val lista = vm.trabajadores.filter {
                "${it.nombres} ${it.apellidos}".contains(vm.buscando, true) ||
                it.dni.contains(vm.buscando, true) ||
                it.correo.contains(vm.buscando, true)
            }

            if (lista.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.PeopleOutline, null, tint = Color.Gray, modifier = Modifier.size(64.dp))
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("No se encontraron trabajadores", color = Color.Gray)
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(lista) { trabajador ->
                        TrabajadorCard(
                            trabajador = trabajador,
                            onEditar = { onEditarTrabajador(trabajador.id) },
                            onToggleEstado = { vm.toggleEstado(trabajador) },
                            onEliminar = { vm.confirmarEliminar(trabajador) }
                        )
                    }
                    item { Spacer(modifier = Modifier.height(80.dp)) }
                }
            }
        }
    }
}

@Composable
fun TrabajadorCard(
    trabajador: TrabajadorEntity,
    onEditar: () -> Unit,
    onToggleEstado: () -> Unit,
    onEliminar: () -> Unit
) {
    var expandedMenu by remember { mutableStateOf(false) }
    val statusColor = if (trabajador.estado) VerdeExito else RojoCritico

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.size(60.dp),
                    shape = CircleShape,
                    color = AzulPrincipal.copy(alpha = 0.1f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (trabajador.avatarUrl == "default" || trabajador.avatarUrl.isEmpty()) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = AzulPrincipal,
                                modifier = Modifier.size(32.dp)
                            )
                        } else {
                            AsyncImage(
                                model = trabajador.avatarUrl,
                                contentDescription = "Avatar",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${trabajador.nombres} ${trabajador.apellidos}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = statusColor.copy(alpha = 0.1f)
                    ) {
                        Text(
                            text = if (trabajador.estado) "Activo" else "Inactivo",
                            color = statusColor,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }

                Box {
                    IconButton(onClick = { expandedMenu = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Opciones", tint = Color.Gray)
                    }
                    DropdownMenu(
                        expanded = expandedMenu,
                        onDismissRequest = { expandedMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Editar Perfil") },
                            leadingIcon = { Icon(Icons.Default.Edit, null, modifier = Modifier.size(18.dp)) },
                            onClick = {
                                expandedMenu = false
                                onEditar()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(if (trabajador.estado) "Desactivar" else "Activar") },
                            leadingIcon = { Icon(if (trabajador.estado) Icons.Default.Block else Icons.Default.Check, null, modifier = Modifier.size(18.dp)) },
                            onClick = {
                                expandedMenu = false
                                onToggleEstado()
                            }
                        )
                        HorizontalDivider()
                        DropdownMenuItem(
                            text = { Text("Eliminar", color = RojoCritico) },
                            leadingIcon = { Icon(Icons.Default.Delete, null, tint = RojoCritico, modifier = Modifier.size(18.dp)) },
                            onClick = {
                                expandedMenu = false
                                onEliminar()
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
            Spacer(modifier = Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                TrabajadorDatoItem("DNI", trabajador.dni, Modifier.weight(1f))
                TrabajadorDatoItem("Teléfono", trabajador.telefono, Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(8.dp))
            TrabajadorDatoItem("Correo Electrónico", trabajador.correo)
        }
    }
}

@Composable
fun TrabajadorDatoItem(titulo: String, valor: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier.padding(bottom = 8.dp)) {
        Text(text = titulo, color = Color.Gray, fontSize = 11.sp, fontWeight = FontWeight.Medium)
        Text(text = valor, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
