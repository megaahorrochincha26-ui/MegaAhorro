package com.flavia.megaahorro.ui.auth.login

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.flavia.megaahorro.R
import com.flavia.megaahorro.ui.theme.*
import com.flavia.megaahorro.viewmodel.LoginViewModel

@Composable
fun LoginScreen(
    mensajeErrorExterno: String = "",
    onLoginSuccess: (rol: String) -> Unit
) {
    val vm: LoginViewModel = viewModel()
    var passwordVisible by remember { mutableStateOf(false) }

    // Mostrar mensaje de error si viene de la navegación (ej: falta de permisos)
    LaunchedEffect(mensajeErrorExterno) {
        if (mensajeErrorExterno.isNotEmpty()) {
            vm.mensaje = mensajeErrorExterno
        }
    }

    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
            MaterialTheme.colorScheme.background,
            MaterialTheme.colorScheme.background
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundBrush)
    ) {
        // Decoración de fondo profesional
        Box(
            modifier = Modifier
                .size(350.dp)
                .offset(x = (-120).dp, y = (-120).dp)
                .background(AzulPrincipal.copy(alpha = 0.08f), CircleShape)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Logo Circular con Elevación
            Surface(
                modifier = Modifier.size(150.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 12.dp,
                border = androidx.compose.foundation.BorderStroke(2.dp, AzulPrincipal.copy(alpha = 0.1f))
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(20.dp)) {
                    Image(
                        painter = painterResource(id = R.drawable.logo_megaahorro),
                        contentDescription = "Logo MegaAhorro",
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "SUPERMARKET",
                fontSize = 14.sp,
                letterSpacing = 6.sp,
                color = AzulPrincipal,
                fontWeight = FontWeight.ExtraBold
            )

            Text(
                text = "Gestión de Inventario Inteligente",
                fontSize = 15.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(48.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(32.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(28.dp)) {
                    // Campo de Correo
                    OutlinedTextField(
                        value = vm.correo,
                        onValueChange = { vm.actualizarCorreo(it) },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Correo electrónico", color = Color.Gray) },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Email, 
                                null, 
                                tint = if (vm.correo.isNotEmpty()) AzulPrincipal else Color.Gray,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AzulPrincipal,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f),
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f),
                            cursorColor = AzulPrincipal
                        )
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    // Campo de Contraseña
                    OutlinedTextField(
                        value = vm.password,
                        onValueChange = { vm.password = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Contraseña", color = Color.Gray) },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Lock, 
                                null, 
                                tint = if (vm.password.isNotEmpty()) AzulPrincipal else Color.Gray,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = null,
                                    tint = Color.Gray,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AzulPrincipal,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f),
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f),
                            cursorColor = AzulPrincipal
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Recordarme Checkbox
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = vm.recordar,
                            onCheckedChange = { vm.recordar = it },
                            colors = CheckboxDefaults.colors(checkedColor = AzulPrincipal)
                        )
                        Text(
                            text = "Recordarme", 
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    if (vm.mensaje.isNotEmpty()) {
                        Text(
                            text = vm.mensaje,
                            color = RojoCritico,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                        )
                    }

                    // Botón de Inicio de Sesión
                    Button(
                        onClick = { vm.login { onLoginSuccess(it) } },
                        modifier = Modifier.fillMaxWidth().height(58.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AzulPrincipal),
                        elevation = ButtonDefaults.elevatedButtonElevation(defaultElevation = 4.dp)
                    ) {
                        if (vm.cargando) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp), strokeWidth = 2.5.dp)
                        } else {
                            Text("Iniciar Sesión", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Olvidaste contraseña DESPUÉS del botón, alineado a la derecha
                    TextButton(
                        onClick = { vm.recuperarPassword() },
                        modifier = Modifier.align(Alignment.End),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text(
                            "¿Olvidaste tu contraseña?",
                            color = AzulPrincipal.copy(alpha = 0.9f),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}
