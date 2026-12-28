package com.dujani.artex.componentes

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dujani.artex.tema.Colores

// Logotipo original del fork (web/public/logo.png), completo sin recorte.
@Composable
fun Logotipo(modifier: Modifier = Modifier) {
    val contexto = LocalContext.current
    val mapa = remember {
        runCatching {
            val texto = contexto.assets.open("logo.b64").bufferedReader().readText()
            val bytes = Base64.decode(texto, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
        }.getOrNull()
    }
    if (mapa != null) Image(mapa, "Logotipo ARTEX", modifier)
    else Text("A", color = Colores.Morado, fontSize = 40.sp, fontWeight = FontWeight.Black, modifier = modifier)
}

// Cabecera fija conforme a imagenes: logotipo, ARTEX, subtitulo, acciones derecha.
@Composable
fun Cabecera(subtitulo: String, acciones: @Composable RowScope.() -> Unit = {}) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Logotipo(Modifier.size(54.dp))
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text("ARTEX", fontSize = 26.sp, fontWeight = FontWeight.Black, color = Colores.Texto, letterSpacing = 2.sp)
            Text(subtitulo, fontSize = 9.sp, color = Colores.TextoSecundario, letterSpacing = 2.sp)
        }
        acciones()
    }
}

@Composable
fun BotonCirculo(icono: ImageVector, descripcion: String, alTocar: () -> Unit) {
    Box(
        Modifier.size(42.dp).shadow(3.dp, CircleShape).background(Color.White, CircleShape)
            .border(1.dp, Colores.Borde, CircleShape).clickable { alTocar() },
        contentAlignment = Alignment.Center
    ) { Icon(icono, descripcion, tint = Colores.Texto, modifier = Modifier.size(21.dp)) }
}

// Tarjeta blanca con contorno fino y relieve suave: luz arriba, sombra abajo.
@Composable
fun Tarjeta(
    modifier: Modifier = Modifier,
    seleccionada: Boolean = false,
    alTocar: (() -> Unit)? = null,
    contenido: @Composable ColumnScope.() -> Unit
) {
    val forma = RoundedCornerShape(18.dp)
    Column(
        modifier.shadow(if (seleccionada) 8.dp else 4.dp, forma)
            .background(
                if (seleccionada) Brush.verticalGradient(listOf(Color.White, Colores.LilaActivo))
                else Brush.verticalGradient(listOf(Color.White, Color(0xFFFBFAFD))), forma
            )
            .border(if (seleccionada) 1.6.dp else 1.dp, if (seleccionada) Colores.Morado else Colores.Borde, forma)
            .then(if (alTocar != null) Modifier.clickable { alTocar() } else Modifier)
            .padding(13.dp),
        content = contenido
    )
}

@Composable
fun Insignia(texto: String, color: Color, fondo: Color) {
    Row(
        Modifier.background(fondo, RoundedCornerShape(50)).padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(7.dp).background(color, CircleShape))
        Spacer(Modifier.width(6.dp))
        Text(texto, color = color, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun IconoEnCaja(icono: ImageVector, color: Color, fondo: Color, tamano: Int = 52) {
    Box(
        Modifier.size(tamano.dp).background(fondo, RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center
    ) { Icon(icono, null, tint = color, modifier = Modifier.size((tamano * 0.55).dp)) }
}

@Composable
fun Proximamente(motivo: String) {
    Column {
        Text("PRÓXIMAMENTE", color = Colores.Rojo, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Text(motivo, color = Colores.TextoSecundario, fontSize = 13.sp)
    }
}

data class DestinoBarra(val nombre: String, val icono: ImageVector)

// Barra inferior conforme a imagenes: Panel, Tareas, Hallazgos, Activos, Mas.
@Composable
fun BarraInferior(actual: String, alElegir: (String) -> Unit) {
    val destinos = listOf(
        DestinoBarra("Panel", Icons.Filled.Home),
        DestinoBarra("Tareas", Icons.Filled.Assignment),
        DestinoBarra("Hallazgos", Icons.Filled.Shield),
        DestinoBarra("Activos", Icons.Filled.Dns),
        DestinoBarra("Más", Icons.Filled.MoreHoriz)
    )
    Row(
        Modifier.fillMaxWidth().background(Color.White)
            .border(0.6.dp, Colores.Borde).padding(vertical = 6.dp)
    ) {
        destinos.forEach { d ->
            val activo = d.nombre == actual
            Column(
                Modifier.weight(1f).clip(RoundedCornerShape(16.dp))
                    .background(if (activo) Colores.LilaActivo else Color.Transparent)
                    .clickable { alElegir(d.nombre) }.padding(vertical = 5.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(d.icono, d.nombre, tint = if (activo) Colores.Morado else Colores.TextoSecundario, modifier = Modifier.size(24.dp))
                Text(d.nombre, fontSize = 12.sp, color = if (activo) Colores.Morado else Colores.TextoSecundario,
                    fontWeight = if (activo) FontWeight.Bold else FontWeight.Normal)
            }
        }
    }
}
