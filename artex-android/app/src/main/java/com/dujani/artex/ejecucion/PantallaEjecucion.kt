package com.dujani.artex.ejecucion

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dujani.artex.componentes.*
import com.dujani.artex.red.ClienteArtex
import com.dujani.artex.tema.Colores

// Imagen 015 Ejecucion de herramientas: metricas, filtros por estado y tarjetas
// con trabajador, horas y secretos redactados. Catalogo real de GET /api/tools
// del original; ejecuciones viven por tarea en el servidor, sin fingirlas.
@Composable
fun PantallaEjecucion(remoto: Boolean, direccion: String) {
    var respuesta by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var buscar by remember { mutableStateOf("") }
    var filtro by remember { mutableStateOf("Todas") }
    var aviso by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(remoto, direccion) {
        if (remoto) {
            val r = ClienteArtex.obtener(direccion, "/api/tools")
            if (r.isSuccess) respuesta = r.getOrNull() else error = r.exceptionOrNull()?.message
        }
    }
    val herramientas = remember(respuesta) {
        val texto = respuesta ?: return@remember emptyList()
        Regex(""""(?:name|key)"\s*:\s*"([^"]{2,60})"""").findAll(texto)
            .map { it.groupValues[1] }.distinct().take(30).toList()
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Cabecera("SEGURIDAD OFENSIVA") {
            BotonCirculo(Icons.Filled.Notifications, "Notificaciones") { aviso = "Notificaciones en Más" }
        }
        Column(Modifier.padding(horizontal = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Ejecución de\nherramientas", fontSize = 27.sp, lineHeight = 31.sp,
                        fontWeight = FontWeight.Black, color = Colores.Texto)
                }
                Insignia(if (respuesta != null) "Servidor" else if (remoto) "Sin conexión" else "Local",
                    Colores.Morado, Colores.LilaActivo)
            }
            Text("Consulta el historial de ejecuciones, su estado y los secretos protegidos.",
                color = Colores.TextoSecundario, fontSize = 13.sp)
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("—" to "Ejecuciones", "—" to "Completadas", "—" to "En ejecución", "—" to "Fallidas")
                    .forEach { (valor, etiqueta) ->
                        Tarjeta(Modifier.weight(1f)) {
                            Text(valor, fontWeight = FontWeight.Black, fontSize = 18.sp, color = Colores.Texto)
                            Text(etiqueta, color = Colores.TextoSecundario, fontSize = 10.sp)
                        }
                    }
            }
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(buscar, { buscar = it }, singleLine = true,
                placeholder = { Text("Buscar herramienta, ID o trabajador…", fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Filled.Search, null, tint = Colores.TextoSecundario) },
                modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Colores.Morado,
                    unfocusedBorderColor = Colores.Borde, focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White))
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Todas", "En ejecución", "Completadas", "En cola", "Fallidas").forEach { f ->
                    Box(Modifier.background(if (filtro == f) Colores.Morado else Color.White,
                        RoundedCornerShape(50)).clickable { filtro = f }
                        .padding(horizontal = 11.dp, vertical = 6.dp)) {
                        Text(f, color = if (filtro == f) Color.White else Colores.TextoSecundario,
                            fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            when {
                !remoto -> Tarjeta(Modifier.fillMaxWidth()) {
                    Text("Sin ejecuciones en Local", fontWeight = FontWeight.Bold, color = Colores.Texto)
                    Spacer(Modifier.height(6.dp))
                    Proximamente("Las herramientas corren aisladas en tu servidor ARTEX Linux; en Local no se fingen ejecuciones ni salidas.")
                }
                error != null -> Tarjeta(Modifier.fillMaxWidth()) {
                    Text("Sin conexión con el servidor", fontWeight = FontWeight.Bold, color = Colores.Rojo)
                    Text(error!!, color = Colores.TextoSecundario, fontSize = 13.sp)
                    Spacer(Modifier.height(6.dp))
                    Proximamente("Sin conexión no se muestran ejecuciones ficticias.")
                }
                herramientas.isEmpty() -> Tarjeta(Modifier.fillMaxWidth()) {
                    Text("Sin herramientas", fontWeight = FontWeight.Bold, color = Colores.Texto)
                    Text("El servidor no devolvió el catálogo de herramientas.",
                        color = Colores.TextoSecundario, fontSize = 13.sp)
                }
                else -> herramientas.filter { buscar.isBlank() || it.contains(buscar, true) }
                    .forEach { nombre ->
                        Tarjeta(Modifier.fillMaxWidth()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconoEnCaja(Icons.Filled.Terminal, Colores.Morado, Colores.LilaActivo, 42)
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(nombre, fontWeight = FontWeight.Bold, color = Colores.Texto)
                                    Text("Catálogo del servidor · ejecuciones por tarea",
                                        color = Colores.TextoSecundario, fontSize = 11.sp)
                                }
                                Insignia("Sin dato", Colores.TextoSecundario, Color(0xFFEFF0F4))
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Lock, null, tint = Colores.TextoSecundario,
                                    modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("Secretos redactados", color = Colores.TextoSecundario, fontSize = 11.sp,
                                    modifier = Modifier.weight(1f))
                                TextButton(onClick = { aviso = "Historial de $nombre por tarea en su turno" }) {
                                    Text("Ver detalle", color = Colores.Morado, fontSize = 12.sp)
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                    }
            }
            if (aviso != null) {
                Spacer(Modifier.height(8.dp))
                Text(aviso!!, color = Colores.TextoSecundario, fontSize = 13.sp)
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}
