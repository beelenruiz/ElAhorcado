package com.example.ahorcado.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = GranateClaro,
    onPrimary = Color(0xFF3A0A12),
    primaryContainer = GranateOscuro,
    onPrimaryContainer = Rosado,
    secondaryContainer = GranateOscuro,
    onSecondaryContainer = Rosado,
    background = FondoOscuro,
    onBackground = TextoOscuro,
    surface = SuperficieOscura,
    onSurface = TextoOscuro
)

private val LightColorScheme = lightColorScheme(
    primary = Granate,
    onPrimary = Crema,
    primaryContainer = Rosado,
    onPrimaryContainer = GranateOscuro,
    secondaryContainer = Rosado,
    onSecondaryContainer = GranateOscuro,
    background = Crema,
    onBackground = TextoClaro,
    surface = Color.White,
    onSurface = TextoClaro
)

@Composable
fun ElAhorcadoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme
    ) {
        // pinta el fondo con el color del tema (claro u oscuro)
        Surface(
            color = MaterialTheme.colorScheme.background,
            content = content
        )
    }
}