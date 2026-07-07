package com.flavia.megaahorro

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import com.flavia.megaahorro.navigation.AppNavigation
import com.flavia.megaahorro.ui.theme.MegaAhorroTheme
import com.flavia.megaahorro.viewmodel.ThemeViewModel

import androidx.navigation.compose.rememberNavController
import com.google.firebase.auth.FirebaseAuth

import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat

class MainActivity : ComponentActivity() {

    // Lanzador para solicitar permiso de notificaciones (Android 13+)
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        // No necesitamos hacer nada especial aquí, el sistema ya sabe si se otorgó
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Solicitar permiso si es Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        
        // Crear canal de notificaciones (Requerido para Android 8.0+)
        crearCanalNotificaciones()

        setContent {
            val themeViewModel: ThemeViewModel = viewModel()
            val navController = rememberNavController()
            
            MegaAhorroTheme(darkTheme = themeViewModel.isDarkTheme) {
                AppNavigation(navController = navController)
            }
        }
    }

    private fun crearCanalNotificaciones() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Alertas de Stock"
            val descriptionText = "Notificaciones instantáneas de stock bajo"
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel("STOCK_ALERTS", name, importance).apply {
                description = descriptionText
            }
            val notificationManager: NotificationManager =
                getSystemService(android.content.Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
}
