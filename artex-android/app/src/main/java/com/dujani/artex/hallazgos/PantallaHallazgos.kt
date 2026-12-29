package com.dujani.artex.hallazgos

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

// Imagen 005 Hallazgos: cabecera SEGURIDAD OFENSIVA, titulo con insignia de activos,
// buscador con ajustes, chips Todos/Por tarea/Por activo, resultados y tarjetas con
// severidad, estado, meta, CVSS y Ver detalle.
// Datos reales de GET /api/exploration/findings del original; sin servidor, honesto.
data class HallazgoReal(val id: String, val titulo: String, val severidad: String,
                        val estado: String, val cvss: String)

@Composable
fun PantallaHallazgos(remoto: Boolean, direccion: String, verDetalle: (String) -> Unit = {}) {
    var busqueda by remember { mutableStateOf("") }
    var filtro by remember { mutableStateOf("Todos") }
    var respuesta by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var aviso by remember { mutableStateOf<String?>(null) }
    var reintento by remember { mutableIntStateOf(0) }
    LaunchedEffect(remoto, direccion, reintento) {
        if (remoto) {
            val r = ClienteArtex.obtener(direccion, "/api/exploration/findings")
            if (r.isSuccess) respuesta = r.getOrNull() else error = r.exceptionOrNull()?.message
        }
    }
    val hallazgos = remember(respuesta, busqueda) {
        val texto = respuesta ?: return@remember emptyList()
        Regex("""\{[^{}]*\}""").findAll(texto).mapNotNull { bloque ->
            fun campo(vararg claves: String): String? = claves.firstNotNullOfOrNull { c ->
                Regex(""""$c"\s*:\s*"([^"]{1,120})"""").find(bloque.value)?.groupValues?.get(1)
            }
            val titulo = campo("title", "name") ?: return@mapNotNull null
            HallazgoReal(campo("id") ?: "", titulo, campo("severity") ?: "",
                campo("status", "state") ?: "",
                Regex(""""cvss[^"]*"\s*:\s*"?([\d.]+)""").find(bloque.value)?.groupValues?.get(1) ?: "")
        }.distinctBy { it.titulo + it.id }
            .filter { busqueda.isBlank() || (it.titulo + it.id).contains(busqueda, ignoreCase = true) }
            .take(30).toList()
    }

    // Imagen 031: estado vacio conforme a su imagen con cero hallazgos reales.
    if (respuesta != null && hallazgos.isEmpty() && busqueda.isBlank()) {
        PantallaHallazgosVacio("0", "0", "0", null) {
            respuesta = null; error = null; reintento++
        }
        return
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Cabecera("SEGURIDAD OFENSIVA") {
            BotonCirculo(Icons.Filled.Notifications, "Notificaciones") { aviso = "Notificaciones: ver en Más" }
            Spacer(Modifier.width(10.dp))
            Box(Modifier.size(42.dp).background(Colores.Morado, CircleShape), Alignment.Center) {
                Text("AR", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }
        Column(Modifier.padding(horizontal = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Hallazgos", fontSize = 28.sp, fontWeight = FontWeight.Black,
                    color = Colores.Texto, modifier = Modifier.weight(1f))
                Insignia(if (respuesta == null) "— activos" else "${hallazgos.size} activos",
                    Colores.Morado, Colores.LilaActivo)
            }
            Text("Evidencia vinculada a cada hallazgo", color = Colores.TextoSecundario, fontSize = 14.sp)
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(busqueda, { busqueda = it }, singleLine = true,
                    placeholder = { Text("Buscar hallazgo, activo o ID…", fontSize = 14.sp) },
                    leadingIcon = { Icon(Icons.Filled.Search, null, tint = Colores.TextoSecundario) },
                    modifier = Modifier.weight(1f).height(48.dp), shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Colores.Morado, unfocusedBorderColor = Colores.Borde,
                        focusedContainerColor = Color.White, unfocusedContainerColor = Color.White))
                Spacer(Modifier.width(10.dp))
                Box(Modifier.size(48.dp).shadow(3.dp, RoundedCornerShape(14.dp))
                    .background(Color.White, RoundedCornerShape(14.dp))
                    .border(1.dp, Colores.Borde, RoundedCornerShape(14.dp))
                    .clickable { aviso = "Ajustes de búsqueda" }, Alignment.Center) {
                    Icon(Icons.Filled.Tune, "Ajustes", tint = Colores.Morado)
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Todos", "Por tarea", "Por activo").forEach { f ->
                    val activo = f == filtro
                    Box(Modifier.shadow(if (activo) 4.dp else 1.dp, RoundedCornerShape(50))
                        .background(if (activo) Colores.Morado else Color.White, RoundedCornerShape(50))
                        .border(1.dp, if (activo) Colores.Morado else Colores.Borde, RoundedCornerShape(50))
                        .clickable { filtro = f }.padding(horizontal = 16.dp, vertical = 9.dp)) {
                        Text(f, color = if (activo) Color.White else Colores.Texto,
                            fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    }
                }
                Spacer(Modifier.weight(1f))
                Text("${hallazgos.size} resultados", color = Colores.TextoSecundario, fontSize = 13.sp)
            }
            Spacer(Modifier.height(14.dp))

            when {
                !remoto -> Tarjeta(Modifier.fillMaxWidth()) {
                    Text("Sin hallazgos en Local", fontWeight = FontWeight.Bold, color = Colores.Texto)
                    Spacer(Modifier.height(6.dp))
                    Proximamente("Los hallazgos reales viven en tu servidor ARTEX. No se muestran datos ficticios.")
                }
                error != null -> Tarjeta(Modifier.fillMaxWidth()) {
                    Text("Sin conexión con el servidor", fontWeight = FontWeight.Bold, color = Colores.Rojo)
                    Text(error!!, color = Colores.TextoSecundario, fontSize = 13.sp)
                    Spacer(Modifier.height(6.dp))
                    Proximamente("Sin conexión no se muestran hallazgos ficticios.")
                }
                hallazgos.isEmpty() -> Tarjeta(Modifier.fillMaxWidth()) {
                    Text("Sin resultados", fontWeight = FontWeight.Bold, color = Colores.Texto)
                    Text("El servidor no devolvió hallazgos para mostrar.",
                        color = Colores.TextoSecundario, fontSize = 13.sp)
                }
                else -> hallazgos.forEach { h ->
                    TarjetaHallazgo(h) { verDetalle(h.titulo) }
                    Spacer(Modifier.height(12.dp))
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
private fun TarjetaHallazgo(h: HallazgoReal, verDetalle: () -> Unit) {
    val (colorSev, fondoSev, textoSev) = when {
        h.severidad.contains("crit", true) -> Triple(Colores.Rojo, Colores.RojoFondo, "Crítica")
        h.severidad.contains("high", true) || h.severidad.contains("alta", true) ->
            Triple(Colores.Ambar, Colores.AmbarFondo, "Alta")
        h.severidad.contains("med", true) -> Triple(Color(0xFF93370D), Color(0xFFFFF4E5), "Media")
        h.severidad.isBlank() -> Triple(Colores.Morado, Colores.LilaActivo, "Servidor")
        else -> Triple(Colores.Morado, Colores.LilaActivo, h.severidad)
    }
    Tarjeta(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Insignia(textoSev, colorSev, fondoSev)
            Spacer(Modifier.weight(1f))
            Insignia(h.estado.ifBlank { "Abierto" }, Colores.Morado, Colores.LilaActivo)
        }
        Spacer(Modifier.height(10.dp))
        Text(h.titulo, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Colores.Texto)
        if (h.id.isNotBlank()) {
            Spacer(Modifier.height(4.dp))
            Text("ID: ${h.id}", color = Colores.TextoSecundario, fontSize = 12.sp)
        }
        Spacer(Modifier.height(12.dp))
        HorizontalDivider(color = Colores.Borde)
        Row(Modifier.fillMaxWidth().padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Shield, null, tint = Colores.TextoSecundario, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(if (h.cvss.isNotBlank()) "CVSS ${h.cvss}" else "CVSS —",
                color = Colores.Texto, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.weight(1f))
            Row(Modifier.clickable { verDetalle() }, verticalAlignment = Alignment.CenterVertically) {
                Text("Ver detalle", color = Colores.Morado, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Icon(Icons.Filled.ChevronRight, null, tint = Colores.Morado, modifier = Modifier.size(18.dp))
            }
        }
    }
}
