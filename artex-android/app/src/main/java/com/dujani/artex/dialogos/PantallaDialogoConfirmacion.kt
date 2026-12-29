package com.dujani.artex.dialogos

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dujani.artex.componentes.*
import com.dujani.artex.red.ClienteArtex
import com.dujani.artex.tema.Colores

// Imagen 030 Diálogo de confirmación sobre Tareas del servidor: título con
// Nueva tarea, buscador, chips de estado y tarjetas de tarea reales de
// GET /api/tasks; el diálogo compartido confirma la eliminación permanente.
// Sin tarea real seleccionada, Eliminar declara que requiere el ID real.
@Composable
fun PantallaDialogoConfirmacion(remoto: Boolean, direccion: String) {
    var respuesta by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var aviso by remember { mutableStateOf<String?>(null) }
    var dialogoAbierto by remember { mutableStateOf(true) }
    var busqueda by remember { mutableStateOf("") }
    var filtro by remember { mutableStateOf("Todas") }
    LaunchedEffect(remoto, direccion) {
        if (remoto) {
            val r = ClienteArtex.obtener(direccion, "/api/tasks")
            if (r.isSuccess) respuesta = r.getOrNull()
            else error = r.exceptionOrNull()?.message
        }
    }
    val titulos = remember(respuesta) {
        val t = respuesta ?: return@remember emptyList<String>()
        Regex("\"(?:title|name)\"\\s*:\\s*\"([^\"]{2,80})\"").findAll(t)
            .map { it.groupValues[1] }.distinct().take(20).toList()
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Cabecera("SEGURIDAD OFENSIVA") {
            BotonCirculo(Icons.Filled.Notifications, "Notificaciones") { aviso = "Notificaciones en Más" }
        }
        Column(Modifier.padding(horizontal = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Tareas del servidor", fontSize = 24.sp, fontWeight = FontWeight.Black,
                        color = Colores.Texto)
                    Text("Gestiona y supervisa los escaneos programados",
                        color = Colores.TextoSecundario, fontSize = 13.sp)
                }
                Button(onClick = { aviso = "Nueva tarea en el apartado Tareas" },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF14213D))) {
                    Icon(Icons.Filled.Add, null, Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp)); Text("Nueva tarea")
                }
            }
            Spacer(Modifier.height(14.dp))
            OutlinedTextField(
                value = busqueda, onValueChange = { busqueda = it },
                placeholder = { Text("Buscar por nombre o servidor…") },
                leadingIcon = { Icon(Icons.Filled.Search, null) },
                trailingIcon = { Icon(Icons.Filled.Tune, null, tint = Colores.Morado) },
                singleLine = true, shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Todas", "En ejecución", "Programadas", "Completadas", "Fallidas").forEach { estado ->
                    val activo = filtro == estado
                    Row(
                        Modifier.clip(RoundedCornerShape(10.dp))
                            .background(if (activo) Color(0xFF14213D) else Color.White)
                            .border(1.dp, if (activo) Color(0xFF14213D) else Colores.Borde, RoundedCornerShape(10.dp))
                            .clickable { filtro = estado }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(estado, fontSize = 13.sp, fontWeight = FontWeight.Bold,
                            color = if (activo) Color.White else Colores.Texto)
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            when {
                !remoto -> Tarjeta(Modifier.fillMaxWidth()) {
                    Proximamente("Las tareas viven en tu servidor ARTEX; en Local no se fingen tareas.")
                }
                respuesta == null && error == null -> Tarjeta(Modifier.fillMaxWidth()) {
                    Text("Cargando tareas del servidor…", color = Colores.TextoSecundario)
                }
                error != null -> Tarjeta(Modifier.fillMaxWidth()) {
                    Proximamente("Sin conexión con el servidor ($error). Ninguna tarea ficticia.")
                }
                titulos.isEmpty() -> Tarjeta(Modifier.fillMaxWidth()) {
                    Text("Sin tareas", fontWeight = FontWeight.Bold, color = Colores.Texto)
                    Text("El servidor no devolvió tareas.", color = Colores.TextoSecundario, fontSize = 13.sp)
                }
                else -> titulos.filter { busqueda.isBlank() || it.contains(busqueda, true) }
                    .forEach { titulo ->
                        Tarjeta(Modifier.fillMaxWidth()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconoEnCaja(Icons.Filled.Dns, Colores.Morado, Colores.LilaActivo, 48)
                                Spacer(Modifier.width(12.dp))
                                Text(titulo, fontWeight = FontWeight.Bold, color = Colores.Texto,
                                    modifier = Modifier.weight(1f))
                                IconButton(onClick = { dialogoAbierto = true }) {
                                    Icon(Icons.Filled.Delete, "Eliminar", tint = Colores.Rojo)
                                }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                    }
            }
            if (!dialogoAbierto) {
                Spacer(Modifier.height(10.dp))
                OutlinedButton(onClick = { dialogoAbierto = true }, Modifier.fillMaxWidth()) {
                    Text("Mostrar confirmación de eliminación")
                }
            }
            if (aviso != null) {
                Spacer(Modifier.height(10.dp))
                Text(aviso!!, color = Colores.TextoSecundario, fontSize = 13.sp)
            }
            Spacer(Modifier.height(20.dp))
        }
    }
    if (dialogoAbierto) {
        DialogoConfirmarEliminacion(
            descripcion = "Se eliminará permanentemente la tarea seleccionada y su historial de ejecución.",
            alCancelar = { dialogoAbierto = false; aviso = "Eliminación cancelada; nada se borró" },
            alEliminar = {
                dialogoAbierto = false
                aviso = "Eliminar requiere una tarea real seleccionada con su ID; nada se borró a ciegas"
            }
        )
    }
}
