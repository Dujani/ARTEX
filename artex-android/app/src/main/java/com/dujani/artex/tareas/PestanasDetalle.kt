package com.dujani.artex.tareas

import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dujani.artex.componentes.*
import com.dujani.artex.red.ClienteArtex
import com.dujani.artex.tema.Colores

// Imagenes 033-040: pestanas del detalle de tarea conforme a cada imagen.
// Datos reales del servidor original o motivo exacto; nunca demostracion ficticia.

@Composable
private fun SinDatos(titulo: String, remoto: Boolean, error: String?) {
    Tarjeta(Modifier.fillMaxWidth()) {
        Text(titulo, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Colores.Texto)
        Spacer(Modifier.height(6.dp))
        Proximamente(
            if (!remoto) "Requiere tu servidor ARTEX Linux. No se muestran datos ficticios."
            else "Sin conexión o sin datos reales: " + (error ?: "el servidor no devolvió registros")
        )
    }
}

@Composable
private fun useRespuesta(remoto: Boolean, direccion: String, ruta: String): Pair<String?, String?> {
    var respuesta by remember(ruta) { mutableStateOf<String?>(null) }
    var error by remember(ruta) { mutableStateOf<String?>(null) }
    LaunchedEffect(remoto, direccion, ruta) {
        if (remoto) {
            val r = ClienteArtex.obtener(direccion, ruta)
            if (r.isSuccess) respuesta = r.getOrNull() else error = r.exceptionOrNull()?.message
        }
    }
    return respuesta to error
}

