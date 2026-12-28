package com.dujani.artex.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.dujani.artex.Catalogo
import com.dujani.artex.Red
import com.dujani.artex.Ruta
import com.dujani.artex.Vista3D
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private data class Metricas(
    val tareas: String = "—", val hallazgos: String = "—",
    val criticos: String = "—", val aprobaciones: String = "—",
    val serie: List<Float> = emptyList(),
    val recientes: List<Pair<String, String>> = emptyList(),
)

/** Número por cualquiera de las claves conocidas; si no está, no se inventa. */
private fun numero(json: String, vararg claves: String): String? {
    for (c in claves) {
        Regex("\"$c\"\\s*:\\s*(-?\\d+)").find(json)?.let { return it.groupValues[1] }
    }
    return null
}

private fun parsearStats(json: String): Metricas {
    val serieJson = Regex(
        "\"(?:activity|actividad|events_by_day|eventos_por_dia|daily)\"\\s*:\\s*\\[([^\\]]*)\\]"
    ).find(json)?.groupValues?.get(1).orEmpty()
    val serie = Regex("-?\\d+(?:\\.\\d+)?").findAll(serieJson)
        .mapNotNull { it.value.toFloatOrNull() }.take(7).toList()
    val recientes = Regex("\"(?:title|titulo|name|nombre)\"\\s*:\\s*\"([^\"]{1,80})\"")
        .findAll(json).take(3)
        .map { it.groupValues[1] to "Registrado por el servidor" }.toList()
    return Metricas(
        tareas = numero(json, "active_tasks", "tareas_activas", "tasks_active", "running_tasks") ?: "—",
        hallazgos = numero(json, "findings", "hallazgos", "total_findings") ?: "—",
        criticos = numero(json, "critical", "criticos", "critical_findings", "criticals") ?: "—",
        aprobaciones = numero(json, "pending_approvals", "aprobaciones", "approvals_pending", "pending") ?: "—",
        serie = serie,
        recientes = recientes,
    )
}

/**
 * 002 Panel. Remoto: métricas reales de GET /api/stats con parseo simple;
 * lo que la respuesta no traiga se muestra «—». Local/sin datos: misma
 * estructura con «—» y PRÓXIMAMENTE con el motivo, sin cifras inventadas.
 */
