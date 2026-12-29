package com.dujani.artex.tareas

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dujani.artex.componentes.*
import com.dujani.artex.red.ClienteArtex
import com.dujani.artex.tema.Colores

// Imagen 004 Detalle de tarea: volver, DETALLE DE TAREA, titulo con insignia,
// metadatos, pestanas del original y grafo de exploracion.
// Grafo real de GET /api/exploration/graph; sin servidor, estructura honesta sin nodos ficticios.
@Composable
fun PantallaDetalleTarea(remoto: Boolean, direccion: String, titulo: String, volver: () -> Unit, pestanaInicial: String = "Grafo") {
    var pestana by remember(pestanaInicial) { mutableStateOf(pestanaInicial) }
    var grafo by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var aviso by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(remoto, direccion) {
        if (remoto) {
            val r = ClienteArtex.obtener(direccion, "/api/exploration/graph")
            if (r.isSuccess) grafo = r.getOrNull() else error = r.exceptionOrNull()?.message
        }
    }
    val nodos = remember(grafo) {
        val texto = grafo ?: return@remember emptyList()
        Regex(""""(?:label|title|name)"\s*:\s*"([^"]{2,60})"""")
            .findAll(texto).map { it.groupValues[1] }.distinct().take(12).toList()
    }
    val pestanas = listOf("Resumen", "Sesiones", "Grafo", "Difusión", "Dreamer", "Hallazgos",
        "Reverificaciones", "Activos", "Credenciales", "Cobertura", "Aprobación", "Informe")

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically) {
            BotonCirculo(Icons.Filled.ArrowBack, "Volver") { volver() }
            Spacer(Modifier.width(10.dp))
            Logotipo(Modifier.size(44.dp))
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                Text("ARTEX", fontSize = 22.sp, fontWeight = FontWeight.Black, color = Colores.Texto, letterSpacing = 2.sp)
                Text("SECURITY OPERATIONS", fontSize = 8.sp, color = Colores.TextoSecundario, letterSpacing = 2.sp)
            }
            BotonCirculo(Icons.Filled.Share, "Compartir") { aviso = "Compartir: sin datos del servidor todavía" }
            Spacer(Modifier.width(8.dp))
            BotonCirculo(Icons.Filled.MoreVert, "Más opciones") { aviso = "Opciones de la tarea" }
        }
        Column(Modifier.padding(horizontal = 16.dp)) {
            Text("DETALLE DE TAREA", color = Colores.Morado, fontSize = 12.sp,
                fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(titulo.ifBlank { "Tarea" }, fontSize = 30.sp, fontWeight = FontWeight.Black,
                    color = Colores.Texto, modifier = Modifier.weight(1f))
                Insignia(if (grafo != null) "En ejecución" else "Sin datos", Colores.Azul, Colores.AzulFondo)
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Tag, null, tint = Colores.TextoSecundario, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("ID del servidor", color = Colores.TextoSecundario, fontSize = 13.sp)
                Spacer(Modifier.width(14.dp))
                Icon(Icons.Filled.Language, null, tint = Colores.TextoSecundario, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(if (remoto) direccion.removePrefix("https://").removePrefix("http://") else "Local",
                    color = Colores.TextoSecundario, fontSize = 13.sp)
            }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.horizontalScroll(rememberScrollState())) {
                pestanas.forEach { p ->
                    val activa = p == pestana
                    Column(Modifier.clickable { pestana = p }.padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(p, fontSize = 14.sp,
                            fontWeight = if (activa) FontWeight.Bold else FontWeight.Normal,
                            color = if (activa) Colores.Morado else Colores.TextoSecundario)
                        if (activa) Box(Modifier.padding(top = 4.dp).width(36.dp).height(3.dp)
                            .background(Colores.Morado, RoundedCornerShape(50)))
                    }
                }
            }
            HorizontalDivider(color = Colores.Borde)
            Spacer(Modifier.height(14.dp))

            if (pestana == "Grafo") {
                Tarjeta(Modifier.fillMaxWidth()) {
                    Text("GRAFO DE EXPLORACIÓN", fontSize = 12.sp, fontWeight = FontWeight.Bold,
                        color = Colores.TextoSecundario, letterSpacing = 1.sp)
                    Text(if (nodos.isEmpty()) "Sin nodos del servidor" else "${nodos.size} nodos reales",
                        color = Colores.TextoSecundario, fontSize = 12.sp)
                    Spacer(Modifier.height(10.dp))
                    Box(Modifier.fillMaxWidth().height(300.dp)
                        .background(Color(0xFFFCFBFE), RoundedCornerShape(14.dp))
                        .border(1.dp, Colores.Borde, RoundedCornerShape(14.dp))) {
                        if (nodos.isEmpty()) {
                            Column(Modifier.align(Alignment.Center).padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Filled.Hub, null, tint = Colores.Morado, modifier = Modifier.size(40.dp))
                                Spacer(Modifier.height(8.dp))
                                Proximamente(if (!remoto)
                                    "El grafo real requiere tu servidor ARTEX. No se dibujan nodos ficticios."
                                else "Sin conexión o sin grafo: " + (error ?: "el servidor no devolvió nodos"))
                            }
                        } else {
                            Canvas(Modifier.fillMaxSize()) {
                                val centro = Offset(size.width / 2, size.height / 2)
                                nodos.forEachIndexed { i, _ ->
                                    val angulo = i * 2.39996
                                    val radio = size.minDimension * (0.22f + 0.05f * (i % 3))
                                    val p = Offset(centro.x + (radio * kotlin.math.cos(angulo)).toFloat(),
                                        centro.y + (radio * kotlin.math.sin(angulo)).toFloat())
                                    drawLine(Colores.Morado.copy(alpha = 0.45f), centro, p, strokeWidth = 2.5f)
                                    drawCircle(Color.White, 26f, p)
                                    drawCircle(Colores.Morado, 26f, p, style = androidx.compose.ui.graphics.drawscope.Stroke(3f))
                                }
                                drawCircle(Colores.LilaActivo, 34f, centro)
                                drawCircle(Colores.Morado, 34f, centro, style = androidx.compose.ui.graphics.drawscope.Stroke(3f))
                            }
                            Text(nodos.first(), fontSize = 12.sp, fontWeight = FontWeight.Bold,
                                color = Colores.Texto, modifier = Modifier.align(Alignment.TopCenter).padding(top = 12.dp))
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        Leyenda(Colores.Morado, "Objetivo"); Leyenda(Colores.Azul, "Intención")
                        Leyenda(Colores.Verde, "Hecho"); Leyenda(Colores.Rojo, "Hallazgo"); Leyenda(Colores.Ambar, "Pista")
                    }
                }
                Spacer(Modifier.height(12.dp))
                Tarjeta(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Warning, null, tint = Colores.Rojo, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("NODO SELECCIONADO", fontSize = 12.sp, fontWeight = FontWeight.Bold,
                            color = Colores.Rojo, letterSpacing = 1.sp)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(if (nodos.isEmpty()) "Ningún nodo seleccionado" else nodos.first(),
                        fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Colores.Texto)
                    Text(if (nodos.isEmpty()) "Selecciona un nodo real del grafo cuando el servidor responda."
                        else "Nodo real devuelto por tu servidor ARTEX.",
                        color = Colores.TextoSecundario, fontSize = 13.sp)
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(Modifier.weight(1f).height(50.dp).shadow(4.dp, RoundedCornerShape(13.dp))
                            .background(Colores.Morado, RoundedCornerShape(13.dp))
                            .clickable { aviso = "Evidencia: ver en Hallazgos" }, Alignment.Center) {
                            Text("Ver evidencia", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        Box(Modifier.weight(1f).height(50.dp).background(Color.White, RoundedCornerShape(13.dp))
                            .border(1.4.dp, Colores.Morado, RoundedCornerShape(13.dp))
                            .clickable { aviso = "Activo: ver en Activos" }, Alignment.Center) {
                            Text("Ver activo", color = Colores.Morado, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else when (pestana) {
                "Sesiones" -> PestanaSesiones(remoto, direccion) { aviso = it }
                "Resumen" -> PestanaResumen(remoto, direccion, titulo) { aviso = it }
                "Difusión" -> PestanaDifusion(remoto, direccion) { aviso = it }
                "Dreamer" -> PestanaDreamer(remoto) { aviso = it }
                "Hallazgos" -> PestanaHallazgosTarea(remoto, direccion) { aviso = it }
                "Reverificaciones" -> PestanaReverificaciones(remoto, direccion) { aviso = it }
                "Activos" -> PestanaActivosPrueba(remoto, direccion) { aviso = it }
                "Credenciales" -> PestanaCredenciales(remoto, direccion) { aviso = it }
                "Cobertura" -> PestanaCobertura(remoto, direccion) { aviso = it }
                "Aprobación" -> PestanaAprobacionIntercepcion(remoto, direccion) { aviso = it }
                "Informe" -> PestanaInforme(remoto, direccion) { aviso = it }
                else -> Tarjeta(Modifier.fillMaxWidth()) {
                    Text(pestana, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Colores.Texto)
                    Spacer(Modifier.height(6.dp))
                    Proximamente("Apartado $pestana de la tarea: datos reales de tu servidor ARTEX en su turno del bucle, sin datos ficticios.")
                }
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
private fun Leyenda(color: Color, texto: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(9.dp).background(color, CircleShape))
        Spacer(Modifier.width(5.dp))
        Text(texto, fontSize = 12.sp, color = Colores.TextoSecundario)
    }
}
