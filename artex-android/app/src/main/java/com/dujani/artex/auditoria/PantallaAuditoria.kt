package com.dujani.artex.auditoria

import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dujani.artex.componentes.*
import com.dujani.artex.red.ClienteArtex
import com.dujani.artex.tema.Colores


// Imagen 049 Auditoria: quien hizo que, cuando y origen, con chips y tarjetas.
// Eventos reales de GET /api/audit del original; sin servidor, honesto sin
// eventos ficticios ni datos de demostracion.
@Composable
fun PantallaAuditoria(remoto: Boolean, direccion: String) {
    var respuesta by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var buscar by remember { mutableStateOf("") }
    var aviso by remember { mutableStateOf<String?>(null) }
    var filtro by remember { mutableStateOf("Todos") }
    LaunchedEffect(remoto, direccion) {
        if (remoto) {
            val r = ClienteArtex.obtener(direccion, "/api/audit")
            if (r.isSuccess) respuesta = r.getOrNull() else error = r.exceptionOrNull()?.message
        }
    }
    val eventos = remember(respuesta) { nombres(respuesta, "action|accion|event|summary|descripcion") }
    val visibles = eventos.filter { buscar.isBlank() || it.contains(buscar, true) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Cabecera("SEGURIDAD OFENSIVA") {
            BotonCirculo(Icons.Filled.Notifications, "Notificaciones") { aviso = "Notificaciones en Más" }
            Spacer(Modifier.width(8.dp))
            Box(Modifier.size(42.dp).background(Colores.Morado, CircleShape), contentAlignment = Alignment.Center) {
                Text("LF", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp) }
        }
        Column(Modifier.padding(horizontal = 16.dp)) {
            Text("Auditoría", fontSize = 25.sp, fontWeight = FontWeight.Black, color = Colores.Texto)
            Text("Quién hizo qué · cuándo · origen", color = Colores.TextoSecundario, fontSize = 13.sp)
            Spacer(Modifier.height(12.dp))
            BuscadorA(buscar, "Buscar usuario, acción u origen…") { buscar = it }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Todos", "Críticos", "Accesos", "Escaneos", "Cambios", "Sistema").forEach { chip ->
                    FilterChip(selected = filtro == chip, onClick = { filtro = chip },
                        label = { Text(chip, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Colores.Morado, selectedLabelColor = Color.White))
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricaA(if (respuesta != null) eventos.size.toString() else "—", "Eventos", Icons.Filled.FactCheck, Modifier.weight(1f))
                MetricaA("—", "Acciones críticas", Icons.Filled.Warning, Modifier.weight(1f))
                MetricaA("—", "Orígenes únicos", Icons.Filled.Language, Modifier.weight(1f))
            }
            Spacer(Modifier.height(12.dp))
            EstadoA(remoto, respuesta, error,
                "La auditoría vive en tu servidor ARTEX; en Local no se finge.",
                "Cargando auditoría del servidor…")
            if (respuesta != null && visibles.isEmpty()) Tarjeta(Modifier.fillMaxWidth()) {
                Text("Sin eventos", fontWeight = FontWeight.Bold, color = Colores.Texto)
                Text("El servidor no devolvió eventos para esta búsqueda.",
                    color = Colores.TextoSecundario, fontSize = 13.sp)
            }
            visibles.forEach { evento ->
                Tarjeta(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconoEnCaja(Icons.Filled.History, Colores.Morado, Colores.LilaActivo, 48)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(evento, fontWeight = FontWeight.Bold, color = Colores.Texto, fontSize = 14.sp)
                            Text("Evento real del servidor · secretos redactados",
                                color = Colores.TextoSecundario, fontSize = 12.sp)
                        }
                        Icon(Icons.Filled.ChevronRight, null, tint = Colores.TextoSecundario)
                    }
                }
                Spacer(Modifier.height(10.dp))
            }
            aviso?.let { Spacer(Modifier.height(8.dp)); Text(it, color = Colores.Morado, fontSize = 13.sp) }
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun BuscadorA(valor: String, pista: String, alCambiar: (String) -> Unit) {
    OutlinedTextField(valor, alCambiar, singleLine = true,
        placeholder = { Text(pista, fontSize = 13.sp) },
        leadingIcon = { Icon(Icons.Filled.Search, null, tint = Colores.TextoSecundario) },
        trailingIcon = { Icon(Icons.Filled.Tune, null, tint = Colores.Morado) },
        modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Colores.Morado,
            unfocusedBorderColor = Colores.Borde, focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White))
}

@Composable
private fun EstadoA(remoto: Boolean, respuesta: String?, error: String?, local: String, cargando: String) {
    when {
        !remoto -> Tarjeta(Modifier.fillMaxWidth()) { Proximamente(local) }
        respuesta == null && error == null -> Tarjeta(Modifier.fillMaxWidth()) {
            Text(cargando, color = Colores.TextoSecundario) }
        error != null -> Tarjeta(Modifier.fillMaxWidth()) {
            Proximamente("Sin conexión con el servidor ($error). Ningún dato ficticio.") }
    }
}

@Composable
private fun MetricaA(valor: String, etiqueta: String, icono: ImageVector, modifier: Modifier = Modifier) {
    Tarjeta(modifier) {
        Icon(icono, null, tint = Colores.Morado, modifier = Modifier.size(20.dp))
        Spacer(Modifier.height(4.dp))
        Text(valor, fontSize = 20.sp, fontWeight = FontWeight.Black, color = Colores.Texto)
        Text(etiqueta, fontSize = 11.sp, color = Colores.TextoSecundario)
    }
}

private fun nombres(respuesta: String?, claves: String): List<String> {
    val texto = respuesta ?: return emptyList()
    return Regex("\"(?:$claves)\"\\s*:\\s*\"([^\"]{2,90})\"").findAll(texto)
        .map { it.groupValues[1] }.distinct().take(50).toList()
}
