package com.dujani.artex.tareas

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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dujani.artex.componentes.*
import com.dujani.artex.red.ClienteArtex
import com.dujani.artex.tema.Colores
import kotlinx.coroutines.launch

// Imagen 009 Nueva tarea (bucle 2026-12-28): cabecera, titulo con insignia,
// datos, alcance autorizado, exclusiones, presupuesto MXN, cadena de modelos,
// aprobacion humana, confirmacion de autorizacion y boton Crear tarea.
// Formulario real: POST /api/tasks del original (description+goal); cliente de
// GET /api/companies y modelos de GET /api/llm/profiles, sin datos ficticios.
@Composable
fun PantallaNuevaTarea(remoto: Boolean, direccion: String, volver: () -> Unit = {}, creada: () -> Unit = {}) {
    var nombre by remember { mutableStateOf("") }
    var cliente by remember { mutableStateOf("") }
    var tipo by remember { mutableStateOf("Pentest web") }
    var objetivo by remember { mutableStateOf("") }
    var rango by remember { mutableStateOf("") }
    var superficie by remember { mutableStateOf("Web") }
    var exclusionNueva by remember { mutableStateOf("") }
    val exclusiones = remember { mutableStateListOf<String>() }
    var presupuesto by remember { mutableFloatStateOf(25000f) }
    var aprobacion by remember { mutableStateOf(true) }
    var confirma by remember { mutableStateOf(false) }
    var aviso by remember { mutableStateOf<String?>(null) }
    var empresas by remember { mutableStateOf<List<String>>(emptyList()) }
    var modelos by remember { mutableStateOf<List<String>>(emptyList()) }
    val alcance = rememberCoroutineScope()

    LaunchedEffect(remoto, direccion) {
        if (!remoto) return@LaunchedEffect
        ClienteArtex.obtener(direccion, "/api/companies").getOrNull()?.let { texto ->
            empresas = Regex(""""name"\s*:\s*"([^"]{1,60})"""").findAll(texto)
                .map { it.groupValues[1] }.distinct().take(20).toList()
        }
        ClienteArtex.obtener(direccion, "/api/llm/profiles").getOrNull()?.let { texto ->
            modelos = Regex(""""(?:name|model)"\s*:\s*"([^"]{1,60})"""").findAll(texto)
                .map { it.groupValues[1] }.distinct().take(10).toList()
        }
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Cabecera("SEGURIDAD OFENSIVA") {
            BotonCirculo(Icons.Filled.Notifications, "Notificaciones") { aviso = "Notificaciones: ver en Más" }
        }
        Column(Modifier.padding(horizontal = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(38.dp).shadow(3.dp, RoundedCornerShape(12.dp))
                    .background(Color.White, RoundedCornerShape(12.dp))
                    .border(1.dp, Colores.Borde, RoundedCornerShape(12.dp))
                    .clickable { volver() }, Alignment.Center) {
                    Icon(Icons.Filled.ChevronLeft, "Volver", tint = Colores.Morado)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("Nueva tarea", fontSize = 24.sp, fontWeight = FontWeight.Black, color = Colores.Texto)
                    Text("Configura y crea una tarea de seguridad", color = Colores.TextoSecundario, fontSize = 12.sp, maxLines = 1)
                }
                Insignia(if (remoto) "Servidor real" else "Local", Colores.Morado, Colores.LilaActivo)
            }
            Spacer(Modifier.height(8.dp))

            Tarjeta(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoEnCaja(Icons.Filled.Storage, Colores.Morado, Colores.LilaActivo, 40)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Datos de la tarea", fontWeight = FontWeight.Bold, color = Colores.Texto, fontSize = 16.sp)
                        Text("Sin valores de ejemplo: escribe los datos reales de tu evaluación.",
                            color = Colores.TextoSecundario, fontSize = 12.sp)
                    }
                }
                Spacer(Modifier.height(7.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Campo(Modifier.weight(1f), "Nombre de la tarea", nombre, { nombre = it }, Icons.Filled.Edit)
                    Campo(Modifier.weight(1f), "Cliente", cliente, { cliente = it }, Icons.Filled.ArrowDropDown)
                }
                if (empresas.isNotEmpty()) {
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        empresas.take(3).forEach { e ->
                            Text(e, fontSize = 12.sp, color = Colores.Morado,
                                modifier = Modifier.background(Colores.LilaActivo, RoundedCornerShape(50))
                                    .clickable { cliente = e }.padding(horizontal = 10.dp, vertical = 4.dp))
                        }
                    }
                }
                Spacer(Modifier.height(7.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Pentest web", "Red", "API").forEach { t ->
                        val activo = tipo == t
                        Row(Modifier.background(if (activo) Colores.LilaActivo else Color.White, RoundedCornerShape(50))
                            .border(1.dp, if (activo) Colores.Morado else Colores.Borde, RoundedCornerShape(50))
                            .clickable { tipo = t }.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.TrackChanges, null, tint = Colores.Morado, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(t, fontSize = 13.sp, color = Colores.Texto,
                                fontWeight = if (activo) FontWeight.Bold else FontWeight.Normal)
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))

            Tarjeta(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoEnCaja(Icons.Filled.TrackChanges, Colores.Morado, Colores.LilaActivo, 40)
                    Spacer(Modifier.width(10.dp))
                    Text("Alcance autorizado", fontWeight = FontWeight.Bold, color = Colores.Texto,
                        fontSize = 16.sp, modifier = Modifier.weight(1f))
                    Insignia(if (confirma) "Autorizado" else "Sin confirmar",
                        if (confirma) Colores.Verde else Colores.Ambar,
                        if (confirma) Colores.VerdeFondo else Colores.AmbarFondo)
                }
                Spacer(Modifier.height(7.dp))
                Campo(Modifier.fillMaxWidth(), "Objetivo / Dominio o IP", objetivo, { objetivo = it }, Icons.Filled.Language)
                Spacer(Modifier.height(7.dp))
                Campo(Modifier.fillMaxWidth(), "Rango autorizado", rango, { rango = it }, Icons.Filled.Link)
                Spacer(Modifier.height(7.dp))
                Row(Modifier.fillMaxWidth().background(Color(0xFFF1F0F4), RoundedCornerShape(12.dp)).padding(4.dp)) {
                    listOf("Web", "Red", "API").forEach { s ->
                        val activo = superficie == s
                        Box(Modifier.weight(1f)
                            .background(if (activo) Colores.Morado else Color.Transparent, RoundedCornerShape(9.dp))
                            .clickable { superficie = s }.padding(vertical = 8.dp), Alignment.Center) {
                            Text(s, color = if (activo) Color.White else Colores.TextoSecundario,
                                fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Shield, null, tint = Colores.Morado, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Solo se permitirán acciones dentro de este alcance.",
                        color = Colores.TextoSecundario, fontSize = 12.sp)
                }
            }
            Spacer(Modifier.height(8.dp))

            Tarjeta(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoEnCaja(Icons.Filled.Block, Colores.Morado, Colores.LilaActivo, 40)
                    Spacer(Modifier.width(10.dp))
                    Text("Exclusiones", fontWeight = FontWeight.Bold, color = Colores.Texto,
                        fontSize = 16.sp, modifier = Modifier.weight(1f))
                    Text("Opcional", color = Colores.TextoSecundario, fontSize = 13.sp)
                }
                Spacer(Modifier.height(7.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Campo(Modifier.weight(1f), "Ej. /admin/borrado, /api/pagos, 10.0.0.5",
                        exclusionNueva, { exclusionNueva = it }, Icons.Filled.Close)
                    Spacer(Modifier.width(8.dp))
                    Text("+ Agregar", color = Colores.Morado, fontWeight = FontWeight.Bold, fontSize = 14.sp,
                        modifier = Modifier.border(1.dp, Colores.Morado, RoundedCornerShape(10.dp))
                            .clickable {
                                if (exclusionNueva.isNotBlank()) { exclusiones.add(exclusionNueva.trim()); exclusionNueva = "" }
                            }.padding(horizontal = 12.dp, vertical = 10.dp))
                }
                if (exclusiones.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        exclusiones.forEach { e ->
                            Row(Modifier.background(Color(0xFFF1F0F4), RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically) {
                                Text(e, fontSize = 13.sp, color = Colores.Texto)
                                Spacer(Modifier.width(6.dp))
                                Icon(Icons.Filled.Close, "Quitar", tint = Colores.TextoSecundario,
                                    modifier = Modifier.size(14.dp).clickable { exclusiones.remove(e) })
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Tarjeta(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconoEnCaja(Icons.Filled.AccountBalanceWallet, Colores.Morado, Colores.LilaActivo, 38)
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text("Presupuesto", fontWeight = FontWeight.Bold, color = Colores.Texto, fontSize = 15.sp)
                            Text("Presupuesto en pesos mexicanos", color = Colores.TextoSecundario, fontSize = 11.sp)
                        }
                    }
                    Spacer(Modifier.height(7.dp))
                    Row(Modifier.fillMaxWidth().background(Color(0xFFF6F3FC), RoundedCornerShape(10.dp))
                        .border(1.dp, Colores.Borde, RoundedCornerShape(10.dp)).padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Text("MXN $", color = Colores.Morado, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Spacer(Modifier.weight(1f))
                        Text("%,.0f".format(presupuesto), fontWeight = FontWeight.Black,
                            color = Colores.Texto, fontSize = 20.sp)
                    }
                    Slider(value = presupuesto, onValueChange = { presupuesto = it },
                        valueRange = 5000f..100000f,
                        colors = SliderDefaults.colors(thumbColor = Colores.Morado, activeTrackColor = Colores.Morado))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("$5,000", fontSize = 11.sp, color = Colores.TextoSecundario)
                        Text("$%,.0f".format(presupuesto), fontSize = 11.sp, color = Colores.Morado, fontWeight = FontWeight.Bold)
                        Text("$100,000", fontSize = 11.sp, color = Colores.TextoSecundario)
                    }
                    Text("Monto estimado para la tarea", fontSize = 11.sp, color = Colores.TextoSecundario)
                }
                Tarjeta(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconoEnCaja(Icons.Filled.Layers, Colores.Morado, Colores.LilaActivo, 38)
                        Spacer(Modifier.width(8.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Cadena de modelos", fontWeight = FontWeight.Bold, color = Colores.Texto, fontSize = 15.sp)
                        }
                        Insignia("${modelos.size} pasos", Colores.Morado, Colores.LilaActivo)
                    }
                    Spacer(Modifier.height(7.dp))
                    if (modelos.isEmpty()) {
                        Proximamente(if (remoto) "Sin perfiles LLM del servidor todavía; la cadena se define en Modelos LLM."
                            else "La cadena de modelos vive en tu servidor ARTEX.")
                    } else {
                        listOf("Reconocimiento", "Escaneo y análisis", "Explotación controlada")
                            .forEachIndexed { i, paso ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(Modifier.size(22.dp).background(Colores.Morado, RoundedCornerShape(50)),
                                        Alignment.Center) {
                                        Text("${i + 1}", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Column {
                                        Text(paso, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Colores.Texto)
                                        Text(modelos.getOrNull(i) ?: "—", fontSize = 11.sp, color = Colores.TextoSecundario)
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                            }
                    }
                    Text("+ Agregar modelo", color = Colores.Morado, fontWeight = FontWeight.Bold, fontSize = 13.sp,
                        modifier = Modifier.fillMaxWidth()
                            .border(1.dp, Colores.Morado, RoundedCornerShape(10.dp))
                            .clickable { aviso = "Agregar modelo: en Más → Modelos LLM" }
                            .padding(vertical = 8.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                }
            }
            Spacer(Modifier.height(8.dp))

            Tarjeta(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoEnCaja(Icons.Filled.Person, Colores.Morado, Colores.LilaActivo, 40)
                    Spacer(Modifier.width(10.dp))
                    Text("Aprobación humana", fontWeight = FontWeight.Bold, color = Colores.Texto,
                        fontSize = 16.sp, modifier = Modifier.weight(1f))
                    Switch(checked = aprobacion, onCheckedChange = { aprobacion = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White,
                            checkedTrackColor = Colores.Morado))
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Tarjeta(Modifier.weight(1f)) {
                        Text("Antes de explotación", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Colores.Texto)
                        Text("Punto de control obligatorio", fontSize = 11.sp, color = Colores.TextoSecundario)
                    }
                    Tarjeta(Modifier.weight(1f)) {
                        Text("Notificar por", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Colores.Texto)
                        Text("App y correo", fontSize = 11.sp, color = Colores.TextoSecundario)
                    }
                }
            }
            Spacer(Modifier.height(8.dp))

            Row(Modifier.fillMaxWidth().background(Colores.LilaActivo, RoundedCornerShape(16.dp))
                .border(1.dp, Colores.Morado, RoundedCornerShape(16.dp)).padding(12.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = confirma, onCheckedChange = { confirma = it },
                    colors = CheckboxDefaults.colors(checkedColor = Colores.Morado))
                Column(Modifier.weight(1f)) {
                    Text("Confirmo que cuento con autorización por escrito para realizar esta prueba en el alcance definido.",
                        fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Colores.Texto)
                    Text("La tarea no podrá iniciarse sin esta confirmación.",
                        fontSize = 11.sp, color = Colores.TextoSecundario)
                }
                Icon(Icons.Filled.Shield, null, tint = Colores.Morado, modifier = Modifier.size(30.dp))
            }
            Spacer(Modifier.height(8.dp))

            val puedeCrear = remoto && confirma && nombre.isNotBlank() && objetivo.isNotBlank()
            Box(Modifier.fillMaxWidth().height(54.dp).shadow(6.dp, RoundedCornerShape(14.dp))
                .background(
                    if (puedeCrear) Brush.horizontalGradient(listOf(Colores.Morado, Colores.MoradoOscuro))
                    else Brush.horizontalGradient(listOf(Color(0xFFB9A8E8), Color(0xFFB9A8E8))),
                    RoundedCornerShape(14.dp))
                .clickable(enabled = puedeCrear) {
                    alcance.launch {
                        fun esc(s: String) = s.replace("\\", " ").replace("\"", "'").replace("\n", " ")
                        val meta = "Objetivo autorizado: ${esc(objetivo)}. Rango: ${esc(rango.ifBlank { objetivo })}. " +
                            "Superficie: $superficie. Tipo: $tipo. Cliente: ${esc(cliente)}. " +
                            "Exclusiones: ${esc(exclusiones.joinToString(", ").ifBlank { "ninguna" })}. " +
                            "Presupuesto MXN: ${presupuesto.toInt()}. " +
                            "Aprobación humana: ${if (aprobacion) "sí, antes de explotación" else "no"}. " +
                            "Autorización por escrito confirmada por el operador."
                        val json = "{\"description\":\"${esc(nombre)}\",\"goal\":\"$meta\"}"
                        val r = ClienteArtex.enviar(direccion, "/api/tasks", json)
                        if (r.isSuccess) { aviso = "Tarea creada en el servidor"; creada() }
                        else aviso = "El servidor rechazó la creación: " + (r.exceptionOrNull()?.message ?: "")
                    }
                }, Alignment.Center) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.AddCircleOutline, null, tint = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text("Crear tarea", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Lock, null, tint = Colores.TextoSecundario, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(5.dp))
                Text("Al crear, se registrará la autorización y el alcance.",
                    fontSize = 12.sp, color = Colores.TextoSecundario)
            }
            if (!remoto) { Spacer(Modifier.height(8.dp)); Proximamente("Crear y ejecutar requiere tu servidor ARTEX Linux con sandbox.") }
            if (aviso != null) {
                Spacer(Modifier.height(8.dp))
                Text(aviso!!, color = Colores.TextoSecundario, fontSize = 13.sp)
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun Campo(modifier: Modifier, etiqueta: String, valor: String,
                  alCambiar: (String) -> Unit, icono: ImageVector) {
    OutlinedTextField(
        value = valor, onValueChange = alCambiar, singleLine = true,
        label = { Text(etiqueta, fontSize = 11.sp, maxLines = 1) },
        trailingIcon = { Icon(icono, null, tint = Colores.Morado, modifier = Modifier.size(18.dp)) },
        modifier = modifier.height(52.dp), shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Colores.Morado, unfocusedBorderColor = Colores.Borde,
            focusedContainerColor = Color.White, unfocusedContainerColor = Color.White)
    )
}