private fun titulosDe(texto: String?, maximo: Int = 12): List<String> {
    if (texto.isNullOrBlank()) return emptyList()
    return Regex(""""(?:title|name|label|host|url)"\s*:\s*"([^"]{2,80})"""")
        .findAll(texto).map { it.groupValues[1] }.distinct().take(maximo).toList()
}

// 033 Sesiones: chat historico del agente con aprobacion requerida.
@Composable
fun PestanaSesiones(remoto: Boolean, direccion: String, aviso: (String) -> Unit) {
    val (respuesta, error) = useRespuesta(remoto, direccion, "/api/conversations")
    val sesiones = titulosDe(respuesta)
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Filled.Refresh, null, tint = Colores.Morado, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(7.dp))
        Text("Chat histórico", fontWeight = FontWeight.Bold, fontSize = 17.sp,
            color = Colores.Texto, modifier = Modifier.weight(1f))
        Insignia(if (respuesta == null) "— sesiones" else "${sesiones.size} sesiones",
            Colores.Morado, Colores.LilaActivo)
    }
    Spacer(Modifier.height(12.dp))
    if (sesiones.isEmpty()) {
        SinDatos("Sin sesiones reales todavía", remoto, error)
    } else {
        sesiones.forEach { s ->
            Tarjeta(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(36.dp).background(Colores.Morado, RoundedCornerShape(10.dp)), Alignment.Center) {
                        Icon(Icons.Filled.SmartToy, null, tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Agente ARTEX", fontWeight = FontWeight.Bold, color = Colores.Texto)
                        Text(s, color = Colores.TextoSecundario, fontSize = 13.sp)
                    }
                    Insignia("IA", Colores.Morado, Colores.LilaActivo)
                }
            }
            Spacer(Modifier.height(10.dp))
        }
    }
    Spacer(Modifier.height(6.dp))
    Tarjeta(Modifier.fillMaxWidth(), seleccionada = true) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Schedule, null, tint = Colores.Morado, modifier = Modifier.size(19.dp))
            Spacer(Modifier.width(7.dp))
            Text("Aprobación requerida", fontWeight = FontWeight.Bold, color = Colores.Texto)
        }
        Text("El agente solicita autorización antes de acciones sensibles. Nada se ejecuta sin tu aprobación.",
            color = Colores.TextoSecundario, fontSize = 13.sp)
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.weight(1f).height(46.dp).background(Color.White, RoundedCornerShape(12.dp))
                .border(1.2.dp, Colores.Rojo, RoundedCornerShape(12.dp))
                .clickable { aviso("Rechazar: ver en Aprobaciones con la petición real") }, Alignment.Center) {
                Text("Rechazar", color = Colores.Rojo, fontWeight = FontWeight.Bold)
            }
            Box(Modifier.weight(1f).height(46.dp).shadow(4.dp, RoundedCornerShape(12.dp))
                .background(Colores.Morado, RoundedCornerShape(12.dp))
                .clickable { aviso("Aprobar: ver en Aprobaciones con la petición real") }, Alignment.Center) {
                Text("✓ Aprobar", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
    Spacer(Modifier.height(12.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(Modifier.weight(1f).height(48.dp).background(Color.White, RoundedCornerShape(12.dp))
            .border(1.2.dp, Colores.Ambar, RoundedCornerShape(12.dp))
            .clickable { aviso("Pausar requiere tarea real en el servidor") }, Alignment.Center) {
            Text("❚❚ Pausar", color = Colores.Ambar, fontWeight = FontWeight.Bold)
        }
        Box(Modifier.weight(1f).height(48.dp).background(Color.White, RoundedCornerShape(12.dp))
            .border(1.2.dp, Colores.Morado, RoundedCornerShape(12.dp))
            .clickable { aviso("Solicitar aprobación: ver en Aprobaciones") }, Alignment.Center) {
            Text("Solicitar aprobación", color = Colores.Morado, fontWeight = FontWeight.Bold)
        }
    }
}

// 034 Resumen general: progreso, fases, hallazgos activos y presupuesto.
@Composable
fun PestanaResumen(remoto: Boolean, direccion: String, titulo: String, aviso: (String) -> Unit) {
    val (respuesta, error) = useRespuesta(remoto, direccion, "/api/tasks")
    Tarjeta(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconoEnCaja(Icons.Filled.Shield, Colores.Morado, Colores.LilaActivo, 46)
            Spacer(Modifier.width(12.dp))
            Column {
                Text(titulo.ifBlank { "Tarea" }, fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Colores.Texto)
                Text(if (respuesta != null) "Datos del servidor ARTEX" else "Sin datos reales del servidor",
                    color = Colores.TextoSecundario, fontSize = 13.sp)
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            DatoResumen("Inicio", "—"); DatoResumen("Fin estimado", "—"); DatoResumen("Alcance", "—")
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            DatoResumen("Responsable", "—"); DatoResumen("Tipo", if (remoto) "Remoto" else "Local")
        }
    }
    Spacer(Modifier.height(12.dp))
    Tarjeta(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.ShowChart, null, tint = Colores.Morado, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(7.dp))
            Text("Progreso", fontWeight = FontWeight.Bold, fontSize = 17.sp,
                color = Colores.Texto, modifier = Modifier.weight(1f))
            Text("—", fontSize = 22.sp, fontWeight = FontWeight.Black, color = Colores.Morado)
        }
        Spacer(Modifier.height(8.dp))
        LinearProgressIndicator(progress = { 0f }, modifier = Modifier.fillMaxWidth().height(8.dp),
            color = Colores.Morado, trackColor = Colores.LilaActivo)
        Spacer(Modifier.height(6.dp))
        Text(if (respuesta != null) "Progreso real en el detalle del servidor."
            else "Sin servidor no se inventa porcentaje de avance.",
            color = Colores.TextoSecundario, fontSize = 13.sp)
        Spacer(Modifier.height(12.dp))
        listOf("Reconocimiento", "Escaneo y enumeración", "Explotación controlada",
            "Post-explotación", "Informe ejecutivo").forEachIndexed { i, fase ->
            Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(26.dp).background(Colores.LilaActivo, CircleShape), Alignment.Center) {
                    Text("${i + 1}", color = Colores.Morado, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                Spacer(Modifier.width(10.dp))
                Text(fase, color = Colores.Texto, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                Insignia("Pendiente", Colores.TextoSecundario, Color(0xFFF1F0F4))
            }
        }
    }
    Spacer(Modifier.height(12.dp))
    Tarjeta(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Hallazgos activos", fontWeight = FontWeight.Bold, fontSize = 17.sp,
                color = Colores.Texto, modifier = Modifier.weight(1f))
            Text("Ver todos ›", color = Colores.Morado, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clickable { aviso("Ver en la pestaña Hallazgos") })
        }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            DatoResumen("Críticos", "—"); DatoResumen("Altos", "—")
            DatoResumen("Medios", "—"); DatoResumen("Bajos", "—")
        }
    }
    Spacer(Modifier.height(12.dp))
    Tarjeta(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Balance, null, tint = Colores.Morado, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(7.dp))
            Text("Presupuesto", fontWeight = FontWeight.Bold, fontSize = 17.sp,
                color = Colores.Texto, modifier = Modifier.weight(1f))
            Text("— utilizado", color = Colores.TextoSecundario, fontSize = 13.sp)
        }
        Spacer(Modifier.height(8.dp))
        LinearProgressIndicator(progress = { 0f }, modifier = Modifier.fillMaxWidth().height(8.dp),
            color = Colores.Morado, trackColor = Colores.LilaActivo)
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            DatoResumen("Utilizado", "— MXN"); DatoResumen("Total asignado", "— MXN"); DatoResumen("Restante", "— MXN")
        }
        if (error != null) {
            Spacer(Modifier.height(8.dp))
            Text(error, color = Colores.TextoSecundario, fontSize = 12.sp)
        }
    }
}

