package co.edu.iub.mibolsillo.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = VerdeClaro,
    onPrimary = Color(0xFF00382A),
    error = RojoClaro,
    onError = Color(0xFF410002),
    background = FondoOscuro,
    surface = SuperficieOscura,
    surfaceVariant = VarianteOscura,
    secondaryContainer = ContenedorOscuro,
    onSecondaryContainer = Color(0xFFCFEFDD)
)

private val LightColorScheme = lightColorScheme(
    primary = Verde,
    onPrimary = Color.White,
    error = Rojo,
    onError = Color.White,
    background = FondoClaro,
    surface = SuperficieClara,
    surfaceVariant = VarianteClara,
    secondaryContainer = ContenedorClaro,
    onSecondaryContainer = Color(0xFF0F3D2B)
)

// darkTheme viene de la preferencia "Modo oscuro" del usuario (o del sistema si no hay sesión)
@Composable
fun MiBolsilloTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        content = content
    )
}
