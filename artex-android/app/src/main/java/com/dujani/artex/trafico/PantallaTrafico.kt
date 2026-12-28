package com.dujani.artex.trafico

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

// Imagen 008 Tráfico: titulo con Exportar, buscador, filtros Metodo/Estado,
// chips Todas/GET/POST/PUT/DELETE, metricas y capturas reales con cabeceras
// sensibles redactadas. Datos de GET /api/traffic; sin servidor, honesto.
data class CapturaReal(val metodo: String, val url: String, val estado: String)

@Composable
fun PantallaTrafico(remoto: Boolean, direccion: String) {
    var busqueda by remember { mutableStateOf("") }
    var metodo by remember { mutableStateOf("Todas") }
    var respuesta by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var aviso by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(remoto, direccion) {
        if (remoto) {
            val r = ClienteArtex.obtener(direccion, "/api/traffic")
            if (r.isSuccess) respuesta = r.getOrNull() else error = r.exceptionOrNull()?.message
        }
    }
    val capturas = remember(respuesta, busqueda, metodo) {
        val texto = respuesta ?: return@remember emptyList()
        Regex("""\{[^{}]*\}""").findAll(texto).mapNotNull { bloque ->
            fun campo(vararg claves: String): String? = claves.firstNotNullOfOrNull { c ->
                Regex(""""$c"\s*:\s*"?([^",}]{1,160})"?""").find(bloque.value)?.groupValues?.get(1)
            }
            val url = campo("url", "path", "host") ?: return@mapNotNull null
            CapturaReal((campo("method") ?: "GET").uppercase(), url,
                campo("status", "status_code", "code") ?: "")
        }.distinctBy { it.metodo + it.url }
            .filter { metodo == "Todas" || it.metodo == metodo }
            .filter { busqueda.isBlank() || it.url.contains(busqueda, ignoreCase = true) }
            .take(30).toList()
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Cabecera("SEGURIDAD OFENSIVA") {
            BotonCirculo(Icons.Filled.Notifications, "Notificaciones") { aviso = "Notificaciones: ver en Más" }
            Spacer(Modifier.width(10.dp))
            Box(Modifier.size(42.dp).background(Color(0xFF1E1B4B), CircleShape), Alignment.Center) {
                Text("OP", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }
        Column(Modifier.padding(horizontal = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Tráfico", fontSize = 30.sp, fontWeight = FontWeight.Black,
                    color = Colores.Texto, modifier = Modifier.weight(1f))
                Row(Modifier.shadow(3.dp, RoundedCornerShape(12.dp))
                    .background(Color.White, RoundedCornerShape(12.dp))
                    .border(1.dp, Colores.Borde, RoundedCornerShape(12.dp))
                    .clickable { aviso = "Exportar HAR: GET /api/traffic/export/har en tu servidor" }
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Download, null, tint = Colores.Texto, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Exportar", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Colores.Texto)
                }
            }
            Text("Peticiones y respuestas capturadas por el proxy",
                color = Colores.TextoSecundario, fontSize = 14.sp)
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(busqueda, { busqueda = it }, singleLine = true,
                    placeholder = { Text("Buscar por URL, host o ruta…", fontSize = 14.sp) },
                    leadingIcon = { Icon(Icons.Filled.Search, null, tint = Colores.TextoSecundario) },
                    modifier = Modifier.weight(1f).height(50.dp), shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Colores.Morado, unfocusedBorderColor = Colores.Borde,
                        focusedContainerColor = Color.White, unfocusedContainerColor = Color.White))
                Spacer(Modifier.width(10.dp))
                Box(Modifier.size(50.dp).shadow(3.dp, RoundedCornerShape(14.dp))
                    .background(Color.White, RoundedCornerShape(14.dp))
                    .border(1.dp, Colores.Borde, RoundedCornerShape(14.dp))
                    .clickable { aviso = "Ajustes de búsqueda" }, Alignment.Center) {
                    Icon(Icons.Filled.Tune, "Ajustes", tint = Colores.Morado)
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Filtro("Método", if (metodo == "Todas") "Todos" else metodo, Modifier.weight(1f)) {
                    aviso = "Elige método en los chips de abajo"
                }
                Filtro("Estado", "Todos", Modifier.weight(1f)) { aviso = "Filtro de estado" }
                Box(Modifier.size(52.dp).shadow(3.dp, RoundedCornerShape(14.dp))
                    .background(Color.White, RoundedCornerShape(14.dp))
                    .border(1.dp, Colores.Borde, RoundedCornerShape(14.dp))
                    .clickable { aviso = "Filtros de tráfico" }, Alignment.Center) {
                    Icon(Icons.Filled.FilterList, "Filtros", tint = Colores.Morado)
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Todas", "GET", "POST", "PUT", "DELETE").forEach { m ->
                    val activo = metodo == m
                    Row(Modifier.shadow(if (activo) 4.dp else 1.dp, RoundedCornerShape(50))
                        .background(if (activo) Colores.Morado else Color.White, RoundedCornerShape(50))
                        .border(1.dp, if (activo) Colores.Morado else Colores.Borde, RoundedCornerShape(50))
                        .clickable { metodo = m }.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Text(m, color = if (activo) Color.White else Colores.Texto,
                            fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        if (m == "Todas" && respuesta != null) {
                            Spacer(Modifier.width(6.dp))
                            Text("${capturas.size}", color = if (activo) Color.White else Colores.Morado,
                                fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricaT("Capturas", if (respuesta == null) "—" else "${capturas.size}",
                    Icons.Filled.Layers, Colores.Morado, Modifier.weight(1f))
                MetricaT("2xx / 3xx", "—", Icons.Filled.CheckCircle, Colores.Verde, Modifier.weight(1f))
                MetricaT("4xx / 5xx", "—", Icons.Filled.Warning, Colores.Rojo, Modifier.weight(1f))
            }
            Spacer(Modifier.height(14.dp))
            when {
                !remoto -> Tarjeta(Modifier.fillMaxWidth()) {
                    Text("Sin tráfico en Local", fontWeight = FontWeight.Bold, color = Colores.Texto)
                    Spacer(Modifier.height(6.dp))
                    Proximamente("La captura de tráfico vive en el proxy de tu servidor ARTEX; en Local no se finge.")
                }
                error != null -> Tarjeta(Modifier.fillMaxWidth()) {
                    Text("Sin conexión con el servidor", fontWeight = FontWeight.Bold, color = Colores.Rojo)
                    Text(error!!, color = Colores.TextoSecundario, fontSize = 13.sp)
                    Spacer(Modifier.height(6.dp))
                    Proximamente("Sin conexión no se muestran capturas ficticias.")
                }
                capturas.isEmpty() -> Tarjeta(Modifier.fillMaxWidth()) {
                    Text("Sin capturas", fontWeight = FontWeight.Bold, color = Colores.Texto)
                    Text("El servidor no devolvió tráfico para mostrar.",
                        color = Colores.TextoSecundario, fontSize = 13.sp)
                }
                else -> capturas.forEach { c ->
                    TarjetaCaptura(c) { aviso = "Detalle de captura en su turno del bucle" }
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
private fun Filtro(etiqueta: String, valor: String, modifier: Modifier, alTocar: () -> Unit) {
    Column(modifier.shadow(2.dp, RoundedCornerShape(14.dp))
        .background(Color.White, RoundedCornerShape(14.dp))
        .border(1.dp, Colores.Borde, RoundedCornerShape(14.dp))
        .clickable { alTocar() }.padding(horizontal = 12.dp, vertical = 7.dp)) {
        Text(etiqueta, fontSize = 11.sp, color = Colores.TextoSecundario)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(valor, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Colores.Texto,
                modifier = Modifier.weight(1f))
            Icon(Icons.Filled.ArrowDropDown, null, tint = Colores.TextoSecundario)
        }
    }
}

@Composable
private fun MetricaT(etiqueta: String, valor: String,
                     icono: androidx.compose.ui.graphics.vector.ImageVector,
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
private fun TarjetaCaptura(c: CapturaReal, ver: () -> Unit) {
    val (colorM, fondoM) = when (c.metodo) {
        "GET" -> Colores.Verde to Colores.VerdeFondo
        "POST" -> Colores.Morado to Colores.LilaActivo
        "DELETE" -> Colores.Rojo to Colores.RojoFondo
        else -> Colores.Ambar to Colores.AmbarFondo
    }
    Tarjeta(Modifier.fillMaxWidth(), alTocar = ver) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Insignia(c.metodo, colorM, fondoM)
            Spacer(Modifier.width(10.dp))
            Text(c.url, fontWeight = FontWeight.SemiBold, fontSize = 13.sp,
                color = Colores.Texto, modifier = Modifier.weight(1f), maxLines = 2)
            if (c.estado.isNotBlank()) Insignia(c.estado, Colores.Verde, Colores.VerdeFondo)
        }
        Spacer(Modifier.height(10.dp))
        HorizontalDivider(color = Colores.Borde)
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Lock, null, tint = Colores.TextoSecundario, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(6.dp))
            Text("Cabeceras sensibles redactadas", fontSize = 12.sp, color = Colores.TextoSecundario)
            Spacer(Modifier.weight(1f))
            Text("Ver respuesta", color = Colores.Morado, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Icon(Icons.Filled.ChevronRight, null, tint = Colores.Morado, modifier = Modifier.size(17.dp))
        }
    }
}
