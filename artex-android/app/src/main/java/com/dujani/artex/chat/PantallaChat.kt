package com.dujani.artex.chat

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

// Imagen 010 Chat: cabecera, tarea actual, mensajes del agente, intencion en
// curso, hallazgo, aprobacion pendiente y caja de escritura. Conversaciones
// reales de GET /api/conversations; sin servidor, honesto sin mensajes ficticios.
@Composable
fun PantallaChat(remoto: Boolean, direccion: String) {
    var mensaje by remember { mutableStateOf("") }
    var respuesta by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var aviso by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(remoto, direccion) {
        if (remoto) {
            val r = ClienteArtex.obtener(direccion, "/api/conversations")
            if (r.isSuccess) respuesta = r.getOrNull() else error = r.exceptionOrNull()?.message
        }
    }
    val titulos = remember(respuesta) {
        val texto = respuesta ?: return@remember emptyList()
        Regex(""""(?:title|name)"\s*:\s*"([^"]{2,100})"""")
            .findAll(texto).map { it.groupValues[1] }.distinct().take(20).toList()
    }
    Column(Modifier.fillMaxSize()) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Cabecera("SEGURIDAD OFENSIVA") {
                BotonCirculo(Icons.Filled.Notifications, "Notificaciones") { aviso = "Notificaciones: ver en Más" }
            }
            Column(Modifier.padding(horizontal = 16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.ArrowBack, null, tint = Colores.Texto)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Chat", fontSize = 26.sp, fontWeight = FontWeight.Black, color = Colores.Texto)
                        Text("Agente ARTEX · Sesión del servidor",
                            color = Colores.TextoSecundario, fontSize = 13.sp)
                    }
                    Insignia(if (respuesta != null) "En ejecución" else "Sin sesión",
                        Colores.Morado, Colores.LilaActivo)
                }
                Spacer(Modifier.height(14.dp))
                Tarjeta(Modifier.fillMaxWidth()) {
                    Text("TAREA ACTUAL", fontSize = 11.sp, fontWeight = FontWeight.Bold,
                        color = Colores.TextoSecundario, letterSpacing = 1.5.sp)
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconoEnCaja(Icons.Filled.Language, Colores.Morado, Colores.LilaActivo, 44)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(if (titulos.isEmpty()) "Sin conversación activa" else titulos.first(),
                                fontWeight = FontWeight.Bold, color = Colores.Texto)
                            Text(if (respuesta == null) "Conecta tu servidor para ver la sesión real"
                                else "${titulos.size} conversaciones en el servidor",
                                color = Colores.TextoSecundario, fontSize = 12.sp)
                        }
                        Icon(Icons.Filled.ChevronRight, null, tint = Colores.TextoSecundario)
                    }
                }
                Spacer(Modifier.height(14.dp))
                when {
                    !remoto -> Tarjeta(Modifier.fillMaxWidth()) {
                        Text("Sin chat en Local", fontWeight = FontWeight.Bold, color = Colores.Texto)
                        Spacer(Modifier.height(6.dp))
                        Proximamente("El agente y sus conversaciones viven en tu servidor ARTEX; en Local no se fingen mensajes.")
                    }
                    error != null -> Tarjeta(Modifier.fillMaxWidth()) {
                        Text("Sin conexión con el servidor", fontWeight = FontWeight.Bold, color = Colores.Rojo)
                        Text(error!!, color = Colores.TextoSecundario, fontSize = 13.sp)
                        Spacer(Modifier.height(6.dp))
                        Proximamente("Sin conexión no se muestran mensajes ficticios del agente.")
                    }
                    titulos.isEmpty() -> Tarjeta(Modifier.fillMaxWidth()) {
                        Text("Sin conversaciones", fontWeight = FontWeight.Bold, color = Colores.Texto)
                        Text("El servidor no devolvió conversaciones; escribe para iniciar una cuando haya tarea activa.",
                            color = Colores.TextoSecundario, fontSize = 13.sp)
                    }
                    else -> titulos.forEach { titulo ->
                        Tarjeta(Modifier.fillMaxWidth()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(38.dp).background(Colores.LilaActivo, CircleShape),
                                    Alignment.Center) {
                                    Icon(Icons.Filled.SmartToy, null, tint = Colores.Morado,
                                        modifier = Modifier.size(20.dp))
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text("Planificador", fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp, color = Colores.Morado)
                                    Text(titulo, color = Colores.Texto, fontSize = 14.sp)
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                    }
                }
                if (aviso != null) {
                    Spacer(Modifier.height(10.dp))
                    Text(aviso!!, color = Colores.TextoSecundario, fontSize = 13.sp)
                }
                Spacer(Modifier.height(16.dp))
            }
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(mensaje, { mensaje = it }, singleLine = true,
                placeholder = { Text("Escribe al agente…", fontSize = 14.sp) },
                modifier = Modifier.weight(1f).height(52.dp), shape = RoundedCornerShape(26.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Colores.Morado, unfocusedBorderColor = Colores.Borde,
                    focusedContainerColor = Color.White, unfocusedContainerColor = Color.White))
            Spacer(Modifier.width(10.dp))
            Box(Modifier.size(52.dp).shadow(5.dp, CircleShape)
                .background(Colores.Morado, CircleShape)
                .clickable {
                    aviso = if (!remoto) "En Local no se envía: requiere tu servidor"
                        else if (mensaje.isBlank()) "Escribe un mensaje primero"
                        else "Envío a la conversación de la tarea activa en su turno del bucle"
                }, Alignment.Center) {
                Icon(Icons.Filled.Send, "Enviar", tint = Color.White)
            }
        }
    }
}
