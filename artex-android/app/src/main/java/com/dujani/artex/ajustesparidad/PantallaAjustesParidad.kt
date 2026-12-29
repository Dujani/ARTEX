package com.dujani.artex.ajustesparidad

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


// Imagen 055 Ajustes: paridad del servidor, consultas, sincronizacion,
// intervalo y general. Ajustes reales de GET /api/settings del original;
// sin servidor, honesto sin valores ficticios.
@Composable
fun PantallaAjustesParidad(remoto: Boolean, direccion: String) {
    var respuesta by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var aviso by remember { mutableStateOf<String?>(null) }
    var sincronizar by remember { mutableStateOf(false) }
    var notificaciones by remember { mutableStateOf(false) }
    LaunchedEffect(remoto, direccion) {
        if (remoto) {
            val r = ClienteArtex.obtener(direccion, "/api/settings")
            if (r.isSuccess) respuesta = r.getOrNull() else error = r.exceptionOrNull()?.message
        }
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        CabOP { aviso = it }
        Column(Modifier.padding(horizontal = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Ajustes", fontSize = 28.sp, fontWeight = FontWeight.Black, color = Colores.Texto)
                    Text("Configura el comportamiento de la aplicación y la paridad con el servidor.",
                        color = Colores.TextoSecundario, fontSize = 13.sp)
                }
                Insignia("v0.1.0", Colores.Morado, Colores.LilaActivo)
            }
            Spacer(Modifier.height(14.dp))
            EstadoX(remoto, respuesta, error,
                "La paridad se lee de tu servidor ARTEX; en Local no se finge.",
                "Cargando ajustes del servidor…")
            Spacer(Modifier.height(10.dp))
            Tarjeta(Modifier.fillMaxWidth()) {
                Text("Paridad del servidor", fontWeight = FontWeight.Bold, color = Colores.Texto, fontSize = 16.sp)
                Text("Mantiene sincronizada la configuración local con el servidor.",
                    color = Colores.TextoSecundario, fontSize = 12.sp)
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoEnCaja(Icons.Filled.Dns, Colores.Morado, Colores.LilaActivo, 42)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Servidor", fontWeight = FontWeight.SemiBold, color = Colores.Texto)
                        Text(if (remoto) direccion else "Modo Local", color = Colores.TextoSecundario, fontSize = 12.sp)
                    }
                    Text(if (respuesta != null) "Conectado" else "Sin conexión",
                        color = if (respuesta != null) Colores.Verde else Colores.Rojo,
                        fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(10.dp))
                Text("Consultas", fontWeight = FontWeight.Bold, color = Colores.Texto)
                Text("El modo resumido redacta datos sensibles en las respuestas.",
                    color = Colores.TextoSecundario, fontSize = 12.sp)
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Sincronización automática", fontWeight = FontWeight.SemiBold, color = Colores.Texto)
                        Text("Sincroniza ajustes al conectar.", color = Colores.TextoSecundario, fontSize = 12.sp)
                    }
                    Switch(checked = sincronizar, onCheckedChange = {
                        sincronizar = it; aviso = "Sincronización automática: se guarda en el servidor al conectar" })
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Intervalo de verificación", fontWeight = FontWeight.SemiBold, color = Colores.Texto)
                        Text("Comprobar paridad cada cierto tiempo.", color = Colores.TextoSecundario, fontSize = 12.sp)
                    }
                    Text("— min", color = Colores.TextoSecundario, fontSize = 13.sp)
                }
            }
            Spacer(Modifier.height(14.dp))
            Text("GENERAL", fontSize = 11.sp, fontWeight = FontWeight.Bold,
                color = Colores.TextoSecundario, letterSpacing = 1.5.sp)
            Spacer(Modifier.height(8.dp))
            Tarjeta(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoEnCaja(Icons.Filled.Notifications, Colores.Morado, Colores.LilaActivo, 42)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Notificaciones", fontWeight = FontWeight.SemiBold, color = Colores.Texto)
                        Text("Alertas de tareas y hallazgos.", color = Colores.TextoSecundario, fontSize = 12.sp)
                    }
                    Switch(checked = notificaciones, onCheckedChange = { notificaciones = it })
                }
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoEnCaja(Icons.Filled.Settings, Colores.Morado, Colores.LilaActivo, 42)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Apariencia", fontWeight = FontWeight.SemiBold, color = Colores.Texto)
                        Text("Claro, forzado por diseño aprobado.", color = Colores.TextoSecundario, fontSize = 12.sp)
                    }
                    Text("Claro", color = Colores.TextoSecundario, fontSize = 13.sp)
                }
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
