package com.dujani.artex.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.dujani.artex.Catalogo
import com.dujani.artex.Red
import com.dujani.artex.Ruta
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private data class TareaReal(
    val id: String, val titulo: String, val estado: String,
    val objetivo: String, val categoria: String, val fecha: String,
    val equipo: String, val progreso: Float?,
)

private fun campo(obj: String, vararg claves: String): String {
    for (c in claves) {
        Regex("\"$c\"\\s*:\\s*\"([^\"]*)\"").find(obj)?.let { if (it.groupValues[1].isNotBlank()) return it.groupValues[1] }
        Regex("\"$c\"\\s*:\\s*(-?\\d+(?:\\.\\d+)?)").find(obj)?.let { return it.groupValues[1] }
    }
    return ""
}

/** Parseo simple de la lista real de GET /api/tasks; campos ausentes quedan «—». */
private fun parsearTareas(json: String): List<TareaReal> {
    val objetos = Regex("\\{[^{}]*\\}").findAll(json).map { it.value }
        .filter { it.contains("\"id\"") || it.contains("\"title\"") || it.contains("\"name\"") }
        .toList()
    return objetos.map { o ->
        val progresoCrudo = campo(o, "progress", "progreso", "percent", "porcentaje").toFloatOrNull()
        TareaReal(
            id = campo(o, "id", "task_id").ifBlank { "—" },
            titulo = campo(o, "title", "titulo", "name", "nombre", "description", "descripcion")
                .ifBlank { "Tarea sin título en la respuesta" },
            estado = campo(o, "status", "estado", "state").ifBlank { "Sin estado" },
            objetivo = campo(o, "target", "objetivo", "objective", "url", "host").ifBlank { "—" },
            categoria = campo(o, "category", "categoria", "type", "tipo").ifBlank { "—" },
            fecha = campo(o, "created_at", "fecha", "date", "updated_at").take(10).ifBlank { "—" },
            equipo = campo(o, "team", "equipo", "owner", "assigned_to").ifBlank { "—" },
            progreso = progresoCrudo?.let { if (it > 1f) (it / 100f).coerceIn(0f, 1f) else it.coerceIn(0f, 1f) },
        )
    }.distinctBy { it.id + it.titulo }
}

private fun colorEstado(estado: String): Pair<Color, Color> {
    val e = estado.lowercase()
    return when {
        "complet" in e || "done" in e || "finish" in e -> Verde to VerdeFondo
        "paus" in e || "pend" in e || "wait" in e -> Ambar to AmbarFondo
        "error" in e || "fail" in e || "cancel" in e -> Rojo to RojoFondo
        "archiv" in e -> Suave to GrisFondo
        else -> Azul to AzulFondo
    }
}

/**
 * 003 Tareas. Remoto: lista real de GET /api/tasks con buscador y filtros
 * sobre los datos recibidos. Local/sin servidor: misma estructura, sin
 * tareas ficticias, con PRÓXIMAMENTE y el motivo. Las operaciones del
 * catálogo quedan accesibles al final.
 */
