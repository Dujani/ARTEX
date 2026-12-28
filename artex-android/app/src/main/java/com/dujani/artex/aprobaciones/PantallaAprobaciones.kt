package com.dujani.artex.aprobaciones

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dujani.artex.componentes.*
import com.dujani.artex.red.ClienteArtex
import com.dujani.artex.tema.Colores
import kotlinx.coroutines.launch

// Imagen 011 Aprobaciones (bucle 2026-12-28): titulo, subtitulo, segmentado
// Pendientes/Reglas/Registros, tarjeta de peticion interceptada con Aprobar y
// Rechazar, historial aprobada/rechazada y nota de registro.
// Datos reales del original: GET /api/intercept/pending, GET /api/intercept/history,
// POST /api/intercept/pending/{id}/decide {decision: allowed|denied}.
data class Solicitud(val id: String, val metodo: String, val ruta: String,
                     val tarea: String, val regla: String, val riesgo: String,
                     val operador: String, val estado: String)

@Composable
fun PantallaAprobaciones(remoto: Boolean, direccion: String) {
    var pestana by remember { mutableStateOf("Pendientes") }
    var pendientes by remember { mutableStateOf<List<Solicitud>>(emptyList()) }
    var historial by remember { mutableStateOf<List<Solicitud>>(emptyList()) }
    var error by remember { mutableStateOf<String?>(null) }
    var aviso by remember { mutableStateOf<String?>(null) }
    var cargado by remember { mutableStateOf(false) }
    val alcance = rememberCoroutineScope()

    fun parsear(texto: String): List<Solicitud> =
        Regex("""\{[^{}]*\}""").findAll(texto).mapNotNull { bloque ->
            fun campo(vararg claves: String): String? = claves.firstNotNullOfOrNull { c ->
                Regex(""""$c"\s*:\s*"?([^",}]{1,140})"?""").find(bloque.value)?.groupValues?.get(1)
            }
            val ruta = campo("path", "url", "target", "action", "summary") ?: return@mapNotNull null
            Solicitud(
                id = campo("id") ?: "",
                metodo = (campo("method") ?: "").uppercase(),
                ruta = ruta,
                tarea = campo("task_description", "task", "task_title") ?: "",
                regla = campo("rule_name", "rule", "matched_rule") ?: "",
                riesgo = campo("risk", "severity") ?: "",
                operador = campo("decided_by", "operator", "requested_by") ?: "",
                estado = campo("status", "decision") ?: ""
            )
        }.distinctBy { it.id + it.ruta }.take(30).toList()

    fun cargar() {
        if (!remoto) { cargado = true; return }
        alcance.launch {
            val r = ClienteArtex.obtener(direccion, "/api/intercept/pending")
            if (r.isSuccess) { pendientes = parsear(r.getOrNull() ?: ""); error = null }
            else error = r.exceptionOrNull()?.message
            ClienteArtex.obtener(direccion, "/api/intercept/history").getOrNull()?.let {
                historial = parsear(it)
            }
            cargado = true
        }
    }
    LaunchedEffect(remoto, direccion) { cargar() }

    fun decidir(s: Solicitud, decision: String) {
        if (s.id.isBlank()) { aviso = "La solicitud no trae ID real; no se decide a ciegas."; return }
        alcance.launch {
            val r = ClienteArtex.enviar(direccion, "/api/intercept/pending/${s.id}/decide",
                "{\"decision\":\"$decision\"}")
            aviso = if (r.isSuccess) {
                if (decision == "allowed") "Aprobada y registrada en el servidor"
                else "Rechazada y registrada en el servidor"
            } else "El servidor rechazó la decisión: " + (r.exceptionOrNull()?.message ?: "")
            cargar()
        }
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Cabecera("SEGURIDAD OPERATIVA") {
            BotonCirculo(Icons.Filled.Notifications, "Notificaciones") { aviso = "Notificaciones: ver en Más" }
            Spacer(Modifier.width(10.dp))
            Box(Modifier.size(42.dp).background(Colores.Morado, CircleShape), Alignment.Center) {
                Text("OP", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }
        Column(Modifier.padding(horizontal = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Aprobaciones", fontSize = 30.sp, fontWeight = FontWeight.Black, color = Colores.Texto)
                    Text("Intercepción y registros", color = Colores.TextoSecundario, fontSize = 14.sp)
                }
                Box(Modifier.size(54.dp).background(Colores.LilaActivo, CircleShape), Alignment.Center) {
                    Icon(Icons.Filled.Shield, null, tint = Colores.Morado, modifier = Modifier.size(28.dp))
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth().background(Color(0xFFF1F0F4), RoundedCornerShape(14.dp)).padding(4.dp)) {
                listOf("Pendientes", "Reglas", "Registros").forEach { p ->
                    val activo = pestana == p
                    Box(Modifier.weight(1f).shadow(if (activo) 3.dp else 0.dp, RoundedCornerShape(11.dp))
                        .background(if (activo) Color.White else Color.Transparent, RoundedCornerShape(11.dp))
                        .clickable { pestana = p }.padding(vertical = 9.dp), Alignment.Center) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(when (p) {
                                "Pendientes" -> Icons.Filled.Schedule
                                "Reglas" -> Icons.Filled.Tune
                                else -> Icons.Filled.Description
                            }, null, tint = if (activo) Colores.Morado else Colores.TextoSecundario,
                                modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(p, fontSize = 14.sp,
                                color = if (activo) Colores.Morado else Colores.TextoSecundario,
                                fontWeight = if (activo) FontWeight.Bold else FontWeight.Normal)
                            if (p == "Pendientes" && pendientes.isNotEmpty()) {
                                Spacer(Modifier.width(6.dp))
                                Box(Modifier.size(20.dp).background(Colores.Morado, CircleShape), Alignment.Center) {
                                    Text("${pendientes.size}", color = Color.White, fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(14.dp))

            when {
                !remoto -> Tarjeta(Modifier.fillMaxWidth()) {
                    Text("Sin aprobaciones en Local", fontWeight = FontWeight.Bold, color = Colores.Texto)
                    Spacer(Modifier.height(6.dp))
                    Proximamente("La intercepción vive en tu servidor ARTEX; en Local no se fingen decisiones.")
                }
                error != null -> Tarjeta(Modifier.fillMaxWidth()) {
                    Text("Sin conexión con el servidor", fontWeight = FontWeight.Bold, color = Colores.Rojo)
                    Text(error!!, color = Colores.TextoSecundario, fontSize = 13.sp)
                    Spacer(Modifier.height(6.dp))
                    Proximamente("Las solicitudes reales viven en tu servidor ARTEX; sin conexión no se muestran datos ficticios.")
                    TextButton(onClick = { error = null; cargar() }) { Text("Reintentar", color = Colores.Morado) }
                }
                pestana == "Reglas" -> Tarjeta(Modifier.fillMaxWidth()) {
                    Text("Reglas de intercepción", fontWeight = FontWeight.Bold, color = Colores.Texto)
                    Spacer(Modifier.height(6.dp))
                    Proximamente("Las reglas se editan en su apartado Reglas de intercepción, en su turno del bucle.")
                }
                pestana == "Registros" -> {
                    if (historial.isEmpty()) Tarjeta(Modifier.fillMaxWidth()) {
                        Text("Sin registros todavía", fontWeight = FontWeight.Bold, color = Colores.Texto)
                        Text("Cada decisión aprobada o rechazada quedará aquí con operador y marca de tiempo.",
                            color = Colores.TextoSecundario, fontSize = 13.sp)
                    } else historial.forEach { s -> TarjetaHistorial(s); Spacer(Modifier.height(12.dp)) }
                }
                pendientes.isEmpty() -> Tarjeta(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconoEnCaja(Icons.Filled.CheckCircle, Colores.Verde, Colores.VerdeFondo, 44)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(if (cargado) "Sin solicitudes pendientes" else "Cargando solicitudes…",
                                fontWeight = FontWeight.Bold, color = Colores.Texto, fontSize = 16.sp)
                            Text("Cuando una regla detenga una acción, aparecerá aquí para tu decisión.",
                                color = Colores.TextoSecundario, fontSize = 13.sp)
                        }
                    }
                }
                else -> pendientes.forEach { s ->
                    TarjetaPendiente(s, aprobar = { decidir(s, "allowed") }, rechazar = { decidir(s, "denied") })
                    Spacer(Modifier.height(14.dp))
                }
            }

            if (pestana == "Pendientes" && historial.isNotEmpty()) {
                Spacer(Modifier.height(2.dp))
                historial.take(4).forEach { s -> TarjetaHistorial(s); Spacer(Modifier.height(12.dp)) }
            }

            Row(Modifier.fillMaxWidth().background(Colores.LilaActivo, RoundedCornerShape(16.dp))
                .border(1.dp, Colores.Borde, RoundedCornerShape(16.dp)).padding(14.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(42.dp).background(Color.White, CircleShape), Alignment.Center) {
                    Icon(Icons.Filled.Lock, null, tint = Colores.Morado)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("Toda decisión queda registrada", fontWeight = FontWeight.Bold, color = Colores.Texto)
                    Text("Incluye operador, regla aplicada y marca de tiempo.",
                        color = Colores.TextoSecundario, fontSize = 12.sp)
                }
                Icon(Icons.Filled.ChevronRight, null, tint = Colores.TextoSecundario)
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
private fun TarjetaPendiente(s: Solicitud, aprobar: () -> Unit, rechazar: () -> Unit) {
    Tarjeta(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconoEnCaja(Icons.Filled.Bolt, Colores.Morado, Colores.LilaActivo, 40)
            Spacer(Modifier.width(10.dp))
            Text("PETICIÓN INTERCEPTADA", color = Colores.Morado, fontWeight = FontWeight.Bold,
                fontSize = 13.sp, letterSpacing = 1.sp, modifier = Modifier.weight(1f))
            Insignia("Activa", Colores.Verde, Colores.VerdeFondo)
        }
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth().background(Color(0xFFF6F5F9), RoundedCornerShape(12.dp))
            .border(1.dp, Colores.Borde, RoundedCornerShape(12.dp)).padding(10.dp),
            verticalAlignment = Alignment.CenterVertically) {
            if (s.metodo.isNotBlank()) {
                Text(s.metodo, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp,
                    modifier = Modifier.background(
                        if (s.metodo == "DELETE") Colores.Rojo else Colores.Morado, RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 5.dp))
                Spacer(Modifier.width(10.dp))
            }
            Text(s.ruta, fontWeight = FontWeight.SemiBold, color = Colores.Texto, fontSize = 15.sp,
                modifier = Modifier.weight(1f))
            Icon(Icons.Filled.ContentCopy, "Copiar", tint = Colores.TextoSecundario, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Dato(Modifier.weight(1f), "TAREA", s.tarea.ifBlank { "—" })
            Dato(Modifier.weight(1f), "REGLA QUE LA DETUVO", s.regla.ifBlank { "—" })
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Dato(Modifier.weight(1f), "RIESGO", s.riesgo.ifBlank { "Sin clasificar" })
            Dato(Modifier.weight(1f), "IDENTIDAD DEL OPERADOR", s.operador.ifBlank { "—" })
        }
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.weight(1f).height(52.dp).shadow(5.dp, RoundedCornerShape(14.dp))
                .background(Colores.Verde, RoundedCornerShape(14.dp)).clickable { aprobar() },
                Alignment.Center) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.CheckCircle, null, tint = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text("Aprobar", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
            Box(Modifier.weight(1f).height(52.dp)
                .background(Colores.RojoFondo, RoundedCornerShape(14.dp))
                .border(1.4.dp, Colores.Rojo, RoundedCornerShape(14.dp)).clickable { rechazar() },
                Alignment.Center) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Cancel, null, tint = Colores.Rojo)
                    Spacer(Modifier.width(8.dp))
                    Text("Rechazar", color = Colores.Rojo, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
        }
    }
}

@Composable
private fun Dato(modifier: Modifier, etiqueta: String, valor: String) {
    Column(modifier.background(Color(0xFFF6F5F9), RoundedCornerShape(12.dp)).padding(12.dp)) {
        Text(etiqueta, fontSize = 11.sp, color = Colores.TextoSecundario, fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp)
        Spacer(Modifier.height(5.dp))
        Text(valor, fontWeight = FontWeight.SemiBold, color = Colores.Texto, fontSize = 14.sp)
    }
}

@Composable
private fun TarjetaHistorial(s: Solicitud) {
    val aprobada = s.estado.contains("allow", true) || s.estado.contains("aprob", true)
    Row(Modifier.fillMaxWidth().shadow(4.dp, RoundedCornerShape(16.dp))
        .background(Color.White, RoundedCornerShape(16.dp))
        .border(1.dp, Colores.Borde, RoundedCornerShape(16.dp))) {
        Box(Modifier.width(4.dp).fillMaxHeight()
            .background(if (aprobada) Colores.Verde else Colores.Rojo,
                RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp)))
        Column(Modifier.weight(1f).padding(13.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(if (aprobada) Icons.Filled.CheckCircle else Icons.Filled.Cancel, null,
                    tint = if (aprobada) Colores.Verde else Colores.Rojo, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(if (aprobada) "APROBADA" else "RECHAZADA",
                    color = if (aprobada) Colores.Verde else Colores.Rojo,
                    fontWeight = FontWeight.Bold, fontSize = 13.sp, letterSpacing = 1.sp,
                    modifier = Modifier.weight(1f))
                Text(s.estado, color = Colores.TextoSecundario, fontSize = 12.sp)
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (s.metodo.isNotBlank()) {
                    Text(s.metodo, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp,
                        modifier = Modifier.background(
                            if (aprobada) Colores.Verde else Color(0xFFE4572E), RoundedCornerShape(8.dp))
                            .padding(horizontal = 9.dp, vertical = 4.dp))
                    Spacer(Modifier.width(9.dp))
                }
                Text(s.ruta, fontWeight = FontWeight.SemiBold, color = Colores.Texto, fontSize = 14.sp)
            }
            if (s.operador.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(s.operador, color = Colores.TextoSecundario, fontSize = 13.sp)
            }
        }
    }
}
