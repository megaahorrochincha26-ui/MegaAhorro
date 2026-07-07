package com.flavia.megaahorro.ui.perfil

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.flavia.megaahorro.ui.theme.*
import com.flavia.megaahorro.viewmodel.PerfilViewModel
import com.flavia.megaahorro.viewmodel.ThemeViewModel
import androidx.compose.ui.platform.LocalContext
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import androidx.compose.runtime.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.clickable
import androidx.compose.ui.graphics.vector.ImageVector

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerfilScreen(
    onCerrarSesion: () -> Unit
) {
    val context = LocalContext.current
    val vm: PerfilViewModel = viewModel(viewModelStoreOwner = context as ComponentActivity)
    val themeVm: ThemeViewModel = viewModel(viewModelStoreOwner = context as ComponentActivity)
    var mostrarSelector by remember { mutableStateOf(false) }

    if (mostrarSelector) {
        AlertDialog(
            onDismissRequest = { mostrarSelector = false },
            title = { Text("Selecciona un Avatar", fontWeight = FontWeight.Bold) },
            text = {
                Box(modifier = Modifier.height(300.dp)) {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(vm.avataresDisponibles) { url ->
                            Card(
                                modifier = Modifier
                                    .size(80.dp)
                                    .clickable {
                                        vm.seleccionarAvatar(url)
                                        mostrarSelector = false
                                    },
                                shape = CircleShape,
                                border = if (vm.avatarUrl == url) BorderStroke(3.dp, FucsiaAcento) else null,
                                elevation = CardDefaults.cardElevation(2.dp)
                            ) {
                                AsyncImage(
                                    model = url,
                                    contentDescription = null,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { mostrarSelector = false }) {
                    Text("Cancelar", color = Color.Gray)
                }
            },
            shape = RoundedCornerShape(28.dp),
            containerColor = MaterialTheme.colorScheme.surface
        )
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = AzulPrincipal,
        focusedLabelColor = AzulPrincipal,
        cursorColor = AzulPrincipal,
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
            // --- HEADER CURVO PREMIUM ---
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        AzulPrincipal,
                        shape = RoundedCornerShape(bottomStart = 40.dp, bottomEnd = 40.dp)
                    )
                    .padding(top = 40.dp, bottom = 60.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "Mi Perfil",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    // Avatar con botón de cámara
                    Box(contentAlignment = Alignment.BottomEnd) {
                        Surface(
                            modifier = Modifier.size(130.dp),
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.2f),
                            border = BorderStroke(4.dp, Color.White),
                            shadowElevation = 8.dp
                        ) {
                            if (vm.avatarUrl == "default" || vm.avatarUrl.isEmpty()) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Default.Person,
                                        null,
                                        tint = Color.White,
                                        modifier = Modifier.size(70.dp)
                                    )
                                }
                            } else {
                                AsyncImage(
                                    model = vm.avatarUrl,
                                    contentDescription = "Avatar",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            }
                        }
                        
                        SmallFloatingActionButton(
                            onClick = { mostrarSelector = true },
                            containerColor = FucsiaAcento,
                            contentColor = Color.White,
                            shape = CircleShape,
                            modifier = Modifier.size(40.dp).offset(x = (-4).dp, y = (-4).dp)
                        ) {
                            Icon(Icons.Default.CameraAlt, null, modifier = Modifier.size(20.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        "${vm.nombre} ${vm.apellido}",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Surface(
                        color = Color.White.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.padding(top = 6.dp)
                    ) {
                        Text(
                            text = if (vm.rol == "admin") "Administrador" else "Trabajador",
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // --- CONTENIDO DEL PERFIL ---
            Column(
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .offset(y = (-30).dp)
            ) {
                // Información Personal
                Card(
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(4.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Información Personal",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = AzulPrincipal
                            )

                            IconButton(onClick = { vm.editando = !vm.editando }) {
                                Icon(
                                    if (vm.editando) Icons.Default.Close else Icons.Default.Edit, 
                                    null, 
                                    tint = if (vm.editando) RojoCritico else AzulPrincipal
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        PerfilField("Nombre", vm.nombre, { vm.nombre = it }, vm.editando, Icons.Default.Badge, fieldColors)
                        PerfilField("Apellido", vm.apellido, { vm.apellido = it }, vm.editando, Icons.Default.Badge, fieldColors)
                        PerfilField(
                            "Teléfono", 
                            vm.telefono, 
                            { newValue -> if (newValue.all { it.isDigit() } && newValue.length <= 9) { if (newValue.isEmpty() || newValue.startsWith("9")) vm.telefono = newValue } }, 
                            vm.editando, 
                            Icons.Default.Phone, 
                            fieldColors,
                            KeyboardType.Number
                        )
                        PerfilField("Correo Electrónico", vm.correo, {}, false, Icons.Default.Email, fieldColors)

                        if (vm.editando) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = { vm.guardarCambios() },
                                enabled = !vm.cargando,
                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = AzulPrincipal)
                            ) {
                                if (vm.cargando) {
                                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                                } else {
                                    Icon(Icons.Default.Save, null, tint = Color.White)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text("Guardar Cambios", fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        if (vm.mensaje.isNotEmpty()) {
                            Text(
                                vm.mensaje,
                                color = if (vm.mensaje.contains("correctamente")) VerdeExito else RojoCritico,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(top = 12.dp).fillMaxWidth(),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Seguridad / Contraseña
                Card(
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(2.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Text(
                            "Seguridad",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = AzulPrincipal
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        PerfilField("Contraseña Actual", vm.passwordActual, { vm.passwordActual = it }, true, Icons.Default.LockOpen, fieldColors, isPassword = true)
                        PerfilField("Nueva Contraseña", vm.passwordNueva, { vm.passwordNueva = it }, true, Icons.Default.Lock, fieldColors, isPassword = true)
                        PerfilField("Confirmar Nueva Contraseña", vm.passwordConfirmar, { vm.passwordConfirmar = it }, true, Icons.Default.LockReset, fieldColors, isPassword = true)

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = { vm.cambiarPassword() },
                            enabled = !vm.cargando,
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AzulPrincipal)
                        ) {
                            if (vm.cargando) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                            } else {
                                Text("Actualizar Contraseña", fontWeight = FontWeight.Bold)
                            }
                        }

                        if (vm.mensajePassword.isNotEmpty()) {
                            Text(
                                vm.mensajePassword,
                                color = if (vm.mensajePassword.contains("correctamente")) VerdeExito else RojoCritico,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(top = 12.dp).fillMaxWidth(),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Ajustes de App
                Card(
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(2.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.padding(24.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                modifier = Modifier.size(40.dp),
                                shape = CircleShape,
                                color = if (themeVm.isDarkTheme) AzulPrincipal.copy(alpha = 0.2f) else AzulPrincipal.copy(alpha = 0.1f)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        if (themeVm.isDarkTheme) Icons.Default.DarkMode else Icons.Default.LightMode, 
                                        null, 
                                        tint = AzulPrincipal,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text("Modo Oscuro", fontWeight = FontWeight.Bold)
                                Text(if (themeVm.isDarkTheme) "Activado" else "Desactivado", fontSize = 12.sp, color = Color.Gray)
                            }
                        }
                        Switch(
                            checked = themeVm.isDarkTheme,
                            onCheckedChange = { themeVm.toggleTheme() },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = AzulPrincipal,
                                checkedTrackColor = AzulPrincipal.copy(alpha = 0.3f)
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                OutlinedButton(
                    onClick = {
                        vm.cerrarSesion()
                        onCerrarSesion()
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = RojoCritico),
                    border = BorderStroke(1.5.dp, RojoCritico.copy(alpha = 0.3f))
                ) {
                    Icon(Icons.Default.Logout, null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Cerrar Sesión del Sistema", fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(50.dp))
            }
        }
    }
}

@Composable
fun PerfilField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    enabled: Boolean,
    icon: ImageVector,
    colors: TextFieldColors,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        leadingIcon = { Icon(icon, null, tint = if (enabled) AzulPrincipal else Color.Gray, modifier = Modifier.size(20.dp)) },
        enabled = enabled,
        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = colors,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        visualTransformation = if (isPassword) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        singleLine = true
    )
}
