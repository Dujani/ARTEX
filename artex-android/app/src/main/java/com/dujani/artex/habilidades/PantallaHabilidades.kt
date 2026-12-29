package com.dujani.artex.habilidades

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

// Imagen 018 Habilidades: buscador, filtros Todas/Usadas/Sin uso/Con MCP y
// tarjetas con origen y usos. Habilidades reales de GET /api/skills del
// original; sin servidor, honesto sin habilidades ficticias.
@Composable
fun PantallaHabilidades(remoto: Boolean, direccion: String) {
    var respuesta by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var buscar by remember { mutableStateOf("") }
    var filtro by remember { mutableStateOf("Todas") }
    var aviso by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(remoto, direccion) {
        if (remoto) {
            val r = ClienteArtex.obtener(direccion, "/api/skills")
            if (r.isSuccess) respuesta = r.getOrNull() else error = r.exceptionOrNull()?.message
        }
    }
    val habilidades = remember(respuesta) {
        val texto = respuesta ?: return@remember emptyList<String>()
        Regex(""""(?:name|id)"\s*:\s*"([^"]{2,80})"""").findAll(texto)
            .map { it.groupValues[1] }.distinct().take(50).toList()
    }
    val visibles = habilidades.filter { buscar.isBlank() || it.contains(buscar, true) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Cabecera("SEGURIDAD OFENSIVA") {
            BotonCirculo(Icons.Filled.Notifications, "Notificaciones") { aviso = "Notificaciones en Más" }
        }
        Column(Modifier.padding(horizontal = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Habilidades", fontSize = 28.sp, fontWeight = FontWeight.Black, color = Colores.Texto)
                    Text("Capacidades disponibles para los agentes de seguridad ofensiva.",
                        color = Colores.TextoSecundario, fontSize = 13.sp)
                    Text("Origen: agentes", color = Colores.Morado, fontSize = 12.sp)
                }
                Insignia(if (respuesta != null) "Servidor" else "Sin datos",
                    Colores.Morado, Colores.LilaActivo)
            }
            Spacer(Modifier.height(14.dp))
            OutlinedTextField(buscar, { buscar = it }, singleLine = true,
                placeholder = { Text("Buscar habilidad, herramienta o técnica…", fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Filled.Search, null, tint = Colores.TextoSecundario) },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Colores.Morado,
                    unfocusedBorderColor = Colores.Borde,
                    focusedContainerColor = Color.White, unfocusedContainerColor = Color.White))
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Todas", "Usadas", "Sin uso", "Con MCP").forEach { nombre ->
                    FilterChip(
                        selected = filtro == nombre,
                        onClick = { filtro = nombre },
                        label = { Text(nombre, fontSize = 13.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Colores.Morado,
                            selectedLabelColor = Color.White)
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            when {
                !remoto -> Tarjeta(Modifier.fillMaxWidth()) {
                    Proximamente("Las habilidades viven en tu servidor ARTEX; en Local no se fingen.")
                }
                respuesta == null && error == null -> Tarjeta(Modifier.fillMaxWidth()) {
                    Text("Cargando habilidades del servidor…", color = Colores.TextoSecundario)
                }
                error != null -> Tarjeta(Modifier.fillMaxWidth()) {
                    Proximamente("Sin conexión con el servidor ($error). Ninguna habilidad ficticia.")
                }
                visibles.isEmpty() -> Tarjeta(Modifier.fillMaxWidth()) {
                    Text("Sin resultados", fontWeight = FontWeight.Bold, color = Colores.Texto)
                    Text("El servidor no devolvió habilidades para este filtro.",
                        color = Colores.TextoSecundario, fontSize = 13.sp)
                }
                else -> visibles.forEach { nombre ->
                    Tarjeta(Modifier.fillMaxWidth(), alTocar = {
                        aviso = "$nombre: detalle y archivos en su turno del bucle"
                    }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconoEnCaja(Icons.Filled.AutoAwesome, Colores.Morado, Colores.LilaActivo, 44)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(nombre, fontWeight = FontWeight.Bold, color = Colores.Texto, fontSize = 15.sp)
                                Text("Habilidad real del servidor", color = Colores.TextoSecundario, fontSize = 12.sp)
                                Text("Origen: agentes", color = Colores.Morado, fontSize = 11.sp)
                            }
                            Icon(Icons.Filled.ChevronRight, null, tint = Colores.TextoSecundario)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }
            }
            aviso?.let {
                Spacer(Modifier.height(10.dp))
                Text(it, color = Colores.Morado, fontSize = 13.sp)
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}