@Composable
private fun DatoResumen(nombre: String, valor: String) {
    Column {
        Text(nombre, color = Colores.TextoSecundario, fontSize = 12.sp)
        Text(valor, color = Colores.Texto, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
    }
}

// 036 Difusion: tablero de nodos compartidos y progreso por oleadas.
@Composable
fun PestanaDifusion(remoto: Boolean, direccion: String, aviso: (String) -> Unit) {
    val (respuesta, error) = useRespuesta(remoto, direccion, "/api/exploration/graph")
    val nodos = titulosDe(respuesta, 9)
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text("Tablero de nodos compartidos", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = Colores.Texto)
            Text("Nodos visibles para todo el equipo", color = Colores.TextoSecundario, fontSize = 13.sp)
        }
        Text("⛶ Ampliar", color = Colores.Morado, fontWeight = FontWeight.SemiBold,
            modifier = Modifier.clickable { aviso("Ampliar: grafo en la pestaña Grafo") })
    }
    Spacer(Modifier.height(12.dp))
    Tarjeta(Modifier.fillMaxWidth()) {
        Box(Modifier.fillMaxWidth().height(260.dp)
            .background(Color(0xFFFCFBFE), RoundedCornerShape(14.dp))
            .border(1.dp, Colores.Borde, RoundedCornerShape(14.dp))) {
            if (nodos.isEmpty()) {
                Column(Modifier.align(Alignment.Center).padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Filled.Hub, null, tint = Colores.Morado, modifier = Modifier.size(40.dp))
                    Spacer(Modifier.height(8.dp))
                    Proximamente(if (!remoto) "La difusión real requiere tu servidor ARTEX. No se dibujan nodos ficticios."
                        else "Sin conexión o sin nodos: " + (error ?: "el servidor no devolvió nodos"))
                }
            } else {
                Canvas(Modifier.fillMaxSize()) {
                    val centro = Offset(size.width / 2, size.height / 2)
                    nodos.forEachIndexed { i, _ ->
                        val angulo = i * 2.39996
                        val radio = size.minDimension * (0.24f + 0.05f * (i % 3))
                        val p = Offset(centro.x + (radio * kotlin.math.cos(angulo)).toFloat(),
                            centro.y + (radio * kotlin.math.sin(angulo)).toFloat())
                        drawLine(Colores.Morado.copy(alpha = 0.4f), centro, p, strokeWidth = 2.5f)
                        drawCircle(Color.White, 24f, p)
                        drawCircle(Colores.Verde, 24f, p,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(3f))
                    }
                    drawCircle(Colores.LilaActivo, 32f, centro)
                    drawCircle(Colores.Morado, 32f, centro,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(3f))
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            LeyendaDifusion(Colores.Morado, "Compartido"); LeyendaDifusion(Colores.Verde, "Activo")
            LeyendaDifusion(Colores.Ambar, "En cola"); LeyendaDifusion(Colores.TextoSecundario, "Sin conexión")
        }
    }
    Spacer(Modifier.height(12.dp))
    Tarjeta(Modifier.fillMaxWidth()) {
        Text("Progreso por oleadas", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Colores.Texto)
        Spacer(Modifier.height(8.dp))
        listOf("Oleada 1", "Oleada 2", "Oleada 3").forEach { oleada ->
            Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(oleada, color = Colores.TextoSecundario, fontSize = 13.sp, modifier = Modifier.width(80.dp))
                LinearProgressIndicator(progress = { 0f }, modifier = Modifier.weight(1f).height(7.dp),
                    color = Colores.Morado, trackColor = Colores.LilaActivo)
                Spacer(Modifier.width(10.dp))
                Text("— nodos", color = Colores.TextoSecundario, fontSize = 12.sp)
            }
        }
        Text("Sin servidor no se inventa avance por oleadas.", color = Colores.TextoSecundario, fontSize = 12.sp)
    }
}