@Composable
fun PantallaPanel(base: String, token: String?, local: Boolean, ir: (String) -> Unit) {
    var metricas by remember { mutableStateOf(Metricas()) }
    var estado by remember { mutableStateOf(if (local) "" else "Cargando datos reales del servidor…") }
    var conDatos by remember { mutableStateOf(false) }

    LaunchedEffect(base, token, local) {
        if (local) return@LaunchedEffect
        try {
            val r = withContext(Dispatchers.IO) {
                Red.pedir(base, Ruta("GET", "/api/stats", "Panel"), token, emptyMap())
            }
            if (r.codigo in 200..299) {
                metricas = parsearStats(r.cuerpo)
                conDatos = true
                estado = ""
            } else estado = "ERROR ${r.codigo}: ${r.cuerpo.take(300)}"
        } catch (e: Exception) {
            estado = "Sin conexión: ${e.message}"
        }
    }

    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 16.dp),
    ) {
        item {
            CabeceraCompacta {
                if (local) Insignia("LOCAL limitado", Ambar, AmbarFondo)
                else Insignia("REMOTO conectado", Verde, VerdeFondo)
                Spacer(Modifier.width(8.dp))
                IconButton(
                    onClick = { ir("Hallazgos") },
                    modifier = Modifier.clip(CircleShape).background(Tarjeta)
                        .border(1.dp, Borde, CircleShape),
                ) { Icon(Icons.Filled.Search, contentDescription = "Buscar", tint = Texto) }
            }
        }
        item {
            TituloPantalla(
                "Panel", "Resumen de tu entorno de seguridad",
                insignia = {
                    if (local || !conDatos) {
                        Row(
                            Modifier.clip(RoundedCornerShape(8.dp)).background(LilaFondo)
                                .border(1.dp, Morado.copy(alpha = .5f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Filled.Science, contentDescription = null,
                                tint = Morado, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("SIN DATOS REALES", color = Morado, fontSize = 10.sp,
                                fontWeight = FontWeight.Bold)
                        }
                    }
                },
            )
        }
        if (local) item {
            TarjetaArtex(Modifier.fillMaxWidth()) {
                Proximamente(
                    "Sin servidor no hay métricas reales; no se inventan cifras. " +
                        "Conecta en Remoto para ver tareas, hallazgos y actividad de tu servidor."
                )
            }
        }
        if (estado.isNotEmpty()) item {
            Text(estado, color = if (estado.startsWith("ERROR") || estado.startsWith("Sin")) Rojo else Suave,
                fontSize = 13.sp)
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TarjetaMetrica(Modifier.weight(1f), Icons.Filled.Assignment, LilaSuave, Morado,
                    metricas.tareas, Texto, "Tareas activas",
                    if (conDatos) "Dato del servidor" else "Sin dato real", Verde) { ir("Tareas") }
                TarjetaMetrica(Modifier.weight(1f), Icons.Filled.Search, AzulFondo, Azul,
                    metricas.hallazgos, Texto, "Hallazgos",
                    if (conDatos) "Dato del servidor" else "Sin dato real", Azul) { ir("Hallazgos") }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TarjetaMetrica(Modifier.weight(1f), Icons.Filled.Warning, RojoFondo, Rojo,
                    metricas.criticos, Rojo, "Críticos",
                    if (conDatos) "Requieren atención" else "Sin dato real", Rojo) { ir("Hallazgos") }
                TarjetaMetrica(Modifier.weight(1f), Icons.Filled.Schedule, AmbarFondo, Ambar,
                    metricas.aprobaciones, Texto, "Aprobaciones",
                    if (conDatos) "Pendiente de revisión" else "Sin dato real", Ambar) { ir("Más") }
            }
        }

        item { TarjetaActividad(metricas.serie, conDatos) }

        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Actividad reciente", fontWeight = FontWeight.Bold, fontSize = 18.sp,
                    color = Texto, modifier = Modifier.weight(1f))
                TextButton(onClick = { ir("Tareas") }) {
                    Text("Ver todo", color = Morado)
                    Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = Morado)
                }
            }
        }
        if (metricas.recientes.isEmpty()) {
            item {
                TarjetaArtex(Modifier.fillMaxWidth()) {
                    if (local) Proximamente("La actividad reciente vive en el servidor; en Local no se simula.")
                    else Text(
                        "El servidor no devolvió actividad reciente en /api/stats.",
                        color = Suave, fontSize = 14.sp,
                    )
                }
            }
        } else {
            items(metricas.recientes.size) { i ->
                val (titulo, descripcion) = metricas.recientes[i]
                TarjetaArtex(Modifier.fillMaxWidth().clickable { ir("Tareas") }, padding = 14.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconoCuadro(Icons.Filled.PlayCircle, tamano = 44.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(titulo, fontWeight = FontWeight.SemiBold, color = Texto)
                            Text(descripcion, color = Suave, fontSize = 13.sp)
                        }
                        Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = Suave)
                    }
                }
            }
        }

        // Motor 3D integrado como tarjeta pequeña, no masa suelta protagonista.
        item {
            TarjetaArtex(Modifier.fillMaxWidth(), padding = 14.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoCuadro(Icons.Filled.ViewInAr, tamano = 40.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Relieve 3D de activos", fontWeight = FontWeight.SemiBold, color = Texto)
                        Text("OpenGL ES 2.0 en la aplicación · arrastra para girar",
                            color = Suave, fontSize = 12.sp)
                    }
                }
                val vista = remember { mutableStateOf<Vista3D?>(null) }
                AndroidView(
                    factory = { c -> Vista3D(c).also { vista.value = it } },
                    modifier = Modifier.fillMaxWidth().height(140.dp).padding(top = 10.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .pointerInput(Unit) {
                            detectDragGestures { cambio, arrastre ->
                                cambio.consume(); vista.value?.girar(arrastre.x, arrastre.y)
                            }
                        },
                )
                TextButton(onClick = { vista.value?.vistaInicial() }) { Text("Vista inicial") }
            }
        }

        item {
            TarjetaArtex(Modifier.fillMaxWidth().clickable { ir("Más") }, padding = 14.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoCuadro(Icons.Filled.Apps, tamano = 40.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Catálogo del servidor", fontWeight = FontWeight.SemiBold, color = Texto)
                        Text("${Catalogo.total} rutas del código original, cada una en su apartado.",
                            color = Suave, fontSize = 12.sp)
                    }
                    Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = Suave)
                }
            }
        }
    }
}

