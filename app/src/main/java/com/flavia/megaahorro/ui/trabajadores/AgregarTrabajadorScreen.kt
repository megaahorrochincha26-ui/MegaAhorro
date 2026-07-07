package com.flavia.megaahorro.ui.trabajadores

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.flavia.megaahorro.ui.theme.*
import com.flavia.megaahorro.viewmodel.TrabajadorViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgregarTrabajadorScreen(
    trabajadorId: String,
    onGuardar: () -> Unit
) {

    val vm: TrabajadorViewModel = viewModel()
    val esEditar = trabajadorId != "nuevo"

    LaunchedEffect(trabajadorId) {
        if (esEditar) {
            vm.cargarTrabajador(trabajadorId)
        } else {
            vm.limpiar()
        }
    }


    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (esEditar) "Editar Trabajador" else "Nuevo Trabajador") },
                navigationIcon = {
                    IconButton(onClick = { onGuardar() }) {
                        Icon(Icons.Default.ArrowBack, null, tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AzulPrincipal,
                    titleContentColor = Color.White
                )
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {

            val colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = AzulPrincipal,
                focusedLabelColor = AzulPrincipal,
                cursorColor = AzulPrincipal
            )

            OutlinedTextField(
                value = vm.nombres,
                onValueChange = { vm.nombres = it },
                label = { Text("Nombres") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = colors
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = vm.apellidos,
                onValueChange = { vm.apellidos = it },
                label = { Text("Apellidos") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = colors
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = vm.dni,
                onValueChange = { newValue ->
                    if (newValue.all { it.isDigit() } && newValue.length <= 8) {
                        vm.dni = newValue
                    }
                },
                label = { Text("DNI (8 dígitos)") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(12.dp),
                colors = colors
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = vm.telefono,
                onValueChange = { newValue ->
                    if (newValue.all { it.isDigit() } && newValue.length <= 9) {
                        if (newValue.isEmpty() || newValue.startsWith("9")) {
                            vm.telefono = newValue
                        }
                    }
                },
                label = { Text("Teléfono (9 dígitos, empieza con 9)") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(12.dp),
                colors = colors
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = vm.correo,
                onValueChange = { vm.correo = it },
                label = { Text("Correo electrónico") },
                modifier = Modifier.fillMaxWidth(),
                enabled = !esEditar, // el correo no se cambia una vez creada la cuenta
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                shape = RoundedCornerShape(12.dp),
                colors = colors
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = vm.direccion,
                onValueChange = { vm.direccion = it },
                label = { Text("Dirección") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = colors
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Tipo de cuenta",
                style = MaterialTheme.typography.labelLarge,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                listOf("trabajador" to "Trabajador", "admin" to "Administrador").forEach { (valor, etiqueta) ->

                    val seleccionado = vm.rol == valor

                    OutlinedButton(
                        onClick = { vm.rol = valor },
                        modifier = Modifier.weight(1f),
                        enabled = !esEditar,  // el rol no se cambia una vez creada la cuenta
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (seleccionado) AzulPrincipal else MaterialTheme.colorScheme.surface,
                            contentColor = if (seleccionado) Color.White else AzulPrincipal
                        ),
                        border = androidx.compose.foundation.BorderStroke(
                            1.5.dp,
                            AzulPrincipal
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(etiqueta)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))


            if (!esEditar) {

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = vm.password,
                    onValueChange = { vm.password = it },
                    label = { Text("Contraseña (mínimo 6 caracteres)") },
                    modifier = Modifier.fillMaxWidth(),
                    visualTransformation = PasswordVisualTransformation(),
                    shape = RoundedCornerShape(12.dp),
                    colors = colors
                )
            }

            Spacer(modifier = Modifier.height(25.dp))

            Button(
                onClick = {
                    vm.guardarTrabajador {
                        onGuardar()
                    }
                },
                enabled = !vm.cargando,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp),
                shape = RoundedCornerShape(15.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AzulPrincipal)
            ) {
                if (vm.cargando) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(22.dp))
                } else {
                    Icon(Icons.Default.Save, null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (esEditar) "Actualizar Trabajador" else "Registrar Trabajador", fontSize = 16.sp)
                }
            }

            Spacer(modifier = Modifier.height(15.dp))

            if (vm.mensaje.isNotEmpty()) {
                Text(
                    text = vm.mensaje,
                    color = if (vm.mensaje.contains("correctamente"))
                        VerdeExito else RojoCritico,
                    fontSize = 14.sp
                )
            }
        }
    }
}