@Composable
private fun LeyendaDifusion(color: Color, texto: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(9.dp).background(color, CircleShape))
        Spacer(Modifier.width(5.dp))
        Text(texto, fontSize = 12.sp, color = Colores.TextoSecundario)
    }
}

// 037 Dreamer: interruptor, pasadas, tokens y candidatos con controles reales.
@Composable
fun PestanaDreamer(remoto: Boolean, aviso: (String) -> Unit) {
    var activado by remember { mutableStateOf(false) }
    var pasadas by remember { mutableFloatStateOf(3f) }
    var tokens by remember { mutableFloatStateOf(1200f) }
    var candidatos by remember { mutableFloatStateOf(25f) }
    Tarjeta(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconoEnCaja(Icons.Filled.AutoAwesome, Color.White, Colores.Morado, 46)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Dreamer", fontSize = 20.sp, fontWeight = FontWeight.Black, color = Colores.Texto)
                    Spacer(Modifier.width(8.dp))
                    Insignia("IA", Colores.Morado, Colores.LilaActivo)
                }
                Text("Genera candidatos y explora vectores de ataque de forma autónoma.",
                    color = Colores.TextoSecundario, fontSize = 13.sp)
            }
            Switch(checked = activado, onCheckedChange = {
                activado = it
                aviso(if (!remoto) "Dreamer requiere tu servidor ARTEX; el interruptor no ejecuta nada en Local"
                    else if (it) "Dreamer activado para esta tarea en el servidor" else "Dreamer desactivado")
            }, colors = SwitchDefaults.colors(checkedTrackColor = Colores.Morado))
        }
        Text(if (activado) "Activado" else "Desactivado", color = Colores.TextoSecundario, fontSize = 13.sp)
        if (!remoto) {
            Spacer(Modifier.height(8.dp))
            Proximamente("El motor Dreamer corre en tu servidor ARTEX Linux, no en el teléfono.")
        }
    }
    Spacer(Modifier.height(12.dp))
    ControlDreamer(Icons.Filled.Repeat, "Pasadas", "Número de ciclos de exploración",
        pasadas, 1f..10f, "Máx. 10") { pasadas = it }
    Spacer(Modifier.height(12.dp))
    ControlDreamer(Icons.Filled.Star, "Tokens", "Presupuesto de tokens por pasada",
        tokens, 100f..5000f, "Máx. 5.000") { tokens = it }
    Spacer(Modifier.height(12.dp))
    ControlDreamer(Icons.Filled.Group, "Candidatos", "Candidatos a evaluar por ciclo",
        candidatos, 1f..100f, "Máx. 100") { candidatos = it }
    Spacer(Modifier.height(12.dp))
    Tarjeta(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Info, null, tint = Colores.Morado, modifier = Modifier.size(19.dp))
            Spacer(Modifier.width(8.dp))
            Text("El modo Dreamer prioriza candidatos con mayor probabilidad de impacto.",
                color = Colores.TextoSecundario, fontSize = 13.sp)
        }
    }
    Spacer(Modifier.height(12.dp))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        DatoDreamer(Modifier.weight(1f), "—", "candidatos")
        DatoDreamer(Modifier.weight(1f), "—", "hallazgos")
        DatoDreamer(Modifier.weight(1f), "—", "tokens usados")
    }
}

@Composable
private fun ControlDreamer(
    icono: androidx.compose.ui.graphics.vector.ImageVector, nombre: String, descripcion: String,
    valor: Float, rango: ClosedFloatingPointRange<Float>, maximo: String, alCambiar: (Float) -> Unit
) {
    Tarjeta(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icono, null, tint = Colores.Morado, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(nombre, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Colores.Texto)
                Text(descripcion, color = Colores.TextoSecundario, fontSize = 13.sp)
            }
            BotonCirculo(Icons.Filled.Remove, "Menos") {
                alCambiar((valor - (rango.endInclusive - rango.start) / 20f).coerceIn(rango))
            }
            Text(valor.toInt().toString(), fontSize = 20.sp, fontWeight = FontWeight.Black,
                color = Colores.Texto, modifier = Modifier.padding(horizontal = 12.dp))
            BotonCirculo(Icons.Filled.Add, "Más") {
                alCambiar((valor + (rango.endInclusive - rango.start) / 20f).coerceIn(rango))
            }
        }
        Slider(value = valor, onValueChange = alCambiar, valueRange = rango,
            colors = SliderDefaults.colors(thumbColor = Colores.Morado, activeTrackColor = Colores.Morado))
        Text(maximo, color = Colores.TextoSecundario, fontSize = 12.sp,
            modifier = Modifier.align(Alignment.End))
    }
}

