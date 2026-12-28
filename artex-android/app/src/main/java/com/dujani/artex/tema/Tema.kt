package com.dujani.artex.tema

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Colores muestreados de las imagenes 001-003 del ZIP 754 (forense 2026-12-28):
// fondo esquina #F8F8FA, tarjeta blanca, morado de marca y lila activo.
object Colores {
    val Fondo = Color(0xFFF8F8FA)
    val Tarjeta = Color.White
    val Morado = Color(0xFF6B34DB)
    val MoradoOscuro = Color(0xFF4C1D95)
    val LilaActivo = Color(0xFFEDE7FB)
    val Borde = Color(0xFFE3E0EA)
    val Texto = Color(0xFF171321)
    val TextoSecundario = Color(0xFF6B7280)
    val Verde = Color(0xFF1F9D55)
    val VerdeFondo = Color(0xFFDFF5E5)
    val Rojo = Color(0xFFD92D20)
    val RojoFondo = Color(0xFFFDE7E4)
    val Ambar = Color(0xFFB54708)
    val AmbarFondo = Color(0xFFFEF0C7)
    val Azul = Color(0xFF175CD3)
    val AzulFondo = Color(0xFFE3EDFD)
}

@Composable
fun TemaArtex(contenido: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Colores.Morado, background = Colores.Fondo,
            surface = Colores.Tarjeta, onBackground = Colores.Texto,
            onSurface = Colores.Texto
        ),
        content = contenido
    )
}
