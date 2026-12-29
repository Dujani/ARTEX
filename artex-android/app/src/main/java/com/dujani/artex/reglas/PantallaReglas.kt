package com.dujani.artex.reglas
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
import kotlinx.coroutines.launch

// Imagen 025 Reglas de intercepcion: conteo activas/en pausa, Nueva regla,
// chips Todas/Bloqueo/Alerta/Prioridad alta y tarjetas de regla con interruptor,
// objetivo, patron, accion y prioridad. Rutas reales GET /api/intercept/rules
// y POST /api/intercept/rules/{id}/toggle del original.
@Composable
fun PantallaReglas(remoto: Boolean, direccion: String) {
    var respuesta by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var aviso by remember { mutableStateOf<String?>(null) }
    var filtro by remember { mutableStateOf("Todas") }
    val alcance = rememberCoroutineScope()
    LaunchedEffect(remoto, direccion) {
        if (remoto) { val r = ClienteArtex.obtener(direccion, "/api/intercept/rules")
            if (r.isSuccess) respuesta = r.getOrNull() else error = r.exceptionOrNull()?.message }
    }
    val reglas = remember(respuesta) {
        val t = respuesta ?: return@remember emptyList<Pair<String, String?>>()
        val ids = Regex("\"id\"\\s*:\\s*(\\d+)").findAll(t).map { it.groupValues[1] }.toList()
        val nombres = Regex("\"(?:name|title|pattern)\"\\s*:\\s*\"([^\"]{2,100})\"").findAll(t).map { it.groupValues[1] }.toList()
        nombres.mapIndexed { i, n -> n to ids.getOrNull(i) }.distinctBy { it.first }.take(50)
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Cabecera("SEGURIDAD OFENSIVA") {
            BotonCirculo(Icons.Filled.Search, "Buscar") { aviso = "Buscar reglas" }
            Spacer(Modifier.width(8.dp))
            BotonCirculo(Icons.Filled.Notifications, "Notificaciones") { aviso = "Notificaciones en Más" }
        }
        Column(Modifier.padding(horizontal = 16.dp)) {
            Text("Reglas de intercepción", fontSize = 26.sp, fontWeight = FontWeight.Black, color = Colores.Texto)
            Text("Gestiona cómo se detectan y detienen los ataques en tiempo real.", color = Colores.TextoSecundario, fontSize = 13.sp)
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Tarjeta(Modifier.weight(1f)) {
                    Row {
                        Column(Modifier.weight(1f)) {
                            Text(if (respuesta != null) "${reglas.size} reglas" else "— reglas activas", fontWeight = FontWeight.Bold, color = Colores.Texto, fontSize = 13.sp)
                        }
                        Text("— en pausa", color = Colores.TextoSecundario, fontSize = 13.sp)
                    }
                }
                Button(onClick = { aviso = "Nueva regla con formulario real en su turno del bucle" },
                    colors = ButtonDefaults.buttonColors(containerColor = Colores.Morado)) {
                    Icon(Icons.Filled.Add, null, Modifier.size(16.dp)); Text("Nueva regla", fontSize = 13.sp)
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Todas", "Bloqueo", "Alerta", "Prioridad alta").forEach { f ->
                    val activo = filtro == f
                    Box(Modifier.background(if (activo) Colores.Morado else Color.White, RoundedCornerShape(50))
                        .clickable { filtro = f }.padding(horizontal = 14.dp, vertical = 8.dp)) {
                        Text(f, color = if (activo) Color.White else Colores.TextoSecundario, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            when {
                !remoto -> Tarjeta(Modifier.fillMaxWidth()) { Proximamente("Las reglas de intercepción viven en tu servidor ARTEX; en Local no se fingen reglas.") }
                respuesta == null && error == null -> Tarjeta(Modifier.fillMaxWidth()) { Text("Cargando reglas del servidor…", color = Colores.TextoSecundario) }
                error != null -> Tarjeta(Modifier.fillMaxWidth()) { Proximamente("Sin conexión con el servidor ($error). Ninguna regla ficticia.") }
                reglas.isEmpty() -> Tarjeta(Modifier.fillMaxWidth()) {
                    Text("Sin reglas", fontWeight = FontWeight.Bold, color = Colores.Texto)
                    Text("El servidor no devolvió reglas de intercepción.", color = Colores.TextoSecundario, fontSize = 13.sp)
                }
                else -> reglas.forEach { (nombre, id) ->
                    var activa by remember(nombre) { mutableStateOf(true) }
                    Tarjeta(Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconoEnCaja(Icons.Filled.Shield, Colores.Rojo, Colores.RojoFondo, 42)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(nombre, fontWeight = FontWeight.Bold, color = Colores.Texto, fontSize = 14.sp)
                                Text("Regla real del servidor · ${if (activa) "Activa" else "En pausa"}", color = Colores.TextoSecundario, fontSize = 12.sp)
                            }
                            Switch(checked = activa, onCheckedChange = { nuevo ->
                                if (id == null) aviso = "Sin ID real no se cambia la regla a ciegas"
                                else alcance.launch {
                                    val r = ClienteArtex.enviar(direccion, "/api/intercept/rules/$id/toggle", "{}")
                                    if (r.isSuccess) activa = nuevo else aviso = "No se pudo cambiar: ${r.exceptionOrNull()?.message}"
                                }
                            }, colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Colores.Morado))
                        }
                        Spacer(Modifier.height(10.dp))
                        Row {
                            Column(Modifier.weight(1f)) {
                                Text("OBJETIVO", fontSize = 10.sp, color = Colores.TextoSecundario)
                                Text("Según la regla del servidor", fontSize = 12.sp, color = Colores.Texto)
                            }
                            Column(Modifier.weight(1f)) {
                                Text("ACCIÓN", fontSize = 10.sp, color = Colores.TextoSecundario)
                                Insignia("Intercepción", Colores.Rojo, Colores.RojoFondo)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text("Ver detalle", color = Colores.Morado, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }
            Spacer(Modifier.height(8.dp))
            Text("Los cambios se aplican en tiempo real sobre el tráfico interceptado.", color = Colores.TextoSecundario, fontSize = 11.sp)
            aviso?.let { Spacer(Modifier.height(10.dp)); Text(it, color = Colores.Morado, fontSize = 13.sp) }
            Spacer(Modifier.height(20.dp))
        }
    }
}
