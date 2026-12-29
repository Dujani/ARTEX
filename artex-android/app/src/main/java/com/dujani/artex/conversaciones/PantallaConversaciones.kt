package com.dujani.artex.conversaciones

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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dujani.artex.componentes.*
import com.dujani.artex.red.ClienteArtex
import com.dujani.artex.tema.Colores


// Imagen 053 Conversaciones: titulo, buscador, chips y lista con avatar.
// Conversaciones reales de GET /api/conversations del original; sin servidor,
// honesto sin conversaciones ni mensajes ficticios.
@Composable
fun PantallaConversaciones(remoto: Boolean, direccion: String) {
    var respuesta by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var aviso by remember { mutableStateOf<String?>(null) }
    var buscar by remember { mutableStateOf("") }
    var filtro by remember { mutableStateOf("Todas") }
    LaunchedEffect(remoto, direccion) {
        if (remoto) {
            val r = ClienteArtex.obtener(direccion, "/api/conversations")
            if (r.isSuccess) respuesta = r.getOrNull() else error = r.exceptionOrNull()?.message
        }
    }
    val conversaciones = nombresX(respuesta, "title|name|nombre|subject")
        .filter { buscar.isBlank() || it.contains(buscar, true) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        CabOP { aviso = it }
        Column(Modifier.padding(horizontal = 16.dp)) {
            Text("Conversaciones", fontSize = 28.sp, fontWeight = FontWeight.Black, color = Colores.Texto)
            Text(if (respuesta != null) "${conversaciones.size} conversaciones del servidor"
                 else "— conversaciones · — sin leer",
                color = Colores.TextoSecundario, fontSize = 13.sp)
            Spacer(Modifier.height(12.dp))
            BuscadorX(buscar, "Buscar mensajes…") { buscar = it }
            Spacer(Modifier.height(10.dp))
            ChipsX(listOf("Todas", "Equipos", "Clientes", "Sin leer"), filtro) { filtro = it }
            Spacer(Modifier.height(14.dp))
            EstadoX(remoto, respuesta, error,
                "Las conversaciones viven en tu servidor ARTEX; en Local no se fingen.",
                "Cargando conversaciones del servidor…")
            if (respuesta != null && conversaciones.isEmpty()) Tarjeta(Modifier.fillMaxWidth()) {
                Text("Sin conversaciones", fontWeight = FontWeight.Bold, color = Colores.Texto)
                Text("El servidor no devolvió conversaciones.", color = Colores.TextoSecundario, fontSize = 13.sp)
            }
            conversaciones.forEach { nombre ->
                Tarjeta(Modifier.fillMaxWidth(), alTocar = { aviso = "Abrir $nombre en Chat" }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(46.dp).background(Colores.LilaActivo, CircleShape),
                            contentAlignment = Alignment.Center) {
                            Text(nombre.take(2).uppercase(), color = Colores.Morado,
                                fontWeight = FontWeight.Bold, fontSize = 13.sp) }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(nombre, fontWeight = FontWeight.Bold, color = Colores.Texto, fontSize = 15.sp)
                            Text("Conversación real del servidor", color = Colores.TextoSecundario, fontSize = 12.sp)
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
private fun CabOP(aviso: (String) -> Unit) {
    Cabecera("SEGURIDAD OFENSIVA") {
        BotonCirculo(Icons.Filled.Notifications, "Notificaciones") { aviso("Notificaciones en Más") }
        Spacer(Modifier.width(8.dp))
        Box(Modifier.size(42.dp).background(Colores.Morado, CircleShape), contentAlignment = Alignment.Center) {
            Text("OP", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp) }
    }
}
@Composable
private fun BuscadorX(valor: String, pista: String, alCambiar: (String) -> Unit) {
    OutlinedTextField(valor, alCambiar, singleLine = true,
        placeholder = { Text(pista, fontSize = 13.sp) },
        leadingIcon = { Icon(Icons.Filled.Search, null, tint = Colores.TextoSecundario) },
        modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Colores.Morado,
            unfocusedBorderColor = Colores.Borde, focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White))
}
@Composable
private fun EstadoX(remoto: Boolean, respuesta: String?, error: String?, local: String, cargando: String) {
    when {
        !remoto -> Tarjeta(Modifier.fillMaxWidth()) { Proximamente(local) }
        respuesta == null && error == null -> Tarjeta(Modifier.fillMaxWidth()) {
            Text(cargando, color = Colores.TextoSecundario) }
        error != null -> Tarjeta(Modifier.fillMaxWidth()) {
            Proximamente("Sin conexión con el servidor ($error). Ningún dato ficticio.") }
    }
}
@Composable
private fun MetricaX(valor: String, etiqueta: String, icono: ImageVector, modifier: Modifier = Modifier) {
    Tarjeta(modifier) {
        Icon(icono, null, tint = Colores.Morado, modifier = Modifier.size(20.dp))
        Spacer(Modifier.height(4.dp))
        Text(valor, fontSize = 19.sp, fontWeight = FontWeight.Black, color = Colores.Texto)
        Text(etiqueta, fontSize = 11.sp, color = Colores.TextoSecundario)
    }
}
@Composable
private fun ChipsX(opciones: List<String>, elegido: String, alElegir: (String) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        opciones.forEach { chip ->
            FilterChip(selected = elegido == chip, onClick = { alElegir(chip) },
                label = { Text(chip, fontSize = 12.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Colores.Morado, selectedLabelColor = Color.White))
        }
    }
}
private fun nombresX(respuesta: String?, claves: String): List<String> {
    val texto = respuesta ?: return emptyList()
    return Regex("\"(?:$claves)\"\\s*:\\s*\"([^\"]{2,90})\"").findAll(texto)
        .map { it.groupValues[1] }.distinct().take(50).toList()
}
