package com.flavia.megaahorro.ui.tipocambio

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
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
import com.flavia.megaahorro.viewmodel.TipoCambioViewModel

import androidx.compose.foundation.background
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Payments

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TipoCambioScreen(
    onVolver: () -> Unit
) {
    val vm: TipoCambioViewModel = viewModel()
    var soles by remember { mutableStateOf("") }
    var dolares by remember { mutableStateOf("") }

    val colors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = AzulPrincipal,
        focusedLabelColor = AzulPrincipal,
        cursorColor = AzulPrincipal
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tipo de Cambio", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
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
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Tarjeta de información actual
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text(
                        text = "Tipo de Cambio Actual",
                        fontSize = 16.sp,
                        color = Color.Gray,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "1 USD = S/. ${String.format("%.2f", vm.precioDolar)}",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    
                    if (vm.cargando) {
                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                            color = Color(0xFF0B8F3A)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "Simulador de Cambio",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(20.dp))

            OutlinedTextField(
                value = soles,
                onValueChange = {
                    soles = it
                    val valor = it.toDoubleOrNull()
                    if (valor != null && vm.precioDolar > 0) {
                        dolares = String.format("%.2f", valor / vm.precioDolar)
                    } else {
                        dolares = ""
                    }
                },
                label = { Text("Soles (PEN)") },
                leadingIcon = { Icon(Icons.Default.Payments, null, tint = AzulPrincipal) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = colors,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = dolares,
                onValueChange = {
                    dolares = it
                    val valor = it.toDoubleOrNull()
                    if (valor != null && vm.precioDolar > 0) {
                        soles = String.format("%.2f", valor * vm.precioDolar)
                    } else {
                        soles = ""
                    }
                },
                label = { Text("Dólares (USD)") },
                leadingIcon = { Icon(Icons.Default.AttachMoney, null, tint = AzulPrincipal) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = colors,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = { vm.actualizar() },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AzulPrincipal)
            ) {
                Text("Actualizar Datos", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }

            if (vm.error.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = vm.error,
                    color = Color.Red,
                    fontSize = 14.sp,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }
        }
    }
}
