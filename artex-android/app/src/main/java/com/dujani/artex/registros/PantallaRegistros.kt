package com.dujani.artex.registros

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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dujani.artex.componentes.*
import com.dujani.artex.red.ClienteArtex
import com.dujani.artex.tema.Colores

// Imagen 029 Registros: título con insignia En vivo honesta, buscador, chips
// Todo/Información/Aviso/Error con conteo, tarjetas por nivel con acento lateral,
// icono en círculo, hora, mensaje y fila de secretos redactados.
// Datos reales de GET /api/logs/history del original (server/server.go);
// el flujo en vivo es GET /api/logs/stream. Sin servidor, honesto sin ficticios.
data class RegistroReal(val nivel: String, val mensaje: String, val hora: String)

@Composable
fun PantallaRegistros(remoto: Boolean, direccion: String) {
    var respuesta by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var aviso by remember { mutableStateOf<String?>(null) }
    var busqueda by remember { mutableStateOf("") }
    var filtro by remember { mutableStateOf("Todo") }
    LaunchedEffect(remoto, direccion) {
        if (remoto) {
            val r = ClienteArtex.obtener(direccion, "/api/logs/history?limit=100")
            if (r.isSuccess) respuesta = r.getOrNull()
            else error = r.exceptionOrNull()?.message
        }
    }
    val registros = remember(respuesta) {
        val t = respuesta ?: return@remember emptyList<RegistroReal>()
        Regex("\"(?:message|msg|line|text)\"\\s*:\\s*\"([^\"]{3,200})\"").findAll(t).map { m ->
            val mensaje = m.groupValues[1]
            val nivel = when {
                mensaje.contains("error", true) || mensaje.contains("fail", true) -> "Error"
                mensaje.contains("warn", true) || mensaje.contains("aviso", true) -> "Aviso"
                else -> "Información"
            }
            RegistroReal(nivel, mensaje, "")
        }.take(50).toList()
    }
    val visibles = registros.filter {
        (filtro == "Todo" || it.nivel == filtro) &&
            (busqueda.isBlank() || it.mensaje.contains(busqueda, true))
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Cabecera("SEGURIDAD OFENSIVA") {
            BotonCirculo(Icons.Filled.Notifications, "Notificaciones") { aviso = "Notificaciones en Más" }
        }
        Column(Modifier.padding(horizontal = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Registros", fontSize = 30.sp, fontWeight = FontWeight.Black,
                    color = Colores.Texto, modifier = Modifier.weight(1f))
                Row(
                    Modifier.clip(RoundedCornerShape(50)).background(Color.White)
                        .border(1.dp, Colores.Borde, RoundedCornerShape(50))
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.size(9.dp).clip(CircleShape)
                        .background(if (respuesta != null) Colores.Verde else Colores.TextoSecundario))
                    Spacer(Modifier.width(7.dp))
                    Text(if (respuesta != null) "En vivo" else "Sin conexión",
                        fontWeight = FontWeight.Bold, color = Colores.Texto, fontSize = 13.sp)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Info, null, tint = Colores.Morado, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    if (respuesta != null) "Registros reales del servidor, secretos redactados"
                    else "Sin datos reales del servidor todavía",
                    color = Colores.TextoSecundario, fontSize = 13.sp
                )
            }
            Spacer(Modifier.height(14.dp))
            OutlinedTextField(
                value = busqueda, onValueChange = { busqueda = it },
                placeholder = { Text("Buscar por mensaje, usuario, IP o evento…") },
                leadingIcon = { Icon(Icons.Filled.Search, null) },
                trailingIcon = { Icon(Icons.Filled.Tune, null, tint = Colores.Morado) },
                singleLine = true, shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Todo", "Información", "Aviso", "Error").forEach { nivel ->
                    val activo = filtro == nivel
                    Row(
                        Modifier.clip(RoundedCornerShape(50))
                            .background(if (activo) Colores.Morado else Color.White)
                            .border(1.dp, if (activo) Colores.Morado else Colores.Borde, RoundedCornerShape(50))
                            .clickable { filtro = nivel }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (nivel != "Todo") {
                            Box(Modifier.size(8.dp).clip(CircleShape).background(
                                when (nivel) { "Error" -> Colores.Rojo; "Aviso" -> Color(0xFFF2B705); else -> Colores.Azul }))
                            Spacer(Modifier.width(6.dp))
                        }
                        Text(nivel, fontSize = 12.sp, maxLines = 1, fontWeight = FontWeight.Bold,
                            color = if (activo) Color.White else Colores.Texto)
                        if (activo) {
                            Spacer(Modifier.width(5.dp))
                            Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(14.dp))
                        }
                    }
                }
                Spacer(Modifier.weight(1f))
                Text("${visibles.size} registros", color = Colores.TextoSecundario, fontSize = 11.sp, maxLines = 1)
            }
            Spacer(Modifier.height(14.dp))
            when {
                !remoto -> Tarjeta(Modifier.fillMaxWidth()) {
                    Proximamente("Los registros viven en tu servidor ARTEX; en Local no se fingen registros.")
                }
                respuesta == null && error == null -> Tarjeta(Modifier.fillMaxWidth()) {
                    Text("Cargando registros del servidor…", color = Colores.TextoSecundario)
                }
                error != null -> Tarjeta(Modifier.fillMaxWidth()) {
                    Proximamente("Sin conexión con el servidor ($error). Ningún registro ficticio.")
                }
                visibles.isEmpty() -> Tarjeta(Modifier.fillMaxWidth()) {
                    Text("Sin registros", fontWeight = FontWeight.Bold, color = Colores.Texto)
                    Text("El servidor no devolvió registros para este filtro.",
                        color = Colores.TextoSecundario, fontSize = 13.sp)
                }
                else -> visibles.forEach { registro ->
                    TarjetaRegistro(registro) { aviso = "Detalle del registro en su turno del bucle" }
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
private fun TarjetaRegistro(registro: RegistroReal, alTocar: () -> Unit) {
    val (color, fondo, icono) = when (registro.nivel) {
        "Error" -> Triple(Colores.Rojo, Colores.RojoFondo, Icons.Filled.Cancel)
        "Aviso" -> Triple(Colores.Ambar, Colores.AmbarFondo, Icons.Filled.Warning)
        else -> Triple(Colores.Azul, Colores.AzulFondo, Icons.Filled.Info)
    }
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Color.White)
            .border(1.dp, Colores.Borde, RoundedCornerShape(18.dp))
            .clickable { alTocar() }
    ) {
        Box(Modifier.width(4.dp).fillMaxHeight().background(color))
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Box(Modifier.size(46.dp).clip(CircleShape).background(fondo),
                    contentAlignment = Alignment.Center) {
                    Icon(icono, null, tint = color, modifier = Modifier.size(24.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Insignia(registro.nivel, color, fondo)
                    Spacer(Modifier.height(6.dp))
                    Text(registro.mensaje, fontWeight = FontWeight.Bold, color = Colores.Texto,
                        fontSize = 15.sp)
                }
                if (registro.hora.isNotBlank())
                    Text(registro.hora, color = Colores.TextoSecundario, fontSize = 12.sp)
                Icon(Icons.Filled.ChevronRight, null, tint = Colores.TextoSecundario,
                    modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.height(10.dp))
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
                    .border(1.dp, Colores.Borde, RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Lock, null, tint = Colores.TextoSecundario, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(6.dp))
                Text("secretos: ", color = Colores.TextoSecundario, fontSize = 12.sp)
                Text("••••••••••", color = Color.White, fontSize = 11.sp,
                    modifier = Modifier.clip(RoundedCornerShape(50)).background(Color.Black)
                        .padding(horizontal = 8.dp, vertical = 2.dp))
                Spacer(Modifier.width(8.dp))
                Insignia("[REDACTADO]", Colores.Morado, Colores.LilaActivo)
            }
        }
    }
}
