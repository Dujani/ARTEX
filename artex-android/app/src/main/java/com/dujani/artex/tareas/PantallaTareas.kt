package com.dujani.artex.tareas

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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dujani.artex.componentes.*
import com.dujani.artex.red.ClienteArtex
import com.dujani.artex.tema.Colores
import kotlinx.coroutines.launch

// Imagen 003 Tareas (bucle 2026-12-28): cabecera SECURITY OPERATIONS, titulo con
// insignia de activas, segmentado Actuales/Archivadas, buscador con ajustes, filtros,
// boton negro Nueva tarea y tarjetas con estado, progreso y acciones.
// Datos reales de GET /api/tasks del original; sin servidor, estado honesto sin ficticios.
data class TareaReal(val id: String, val titulo: String, val objetivo: String, val estado: String)

@Composable
fun PantallaTareas(remoto: Boolean, direccion: String, verDetalle: (String) -> Unit = {}, nuevaTarea: () -> Unit = {}) {
    var archivadas by remember { mutableStateOf(false) }
    var busqueda by remember { mutableStateOf("") }
    var respuesta by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var nuevaTareaDialogo by remember { mutableStateOf(false) }
    var aviso by remember { mutableStateOf<String?>(null) }
    var confirmarBorrar by remember { mutableStateOf<TareaReal?>(null) }
    val alcance = rememberCoroutineScope()

    fun cargar() {
        if (!remoto) return
        alcance.launch {
            val r = ClienteArtex.obtener(direccion, "/api/tasks")
            if (r.isSuccess) { respuesta = r.getOrNull(); error = null }
            else error = r.exceptionOrNull()?.message
        }
    }
    LaunchedEffect(remoto, direccion) { cargar() }

    val tareas = remember(respuesta, busqueda, archivadas) {
        val texto = respuesta ?: return@remember emptyList()
        Regex("""\{[^{}]*\}""").findAll(texto).mapNotNull { bloque ->
            fun campo(vararg claves: String): String? = claves.firstNotNullOfOrNull { c ->
                Regex(""""$c"\s*:\s*"([^"]{1,120})"""").find(bloque.value)?.groupValues?.get(1)
            }
            val titulo = campo("title", "name", "description") ?: return@mapNotNull null
            TareaReal(
                id = campo("id") ?: "",
                titulo = titulo,
                objetivo = campo("target", "objective", "scope") ?: "",
                estado = campo("status", "state") ?: ""
            )
        }.distinctBy { it.titulo + it.id }
            .filter { archivadas == it.estado.contains("archiv", ignoreCase = true) }
            .filter { busqueda.isBlank() || (it.titulo + it.objetivo + it.id).contains(busqueda, ignoreCase = true) }
            .take(30).toList()
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Cabecera("SECURITY OPERATIONS") {
            BotonCirculo(Icons.Filled.Notifications, "Notificaciones") { aviso = "Notificaciones: ver en Más" }
            Spacer(Modifier.width(10.dp))
            Box {
                Box(Modifier.size(42.dp).background(Colores.Morado, CircleShape), Alignment.Center) {
                    Text("OP", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
                Box(Modifier.align(Alignment.BottomEnd).size(11.dp).background(Colores.Verde, CircleShape)
                    .border(2.dp, Color.White, CircleShape))
            }
        }
        Column(Modifier.padding(horizontal = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Tareas", fontSize = 28.sp, fontWeight = FontWeight.Black, color = Colores.Texto, modifier = Modifier.weight(1f))
                Insignia(if (respuesta == null) "— activas" else "${tareas.size} activas", Colores.Morado, Colores.LilaActivo)
            }
            Text("Gestiona y sigue tus evaluaciones de seguridad", color = Colores.TextoSecundario, fontSize = 14.sp)
            Spacer(Modifier.height(10.dp))

            Row(Modifier.fillMaxWidth().background(Color(0xFFF1F0F4), RoundedCornerShape(14.dp)).padding(4.dp)) {
                Segmento(Modifier.weight(1f), "Actuales", !archivadas) { archivadas = false }
                Segmento(Modifier.weight(1f), "Archivadas", archivadas) { archivadas = true }
            }
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = busqueda, onValueChange = { busqueda = it },
                    placeholder = { Text("Buscar descripción, objetivo o ID", fontSize = 14.sp) },
                    leadingIcon = { Icon(Icons.Filled.Search, null, tint = Colores.TextoSecundario) },
                    singleLine = true, modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Colores.Morado, unfocusedBorderColor = Colores.Borde,
                        focusedContainerColor = Color.White, unfocusedContainerColor = Color.White)
                )
                Spacer(Modifier.width(10.dp))
                Box(Modifier.size(48.dp).shadow(3.dp, RoundedCornerShape(14.dp))
                    .background(Color.White, RoundedCornerShape(14.dp))
                    .border(1.dp, Colores.Borde, RoundedCornerShape(14.dp))
                    .clickable { aviso = "Filtros: estado y categoría debajo" }, Alignment.Center) {
                    Icon(Icons.Filled.Tune, "Filtros", tint = Colores.Morado)
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Filtro(Modifier.weight(1f), Icons.Filled.RadioButtonUnchecked, "Todos los estados") { aviso = "Filtro de estado: todos" }
                Filtro(Modifier.weight(1f), Icons.Filled.Label, "Todas las categorías") { aviso = "Filtro de categoría: todas" }
            }
            Spacer(Modifier.height(12.dp))
            Box(
                Modifier.fillMaxWidth().height(48.dp).shadow(6.dp, RoundedCornerShape(14.dp))
                    .background(Color(0xFF111111), RoundedCornerShape(14.dp))
                    .clickable { nuevaTarea() },
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Add, null, tint = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text("Nueva tarea", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(10.dp))

            when {
                !remoto -> TarjetaEstado("Sin tareas en Local",
                    "Ejecutar evaluaciones requiere tu servidor ARTEX Linux con sandbox. No se muestran tareas ficticias.")
                error != null -> Tarjeta(Modifier.fillMaxWidth()) {
                    Text("Sin conexión con el servidor", fontWeight = FontWeight.Bold, color = Colores.Rojo)
                    Text(error!!, color = Colores.TextoSecundario, fontSize = 13.sp)
                    Spacer(Modifier.height(6.dp))
                    Proximamente("Las tareas reales viven en tu servidor ARTEX; sin conexión no se muestran datos ficticios.")
                    TextButton(onClick = { error = null; cargar() }) { Text("Reintentar", color = Colores.Morado) }
                }
                tareas.isEmpty() -> TarjetaEstado(
                    if (archivadas) "Sin tareas archivadas" else "Sin tareas todavía",
                    "Crea la primera con Nueva tarea, con alcance y autorización documentados.")
                else -> tareas.forEach { tarea ->
                    TarjetaTarea(tarea,
                        ver = { verDetalle(tarea.titulo) },
                        fijar = { aviso = "Fijar: pendiente de tu servidor" },
                        archivar = {
                            if (tarea.id.isBlank()) aviso = "Archivar requiere el ID real de la tarea"
                            else alcance.launch {
                                val r = ClienteArtex.peticion(direccion, "PATCH", "/api/tasks/${tarea.id}",
                                    "{\"archived\":true}")
                                aviso = if (r.isSuccess) "Tarea archivada en el servidor"
                                    else "El servidor rechazó archivar: " + (r.exceptionOrNull()?.message ?: "")
                                cargar()
                            }
                        },
                        eliminar = { confirmarBorrar = tarea })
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

    confirmarBorrar?.let { tarea ->
        AlertDialog(
            onDismissRequest = { confirmarBorrar = null },
            title = { Text("Eliminar tarea") },
            text = { Text("Se eliminará «${tarea.titulo}» en tu servidor ARTEX. Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmarBorrar = null
                    if (tarea.id.isBlank()) aviso = "Eliminar requiere el ID real de la tarea"
                    else alcance.launch {
                        val r = ClienteArtex.peticion(direccion, "DELETE", "/api/tasks/${tarea.id}", null)
                        aviso = if (r.isSuccess) "Tarea eliminada en el servidor"
                            else "El servidor rechazó eliminar: " + (r.exceptionOrNull()?.message ?: "")
                        cargar()
                    }
                }) { Text("Eliminar", color = Colores.Rojo) }
            },
            dismissButton = { TextButton(onClick = { confirmarBorrar = null }) { Text("Cancelar") } }
        )
    }

    if (nuevaTareaDialogo) {
        var nombre by remember { mutableStateOf("") }
        var objetivo by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { nuevaTareaDialogo = false },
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
                        nuevaTareaDialogo = false; cargar()
                    }
                }) { Text("Crear") }
            },
            dismissButton = { TextButton(onClick = { nuevaTareaDialogo = false }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun TarjetaEstado(titulo: String, motivo: String) {
    Tarjeta(Modifier.fillMaxWidth()) {
        Text(titulo, fontWeight = FontWeight.Bold, color = Colores.Texto)
        Spacer(Modifier.height(6.dp))
        Proximamente(motivo)
    }
}

// Tarjeta conforme a imagen 003: acento izquierdo, icono circular, titulo con
// insignia de estado y fijar, ID y objetivo, progreso y acciones Ver/Fijar/Archivar/Eliminar.
@Composable
private fun TarjetaTarea(tarea: TareaReal, ver: () -> Unit, fijar: () -> Unit,
                         archivar: () -> Unit, eliminar: () -> Unit) {
    val (colorEstado, fondoEstado, textoEstado) = when {
        tarea.estado.contains("complet", true) -> Triple(Colores.Verde, Colores.VerdeFondo, "Completada")
        tarea.estado.contains("paus", true) -> Triple(Colores.Ambar, Colores.AmbarFondo, "Pausada")
        tarea.estado.contains("run", true) || tarea.estado.contains("ejec", true) ->
            Triple(Colores.Azul, Colores.AzulFondo, "En ejecución")
        tarea.estado.isBlank() -> Triple(Colores.Morado, Colores.LilaActivo, "Servidor")
        else -> Triple(Colores.Morado, Colores.LilaActivo, tarea.estado)
    }
    Row(Modifier.fillMaxWidth().shadow(4.dp, RoundedCornerShape(16.dp))
        .background(Color.White, RoundedCornerShape(16.dp))
        .border(1.dp, Colores.Borde, RoundedCornerShape(16.dp))) {
        Box(Modifier.width(4.dp).fillMaxHeight().background(colorEstado, RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp)))
        Column(Modifier.weight(1f).padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(40.dp).background(fondoEstado, CircleShape), Alignment.Center) {
                    Icon(Icons.Filled.TrackChanges, null, tint = colorEstado, modifier = Modifier.size(22.dp))
                }
                Spacer(Modifier.width(10.dp))
                Text(tarea.titulo, fontWeight = FontWeight.Bold, color = Colores.Texto,
                    fontSize = 16.sp, modifier = Modifier.weight(1f))
                Insignia(textoEstado, colorEstado, fondoEstado)
                Spacer(Modifier.width(6.dp))
                Icon(Icons.Filled.PushPin, "Fijar", tint = Colores.Morado,
                    modifier = Modifier.size(18.dp).clickable { fijar() })
            }
            Spacer(Modifier.height(6.dp))
            Text("ID: ${tarea.id.ifBlank { "—" }}" +
                if (tarea.objetivo.isNotBlank()) "  •  Objetivo: ${tarea.objetivo}" else "",
                color = Colores.TextoSecundario, fontSize = 12.sp)
            Spacer(Modifier.height(8.dp))
            Text("Progreso", color = Colores.TextoSecundario, fontSize = 12.sp)
            Spacer(Modifier.height(4.dp))
            Box(Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)).background(Color(0xFFECEAF2)))
            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = Colores.Borde)
            Row(Modifier.fillMaxWidth().padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween) {
                AccionTarea(Icons.Filled.Visibility, "Ver", Colores.Texto, ver)
                AccionTarea(Icons.Filled.PushPin, "Fijar", Colores.Texto, fijar)
                AccionTarea(Icons.Filled.Archive, "Archivar", Colores.Texto, archivar)
                AccionTarea(Icons.Filled.Delete, "Eliminar", Colores.Rojo, eliminar)
            }
        }
    }
}

