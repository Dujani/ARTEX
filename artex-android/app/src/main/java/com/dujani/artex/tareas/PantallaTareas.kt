package com.dujani.artex.tareas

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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dujani.artex.componentes.*
import com.dujani.artex.red.ClienteArtex
import com.dujani.artex.tema.Colores
import kotlinx.coroutines.launch

// Imagen 003 Tareas: segmentado, buscador, filtros, Nueva tarea y tarjetas.
// Datos reales de GET /api/tasks del original; sin servidor, estado honesto.
@Composable
fun PantallaTareas(remoto: Boolean, direccion: String) {
    var archivadas by remember { mutableStateOf(false) }
    var busqueda by remember { mutableStateOf("") }
    var respuesta by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var nuevaTarea by remember { mutableStateOf(false) }
    var aviso by remember { mutableStateOf<String?>(null) }
    val alcance = rememberCoroutineScope()

    fun cargar() {
        if (!remoto) return
        alcance.launch {
            val r = ClienteArtex.obtener(direccion, "/api/tasks")
            if (r.isSuccess) respuesta = r.getOrNull() else error = r.exceptionOrNull()?.message
        }
    }
    LaunchedEffect(remoto, direccion) { cargar() }

    val titulos = remember(respuesta, busqueda) {
        val texto = respuesta ?: return@remember emptyList()
        Regex(""""(?:title|name|description)"\s*:\s*"([^"]{2,80})"""")
            .findAll(texto).map { it.groupValues[1] }.distinct()
            .filter { busqueda.isBlank() || it.contains(busqueda, ignoreCase = true) }
            .take(30).toList()
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Cabecera("SECURITY OPERATIONS") {
            BotonCirculo(Icons.Filled.Notifications, "Notificaciones") { aviso = "Notificaciones: ver en Más" }
            Spacer(Modifier.width(10.dp))
            Box {
                Box(Modifier.size(42.dp).background(Colores.Morado, RoundedCornerShape(50)), Alignment.Center) {
                    Text("OP", color = Color.White, fontWeight = FontWeight.Bold)
                }
                Box(Modifier.align(Alignment.BottomEnd).size(11.dp).background(Colores.Verde, RoundedCornerShape(50)))
            }
        }
        Column(Modifier.padding(horizontal = 18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Tareas", fontSize = 34.sp, fontWeight = FontWeight.Black, color = Colores.Texto, modifier = Modifier.weight(1f))
                Insignia(if (respuesta == null) "— activas" else "${titulos.size} activas", Colores.Morado, Colores.LilaActivo)
            }
            Text("Gestiona y sigue tus evaluaciones de seguridad", color = Colores.TextoSecundario, fontSize = 15.sp)
            Spacer(Modifier.height(16.dp))

            Row(Modifier.fillMaxWidth().background(Color(0xFFF1F0F4), RoundedCornerShape(16.dp)).padding(5.dp)) {
                Segmento(Modifier.weight(1f), "Actuales", !archivadas) { archivadas = false }
                Segmento(Modifier.weight(1f), "Archivadas", archivadas) { archivadas = true }
            }
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = busqueda, onValueChange = { busqueda = it },
                    placeholder = { Text("Buscar descripción, objetivo o ID") },
                    leadingIcon = { Icon(Icons.Filled.Search, null, tint = Colores.TextoSecundario) },
                    singleLine = true, modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Colores.Morado, unfocusedBorderColor = Colores.Borde,
                        focusedContainerColor = Color.White, unfocusedContainerColor = Color.White)
                )
                Spacer(Modifier.width(10.dp))
                Box(Modifier.size(54.dp).background(Colores.LilaActivo, RoundedCornerShape(16.dp))
                    .clickable { aviso = "Filtros: estado y categoría debajo" }, Alignment.Center) {
                    Icon(Icons.Filled.Tune, "Filtros", tint = Colores.Morado)
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Filtro(Modifier.weight(1f), Icons.Filled.RadioButtonUnchecked, "Todos los estados") { aviso = "Filtro de estado: todos" }
                Filtro(Modifier.weight(1f), Icons.Filled.Label, "Todas las categorías") { aviso = "Filtro de categoría: todas" }
            }
            Spacer(Modifier.height(14.dp))
            Box(
                Modifier.fillMaxWidth().height(56.dp).shadow(6.dp, RoundedCornerShape(16.dp))
                    .background(Color(0xFF111111), RoundedCornerShape(16.dp))
                    .clickable { nuevaTarea = true },
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Add, null, tint = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text("Nueva tarea", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(16.dp))

            when {
                !remoto -> Tarjeta(Modifier.fillMaxWidth()) {
                    Text("Sin tareas en Local", fontWeight = FontWeight.Bold, color = Colores.Texto)
                    Spacer(Modifier.height(6.dp))
                    Proximamente("Ejecutar evaluaciones requiere tu servidor ARTEX Linux con sandbox. No se muestran tareas ficticias.")
                }
                error != null -> Tarjeta(Modifier.fillMaxWidth()) {
                    Text("Sin conexión con el servidor", fontWeight = FontWeight.Bold, color = Colores.Rojo)
                    Text(error!!, color = Colores.TextoSecundario, fontSize = 13.sp)
                    Spacer(Modifier.height(8.dp))
                    TextButton(onClick = { error = null; cargar() }) { Text("Reintentar", color = Colores.Morado) }
                }
                titulos.isEmpty() -> Tarjeta(Modifier.fillMaxWidth()) {
                    Text(if (archivadas) "Sin tareas archivadas" else "Sin tareas todavía",
                        fontWeight = FontWeight.Bold, color = Colores.Texto)
                    Text("Crea la primera con Nueva tarea, con alcance y autorización documentados.",
                        color = Colores.TextoSecundario, fontSize = 13.sp)
                }
                else -> titulos.forEach { titulo ->
                    Tarjeta(Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconoEnCaja(Icons.Filled.TrackChanges, Colores.Morado, Colores.LilaActivo)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(titulo, fontWeight = FontWeight.Bold, color = Colores.Texto)
                                Text("Tarea del servidor ARTEX", color = Colores.TextoSecundario, fontSize = 13.sp)
                            }
                            Insignia("Servidor", Colores.Azul, Colores.AzulFondo)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }
            if (aviso != null) {
                Spacer(Modifier.height(10.dp))
                Text(aviso!!, color = Colores.TextoSecundario, fontSize = 13.sp)
            }
            Spacer(Modifier.height(24.dp))
        }
    }

    if (nuevaTarea) {
        var nombre by remember { mutableStateOf("") }
        var objetivo by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { nuevaTarea = false },
            title = { Text("Nueva tarea") },
            text = {
                Column {
                    OutlinedTextField(nombre, { nombre = it }, label = { Text("Descripción") }, singleLine = true)
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(objetivo, { objetivo = it }, label = { Text("Objetivo autorizado") }, singleLine = true)
                    Spacer(Modifier.height(8.dp))
                    Text("Solo objetivos con autorización y alcance documentado.",
                        color = Colores.TextoSecundario, fontSize = 12.sp)
                    if (!remoto) { Spacer(Modifier.height(8.dp)); Proximamente("Crear y ejecutar requiere servidor ARTEX.") }
                }
            },
            confirmButton = {
                TextButton(enabled = remoto && nombre.isNotBlank() && objetivo.isNotBlank(), onClick = {
                    alcance.launch {
                        val json = "{\"description\":\"" + nombre.replace("\"", "") +
                            "\",\"target\":\"" + objetivo.replace("\"", "") + "\"}"
                        val r = ClienteArtex.enviar(direccion, "/api/tasks", json)
                        aviso = if (r.isSuccess) "Tarea creada en el servidor"
                                else "El servidor rechazó la creación: " + (r.exceptionOrNull()?.message ?: "")
                        nuevaTarea = false; cargar()
                    }
                }) { Text("Crear") }
            },
            dismissButton = { TextButton(onClick = { nuevaTarea = false }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun Segmento(modifier: Modifier, texto: String, activo: Boolean, alTocar: () -> Unit) {
    Box(
        modifier.shadow(if (activo) 3.dp else 0.dp, RoundedCornerShape(13.dp))
            .background(if (activo) Color.White else Color.Transparent, RoundedCornerShape(13.dp))
            .clickable { alTocar() }.padding(vertical = 13.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(texto, fontWeight = if (activo) FontWeight.Bold else FontWeight.Normal,
                color = if (activo) Colores.Texto else Colores.TextoSecundario, fontSize = 15.sp)
            if (activo) Box(Modifier.padding(top = 3.dp).width(34.dp).height(3.dp).background(Colores.Morado, RoundedCornerShape(50)))
        }
    }
}

@Composable
private fun Filtro(modifier: Modifier, icono: androidx.compose.ui.graphics.vector.ImageVector, texto: String, alTocar: () -> Unit) {
    Tarjeta(modifier, alTocar = alTocar) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icono, null, tint = Colores.TextoSecundario, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(texto, fontSize = 13.sp, color = Colores.Texto, modifier = Modifier.weight(1f))
            Icon(Icons.Filled.ArrowDropDown, null, tint = Colores.TextoSecundario)
        }
    }
}
