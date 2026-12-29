package com.dujani.artex.agentesavanzados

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


// Imagen 054 Agentes avanzados: Planificador, Trabajador, Juez y Resumidor,
// Configurar y resumen rapido. Agentes reales de GET /api/agents del original;
// sin servidor, ningun agente fingido activo.
@Composable
fun PantallaAgentesAvanzados(remoto: Boolean, direccion: String) {
    var respuesta by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var aviso by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(remoto, direccion) {
        if (remoto) {
            val r = ClienteArtex.obtener(direccion, "/api/agents")
            if (r.isSuccess) respuesta = r.getOrNull() else error = r.exceptionOrNull()?.message
        }
    }
    val roles = listOf(
        Triple("Planificador", "Diseña el plan de ataque y prioriza objetivos.", Icons.Filled.AccountTree),
        Triple("Trabajador", "Ejecuta tareas asignadas de forma autónoma.", Icons.Filled.SmartToy),
        Triple("Juez", "Valida, puntúa y descarta falsos positivos.", Icons.Filled.FactCheck),
        Triple("Resumidor", "Genera resúmenes y acciones.", Icons.Filled.Summarize))
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        CabOP { aviso = it }
        Column(Modifier.padding(horizontal = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Agentes avanzados", fontSize = 26.sp, fontWeight = FontWeight.Black, color = Colores.Texto)
                    Text("Orquesta automática para planificar, ejecutar, validar y resumir operaciones de seguridad.",
                        color = Colores.TextoSecundario, fontSize = 13.sp)
                }
                Insignia(if (respuesta != null) "Servidor" else "Sin datos",
                    if (respuesta != null) Colores.Verde else Colores.Rojo, Colores.LilaActivo)
            }
            Spacer(Modifier.height(14.dp))
            EstadoX(remoto, respuesta, error,
                "Los agentes corren en tu servidor ARTEX; en Local no se fingen.",
                "Cargando agentes del servidor…")
            Spacer(Modifier.height(10.dp))
            roles.chunked(2).forEach { fila ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    fila.forEach { (nombre, desc, icono) ->
                        Tarjeta(Modifier.weight(1f)) {
                            IconoEnCaja(icono, Colores.Morado, Colores.LilaActivo, 46)
                            Spacer(Modifier.height(8.dp))
                            Text(nombre, fontWeight = FontWeight.Bold, color = Colores.Texto, fontSize = 15.sp)
                            Text(desc, color = Colores.TextoSecundario, fontSize = 12.sp)
                            Spacer(Modifier.height(6.dp))
                            Text(if (respuesta != null) "Ver detalle" else "Sin dato del servidor",
                                color = Colores.Morado, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
            }
            Tarjeta(Modifier.fillMaxWidth(), alTocar = {
                aviso = if (remoto) "Configurar: modelos, límites y permisos en Agentes"
                        else "Configurar agentes requiere tu servidor ARTEX" }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoEnCaja(Icons.Filled.Tune, Colores.Morado, Colores.LilaActivo, 46)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Configurar", fontWeight = FontWeight.Bold, color = Colores.Texto)
                        Text("Modelos, límites, permisos y comportamiento de los agentes.",
                            color = Colores.TextoSecundario, fontSize = 12.sp)
                    }
                    Icon(Icons.Filled.ChevronRight, null, tint = Colores.TextoSecundario)
                }
            }
            Spacer(Modifier.height(16.dp))
            Text("Resumen rápido", fontWeight = FontWeight.Bold, color = Colores.Texto, fontSize = 16.sp)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricaX("—", "Tareas en curso", Icons.Filled.Assignment, Modifier.weight(1f))
                MetricaX("—", "Hallazgos críticos", Icons.Filled.Shield, Modifier.weight(1f))
                MetricaX("—", "Activos", Icons.Filled.Dns, Modifier.weight(1f))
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
