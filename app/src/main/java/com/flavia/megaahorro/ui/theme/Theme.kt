package com.flavia.megaahorro.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = AzulPrincipal,
    secondary = VerdeExito,
    tertiary = FucsiaAcento,
    background = Negro,
    surface = SuperficieDark,
    onPrimary = Blanco,
    onBackground = Blanco,
    onSurface = Blanco,
    error = RojoCritico,
    primaryContainer = AzulOscuro,
    secondaryContainer = NaranjaAviso
)

private val LightColorScheme = lightColorScheme(
    primary = AzulPrincipal,
    secondary = VerdeExito,
    tertiary = FucsiaAcento,
    background = Blanco,
    surface = Blanco,
    onPrimary = Blanco,
    onBackground = Negro,
    onSurface = Negro,
    error = RojoCritico,
    primaryContainer = AzulPrincipal.copy(alpha = 0.1f),
    secondaryContainer = NaranjaSuave
)

@Composable
fun MegaAhorroTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