@Composable
fun PantallaTareas(base: String, token: String?, local: Boolean, abrir: (Ruta) -> Unit) {
    var tareas by remember { mutableStateOf<List<TareaReal>>(emptyList()) }
    var estado by remember { mutableStateOf(if (local) "" else "Cargando tareas reales del servidor…") }
    var recarga by remember { mutableStateOf(0) }
    var archivadas by remember { mutableStateOf(false) }
    var busqueda by remember { mutableStateOf("") }
    var filtroEstado by remember { mutableStateOf("Todos los estados") }
    var filtroCategoria by remember { mutableStateOf("Todas las categorías") }
    val fijadas = remember { mutableStateListOf<String>() }
    var aEliminar by remember { mutableStateOf<TareaReal?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(base, token, local, recarga) {
        if (local) return@LaunchedEffect
        estado = "Cargando tareas reales del servidor…"
        try {
            val r = withContext(Dispatchers.IO) {
                Red.pedir(base, Ruta("GET", "/api/tasks", "Tareas"), token, emptyMap())
            }
            if (r.codigo in 200..299) {
                tareas = parsearTareas(r.cuerpo)
                estado = if (tareas.isEmpty())
                    "El servidor respondió sin tareas parseables (HTTP ${r.codigo})." else ""
            } else estado = "ERROR ${r.codigo}: ${r.cuerpo.take(300)}"
        } catch (e: Exception) {
            estado = "Sin conexión: ${e.message}"
        }
    }

    val visibles = tareas.filter { t ->
        val esArchivada = "archiv" in t.estado.lowercase()
        esArchivada == archivadas &&
            (filtroEstado == "Todos los estados" || t.estado == filtroEstado) &&
            (filtroCategoria == "Todas las categorías" || t.categoria == filtroCategoria) &&
            (busqueda.isBlank() || (t.titulo + t.objetivo + t.id).contains(busqueda, ignoreCase = true))
    }.sortedByDescending { it.id in fijadas }
    val activas = tareas.count { "archiv" !in it.estado.lowercase() }

    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 16.dp),
    ) {
        item {
            CabeceraCompacta(subtitulo = "SECURITY OPERATIONS") {
                Box {
                    IconButton(
                        onClick = { },
                        modifier = Modifier.clip(CircleShape).background(Tarjeta)
                            .border(1.dp, Borde, CircleShape),
                    ) { Icon(Icons.Filled.Notifications, contentDescription = "Notificaciones", tint = Texto) }
                    Box(Modifier.align(Alignment.TopEnd).padding(8.dp).size(8.dp)
                        .clip(CircleShape).background(Morado))
                }
                Spacer(Modifier.width(8.dp))
                Box(Modifier.size(42.dp).clip(CircleShape).background(Morado),
                    contentAlignment = Alignment.Center) {
                    Text("OP", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }
        item {
            TituloPantalla(
                "Tareas", "Gestiona y sigue tus evaluaciones de seguridad",
                insignia = {
                    Insignia(
                        if (local) "— activas" else "$activas activas",
                        Morado, LilaSuave,
                    )
                },
            )
        }

        // Segmentado Actuales / Archivadas
        item {
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(GrisFondo)
                    .padding(4.dp),
            ) {
                listOf(false to "Actuales", true to "Archivadas").forEach { (valor, etiqueta) ->
                    val activo = archivadas == valor
                    Box(
                        Modifier.weight(1f).clip(RoundedCornerShape(11.dp))
                            .background(if (activo) Tarjeta else Color.Transparent)
                            .clickable { archivadas = valor }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(etiqueta, fontWeight = if (activo) FontWeight.Bold else FontWeight.Normal,
                            color = if (activo) Texto else Suave)
                    }
                }
            }
        }

        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = busqueda, onValueChange = { busqueda = it }, singleLine = true,
                    placeholder = { Text("Buscar descripción, objetivo o ID", color = Suave) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = Suave) },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Morado, unfocusedBorderColor = Borde,
                        focusedContainerColor = Tarjeta, unfocusedContainerColor = Tarjeta,
                    ),
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(8.dp))
                IconButton(
                    onClick = { filtroEstado = "Todos los estados"; filtroCategoria = "Todas las categorías" },
                    modifier = Modifier.clip(RoundedCornerShape(14.dp)).background(LilaSuave),
                ) { Icon(Icons.Filled.Tune, contentDescription = "Limpiar filtros", tint = Morado) }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SelectorFiltro(
                    Modifier.weight(1f), Icons.Filled.RadioButtonUnchecked, filtroEstado,
                    listOf("Todos los estados") + tareas.map { it.estado }.distinct(),
                ) { filtroEstado = it }
                SelectorFiltro(
                    Modifier.weight(1f), Icons.Filled.Label, filtroCategoria,
                    listOf("Todas las categorías") + tareas.map { it.categoria }.distinct(),
                ) { filtroCategoria = it }
            }
        }

        item {
            Button(
                onClick = { abrir(Ruta("POST", "/api/tasks", "Tareas")) },
                enabled = !local,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Texto, contentColor = Color.White,
                    disabledContainerColor = GrisFondo, disabledContentColor = Suave,
                ),
                modifier = Modifier.fillMaxWidth().height(50.dp),
            ) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Nueva tarea", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        if (local) item {
            TarjetaArtex(Modifier.fillMaxWidth()) {
                Proximamente(
                    "Las tareas viven en el servidor Linux; en Local no se muestran " +
                        "tareas de demostración como si fueran reales. Conecta en Remoto " +
                        "para gestionarlas. Las operaciones del catálogo siguen abajo."
                )
            }
        }
        if (estado.isNotEmpty()) item {
            Text(estado, fontSize = 13.sp,
                color = if (estado.startsWith("ERROR") || estado.startsWith("Sin")) Rojo else Suave)
        }
        if (!local && estado.isEmpty() && visibles.isEmpty()) item {
            TarjetaArtex(Modifier.fillMaxWidth()) {
                Text("Sin tareas que coincidan con los filtros.", color = Suave)
            }
        }

        items(visibles, key = { it.id + it.titulo }) { t ->
            TarjetaTarea(
                t = t,
                fijada = t.id in fijadas,
                alVer = {
                    if (t.id != "—") abrir(Ruta("GET", "/api/tasks/{id}", "Tareas"))
                },
                alFijar = { if (t.id in fijadas) fijadas.remove(t.id) else fijadas.add(t.id) },
                alArchivar = { abrir(Ruta("PATCH", "/api/tasks/{id}", "Tareas")) },
                alEliminar = { aEliminar = t },
            )
        }

        item {
            Text("Operaciones de Tareas", fontWeight = FontWeight.Bold, fontSize = 16.sp,
                color = Texto, modifier = Modifier.padding(top = 8.dp))
            Text("Catálogo real del servidor, cada operación con su formulario y confirmación.",
                color = Suave, fontSize = 12.sp)
        }
        items(Catalogo.porDestino("Tareas")) { r -> FilaRutaUi(r) { abrir(r) } }
    }

    aEliminar?.let { t ->
        AlertDialog(
            onDismissRequest = { aEliminar = null },
            title = { Text("Eliminar tarea") },
            text = {
                Text("Se ejecutará DELETE /api/tasks/${t.id} contra tu servidor. " +
                    "Verifica alcance y autorización antes de continuar.")
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = Rojo),
                    onClick = {
                        aEliminar = null
                        scope.launch {
                            estado = try {
                                val r = withContext(Dispatchers.IO) {
                                    Red.pedir(base, Ruta("DELETE", "/api/tasks/{id}", "Tareas"),
                                        token, mapOf("id" to t.id))
                                }
                                if (r.codigo in 200..299) { recarga++; "" }
                                else "ERROR ${r.codigo}: ${r.cuerpo.take(300)}"
                            } catch (e: Exception) { "ERROR: ${e.message}" }
                        }
                    },
                ) { Text("Eliminar") }
            },
            dismissButton = { TextButton(onClick = { aEliminar = null }) { Text("Cancelar") } },
        )
    }
}

