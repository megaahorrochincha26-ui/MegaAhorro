package com.flavia.megaahorro.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.flavia.megaahorro.ui.auth.login.LoginScreen
import com.flavia.megaahorro.ui.dashboard.DashboardScreen
import com.flavia.megaahorro.ui.movimientos.MovimientosScreen
import com.flavia.megaahorro.ui.movimientos.RegistrarMovimientoScreen
import com.google.firebase.auth.FirebaseAuth
import com.flavia.megaahorro.ui.productos.AgregarProductoScreen
import com.flavia.megaahorro.ui.productos.EscanerScreen
import com.flavia.megaahorro.ui.productos.ProductosScreen
import com.flavia.megaahorro.ui.trabajadores.AgregarTrabajadorScreen
import com.flavia.megaahorro.ui.trabajadores.TrabajadoresScreen
import com.flavia.megaahorro.ui.alertas.AlertasScreen
import com.flavia.megaahorro.ui.perfil.PerfilScreen
import com.flavia.megaahorro.ui.resumen.ResumenScreen
import com.flavia.megaahorro.ui.tipocambio.TipoCambioScreen
import com.flavia.megaahorro.ui.proveedores.ProveedoresScreen
import com.flavia.megaahorro.ui.proveedores.AgregarProveedorScreen
import androidx.navigation.navDeepLink

@Composable
fun AppNavigation(navController: NavHostController = rememberNavController()) {

    val startDestination = "login"

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable("tipocambio") {
            TipoCambioScreen(onVolver = { navController.popBackStack() })
        }

        composable("login") {
            LoginScreen(
                onLoginSuccess = { rol ->
                    navController.navigate("dashboard/$rol") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = "login_desde_alerta?error={error}",
            arguments = listOf(
                androidx.navigation.navArgument("error") { 
                    defaultValue = ""
                    type = androidx.navigation.NavType.StringType 
                }
            ),
            deepLinks = listOf(
                navDeepLink { uriPattern = "https://megaahorro.com/alertas" },
                navDeepLink { uriPattern = "megaahorro://alertas" }
            )
        ) { backStackEntry ->
            val error = backStackEntry.arguments?.getString("error") ?: ""
            LoginScreen(
                mensajeErrorExterno = error,
                onLoginSuccess = { rol ->
                    if (rol == "admin") {
                        navController.navigate("alertas/$rol") {
                            popUpTo("login_desde_alerta?error={error}") { inclusive = true }
                        }
                    } else {
                        navController.navigate("login_desde_alerta?error=Usuario no permitido para dicha información") {
                            popUpTo("login_desde_alerta?error={error}") { inclusive = true }
                        }
                    }
                }
            )
        }

        composable("dashboard/{rol}") { backStackEntry ->
            val rol = backStackEntry.arguments?.getString("rol") ?: "trabajador"
            DashboardScreen(
                rol = rol,
                onProductos = { navController.navigate("productos") },
                onTrabajadores = { navController.navigate("trabajadores") },
                onMovimientos = { navController.navigate("movimientos/$rol") },
                onAlertas = { navController.navigate("alertas/$rol") },
                onResumen = { navController.navigate("resumen") },
                onPerfil = { navController.navigate("perfil") },
                onTipoCambio = { navController.navigate("tipocambio") },
                onProveedores = { navController.navigate("proveedores") },
                onCerrarSesion = {
                    FirebaseAuth.getInstance().signOut()
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable("productos") {
            ProductosScreen(
                onAgregarProducto = { navController.navigate("agregarProducto/nuevo") },
                onEditarProducto = { id -> navController.navigate("agregarProducto/$id") }
            )
        }

        composable("agregarProducto/{productoId}") { backStackEntry ->
            val productoId = backStackEntry.arguments?.getString("productoId") ?: "nuevo"
            AgregarProductoScreen(
                productoId = productoId,
                onGuardar = { navController.popBackStack() },
                navController = navController
            )
        }

        composable("escaner") {
            EscanerScreen(
                onCodigoDetectado = { codigo ->
                    navController.previousBackStackEntry?.savedStateHandle?.set("codigoEscaneado", codigo)
                    navController.popBackStack()
                },
                onVolver = { navController.popBackStack() }
            )
        }

        composable("trabajadores") {
            TrabajadoresScreen(
                onAgregarTrabajador = { navController.navigate("agregarTrabajador/nuevo") },
                onEditarTrabajador = { id -> navController.navigate("agregarTrabajador/$id") }
            )
        }

        composable("agregarTrabajador/{trabajadorId}") { backStackEntry ->
            val trabajadorId = backStackEntry.arguments?.getString("trabajadorId") ?: "nuevo"
            AgregarTrabajadorScreen(
                trabajadorId = trabajadorId,
                onGuardar = { navController.popBackStack() }
            )
        }

        composable("movimientos/{rol}") { backStackEntry ->
            val rol = backStackEntry.arguments?.getString("rol") ?: "trabajador"
            MovimientosScreen(
                esAdmin = rol == "admin",
                onRegistrarMovimiento = { tipo -> navController.navigate("registrarMovimiento/$tipo") }
            )
        }

        composable("registrarMovimiento/{tipo}") { backStackEntry ->
            val tipo = backStackEntry.arguments?.getString("tipo") ?: "entrada"
            RegistrarMovimientoScreen(
                tipoMovimiento = tipo,
                onGuardar = { navController.popBackStack() }
            )
        }

        composable("alertas/{rol}") { backStackEntry ->
            val rol = backStackEntry.arguments?.getString("rol") ?: "trabajador"
            AlertasScreen(rol = rol)
        }

        composable("proveedores") {
            ProveedoresScreen(
                onAgregarProveedor = { navController.navigate("agregarProveedor") },
                onVolver = { navController.popBackStack() }
            )
        }

        composable("agregarProveedor") {
            AgregarProveedorScreen(
                onGuardar = { navController.popBackStack() },
                onVolver = { navController.popBackStack() }
            )
        }

        composable("resumen") { ResumenScreen() }

        composable("perfil") {
            PerfilScreen(onCerrarSesion = {
                navController.navigate("login") { popUpTo(0) }
            })
        }
    }
}
