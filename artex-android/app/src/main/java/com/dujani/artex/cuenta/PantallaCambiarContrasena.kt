package com.dujani.artex.cuenta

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
import kotlinx.coroutines.launch


// Imagen 056 Cambiar contrasena: actual, nueva con fortaleza, confirmacion
// y boton. Cambio real POST /api/auth/change-password del original; la
// contrasena nunca se guarda ni se muestra.
@Composable
fun PantallaCambiarContrasena(remoto: Boolean, direccion: String) {
    var actual by remember { mutableStateOf("") }
    var nueva by remember { mutableStateOf("") }
    var confirma by remember { mutableStateOf("") }
    var aviso by remember { mutableStateOf<String?>(null) }
    var enviando by remember { mutableStateOf(false) }
    val alcance = rememberCoroutineScope()
    val requisitos = listOf(
        "Mínimo 12 caracteres" to (nueva.length >= 12),
        "Mayúsculas y minúsculas" to (nueva.any { it.isUpperCase() } && nueva.any { it.isLowerCase() }),
        "Al menos un número" to nueva.any { it.isDigit() },
        "Caracteres especiales" to nueva.any { !it.isLetterOrDigit() })
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        CabOP { aviso = it }
        Column(Modifier.padding(horizontal = 16.dp)) {
            Text("Cambiar contraseña", fontSize = 27.sp, fontWeight = FontWeight.Black, color = Colores.Texto)
            Text("Actualiza tu acceso de forma segura.", color = Colores.TextoSecundario, fontSize = 13.sp)
            Spacer(Modifier.height(14.dp))
            Tarjeta(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoEnCaja(Icons.Filled.Lock, Colores.Morado, Colores.LilaActivo, 46)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Cambiar contraseña", fontWeight = FontWeight.Bold, color = Colores.Texto)
                        Text("Usa una contraseña única y reforzada.", color = Colores.TextoSecundario, fontSize = 12.sp)
                    }
                    Insignia("Seguro", Colores.Verde, Colores.LilaActivo)
                }
                Spacer(Modifier.height(14.dp))
                CampoClave("Contraseña actual", actual) { actual = it }
                Spacer(Modifier.height(10.dp))
                CampoClave("Contraseña nueva", nueva) { nueva = it }
                Spacer(Modifier.height(8.dp))
                Text("Fortaleza", color = Colores.TextoSecundario, fontSize = 12.sp)
                LinearProgressIndicator(
                    progress = { requisitos.count { it.second } / 4f },
                    modifier = Modifier.fillMaxWidth().height(6.dp),
                    color = Colores.Morado, trackColor = Colores.LilaActivo)
                Spacer(Modifier.height(8.dp))
                requisitos.forEach { (texto, ok) ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(if (ok) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                            null, tint = if (ok) Colores.Verde else Colores.TextoSecundario,
                            modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(texto, fontSize = 12.sp,
                            color = if (ok) Colores.Texto else Colores.TextoSecundario)
                    }
                }
                Spacer(Modifier.height(10.dp))
                CampoClave("Confirmación", confirma) { confirma = it }
                if (confirma.isNotEmpty() && confirma != nueva)
                    Text("La confirmación no coincide.", color = Colores.Rojo, fontSize = 12.sp)
                Spacer(Modifier.height(14.dp))
                Button(onClick = {
                    when {
                        !remoto -> aviso = "Cambiar la contraseña requiere tu servidor ARTEX"
                        actual.isBlank() || nueva.isBlank() -> aviso = "Completa la contraseña actual y la nueva"
                        confirma != nueva -> aviso = "La confirmación no coincide"
                        requisitos.any { !it.second } -> aviso = "La contraseña nueva no cumple los requisitos"
                        else -> { enviando = true; aviso = "Enviando al servidor…"
                            alcance.launch {
                                val json = "{\"current_password\":\"" + escapar(actual) +
                                    "\",\"new_password\":\"" + escapar(nueva) + "\"}"
                                val r = ClienteArtex.enviar(direccion, "/api/auth/change-password", json)
                                enviando = false
                                aviso = if (r.isSuccess) "Contraseña cambiada en el servidor"
                                        else "No se pudo cambiar: " + (r.exceptionOrNull()?.message ?: "error")
                                if (r.isSuccess) { actual = ""; nueva = ""; confirma = "" }
                            } }
                    }
                }, enabled = !enviando, modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Colores.Morado)) {
                    Icon(Icons.Filled.Lock, null, tint = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text("Cambiar contraseña", color = Color.White, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(8.dp))
                Text("Consejos de seguridad: no reutilices contraseñas de otros servicios.",
                    color = Colores.TextoSecundario, fontSize = 12.sp)
            }
            Spacer(Modifier.height(12.dp))
            Tarjeta(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoEnCaja(Icons.Filled.Shield, Colores.Morado, Colores.LilaActivo, 42)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Sesión protegida", fontWeight = FontWeight.SemiBold, color = Colores.Texto)
                        Text("Al cambiar tu contraseña se cerrarán las sesiones en otros dispositivos.",
                            color = Colores.TextoSecundario, fontSize = 12.sp)
                    }
                }
            }
            aviso?.let { Spacer(Modifier.height(8.dp)); Text(it, color = Colores.Morado, fontSize = 13.sp) }
            Spacer(Modifier.height(20.dp))
        }
    }
}
@Composable
private fun CampoClave(etiqueta: String, valor: String, alCambiar: (String) -> Unit) {
    Text(etiqueta, fontWeight = FontWeight.SemiBold, color = Colores.Texto, fontSize = 13.sp)
    Spacer(Modifier.height(4.dp))
    OutlinedTextField(valor, alCambiar, singleLine = true,
        visualTransformation = PasswordVisualTransformation(),
        leadingIcon = { Icon(Icons.Filled.Lock, null, tint = Colores.TextoSecundario) },
        modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Colores.Morado,
            unfocusedBorderColor = Colores.Borde, focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White))
}
private fun escapar(s: String): String =
    s.replace("\\", "\\\\").replace("\"", "\\\"")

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
