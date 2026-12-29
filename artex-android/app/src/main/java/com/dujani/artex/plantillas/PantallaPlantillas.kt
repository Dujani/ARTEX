package com.dujani.artex.plantillas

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


// Imagen 047 Plantillas de tarea: titulo, Crear, chips y tarjetas con Usar.
// Plantillas reales de GET /api/task-templates del original; sin servidor,
// honesto sin plantillas ficticias ni datos de demostracion.
@Composable
fun PantallaPlantillas(remoto: Boolean, direccion: String) {
    var respuesta by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var aviso by remember { mutableStateOf<String?>(null) }
    var filtro by remember { mutableStateOf("Todas") }
    LaunchedEffect(remoto, direccion) {
        if (remoto) {
            val r = ClienteArtex.obtener(direccion, "/api/task-templates")
            if (r.isSuccess) respuesta = r.getOrNull() else error = r.exceptionOrNull()?.message
        }
    }
    val plantillas = remember(respuesta) { nombres(respuesta, "name|nombre|title") }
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
                    Text("Plantillas de tarea", fontSize = 25.sp, fontWeight = FontWeight.Black, color = Colores.Texto)
                    Text("Aplica una plantilla y comienza una tarea en segundos.",
                        color = Colores.TextoSecundario, fontSize = 13.sp)
                }
                Button(onClick = { aviso = if (remoto) "Crear plantilla: formulario en su turno del bucle"
                        else "Crear plantilla requiere tu servidor ARTEX" },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Colores.Morado)) {
                    Icon(Icons.Filled.Add, null, tint = Color.White)
                    Text("Crear", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Todas", "Red", "Web", "Explotación", "Post-explotación").forEach { chip ->
                    FilterChip(selected = filtro == chip, onClick = { filtro = chip },
                        label = { Text(chip, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Colores.Morado, selectedLabelColor = Color.White))
                }
            }
            Spacer(Modifier.height(14.dp))
            EstadoP(remoto, respuesta, error,
                "Las plantillas viven en tu servidor ARTEX; en Local no se fingen.",
                "Cargando plantillas del servidor…")
            if (respuesta != null && plantillas.isEmpty()) Tarjeta(Modifier.fillMaxWidth()) {
                Text("Sin plantillas", fontWeight = FontWeight.Bold, color = Colores.Texto)
                Text("El servidor no devolvió plantillas.", color = Colores.TextoSecundario, fontSize = 13.sp)
            }
            plantillas.forEach { nombre ->
                Tarjeta(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconoEnCaja(Icons.Filled.Description, Colores.Morado, Colores.LilaActivo, 52)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(nombre, fontWeight = FontWeight.Bold, color = Colores.Texto, fontSize = 16.sp)
                            Text("Plantilla real del servidor", color = Colores.TextoSecundario, fontSize = 12.sp)
                            Text("— pasos · — min", color = Colores.TextoSecundario, fontSize = 12.sp)
                        }
                        Button(onClick = { aviso = "Usar $nombre: crea la tarea desde Nueva tarea" },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Colores.Morado)) {
                            Text("Usar", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Icon(Icons.Filled.ArrowForward, null, tint = Color.White, modifier = Modifier.size(16.dp))
                        }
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
private fun BuscadorP(valor: String, pista: String, alCambiar: (String) -> Unit) {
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
private fun EstadoP(remoto: Boolean, respuesta: String?, error: String?, local: String, cargando: String) {
    when {
        !remoto -> Tarjeta(Modifier.fillMaxWidth()) { Proximamente(local) }
        respuesta == null && error == null -> Tarjeta(Modifier.fillMaxWidth()) {
            Text(cargando, color = Colores.TextoSecundario) }
        error != null -> Tarjeta(Modifier.fillMaxWidth()) {
            Proximamente("Sin conexión con el servidor ($error). Ningún dato ficticio.") }
    }
}

@Composable
private fun MetricaP(valor: String, etiqueta: String, icono: ImageVector, modifier: Modifier = Modifier) {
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
