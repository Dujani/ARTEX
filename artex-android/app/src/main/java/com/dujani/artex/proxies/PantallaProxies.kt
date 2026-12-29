package com.dujani.artex.proxies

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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dujani.artex.componentes.*
import com.dujani.artex.red.ClienteArtex
import com.dujani.artex.tema.Colores


// Imagen 052 Grupo de proxies: total, rotacion y lista por ubicacion.
// Proxies reales de GET /api/proxy-pool del original; sin servidor, honesto
// sin proxies ficticios y contrasenas nunca mostradas.
@Composable
fun PantallaProxies(remoto: Boolean, direccion: String) {
    var respuesta by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var buscar by remember { mutableStateOf("") }
    var aviso by remember { mutableStateOf<String?>(null) }
    var rotacion by remember { mutableStateOf(false) }
    LaunchedEffect(remoto, direccion) {
        if (remoto) {
            val r = ClienteArtex.obtener(direccion, "/api/proxy-pool")
            if (r.isSuccess) respuesta = r.getOrNull() else error = r.exceptionOrNull()?.message
        }
    }
    val proxies = remember(respuesta) { nombres(respuesta, "name|nombre|host|label") }
    val visibles = proxies.filter { buscar.isBlank() || it.contains(buscar, true) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Cabecera("SEGURIDAD OFENSIVA") {
            BotonCirculo(Icons.Filled.Notifications, "Notificaciones") { aviso = "Notificaciones en Más" }
            Spacer(Modifier.width(8.dp))
            Box(Modifier.size(42.dp).background(Colores.Morado, CircleShape), contentAlignment = Alignment.Center) {
                Text("AR", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp) }
        }
        Column(Modifier.padding(horizontal = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Grupo de proxies", fontSize = 25.sp, fontWeight = FontWeight.Black, color = Colores.Texto)
                    Text(if (respuesta != null) "${proxies.size} proxies del servidor" else "Sin datos del servidor",
                        color = Colores.TextoSecundario, fontSize = 13.sp)
                }
                OutlinedButton(onClick = { aviso = "Editar grupo en su turno del bucle" },
                    shape = RoundedCornerShape(12.dp)) {
                    Icon(Icons.Filled.Edit, null, tint = Colores.Morado)
                    Spacer(Modifier.width(4.dp))
                    Text("Editar", color = Colores.Texto, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricaX(if (respuesta != null) proxies.size.toString() else "—", "Total", Icons.Filled.Dns, Modifier.weight(1f))
                MetricaX("—", "Activos", Icons.Filled.CheckCircle, Modifier.weight(1f))
                MetricaX("—", "En espera", Icons.Filled.Schedule, Modifier.weight(1f))
                MetricaX("—", "Con error", Icons.Filled.Error, Modifier.weight(1f))
            }
            Spacer(Modifier.height(12.dp))
            Tarjeta(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Rotación automática", fontWeight = FontWeight.Bold, color = Colores.Texto)
                        Text("Cambia la IP de salida programada en el servidor.",
                            color = Colores.TextoSecundario, fontSize = 12.sp)
                    }
                    Switch(checked = rotacion, onCheckedChange = {
                        rotacion = it
                        aviso = if (remoto) "Rotación se guarda en el servidor en su turno del bucle"
                            else "La rotación requiere tu servidor ARTEX"
                    }, colors = SwitchDefaults.colors(checkedThumbColor = Color.White,
                        checkedTrackColor = Colores.Morado))
                }
            }
            Spacer(Modifier.height(12.dp))
            BuscadorX(buscar, "Buscar por IP, país o nombre…") { buscar = it }
            Spacer(Modifier.height(12.dp))
            EstadoX(remoto, respuesta, error,
                "El grupo de proxies vive en tu servidor ARTEX; en Local no se finge.",
                "Cargando proxies del servidor…")
            if (respuesta != null && visibles.isEmpty()) Tarjeta(Modifier.fillMaxWidth()) {
                Text("Sin proxies", fontWeight = FontWeight.Bold, color = Colores.Texto)
                Text("El servidor no devolvió proxies para esta búsqueda.",
                    color = Colores.TextoSecundario, fontSize = 13.sp)
            }
            visibles.forEach { proxy ->
                Tarjeta(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconoEnCaja(Icons.Filled.Language, Colores.Morado, Colores.LilaActivo, 48)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(proxy, fontWeight = FontWeight.Bold, color = Colores.Texto, fontSize = 14.sp)
                            Text("Proxy real del servidor · contraseña nunca mostrada",
                                color = Colores.TextoSecundario, fontSize = 12.sp)
                        }
                        Insignia("Sin dato", Colores.Ambar, Colores.AmbarFondo)
                    }
                }
                Spacer(Modifier.height(10.dp))
            }
            aviso?.let { Spacer(Modifier.height(8.dp)); Text(it, color = Colores.Morado, fontSize = 13.sp) }
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun BuscadorX(valor: String, pista: String, alCambiar: (String) -> Unit) {
    OutlinedTextField(valor, alCambiar, singleLine = true,
        placeholder = { Text(pista, fontSize = 13.sp) },
        leadingIcon = { Icon(Icons.Filled.Search, null, tint = Colores.TextoSecundario) },
        trailingIcon = { Icon(Icons.Filled.Tune, null, tint = Colores.Morado) },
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
        Text(valor, fontSize = 20.sp, fontWeight = FontWeight.Black, color = Colores.Texto)
        Text(etiqueta, fontSize = 11.sp, color = Colores.TextoSecundario)
    }
}

private fun nombres(respuesta: String?, claves: String): List<String> {
    val texto = respuesta ?: return emptyList()
    return Regex("\"(?:$claves)\"\\s*:\\s*\"([^\"]{2,90})\"").findAll(texto)
        .map { it.groupValues[1] }.distinct().take(50).toList()
}
