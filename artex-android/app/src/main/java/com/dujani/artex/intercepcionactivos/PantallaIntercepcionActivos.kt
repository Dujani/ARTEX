package com.dujani.artex.intercepcionactivos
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

// Imagenes 026 y 027 Intercepcion de activos: segmentado Dominio/IP/Red,
// objetivo, regla integrada, iniciar, metricas, actividad y lista de reglas
// por activo con interruptor. Rutas reales GET /api/asset-intercept/rules y
// POST /api/asset-intercept/rules/{id}/toggle del original.
@Composable
fun PantallaIntercepcionActivos(remoto: Boolean, direccion: String) {
    var respuesta by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var aviso by remember { mutableStateOf<String?>(null) }
    var tipo by remember { mutableStateOf("Dominio") }
    var objetivo by remember { mutableStateOf("") }
    var integrada by remember { mutableStateOf(true) }
    val alcance = rememberCoroutineScope()
    LaunchedEffect(remoto, direccion) {
        if (remoto) { val r = ClienteArtex.obtener(direccion, "/api/asset-intercept/rules")
            if (r.isSuccess) respuesta = r.getOrNull() else error = r.exceptionOrNull()?.message }
    }
    val reglas = remember(respuesta) {
        val t = respuesta ?: return@remember emptyList<Pair<String, String?>>()
        val ids = Regex("\"id\"\\s*:\\s*(\\d+)").findAll(t).map { it.groupValues[1] }.toList()
        val patrones = Regex("\"(?:pattern|value|domain|host)\"\\s*:\\s*\"([^\"]{2,100})\"").findAll(t).map { it.groupValues[1] }.toList()
        patrones.mapIndexed { i, n -> n to ids.getOrNull(i) }.distinctBy { it.first }.take(50)
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Cabecera("SEGURIDAD OFENSIVA") { BotonCirculo(Icons.Filled.Notifications, "Notificaciones") { aviso = "Notificaciones en Más" } }
        Column(Modifier.padding(horizontal = 16.dp)) {
            Text("Intercepción de\nactivos", fontSize = 30.sp, fontWeight = FontWeight.Black, color = Colores.Texto, lineHeight = 34.sp)
            Text("Detecta, valida y registra activos expuestos en tu alcance autorizado. Monitoreo y control en tiempo real.", color = Colores.TextoSecundario, fontSize = 13.sp)
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Dominio" to Icons.Filled.Language, "IP" to Icons.Filled.Dns, "Red" to Icons.Filled.Hub).forEach { (nombre, icono) ->
                    val activo = tipo == nombre
                    Box(Modifier.weight(1f).background(if (activo) Colores.Morado else Color.White, RoundedCornerShape(50))
                        .clickable { tipo = nombre }.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(icono, null, tint = if (activo) Color.White else Colores.TextoSecundario, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(nombre, color = if (activo) Color.White else Colores.TextoSecundario, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(objetivo, { objetivo = it }, singleLine = true,
                placeholder = { Text(when (tipo) { "IP" -> "185.220.101.47"; "Red" -> "10.24.0.0/16"; else -> "ejemplo.com" }, fontSize = 14.sp) },
                leadingIcon = { Icon(Icons.Filled.Language, null, tint = Colores.Morado) },
                modifier = Modifier.fillMaxWidth().height(54.dp), shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Colores.Morado, unfocusedBorderColor = Colores.Borde,
                    focusedContainerColor = Color.White, unfocusedContainerColor = Color.White))
            Spacer(Modifier.height(12.dp))
            Tarjeta(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoEnCaja(Icons.Filled.Shield, Colores.Morado, Colores.LilaActivo, 44)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Regla integrada", fontWeight = FontWeight.Bold, color = Colores.Texto)
                        Text("Solo activos autorizados · Alcance definido", color = Colores.TextoSecundario, fontSize = 12.sp)
                    }
                    Switch(checked = integrada, onCheckedChange = { integrada = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Colores.Morado))
                }
            }
            Spacer(Modifier.height(12.dp))
            Button(onClick = {
                aviso = when {
                    objetivo.isBlank() -> "Escribe el $tipo autorizado antes de iniciar"
                    !remoto -> "En Local no se intercepta: requiere tu servidor"
                    else -> "Nueva regla para $objetivo con confirmación en su turno del bucle"
                }
            }, Modifier.fillMaxWidth().height(52.dp), colors = ButtonDefaults.buttonColors(containerColor = Colores.Morado)) {
                Icon(Icons.Filled.Add, null, Modifier.size(18.dp)); Spacer(Modifier.width(8.dp))
                Text("Nueva regla · Iniciar intercepción  →", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricaAct(Modifier.weight(1f), if (respuesta != null) "${reglas.size}" else "—", "Reglas de activos")
                MetricaAct(Modifier.weight(1f), "—", "Hallazgos")
                MetricaAct(Modifier.weight(1f), "—", "Cobertura")
            }
            Spacer(Modifier.height(16.dp))
            Text("Actividad reciente y reglas por activo", fontWeight = FontWeight.Bold, color = Colores.Texto)
            Spacer(Modifier.height(10.dp))
            when {
                !remoto -> Tarjeta(Modifier.fillMaxWidth()) { Proximamente("La intercepción de activos vive en tu servidor ARTEX; en Local no se fingen activos.") }
                respuesta == null && error == null -> Tarjeta(Modifier.fillMaxWidth()) { Text("Cargando reglas del servidor…", color = Colores.TextoSecundario) }
                error != null -> Tarjeta(Modifier.fillMaxWidth()) { Proximamente("Sin conexión con el servidor ($error). Ningún activo ficticio.") }
                reglas.isEmpty() -> Tarjeta(Modifier.fillMaxWidth()) {
                    Text("Sin reglas de activos", fontWeight = FontWeight.Bold, color = Colores.Texto)
                    Text("El servidor no devolvió reglas de intercepción de activos.", color = Colores.TextoSecundario, fontSize = 13.sp)
                }
                else -> reglas.forEach { (patron, id) ->
                    var activa by remember(patron) { mutableStateOf(true) }
                    Tarjeta(Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconoEnCaja(Icons.Filled.Language, Colores.Morado, Colores.LilaActivo, 44)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(patron, fontWeight = FontWeight.Bold, color = Colores.Texto)
                                Text("En intercepción según el servidor", color = Colores.Verde, fontSize = 12.sp)
                            }
                            Insignia(tipo, Colores.Morado, Colores.LilaActivo)
                        }
                        HorizontalDivider(color = Colores.Borde, modifier = Modifier.padding(vertical = 10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("Regla integrada", fontWeight = FontWeight.SemiBold, color = Colores.Texto, fontSize = 13.sp)
                                Text("Declarada", color = Colores.TextoSecundario, fontSize = 12.sp)
                            }
                            Text(if (activa) "Activa" else "Inactiva", color = Colores.TextoSecundario, fontSize = 12.sp)
                            Spacer(Modifier.width(8.dp))
                            Switch(checked = activa, onCheckedChange = { nuevo ->
                                if (id == null) aviso = "Sin ID real no se cambia la regla a ciegas"
                                else alcance.launch {
                                    val r = ClienteArtex.enviar(direccion, "/api/asset-intercept/rules/$id/toggle", "{}")
                                    if (r.isSuccess) activa = nuevo else aviso = "No se pudo cambiar: ${r.exceptionOrNull()?.message}"
                                }
                            }, colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Colores.Morado))
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }
            aviso?.let { Spacer(Modifier.height(10.dp)); Text(it, color = Colores.Morado, fontSize = 13.sp) }
            Spacer(Modifier.height(20.dp))
        }
    }
}
@Composable private fun MetricaAct(modifier: Modifier, valor: String, etiqueta: String) {
    Tarjeta(modifier) {
        Text(valor, fontSize = 22.sp, fontWeight = FontWeight.Black, color = Colores.Texto)
        Text(etiqueta, color = Colores.TextoSecundario, fontSize = 11.sp)
    }
}
