package com.flavia.megaahorro.ui.proveedores

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.flavia.megaahorro.ui.theme.*
import com.flavia.megaahorro.viewmodel.ProveedorViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgregarProveedorScreen(
    onGuardar: () -> Unit,
    onVolver: () -> Unit
) {
    val vm: ProveedorViewModel = viewModel()
    
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = AzulPrincipal,
        unfocusedBorderColor = Color(0xFFE0E0E0),
        focusedLabelColor = AzulPrincipal,
        cursorColor = AzulPrincipal,
        focusedContainerColor = Color.White,
        unfocusedContainerColor = Color.White
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nuevo Proveedor", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onVolver) { Icon(Icons.Default.ArrowBack, null, tint = Color.White) }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AzulPrincipal, titleContentColor = Color.White)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFFAFAFA))
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            ItemForm("Nombre de Empresa", vm.nombre, { vm.nombre = it }, fieldColors)
            ItemForm("RUC", vm.ruc, { if(it.length <= 11) vm.ruc = it }, fieldColors, KeyboardType.Number)
            ItemForm("Teléfono", vm.telefono, { if(it.length <= 9) vm.telefono = it }, fieldColors, KeyboardType.Number)
            ItemForm("Correo Electrónico", vm.correo, { vm.correo = it }, fieldColors, KeyboardType.Email)
            ItemForm("Dirección Fiscal", vm.direccion, { vm.direccion = it }, fieldColors)

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = { vm.guardarProveedor { onGuardar() } },
                modifier = Modifier.fillMaxWidth().height(58.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AzulPrincipal)
            ) {
                if (vm.cargando) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Icon(Icons.Default.Save, null)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("REGISTRAR PROVEEDOR", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
            
            if (vm.mensaje.isNotEmpty()) {
                Text(vm.mensaje, color = Color.Red, modifier = Modifier.padding(top = 16.dp))
            }
        }
    }
}

@Composable
fun ItemForm(label: String, value: String, onValueChange: (String) -> Unit, colors: TextFieldColors, kt: KeyboardType = KeyboardType.Text) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
        shape = RoundedCornerShape(12.dp),
        colors = colors,
        keyboardOptions = KeyboardOptions(keyboardType = kt),
        singleLine = true
    )
}
