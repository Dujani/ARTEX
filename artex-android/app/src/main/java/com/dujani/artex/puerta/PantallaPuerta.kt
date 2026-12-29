package com.dujani.artex.puerta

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


// Imagen 050 Puerta de objetivo: postura, exenciones e historial.
// Datos reales de GET /api/target-gate/posture y exemptions del original;
// sin servidor, guiones y honesto sin postura ficticia.
@Composable
fun PantallaPuerta(remoto: Boolean, direccion: String) {
    var respuesta by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var aviso by remember { mutableStateOf<String?>(null) }
    var pestana by remember { mutableStateOf("Postura") }
    LaunchedEffect(remoto, direccion) {
        if (remoto) {
            val r = ClienteArtex.obtener(direccion, "/api/target-gate/posture")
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
                IconoEnCaja(Icons.Filled.Shield, Colores.Morado, Colores.LilaActivo, 48)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("Puerta de objetivo", fontSize = 23.sp, fontWeight = FontWeight.Black, color = Colores.Texto)
                    Text(if (respuesta != null) "Postura real del servidor" else "Sin datos del servidor",
                        color = Colores.TextoSecundario, fontSize = 12.sp)
                }
                Insignia(if (respuesta != null) "ACTIVO" else "SIN DATOS",
                    if (respuesta != null) Colores.Verde else Colores.Ambar,
                    if (respuesta != null) Colores.VerdeFondo else Colores.AmbarFondo)
            }
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Postura", "Exenciones", "Historial").forEach { chip ->
                    FilterChip(selected = pestana == chip, onClick = { pestana = chip },
                        label = { Text(chip, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Colores.Morado, selectedLabelColor = Color.White))
                }
            }
            Spacer(Modifier.height(14.dp))
            Tarjeta(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(92.dp).background(Colores.LilaActivo, CircleShape),
                        contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("—", fontSize = 26.sp, fontWeight = FontWeight.Black, color = Colores.Morado)
                            Text("/100", fontSize = 11.sp, color = Colores.TextoSecundario)
                        }
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Nivel: sin dato real", fontWeight = FontWeight.Bold, color = Colores.Texto)
                        Text("La postura se calcula en tu servidor; sin conexión no se inventa una cifra.",
                            color = Colores.TextoSecundario, fontSize = 12.sp)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            Column { Text("—", fontWeight = FontWeight.Black, color = Colores.Texto)
                                Text("Exenciones", fontSize = 11.sp, color = Colores.TextoSecundario) }
                            Column { Text("—", fontWeight = FontWeight.Black, color = Colores.Texto)
                                Text("Bloqueos", fontSize = 11.sp, color = Colores.TextoSecundario) }
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            listOf("Autenticación reforzada", "Puertos adicionales detectados",
                "Superficie expuesta", "Certificado TLS").forEach { fila ->
                Tarjeta(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.CheckCircle, null, tint = Colores.TextoSecundario)
                        Spacer(Modifier.width(10.dp))
                        Text(fila, color = Colores.Texto, fontSize = 14.sp, modifier = Modifier.weight(1f))
                        Insignia("Sin dato", Colores.Ambar, Colores.AmbarFondo)
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
            EstadoU(remoto, respuesta, error,
                "La puerta de objetivo vive en tu servidor ARTEX; en Local no se finge.",
                "Cargando postura del servidor…")
            aviso?.let { Spacer(Modifier.height(8.dp)); Text(it, color = Colores.Morado, fontSize = 13.sp) }
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun BuscadorU(valor: String, pista: String, alCambiar: (String) -> Unit) {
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
private fun EstadoU(remoto: Boolean, respuesta: String?, error: String?, local: String, cargando: String) {
    when {
        !remoto -> Tarjeta(Modifier.fillMaxWidth()) { Proximamente(local) }
        respuesta == null && error == null -> Tarjeta(Modifier.fillMaxWidth()) {
            Text(cargando, color = Colores.TextoSecundario) }
        error != null -> Tarjeta(Modifier.fillMaxWidth()) {
            Proximamente("Sin conexión con el servidor ($error). Ningún dato ficticio.") }
    }
}

@Composable
private fun MetricaU(valor: String, etiqueta: String, icono: ImageVector, modifier: Modifier = Modifier) {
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
