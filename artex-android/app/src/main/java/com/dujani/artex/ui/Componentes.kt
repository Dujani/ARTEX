package com.dujani.artex.ui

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
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Logo A original (asset logo.b64); si falta, inicial morada, nunca imagen inventada. */
@Composable
fun Logo(modifier: Modifier = Modifier) {
    val ctx = LocalContext.current
    val bmp = remember {
        runCatching {
            val b64 = ctx.assets.open("logo.b64").bufferedReader().readText()
            val bytes = Base64.decode(b64, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
        }.getOrNull()
    }
    if (bmp != null) Image(bmp, "ARTEX", modifier)
    else Text("A", fontWeight = FontWeight.Black, color = Morado, fontSize = 30.sp, modifier = modifier)
}

/** ART en negro + EX en morado, como la referencia 0001. */
@Composable
fun TextoArtex(tamano: Int = 26) {
    Text(
        buildAnnotatedString {
            withStyle(SpanStyle(color = Texto)) { append("ART") }
            withStyle(SpanStyle(color = Morado)) { append("EX") }
        },
        fontWeight = FontWeight.Black, fontSize = tamano.sp, letterSpacing = 1.sp,
    )
}

/**
 * Cabecera compacta (0002/0003 y resto de destinos). No incluye la barra de
 * estado: quien la coloca aplica statusBarsPadding() en el shell (Scaffold),
 * así nunca queda encimada con la hora/batería.
 */
@Composable
fun CabeceraCompacta(
    subtitulo: String = "SEGURIDAD OPERATIVA",
    derecha: @Composable RowScope.() -> Unit = {},
) {
    Row(
        // Sin padding horizontal propio: la pantalla ya aporta 16dp y así
        // logo y contenido quedan alineados como en las referencias.
        Modifier.fillMaxWidth().padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Logo(Modifier.size(40.dp))
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            TextoArtex(21)
            Text(subtitulo, fontSize = 9.sp, letterSpacing = 2.sp, color = Suave, fontWeight = FontWeight.Bold)
        }
        derecha()
    }
}

/** Tarjeta blanca radio 16, borde #E3E0EA, sombra suave, padding 14-16 (referencias). */
@Composable
fun TarjetaArtex(
    modifier: Modifier = Modifier,
    fondo: Color = Tarjeta,
    bordeColor: Color = Borde,
    bordeAncho: Dp = 1.dp,
    padding: Dp = 16.dp,
    paddingVertical: Dp = padding,
    contenido: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier
            .shadow(3.dp, RoundedCornerShape(16.dp), ambientColor = Morado.copy(alpha = .12f))
            .clip(RoundedCornerShape(16.dp))
            .background(fondo)
            .border(bordeAncho, bordeColor, RoundedCornerShape(16.dp))
            .padding(horizontal = padding, vertical = paddingVertical),
        content = contenido,
    )
}

/** Insignia pill con punto: ● Recomendado / ● Limitado / ● En línea… */
@Composable
fun Insignia(texto: String, color: Color, fondo: Color, punto: Boolean = true) {
    Row(
        Modifier.clip(RoundedCornerShape(50)).background(fondo)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (punto) {
            Box(Modifier.size(7.dp).clip(CircleShape).background(color))
            Spacer(Modifier.width(6.dp))
        }
        Text(texto, color = color, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

/** Icono en cuadro lila redondeado, patrón de las tres referencias. */
@Composable
fun IconoCuadro(
    icono: ImageVector,
    fondo: Color = LilaSuave,
    tinte: Color = Morado,
    tamano: Dp = 44.dp,
) {
    Box(
        Modifier.size(tamano).clip(RoundedCornerShape(12.dp)).background(fondo),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icono, contentDescription = null, tint = tinte, modifier = Modifier.size(tamano * 0.55f))
    }
}

/** Fila de menú: icono lila izquierda, título, extra opcional y chevron. */
@Composable
fun FilaMenu(
    icono: ImageVector,
    titulo: String,
    extra: (@Composable () -> Unit)? = null,
    paddingVertical: Dp = 12.dp,
    tamanoIcono: Dp = 40.dp,
    tamanoTexto: Int = 16,
    alPulsar: () -> Unit,
) {
    TarjetaArtex(
        Modifier.fillMaxWidth().clickable { alPulsar() },
        padding = 12.dp,
        paddingVertical = paddingVertical,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconoCuadro(icono, tamano = tamanoIcono)
            Spacer(Modifier.width(12.dp))
            Text(titulo, fontWeight = FontWeight.SemiBold, fontSize = tamanoTexto.sp, color = Texto,
                modifier = Modifier.weight(1f))
            if (extra != null) { extra(); Spacer(Modifier.width(4.dp)) }
            Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = Suave)
        }
    }
}

@Composable
fun TituloPantalla(
    titulo: String,
    subtitulo: String,
    insignia: (@Composable () -> Unit)? = null,
    tamanoTitulo: Int = 28,
    tamanoSubtitulo: Int = 15,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(titulo, fontSize = tamanoTitulo.sp, lineHeight = (tamanoTitulo + 4).sp,
            fontWeight = FontWeight.Bold, color = Texto,
            modifier = Modifier.weight(1f))
        if (insignia != null) insignia()
    }
    Text(subtitulo, color = Suave, fontSize = tamanoSubtitulo.sp,
        lineHeight = (tamanoSubtitulo + 4).sp, modifier = Modifier.padding(top = 2.dp))
}

/** Función sin capacidad real: presente y pulsable en su sitio, en rojo, con motivo. */
@Composable
fun Proximamente(motivo: String) {
    Text("PRÓXIMAMENTE", color = Rojo, fontWeight = FontWeight.Black, fontSize = 12.sp)
    Text(motivo, color = Suave, fontSize = 13.sp)
}

/** Barra inferior con iconos Material; activo morado sobre fondo lila redondeado. */
@Composable
fun BarraInferior(destino: String, alElegir: (String) -> Unit) {
    val apartados = listOf(
        Triple("Panel", Icons.Filled.GridView, "Panel"),
        Triple("Tareas", Icons.Filled.Assignment, "Tareas"),
        Triple("Hallazgos", Icons.Filled.Search, "Hallazgos"),
        Triple("Activos", Icons.Filled.Shield, "Activos"),
        Triple("Más", Icons.Filled.MoreHoriz, "Más"),
    )
    Column(Modifier.fillMaxWidth().background(Tarjeta)) {
        HorizontalDivider(color = Borde)
        Row(
            Modifier.fillMaxWidth().navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceAround,
        ) {
            apartados.forEach { (nombre, icono, etiqueta) ->
                val activo = destino == nombre ||
                    (nombre == "Más" && destino !in apartados.map { it.first })
                Column(
                    Modifier.weight(1f).clip(RoundedCornerShape(14.dp))
                        .background(if (activo) LilaSuave else Color.Transparent)
                        .clickable { alElegir(nombre) }
                        .padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(icono, contentDescription = etiqueta,
                        tint = if (activo) Morado else Suave, modifier = Modifier.size(24.dp))
                    Text(etiqueta, fontSize = 11.sp,
                        color = if (activo) Morado else Suave,
                        fontWeight = if (activo) FontWeight.Bold else FontWeight.Normal)
                }
            }
        }
    }
}