@Composable
private fun SelectorFiltro(
    modifier: Modifier,
    icono: androidx.compose.ui.graphics.vector.ImageVector,
    valor: String,
    opciones: List<String>,
    alElegir: (String) -> Unit,
) {
    var abierto by remember { mutableStateOf(false) }
    Box(modifier) {
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Tarjeta)
                .border(1.dp, Borde, RoundedCornerShape(14.dp))
                .clickable { abierto = true }.padding(horizontal = 12.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icono, contentDescription = null, tint = Suave, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(valor, fontSize = 13.sp, color = Texto, maxLines = 1, modifier = Modifier.weight(1f))
            Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null, tint = Suave,
                modifier = Modifier.size(18.dp))
        }
        DropdownMenu(expanded = abierto, onDismissRequest = { abierto = false }) {
            opciones.forEach { o ->
                DropdownMenuItem(text = { Text(o) }, onClick = { alElegir(o); abierto = false })
            }
        }
    }
}

@Composable
private fun TarjetaTarea(
    t: TareaReal, fijada: Boolean,
    alVer: () -> Unit, alFijar: () -> Unit, alArchivar: () -> Unit, alEliminar: () -> Unit,
) {
    val (color, fondo) = colorEstado(t.estado)
    TarjetaArtex(Modifier.fillMaxWidth(), padding = 14.dp) {
        Row(verticalAlignment = Alignment.Top) {
            IconoCuadro(Icons.Filled.GpsFixed, fondo = fondo, tinte = color, tamano = 46.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(t.titulo, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Texto)
                Text("ID: ${t.id}  •  Objetivo: ${t.objetivo}", color = Suave, fontSize = 12.sp)
            }
            Insignia(t.estado, color, fondo)
            Spacer(Modifier.width(6.dp))
            Icon(
                Icons.Filled.PushPin, contentDescription = if (fijada) "Fijada" else "Sin fijar",
                tint = if (fijada) Morado else Suave, modifier = Modifier.size(18.dp),
            )
        }
        Row(
            Modifier.fillMaxWidth().padding(top = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            DatoTarea(Icons.Filled.Label, t.categoria)
            DatoTarea(Icons.Filled.CalendarMonth, t.fecha)
            DatoTarea(Icons.Filled.Person, t.equipo)
        }
        Row(
            Modifier.fillMaxWidth().padding(top = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Progreso", fontSize = 12.sp, color = Suave)
            Spacer(Modifier.width(10.dp))
            Box(Modifier.weight(1f).height(7.dp).clip(RoundedCornerShape(50)).background(GrisFondo)) {
                if (t.progreso != null) {
                    Box(Modifier.fillMaxHeight().fillMaxWidth(t.progreso)
                        .clip(RoundedCornerShape(50)).background(color))
                }
            }
            Spacer(Modifier.width(10.dp))
            Text(
                t.progreso?.let { "${(it * 100).toInt()}%" } ?: "—",
                fontSize = 12.sp, fontWeight = FontWeight.Bold, color = color,
            )
        }
        HorizontalDivider(color = Borde, modifier = Modifier.padding(top = 12.dp))
        Row(Modifier.fillMaxWidth().padding(top = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween) {
            AccionTarea(Icons.Filled.Visibility, "Ver", Texto, alVer)
            AccionTarea(Icons.Filled.PushPin, if (fijada) "Desfijar" else "Fijar",
                if (fijada) Morado else Texto, alFijar)
            AccionTarea(Icons.Filled.Archive, "Archivar", Texto, alArchivar)
            AccionTarea(Icons.Filled.Delete, "Eliminar", Rojo, alEliminar)
        }
    }
}

@Composable
private fun DatoTarea(icono: androidx.compose.ui.graphics.vector.ImageVector, texto: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icono, contentDescription = null, tint = Suave, modifier = Modifier.size(15.dp))
        Spacer(Modifier.width(4.dp))
        Text(texto, fontSize = 12.sp, color = Suave, maxLines = 1)
    }
}

@Composable
private fun AccionTarea(
    icono: androidx.compose.ui.graphics.vector.ImageVector, texto: String,
    color: Color, alPulsar: () -> Unit,
) {
    Row(
        Modifier.clip(RoundedCornerShape(8.dp)).clickable { alPulsar() }
            .padding(horizontal = 6.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icono, contentDescription = null, tint = color, modifier = Modifier.size(17.dp))
        Spacer(Modifier.width(4.dp))
        Text(texto, fontSize = 13.sp, color = color, fontWeight = FontWeight.Medium)
    }
}

/** Fila de operación del catálogo (método coloreado + ruta). */
@Composable
fun FilaRutaUi(r: Ruta, alPulsar: () -> Unit) {
    TarjetaArtex(Modifier.fillMaxWidth().clickable { alPulsar() }, padding = 12.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                r.metodo,
                color = when (r.metodo) {
                    "GET" -> Verde; "DELETE" -> Rojo; "POST" -> Morado; else -> Ambar
                },
                fontWeight = FontWeight.Black, fontSize = 12.sp, modifier = Modifier.width(58.dp),
            )
            Text(r.plantilla, color = Texto, fontSize = 13.sp)
        }
    }
}