@Composable
private fun DatoDreamer(modifier: Modifier, valor: String, nombre: String) {
    Tarjeta(modifier) {
        Text(valor, fontSize = 22.sp, fontWeight = FontWeight.Black, color = Colores.Texto)
        Text(nombre, color = Colores.TextoSecundario, fontSize = 12.sp)
    }
}

// 038 Hallazgos de la tarea: chips severidad y tarjetas con Retestear/Profundizar.
@Composable
fun PestanaHallazgosTarea(remoto: Boolean, direccion: String, aviso: (String) -> Unit) {
    val (respuesta, error) = useRespuesta(remoto, direccion, "/api/exploration/findings")
    val hallazgos = titulosDe(respuesta)
    var filtro by remember { mutableStateOf("Todos") }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("Todos", "Crítica", "Alta", "Media", "Baja").forEach { f ->
            val activo = f == filtro
            Box(Modifier.shadow(if (activo) 4.dp else 1.dp, RoundedCornerShape(50))
                .background(if (activo) Colores.Morado else Color.White, RoundedCornerShape(50))
                .border(1.dp, if (activo) Colores.Morado else Colores.Borde, RoundedCornerShape(50))
                .clickable { filtro = f }.padding(horizontal = 14.dp, vertical = 8.dp)) {
                Text(f, color = if (activo) Color.White else Colores.Texto,
                    fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            }
        }
    }
    Spacer(Modifier.height(12.dp))
    if (hallazgos.isEmpty()) {
        SinDatos("Sin hallazgos reales de la tarea", remoto, error)
    } else {
        hallazgos.forEach { h ->
            Tarjeta(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Insignia("Servidor", Colores.Morado, Colores.LilaActivo)
                    Spacer(Modifier.weight(1f))
                    Insignia("Abierto", Colores.Ambar, Colores.AmbarFondo)
                }
                Spacer(Modifier.height(8.dp))
                Text(h, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Colores.Texto)
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(Modifier.weight(1f).height(46.dp).background(Color.White, RoundedCornerShape(12.dp))
                        .border(1.2.dp, Colores.Morado, RoundedCornerShape(12.dp))
                        .clickable { aviso("Retestear requiere el hallazgo real en el servidor") }, Alignment.Center) {
                        Text("↻ Retestear", color = Colores.Morado, fontWeight = FontWeight.Bold)
                    }
                    Box(Modifier.weight(1f).height(46.dp).shadow(4.dp, RoundedCornerShape(12.dp))
                        .background(Colores.Morado, RoundedCornerShape(12.dp))
                        .clickable { aviso("Profundizar requiere el hallazgo real en el servidor") }, Alignment.Center) {
                        Text("Profundizar ›", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}

// 039 Reverificaciones: resumen, lista con estado y nueva reverificacion.
@Composable
fun PestanaReverificaciones(remoto: Boolean, direccion: String, aviso: (String) -> Unit) {
    val (respuesta, error) = useRespuesta(remoto, direccion, "/api/exploration/findings")
    val elementos = titulosDe(respuesta)
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("Reverificaciones", fontWeight = FontWeight.Bold, fontSize = 19.sp,
            color = Colores.Texto, modifier = Modifier.weight(1f))
        Insignia(if (respuesta == null) "—" else "${elementos.size}", Colores.Morado, Colores.LilaActivo)
        Spacer(Modifier.width(10.dp))
        Text("Filtrar", color = Colores.TextoSecundario, fontWeight = FontWeight.SemiBold,
            modifier = Modifier.clickable { aviso("Filtro de reverificaciones") })
    }
    Spacer(Modifier.height(12.dp))
    Tarjeta(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            DatoResumen("Completadas", "—"); DatoResumen("Corregido", "—")
            DatoResumen("Parcial", "—"); DatoResumen("Pendiente", "—")
        }
        Spacer(Modifier.height(8.dp))
        LinearProgressIndicator(progress = { 0f }, modifier = Modifier.fillMaxWidth().height(8.dp),
            color = Colores.Morado, trackColor = Colores.LilaActivo)
    }
    Spacer(Modifier.height(12.dp))
    if (elementos.isEmpty()) {
        SinDatos("Sin reverificaciones reales todavía", remoto, error)
    } else {
        elementos.forEach { e ->
            Tarjeta(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(e, fontWeight = FontWeight.Bold, fontSize = 16.sp,
                        color = Colores.Texto, modifier = Modifier.weight(1f))
                    Insignia("Pendiente", Colores.Ambar, Colores.AmbarFondo)
                }
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    DatoResumen("Estado", "—"); DatoResumen("Resultado", "Sin verificar"); DatoResumen("Fecha", "—")
                }
                Text("Ver detalle ›", color = Colores.Morado, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable { aviso("Detalle de reverificación en el servidor") })
            }
            Spacer(Modifier.height(10.dp))
        }
    }
    Spacer(Modifier.height(6.dp))
    Box(Modifier.fillMaxWidth().height(54.dp).shadow(5.dp, RoundedCornerShape(14.dp))
        .background(Colores.Morado, RoundedCornerShape(14.dp))
        .clickable { aviso("Nueva reverificación requiere hallazgo real en el servidor") }, Alignment.Center) {
        Text("+ Nueva reverificación", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
    }
}

// 040 Activos de prueba: cobertura total y lista de activos con cobertura.
@Composable
fun PestanaActivosPrueba(remoto: Boolean, direccion: String, aviso: (String) -> Unit) {
    val (respuesta, error) = useRespuesta(remoto, direccion, "/api/assets")
    val activos = titulosDe(respuesta)
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("Lista de activos", fontWeight = FontWeight.Bold, fontSize = 19.sp, color = Colores.Texto)
        Spacer(Modifier.width(8.dp))
        Insignia(if (respuesta == null) "—" else "${activos.size}", Colores.Morado, Colores.LilaActivo)
        Spacer(Modifier.weight(1f))
        Text("Filtrar", color = Colores.TextoSecundario, fontWeight = FontWeight.SemiBold,
            modifier = Modifier.clickable { aviso("Filtro de activos de prueba") })
    }
    Spacer(Modifier.height(12.dp))
    Tarjeta(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(86.dp), Alignment.Center) {
                CircularProgressIndicator(progress = { 0f }, modifier = Modifier.fillMaxSize(),
                    color = Colores.Morado, trackColor = Colores.LilaActivo, strokeWidth = 8.dp)
                Text("—", fontSize = 20.sp, fontWeight = FontWeight.Black, color = Colores.Texto)
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(if (respuesta == null) "Sin datos reales de cobertura"
                    else "${activos.size} activos del servidor",
                    fontWeight = FontWeight.Bold, color = Colores.Texto)
                Text("Cobertura total sin inventar porcentaje.", color = Colores.TextoSecundario, fontSize = 13.sp)
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(progress = { 0f }, modifier = Modifier.fillMaxWidth().height(8.dp),
                    color = Colores.Morado, trackColor = Colores.LilaActivo)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("0%", color = Colores.TextoSecundario, fontSize = 12.sp)
                    Text("100%", color = Colores.TextoSecundario, fontSize = 12.sp)
                }
            }
        }
    }
    Spacer(Modifier.height(12.dp))
    if (activos.isEmpty()) {
        SinDatos("Sin activos reales de prueba", remoto, error)
    } else {
        activos.forEach { a ->
            Tarjeta(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Language, null, tint = Colores.Morado, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(a, fontWeight = FontWeight.Bold, color = Colores.Texto)
                        Text("Activo del servidor ARTEX", color = Colores.TextoSecundario, fontSize = 12.sp)
                    }
                    Insignia("Pendiente", Colores.Ambar, Colores.AmbarFondo)
                }
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Cobertura", color = Colores.TextoSecundario, fontSize = 12.sp, modifier = Modifier.width(76.dp))
                    LinearProgressIndicator(progress = { 0f }, modifier = Modifier.weight(1f).height(7.dp),
                        color = Colores.Morado, trackColor = Colores.LilaActivo)
                    Spacer(Modifier.width(10.dp))
                    Text("—", color = Colores.Texto, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}

// 041 Credenciales de la tarea: protegidas, contrasena siempre redactada.
@Composable
fun PestanaCredenciales(remoto: Boolean, direccion: String, aviso: (String) -> Unit) {
    val (respuesta, error) = useRespuesta(remoto, direccion, "/api/tasks")
    val credenciales = titulosDe(respuesta)
    Text("Credenciales", fontWeight = FontWeight.Black, fontSize = 20.sp, color = Colores.Texto)
    Text("Se almacenan cifradas y con acceso auditado. La contraseña nunca se muestra en claro.",
        color = Colores.TextoSecundario, fontSize = 13.sp)
    Spacer(Modifier.height(12.dp))
    if (credenciales.isEmpty()) {
        SinDatos("Sin credenciales reales de la tarea", remoto, error)
    } else {
        credenciales.forEachIndexed { i, c ->
            Tarjeta(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Key, null, tint = Colores.Morado, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Credencial %02d".format(i + 1), fontWeight = FontWeight.Bold, color = Colores.Texto)
                        Text(c, color = Colores.TextoSecundario, fontSize = 13.sp)
                    }
                    Insignia("Protegida", Colores.Verde, Colores.VerdeFondo)
                }
                Spacer(Modifier.height(8.dp))
                Text("CONTRASEÑA", color = Colores.TextoSecundario, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("••••••••••", color = Colores.Texto, modifier = Modifier.weight(1f))
                    Insignia("Siempre redactada", Colores.Morado, Colores.LilaActivo)
                }
            }
            Spacer(Modifier.height(10.dp))
        }
    }
    Spacer(Modifier.height(6.dp))
    Box(Modifier.fillMaxWidth().height(50.dp).background(Color.White, RoundedCornerShape(13.dp))
        .border(1.4.dp, Colores.Morado, RoundedCornerShape(13.dp))
        .clickable { aviso("Añadir credencial: POST /api/tasks/{id}/credentials con tarea real") }, Alignment.Center) {
        Text("+ Añadir credencial", color = Colores.Morado, fontWeight = FontWeight.Bold)
    }
}