@Composable
private fun TarjetaMetrica(
    modifier: Modifier, icono: ImageVector, fondoIcono: Color, tinte: Color,
    valor: String, colorValor: Color, etiqueta: String, subtexto: String, colorSub: Color,
    alPulsar: () -> Unit,
) {
    TarjetaArtex(modifier.clickable { alPulsar() }, padding = 14.dp) {
        IconoCuadro(icono, fondo = fondoIcono, tinte = tinte, tamano = 44.dp)
        Text(valor, fontSize = 32.sp, fontWeight = FontWeight.Bold, color = colorValor,
            modifier = Modifier.padding(top = 8.dp))
        Text(etiqueta, fontWeight = FontWeight.SemiBold, color = Texto)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(7.dp).clip(CircleShape).background(colorSub))
            Spacer(Modifier.width(6.dp))
            Text(subtexto, color = Suave, fontSize = 12.sp, modifier = Modifier.weight(1f))
            Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = Suave,
                modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
private fun TarjetaActividad(serie: List<Float>, conDatos: Boolean) {
    var rango by remember { mutableStateOf("7 días") }
    var menu by remember { mutableStateOf(false) }
    TarjetaArtex(Modifier.fillMaxWidth(), padding = 14.dp) {
        Row(verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f)) {
                Text("Actividad de los últimos 7 días", fontWeight = FontWeight.Bold,
                    fontSize = 16.sp, color = Texto)
                Text("Tareas y hallazgos por día", color = Suave, fontSize = 13.sp)
            }
            Box {
                Row(
                    Modifier.clip(RoundedCornerShape(10.dp)).background(GrisFondo)
                        .clickable { menu = true }.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.CalendarMonth, contentDescription = null, tint = Suave,
                        modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(rango, fontSize = 13.sp, color = Texto)
                    Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null, tint = Suave,
                        modifier = Modifier.size(16.dp))
                }
                DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                    listOf("7 días", "30 días").forEach { r ->
                        DropdownMenuItem(text = { Text(r) }, onClick = { rango = r; menu = false })
                    }
                }
            }
        }

        if (serie.isEmpty()) {
            Box(Modifier.fillMaxWidth().height(120.dp), contentAlignment = Alignment.Center) {
                Text(
                    if (conDatos) "El servidor no devolvió serie diaria en /api/stats."
                    else "Sin serie real que dibujar.",
                    color = Suave, fontSize = 13.sp,
                )
            }
        } else {
            Canvas(Modifier.fillMaxWidth().height(140.dp).padding(top = 12.dp)) {
                val maximo = (serie.maxOrNull() ?: 1f).coerceAtLeast(1f)
                val pasoX = if (serie.size > 1) size.width / (serie.size - 1) else size.width
                val puntos = serie.mapIndexed { i, v ->
                    Offset(i * pasoX, size.height - (v / maximo) * (size.height - 16f) - 8f)
                }
                val area = Path().apply {
                    moveTo(puntos.first().x, size.height)
                    puntos.forEach { lineTo(it.x, it.y) }
                    lineTo(puntos.last().x, size.height)
                    close()
                }
                drawPath(area, Brush.verticalGradient(
                    listOf(Morado.copy(alpha = .35f), Morado.copy(alpha = .03f))))
                val linea = Path().apply {
                    moveTo(puntos.first().x, puntos.first().y)
                    puntos.drop(1).forEach { lineTo(it.x, it.y) }
                }
                drawPath(linea, Morado, style = Stroke(width = 3f))
                puntos.forEach { drawCircle(Morado, radius = 5f, center = it) }
                drawLine(Borde, Offset(0f, size.height), Offset(size.width, size.height), 2f)
            }
        }
        Row(Modifier.fillMaxWidth().padding(top = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween) {
            listOf("Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom").forEach {
                Text(it, fontSize = 11.sp, color = Suave)
            }
        }
        Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(8.dp).clip(CircleShape).background(Morado))
            Spacer(Modifier.width(6.dp))
            Text("Actividad registrada", fontSize = 12.sp, color = Suave, modifier = Modifier.weight(1f))
            Text(
                if (serie.isEmpty()) "Total: —" else "Total: ${serie.sum().toInt()} eventos",
                fontSize = 12.sp, color = Texto, fontWeight = FontWeight.SemiBold,
            )
        }
    }
}
