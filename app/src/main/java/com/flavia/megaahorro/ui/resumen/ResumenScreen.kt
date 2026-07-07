package com.flavia.megaahorro.ui.resumen

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.flavia.megaahorro.ui.theme.*
import com.flavia.megaahorro.viewmodel.MovimientoViewModel
import com.flavia.megaahorro.viewmodel.ProductoViewModel
import com.flavia.megaahorro.viewmodel.TrabajadorViewModel
import kotlin.math.min

private val coloresCategorias = listOf(
    AzulPrincipal, VerdeExito, NaranjaAviso,
    FucsiaAcento, RojoCritico, Color(0xFF457B9D),
    Color(0xFFE9967A), Color(0xFF8D6A9F)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResumenScreen() {
    val productoVm: ProductoViewModel = viewModel()
    val trabajadorVm: TrabajadorViewModel = viewModel()
    val movimientoVm: MovimientoViewModel = viewModel()

    val productos = productoVm.productos
    val trabajadores = trabajadorVm.trabajadores
    val movimientos = movimientoVm.movimientos

    val totalProductos = productos.size
    val agotados = productos.count { it.stock == 0 }
    val stockBajo = productos.count { it.stock > 0 && it.stock <= it.stockMinimo }
    val normal = totalProductos - agotados - stockBajo

    val entradasHoy = movimientos.count {
        it.tipo == "entrada" && esHoy(it.fecha)
    }
    val salidasHoy = movimientos.count {
        it.tipo == "salida" && esHoy(it.fecha)
    }

    val porCategoria = productos.groupBy { it.categoria }
        .mapValues { it.value.size }
        .toList()
        .sortedByDescending { it.second }

    val productosMasMovidos = movimientos
        .groupBy { it.productoNombre }
        .mapValues { entry -> entry.value.sumOf { it.cantidad } }
        .toList()
        .sortedByDescending { it.second }
        .take(5)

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
                        FucsiaAcento,
                        shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)
                    )
                    .padding(top = 40.dp, bottom = 40.dp)
            ) {
                Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.BarChart, null, tint = Color.White, modifier = Modifier.size(28.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Resumen General",
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                    Text(
                        text = "Estadísticas y estado actual del negocio",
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
                // Tarjetas resumen premium
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    StatCard("Productos", totalProductos.toString(), VerdeExito, Modifier.weight(1f))
                    StatCard("Trabajadores", trabajadores.size.toString(), AzulPrincipal, Modifier.weight(1f))
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    StatCard("Entradas hoy", entradasHoy.toString(), VerdeExito, Modifier.weight(1f))
                    StatCard("Salidas hoy", salidasHoy.toString(), RojoCritico, Modifier.weight(1f))
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Gráfico circular: estado del stock
                SeccionTitulo("Estado del Inventario")
                Card(
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(2.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.padding(24.dp).fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GraficoCircular(
                            valores = listOf(normal.toFloat(), stockBajo.toFloat(), agotados.toFloat()),
                            colores = listOf(VerdeExito, NaranjaAviso, RojoCritico),
                            modifier = Modifier.size(120.dp)
                        )
                        Spacer(modifier = Modifier.width(24.dp))
                        Column {
                            LeyendaItem("Normal", normal, VerdeExito)
                            LeyendaItem("Stock bajo", stockBajo, NaranjaAviso)
                            LeyendaItem("Agotados", agotados, RojoCritico)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Gráfico de barras: productos por categoría
                SeccionTitulo("Productos por Categoría")
                Card(
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(2.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(24.dp).fillMaxWidth()) {
                        if (porCategoria.isEmpty()) {
                            Text("Sin datos todavía", color = Color.Gray, modifier = Modifier.padding(vertical = 10.dp))
                        } else {
                            val maximo = porCategoria.maxOf { it.second }
                            porCategoria.forEachIndexed { index, (categoria, cantidad) ->
                                BarraHorizontal(
                                    etiqueta = categoria,
                                    valor = cantidad,
                                    maximo = maximo,
                                    color = coloresCategorias[index % coloresCategorias.size]
                                )
                                if (index < porCategoria.size - 1) Spacer(modifier = Modifier.height(16.dp))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Productos más movidos
                SeccionTitulo("Productos con más Movimiento")
                Card(
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(2.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(24.dp).fillMaxWidth()) {
                        if (productosMasMovidos.isEmpty()) {
                            Text("Sin movimientos registrados", color = Color.Gray, modifier = Modifier.padding(vertical = 10.dp))
                        } else {
                            val maximo = productosMasMovidos.maxOf { it.second }
                            productosMasMovidos.forEachIndexed { index, (nombre, cantidad) ->
                                BarraHorizontal(
                                    etiqueta = nombre,
                                    valor = cantidad,
                                    maximo = maximo,
                                    color = AzulPrincipal
                                )
                                if (index < productosMasMovidos.size - 1) Spacer(modifier = Modifier.height(16.dp))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}

private fun esHoy(fecha: Long): Boolean {
    val hoy = java.util.Calendar.getInstance()
    val delMovimiento = java.util.Calendar.getInstance().apply { timeInMillis = fecha }
    return hoy.get(java.util.Calendar.YEAR) == delMovimiento.get(java.util.Calendar.YEAR) &&
            hoy.get(java.util.Calendar.DAY_OF_YEAR) == delMovimiento.get(java.util.Calendar.DAY_OF_YEAR)
}

@Composable
fun SeccionTitulo(texto: String) {
    Text(
        texto,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.ExtraBold,
        modifier = Modifier.padding(bottom = 16.dp),
        color = MaterialTheme.colorScheme.onBackground
    )
}

@Composable
fun StatCard(titulo: String, valor: String, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(valor, fontSize = 28.sp, fontWeight = FontWeight.Black, color = color)
            Text(titulo, color = Color.Gray, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun LeyendaItem(etiqueta: String, valor: Int, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
        Box(modifier = Modifier.size(10.dp).background(color, shape = CircleShape))
        Spacer(modifier = Modifier.width(10.dp))
        Text("$etiqueta:", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
        Spacer(modifier = Modifier.width(4.dp))
        Text("$valor", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun BarraHorizontal(etiqueta: String, valor: Int, maximo: Int, color: Color) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(etiqueta, fontSize = 13.sp, fontWeight = FontWeight.Medium, maxLines = 1)
            Text("$valor", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = color)
        }
        Spacer(modifier = Modifier.height(6.dp))
        val proporcion = if (maximo > 0) valor.toFloat() / maximo.toFloat() else 0f
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .background(Color.Gray.copy(alpha = 0.1f), shape = RoundedCornerShape(4.dp))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(proporcion)
                    .height(8.dp)
                    .background(color, shape = RoundedCornerShape(4.dp))
            )
        }
    }
}

@Composable
fun GraficoCircular(
    valores: List<Float>,
    colores: List<Color>,
    modifier: Modifier = Modifier
) {
    val total = valores.sum()

    Canvas(modifier = modifier) {
        if (total <= 0f) return@Canvas

        val diametro = min(size.width, size.height)
        val grosor = diametro * 0.22f
        var anguloInicial = -90f

        valores.forEachIndexed { index, valor ->
            val angulo = (valor / total) * 360f
            drawArc(
                color = colores[index],
                startAngle = anguloInicial,
                sweepAngle = angulo,
                useCenter = false,
                style = Stroke(width = grosor),
                topLeft = Offset((size.width - diametro) / 2 + grosor / 2, (size.height - diametro) / 2 + grosor / 2),
                size = androidx.compose.ui.geometry.Size(diametro - grosor, diametro - grosor)
            )
            anguloInicial += angulo
        }
    }
}