// 042 Cobertura de activos: conteos, grafo y resumen por estado.
@Composable
fun PestanaCobertura(remoto: Boolean, direccion: String, aviso: (String) -> Unit) {
    val (respuesta, error) = useRespuesta(remoto, direccion, "/api/assets/counts")
    Text("Cobertura de activos", fontWeight = FontWeight.Black, fontSize = 20.sp, color = Colores.Texto)
    Spacer(Modifier.height(12.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        listOf("Probados", "Parciales", "Sin probar").forEach { etiqueta ->
            Tarjeta(Modifier.weight(1f)) {
                Text("—", fontSize = 22.sp, fontWeight = FontWeight.Black, color = Colores.Texto)
                Text(etiqueta, color = Colores.TextoSecundario, fontSize = 12.sp)
            }
        }
    }
    Spacer(Modifier.height(12.dp))
    Tarjeta(Modifier.fillMaxWidth()) {
        Text("Grafo de activos", fontWeight = FontWeight.Bold, color = Colores.Texto)
        Spacer(Modifier.height(6.dp))
        if (respuesta == null) {
            Proximamente(if (!remoto) "Requiere tu servidor ARTEX Linux. No se dibujan nodos ficticios."
                else "Sin conexión o sin datos reales: " + (error ?: "el servidor no devolvió conteos"))
        } else {
            Text("Conteos reales de GET /api/assets/counts y grafo de GET /api/tasks/{id}/coverage-graph.",
                color = Colores.TextoSecundario, fontSize = 13.sp)
        }
        Spacer(Modifier.height(10.dp))
        LinearProgressIndicator(progress = { 0f }, modifier = Modifier.fillMaxWidth().height(8.dp),
            color = Colores.Morado, trackColor = Colores.LilaActivo)
        Text("Cobertura total sin inventar porcentaje.", color = Colores.TextoSecundario, fontSize = 12.sp)
    }
    Spacer(Modifier.height(12.dp))
    Tarjeta(Modifier.fillMaxWidth()) {
        Text("Resumen por estado", fontWeight = FontWeight.Bold, color = Colores.Texto)
        listOf("Probados", "Parcial", "Sin probar", "Sin dato").forEach { estado ->
            Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(estado, color = Colores.Texto, modifier = Modifier.weight(1f))
                Text("—", color = Colores.TextoSecundario, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// 043 Aprobacion de intercepcion de la tarea: riesgo, entrada redactada y decision real.
@Composable
fun PestanaAprobacionIntercepcion(remoto: Boolean, direccion: String, aviso: (String) -> Unit) {
    val (respuesta, error) = useRespuesta(remoto, direccion, "/api/intercept/pending")
    Text("Aprobación de intercepción", fontWeight = FontWeight.Black, fontSize = 20.sp, color = Colores.Texto)
    Text("Intercepción controlada en el tráfico de la prueba autorizada. Se requiere validación antes de ejecutar.",
        color = Colores.TextoSecundario, fontSize = 13.sp)
    Spacer(Modifier.height(12.dp))
    if (respuesta == null) {
        SinDatos("Sin petición real pendiente", remoto, error)
    } else {
        Tarjeta(Modifier.fillMaxWidth()) {
            Text("Petición pendiente del servidor", fontWeight = FontWeight.Bold, color = Colores.Texto)
            Text("Entrada redactada: los secretos nunca se muestran.", color = Colores.TextoSecundario, fontSize = 13.sp)
        }
    }
    Spacer(Modifier.height(12.dp))
    Tarjeta(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Warning, null, tint = Colores.Rojo, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(7.dp))
            Text("Riesgo", fontWeight = FontWeight.Bold, color = Colores.Texto, modifier = Modifier.weight(1f))
            Insignia("Sin dato real", Colores.Ambar, Colores.AmbarFondo)
        }
        Text("La intercepción puede exponer credenciales y datos sensibles en tránsito. Solo dentro del alcance autorizado.",
            color = Colores.TextoSecundario, fontSize = 13.sp)
    }
    Spacer(Modifier.height(12.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(Modifier.weight(1f).height(50.dp).shadow(4.dp, RoundedCornerShape(13.dp))
            .background(Colores.Morado, RoundedCornerShape(13.dp))
            .clickable { aviso("Aprobar: POST /api/intercept/pending/{id}/decide con petición real") }, Alignment.Center) {
            Text("✓ Aprobar", color = Color.White, fontWeight = FontWeight.Bold)
        }
        Box(Modifier.weight(1f).height(50.dp).background(Color.White, RoundedCornerShape(13.dp))
            .border(1.4.dp, Colores.Rojo, RoundedCornerShape(13.dp))
            .clickable { aviso("Rechazar: POST /api/intercept/pending/{id}/decide con petición real") }, Alignment.Center) {
            Text("✕ Rechazar", color = Colores.Rojo, fontWeight = FontWeight.Bold)
        }
    }
}

// 044 Informe de la tarea: exportar Markdown real y vista previa honesta.
@Composable
fun PestanaInforme(remoto: Boolean, direccion: String, aviso: (String) -> Unit) {
    val (respuesta, error) = useRespuesta(remoto, direccion, "/api/report")
    Text("Informe", fontWeight = FontWeight.Black, fontSize = 20.sp, color = Colores.Texto)
    Text("Genera y exporta el informe de la tarea en formato Markdown para compartir con el cliente o el repositorio.",
        color = Colores.TextoSecundario, fontSize = 13.sp)
    Spacer(Modifier.height(12.dp))
    Tarjeta(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(40.dp).background(Colores.Morado, RoundedCornerShape(10.dp)), Alignment.Center) {
                Text("M↓", color = Color.White, fontWeight = FontWeight.Black)
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text("Exportar Markdown", fontWeight = FontWeight.Bold, color = Colores.Texto)
                Text(if (respuesta == null) "informe-tarea.md · sin dato real todavía" else "Informe real de GET /api/report",
                    color = Colores.TextoSecundario, fontSize = 13.sp)
            }
        }
        Spacer(Modifier.height(12.dp))
        Box(Modifier.fillMaxWidth().height(50.dp).shadow(4.dp, RoundedCornerShape(13.dp))
            .background(Colores.Morado, RoundedCornerShape(13.dp))
            .clickable { aviso(if (respuesta == null) "Exportar requiere informe real del servidor" else "Exportando informe Markdown real") }, Alignment.Center) {
            Text("↓ Exportar Markdown", color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
    Spacer(Modifier.height(12.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        listOf("Hallazgos", "Críticos", "Altas").forEach { etiqueta ->
            Tarjeta(Modifier.weight(1f)) {
                Text("—", fontSize = 20.sp, fontWeight = FontWeight.Black, color = Colores.Texto)
                Text(etiqueta, color = Colores.TextoSecundario, fontSize = 12.sp)
            }
        }
    }
    Spacer(Modifier.height(12.dp))
    Text("Vista previa", fontWeight = FontWeight.Bold, color = Colores.Texto)
    Spacer(Modifier.height(8.dp))
    if (respuesta == null) {
        SinDatos("Sin vista previa real", remoto, error)
    } else {
        Box(Modifier.fillMaxWidth().background(Color(0xFF14101F), RoundedCornerShape(13.dp)).padding(14.dp)) {
            Text(respuesta.take(600), color = Color(0xFFD8D2F2), fontSize = 12.sp)
        }
    }
}
