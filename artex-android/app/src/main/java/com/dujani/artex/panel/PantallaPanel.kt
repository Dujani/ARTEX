package com.dujani.artex.panel

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dujani.artex.componentes.*
import com.dujani.artex.motor3d.MotorRelieve
import com.dujani.artex.red.ClienteArtex
import com.dujani.artex.tema.Colores

// Imagen 002 Panel. Datos reales de GET /api/stats del servidor original;
// sin servidor, guiones y PRÓXIMAMENTE con motivo, nunca cifras inventadas.
@Composable
fun PantallaPanel(remoto: Boolean, direccion: String, irA: (String) -> Unit, alEntrarLocal: () -> Unit = {}, forzarSinConexion: Boolean = false) {
    var reintento by remember { mutableIntStateOf(0) }
    var stats by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(remoto, direccion, reintento) {
        if (remoto) {
            val r = ClienteArtex.obtener(direccion, "/api/stats")
            if (r.isSuccess) stats = r.getOrNull() else error = r.exceptionOrNull()?.message
        }
    }
    fun cifra(claves: List<String>): String {
        val s = stats ?: return "—"
        for (c in claves) ClienteArtex.numero(s, c)?.let { return it.toString() }
        return "—"
    }

    // Imagen 032: Panel sin conexion conforme a su imagen.
    if (forzarSinConexion || (remoto && error != null && stats == null)) {
        PantallaPanelSinConexion(error, alReintentar = { error = null; reintento++ },
            alEntrarLocal = alEntrarLocal, irA = irA)
        return
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Cabecera("SEGURIDAD OPERATIVA") {
            Column(
                Modifier.background(if (remoto && error == null) Colores.VerdeFondo else Colores.AmbarFondo, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 5.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(if (remoto) "● REMOTO" else "● LOCAL", fontSize = 12.sp, fontWeight = FontWeight.Bold,
                    color = if (remoto && error == null) Colores.Verde else Colores.Ambar)
                Text(if (remoto && error == null) "conectado" else "sin conexión", fontSize = 11.sp,
                    color = if (remoto && error == null) Colores.Verde else Colores.Ambar)
            }
            Spacer(Modifier.width(10.dp))
            BotonCirculo(Icons.Filled.Search, "Buscar") { irA("Tareas") }
        }
        Column(Modifier.padding(horizontal = 18.dp)) {
            Row(verticalAlignment = Alignment.Bottom) {
                Column(Modifier.weight(1f)) {
                    Text("Panel", fontSize = 30.sp, fontWeight = FontWeight.Black, color = Colores.Texto)
                    Text("Resumen de tu entorno de seguridad", color = Colores.TextoSecundario, fontSize = 13.sp, maxLines = 1)
                }
                if (stats == null) Text("⚗ SIN DATOS REALES", fontSize = 10.sp, fontWeight = FontWeight.Bold,
                    color = Colores.Morado,
                    modifier = Modifier.background(Colores.LilaActivo, RoundedCornerShape(8.dp)).padding(horizontal = 8.dp, vertical = 5.dp))
            }
            if (!remoto) {
                Spacer(Modifier.height(8.dp))
                Proximamente("Modo Local: métricas del motor completo requieren tu servidor ARTEX Linux.")
            } else if (error != null) {
                Spacer(Modifier.height(8.dp))
                Text("Sin conexión con el servidor ARTEX.", color = Colores.Rojo, fontSize = 13.sp)
            }
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Metrica(Modifier.weight(1f), Icons.Filled.Assignment, Colores.Morado, Colores.LilaActivo,
                    cifra(listOf("active_tasks", "tasks_active", "tasks")), "Tareas activas", if (stats == null) "Sin dato real" else "Dato del servidor", Colores.Verde) { irA("Tareas") }
                Metrica(Modifier.weight(1f), Icons.Filled.Search, Colores.Azul, Colores.AzulFondo,
                    cifra(listOf("findings", "total_findings")), "Hallazgos", if (stats == null) "Sin dato real" else "Dato del servidor", Colores.Azul) { irA("Hallazgos") }
            }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Metrica(Modifier.weight(1f), Icons.Filled.Warning, Colores.Rojo, Colores.RojoFondo,
                    cifra(listOf("critical", "critical_findings")), "Críticos", "Requieren atención", Colores.Rojo) { irA("Hallazgos") }
                Metrica(Modifier.weight(1f), Icons.Filled.Schedule, Colores.Ambar, Colores.AmbarFondo,
                    cifra(listOf("approvals", "pending_approvals")), "Aprobaciones", "Pendiente de revisión", Colores.Ambar) { irA("Más") }
            }
            Spacer(Modifier.height(16.dp))

            Tarjeta(Modifier.fillMaxWidth(), alTocar = { irA("Tareas") }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Actividad de los últimos 7 días", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Colores.Texto)
                        Text("Tareas y hallazgos por día", color = Colores.TextoSecundario, fontSize = 13.sp)
                    }
                    Row(Modifier.background(Color(0xFFF1F0F4), RoundedCornerShape(10.dp)).padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Filled.CalendarMonth, null, tint = Colores.TextoSecundario, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(6.dp)); Text("7 días", fontSize = 13.sp, color = Colores.Texto); Icon(Icons.Filled.KeyboardArrowDown, null, tint = Colores.TextoSecundario, modifier = Modifier.size(16.dp)) }
                }
                Spacer(Modifier.height(12.dp))
                val serie = stats?.let { s ->
                    Regex(""""activity"\s*:\s*\[([0-9,\s]+)]""").find(s)?.groupValues?.get(1)
                        ?.split(",")?.mapNotNull { it.trim().toFloatOrNull() }
                }
                if (serie.isNullOrEmpty()) {
                    Row {
                        Column(Modifier.height(120.dp), verticalArrangement = Arrangement.SpaceBetween) {
                            listOf("15", "10", "5", "0").forEach { Text(it, fontSize = 11.sp, color = Colores.TextoSecundario) }
                        }
                        Spacer(Modifier.width(8.dp))
                        Box(Modifier.weight(1f).height(120.dp), contentAlignment = Alignment.Center) {
                            Text("Sin serie real del servidor todavía.\nNo se dibujan datos ficticios.",
                                color = Colores.TextoSecundario, fontSize = 13.sp)
                        }
                    }
                    Row(Modifier.fillMaxWidth().padding(start = 28.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        listOf("Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom").forEach {
                            Text(it, fontSize = 12.sp, color = if (it == "Mié") Colores.Morado else Colores.TextoSecundario,
                                fontWeight = if (it == "Mié") FontWeight.Bold else FontWeight.Normal)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(8.dp).background(Colores.Morado, androidx.compose.foundation.shape.CircleShape))
                        Spacer(Modifier.width(6.dp))
                        Text("Actividad registrada", fontSize = 12.sp, color = Colores.TextoSecundario, modifier = Modifier.weight(1f))
                        Text("Total: — eventos", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Colores.Texto)
                    }
                } else {
                    GraficaActividad(serie)
                }
            }
            Spacer(Modifier.height(18.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Actividad reciente", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Colores.Texto, modifier = Modifier.weight(1f))
                TextButton(onClick = { irA("Tareas") }) { Text("Ver todo", color = Colores.Morado) }
            }
            Tarjeta(Modifier.fillMaxWidth(), alTocar = { irA("Tareas") }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoEnCaja(Icons.Filled.PlayCircle, Colores.Morado, Colores.LilaActivo)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Tareas", fontWeight = FontWeight.Bold, color = Colores.Texto)
                        Text(if (remoto) "Consulta tus evaluaciones en el servidor" else "Requieren servidor para ejecutarse",
                            color = Colores.TextoSecundario, fontSize = 13.sp)
                    }
                    Icon(Icons.Filled.ChevronRight, null, tint = Colores.TextoSecundario)
                }
            }
            Spacer(Modifier.height(12.dp))
            Tarjeta(Modifier.fillMaxWidth(), alTocar = { irA("Hallazgos") }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoEnCaja(Icons.Filled.Shield, Colores.Rojo, Colores.RojoFondo)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Hallazgos", fontWeight = FontWeight.Bold, color = Colores.Texto)
                        Text("Evidencia vinculada a cada hallazgo", color = Colores.TextoSecundario, fontSize = 13.sp)
                    }
                    Icon(Icons.Filled.ChevronRight, null, tint = Colores.TextoSecundario)
                }
            }
            Spacer(Modifier.height(12.dp))
            Tarjeta(Modifier.fillMaxWidth(), alTocar = { irA("Más") }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoEnCaja(Icons.Filled.HowToReg, Colores.Ambar, Colores.AmbarFondo)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Aprobaciones", fontWeight = FontWeight.Bold, color = Colores.Texto)
                        Text("Pendientes de revisión humana", color = Colores.TextoSecundario, fontSize = 13.sp)
                    }
                    Insignia("Pendiente", Colores.Ambar, Colores.AmbarFondo)
                    Icon(Icons.Filled.ChevronRight, null, tint = Colores.TextoSecundario)
                }
            }
            Spacer(Modifier.height(16.dp))
            MotorRelieve(Modifier.fillMaxWidth().height(70.dp))
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun Metrica(
    modifier: Modifier, icono: ImageVector, color: Color, fondo: Color,
    valor: String, nombre: String, subtexto: String, colorSub: Color, alTocar: () -> Unit
) {
    Tarjeta(modifier, alTocar = alTocar) {
        IconoEnCaja(icono, color, fondo, 40)
        Spacer(Modifier.height(6.dp))
        Text(valor, fontSize = 30.sp, fontWeight = FontWeight.Black,
            color = if (nombre == "Críticos") Colores.Rojo else Colores.Texto)
        Text(nombre, fontWeight = FontWeight.SemiBold, color = Colores.Texto)
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(7.dp).background(colorSub, androidx.compose.foundation.shape.CircleShape))
            Spacer(Modifier.width(6.dp))
            Text(subtexto, fontSize = 12.sp, color = Colores.TextoSecundario, modifier = Modifier.weight(1f))
            Icon(Icons.Filled.ChevronRight, null, tint = colorSub, modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
private fun GraficaActividad(serie: List<Float>) {
    Canvas(Modifier.fillMaxWidth().height(150.dp)) {
        val maximo = (serie.maxOrNull() ?: 1f).coerceAtLeast(1f)
        val pasoX = size.width / (serie.size - 1).coerceAtLeast(1)
        val camino = Path()
        serie.forEachIndexed { i, v ->
            val x = pasoX * i
            val y = size.height - (v / maximo) * (size.height - 16f) - 8f
            if (i == 0) camino.moveTo(x, y) else camino.lineTo(x, y)
        }
        drawPath(camino, Colores.Morado, style = Stroke(width = 5f))
        serie.forEachIndexed { i, v ->
            val x = pasoX * i
            val y = size.height - (v / maximo) * (size.height - 16f) - 8f
            drawCircle(Colores.Morado, 7f, Offset(x, y))
        }
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        listOf("Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom").forEach {
            Text(it, fontSize = 12.sp, color = Colores.TextoSecundario)
        }
    }
}
