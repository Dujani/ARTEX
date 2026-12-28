package com.dujani.artex.ui

import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Tokens medidos de las imágenes aprobadas 0001-0003 (fondo claro, morado de marca).
val Fondo = Color(0xFFF8F7FA)
val Tarjeta = Color.White
val Borde = Color(0xFFE3E0EA)
val Morado = Color(0xFF6B34DB)
val MoradoOscuro = Color(0xFF2B1454)
val LilaSuave = Color(0xFFF1EBFD)   // cuadro de icono / fondo activo
val LilaFondo = Color(0xFFF7F3FF)   // tarjeta seleccionada
val Texto = Color(0xFF1C1A24)
val Suave = Color(0xFF6E6A7E)
val Rojo = Color(0xFFC62828)
val RojoFondo = Color(0xFFFDECEC)
val Verde = Color(0xFF1B7A43)
val VerdeFondo = Color(0xFFE4F4E9)
val Ambar = Color(0xFF9A6A00)
val AmbarFondo = Color(0xFFFEF3D8)
val Azul = Color(0xFF2563EB)
val AzulFondo = Color(0xFFE8F0FE)
val GrisFondo = Color(0xFFF0EFF3)

val EsquemaArtex = lightColorScheme(
    primary = Morado,
    onPrimary = Color.White,
    background = Fondo,
    surface = Tarjeta,
    onBackground = Texto,
    onSurface = Texto,
    outline = Borde,
)
