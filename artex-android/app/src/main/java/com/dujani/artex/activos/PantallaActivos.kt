package com.dujani.artex.activos

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dujani.artex.componentes.*
import com.dujani.artex.red.ClienteArtex
import com.dujani.artex.tema.Colores
import kotlin.math.cos
import kotlin.math.sin

// Imagen 007 Activos: titulo, subtitulo, 4 metricas, grafo de cobertura con
// nodos reales, segmentado Grafo/Lista y cobertura. GET /api/assets real;
// sin servidor guiones y motivo, sin datos ficticios.
@Composable
fun PantallaActivos(remoto: Boolean, direccion: String) {
    var respuesta by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var vista by remember { mutableStateOf("Grafo") }
    var aviso by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(remoto, direccion) {
        if (remoto) {
            val r = ClienteArtex.obtener(direccion, "/api/assets")
            if (r.isSuccess) respuesta = r.getOrNull() else error = r.exceptionOrNull()?.message
        }
    }
    val nombres = remember(respuesta) {
        val texto = respuesta ?: return@remember emptyList()
        Regex(""""(?:host|name|title|domain)"\s*:\s*"([^"]{2,80})"""")
            .findAll(texto).map { it.groupValues[1] }.distinct().take(24).toList()
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Cabecera("SEGURIDAD OFENSIVA") {
            BotonCirculo(Icons.Filled.Notifications, "Notificaciones") { aviso = "Notificaciones: ver en Más" }
            Spacer(Modifier.width(10.dp))
            Box(Modifier.size(42.dp).background(Color(0xFF1E1B4B), CircleShape), Alignment.Center) {
                Text("AR", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }
        Column(Modifier.padding(horizontal = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Activos", fontSize = 30.sp, fontWeight = FontWeight.Black, color = Colores.Texto)
                Spacer(Modifier.width(8.dp))
                Icon(Icons.Filled.BarChart, null, tint = Colores.Morado, modifier = Modifier.size(22.dp))
                Spacer(Modifier.weight(1f))
                Box(Modifier.size(44.dp).shadow(3.dp, RoundedCornerShape(14.dp))
                    .background(Color.White, RoundedCornerShape(14.dp))
                    .border(1.dp, Colores.Borde, RoundedCornerShape(14.dp))
                    .clickable { aviso = "Ajustes de activos" }, Alignment.Center) {
                    Icon(Icons.Filled.Tune, "Ajustes", tint = Colores.Morado)
                }
            }
            Text("Inventario y cobertura de prueba de tu superficie de ataque",
                color = Colores.TextoSecundario, fontSize = 14.sp)
            Spacer(Modifier.height(14.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Metrica("Activos", if (respuesta == null) "—" else "${nombres.size}",
                    Icons.Filled.Dns, Colores.Morado, Modifier.weight(1f))
                Metrica("Probados", "—", Icons.Filled.CheckCircle, Colores.Verde, Modifier.weight(1f))
                Metrica("Parciales", "—", Icons.Filled.Info, Colores.Ambar, Modifier.weight(1f))
                Metrica("Sin probar", "—", Icons.Filled.RadioButtonUnchecked, Colores.Rojo, Modifier.weight(1f))
            }
            Spacer(Modifier.height(14.dp))
            Tarjeta(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Grafo de cobertura", fontWeight = FontWeight.Bold,
                            fontSize = 17.sp, color = Colores.Texto)
                        Text(if (respuesta == null) "Sin datos del servidor"
                            else "${nombres.size} activos reales",
                            color = Colores.TextoSecundario, fontSize = 12.sp)
                    }
                    Icon(Icons.Filled.Search, null, tint = Colores.TextoSecundario)
                    Spacer(Modifier.width(12.dp))
                    Icon(Icons.Filled.Fullscreen, null, tint = Colores.TextoSecundario)
                }
                Spacer(Modifier.height(8.dp))
                if (nombres.isEmpty()) {
                    Box(Modifier.fillMaxWidth().height(190.dp), Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(Modifier.size(64.dp).background(Colores.Morado, RoundedCornerShape(18.dp)),
                                Alignment.Center) {
                                Icon(Icons.Filled.Language, null, tint = Color.White,
                                    modifier = Modifier.size(34.dp))
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(if (!remoto) "En Local no hay inventario de activos"
                                else "Sin conexión con el servidor",
                                fontWeight = FontWeight.Bold, color = Colores.Texto, fontSize = 14.sp)
                            Text(error ?: "Conecta tu servidor ARTEX para ver el grafo real.",
                                color = Colores.TextoSecundario, fontSize = 12.sp)
                        }
                    }
                } else GrafoActivos(nombres)
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Leyenda(Colores.Verde, "Probado"); Leyenda(Colores.Ambar, "Parcial")
                    Leyenda(Colores.Rojo, "Sin probar"); Leyenda(Colores.TextoSecundario, "Sin dato")
                }
            }
            Spacer(Modifier.height(14.dp))
            Row(Modifier.fillMaxWidth().shadow(3.dp, RoundedCornerShape(16.dp))
                .background(Color.White, RoundedCornerShape(16.dp))
                .border(1.dp, Colores.Borde, RoundedCornerShape(16.dp)).padding(5.dp)) {
                listOf("Grafo" to Icons.Filled.Hub, "Lista" to Icons.Filled.List).forEach { (v, icono) ->
                    val activo = vista == v
                    Row(Modifier.weight(1f)
                        .background(if (activo) Colores.Morado else Color.Transparent, RoundedCornerShape(12.dp))
                        .clickable { vista = v }.padding(vertical = 11.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically) {
                        Icon(icono, null, tint = if (activo) Color.White else Colores.TextoSecundario,
                            modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(v, color = if (activo) Color.White else Colores.TextoSecundario,
                            fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
            if (vista == "Lista") {
                Spacer(Modifier.height(12.dp))
                if (nombres.isEmpty()) Tarjeta(Modifier.fillMaxWidth()) {
                    Text("Sin activos para listar", fontWeight = FontWeight.Bold, color = Colores.Texto)
                    Text("El servidor no devolvió activos; no se muestran ficticios.",
                        color = Colores.TextoSecundario, fontSize = 13.sp)
                } else nombres.forEach { nombre ->
                    Tarjeta(Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconoEnCaja(Icons.Filled.Language, Colores.Morado, Colores.LilaActivo, 42)
                            Spacer(Modifier.width(12.dp))
                            Text(nombre, fontWeight = FontWeight.SemiBold, color = Colores.Texto,
                                modifier = Modifier.weight(1f))
                            Icon(Icons.Filled.ChevronRight, null, tint = Colores.TextoSecundario)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }
            }
            Spacer(Modifier.height(14.dp))
            Tarjeta(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Cobertura de prueba", fontWeight = FontWeight.Bold,
                            fontSize = 16.sp, color = Colores.Texto)
                        Text(if (respuesta == null) "Sin datos para calcularla"
                            else "Según los activos devueltos por el servidor",
                            color = Colores.TextoSecundario, fontSize = 12.sp)
                    }
                    Text("—%", fontSize = 26.sp, fontWeight = FontWeight.Black, color = Colores.Morado)
                }
                Spacer(Modifier.height(10.dp))
                Box(Modifier.fillMaxWidth().height(10.dp)
                    .background(Colores.Borde, RoundedCornerShape(50)))
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Leyenda(Colores.Verde, "Probado —"); Leyenda(Colores.Ambar, "Parcial —")
                    Leyenda(Colores.Rojo, "Pendiente —")
                }
            }
            if (!remoto) {
                Spacer(Modifier.height(12.dp))
                Proximamente("El inventario y la cobertura reales viven en tu servidor ARTEX; en Local no se fingen.")
            }
            if (aviso != null) {
                Spacer(Modifier.height(10.dp))
                Text(aviso!!, color = Colores.TextoSecundario, fontSize = 13.sp)
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun Metrica(etiqueta: String, valor: String, icono: ImageVector,
                    color: Color, modifier: Modifier) {
    Tarjeta(modifier) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Icon(icono, null, tint = color, modifier = Modifier.size(20.dp))
            Spacer(Modifier.height(4.dp))
            Text(valor, fontSize = 20.sp, fontWeight = FontWeight.Black, color = Colores.Texto)
            Text(etiqueta, fontSize = 11.sp, color = Colores.TextoSecundario)
        }
    }
}

@Composable
private fun Leyenda(color: Color, texto: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(8.dp).background(color, CircleShape))
        Spacer(Modifier.width(5.dp))
        Text(texto, fontSize = 11.sp, color = Colores.TextoSecundario)
    }
}

@Composable
private fun GrafoActivos(nombres: List<String>) {
    val visibles = nombres.take(8)
    Box(Modifier.fillMaxWidth().height(240.dp)) {
        Canvas(Modifier.fillMaxSize()) {
            val centro = Offset(size.width / 2, size.height / 2)
            visibles.forEachIndexed { i, _ ->
                val angulo = (2 * Math.PI * i / visibles.size).toFloat()
                val destino = Offset(centro.x + cos(angulo) * size.width * 0.36f,
                    centro.y + sin(angulo) * size.height * 0.38f)
                drawLine(Colores.Morado.copy(alpha = 0.45f), centro, destino, strokeWidth = 2.5f)
                drawCircle(Color.White, 26f, destino)
                drawCircle(Colores.Morado, 26f, destino, style = Stroke(2.5f))
            }
        }
        Box(Modifier.align(Alignment.Center).size(62.dp)
            .background(Colores.Morado, RoundedCornerShape(18.dp)), Alignment.Center) {
            Icon(Icons.Filled.Language, null, tint = Color.White, modifier = Modifier.size(32.dp))
        }
        Text(visibles.firstOrNull() ?: "", fontSize = 11.sp, color = Colores.TextoSecundario,
            modifier = Modifier.align(Alignment.BottomCenter))
    }
}
