package com.flavia.megaahorro.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.flavia.megaahorro.ui.theme.*
import com.flavia.megaahorro.viewmodel.*

data class DashboardItem(
    val titulo: String,
    val icono: ImageVector,
    val subtext: String,
    val boxColor: Color,
    val ruta: String,
    val showDot: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    rol: String,
    onProductos: () -> Unit,
    onTrabajadores: () -> Unit,
    onMovimientos: () -> Unit,
    onAlertas: () -> Unit,
    onResumen: () -> Unit,
    onPerfil: () -> Unit,
    onTipoCambio: () -> Unit,
    onProveedores: () -> Unit,
    onCerrarSesion: () -> Unit
) {
    val esAdmin = rol == "admin"
    val tipoCambioVM: TipoCambioViewModel = viewModel()
    val dashboardVM: DashboardViewModel = viewModel()
    val perfilVM: PerfilViewModel = viewModel()

    LaunchedEffect(Unit) {
        tipoCambioVM.obtenerTipoCambio()
        perfilVM.cargarPerfil()
    }

    val nombreUsuario = perfilVM.nombre.ifBlank { if (esAdmin) "Administrador" else "Trabajador" }

    // Listas con el ORDEN EXACTO solicitado
    val opciones = if (esAdmin) {
        listOf(
            DashboardItem("Productos", Icons.Default.Inventory, "${dashboardVM.totalItems} Items", VerdeSuave, "productos"),
            DashboardItem("Trabajadores", Icons.Default.Groups, "${dashboardVM.activos} Activos", AzulPrincipal.copy(alpha = 0.1f), "trabajadores"),
            DashboardItem("Movimientos", Icons.Default.SwapHoriz, "${dashboardVM.movimientosHoy} Hoy", NaranjaSuave, "movimientos"),
            DashboardItem("Stock Bajo", Icons.Default.Warning, "${dashboardVM.criticos} Críticos", RojoSuave, "alertas", showDot = dashboardVM.criticos > 0),
            DashboardItem("Resumen", Icons.Default.BarChart, "Ver Reporte", FucsiaSuave, "resumen"),
            DashboardItem("Proveedores", Icons.Default.Business, "Gestión", AzulPrincipal.copy(alpha = 0.1f), "proveedores"),
            DashboardItem("Dólar", Icons.Default.AttachMoney, "Tipo de Cambio", VerdeSuave, "tipocambio"),
            DashboardItem("Perfil", Icons.Default.Person, "Mi Cuenta", AzulPrincipal.copy(alpha = 0.05f), "perfil")
        )
    } else {
        listOf(
            DashboardItem("Productos", Icons.Default.Inventory, "${dashboardVM.totalItems} Items", VerdeSuave, "productos"),
            DashboardItem("Movimientos", Icons.Default.SwapHoriz, "${dashboardVM.movimientosHoy} Hoy", NaranjaSuave, "movimientos"),
            DashboardItem("Stock Bajo", Icons.Default.Warning, "${dashboardVM.criticos} Críticos", RojoSuave, "alertas", showDot = dashboardVM.criticos > 0),
            DashboardItem("Perfil", Icons.Default.Person, "Mi Cuenta", AzulPrincipal.copy(alpha = 0.05f), "perfil"),
            DashboardItem("Dólar", Icons.Default.AttachMoney, "Tipo de Cambio", VerdeSuave, "tipocambio")
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Inventory, null, tint = AzulPrincipal, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("MegaAhorro", fontWeight = FontWeight.Bold, color = AzulPrincipal, fontSize = 18.sp)
                    }
                },
                actions = {
                    IconButton(onClick = onPerfil) {
                        Surface(
                            shape = CircleShape,
                            color = AzulPrincipal.copy(alpha = 0.1f),
                            modifier = Modifier.size(32.dp)
                        ) {
                            if (perfilVM.avatarUrl == "default" || perfilVM.avatarUrl.isEmpty()) {
                                Icon(Icons.Default.Person, null, tint = AzulPrincipal, modifier = Modifier.size(18.dp))
                            } else {
                                AsyncImage(model = perfilVM.avatarUrl, contentDescription = null, contentScale = ContentScale.Crop)
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
        ) {
            // Header Compacto Profesional
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.verticalGradient(colors = listOf(AzulPrincipal, AzulPrincipal.copy(alpha = 0.8f))),
                        shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)
                    )
                    .padding(horizontal = 24.dp, vertical = 24.dp)
            ) {
                Column {
                    Text("Bienvenido,", fontSize = 14.sp, color = Color.White.copy(alpha = 0.8f))
                    Text(nombreUsuario.uppercase(), fontSize = 26.sp, fontWeight = FontWeight.Black, color = Color.White)
                    Text(
                        if (esAdmin) "Administrador del Sistema" else "Personal de Tienda",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.7f),
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(
                    items = opciones,
                    span = { item ->
                        // Si es trabajador y es el último item (Dólar), toma todo el ancho
                        if (!esAdmin && item.ruta == "tipocambio") GridItemSpan(2)
                        else GridItemSpan(1)
                    }
                ) { item ->
                    DashboardCard(item) {
                        when (item.ruta) {
                            "productos" -> onProductos()
                            "trabajadores" -> onTrabajadores()
                            "movimientos" -> onMovimientos()
                            "alertas" -> onAlertas()
                            "resumen" -> onResumen()
                            "perfil" -> onPerfil()
                            "tipocambio" -> onTipoCambio()
                            "proveedores" -> onProveedores()
                        }
                    }
                }
            }

            // Botón cerrar sesión Premium
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 24.dp)
                    .clickable { onCerrarSesion() },
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = RojoCritico.copy(alpha = 0.05f)
                ),
                border = androidx.compose.foundation.BorderStroke(1.dp, RojoCritico.copy(alpha = 0.2f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Logout,
                        contentDescription = null,
                        tint = RojoCritico,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "CERRAR SESIÓN",
                        color = RojoCritico,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp
                    )
                }
            }
        }
    }
}

@Composable
fun DashboardCard(item: DashboardItem, onClick: () -> Unit) {
    val isDark = isSystemInDarkTheme()
    val iconColor = when (item.titulo) {
        "Productos" -> VerdeExito
        "Trabajadores" -> AzulPrincipal
        "Movimientos" -> NaranjaAviso
        "Stock Bajo" -> RojoCritico
        "Resumen" -> FucsiaAcento
        "Proveedores" -> AzulPrincipal
        "Dólar" -> VerdeExito
        else -> AzulPrincipal
    }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize().padding(12.dp)) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Surface(
                    modifier = Modifier.size(56.dp),
                    shape = RoundedCornerShape(18.dp),
                    color = if (isDark) iconColor.copy(alpha = 0.2f) else item.boxColor
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = item.icono,
                            contentDescription = null,
                            tint = iconColor,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    item.titulo, 
                    fontWeight = FontWeight.ExtraBold, 
                    fontSize = 15.sp, 
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    item.subtext, 
                    color = Color.Gray, 
                    fontSize = 11.sp, 
                    fontWeight = FontWeight.Bold
                )
            }
            
            if (item.showDot) {
                Surface(
                    modifier = Modifier.size(10.dp).align(Alignment.TopEnd).offset(x = (-4).dp, y = 4.dp),
                    color = RojoCritico,
                    shape = CircleShape,
                    border = androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.surface)
                ) {}
            }
        }
    }
}
