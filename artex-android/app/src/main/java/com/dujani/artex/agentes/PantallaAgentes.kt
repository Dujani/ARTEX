package com.dujani.artex.agentes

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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dujani.artex.componentes.*
import com.dujani.artex.red.ClienteArtex
import com.dujani.artex.tema.Colores

// Imagen 014 Agentes: Planificador, Trabajador, Juez y Resumidor con modelo,
// turnos y Configurar. Agentes reales de GET /api/agents del original; sin
// servidor, roles del original sin estado ficticio.
private data class Rol(val nombre: String, val icono: ImageVector, val descripcion: String,
    val modelo: String, val turnos: String)

private val ROLES = listOf(
    Rol("Planificador", Icons.Filled.AccountTree,
        "Analiza el objetivo y descompone la tarea en pasos.", "—", "—"),
    Rol("Trabajador", Icons.Filled.PrecisionManufacturing,
        "Ejecuta acciones y pruebas dentro del alcance autorizado.", "—", "—"),
    Rol("Juez", Icons.Filled.Balance,
        "Evalúa resultados, valida hallazgos y descarta falsos positivos.", "—", "—"),
    Rol("Resumidor", Icons.Filled.Summarize,
        "Condensa la evidencia y genera el informe final.", "—", "—")
)

@Composable
fun PantallaAgentes(remoto: Boolean, direccion: String) {
    var respuesta by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var filtro by remember { mutableStateOf("Todos") }
    var aviso by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(remoto, direccion) {
        if (remoto) {
            val r = ClienteArtex.obtener(direccion, "/api/agents")
            if (r.isSuccess) respuesta = r.getOrNull() else error = r.exceptionOrNull()?.message
        }
    }
    val nombresServidor = remember(respuesta) {
        val texto = respuesta ?: return@remember emptyList()
        Regex(""""(?:name|key|role)"\s*:\s*"([^"]{2,60})"""").findAll(texto)
            .map { it.groupValues[1] }.distinct().take(20).toList()
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Cabecera("SEGURIDAD OFENSIVA") {
            BotonCirculo(Icons.Filled.Notifications, "Notificaciones") { aviso = "Notificaciones en Más" }
        }
        Column(Modifier.padding(horizontal = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Agentes", fontSize = 28.sp, fontWeight = FontWeight.Black,
                    color = Colores.Texto, modifier = Modifier.weight(1f))
                Button(onClick = { aviso = if (remoto) "Nuevo agente: formulario en su turno del bucle" else "En Local no se crean agentes del servidor" },
                    colors = ButtonDefaults.buttonColors(containerColor = Colores.Morado),
                    shape = RoundedCornerShape(12.dp)) {
                    Icon(Icons.Filled.Add, null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Text("Nuevo agente", color = Color.White, fontSize = 13.sp)
                }
            }
            Spacer(Modifier.height(6.dp))
            Insignia(if (respuesta != null) "Servidor" else if (remoto) "Sin conexión" else "Local",
                Colores.Morado, Colores.LilaActivo)
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Orquesta y supervisa los agentes que ejecutan el flujo de seguridad.",
                    color = Colores.TextoSecundario, fontSize = 13.sp, modifier = Modifier.weight(1f))
                listOf("Todos", "Activos").forEach { f ->
                    Box(Modifier.background(if (filtro == f) Colores.Morado else Color.White,
                        RoundedCornerShape(10.dp)).clickable { filtro = f }
                        .padding(horizontal = 12.dp, vertical = 6.dp)) {
                        Text(f, color = if (filtro == f) Color.White else Colores.TextoSecundario,
                            fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(Modifier.width(6.dp))
                }
            }
            Spacer(Modifier.height(14.dp))
            if (!remoto) {
                Tarjeta(Modifier.fillMaxWidth()) {
                    Text("Agentes en el servidor", fontWeight = FontWeight.Bold, color = Colores.Texto)
                    Spacer(Modifier.height(6.dp))
                    Proximamente("El motor autónomo vive en tu servidor ARTEX Linux; en Local se muestran los roles del original sin estado fingido.")
                }
                Spacer(Modifier.height(12.dp))
            } else if (error != null) {
                Tarjeta(Modifier.fillMaxWidth()) {
                    Text("Sin conexión con el servidor", fontWeight = FontWeight.Bold, color = Colores.Rojo)
                    Text(error!!, color = Colores.TextoSecundario, fontSize = 13.sp)
                    Spacer(Modifier.height(6.dp))
                    Proximamente("Sin conexión no se finge que los agentes están activos.")
                }
                Spacer(Modifier.height(12.dp))
            }
            ROLES.forEach { rol ->
                val enServidor = nombresServidor.any { it.contains(rol.nombre, true) }
                if (filtro == "Activos" && !enServidor) return@forEach
                Tarjeta(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconoEnCaja(rol.icono, Colores.Morado, Colores.LilaActivo, 48)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(rol.nombre, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = Colores.Texto)
                            Text("Rol", color = Colores.TextoSecundario, fontSize = 11.sp)
                        }
                        if (enServidor) Insignia("Activo", Color(0xFF1B8A4B), Color(0xFFE2F4E8))
                        else Insignia("Sin dato", Colores.TextoSecundario, Color(0xFFEFF0F4))
                        Icon(Icons.Filled.MoreVert, null, tint = Colores.TextoSecundario)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(rol.descripcion, color = Colores.TextoSecundario, fontSize = 13.sp)
                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("MODELO", fontSize = 10.sp, fontWeight = FontWeight.Bold,
                                color = Colores.TextoSecundario, letterSpacing = 1.sp)
                            Text(rol.modelo, fontSize = 13.sp, color = Colores.Texto)
                        }
                        Column(Modifier.weight(1f)) {
                            Text("TURNOS", fontSize = 10.sp, fontWeight = FontWeight.Bold,
                                color = Colores.TextoSecundario, letterSpacing = 1.sp)
                            Text(rol.turnos, fontSize = 13.sp, color = Colores.Texto)
                        }
                        OutlinedButton(onClick = { aviso = "Configurar ${rol.nombre} en su turno del bucle" },
                            shape = RoundedCornerShape(10.dp)) {
                            Icon(Icons.Filled.Settings, null, tint = Colores.Morado, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Configurar", color = Colores.Morado, fontSize = 12.sp)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
            if (filtro == "Activos" && nombresServidor.isEmpty()) {
                Text("Ningún agente activo confirmado por el servidor.",
                    color = Colores.TextoSecundario, fontSize = 13.sp)
            }
            if (aviso != null) {
                Spacer(Modifier.height(8.dp))
                Text(aviso!!, color = Colores.TextoSecundario, fontSize = 13.sp)
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}