@Composable
private fun AccionTarea(icono: ImageVector, texto: String, color: Color, alTocar: () -> Unit) {
    Row(Modifier.clickable { alTocar() }.padding(horizontal = 4.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Icon(icono, texto, tint = color, modifier = Modifier.size(17.dp))
        Spacer(Modifier.width(5.dp))
        Text(texto, color = color, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun Segmento(modifier: Modifier, texto: String, activo: Boolean, alTocar: () -> Unit) {
    Box(
        modifier.shadow(if (activo) 3.dp else 0.dp, RoundedCornerShape(11.dp))
            .background(if (activo) Color.White else Color.Transparent, RoundedCornerShape(11.dp))
            .clickable { alTocar() }.padding(vertical = 8.dp),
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
private fun Filtro(modifier: Modifier, icono: ImageVector, texto: String, alTocar: () -> Unit) {
    Row(modifier.shadow(2.dp, RoundedCornerShape(12.dp)).background(Color.White, RoundedCornerShape(12.dp))
        .border(1.dp, Colores.Borde, RoundedCornerShape(12.dp)).clickable { alTocar() }
        .padding(horizontal = 12.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icono, null, tint = Colores.TextoSecundario, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(texto, fontSize = 12.sp, color = Colores.Texto, modifier = Modifier.weight(1f), maxLines = 1)
        Icon(Icons.Filled.ArrowDropDown, null, tint = Colores.TextoSecundario)
    }
}
