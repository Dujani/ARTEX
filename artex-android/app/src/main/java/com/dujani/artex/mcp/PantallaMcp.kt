package com.dujani.artex.mcp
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

// Imagen 020 MCP: servidores con transporte, estado, herramientas y permisos,
// interruptor, Probar y Editar. Servidores reales GET /api/mcp del original;
// sin servidor, honesto sin servidores ficticios.
@Composable
fun PantallaMcp(remoto: Boolean, direccion: String) {
    var respuesta by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var aviso by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(remoto, direccion) {
        if (remoto) { val r = ClienteArtex.obtener(direccion, "/api/mcp")
            if (r.isSuccess) respuesta = r.getOrNull() else error = r.exceptionOrNull()?.message }
    }
    val servidores = remember(respuesta) {
        val t = respuesta ?: return@remember emptyList<String>()
        Regex(""""(?:name|id)"\s*:\s*"([^"]{2,80})"""").findAll(t)
            .map { it.groupValues[1] }.distinct().take(30).toList()
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Cabecera("SEGURIDAD OFENSIVA") { BotonCirculo(Icons.Filled.Notifications, "Notificaciones") { aviso = "Notificaciones en Más" } }
        Column(Modifier.padding(horizontal = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("MCP", fontSize = 28.sp, fontWeight = FontWeight.Black, color = Colores.Texto)
                    Text("Servidores Model Context Protocol", fontWeight = FontWeight.SemiBold, color = Colores.Texto, fontSize = 13.sp)
                    Text("Gestiona la conexión, las herramientas y los permisos de cada servidor.", color = Colores.TextoSecundario, fontSize = 12.sp)
                }
                Insignia(if (respuesta != null) "Servidor" else "Sin datos", Colores.Morado, Colores.LilaActivo)
            }
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Servidores", fontWeight = FontWeight.Bold, color = Colores.Texto)
                Spacer(Modifier.width(8.dp))
                Insignia(if (respuesta != null) "${servidores.size}" else "—", Colores.Morado, Colores.LilaActivo)
                Spacer(Modifier.weight(1f))
                Button(onClick = { aviso = "Añadir servidor MCP en su turno del bucle, con formulario real" },
                    colors = ButtonDefaults.buttonColors(containerColor = Colores.Morado)) {
                    Icon(Icons.Filled.Add, null, Modifier.size(16.dp)); Text("Añadir servidor", fontSize = 12.sp)
                }
            }
            Spacer(Modifier.height(12.dp))
            when {
                !remoto -> Tarjeta(Modifier.fillMaxWidth()) { Proximamente("Los servidores MCP se conectan desde tu servidor ARTEX; en Local no se fingen.") }
                respuesta == null && error == null -> Tarjeta(Modifier.fillMaxWidth()) { Text("Cargando servidores MCP…", color = Colores.TextoSecundario) }
                error != null -> Tarjeta(Modifier.fillMaxWidth()) { Proximamente("Sin conexión con el servidor ($error). Ningún servidor ficticio.") }
                servidores.isEmpty() -> Tarjeta(Modifier.fillMaxWidth()) {
                    Text("Sin servidores", fontWeight = FontWeight.Bold, color = Colores.Texto)
                    Text("El servidor no devolvió servidores MCP configurados.", color = Colores.TextoSecundario, fontSize = 13.sp)
                }
                else -> servidores.forEach { nombre ->
                    var activo by remember(nombre) { mutableStateOf(false) }
                    Tarjeta(Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconoEnCaja(Icons.Filled.Extension, Colores.Morado, Colores.LilaActivo, 44)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(nombre, fontWeight = FontWeight.Bold, color = Colores.Texto, fontSize = 15.sp)
                                Text("Servidor MCP real del servidor", color = Colores.TextoSecundario, fontSize = 12.sp)
                            }
                            Switch(activo, { activo = it; aviso = "$nombre: cambio de estado requiere confirmación del servidor" })
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { aviso = "Probar $nombre contra el servidor en su turno" }, Modifier.weight(1f)) { Text("Probar", fontSize = 12.sp) }
                            Button(onClick = { aviso = "Editar $nombre con formulario real en su turno" }, Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = Colores.Morado)) { Text("Editar", fontSize = 12.sp) }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }
            }
            Spacer(Modifier.height(8.dp))
            Tarjeta(Modifier.fillMaxWidth()) {
                Text("Los permisos de cada servidor se aplican en el servidor; nada se activa sin su confirmación.", color = Colores.TextoSecundario, fontSize = 12.sp)
            }
            aviso?.let { Spacer(Modifier.height(10.dp)); Text(it, color = Colores.Morado, fontSize = 13.sp) }
            Spacer(Modifier.height(20.dp))
        }
    }
}
