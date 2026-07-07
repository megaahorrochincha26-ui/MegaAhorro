package com.flavia.megaahorro.ui.proveedores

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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.flavia.megaahorro.data.local.entity.ProveedorEntity
import com.flavia.megaahorro.ui.theme.*
import com.flavia.megaahorro.viewmodel.ProveedorViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProveedoresScreen(
    onAgregarProveedor: () -> Unit,
    onVolver: () -> Unit
) {
    val vm: ProveedorViewModel = viewModel()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAgregarProveedor,
                containerColor = AzulPrincipal,
                contentColor = Color.White,
                shape = RoundedCornerShape(50),
                icon = { Icon(Icons.Default.Add, null) },
                text = { Text("Nuevo Proveedor", fontWeight = FontWeight.Bold) }
            )
        },
        topBar = {
            TopAppBar(
                title = { Text("Proveedores", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onVolver) { Icon(Icons.Default.ArrowBack, null, tint = Color.White) }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AzulPrincipal, titleContentColor = Color.White)
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            if (vm.proveedores.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Business, null, tint = Color.Gray, modifier = Modifier.size(64.dp))
                        Text("No hay proveedores registrados", color = Color.Gray)
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(vm.proveedores) { proveedor ->
                        ProveedorCard(proveedor)
                    }
                    item { Spacer(modifier = Modifier.height(80.dp)) }
                }
            }
        }
    }
}

@Composable
fun ProveedorCard(p: ProveedorEntity) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(modifier = Modifier.size(50.dp), shape = CircleShape, color = AzulPrincipal.copy(alpha = 0.1f)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Business, null, tint = AzulPrincipal)
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(p.nombre, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("RUC: ${p.ruc}", color = Color.Gray, fontSize = 12.sp)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(modifier = Modifier.alpha(0.1f))
            Spacer(modifier = Modifier.height(16.dp))
            DatoFila(Icons.Default.Phone, p.telefono)
            DatoFila(Icons.Default.Email, p.correo)
            DatoFila(Icons.Default.LocationOn, p.direccion)
        }
    }
}

@Composable
fun DatoFila(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    if (text.isNotBlank()) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 4.dp)) {
            Icon(icon, null, tint = AzulPrincipal, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(text, fontSize = 14.sp, color = Color.DarkGray)
        }
    }
}
