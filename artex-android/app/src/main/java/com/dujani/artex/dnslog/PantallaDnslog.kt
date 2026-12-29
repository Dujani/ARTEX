package com.dujani.artex.dnslog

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


// Imagen 051 DNSLog: registros, consultas y estado de resoluciones.
// Configuracion real de GET /api/settings/dnslog del original; sin servidor,
// honesto sin registros ficticios ni consultas inventadas.
@Composable
fun PantallaDnslog(remoto: Boolean, direccion: String) {
    var respuesta by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var buscar by remember { mutableStateOf("") }
    var aviso by remember { mutableStateOf<String?>(null) }
    var pestana by remember { mutableStateOf("Registros") }
    LaunchedEffect(remoto, direccion) {
        if (remoto) {
            val r = ClienteArtex.obtener(direccion, "/api/settings/dnslog")
            if (r.isSuccess) respuesta = r.getOrNull() else error = r.exceptionOrNull()?.message
        }
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Cabecera("SEGURIDAD OFENSIVA") {
            BotonCirculo(Icons.Filled.Notifications, "Notificaciones") { aviso = "Notificaciones en Más" }
            Spacer(Modifier.width(8.dp))
            Box(Modifier.size(42.dp).background(Colores.Morado, CircleShape), contentAlignment = Alignment.Center) {
                Text("OP", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp) }
        }
        Column(Modifier.padding(horizontal = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("DNSLog", fontSize = 25.sp, fontWeight = FontWeight.Black, color = Colores.Texto)
                    Text("Registra y consulta las resoluciones DNS de tus pruebas de seguridad ofensiva.",
                        color = Colores.TextoSecundario, fontSize = 13.sp)
                }
                Insignia(if (respuesta != null) "EN LÍNEA" else "SIN DATOS",
                    if (respuesta != null) Colores.Verde else Colores.Ambar,
                    if (respuesta != null) Colores.VerdeFondo else Colores.AmbarFondo)
            }
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Registros", "Consultas", "Estado").forEach { chip ->
                    FilterChip(selected = pestana == chip, onClick = { pestana = chip },
                        label = { Text(chip, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Colores.Morado, selectedLabelColor = Color.White))
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricaD("—", "Registros", Icons.Filled.Description, Modifier.weight(1f))
                MetricaD("—", "Consultas", Icons.Filled.Search, Modifier.weight(1f))
                MetricaD("—", "Pendientes", Icons.Filled.Schedule, Modifier.weight(1f))
            }
            Spacer(Modifier.height(12.dp))
            BuscadorD(buscar, "Buscar dominio, tipo o IP…") { buscar = it }
            Spacer(Modifier.height(12.dp))
            EstadoD(remoto, respuesta, error,
                "DNSLog vive en tu servidor ARTEX; en Local no se finge.",
                "Cargando DNSLog del servidor…")
            if (respuesta != null) Tarjeta(Modifier.fillMaxWidth()) {
                Text("Configuración DNSLog recibida", fontWeight = FontWeight.Bold, color = Colores.Texto)
                Text("Los registros reales llegan por las sesiones del servidor; ninguno se inventa aquí.",
                    color = Colores.TextoSecundario, fontSize = 13.sp)
            }
            aviso?.let { Spacer(Modifier.height(8.dp)); Text(it, color = Colores.Morado, fontSize = 13.sp) }
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun BuscadorD(valor: String, pista: String, alCambiar: (String) -> Unit) {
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
private fun EstadoD(remoto: Boolean, respuesta: String?, error: String?, local: String, cargando: String) {
    when {
        !remoto -> Tarjeta(Modifier.fillMaxWidth()) { Proximamente(local) }
        respuesta == null && error == null -> Tarjeta(Modifier.fillMaxWidth()) {
            Text(cargando, color = Colores.TextoSecundario) }
        error != null -> Tarjeta(Modifier.fillMaxWidth()) {
            Proximamente("Sin conexión con el servidor ($error). Ningún dato ficticio.") }
    }
}

@Composable
private fun MetricaD(valor: String, etiqueta: String, icono: ImageVector, modifier: Modifier = Modifier) {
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
